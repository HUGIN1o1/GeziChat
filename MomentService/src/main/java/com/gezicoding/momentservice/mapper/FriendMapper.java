package com.gezicoding.momentservice.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.momentservice.model.Friend;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FriendMapper extends BaseMapper<Friend> {


    /**
     * 查询某用户的好友 userId 列表（status=1）
     */
    List<Long> getFriendIds(@Param("userId") Long userId);
}
