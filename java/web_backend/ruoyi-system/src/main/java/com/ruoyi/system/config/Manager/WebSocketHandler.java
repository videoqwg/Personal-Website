package com.ruoyi.system.config.Manager;

import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class WebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketHandler.class);

    // 用于管理 WebSocket 会话
    private final WebSocketSessionManager sessionManager = new WebSocketSessionManager();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        try {
            // 替换 var 为显式类型 Map<String, String>
            Map<String, String> params = UriComponentsBuilder.fromUri(session.getUri())
                    .build()
                    .getQueryParams()
                    .toSingleValueMap();

            // 从查询参数中获取 userId
            String userId = params.get("userId");

            if (userId != null) {
                // 将 session 添加到 sessionManager
                sessionManager.addSession(userId, session);
                logger.info("用户已连接: {}", userId);
            } else {
                // 如果 userId 缺失，记录警告并关闭 session
                logger.warn("User ID is missing in the WebSocket request");
                session.close();
            }
        } catch (Exception e) {
            // 捕获并记录异常
            logger.error("Error during WebSocket connection establishment", e);
            try {
                // 尝试关闭 session
                session.close();
            } catch (Exception closeEx) {
                logger.error("Error closing WebSocket session", closeEx);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        String userId = sessionManager.getUserId(session);
        if (userId != null) {
            sessionManager.removeSession(userId);
            logger.info("Connection closed for user: {}", userId);
        } else {
            logger.warn("Unable to find user ID for the closed session");
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        logger.info("Message received: {}", message.getPayload());
        // 可根据业务需求实现具体的消息处理逻辑
    }
}


