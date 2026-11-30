package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.AjaxResult;

public interface GroupsService {
    boolean validateUser(String friendId);
    AjaxResult initGroups(String userId, String groupName);
    AjaxResult addMember(String groupId, String userId, String nickName);
    AjaxResult removeMember(String groupId, String userId);
    AjaxResult updateMemberStatus(String groupId, String userId, String status);
    AjaxResult getGroups(String userId);
    AjaxResult updateMemberRole(String groupId, String userId, String role);
    AjaxResult updateGroupName(String groupId, String groupName);
    AjaxResult deleteGroup(String groupId);
}
