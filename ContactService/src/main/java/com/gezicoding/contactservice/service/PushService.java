package com.gezicoding.contactservice.service;

import com.gezicoding.contactservice.data.addfriend.FriendApplicationNotification;
import com.gezicoding.contactservice.data.pushNotification.NewGroupSessionNotification;
import com.gezicoding.contactservice.data.pushNotification.NewSessionNotification;

public interface PushService{

    /**
     * 推送好友申请通知
     * @param userId 接收者ID
     * @param notification 通知对象
     * @throws Exception
     */
    public void pushNewApply(Long userId, FriendApplicationNotification notification) throws Exception;


    /**
     * 推送新会话通知
     * @param userId 接受者ID
     * @param notification 通知对象
     * @return void 
     * @throws Exception
     */
    void pushNewSession(Long userId, NewSessionNotification notification) throws Exception;

    void pushGroupNewSession(Long userId, NewGroupSessionNotification notification) throws Exception;
}
