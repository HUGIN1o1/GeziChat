package com.gezicoding.authenservice.utils;

import com.alibaba.druid.util.StringUtils;
import com.gezicoding.authenservice.constant.ConfigEnum;
import com.gezicoding.authenservice.constant.TimeOutEnum;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.time.Duration;
import java.util.Date;

/**
 * @description: Jwt工具类
 * @author：Hugin1_1
 * @email：hugin1_1@sina.com
 * @date: 2025/12/5
 */
public class JwtUtils {

    // 过期时间：2小时
    private static final Duration EXPIRATION 
                    = Duration.ofHours(TimeOutEnum.JWT_TIME_OUT.getTimeOut());



    /**
     * 生成JWT Token
     * @param userId 用户ID
     * @return JWT Token字符串
     */
    public static String genJwt(String userId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION.toMillis());

        return Jwts.builder()
                .setSubject(userId)           // 新API: subject() 替代 setSubject()
                .setIssuedAt(now)            // 新API: issuedAt() 替代 setIssuedAt()
                .setExpiration(expiryDate)   // 新API: expiration() 替代 setExpiration()
                .signWith(SignatureAlgorithm.HS512,ConfigEnum.JWT_SECRET_KEY.getValue())     // 新API: 直接传入 SecretKey
                .compact();
    }

    // 解析jwt
    public static Claims parse(String token) throws JwtException {
        if (StringUtils.isEmpty(token)){
            throw new JwtException("token 为空");
        }

        // 这个Claims对象包含了许多属性，比如签发时间、过期时间以及存放的数据等
        Claims claims = null;
        // 解析失败了会抛出异常，所以我们要捕捉一下。token过期、token非法都会导致解析失败
        claims = Jwts.parser()
                .setSigningKey(ConfigEnum.JWT_SECRET_KEY.getValue()) // 设置秘钥
                .parseClaimsJws(token)
                .getBody();

        return claims;
    }


}
