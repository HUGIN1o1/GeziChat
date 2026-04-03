package com.gezicoding.authenservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.authenservice.model.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
* @author 戈梓闻
* @description 针对表【user(用户表)】的数据库操作Mapper
* @createDate 2026-01-16 23:27:58
* @Entity generator.domain.User
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {
    List<User> selectAllUsers();
}




