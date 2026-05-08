package com.Cuz.controller;

import com.Cuz.pojo.Result;
import com.Cuz.pojo.User;
import com.Cuz.service.UserService;
import com.Cuz.utils.JwtUtil;
import com.Cuz.utils.Md5Util;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;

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
            return Result.success(token);
        }
        return Result.error("密码错误");

    }

}
