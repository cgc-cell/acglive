package com.acglive.constant;

/**
 * @author cgc
 * @date 2024/11/24
 * @description: Redis 相关常量
 */
public interface RedisConstant {

    String CHECK_CODE = "ACGLive:checkcode:";

    Integer TIME_1SED = 1000;

    Integer TIME_1MIN = 60 * 1000;

    Integer TIME_1DAY = 24 * 60 * 60 * 1000;

    String TOKEN_WEB = "ACGLive:web:";

    String CATEGORY_LIST = "ACGLive:category:list:";

    String UPLOADING_FILE = "ACGLive:uploading:";

    String SYSTEM_SETTING = "ACGLive:systemSetting:";

    // 视频在线
    String VIDEO_PLAY_ONLINE_COUNT_SUFFIX = "ACGLive:video:play:online:";
    String VIDEO_PLAY_ONLINE_COUNT = VIDEO_PLAY_ONLINE_COUNT_SUFFIX + "count:%s";
    String VIDEO_PLAY_ONLINE_COUNT_USER_SUFFIX = "user:";
    String VIDEO_PLAY_ONLINE_COUNT_USER = VIDEO_PLAY_ONLINE_COUNT_SUFFIX + VIDEO_PLAY_ONLINE_COUNT_USER_SUFFIX + "%s:%s";

    String VIDEO_PLAY_COUNT = "ACGLive:video:playCount:";

    // 热词
    String VIDEO_SEARCH_COUNT = "ACGLive:search:";
}
