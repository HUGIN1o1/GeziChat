package com.gezicoding.contactservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.contactservice.constant.ConfigEnum;
import com.gezicoding.contactservice.constant.ErrorEnum;
import com.gezicoding.contactservice.constant.SessionStatus;
import com.gezicoding.contactservice.constant.SessionType;
import com.gezicoding.contactservice.constant.UserRole;
import com.gezicoding.contactservice.constant.UserStatus;
import com.gezicoding.contactservice.data.CreateGroup.CreateGroupRequest;
import com.gezicoding.contactservice.data.CreateGroup.CreateGroupResponse;
import com.gezicoding.contactservice.data.pushNotification.NewGroupSessionNotification;
import com.gezicoding.contactservice.exception.GroupException;
import com.gezicoding.contactservice.exception.ServiceException;
import com.gezicoding.contactservice.exception.UserException;
import com.gezicoding.contactservice.mapper.SessionMapper;
import com.gezicoding.contactservice.mapper.UserMapper;
import com.gezicoding.contactservice.mapper.UserSessionMapper;
import com.gezicoding.contactservice.model.Session;
import com.gezicoding.contactservice.model.User;
import com.gezicoding.contactservice.model.UserSession;
import com.gezicoding.contactservice.service.PushService;
import com.gezicoding.contactservice.service.SessionService;
import com.gezicoding.contactservice.service.UserSessionService;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class SessionServiceImpl extends ServiceImpl<SessionMapper, Session> implements SessionService {

    @Autowired
    private PushService pushService;

    @Autowired
    private UserSessionMapper userSessionMapper;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SessionMapper sessionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateGroupResponse createGroup(CreateGroupRequest request) throws ServiceException {

        Long creatorId = request.getCreatorId();
        List<Long> memberIds = request.getMemberIds();
        List<String> failedMemberIds = new ArrayList<>();

        // 获取用户活跃信息
        getActiveUserById(creatorId);    

        // 生成SessionID
        Long sessionId = generateSessionId();

        // 生成群名
        String groupnName = generateSessionName(creatorId, memberIds);

        //创建会话
        createSession(sessionId, groupnName);

        // 创建UserSession,创建者
        insertUserSession(sessionId, sessionId);

        // 推送新群消息
        NewGroupSessionNotification notification = buildNewGroupSessionNotification(creatorId, sessionId, groupnName);

        // 插入user_session表 - 其他成员并推送通知
        insertMembersAndPushNotifications(memberIds, sessionId, notification, failedMemberIds);

        // 返回响应结果
        CreateGroupResponse response = new CreateGroupResponse();
        BeanUtils.copyProperties(notification, response);
        response.setFailedMemberIds(failedMemberIds);
        return response;
    }


    /**
     * 插入成员并推送通知
     *
     * @param memberIds       成员ID列表
     * @param sessionId       会话ID
     * @param notification    通知对象
     * @param failedMemberIds 邀请失败的成员ID列表
     */
    private void insertMembersAndPushNotifications(List<Long> memberIds, Long sessionId, NewGroupSessionNotification notification, List<String> failedMemberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return;
        }

        // 1. 批量构建UserSession对象
        List<UserSession> userSessions = new ArrayList<>(memberIds.size());

        for (Long memberId : memberIds) {
            userSessions.add(new UserSession()
                    .setId(generateSessionId())
                    .setUserId(memberId)
                    .setSessionId(sessionId)
                    .setRole(UserRole.GROUP_MEMBER.getValue())
                    .setStatus(UserStatus.NORMAL.getValue()));
        }

        // 2. 使用MyBatis Plus的批量插入功能
        try {
            // 使用MyBatis Plus的批量保存方法
            userSessionService.saveBatch(userSessions);
        } catch (Exception e) {
            log.error("批量插入用户会话关系失败，sessionId: {}，错误：{}", sessionId, e.getMessage());
            throw new GroupException(ErrorEnum.GROUP_INSERT_ERROR);
        }

        // 3. 批量推送通知（保持原有的错误处理逻辑）
        for (Long memberId : memberIds) {
            try {
                pushService.pushGroupNewSession(memberId, notification);
            } catch (Exception e) {
                failedMemberIds.add(String.valueOf(memberId));
                log.error("推送群聊会话失败，成员ID {}，错误信息：{}", memberId, e.getMessage());
            }
        }
    }


    /**
     * 构建新群会话的通知消息
     *
     * @param creatorId 创建者ID
     * @param sessionId 会话ID
     * @param groupName 群名称
     * @return 新群会话通知对象
     */
    private NewGroupSessionNotification buildNewGroupSessionNotification(Long creatorId, Long sessionId, String groupName) {
        return new NewGroupSessionNotification()
                .setCreatorId(String.valueOf(creatorId))
                .setSessionId(String.valueOf(sessionId))
                .setSessionName(groupName)
                .setSessionType(SessionType.GROUP.getValue())
                .setAvatar(ConfigEnum.GROUP_AVATAR_URL.getValue());
    }

    /**
     * 插入用户会话关系
     *
     * @param sessionId 会话ID
     * @param userId    用户ID
     */
    private void insertUserSession(Long sessionId, Long userId) {
        UserSession userSession = new UserSession()
                .setId(generateSessionId())
                .setUserId(userId)
                .setSessionId(sessionId)
                .setRole(UserRole.GROUP_OWNER.getValue())
                .setStatus(UserStatus.NORMAL.getValue());
        userSessionMapper.insert(userSession);
    }
    

    private Long generateSessionId() {
        Snowflake snowflake = IdUtil.getSnowflake(
            Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
            Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue()));

        return snowflake.nextId();
    }


    /**
     * 获取活跃用户信息
     *
     * @param userId 用户ID
     * @return 活跃用户对象
     * @throws ServiceException 用户不存在或状态不正常
     */
    private User getActiveUserById(Long userId) throws ServiceException {
        User user = userMapper.selectById(userId);
        // 判断用户是否为空 和 状态是否异常
        if (user == null) {
            throw new UserException(ErrorEnum.NO_USER_ERROR);
        }
        if (user.getStatus() != UserStatus.NORMAL.getValue()) {
            throw new UserException(ErrorEnum.USER_STATUS_ERROR);
        }
        return user;
    }

    
    /**
     * 创建会话对象
     *
     * @param sessionId 会话ID
     * @param groupName 群名称
     * @return 会话对象
     */
    private void createSession(Long sessionId, String groupName) {
        sessionMapper.insert(new Session()
                .setId(sessionId)
                .setName(groupName)
                .setType(SessionType.GROUP.getValue())
                .setStatus(SessionStatus.NORMAL.getValue()));
    }



    private String generateSessionName(Long creatorId, List<Long> memberIds) {
        StringBuilder strBuilder = new StringBuilder();

        ArrayList<Long> members = new ArrayList<>(memberIds);
        List<User> users = userMapper.selectBatchIds(members);

        Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getUserId, user -> user));

        for(Long memberId : memberIds) {
            User user = userMap.get(memberId);

            if (user != null) {
                // User user = userMap.get(memberId
                if (strBuilder.length() > 0) {
                    strBuilder.append("、");
                }
                strBuilder.append(user.getUserName());

                if (strBuilder.length() >= 17) {
                    strBuilder.setLength(16);
                    break;
                }
            }
        }
        return strBuilder.toString();
    }
}
