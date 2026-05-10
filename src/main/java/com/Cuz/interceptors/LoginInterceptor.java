package com.Cuz.interceptors;

import com.Cuz.utils.JwtUtil;
import com.Cuz.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

// 令牌拦截器
@Component // 添加IOC到容器中
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired
    private StringRedisTemplate redisTemplate;


    // preHandle是请求之前的需要做的操作
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取令牌
        String token = request.getHeader("Authorization");
        try {
            Map<String, Object> claims = JwtUtil.parseToken(token);
            // 从redis中获取存入的token进行比对
            ValueOperations<String, String> ops = redisTemplate.opsForValue();
            String RedisToken = ops.get(token);
            if (RedisToken == null) {
                // token被删除说明已经失效了
                throw new RuntimeException("令牌已失效");
            }

            // 解析成功就直接放行
            ThreadLocalUtil.set(claims);
            return true;
        } catch (Exception e){
            response.setStatus(401);
            // 不放行
            return false;
        }
    }
    // 当用户修改密码的时候旧的token会仍然有效，此时我们只需要判断token是否存在，来判断该令牌是否有效



   // 请求处理之后，返回数据之前需要做的操作
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 当请求完成之后清空线程变量
        ThreadLocalUtil.remove();
    }
}
