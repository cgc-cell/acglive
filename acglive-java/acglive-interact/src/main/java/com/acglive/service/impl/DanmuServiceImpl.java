package com.acglive.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Service;
import com.acglive.api.consumer.VideoClient;
import com.acglive.common.HttpStatusCode;
import com.acglive.constant.UserConstant;
import com.acglive.exception.BusinessException;
import com.acglive.mapper.DanmuMapper;
import com.acglive.model.entity.Danmu;
import com.acglive.model.entity.Video;
import com.acglive.model.enums.SearchOrderTypeEnum;
import com.acglive.model.enums.UserActionTypeEnum;
import com.acglive.model.query.DanmuQuery;
import com.acglive.service.DanmuService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【danmu(弹幕表)】的数据库操作Service实现
 * @createDate 2024-12-07 12:13:14
 */
@Service
public class DanmuServiceImpl extends ServiceImpl<DanmuMapper, Danmu>
        implements DanmuService {

    @Resource
    private DanmuMapper danmuMapper;

    @Resource
    private VideoClient videoClient;

    @GlobalTransactional(rollbackFor = Exception.class)
    @Override
    public void saveDanmu(Danmu danmu) {
        Video video = videoClient.selectById(danmu.getVideoId());
        if (video == null) {
            throw new BusinessException(HttpStatusCode.NOT_FOUND_ERROR, "该视频不存在");
        }
        if (video.getInteraction() != null && video.getInteraction().contains(UserConstant.ONE.toString())) {
            throw new BusinessException(HttpStatusCode.OPERATION_ERROR, "该 UP 主已关闭弹幕");
        }
        this.save(danmu);
        videoClient.updateCountInfo(danmu.getVideoId(), UserActionTypeEnum.VIDEO_DANMU.getField(), 1);
        // 更新 ES 弹幕数量
        videoClient.updateDocCount(danmu.getVideoId(), SearchOrderTypeEnum.VIDEO_DANMU, 1);
    }

    @Override
    public Boolean deleteDanmu(String userId, Integer danmuId) {
        Danmu danmu = this.getById(danmuId);
        if (danmu == null) {
            throw new BusinessException(HttpStatusCode.NOT_FOUND_ERROR);
        }
        Video video = videoClient.selectById(danmu.getVideoId());
        if (video == null) {
            throw new BusinessException(HttpStatusCode.NOT_FOUND_ERROR);
        }
        if (userId != null && !video.getUserId().equals(userId)) {
            throw new BusinessException(HttpStatusCode.OPERATION_ERROR);
        }
        return this.removeById(danmuId);
    }

    @Override
    public List<Danmu> selectListByParam(DanmuQuery danmuQuery) {
        return danmuMapper.selectList(danmuQuery);
    }
}




