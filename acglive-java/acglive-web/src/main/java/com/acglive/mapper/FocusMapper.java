package com.acglive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.acglive.model.entity.Focus;
import com.acglive.model.query.FocusQuery;
import com.acglive.model.vo.FocusVO;

import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【focus(关注表)】的数据库操作Mapper
 * @createDate 2024-12-09 20:54:18
 * @Entity generator.domain.Focus
 */
public interface FocusMapper extends BaseMapper<Focus> {

    Integer selectFansCount(@Param("userId") String userId);

    Integer selectFocusCount(@Param("userId") String userId);

    List<FocusVO> selectListByQuery(@Param("query") FocusQuery query);
}




