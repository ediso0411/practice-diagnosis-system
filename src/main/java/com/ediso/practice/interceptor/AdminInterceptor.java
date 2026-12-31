package com.ediso.practice.interceptor;

import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.LoginUser;
import com.ediso.practice.common.UserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员权限拦截器：/api/admin/** 仅 ADMIN 可访问
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        LoginUser user = UserContext.get();
        if (user == null || !user.isAdmin()) {
            throw new BusinessException(403, "无权限访问管理员接口");
        }
        return true;
    }
}
