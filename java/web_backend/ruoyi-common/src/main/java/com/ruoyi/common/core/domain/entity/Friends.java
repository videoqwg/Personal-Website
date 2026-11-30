package com.ruoyi.common.core.domain.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Document(collection = "friends")
public class Friends {
    @Id
    private String id; // MongoDB 自动生成的唯一ID
    private String userId; // 用户ID（对应 MySQL 的 User.userid）
    private List<Friend> friends; // 初始好友列表为空

    public Friends(String userId) {
        this.userId = userId;
        this.friends = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<Friend> getFriends() {
        return friends;
    }

    public void setFriends(List<Friend> friends) {
        this.friends = friends;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Friends friends1 = (Friends) o;
        return Objects.equals(id, friends1.id) &&
                Objects.equals(userId, friends1.userId) &&
                Objects.equals(friends, friends1.friends);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, friends);
    }

    @Override
    public String toString() {
        return "Friends{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", friends=" + friends +
                '}';
    }

    public static class Friend {
        private String friendId; // 好友的用户ID
        private String status; // 好友关系状态（pending/accepted/blocked）
        private LocalDateTime createdAt; // 添加好友的时间

        public Friend(String friendId, String status, LocalDateTime createdAt) {
            this.friendId = friendId;
            this.status = status;
            this.createdAt = createdAt;
        }

        public Friend() {
        }

        public String getFriendId() {
            return friendId;
        }

        public void setFriendId(String friendId) {
            this.friendId = friendId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Friend friend = (Friend) o;
            return Objects.equals(friendId, friend.friendId) &&
                    Objects.equals(status, friend.status) &&
                    Objects.equals(createdAt, friend.createdAt);
        }

        @Override
        public int hashCode() {
            return Objects.hash(friendId, status, createdAt);
        }

        @Override
        public String toString() {
            return "Friend{" +
                    "friendId='" + friendId + '\'' +
                    ", status='" + status + '\'' +
                    ", createdAt=" + createdAt +
                    '}';
        }
    }
}