package com.acglive.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.BucketReferer;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Configuration
public class OSSConfig {

    @Value("${aliyun.oss.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret}")
    private String accessKeySecret;

    @Getter
    @Value("${aliyun.oss.stsEndpoint:sts.cn-chengdu.aliyuncs.com}")
    private String stsEndpoint;


    @Getter
    @Value("${aliyun.oss.ossEndpoint:https://oss-cn-chengdu.aliyuncs.com}")
    private String ossEndpoint;

    @Getter
    @Value("${aliyun.oss.stsRoleARN}")
    private String stsRoleARN;

    //OSS基础信息 替换为实际的 bucket 名称、 region-id、host。
    @Getter
    @Value("${aliyun.oss.bucket}")
    private String bucket;
    @Getter
    @Value("${aliyun.oss.video_bucket:acglive-video}")
    private String videoBucket;
    @Getter
    @Value("${aliyun.oss.region:cn-chengdu}")
    private String region;
    @Getter
    @Value("${aliyun.oss.host:http://acglive.oss-cn-chengdu.aliyuncs.com}")
    private String host;
    // 设置上传回调URL（即回调服务器地址），必须为公网地址。用于处理应用服务器与OSS之间的通信，OSS会在文件上传完成后，把文件上传信息通过此回调URL发送给应用服务器。
    //限定上传到OSS的文件前缀。
    @Getter
    @Value("${aliyun.oss.upload_dir:video/}")
    private String upload_dir;

    //指定过期时间，单位为秒。
    @Getter
    @Value("${aliyun.oss.expire_time:900}")
    Long expire_time;
    @Value("${aliyun.oss.referer:http://localhost:3000,http://localhost:5173}")
    String referer;

    @Bean
    public OSS ossClient(){
        OSS client= new OSSClientBuilder().build(ossEndpoint, accessKeyId, accessKeySecret);

        List<String> refererList = new ArrayList<>(Arrays.asList(referer.split(",")));
        // 添加Referer白名单。Referer参数支持通配符星号（*）和问号（?）。
        refererList.add("http://www.aliyun.com");
        refererList.add("https://www.aliyun.com");
        // refererList.add("http://www.help.aliyun.com");
        // refererList.add("http://www.?.aliyuncs.com");
        // 设置存储空间Referer列表。设为true表示Referer字段允许为空，设为false表示Referer字段不允许为空。
        BucketReferer br = new BucketReferer(false, refererList);
        client.setBucketReferer(videoBucket, br);
        return client;
    }
    @Bean
    //初始化STS Client
    public com.aliyun.sts20150401.Client stsClient() throws Exception {
        // 工程代码泄露可能会导致 AccessKey 泄露，并威胁账号下所有资源的安全性。以下代码示例仅供参考。
        // 建议使用更安全的 STS 方式。
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
                // 必填，请确保代码运行环境设置了环境变量 OSS_ACCESS_KEY_ID。
                .setAccessKeyId(accessKeyId)
                // 必填，请确保代码运行环境设置了环境变量 OSS_ACCESS_KEY_SECRET。
                .setAccessKeySecret(accessKeySecret);
        // Endpoint 请参考 https://api.aliyun.com/product/Sts
        config.endpoint = stsEndpoint;
        return new com.aliyun.sts20150401.Client(config);
    }

}
