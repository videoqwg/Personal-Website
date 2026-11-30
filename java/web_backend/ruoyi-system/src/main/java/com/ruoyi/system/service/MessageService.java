package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.entity.MessageDTO;
import com.ruoyi.common.core.domain.AjaxResult;

import java.util.List;
import java.util.Map;

public interface MessageService {
    AjaxResult sendMessage(MessageDTO message);
    AjaxResult sendGroupMessage(MessageDTO message);
    Map<String, List<MessageDTO>> processMessages(String senderId);
    AjaxResult syncMessages(String timestamp, String userId, String commandType);
    /**
     * 获取消息总数
     */
    public long getTotalMessages();

    /**
     * 获取最近7天每天的消息数量（以列表形式返回）
     */
    public List<Long> getMessagesCountLast7Days();
}
