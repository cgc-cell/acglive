package com.acglive.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.acglive.model.entity.Action;
import com.acglive.model.query.ActionQuery;

import java.util.List;

/**
 * @author fangyuan
 * @description 针对表【action(用户行为 点赞、评论)】的数据库操作Service
 * @createDate 2024-12-07 12:13:10
 */
public interface ActionService extends IService<Action> {

    Boolean saveAction(Action action);

    List<Action> findList(ActionQuery actionQuery);

    List<Action> findListByParam(String videoId, String userId, List<Integer> types);
}
