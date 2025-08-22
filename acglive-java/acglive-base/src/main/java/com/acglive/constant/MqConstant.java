package com.acglive.constant;

/**
 * @author cgc
 * @date 2024/11/29
 * @description: 消息队列常量
 */
public interface MqConstant {
    // 视频转码队列
    String TRANSFER_VIDEO_QUEUE = "transfer_video_queue";
    // 删除文件队列
    String DEL_VIDEO_QUEUE = "del_video_queue";
    // 消息队列
    String NEWS_QUEUE = "news_queue";
}
