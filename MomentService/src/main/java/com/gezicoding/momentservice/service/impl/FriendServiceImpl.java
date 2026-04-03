package com.gezicoding.momentservice.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.momentservice.mapper.FriendMapper;
import com.gezicoding.momentservice.model.Friend;
import com.gezicoding.momentservice.service.FriendService;
import org.springframework.stereotype.Service;

@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements FriendService {

    @Override
    public List<Long> getFriendIdsByUserId(Long userId) {
        return baseMapper.getFriendIds(userId);
    }
}
