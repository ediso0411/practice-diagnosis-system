package com.ediso.practice.interceptor;

import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.LoginUser;
import com.ediso.practice.common.UserContext;
import com.ediso.practice.entity.SysLog;
import com.ediso.practice.mapper.SysLogMapper;
import com.ediso.practice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;

/**
 * 登录校验拦截器：解析 JWT 并写入 UserContext
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysLogMapper sysLogMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || token.trim().isEmpty()) {
            throw new BusinessException(401, "未登录，请先登录");
        }
        LoginUser user = jwtUtil.parse(token);
        UserContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        try {
            // 记录写操作日志（登录、注册及所有非 GET 的 API 请求）
            String method = request.getMethod();
            String uri = request.getRequestURI();
            if (!"GET".equalsIgnoreCase(method) && !"OPTIONS".equalsIgnoreCase(method) && uri.startsWith("/api/")) {
                SysLog log = new SysLog();
                LoginUser user = UserContext.get();
                log.setUserId(user == null ? null : user.getId());
                String handlerName = "";
                if (handler instanceof HandlerMethod) {
                    HandlerMethod hm = (HandlerMethod) handler;
                    handlerName = hm.getBeanType().getSimpleName() + "." + hm.getMethod().getName();
                }
                log.setOperation(method + " " + uri);
                log.setMethod(handlerName);
                String query = request.getQueryString();
                if (query != null && query.length() > 500) {
                    query = query.substring(0, 500);
                }
                log.setParams(query);
                log.setIp(clientIp(request));
                log.setCreateTime(LocalDateTime.now());
                sysLogMapper.insert(log);
            }
        } catch (Exception ignored) {
            // 日志记录失败不影响主流程
        } finally {
            UserContext.clear();
        }
    }

    private String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
