package com.acglive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.acglive.model.entity.Danmu;
import com.acglive.model.query.DanmuQuery;

import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【danmu(弹幕表)】的数据库操作Mapper
 * @createDate 2024-12-07 12:13:14
 * @Entity generator.domain.Danmu
 */
public interface DanmuMapper extends BaseMapper<Danmu> {

    List<Danmu> selectList(@Param("query") DanmuQuery query);

    Integer selectCount(@Param("query") DanmuQuery query);
}




