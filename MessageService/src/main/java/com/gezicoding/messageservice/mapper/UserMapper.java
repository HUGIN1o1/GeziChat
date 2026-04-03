package com.gezicoding.messageservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.messageservice.model.User;
import org.apache.ibatis.annotations.Mapper;

/**
* @author hugin1_1
* @description 针对表【user(用户表)】的数据库操作Mapper
* @createDate 2024-10-17 14:21:28
* @Entity 
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {

}




