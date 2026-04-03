package com.gezicoding.authenservice.controller;

import com.gezicoding.authenservice.common.Result;
import com.gezicoding.authenservice.data.common.updateAvatar.UpdateAvatarRequest;
import com.gezicoding.authenservice.data.common.updateAvatar.UpdateAvatarResponse;
import com.gezicoding.authenservice.data.user.login.LoginRequest;
import com.gezicoding.authenservice.data.user.login.LoginResponse;
import com.gezicoding.authenservice.data.user.logincode.LoginCodeRequest;
import com.gezicoding.authenservice.data.user.logincode.LoginCodeResponse;
import com.gezicoding.authenservice.data.user.register.RegisterRequest;
import com.gezicoding.authenservice.data.user.register.RegisterResponse;
import com.gezicoding.authenservice.service.UserService;
import com.gezicoding.authenservice.utils.JwtUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletRequest;
import javax.validation.Valid;

/**
 * @description: UserCntroller
 * @author：戈梓闻 邮箱：hugin1_1@sina.com
 * @date: 2026/1/16
 */
@RestController
@RequestMapping("/api/v1/user")
@Slf4j
public class UserController {


    /**
     * 
     */
    @Autowired
    private UserService userService;


    @PostMapping(path = "/register")
    public Result<RegisterResponse> register(@RequestBody RegisterRequest request, ServletRequest servletRequest) {
        RegisterResponse registerResponse = userService.register(request);
        return Result.Ok(registerResponse);
    }

    @PostMapping(path = "/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return Result.Ok(response);
    }

    @PostMapping(path = "/logincode")
    public Result<LoginCodeResponse> logincode(@RequestBody LoginCodeRequest request){
        LoginCodeResponse response = userService.loginCode(request);
        return Result.Ok(response);
    }

    @PostMapping(path = "/avatar")
    public Result<UpdateAvatarResponse> updateAvatar(@Valid @RequestBody UpdateAvatarRequest request,
                                                     @RequestHeader String Authorization) throws Exception {
        String id = JwtUtils.parse(Authorization).getSubject();
        UpdateAvatarResponse response = userService.updateAvatar(id, request);
        return Result.Ok(response);
    }

    
}
