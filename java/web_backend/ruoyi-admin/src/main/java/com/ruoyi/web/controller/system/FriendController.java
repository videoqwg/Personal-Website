package com.ruoyi.web.controller.system;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.FriendsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/system/user")
public class FriendController {
    // 本应该将其合并到UserController中，但是内容过多不好修改，故将其分开

    @Autowired
    private FriendsService friendsService;

    @Autowired
    private TokenService tokenService;

    @GetMapping("/getFriends")
    public AjaxResult getFriends(HttpServletRequest request) {
        LoginUser loginUser = null;
        try {
            loginUser = tokenService.getLoginUser(request);
        } catch (Exception e) {
            return AjaxResult.error("登录失效，请重新登录");
        }
        if(loginUser == null)
            return AjaxResult.error("登录失效，请重新登录");
        return friendsService.getFriends(loginUser.getUsername());
    }

    @PostMapping("/addFriend")
    public AjaxResult addFriend(HttpServletRequest request, @RequestBody Map<String, String> friend) {
        LoginUser loginUser = null;
        try {
            loginUser = tokenService.getLoginUser(request);
        } catch (Exception e) {
            return AjaxResult.error("登录失效，请重新登录");
        }
        if(loginUser == null)
            return AjaxResult.error("登录失效，请重新登录");
        return friendsService.addFriend(loginUser.getUsername(), friend.get("friend"));
    }

}
