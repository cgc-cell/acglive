package com.acglive.controller;
import com.acglive.api.consumer.VideoFilePostClient;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.config.OSSConfig;
import com.acglive.model.entity.VideoFilePost;
import com.acglive.oss.OSSComponent;
import com.aliyun.oss.OSSClient;
import com.aliyun.sts20150401.models.AssumeRoleResponse;
import com.aliyun.sts20150401.models.AssumeRoleResponseBody;
import com.aliyun.tea.TeaException;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.acglive.oss.OSSUtil.generateExpiration;
import static com.acglive.oss.OSSUtil.hmacsha256;

@Slf4j
@RestController
@RequestMapping("/aliyun/oss")
public class OSSController {
    @Resource
    private OSSComponent ossComponent;
    @Resource
    private VideoFilePostClient videoFilePostClient;
    @GetMapping("/policy")
    public BaseResponse<Map<String, String>> getPolicy() throws Exception {
        return ResultUtils.success(ossComponent.getPolicy());
    }
    @GetMapping("/getSignature4Upload")
    public BaseResponse<Map<String, String>> getPostSignatureForOssUpload() throws Exception {
        return ResultUtils.success(ossComponent.getPostSignatureForOssUpload());
    }

}