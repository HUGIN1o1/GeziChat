package com.gezicoding.contactservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.contactservice.mapper.FriendMapper;
import com.gezicoding.contactservice.mapper.UserMapper;
import com.gezicoding.contactservice.mapper.UserSessionMapper;
import com.gezicoding.contactservice.model.Friend;
import com.gezicoding.contactservice.model.User;
import com.gezicoding.contactservice.service.UserService;
import com.gezicoding.contactservice.constant.FriendServiceConstants;
import com.gezicoding.contactservice.data.searhuser.SearchUserRequest;
import com.gezicoding.contactservice.data.searhuser.SearchUserResponse;
import com.gezicoding.contactservice.exception.ServiceException;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private FriendMapper friendMapper;

    @Autowired
    private UserSessionMapper userSessionMapper;

    @Override
    public SearchUserResponse searchUser(SearchUserRequest request) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", request.getPhone());

        User user = this.getOne(queryWrapper);
        if (user == null) {
            throw new ServiceException(FriendServiceConstants.USER_NOT_EXIST);
        }
        validateFrinedUser(user);
        SearchUserResponse response = new SearchUserResponse()
        .setUserUuid(String.valueOf(user.getUserId()))
        .setNickname(user.getUserName())
        .setAvatar(user.getAvatar())
        .setEmail(user.getEmail())
        .setPhone(user.getPhone())
        .setSignature(user.getSignature())
        .setGender(user.getGender());
        // 查一下用户会话关系，是不是在同一个session里存在过
        populateSessionId(Long.valueOf(request.getUserUuid()), user.getUserId(), response);
        populateFriendStatus(Long.valueOf(request.getUserUuid()), user.getUserId(), response);

        return response;
    }


    /**
     * 查询该用户会话关系，然后返回sessionId
     * @param requestUserId
     * @param userId
     * @param response
     */
    private void populateSessionId(Long requestUserId, Long userId, SearchUserResponse response) {
        List<Long> commonSessionIds = userSessionMapper.findCommonSingleChatSessionIds(requestUserId, userId);
        if (commonSessionIds == null ||commonSessionIds.isEmpty()) {
            response.setSessionId(null);
        } else {
            response.setSessionId(String.valueOf(commonSessionIds.get(0)));
        }
    }

    /**
     * 查询该友情关系，然后返回状态
     * @param requestUserId
     * @param userId
     * @param response
     */
    private void populateFriendStatus(Long requestUserId, Long userId, SearchUserResponse response) {
        // 查询该友情关系，然后返回状态
        Friend friend = friendMapper.selectFriendship(requestUserId, userId);
        if (friend != null) {
            response.setStatus(friend.getStatus());
        } else {
            response.setStatus(FriendServiceConstants.FRIEND_STATUS_NON_FRIEND);
        }
    }


    /**
     * 验证用户状态
     * @param friendUser
     */
    private void validateFrinedUser(User friendUser) {
        switch (friendUser.getStatus()) {
            case FriendServiceConstants.USER_STATUS_BANNED:
                throw new ServiceException(FriendServiceConstants.USER_BANNED);
            case FriendServiceConstants.USER_STATUS_DELETED:
                throw new ServiceException(FriendServiceConstants.USER_DELETED);
            default:
                break;
        }
    }
}
