package com.Cuz;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@SpringBootTest
public class JwtTest {
    // 获取token
    @Test
    public void testJwt() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", "Cuz");
        String token = JWT.create().withClaim("username", claims)
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))// 过期时间
                .sign(Algorithm.HMAC256("secret"));
        System.out.println(token);
    }
    // 测试解析token
    @Test
    public void testParseJwt() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VybmFtZSI6eyJ1c2VybmFtZSI6IkN1eiJ9LCJleHAiOjE3NzgzMTg2ODd9.-eXMp5V4snxz1BQG08t7S5ABvcbaV1_YwbrKfs9po44";
        JWTVerifier secret = JWT.require(Algorithm.HMAC256("secret")).build();
        secret.verify( token); // 解析后JWT验证成功
    }
    }


