package com.ruoyi.framework.web.service;

import com.ruoyi.common.core.domain.entity.Friends;
import com.ruoyi.common.core.domain.entity.Groups;
import com.ruoyi.system.config.Manager.DynamicListenerManager;
import com.ruoyi.system.mapper.FriendsRepository;
import com.ruoyi.system.mapper.GroupsRepository;
import com.ruoyi.system.service.FriendsService;
import com.ruoyi.system.service.GroupsService;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.RegisterBody;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.exception.user.CaptchaException;
import com.ruoyi.common.exception.user.CaptchaExpireException;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncFactory;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysUserService;

import java.util.List;

/**
 * 注册校验方法
 * 
 * @author ruoyi
 */
@Component
public class SysRegisterService
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private RedisCache redisCache;

    @Autowired
    private FriendsRepository friendsRepository;

    @Autowired
    private GroupsRepository groupsRepository;

    @Autowired
    private FriendsService friendsService;

    @Autowired
    private GroupsService groupsService;
    @Autowired
    private AmqpAdmin rabbitAdmin; // 即 RabbitAdmin

    @Autowired
    private TopicExchange instructionExchange;

    @Autowired
    private TopicExchange groupExchange;

    /**
     * 注册
     */
    public String register(SysUser registerBody)
    {
        String msg = "", username = registerBody.getUserName(), password = registerBody.getPassword(), nickname = registerBody.getNickName();
        SysUser sysUser = new SysUser();
        sysUser.setUserName(username);

        if (StringUtils.isEmpty(username))
        {
            msg = "用户名不能为空";
        }
        else if (StringUtils.isEmpty(password))
        {
            msg = "用户密码不能为空";
        }
        else if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH)
        {
            msg = "账户长度必须在2到20个字符之间";
        }
        else if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH)
        {
            msg = "密码长度必须在5到20个字符之间";
        }
        else if (!userService.checkUserNameUnique(sysUser))
        {
            msg = "保存用户'" + username + "'失败，注册账号已存在";
        }
        else
        {
            sysUser.setNickName(nickname);
            sysUser.setPassword(SecurityUtils.encryptPassword(password));
            Long[] roleIds = new Long[] { 2L };
            sysUser.setRoleIds(roleIds);
            boolean regFlag = userService.registerUser(sysUser);
            SysUser user = userService.selectUserByUserName(username);
            userService.insertUserAuth(user.getUserId(),roleIds);
            Friends friends = new Friends(username);
            friendsRepository.save(friends);
            createUserQueueAndBinding(username);
            if(!nickname.equals("18770701003")){
                friendsService.addFriend(username,"18770701003");
                groupsService.addMember("1",username,nickname);
            }else{
                groupsService.initGroups("18770701003","测试群");
            }

            if (!regFlag)
            {
                msg = "注册失败,请联系系统管理人员";
            }
            else
            {
                AsyncManager.me().execute(AsyncFactory.recordLogininfor(username, Constants.REGISTER, MessageUtils.message("user.register.success")));
            }
        }
        return msg;
    }

    /**
     * 校验验证码
     * 
     * @param username 用户名
     * @param code 验证码
     * @param uuid 唯一标识
     * @return 结果
     */
    public void validateCaptcha(String username, String code, String uuid)
    {
        String verifyKey = CacheConstants.CAPTCHA_CODE_KEY + StringUtils.nvl(uuid, "");
        String captcha = redisCache.getCacheObject(verifyKey);
        redisCache.deleteObject(verifyKey);
        if (captcha == null)
        {
            throw new CaptchaExpireException();
        }
        if (!code.equalsIgnoreCase(captcha))
        {
            throw new CaptchaException();
        }
    }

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
}
