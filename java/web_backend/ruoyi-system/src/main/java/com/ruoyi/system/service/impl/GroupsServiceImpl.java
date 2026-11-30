package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.entity.Groups;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.mapper.GroupsRepository;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.GroupsService;
import com.ruoyi.system.service.SequenceGeneratorService;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GroupsServiceImpl implements GroupsService {
    @Autowired
    private GroupsRepository groupsRepository;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SequenceGeneratorService sequenceGeneratorService;

    @Autowired
    private RabbitAdmin rabbitAdmin;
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

    public AjaxResult initGroups(String userId, String groupName) {
        try {
            Groups groups = new Groups();

            groups.setGroupId(sequenceGeneratorService.getNextSequence("groupId"));
            groups.setUserId(userId);
            groups.setGroupName(groupName);
            groups.setMembers(new ArrayList<>());
            groups.setCreatedAt(LocalDateTime.now());

            groups.setMembers(new ArrayList<>());
            Groups.Member member = new Groups.Member();
            member.setUserId(userId);
            member.setRole("member");
            member.setStatus("pending");
            member.setNickName("黄威");
            member.setJoinedAt(LocalDateTime.now());
            groups.getMembers().add(member);

            joinGroup(userId,groups.getGroupId());

            groupsRepository.save(groups);
            return AjaxResult.success(groups);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("初始化群组失败");
        }
    }

    // 添加群组成员
    public AjaxResult addMember(String groupId, String userId, String nickName) {
        Groups group = groupsRepository.findByGroupId(groupId);
        if(!validateUser(userId)) {
            return AjaxResult.error("用户不存在");
        }

        Groups.Member member = new Groups.Member();
        member.setUserId(userId);
        member.setNickName(nickName);
        member.setRole("member");
        member.setStatus("pending");
        member.setJoinedAt(LocalDateTime.now());

        joinGroup(userId, groupId);

        group.getMembers().add(member);
        groupsRepository.save(group);

        return AjaxResult.success();
    }

    // 删除群组成员
    public AjaxResult removeMember(String groupId, String userId) {
        Groups group = groupsRepository.findByGroupId(groupId);
        if(!validateUser(userId)) {
            return AjaxResult.error("用户不存在");
        }
        if (group != null) {
            group.getMembers().removeIf(member -> member.getUserId().equals(userId));
            groupsRepository.save(group);
            return AjaxResult.success();
        }
        return AjaxResult.error("删除群组成员失败");
    }

    // 更新群成员状态
    public AjaxResult updateMemberStatus(String groupId, String userId, String status) {
        Groups group = groupsRepository.findByGroupId(groupId);
        if(!validateUser(userId)) {
            return AjaxResult.error("用户不存在");
        }
        if (group != null) {
            if(status.equals("accepted")) {
                joinGroup(userId, groupId);
                group.getMembers().stream()
                        .filter(member -> member.getUserId().equals(userId))
                        .findFirst()
                        .ifPresent(member -> member.setStatus(status));
                groupsRepository.save(group);
            } else if(status.equals("deleted")) {
                leaveGroup(userId, groupId);
                removeMember(groupId, userId);
            }else {
                group.getMembers().stream()
                        .filter(member -> member.getUserId().equals(userId))
                        .findFirst()
                        .ifPresent(member -> member.setStatus(status));
                groupsRepository.save(group);
            }

            return AjaxResult.success();
        }
        return AjaxResult.error("更新群组成员状态失败");
    }

    // 更新群组成员角色
    public AjaxResult updateMemberRole(String groupId, String userId, String role) {
        Groups group = groupsRepository.findByGroupId(groupId);
        if(!validateUser(userId)) {
            return AjaxResult.error("用户不存在");
        }
        if (group != null) {
            group.getMembers().stream()
                    .filter(member -> member.getUserId().equals(userId))
                    .findFirst()
                    .ifPresent(member -> member.setRole(role));
            groupsRepository.save(group);
            return AjaxResult.success();
        }
        return AjaxResult.error("更新群组成员角色失败");
    }

    // 查询群组成员
    /*
    public AjaxResult getMembers(String groupId) {
        try {
            List<User> members = new ArrayList<>();
            List<Groups.Member> memberList = groupsRepository.findByGroupId(groupId).getMembers();
            for (Groups.Member member : memberList) {
                User user = userMapper.selectUserByUserName(member.getUserId());
                members.add(user);
            }
            return AjaxResult.success(members);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("获取群组成员失败");
        }
    }
    */

    // 查询用户所在的群组
    public AjaxResult getGroups(String userId) {
        try {
            List<Groups> groups = groupsRepository.findByMembersUserId(userId);
            return AjaxResult.success(groups);
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("获取群组列表失败");
        }
    }

    public AjaxResult updateGroupName(String groupId, String groupName) {
        try {
            Groups group = groupsRepository.findByGroupId(groupId);
            group.setGroupName(groupName);
            groupsRepository.save(group);
            return AjaxResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("修改群组名称失败");
        }
    }

    // 删除群组
    public AjaxResult deleteGroup(String groupId) {
        try {
            groupsRepository.deleteById(groupId);
            return AjaxResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("删除群组失败");
        }
    }

    /**
     * 用户加入群组
     *  - 为其队列绑定 "group.<groupId>.<userId>"
     */
    /*
    private void joinGroup(String userId, String groupId) {
        // 用户队列与群消息交换机绑定
        String queueName = "queue.user." + userId;
        String routingKey = "group." + groupId + ".*";

        Binding binding = BindingBuilder.bind(new org.springframework.amqp.core.Queue(queueName, true))
                .to(groupExchange)
                .with(routingKey);
        rabbitAdmin.declareBinding(binding);

        System.out.println("用户 " + userId + " 加入群 " + groupId +
                "，绑定RoutingKey=" + routingKey);
    }
    */
    private void joinGroup(String userId, String groupId) {
        // 用户队列与群消息交换机绑定
        String queueName = "queue.user." + userId;
        String routingKey = "group." + groupId + ".*";

        // 1. 先声明队列，确保队列存在
        Queue queue = QueueBuilder.durable(queueName).build();
        rabbitAdmin.declareQueue(queue);

        // 2. 再声明绑定
        Binding binding = BindingBuilder.bind(queue)
                .to(groupExchange)
                .with(routingKey);
        rabbitAdmin.declareBinding(binding);

        System.out.println("用户 " + userId + " 加入群 " + groupId +
                "，绑定RoutingKey=" + routingKey);
    }

    /**
     * 用户退出群组（如需解绑）
     */
    private void leaveGroup(String userId, String groupId) {
        String queueName = "queue.user." + userId;
        String routingKey = "group." + groupId + "." + userId;

        // RabbitAdmin 没有直接提供 removeBinding 的方法，需要自行构造 Binding 再执行 remove
        Binding binding = new Binding(queueName,
                Binding.DestinationType.QUEUE,
                groupExchange.getName(),
                routingKey,
                null);
        rabbitAdmin.removeBinding(binding);

        System.out.println("用户 " + userId + " 退出群 " + groupId +
                "，解绑RoutingKey=" + routingKey);
    }
}
