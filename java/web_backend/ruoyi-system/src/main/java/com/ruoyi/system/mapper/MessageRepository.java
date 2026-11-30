package com.ruoyi.system.mapper;

import com.ruoyi.common.core.domain.entity.MessageDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
public interface MessageRepository extends MongoRepository<MessageDTO, String> {
    // 根据 senderId、receiverId 和 command 查询指令
    Optional<MessageDTO> findBySenderIdAndReceiverIdAndCommand(String senderId, String receiverId, String command);
    List<MessageDTO> findByReceiverIdAndProcessed(String receiverId, boolean processed);
    List<MessageDTO> findByReceiverIdAndCommandTypeAndTimestampGreaterThan(String senderId,String commandType, Instant timestamp);
    List<MessageDTO> findBySenderIdAndCommandTypeAndTimestampGreaterThan(String senderId,String commandType, Instant timestamp);
    List<MessageDTO> findByReceiverIdAndCommandTypeAndExpiryTimeGreaterThan(String senderId,String commandType, Instant timestamp);
    List<MessageDTO> findBySenderIdAndCommandTypeAndExpiryTimeGreaterThan(String senderId,String commandType, Instant timestamp);
    List<MessageDTO> findByReceiverIdAndCommandType(String receiverId, String commandType);
    List<MessageDTO> findBySenderIdAndCommandType(String senderId, String commandType);
    @Query(value = "{}", count = true)
    long getTotalMessages();

    // 获取最近7天每天的消息量
    @Aggregation(pipeline = {
            "{ $match: { timestamp: { $gte: ?0 } } }",
            "{ $project: { _id: { $dateToString: { format: '%Y-%m-%d', date: '$timestamp' } }, count: 1 } }",
            "{ $group: { _id: '$_id', count: { $sum: 1 } } }",
            "{ $sort: { _id: 1 } }"
    })
    List<Map<String, Object>> getMessagesCountLast7Days(Instant fromDate);
}



