package com.gezicoding.contactservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gezicoding.contactservice.data.BlockFriend.BlockFriendRequest;
import com.gezicoding.contactservice.data.BlockFriend.BlockFriendResponse;
import com.gezicoding.contactservice.data.DeleteFriend.DeleteFriendRequest;
import com.gezicoding.contactservice.data.DeleteFriend.DeleteFriendResponse;
import com.gezicoding.contactservice.data.FriendDetails.FriendDetailRequest;
import com.gezicoding.contactservice.data.FriendDetails.FriendDetailResponse;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyResponse;
import com.gezicoding.contactservice.model.Friend;

/**
 * 好友关系服务（模板：在此扩展业务方法）
 */
public interface FriendService extends IService<Friend> {
    
    /**
     * 添加好友
     * @param userId 用户ID
     * @param friendId 好友ID
     * @return 响应结果
     * @throws Exception 异常
     */
    ModifyApplyResponse addFriend(Long userId, Long friendId) throws Exception;

    /**
     * 删除好友
     * @param request 删除好友请求
     * @return 删除好友响应
     * @throws Exception 异常
     */
    DeleteFriendResponse deleteFriend(DeleteFriendRequest request) throws Exception;


    /**
     * 拉黑好友
     * @param request
     * @return
     * @throws Exception
     */
    BlockFriendResponse blockFriend(BlockFriendRequest request);

    /**
     * 获取好友详情
     * @param request
     * @return
     * @throws Exception
     */
    FriendDetailResponse getFriendDetails(FriendDetailRequest request);
}
