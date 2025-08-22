package com.acglive.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import com.acglive.annotation.AuthCheck;
import com.acglive.annotation.RecordMessage;
import com.acglive.common.BaseResponse;
import com.acglive.common.ResultUtils;
import com.acglive.constant.CommonConstant;
import com.acglive.model.dto.action.ActionDoRequest;
import com.acglive.model.entity.Action;
import com.acglive.model.enums.MessageTypeEnum;
import com.acglive.model.enums.UserActionTypeEnum;
import com.acglive.model.query.ActionQuery;
import com.acglive.model.vo.UserVO;
import com.acglive.redis.RedisComponent;
import com.acglive.service.ActionService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author cgc
 * @date 2024/12/21
 * @description: 操作接口
 */
@Api(tags = "操作接口")
@RestController
@RequestMapping("/action")
public class ActionController {

    @Resource
    private ActionService actionService;

    @Resource
    private RedisComponent redisComponent;

    @ApiOperation(value = "执行行为")
    @AuthCheck
    @RecordMessage(messageType = MessageTypeEnum.LIKE)
    @PostMapping("/doAction")
    public BaseResponse<Boolean> doAction(@RequestBody ActionDoRequest actionDoRequest, HttpServletRequest request) {
        String token = request.getHeader("token");
        UserVO userVO = redisComponent.getUserVO(token);
        Action action = new Action();
        BeanUtil.copyProperties(actionDoRequest, action);
        action.setUserId(userVO.getId());
        Boolean res = actionService.saveAction(action);
        return ResultUtils.success(res);
    }

    @ApiOperation(value = "获取收藏视频")
    @GetMapping("/loadUserCollection")
    public BaseResponse<Page<Action>> loadUserCollection(@NotEmpty String userId, Integer pageNo, Integer pageSize) {
        ActionQuery actionQuery = new ActionQuery();
        actionQuery.setActionType(UserActionTypeEnum.VIDEO_COLLECT.getValue());
        actionQuery.setUserId(userId);
        actionQuery.setQueryVideo(true);
        actionQuery.setCurrent(pageNo);
        actionQuery.setPageSize(pageSize);
        actionQuery.setSortField("actionTime");
        actionQuery.setSortOrder(CommonConstant.SORT_ORDER_DESC);
        List<Action> record = actionService.findList(actionQuery);
        Page<Action> page = new Page<>();
        page.setSize(pageSize);
        page.setTotal(record.size());
        page.setCurrent(pageNo);
        page.setRecords(record);
        return ResultUtils.success(page);
    }
}
