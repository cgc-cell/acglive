package com.acglive.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.acglive.model.dto.user.UserChangeStatusRequest;
import com.acglive.model.dto.user.UserLoadRequest;
import com.acglive.model.dto.user.UserLoginRequest;
import com.acglive.model.dto.user.UserRegisterRequest;
import com.acglive.model.entity.User;
import com.acglive.model.vo.UserVO;

/**
 * @author fangyuan
 * @description 针对表【user(用户表)】的数据库操作Service
 * @createDate 2024-11-24 22:14:25
 */
public interface UserService extends IService<User> {

    Boolean register(UserRegisterRequest userRegisterRequest);

    UserVO login(UserLoginRequest userLoginRequest, String ip);

    UserVO getUserDetailInfo(String currentUserId, String userId);

    Boolean updateUserInfo(User user, UserVO tokenUserInfo);

    Boolean changeStatus(UserChangeStatusRequest userChangeStatusRequest);

    Integer updateCoinCount(String userId, Integer changeCount);

    QueryWrapper<User> getQueryWrapper(UserLoadRequest userLoadRequest);

}
