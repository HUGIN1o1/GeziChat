package com.gezicoding.contactservice.controller;

import com.gezicoding.contactservice.common.Result;
import com.gezicoding.contactservice.data.BlockFriend.BlockFriendRequest;
import com.gezicoding.contactservice.data.BlockFriend.BlockFriendResponse;
import com.gezicoding.contactservice.data.CreateGroup.CreateGroupRequest;
import com.gezicoding.contactservice.data.CreateGroup.CreateGroupResponse;
import com.gezicoding.contactservice.data.DeleteFriend.DeleteFriendRequest;
import com.gezicoding.contactservice.data.DeleteFriend.DeleteFriendResponse;
import com.gezicoding.contactservice.data.FriendDetails.FriendDetailRequest;
import com.gezicoding.contactservice.data.FriendDetails.FriendDetailResponse;
import com.gezicoding.contactservice.data.GetGroupMembers.GroupMembersRequest;
import com.gezicoding.contactservice.data.GetGroupMembers.GroupMembersResponse;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyRequest;
import com.gezicoding.contactservice.data.ModifyApply.ModifyApplyResponse;
import com.gezicoding.contactservice.data.UnreadApply.UnreadApplyRequest;
import com.gezicoding.contactservice.data.UnreadApply.UnreadApplyResponse;
import com.gezicoding.contactservice.data.addfriend.AddFriendRequest;
import com.gezicoding.contactservice.data.addfriend.AddFriendResponse;
import com.gezicoding.contactservice.data.applylist.ApplyListRequest;
import com.gezicoding.contactservice.data.applylist.ApplyListResponse;
import com.gezicoding.contactservice.data.searhuser.SearchUserRequest;
import com.gezicoding.contactservice.data.searhuser.SearchUserResponse;
import com.gezicoding.contactservice.data.user.UserResponse;
import com.gezicoding.contactservice.service.ApplyFriendService;
import com.gezicoding.contactservice.service.FriendService;
import com.gezicoding.contactservice.service.GetGroupMemberService;
import com.gezicoding.contactservice.service.SessionService;
import com.gezicoding.contactservice.service.UserService;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contact")
public class ContactController {

    @Autowired
    private UserService userService;

    @Autowired
    private ApplyFriendService applyFriendService;

    @Autowired
    private SessionService sessionService;


    @Autowired
    private FriendService friendService;

    @Autowired
    private GetGroupMemberService getGroupMemberService;

    @GetMapping("/user")
    public Result<UserResponse> getUser() {

        UserResponse userResponse = new UserResponse();
        userResponse.setAvatar("www.baidu.com");
        return Result.OK(userResponse);
    }

    @GetMapping("/{userUuid}/user")
    public Result<SearchUserResponse> searchUser(@Valid @ModelAttribute SearchUserRequest request) {
        SearchUserResponse response = userService.searchUser(request);
        return Result.OK(response);
    }

    
    @PostMapping("/{userUuid}/friend/{receiveUserUuid}")
    public Result<AddFriendResponse> addFriend(
        @NotNull(message = "用户ID不能为空") @PathVariable("userUuid") String userUuid,
        @NotNull(message = "接收者不能为空") @PathVariable("receiveUserUuid") String receiveUserUuid,
        @RequestBody AddFriendRequest request) throws Exception {
            AddFriendResponse response = applyFriendService.addFriend(userUuid, receiveUserUuid, new AddFriendRequest());
            return Result.OK(response);
    }


    @GetMapping("/{userUuid}/applyCount")
    public Result<UnreadApplyResponse> getUnreadApplyCount(@Valid @ModelAttribute UnreadApplyRequest request) {
        UnreadApplyResponse response = applyFriendService.getUnreadApply(request);
        return Result.OK(response);
    }


    /**
     * 获取申请列表
     * @param request
     * @return Result<ApplyListResponse>
     */
    @GetMapping("/{userUuid}/apply")
    public Result<ApplyListResponse> getApplyList(@Valid @ModelAttribute ApplyListRequest request) {
        ApplyListResponse response = applyFriendService.getApplyList(request);

        return Result.OK(response);
    }


    /**
     * 修改申请状态
     * @param request
     * @return Result<ModifyApplyResponse>
     * @throws Exception
     */
    @PostMapping("/{userUuid}/application/{status}")
    public Result<ModifyApplyResponse> modifyFriendApplicationStatus(@Valid @ModelAttribute ModifyApplyRequest request) throws Exception {
        ModifyApplyResponse response = applyFriendService.modifyApply(request);

        return Result.OK(response);
    }

    /**
     * 删除好友
     * @param request 删除好友请求
     * @return 删除好友响应
     * @throws Exception
     */
    @DeleteMapping("/{userUuid}/friend/{receiveUserUuid}")
    public Result<DeleteFriendResponse> deleteFriend(@Valid @ModelAttribute DeleteFriendRequest request) throws Exception {
        DeleteFriendResponse response = friendService.deleteFriend(request);

        return Result.OK(response);
    }

    @PostMapping("/{userUuid}/block/{receiveUserUuid}")
    public Result<BlockFriendResponse> blockFriend(@Valid @ModelAttribute BlockFriendRequest request) {
        BlockFriendResponse response = friendService.blockFriend(request);

        return Result.OK(response);
    }

    @GetMapping("/{userUuid}/friend/{friendUuid}")
    public Result<FriendDetailResponse> getFriendDetail(@Valid @ModelAttribute FriendDetailRequest request) {
        FriendDetailResponse response = friendService.getFriendDetails(request);

        return Result.OK(response);
    }

    @PostMapping("/groups")
    public Result<CreateGroupResponse> createGroup(@Valid @RequestBody CreateGroupRequest request) {
        CreateGroupResponse response = sessionService.createGroup(request);

        return Result.OK(response);
    }


    @GetMapping("/group/{sessionId}/members")
    public Result<GroupMembersResponse> getGroupMembers(@Valid GroupMembersRequest request) {
        GroupMembersResponse response = getGroupMemberService.getGroupMembers(request);

        return Result.OK(response);
    }


}
