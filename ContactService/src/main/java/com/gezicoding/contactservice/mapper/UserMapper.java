package com.gezicoding.contactservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.contactservice.model.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
