package com.gezicoding.contactservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.contactservice.model.User;
import com.gezicoding.contactservice.data.searhuser.SearchUserRequest;
import com.gezicoding.contactservice.data.searhuser.SearchUserResponse;

/**
 * 用户服务（模板：在此扩展业务方法）
 */
public interface UserService extends IService<User> {
    SearchUserResponse searchUser(SearchUserRequest request);
}
