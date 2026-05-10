package com.Cuz.controller;

import ch.qos.logback.core.util.StringUtil;
import com.Cuz.pojo.Result;
import com.Cuz.pojo.User;
import com.Cuz.service.UserService;
import com.Cuz.utils.JwtUtil;
import com.Cuz.utils.Md5Util;
import com.Cuz.utils.ThreadLocalUtil;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 注册用户接口
    @PostMapping("/register")
    public Result register(@Pattern(regexp = "^\\S{5,16}$") String username, @Pattern(regexp = "^\\S{5,16}$") String password) {
        // 先查询用户是否存在
        User u = userService.findByUserName(username);
        if (u == null) {
            // 没有占用执行注册的逻辑
            userService.register(username,  password);
            return Result.success();
        } else {
            // 占用的情况
            return Result.error("用户名已占用");
        }
    };
    // 登录接口
    @PostMapping("/login")
    public Result<String> login(@Pattern(regexp = "^\\S{5,16}$") String username, @Pattern(regexp = "^\\S{5,16}$") String password) {
        // 先根据传入的用户名查询用户是否存在
        User user = userService.findByUserName(username);
        if (user == null) {
            return Result.error("用户名不存在");
        }
        // 判断密码是否正确
        if (Md5Util.getMD5String( password).equals(user.getPassword())) {
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", user.getId());
            claims.put("username", user.getUsername());
            String token = JwtUtil.genToken(claims);
            // token存入redis
            ValueOperations<String, String> ops = redisTemplate.opsForValue();
            ops.set(token, token, 1, TimeUnit.HOURS);

            return Result.success(token);
        }
        return Result.error("密码错误");

    }
    // 获取用户信息接口
    @GetMapping("/userInfo")
    public Result<User> userinfo(@RequestHeader(name = "Authorization") String token){
//        Map<String, Object> map = JwtUtil.parseToken(token);
//        String username = (String) map.get("username");
        Map<String, Object> map = ThreadLocalUtil.get();
        User user = userService.findByUserName((String) map.get("username") );
        return Result.success(user);
    }

    // 更新用户信息
    @PutMapping("/update")
    public Result update(@RequestBody @Validated User user) {
        userService.update(user);
        return Result.success();
    }
    // 更新用户头像
    @PatchMapping("/updateAvatar")
    public Result updateAvatar(@RequestParam String avatar) {
        userService.updateAvatar(avatar);
        return Result.success();
    }
    // 修改用户密码
    @PatchMapping("/updatePwd")
    public Result updatePwd(@RequestBody Map<String, String> params, @RequestHeader("Authorization") String token) {
        // 校验参数
        String oldPwd = params.get("old_pwd");
        String newPwd = params.get("new_pwd");
        String rePwd = params.get("re_pwd");
        if (!StringUtils.hasLength(oldPwd) || !StringUtils.hasLength(newPwd) || !StringUtils.hasLength(rePwd)) {
            // 如果这三个参数都没有填写就提示用户错误
            return Result.error("未填写必要参数!");
        }
        // 原密码是否正确
        Map<String, Object> map = ThreadLocalUtil.get();
        String userName = (String) map.get("username");
        User loginedUser = userService.findByUserName(userName);// 获取用户
        // 密码比对
        if (!loginedUser.getPassword().equals(Md5Util.getMD5String(oldPwd))) {
            return Result.error("原密码错误!");
        }
        if (!newPwd.equals(rePwd)) {
            return Result.error("两次输入的密码不一致!");
        }
        userService.updatePwd(newPwd);
        //删除对应的redis中存储的token
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        ops.getOperations().delete(token);
        return Result.success();
    }
}
