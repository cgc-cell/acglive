package com.acglive.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.acglive.mapper.SeriesContentMapper;
import com.acglive.model.entity.SeriesContent;
import com.acglive.model.query.SeriesContentQuery;
import com.acglive.service.SeriesContentService;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【seriesContent(视频合集内容表)】的数据库操作Service实现
 * @createDate 2024-12-09 20:54:24
 */
@Service
public class SeriesContentServiceImpl extends ServiceImpl<SeriesContentMapper, SeriesContent>
        implements SeriesContentService {

    @Resource
    private SeriesContentMapper seriesContentMapper;

    @Override
    public List<SeriesContent> findList(SeriesContentQuery seriesContentQuery) {
        return seriesContentMapper.findList(seriesContentQuery);
    }
}




