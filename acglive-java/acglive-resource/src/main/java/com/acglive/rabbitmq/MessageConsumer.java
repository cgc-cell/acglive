package com.acglive.rabbitmq;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import com.acglive.oss.OSSComponent;
import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import com.acglive.api.consumer.VideoPostClient;
import com.acglive.common.HttpStatusCode;
import com.acglive.config.AppConfig;
import com.acglive.constant.FileConstant;
import com.acglive.constant.MqConstant;
import com.acglive.exception.BusinessException;
import com.acglive.model.entity.VideoFilePost;
import com.acglive.model.enums.VideoFileTransferResultEnum;
import com.acglive.utils.FFmpegUtil;

import javax.annotation.Resource;
import java.io.File;
import java.util.Objects;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 消息消费者
 */
@Slf4j
@Component
public class MessageConsumer {

    @Resource
    private VideoPostClient videoPostClient;

    @Resource
    private FFmpegUtil fFmpegUtil;

    @Resource
    private AppConfig appConfig;

    @Resource
    private OSSComponent ossComponent;

    /**
     * 监听并处理视频转码消息
     */
    @SneakyThrows
    @RabbitListener(
            queues = {MqConstant.TRANSFER_VIDEO_QUEUE},
            ackMode = "MANUAL", concurrency = "2"
    )
    public void receiveTransferVideoMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("receiveTransferVideoMessage message = {}", message);
        if (message == null) {
            // 消息为空，则拒绝消息（不重试），进入死信队列
            log.warn("收到空消息，拒绝处理，进入死信队列");
            channel.basicNack(deliveryTag, false, false);
            throw new BusinessException(HttpStatusCode.NULL_ERROR, "消息为空");
        }
        VideoFilePost videoFilePost = JSONUtil.toBean(message, VideoFilePost.class);
        try {
            String date = DateUtil.format(DateUtil.date(), "yyyyMMdd");
            String targetFilePath = appConfig.getProjectFolder() + FileConstant.FILE_FOLDER + FileConstant.FILE_VIDEO + date + "/" + videoFilePost.getUserId()+videoFilePost.getFileId();
            File destDir = new File(targetFilePath);
            if (!destDir.exists()) {
                destDir.mkdirs();
            }
            String tempObjectName=videoFilePost.getFilePath();
            String completeVideo = targetFilePath + FileConstant.TEMP_VIDEO_NAME;
            ossComponent.downloadFile(tempObjectName, completeVideo);
            // 获取播放时长
            Integer duration = fFmpegUtil.getVideoDuration(completeVideo);
            videoFilePost.setDuration(duration);
            videoFilePost.setFileSize(new File(completeVideo).length());
            videoFilePost.setTransferResult(VideoFileTransferResultEnum.SUCCESS.getValue());

//            videoFilePost.setFilePath(videoFilePost.getUserId()+videoFilePost.getFileId());
//            ossComponent.transferAndUploadVideo(completeVideo, videoFilePost.getFilePath());

            // 将视频转成 TS 分片
            this.coverVideo2TS(completeVideo);
            videoFilePost.setFilePath(FileConstant.FILE_VIDEO + date + "/" + videoFilePost.getUserId()+videoFilePost.getFileId());
            if (destDir.isDirectory()) {
                for (File file : Objects.requireNonNull(destDir.listFiles())) {
                    ossComponent.uploadFile(videoFilePost.getFilePath()+"/"+file.getName(),file.getAbsolutePath());
                }
            }
            // 删除临时目录
            FileUtil.del(destDir);
            ossComponent.delFile(tempObjectName);
        } catch (Exception e) {
            log.error("文件转码失败: {}", e.getMessage());
            videoFilePost.setTransferResult(VideoFileTransferResultEnum.FAIL.getValue());
        }
        log.info("即将更新 videoFilePost: {}", JSONUtil.toJsonStr(videoFilePost));
        videoPostClient.transferVideoFile(videoFilePost);
        // 手动确认消息
        channel.basicAck(deliveryTag, false);
    }

    /**
     * 监听并处理删除视频文件消息
     */
    @SneakyThrows
    @RabbitListener(
            queues = {MqConstant.DEL_VIDEO_QUEUE},
            ackMode = "MANUAL", concurrency = "2")
    public void receiveDeleteFileMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("receiveDeleteFileMessage message = {}", message);
        if (message == null) {
            // 消息为空，则拒绝消息（不重试），进入死信队列
            channel.basicNack(deliveryTag, false, false);
            throw new BusinessException(HttpStatusCode.NULL_ERROR, "消息为空");
        }

        try {
            String videoFilePostPath = message.trim();
            ossComponent.delFile(videoFilePostPath);
//            deleteVideoFileExecutor.execute(() -> {
//                String videoFilePostPath = message.trim();
//                boolean del = FileUtil.del(new File(appConfig.getProjectFolder() + videoFilePostPath));
//                if (!del) {
//                    log.error("删除文件失败, 文件路径: {}", videoFilePostPath);
//                }
//                ossComponent.delFile(videoFilePostPath);
//            });
            // 手动确认消息
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            // 抛出异常，进入死信队列
            channel.basicNack(deliveryTag, false, false);
        }
    }


    private void coverVideo2TS(String completeVideo) {
        File voideFile = new File(completeVideo);
        File tsFolder = voideFile.getParentFile();
        String codec = fFmpegUtil.getVideoCodec(completeVideo);
        if (!FileConstant.VIDEO_CODE_HEVC.equals(codec)&&!FileConstant.VIDEO_CODE_H264.equals(codec)) {
            String tempFileName = completeVideo + FileConstant.VIDEO_TEMP_FILE_SUFFIX;
            new File(completeVideo).renameTo(new File(tempFileName));
            fFmpegUtil.coverHevc2Mp4(tempFileName, completeVideo);
            FileUtil.del(tempFileName);
        }
        fFmpegUtil.coverVideo2TS(tsFolder, completeVideo);
        FileUtil.del(voideFile);
    }
}
