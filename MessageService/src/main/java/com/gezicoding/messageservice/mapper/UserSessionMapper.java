package com.gezicoding.messageservice.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.messageservice.model.UserSession;
import org.apache.ibatis.annotations.Mapper;

/**
* @author hugin1_1
* @description 针对表【user_session】的数据库操作Mapper
* @createDate 2024-10-17 11:02:09
*/
@Mapper
public interface UserSessionMapper extends BaseMapper<UserSession> {

}




