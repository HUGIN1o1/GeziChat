package com.gezicoding.messageservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gezicoding.messageservice.model.Friend;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FriendMapper extends BaseMapper<Friend> {
    /**
     * 检查好友关系
     *
     * @param userId   用户id
     * @param friendId 朋友id
     * @return 存在且 status=1 时返回记录，否则 null
     */
    Friend selectFriendship(@Param("userId") Long userId, @Param("friendId") Long friendId);
}