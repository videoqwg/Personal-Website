package com.ruoyi.common.core.domain.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Document(collection = "messages")
public class MessageDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id // 指定主键字段
    private String id;
    private String senderId;
    private String receiverId;
    private String command;
    private String commandType;
    private Instant timestamp;

    // 新增字段：用于表示是否已处理
    private boolean processed = false;

    // 新增字段：用于设置过期时间，支持 null 值表示永久存储
    @Indexed(expireAfter = "0s")  // 设置 TTL 索引
    private Instant expiryTime;

    public MessageDTO() {
    }

    public MessageDTO(String id, String senderId, String receiverId, String command, String commandType, Instant timestamp, boolean processed, Instant expiryTime) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.command = command;
        this.commandType = commandType;
        this.timestamp = timestamp;
        this.processed = processed;
        this.expiryTime = expiryTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getCommandType() {
        return commandType;
    }

    public void setCommandType(String commandType) {
        this.commandType = commandType;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isProcessed() {
        return processed;
    }

    public void setProcessed(boolean processed) {
        this.processed = processed;
    }

    public Instant getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(Instant expiryTime) {
        this.expiryTime = expiryTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MessageDTO that = (MessageDTO) o;
        return processed == that.processed &&
                Objects.equals(id, that.id) &&
                Objects.equals(senderId, that.senderId) &&
                Objects.equals(receiverId, that.receiverId) &&
                Objects.equals(command, that.command) &&
                Objects.equals(commandType, that.commandType) &&
                Objects.equals(timestamp, that.timestamp) &&
                Objects.equals(expiryTime, that.expiryTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, senderId, receiverId, command, commandType, timestamp, processed, expiryTime);
    }

    @Override
    public String toString() {
        return "MessageDTO{" +
                "id='" + id + '\'' +
                ", senderId='" + senderId + '\'' +
                ", receiverId='" + receiverId + '\'' +
                ", command='" + command + '\'' +
                ", commandType='" + commandType + '\'' +
                ", timestamp=" + timestamp +
                ", processed=" + processed +
                ", expiryTime=" + expiryTime +
                '}';
    }
}