package com.acglive.aop;

import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import com.acglive.annotation.AuthCheck;
import com.acglive.common.HttpStatusCode;
import com.acglive.exception.BusinessException;
import com.acglive.model.enums.UserRoleEnum;
import com.acglive.model.vo.UserVO;
import com.acglive.redis.RedisComponent;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author cgc
 * @date 2024/11/26
 * @description: 权限校验 AOP
 */
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private RedisComponent redisComponent;

    /**
     * 执行拦截
     *
     * @param joinPoint
     * @param authCheck
     * @return
     */
    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        String mustRole = authCheck.mustRole();
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        // 当前登录用户
        UserVO userVO = redisComponent.getUserVO(request.getHeader("token"));
        // 必须有该权限才通过
        if (StringUtils.isNotBlank(mustRole)) {
            if (userVO == null) {
                throw new BusinessException(HttpStatusCode.NOT_LOGIN_ERROR);
            }
            UserRoleEnum mustUserRoleEnum = UserRoleEnum.getEnumByValue(mustRole);
            if (mustUserRoleEnum == null) {
                throw new BusinessException(HttpStatusCode.NO_AUTH_ERROR);
            }
            String userRole = userVO.getUserRole();
            // 如果被封号，直接拒绝
            if (UserRoleEnum.BAN.equals(mustUserRoleEnum)) {
                throw new BusinessException(HttpStatusCode.NO_AUTH_ERROR);
            }
            // 必须有管理员权限
            if (UserRoleEnum.ADMIN.equals(mustUserRoleEnum)) {
                if (!mustRole.equals(userRole)) {
                    throw new BusinessException(HttpStatusCode.NO_AUTH_ERROR);
                }
            }
        }
        // 通过权限校验，放行
        return joinPoint.proceed();
    }
}
