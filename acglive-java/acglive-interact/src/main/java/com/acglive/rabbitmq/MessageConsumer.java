package com.acglive.rabbitmq;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import com.acglive.api.consumer.VideoClient;
import com.acglive.api.consumer.VideoPlayHistoryClient;
import com.acglive.common.HttpStatusCode;
import com.acglive.constant.MqConstant;
import com.acglive.exception.BusinessException;
import com.acglive.model.dto.video.VideoPlayRequest;
import com.acglive.model.enums.SearchOrderTypeEnum;
import com.acglive.redis.RedisComponent;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author cgc
 * @date 2024/12/22
 * @description: 消息消费者
 */
@Slf4j
@Component
public class MessageConsumer {

    @Resource
    private VideoClient videoClient;

    @Resource
    private VideoPlayHistoryClient videoPlayHistoryClient;

    @Resource
    private RedisComponent redisComponent;

    private ExecutorService executorService = Executors.newFixedThreadPool(4);

    /**
     * 监听并处理视频播放消息
     *
     * @param message
     * @param channel
     * @param deliveryTag
     */
    @SneakyThrows
    @RabbitListener(
            queues = {MqConstant.NEWS_QUEUE},
            ackMode = "MANUAL", concurrency = "2")
    public void receiveNewsMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("receiveNewsMessage message = {}", message);
        if (message == null) {
            // 消息为空，则拒绝消息（不重试），进入死信队列
            channel.basicNack(deliveryTag, false, false);
            throw new BusinessException(HttpStatusCode.NULL_ERROR, "消息为空");
        }

        try {
            executorService.execute(() -> {
                VideoPlayRequest videoPlayRequest = JSONUtil.toBean(message, VideoPlayRequest.class);
                videoClient.addPlayCount(videoPlayRequest.getVideoId());
                if (!StrUtil.isEmpty(videoPlayRequest.getUserId())) {
                    // 记录播放历史
                    String videoId = videoPlayRequest.getVideoId();
                    String userId = videoPlayRequest.getUserId();
                    Integer fileIndex = videoPlayRequest.getFileIndex();
                    videoPlayHistoryClient.saveHistory(userId, videoId, fileIndex);
                }
                // 按天记录播放数量
                redisComponent.recordVideoPlayCount(videoPlayRequest.getVideoId());
                // 更新 ES 播放数量
                videoClient.updateDocCount(videoPlayRequest.getVideoId(), SearchOrderTypeEnum.VIDEO_PLAY, 1);

            });
            // 手动确认消息
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            // 抛出异常，进入死信队列
            channel.basicNack(deliveryTag, false, false);
            log.error("处理视频播放消息失败");
        }
    }
}
