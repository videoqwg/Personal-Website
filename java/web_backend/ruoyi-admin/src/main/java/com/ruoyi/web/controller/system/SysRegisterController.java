package com.ruoyi.web.controller.system;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.RegisterBody;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.service.SysRegisterService;
import com.ruoyi.system.service.ISysConfigService;

import javax.mail.internet.MimeMessage;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 注册验证
 * 
 * @author ruoyi
 */
@RestController
public class SysRegisterController extends BaseController
{
    @Autowired
    private SysRegisterService registerService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")  // 自动注入发件人邮箱
    private String fromEmail;


    @PostMapping("/register")
    public AjaxResult register(@RequestBody SysUser user)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.register(user);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }
    /*
    @PostMapping("/send")
    public AjaxResult sendSms(@RequestBody Map<String,String> params) {
        String phone = params.get("phone");
        String code = generateRandomCode(); // 生成6位随机数字
        boolean success = smsService.sendSms(phone, code);
        if (success) {
            redisTemplate.opsForValue().set("SMS_CODE:" + phone, code, 30, TimeUnit.MINUTES);
            return AjaxResult.success();
        }
        return AjaxResult.error("短信发送失败");
    }
    */

    // 在Controller层添加频率限制（示例）
    @PostMapping("/send")
    public AjaxResult sendEmailCode(@RequestBody Map<String, String> params) {
        String email = params.get("email");
        String rateLimitKey = "EMAIL_CODE_SENT:" + email;

        // 原子性设置频率锁
        Boolean isAbsent = redisTemplate.opsForValue().setIfAbsent(
                rateLimitKey, "1", 60, TimeUnit.SECONDS
        );
        if (Boolean.FALSE.equals(isAbsent)) {
            return AjaxResult.error("请勿频繁请求验证码");
        }

        // 生成并存储验证码
        String code = this.generateRandomCode();
        String codeKey = "SMS_CODE:" + email;
        redisTemplate.opsForValue().set(codeKey, code, 30, TimeUnit.MINUTES);

        // 发送邮件并处理结果
        try {
            if (this.sendEmail(email, code)) {
                return AjaxResult.success();
            } else {
                redisTemplate.delete(rateLimitKey); // 发送失败，清除频率锁
                return AjaxResult.error("验证码发送失败");
            }
        } catch (Exception e) {
            redisTemplate.delete(rateLimitKey);
            return AjaxResult.error("发送异常，请重试");
        }
    }


    @PostMapping("/verify")
    public AjaxResult verifyCode(@RequestBody Map<String,String> params) {
        String email = params.get("email");
        String inputCode = params.get("code");
        String storedCode = redisTemplate.opsForValue().get("SMS_CODE:" + email);

        if (inputCode != null && inputCode.equals(storedCode)) {
            redisTemplate.delete("SMS_CODE:" + email);
            return AjaxResult.success();
        }
        return AjaxResult.error("验证码错误");
    }

    private String generateRandomCode() {
        return String.valueOf((int)((Math.random() * 9 + 1) * 100000));
    }

    private boolean sendEmail(String toEmail, String code) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // 设置发件人、收件人
            helper.setFrom(fromEmail);  // 发件人固定为系统邮箱
            helper.setTo(toEmail);       // 收件人由用户输入

            // 邮件内容
            helper.setSubject("您的注册验证码");
            String htmlContent = "<p>您的验证码是：<strong>" + code + "</strong></p>"
                    + "<p>有效期30分钟，请勿泄露给他人。</p>";
            helper.setText(htmlContent, true);  // true表示启用HTML

            mailSender.send(message);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


}
