package com.ruoyi.common.core.domain.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Document(collection = "groups")
public class Groups {
    @Id
    private String id;  // MongoDB 自动生成的唯一ID
    private String userId;  // 创建者的用户ID
    private String groupId;
    private String groupName;
    private List<Member> members;
    private LocalDateTime createdAt;

    public Groups() {
    }

    public Groups(String id, String userId, String groupId, String groupName, List<Member> members, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.groupId = groupId;
        this.groupName = groupName;
        this.members = members;
        this.createdAt = createdAt;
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

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void setMembers(List<Member> members) {
        this.members = members;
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
        Groups groups = (Groups) o;
        return Objects.equals(id, groups.id) &&
                Objects.equals(userId, groups.userId) &&
                Objects.equals(groupId, groups.groupId) &&
                Objects.equals(groupName, groups.groupName) &&
                Objects.equals(members, groups.members) &&
                Objects.equals(createdAt, groups.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, groupId, groupName, members, createdAt);
    }

    @Override
    public String toString() {
        return "Groups{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", groupId='" + groupId + '\'' +
                ", groupName='" + groupName + '\'' +
                ", members=" + members +
                ", createdAt=" + createdAt +
                '}';
    }

    public static class Member {
        private String userId;
        private String role;
        private String nickName;
        private String status;
        private LocalDateTime joinedAt;

        public Member() {
        }

        public Member(String userId, String role, String status, LocalDateTime joinedAt) {
            this.userId = userId;
            this.role = role;
            this.status = status;
            this.joinedAt = joinedAt;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getNickName() {
            return nickName;
        }

        public void setNickName(String nickName) {
            this.nickName = nickName;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }

        public void setJoinedAt(LocalDateTime joinedAt) {
            this.joinedAt = joinedAt;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Member member = (Member) o;
            return Objects.equals(userId, member.userId) &&
                    Objects.equals(role, member.role) &&
                    Objects.equals(status, member.status) &&
                    Objects.equals(joinedAt, member.joinedAt) &&
                    Objects.equals(nickName, member.nickName);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, role, status, joinedAt);
        }

        @Override
        public String toString() {
            return "Member{" +
                    "userId='" + userId + '\'' +
                    ", nickName=" + nickName +
                    ", role='" + role + '\'' +
                    ", status='" + status + '\'' +
                    ", joinedAt=" + joinedAt +
                    '}';
        }
    }
}