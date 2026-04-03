package com.gezicoding.authenservice.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.authenservice.constant.ErrorEnum;
import com.gezicoding.authenservice.constant.RegisterCommon;
import com.gezicoding.authenservice.data.common.updateAvatar.UpdateAvatarRequest;
import com.gezicoding.authenservice.data.common.updateAvatar.UpdateAvatarResponse;
import com.gezicoding.authenservice.data.user.login.LoginRequest;
import com.gezicoding.authenservice.data.user.login.LoginResponse;
import com.gezicoding.authenservice.data.user.logincode.LoginCodeRequest;
import com.gezicoding.authenservice.data.user.logincode.LoginCodeResponse;
import com.gezicoding.authenservice.data.user.register.RegisterRequest;
import com.gezicoding.authenservice.data.user.register.RegisterResponse;
import com.gezicoding.authenservice.exception.CodeException;
import com.gezicoding.authenservice.exception.DataBaseException;
import com.gezicoding.authenservice.exception.UserException;
import com.gezicoding.authenservice.model.User;
import com.gezicoding.authenservice.mapper.UserMapper;
import com.gezicoding.authenservice.service.UserService;
import com.gezicoding.authenservice.utils.JwtUtils;
import com.gezicoding.authenservice.utils.NickName;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.ArrayList;
import java.util.List;

/**
* @author Hugin1_1
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2026-01-16 23:27:58
*/
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<User> selectAllUsersToTest() {
        List<User> list = new ArrayList<>();
        list.add(this.getById(1L));
        return list;
    }

    /**
     * 用户注册
     * @param request
     * @return
     */
    @Override
    public RegisterResponse register(RegisterRequest request) {
        String phone  = request.getPhone();
        String password = request.getPassword();

        boolean registered = isRegister(phone);
        if (registered) {
            throw new UserException(ErrorEnum.REGINTER_ERROR, "已经注册过该手机号码");
        }
        // 查询redis内 code == redis code
        // 验证码是否通过，抛出异常
        String s = redisTemplate.opsForValue().get(RegisterCommon.REGISTER_CODE + phone);
        if (s == null || !s.equals(request.getCode())) {
            throw new UserException(ErrorEnum.LOGIN_ERROR);
        }

        // 生成用户id, 雪花算法生成唯一id
        Snowflake snowflake = IdUtil.getSnowflake(1,1);
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        User regisUser = new User().setUserId(snowflake.nextId())
                .setPassword(encryptedPassword)
                .setPhone(phone)
                .setUserName(NickName.generateNickName());
        boolean saved = this.save(regisUser);
        if (!saved) {
            throw new DataBaseException(ErrorEnum.DATABASE_ERROR, "数据存储异常");
        }

        return new RegisterResponse().setPhone(phone);
    }

    /**
     * 判断是否注册过
     * @param phone
     * @return Boolean
     */
    private boolean isRegister(String phone) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        long count = this.count(queryWrapper);
        return count > 0;
    }


    /**
     * 登录
     * @param request
     * @return
     */
    @Override
    public LoginResponse login(LoginRequest request) {

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", request.getPhone());
        User user = this.getOnly(queryWrapper, true);
        String encryptedPassword = DigestUtils.md5DigestAsHex(request.getPassword().getBytes());
        if (user == null || !user.getPassword().equals(encryptedPassword)){
            throw new UserException(ErrorEnum.LOGIN_ERROR);
        }
        LoginResponse response = new LoginResponse();
        BeanUtil.copyProperties(user, response);
        response.setUserId(user.getUserId().toString());
        response.setToken(JwtUtils.genJwt(String.valueOf(user.getUserId())));
        return response;
    }


    /**
     * 验证码登录
     * @param loginRequest 
     */
    @Override
    public LoginCodeResponse loginCode(LoginCodeRequest request) {
        
        // 得到登录验证码
        String vertifyCode = redisTemplate.opsForValue().get(
            RegisterCommon.REGISTER_CODE + request.getPhone()
        );
        if (vertifyCode == null || !vertifyCode.equals(request.getCode())) {
            throw new CodeException(ErrorEnum.LOGIN_CODE_ERROR);
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", request.getPhone());
        User user = getOnly(queryWrapper, true);

        if (user == null) {
            throw new UserException(ErrorEnum.LOGIN_ERROR);
        }

        LoginCodeResponse response = new LoginCodeResponse();
        BeanUtil.copyProperties(user, response);

        response.setUserId(user.getUserId().toString());
        response.setToken(JwtUtils.genJwt(String.valueOf(user.getUserId())));

        return response;
    }

    @Override
    public UpdateAvatarResponse updateAvatar(String id, UpdateAvatarRequest request) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", Long.valueOf(id));
        User user = this.getOnly(wrapper, true);
        if (user == null) {
            throw new UserException(ErrorEnum.NOT_USER_ERROR);
        }
        user.setAvatar(request.getAvatarUrl());
        boolean isUpdated = this.updateById(user);
        if (!isUpdated) {
            throw new DataBaseException(ErrorEnum.DATABASE_ERROR);
        }
        UpdateAvatarResponse response = new UpdateAvatarResponse();
        // 返回response信息
        BeanUtil.copyProperties(user, response);
        return response;
    }
}




