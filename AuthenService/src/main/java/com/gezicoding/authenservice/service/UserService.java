package com.gezicoding.authenservice.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.authenservice.data.common.updateAvatar.UpdateAvatarRequest;
import com.gezicoding.authenservice.data.common.updateAvatar.UpdateAvatarResponse;
import com.gezicoding.authenservice.data.user.login.LoginRequest;
import com.gezicoding.authenservice.data.user.login.LoginResponse;
import com.gezicoding.authenservice.data.user.logincode.LoginCodeRequest;
import com.gezicoding.authenservice.data.user.logincode.LoginCodeResponse;
import com.gezicoding.authenservice.data.user.register.RegisterRequest;
import com.gezicoding.authenservice.data.user.register.RegisterResponse;
import com.gezicoding.authenservice.model.User;

import java.util.List;

/**
* @author Hugin1_1
* @description 针对表【user(用户表)】的数据库操作Service
* @createDate 2026-01-16 23:27:58
*/
public interface UserService extends IService<User> {
    default User getOnly(QueryWrapper<User> queryWrapper, boolean throwEx) {
        queryWrapper.last("limit 1");
        return this.getOne(queryWrapper, throwEx);
    }

    
    /**
     * 查找用户的测试方法
     * @return
     */
    List<User> selectAllUsersToTest();

    /**
     * 用于注册
     * @param request
     * @return
     */
    RegisterResponse register(RegisterRequest request);


    /**
     * 登录
     * @param request
     * @return
     */
    LoginResponse login(LoginRequest request);

    /**
     * 验证码登录
     * 
     */
    LoginCodeResponse loginCode(LoginCodeRequest loginRequest);

    /**
     * 更新头像
     * @param id
     * @param request
     * @return
     */
    UpdateAvatarResponse updateAvatar(String id, UpdateAvatarRequest request);
}
