package com.gezicoding.contactservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.contactservice.constant.ConfigEnum;
import com.gezicoding.contactservice.constant.FriendServiceConstants;
import com.gezicoding.contactservice.constant.SessionType;
import com.gezicoding.contactservice.data.BlockFriend.BlockFriendRequest;
import com.gezicoding.contactservice.data.BlockFriend.BlockFriendResponse;
import com.gezicoding.contactservice.data.DeleteFriend.DeleteFriendRequest;
import com.gezicoding.contactservice.data.DeleteFriend.DeleteFriendResponse;
import com.gezicoding.contactservice.data.FriendDetails.FriendDetailRequest;
import com.gezicoding.contactservice.data.FriendDetails.FriendDetailResponse;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyResponse;
import com.gezicoding.contactservice.data.pushNotification.NewSessionNotification;
import com.gezicoding.contactservice.exception.ServiceException;
import com.gezicoding.contactservice.mapper.ApplyFriendMapper;
import com.gezicoding.contactservice.mapper.FriendMapper;
import com.gezicoding.contactservice.mapper.SessionMapper;
import com.gezicoding.contactservice.mapper.UserSessionMapper;
import com.gezicoding.contactservice.model.ApplyFriend;
import com.gezicoding.contactservice.model.Friend;
import com.gezicoding.contactservice.model.Session;
import com.gezicoding.contactservice.model.User;
import com.gezicoding.contactservice.model.UserSession;
import com.gezicoding.contactservice.service.FriendService;
import com.gezicoding.contactservice.service.PushService;
import com.gezicoding.contactservice.service.UserService;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements FriendService {

    private Snowflake snowflake = IdUtil.getSnowflake(
        Integer.parseInt(ConfigEnum.WORKED_ID.getValue()), 
        Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue()));

    @Autowired
    private UserService userService;

    @Autowired
    private ApplyFriendMapper applyFriendMapper;

    @Autowired
    private PushService pushService;

    @Autowired
    private SessionMapper sessionMapper;

    @Autowired
    private UserSessionMapper userSessionMapper;

    @Override
    public ModifyApplyResponse addFriend(Long userId, Long friendId) throws Exception {
        User user = userService.getById(userId);
        User applicant = userService.getById(friendId);

        createFriendRelations(userId, friendId);
        Long sessionId = createSession(userId, friendId);
        createUserSessions(userId, friendId, sessionId);
        sendPushNotification(user, friendId, sessionId);

        return buildModifyFriendApplicationResponse(applicant, sessionId);
    }

    
    private ModifyApplyResponse buildModifyFriendApplicationResponse(User applicant, Long sessionId) {
        ModifyApplyResponse response = new ModifyApplyResponse();
        response.setUserId(String.valueOf(applicant.getUserId()));
        response.setSessionId(String.valueOf(sessionId));
        response.setSessionType(SessionType.SINGLE.getValue());
        response.setSessionName(applicant.getUserName());
        response.setAvatar(applicant.getAvatar());
        return response;
    }


    private void sendPushNotification(User recipient, Long friendId, Long sessionId) throws Exception {
        NewSessionNotification notification = new NewSessionNotification();
        notification.setUserId(String.valueOf(recipient.getUserId()));
        notification.setSessionId(String.valueOf(sessionId));
        notification.setSessionType(SessionType.SINGLE.getValue());
        notification.setSessionName(recipient.getUserName());
        notification.setAvatar(recipient.getAvatar());

        pushService.pushNewSession(friendId, notification);
    }


    
    private void createFriendRelations(Long userId, Long friendId) {
        Friend friend1 = new Friend();
        friend1.setId(snowflake.nextId());
        friend1.setUserId(userId);
        friend1.setFriendId(friendId);
        friend1.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        Friend friend2 = new Friend();
        friend2.setId(snowflake.nextId());
        friend2.setUserId(friendId);
        friend2.setFriendId(userId);
        friend2.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        boolean save1 = this.save(friend1);
        boolean save2 = this.save(friend2);

        if (!save1 || !save2) {
            throw new ServiceException(FriendServiceConstants.ADD_FRIEND_FAILED);
        }
    }

    private void createUserSessions(Long userId, Long friendId, Long sessionId) {
        UserSession userSession1 = new UserSession();
        userSession1.setId(snowflake.nextId());
        userSession1.setUserId(userId);
        userSession1.setSessionId(sessionId);
        userSession1.setRole(FriendServiceConstants.USER_ROLE_NORMAL);
        userSession1.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        UserSession userSession2 = new UserSession();
        userSession2.setId(snowflake.nextId());
        userSession2.setUserId(friendId);
        userSession2.setSessionId(sessionId);
        userSession2.setRole(FriendServiceConstants.USER_ROLE_NORMAL);
        userSession2.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        int userSessionSaved1 = userSessionMapper.insert(userSession1);
        int userSessionSaved2 = userSessionMapper.insert(userSession2);
        if (userSessionSaved1 <= 0 || userSessionSaved2 <= 0) {
            throw new ServiceException(FriendServiceConstants.CREATE_USER_SESSION_FAILED);
        }
    }

    private Long createSession(Long userId, Long friendId) {
        Long sessionId = snowflake.nextId();
        Session session = new Session();
        session.setId(sessionId);
        session.setName(FriendServiceConstants.EMPTY_STRING);
        session.setType(SessionType.SINGLE.getValue());
        session.setStatus(FriendServiceConstants.FRIEND_STATUS_ACTIVE);

        int sessionSaved = sessionMapper.insert(session);
        if (sessionSaved <= 0) {
            throw new ServiceException(FriendServiceConstants.CREATE_SESSION_FAILED);
        }
        return sessionId;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteFriendResponse deleteFriend(DeleteFriendRequest request) throws Exception {
        Long userId = request.getUserUuid();
        Long friendId = request.getReceiveUserUuid();

        deleteApplyFriendRecords(userId, friendId);
        deleteFriendRecords(userId, friendId);
        deleteSessionRecords(userId, friendId);

        return new DeleteFriendResponse().setMessage("删除好友成功");
    }


    /**
     * 删除所有地单聊记录会话记录
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return void
     */
    private void deleteSessionRecords(Long userId, Long friendId) {
        MPJLambdaWrapper<Session> wrapper = new MPJLambdaWrapper<Session>()
                .select(Session::getId)
                .eq(Session::getType, 1)
                .ne(Session::getStatus, 2)
                .leftJoin(UserSession.class, UserSession::getSessionId, Session::getId)
                .leftJoin(UserSession.class, UserSession::getSessionId, Session::getId)
                .eq("t1.user_id", userId)
                .eq("t2.user_id", friendId);

        List<Session> sessions = sessionMapper.selectJoinList(Session.class, wrapper);
        ArrayList<Long> sessionIdList = new ArrayList<>();

        for(Session session: sessions){
            sessionIdList.add(session.getId());
        }

        if(!sessions.isEmpty()){
            QueryWrapper<UserSession> userSessionQueryWrapper = new QueryWrapper<>();
            userSessionQueryWrapper.in("session_id", sessionIdList);

            userSessionMapper.delete(userSessionQueryWrapper);
            sessionMapper.deleteBatchIds(sessionIdList);
        }
    }

    /**
     * 删除申请好友记录
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return void
     */
    private void deleteApplyFriendRecords(Long userId, Long friendId) {
        QueryWrapper<ApplyFriend> applyFriendWrapper = new QueryWrapper<>();
        applyFriendWrapper
                .nested(wrapper -> wrapper.eq("user_id", userId).eq("target_id", friendId))
                .or()
                .nested(wrapper -> wrapper.eq("user_id", friendId).eq("target_id", userId));


        applyFriendMapper.delete(applyFriendWrapper);
    }
    
    /**
     * 删除朋友关系
     * @param userId
     * @param friendId
     */
    private void deleteFriendRecords(Long userId, Long friendId) {
        QueryWrapper<Friend> friendWrapper = new QueryWrapper<>();
        friendWrapper
                .nested(wrapper -> wrapper.eq("user_id", userId).eq("friend_id", friendId))
                .or()
                .nested(wrapper -> wrapper.eq("user_id", friendId).eq("friend_id", userId));

        this.remove(friendWrapper);
    }


    @Override
    public BlockFriendResponse blockFriend(BlockFriendRequest request) {
        QueryWrapper<Friend> friendQueryWrapper = new QueryWrapper<>();
        friendQueryWrapper
                .eq("user_id", request.getUserUuid())
                .eq("friend_id", request.getReceiveUserUuid())
                .eq("status", FriendServiceConstants.FRIEND_STATUS_ACTIVE);


        Friend friend = this.getOne(friendQueryWrapper);
        if (friend == null){
            throw new ServiceException(FriendServiceConstants.FRIEND_NOT_EXIST);
        }
        friend.setStatus(FriendServiceConstants.FRIEND_STATUS_BLOCKED);
        this.updateById(friend);

        return new BlockFriendResponse().setMessage("拉黑好友成功");
    }

    @Override
    public FriendDetailResponse getFriendDetails(FriendDetailRequest request) {
        User friendUser = userService.getById(request.getFriendUuid());
        validateFriendUser(friendUser);

        FriendDetailResponse response = new FriendDetailResponse();
        response.setUserUuid(String.valueOf(friendUser.getUserId()))
            .setNickname(friendUser.getUserName())
            .setAvatar(friendUser.getAvatar())
            .setEmail(friendUser.getEmail())
            .setPhone(friendUser.getPhone())
            .setSignature(friendUser.getSignature())
            .setGender(friendUser.getGender())
            .setSessionId(populateSessionId(request.getUserUuid(), request.getFriendUuid()))
                .setStatus(populateFriendStatus(request.getUserUuid(), request.getFriendUuid()));

        return response;
    }

    private String populateSessionId(Long userId, Long friendId) {
        List<Long> commonSessionIds = userSessionMapper.findCommonSingleChatSessionIds(userId, friendId);
        if (commonSessionIds == null || commonSessionIds.isEmpty()) {
            return "0";
        } else {
            return String.valueOf(commonSessionIds.get(0));
        }
    }


    private int populateFriendStatus(Long userId, Long friendId) {
        QueryWrapper<Friend> wrapper = new QueryWrapper<>();
        wrapper.eq("friend_id", friendId)
                .eq("user_id", userId);
        Friend friend = this.getOne(wrapper);
        if (friend != null) {
            return friend.getStatus();
        } else {
            return FriendServiceConstants.FRIEND_STATUS_NON_FRIEND;
        }
    }

    private void validateFriendUser(User friendUser) {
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
