package com.gezicoding.contactservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gezicoding.contactservice.constant.ConfigEnum;
import com.gezicoding.contactservice.constant.ErrorEnum;
import com.gezicoding.contactservice.constant.FriendApplicationStatus;
import com.gezicoding.contactservice.constant.FriendRequestConstants;
import com.gezicoding.contactservice.data.addfriend.AddFriendRequest;
import com.gezicoding.contactservice.data.addfriend.AddFriendResponse;
import com.gezicoding.contactservice.data.addfriend.FriendApplicationNotification;
import com.gezicoding.contactservice.data.applylist.ApplyListRequest;
import com.gezicoding.contactservice.data.applylist.ApplyListResponse;
import com.gezicoding.contactservice.data.applylist.applyFriend;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyRequest;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyResponse;
import com.gezicoding.contactservice.data.UnreadApply.UnreadApplyRequest;
import com.gezicoding.contactservice.data.UnreadApply.UnreadApplyResponse;
import com.gezicoding.contactservice.exception.DatabaseException;
import com.gezicoding.contactservice.exception.ServiceException;
import com.gezicoding.contactservice.mapper.ApplyFriendMapper;
import com.gezicoding.contactservice.mapper.UserSessionMapper;
import com.gezicoding.contactservice.model.ApplyFriend;
import com.gezicoding.contactservice.model.User;
import com.gezicoding.contactservice.service.ApplyFriendService;
import com.gezicoding.contactservice.service.FriendService;
import com.gezicoding.contactservice.service.PushService;
import com.gezicoding.contactservice.service.UserService;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class ApplyFriendServiceImpl extends ServiceImpl<ApplyFriendMapper, ApplyFriend> implements ApplyFriendService {

    @Autowired
    private UserService userService;

    @Autowired
    private ApplyFriendMapper applyFriendMapper;

    @Autowired
    private PushService pushService;


    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private FriendService friendService;

    // @Autowired
    // private PushService PushService

    @Override
    public AddFriendResponse addFriend(String userUuid, String receiveUserUuid, AddFriendRequest request) throws Exception {
        Long senderId = Long.valueOf(userUuid);
        Long receiverId = Long.valueOf(receiveUserUuid);

        User senderUser = getUserById(senderId);
        User receiverUser = getUserById(receiverId);

        FriendApplicationNotification notification = createNotification(senderUser);

        ApplyFriend applyFriend = findExistingApplyFriend(senderId, receiverId);
        // 查看现有是否存在好友申请
        if(applyFriend == null) {
            handleNewFriendApplication(senderId, receiverId, request.getMsg(), notification);
        }
        return new AddFriendResponse().setMsg("好友申请发送成功");
    }

    private User getUserById(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new ServiceException(userId + "用户不存在");
        }
        return user;
    }

    private FriendApplicationNotification createNotification(User applicant) {
        FriendApplicationNotification notification = new FriendApplicationNotification();

        notification.setApplyUserName(applicant.getUserName());
        return notification;
    }

    private ApplyFriend findExistingApplyFriend(Long senderId, Long receiverId) {
        QueryWrapper<ApplyFriend> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(FriendRequestConstants.USER_ID, senderId)
                .eq(FriendRequestConstants.TARGET_ID, receiverId);

        return this.getOne(queryWrapper);
    }

    private ApplyFriend createApplyFriend(Long senderId, Long receiverId, String msg) {
        Snowflake snowflake = IdUtil.getSnowflake(
                Integer.parseInt(ConfigEnum.WORKED_ID.getValue()),
                Integer.parseInt(ConfigEnum.DATACENTER_ID.getValue()));

        ApplyFriend applyFriend = new ApplyFriend();
        applyFriend.setId(snowflake.nextId());
        applyFriend.setUserId(senderId);
        applyFriend.setTargetId(receiverId);
        applyFriend.setMsg(msg);
        applyFriend.setStatus(FriendApplicationStatus.UNREAD.getCode());
        return applyFriend;
    }   

    private void handleNewFriendApplication(Long senderId, Long receiverId, String msg, FriendApplicationNotification notification) {
        ApplyFriend newApplyFriend = createApplyFriend(senderId, receiverId, msg);
        boolean isSaved = this.save(newApplyFriend);
        if (isSaved) {
            setFriendRequestExpiration(newApplyFriend.getId());
        }else {
            throw new DatabaseException(ErrorEnum.DATABASE_ERROR.getCode(), ErrorEnum.DATABASE_ERROR.getMessage());
        }

        pushNotification(receiverId, notification);
    }   

    /**
     * 推送好友申请通知
     * @param receiverId 接收者ID
     * @param notification 通知对象
     */
    private void pushNotification(Long receiverId, FriendApplicationNotification notification) {
        try {
            pushService.pushNewApply(receiverId, notification);
        } catch (Exception e) {
            log.warn(FriendRequestConstants.PUSH_FAILURE_LOG, e.getMessage());
        }
    }


    private void setFriendRequestExpiration(Long applyFriendId) {
        String redisKey = FriendRequestConstants.FRIEND_REQUEST_KEY_PREFIX + applyFriendId;
        redisTemplate.opsForValue().set(redisKey, FriendRequestConstants.ACTIVE_STATUS,
                FriendRequestConstants.FRIEND_REQUEST_EXPIRATION_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public UnreadApplyResponse getUnreadApply(UnreadApplyRequest request) {
        QueryWrapper<ApplyFriend> queryWrapper = new QueryWrapper<>();
        queryWrapper
                .eq("target_id", request.getUserUuid())
                .eq("status", FriendApplicationStatus.UNREAD.getCode());
        long count = this.count(queryWrapper);

        UnreadApplyResponse response = new UnreadApplyResponse();
        response.setCount(count);

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApplyListResponse getApplyList(ApplyListRequest request) {
        ApplyListResponse response = new ApplyListResponse();
        
        Page<ApplyFriend> page = new Page<>(request.getPageNum(), request.getPageSize());
        QueryWrapper<ApplyFriend> queryWrapper = buildApplyListQuery(request.getUserUuid(), request.getKey());
        Page<ApplyFriend> applyFriendPage = applyFriendMapper.selectPage(page, queryWrapper);

        long total = applyFriendPage.getTotal();
        List<ApplyFriend> applyFriendList = applyFriendPage.getRecords();
        if (total == 0) {
            return response;
        }

        HashSet<Long> userUuidSet = new HashSet<>();
        for (ApplyFriend applyFriend : applyFriendPage.getRecords()) {
            userUuidSet.add(applyFriend.getUserId());
            userUuidSet.add(applyFriend.getTargetId());
        }

        ArrayList<applyFriend> applyFriends = new ArrayList<>();

        HashMap<Long, User> userMap = getUserInfo(userUuidSet);

        for (ApplyFriend applyFriend : applyFriendList) {
            applyFriend apply = new applyFriend();
            apply.setMsg(applyFriend.getMsg());
            apply.setStatus(applyFriend.getStatus());
            apply.setTime(applyFriend.getCreatedAt());

            if (applyFriend.getUserId().equals(request.getUserUuid())) {
                if (userMap.containsKey(applyFriend.getTargetId())){
                    User targetUser = userMap.get(applyFriend.getUserId());

                    apply.setUserUuid(String.valueOf(targetUser.getUserId()));
                    apply.setNickname(targetUser.getUserName());
                    apply.setAvatar(targetUser.getAvatar());
                    apply.setIsReceiver(FriendRequestConstants.IS_RECEIVER_NO);
                }
            } else {
                if (userMap.containsKey(applyFriend.getUserId())){
                    User senderUser = userMap.get(applyFriend.getUserId());

                    apply.setUserUuid(String.valueOf(senderUser.getUserId()));
                    apply.setNickname(senderUser.getUserName());
                    apply.setAvatar(senderUser.getAvatar());
                    apply.setIsReceiver(FriendRequestConstants.IS_RECEIVER_YES);
                }
            }

            applyFriends.add(apply);
        }

        response.setData(applyFriends);
        response.setTotal(total);

        return response;

    }

    private QueryWrapper<ApplyFriend> buildApplyListQuery(Long userUuid, String key) {
        QueryWrapper<ApplyFriend> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper.eq("user_id", userUuid).or().eq("target_id", userUuid));

        if (key != null && !key.trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper.like("msg", key));
        }

        return queryWrapper;
    }

    private HashMap<Long, User> getUserInfo(HashSet<Long> userUuidSet){
        QueryWrapper<User> userIdQueryWrapper = new QueryWrapper<User>().in("user_id", userUuidSet);
        List<User> userList = userService.list(userIdQueryWrapper);

        HashMap<Long, User> userMap = new HashMap<>();
        for(User user: userList){
            userMap.put(user.getUserId(), user);
        }

        return userMap;
    }

    @Override
    @Transactional
    public ModifyApplyResponse modifyApply(ModifyApplyRequest request) throws Exception {
        FriendApplicationStatus newStatus = FriendApplicationStatus.fromCode(request.getStatus());

        switch (newStatus) {
            case ACCEPTED:
                return handleAcceptStatus(request.getUserUuid(), request.getReceiveUserUuids());
            case READ:
                return handleReadStatus(request.getUserUuid(), request.getReceiveUserUuids());
            case REJECTED:
            case EXPIRED:
            default:
                throw new ServiceException("不允许修改为该状态值");
        }
    }

    
    private ModifyApplyResponse handleAcceptStatus(Long userId, List<Long> receiveUserIds) throws Exception {
        Long receiveUserId = receiveUserIds.get(0);

        QueryWrapper<ApplyFriend> applyFriendQueryWrapper = new QueryWrapper<>();
        applyFriendQueryWrapper.eq("user_id", userId).in("target_id", receiveUserId);
        applyFriendMapper.update(new ApplyFriend().setStatus(FriendApplicationStatus.ACCEPTED.getCode()), applyFriendQueryWrapper);

        return friendService.addFriend(userId, receiveUserId);
    }

    private ModifyApplyResponse handleReadStatus(Long userId, List<Long> receiveUserIds) {
        UpdateWrapper<ApplyFriend> updateWrapper = new UpdateWrapper<ApplyFriend>()
                .set(FriendRequestConstants.STATUS, FriendApplicationStatus.READ.getCode())
                .eq(FriendRequestConstants.TARGET_ID, userId)
                .in(FriendRequestConstants.USER_ID, receiveUserIds)
                .eq(FriendRequestConstants.STATUS, FriendApplicationStatus.UNREAD.getCode());

        applyFriendMapper.update(null,updateWrapper);

        return null;
    }

}
