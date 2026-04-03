package com.gezicoding.momentservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.momentservice.model.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
