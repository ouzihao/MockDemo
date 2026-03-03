package org.xdclass.mockdemo.welfare.consumer;

import com.alibaba.fastjson.JSON;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.xdclass.mockdemo.welfare.dto.OrderMessage;
import org.xdclass.mockdemo.welfare.entity.WelfareOrder;
import org.xdclass.mockdemo.welfare.mapper.WelfareOrderMapper;
import org.xdclass.mockdemo.welfare.mapper.WelfarePackageMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

@Component
public class WelfareOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(WelfareOrderConsumer.class);

    @Autowired
    private WelfareOrderMapper orderMapper; // MyBatis-Plus Mapper

    @Autowired
    private WelfarePackageMapper packageMapper;

    @Autowired(required = false) // Allow RabbitTemplate to be null if not configured
    private RabbitTemplate rabbitTemplate;

    @KafkaListener(topics = "welfare-order-topic", groupId = "welfare-group")
    @Transactional
    public void consumeOrder(ConsumerRecord<String, String> record) {
        OrderMessage msg = JSON.parseObject(record.value(), OrderMessage.class);

        // 1. 业务校验与落盘入库
        try {
            WelfareOrder order = new WelfareOrder();
            order.setOrderId(msg.getOrderId());
            order.setUserId(msg.getUserId());
            order.setPackageId(msg.getPackageId());
            order.setAddress(msg.getAddress());
            order.setCreateTime(LocalDateTime.now());
            order.setStatus(0); // 0: Created

            // 模拟异常，用于测试死信队列
            if (msg.getUserId() == 8888) {
                throw new RuntimeException("模拟入库失败异常");
            }

            // DB 层面也需对 orderId 做唯一索引，防止极端重复消息
            orderMapper.insert(order);

            // 扣减数据库库存
            packageMapper.decrementStock(msg.getPackageId());

            // 2. 订单创建成功，发 RabbitMQ 触发后续流程（如发短信）
            if (rabbitTemplate != null) {
                rabbitTemplate.convertAndSend("notify.exchange", "notify.sms", String.valueOf(msg.getUserId()));
            } else {
                log.warn("RabbitTemplate is not available, skipping notification for user: {}", msg.getUserId());
            }

        } catch (Exception e) {
            // 入库失败，触发重试或放入 RabbitMQ 死信队列人工介入
            log.error("订单入库失败", e);
            if (rabbitTemplate != null) {
                rabbitTemplate.convertAndSend("dlx.exchange", "dlx.routing", record.value());
            }
        }
    }
}
