package com.gezicoding.contactservice.service;

import com.gezicoding.contactservice.data.GetGroupMembers.GroupMembersRequest;
import com.gezicoding.contactservice.data.GetGroupMembers.GroupMembersResponse;

public interface GetGroupMemberService {

    /**
     * 获取群成员信息
     * @param request
     * @return
     */
    GroupMembersResponse getGroupMembers(GroupMembersRequest request);
}
