package com.ruoyi.web.controller.system;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.service.GroupsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/system/user")
public class GroupsController {
    @Autowired
    private GroupsService groupsService;

    @Autowired
    private TokenService tokenService;

    @GetMapping("/getGroups")
    public AjaxResult getGroups(HttpServletRequest request) {
        LoginUser loginUser = null;
        try {
            loginUser = tokenService.getLoginUser(request);
        } catch (Exception e) {
            return AjaxResult.error("登录失效，请重新登录");
        }
        if(loginUser == null)
            return AjaxResult.error("登录失效，请重新登录");
        return groupsService.getGroups(loginUser.getUsername());
    }

    @PostMapping("/createGroup")
    public AjaxResult createGroup(@RequestBody Map<String, String> group) {
        return groupsService.initGroups(group.get("userId"), group.get("groupName"));
    }

    @PostMapping("/addMember")
    public AjaxResult addMember(@RequestBody Map<String, String> member) {
        return groupsService.addMember(member.get("groupId"), member.get("memberId"),member.get("nickName"));
    }

    // 修改成员状态
    @PutMapping("/updateMember")
    public AjaxResult updateMember(@RequestBody Map<String, String> member) {
        return groupsService.updateMemberStatus(member.get("groupId"), member.get("memberId"), member.get("status"));
    }


}
