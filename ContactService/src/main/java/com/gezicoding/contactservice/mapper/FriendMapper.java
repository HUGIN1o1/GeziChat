package com.gezicoding.contactservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.contactservice.model.Friend;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FriendMapper extends BaseMapper<Friend> {
    public Friend selectFriendship(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
