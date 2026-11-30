package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.entity.MessageDTO;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system.mapper.MessageRepository;
import com.ruoyi.system.service.FriendsService;
import com.ruoyi.system.service.MessageService;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static com.ruoyi.system.config.RabbitMQConfig.GROUP_EXCHANGE;
import static com.ruoyi.system.config.RabbitMQConfig.INSTRUCTION_EXCHANGE;


@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private FriendsService friendsService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 给指定用户发送指令/消息
     */
    public AjaxResult sendMessage(MessageDTO message) {
        try {
            String routingKey = "user." + message.getReceiverId();

            rabbitTemplate.convertAndSend(
                    INSTRUCTION_EXCHANGE,
                    routingKey,
                    message
            );

            messageRepository.save(message);
            System.out.println("【指令发送】" + message);
            return AjaxResult.success();
        } catch (AmqpException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    public AjaxResult sendGroupMessage(MessageDTO message) {
        // RoutingKey: group.<groupId>.*
        // 所有绑定了 group.<groupId>.<xxx> 的用户队列，均可收到此消息
        try {
            String routingKey = String.format("group.%s.*", message.getReceiverId());

            rabbitTemplate.convertAndSend(GROUP_EXCHANGE, routingKey, message);

            messageRepository.save(message);
            System.out.printf("[群消息] %s -> 群[%s]: %s\n", message.getSenderId(), message.getReceiverId(), message.getCommand());
            return AjaxResult.success();
        } catch (AmqpException e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    public AjaxResult addFriend(MessageDTO message){
        Optional<MessageDTO> existingMessage = messageRepository.findBySenderIdAndReceiverIdAndCommand(
                message.getSenderId(),
                message.getReceiverId(),
                message.getCommand()
        );
        if (existingMessage.isPresent()) {
            return AjaxResult.error("已发送过好友请求");
        }
        sendMessage(message);
        return friendsService.addFriend(message.getSenderId(), message.getReceiverId());
    }

    public Map<String,List<MessageDTO>> processMessages(String receiverId) {
        // 查询 senderId 为 123 且 processed 为 false 的所有记录
        List<MessageDTO> messages = messageRepository.findByReceiverIdAndProcessed(receiverId, false);

        // 根据 commandType 分组
        List<MessageDTO> Commands = messages.stream()
                .filter(message -> "command".equals(message.getCommandType()))
                .collect(Collectors.toList());

        List<MessageDTO> Chats = messages.stream()
                .filter(message -> "chat".equals(message.getCommandType()))
                .collect(Collectors.toList());

        Map<String, List<MessageDTO>> data = new HashMap<>();
        data.put("commands", Commands);
        data.put("chats", Chats);

        return data;
    }

    @Override
    public AjaxResult syncMessages(String timestamp, String userId, String commandType) {
        List<MessageDTO> receivedMessages;
        List<MessageDTO> sendMessages;
        if(timestamp == null){
            try {
                if(Objects.equals(commandType, "notification")){
                    Instant currentTime = Instant.now();
                    // 时区问题需要加8小时
                    Instant newTime = currentTime.plus(Duration.ofHours(8));
                    // 查询用户接收到的消息
                    receivedMessages = messageRepository.findByReceiverIdAndCommandTypeAndExpiryTimeGreaterThan(userId, commandType, newTime);
                    // 查询用户发送的消息
                    sendMessages = messageRepository.findBySenderIdAndCommandTypeAndExpiryTimeGreaterThan(userId, commandType, newTime);
                }else {
                    // 查询用户接收到的消息
                    receivedMessages = messageRepository.findByReceiverIdAndCommandType(userId, commandType);
                    // 查询用户发送的消息
                    sendMessages = messageRepository.findBySenderIdAndCommandType(userId, commandType);
                }
                // 合并消息并按时间戳排序
                List<MessageDTO> allMessages = new ArrayList<>();
                allMessages.addAll(receivedMessages);
                allMessages.addAll(sendMessages);

                // 按时间戳排序消息
                allMessages.sort(Comparator.comparing(MessageDTO::getTimestamp));

                return AjaxResult.success(allMessages);
            } catch (Exception e) {
                e.printStackTrace();
                return AjaxResult.error("同步消息失败" + e.getMessage());
            }
        }else {
            try {
                Instant timestampDate = Instant.parse(timestamp);
                receivedMessages = messageRepository.findByReceiverIdAndCommandTypeAndTimestampGreaterThan(userId, commandType, timestampDate);
                // 查询时间戳之后用户发送的消息
                sendMessages = messageRepository.findBySenderIdAndCommandTypeAndTimestampGreaterThan(userId, commandType, timestampDate);
                // 合并消息并按时间戳排序
                List<MessageDTO> allMessages = new ArrayList<>();
                allMessages.addAll(receivedMessages);
                allMessages.addAll(sendMessages);

                // 按时间戳排序消息
                allMessages.sort(Comparator.comparing(MessageDTO::getTimestamp));

                return AjaxResult.success(allMessages);
            } catch (Exception e) {
                e.printStackTrace();
                return AjaxResult.error("同步消息失败" + e.getMessage());
            }
        }
    }

    /**
     * 获取消息总数
     */
    public long getTotalMessages() {
        return messageRepository.getTotalMessages();
    }

    /**
     * 获取最近7天每天的消息数量（以列表形式返回）
     */
    public List<Long> getMessagesCountLast7Days() {
        // 以系统默认时区为例
        ZoneId zoneId = ZoneId.systemDefault();
        // 今天日期（例如：2025-03-06）
        LocalDate today = LocalDate.now(zoneId);
        // 起始日期为今天往前6天（共7天）
        LocalDate startDate = today.minusDays(6);

        // 转换为 Instant（以每天的 0 点为界）
        Instant startInstant = startDate.atStartOfDay(zoneId).toInstant();
        // 截止到明天的 0 点，这样可以包含今天所有数据
        Instant endInstant = today.plusDays(1).atStartOfDay(zoneId).toInstant();

        // 定义日期格式（与 MongoDB 中 dateToString 保持一致）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // 构造聚合流水线
        Aggregation aggregation = Aggregation.newAggregation(
                // 筛选指定时间段内的记录
                Aggregation.match(Criteria.where("timestamp").gte(startInstant).lt(endInstant)),
                // 将 timestamp 转换成日期字符串
                Aggregation.project("timestamp")
                        .andExpression("dateToString('%Y-%m-%d', timestamp)").as("day"),
                // 按 day 分组并统计数量
                Aggregation.group("day").count().as("count"),
                // 按日期排序
                Aggregation.sort(Sort.by("_id").ascending())
        );

        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, "messages", Document.class);

        // 将聚合结果转换为 Map：key 为日期字符串，value 为消息数量
        Map<String, Integer> countMap = new HashMap<>();
        for (Document doc : results.getMappedResults()) {
            String day = doc.getString("_id");
            int count = doc.getInteger("count", 0);
            countMap.put(day, count);
        }

        // 构造最终的7天列表，若某天无数据则填0
        List<Long> dailyCounts = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = startDate.plusDays(i);
            String dayStr = day.format(formatter);
            dailyCounts.add((long) countMap.getOrDefault(dayStr, 0));
        }

        return dailyCounts;
    }
}
