package com.Cuz.interceptors;

import com.Cuz.utils.JwtUtil;
import com.Cuz.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

// 令牌拦截器
@Component // 添加IOC到容器中
public class LoginInterceptor implements HandlerInterceptor {
    // preHandle是请求之前的需要做的操作
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取令牌
        String token = request.getHeader("Authorization");
        try {
            Map<String, Object> claims = JwtUtil.parseToken(token);
            // 解析成功就直接放行
            ThreadLocalUtil.set(claims);
            return true;
        } catch (Exception e){
            response.setStatus(401);
            // 不放行
            return false;
        }
    }
   // 请求处理之后，返回数据之前需要做的操作
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 当请求完成之后清空线程变量
        ThreadLocalUtil.remove();
    }
}
