package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.AjaxResult;

public interface FriendsService {
    boolean validateUser(String friendId);
    AjaxResult getFriends(String userId);
    AjaxResult addFriend(String userId, String friendId);
    AjaxResult removeFriend(String userId, String friendId);
    AjaxResult updateFriendStatus(String userId, String friendId, String status);
}
