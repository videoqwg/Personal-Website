package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.entity.Friends;
import com.ruoyi.common.core.domain.entity.Groups;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.config.Manager.DynamicListenerManager;
import com.ruoyi.system.mapper.FriendsRepository;
import com.ruoyi.system.mapper.GroupsRepository;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.FriendsService;
import com.ruoyi.system.service.ISysUserService;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class FriendsServiceImpl implements FriendsService {
    @Autowired
    private FriendsRepository friendsRepository;

    @Autowired
    private GroupsRepository groupsRepository;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private DynamicListenerManager dynamicListenerManager;

    @Autowired
    private AmqpAdmin rabbitAdmin; // 即 RabbitAdmin

    @Autowired
    private TopicExchange instructionExchange;

    @Autowired
    private TopicExchange groupExchange;


    @Override
    public boolean validateUser(String friendId) {
        try {
            SysUser user = userMapper.selectUserByUserName(friendId);
            return user != null;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    @Override
    public AjaxResult getFriends(String userId) {
        try {
            List<SysUser> friends = new ArrayList<>();
            List<Friends.Friend> friendList = friendsRepository.findByUserId(userId).getFriends();
            for (Friends.Friend friend : friendList) {
                SysUser user = userMapper.selectUserByUserName(friend.getFriendId());
                friends.add(user);
            }

            createUserQueueAndBinding(userId);

            // 启动监听容器
            dynamicListenerManager.startListenerForUser(userId);

            return AjaxResult.success(friends);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("获取好友列表失败");
        }
    }

    /**
     * 为用户创建队列并绑定到 Exchange
     */
    private void createUserQueueAndBinding(String userId) {
        // 这里采用动态绑定方便后续进行扩展

        String queueName = ISysUserService.getQueueNameByUserId(userId);
        List<Groups> groups = groupsRepository.findByMembersUserId(userId);

        // 声明队列(若已存在，不会重复创建)
        org.springframework.amqp.core.Queue userQueue = new org.springframework.amqp.core.Queue(queueName, true, false, false);
        rabbitAdmin.declareQueue(userQueue);

        // 声明 Binding
        String routingKey = "user." + userId;
        Binding binding = BindingBuilder.bind(userQueue)
                .to(instructionExchange)
                .with(routingKey);

        // 对每个群做一次声明绑定
        for (Groups group : groups) {
            String groupRK = "group." + group.getGroupId() + ".*";
            rabbitAdmin.declareBinding(
                    BindingBuilder.bind(new org.springframework.amqp.core.Queue(queueName, true))
                            .to(groupExchange)
                            .with(groupRK)
            );
        }

        rabbitAdmin.declareBinding(binding);
    }

    @Override
    @Transactional // 添加事务管理，确保数据一致性
    public AjaxResult addFriend(String userId, String friendId) {
        try {
            // 验证好友是否存在
            if (!validateUser(friendId)) {
                return AjaxResult.error("用户不存在");
            }

            // 获取用户的好友列表
            Friends userFriends = friendsRepository.findByUserId(userId);
            Friends friendFriends = friendsRepository.findByUserId(friendId);

            if (userFriends == null) {
                userFriends = new Friends(userId);
            }

            if (friendFriends == null) {
                friendFriends = new Friends(friendId);
            }

            // 检查用户是否已是好友
            for (Friends.Friend friend : userFriends.getFriends()) {
                if (friend.getFriendId().equals(friendId)) {
                    return AjaxResult.error("已经添加该好友");
                }
            }

            // 添加好友关系到用户的好友列表中
            Friends.Friend userToFriend = new Friends.Friend();
            userToFriend.setFriendId(friendId);
            userToFriend.setStatus("accepted"); // 用户发起请求为 pending
            userToFriend.setCreatedAt(LocalDateTime.now());

            // 添加好友关系到好友的好友列表中
            Friends.Friend friendToUser = new Friends.Friend();
            friendToUser.setFriendId(userId);
            friendToUser.setStatus("accepted"); // 好友收到请求状态也为 pending
            friendToUser.setCreatedAt(LocalDateTime.now());

            // 更新双方的好友列表
            userFriends.getFriends().add(userToFriend);
            friendFriends.getFriends().add(friendToUser);

            // 保存到数据库
            friendsRepository.save(userFriends);
            friendsRepository.save(friendFriends);
            Map<String, SysUser> data = new HashMap<>();
            data.put("friend", userMapper.selectUserByUserName(friendId));
            return AjaxResult.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("添加好友失败"+e.getMessage());
        }
    }

    // 更新好友状态
    @Override
    @Transactional
    public AjaxResult updateFriendStatus(String userId, String friendId, String status) {
        Friends user = friendsRepository.findByUserId(userId);
        Friends friend = friendsRepository.findByUserId(friendId);
        if (user != null && friend != null) {
            try {
                user.getFriends().stream()
                        .filter(friend_temp -> friend_temp.getFriendId().equals(friendId))
                        .findFirst()
                        .ifPresent(friend_temp -> friend_temp.setStatus(status));

                friend.getFriends().stream()
                        .filter(friend_temp -> friend_temp.getFriendId().equals(friendId))
                        .findFirst()
                        .ifPresent(friend_temp -> friend_temp.setStatus(status));

                friendsRepository.save(user);
                friendsRepository.save(friend);
                return AjaxResult.success();
            } catch (Exception e) {
                e.printStackTrace();
                return AjaxResult.error("更新好友状态失败"+e.getMessage());
            }
        }
        return AjaxResult.error("更新好友状态失败，好友不存在");
    }

    // 删除好友
    public AjaxResult removeFriend(String userId, String friendId) {
        Friends user = friendsRepository.findByUserId(userId);
        Friends friend = friendsRepository.findByUserId(friendId);
        if (user != null && friend != null) {
            try {
                user.getFriends().removeIf(friend_temp -> friend_temp.getFriendId().equals(friendId));
                friend.getFriends().removeIf(friend_temp -> friend_temp.getFriendId().equals(userId));

                friendsRepository.save(user);
                friendsRepository.save(friend);

                return AjaxResult.success();
            } catch (Exception e) {
                e.printStackTrace();
                return AjaxResult.error("删除好友失败"+e.getMessage());
            }
        }else {
            return AjaxResult.error("删除好友失败，好友不存在");
        }
    }
}

