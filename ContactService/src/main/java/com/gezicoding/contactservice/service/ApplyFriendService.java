package com.gezicoding.contactservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.contactservice.data.addfriend.AddFriendRequest;
import com.gezicoding.contactservice.data.addfriend.AddFriendResponse;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyRequest;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyResponse;
import com.gezicoding.contactservice.data.UnreadApply.UnreadApplyRequest;
import com.gezicoding.contactservice.data.UnreadApply.UnreadApplyResponse;
import com.gezicoding.contactservice.data.applylist.ApplyListRequest;
import com.gezicoding.contactservice.data.applylist.ApplyListResponse;
import com.gezicoding.contactservice.model.ApplyFriend;

/**
 * 好友申请服务
 */
public interface ApplyFriendService extends IService<ApplyFriend> {


    /**
     * 添加好友
     * @param userUuid 用户ID
     * @param receiveUserUuid 接收者ID
     * @param request 请求参数
     * @return 响应结果
     * @throws Exception 异常
     */
    AddFriendResponse addFriend(String userUuid, String receiveUserUuid, AddFriendRequest request) throws Exception;


    /**
     * 获取未读好友申请数量
     * @param request 请求参数
     * @return 响应结果
     */
    UnreadApplyResponse getUnreadApply(UnreadApplyRequest request);


    /**
     * 获取好友申请列表
     * @param request 请求参数
     * @return 响应结果
     */
    ApplyListResponse getApplyList(ApplyListRequest request);

    /**
     * 修改申请状态
     * @param request 请求参数
     * @return 响应结果
     * @throws Exception 异常
     */
    ModifyApplyResponse modifyApply(ModifyApplyRequest request) throws Exception;
}
