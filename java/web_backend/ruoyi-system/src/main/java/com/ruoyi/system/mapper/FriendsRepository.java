package com.ruoyi.system.mapper;

import com.ruoyi.common.core.domain.entity.Friends;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FriendsRepository extends MongoRepository<Friends, String> {
    Friends findByUserId(String userId);
}

