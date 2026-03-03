package org.xdclass.mockdemo.welfare.consumer;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.xdclass.mockdemo.welfare.mapper.WelfareOrderErrorMapper;
import org.xdclass.mockdemo.welfare.dto.OrderMessage;
import org.xdclass.mockdemo.welfare.model.WelfareOrderError;

import java.time.LocalDateTime;

@Slf4j
@Component
public class DeadLetterConsumer {

    @Autowired
    private WelfareOrderErrorMapper welfareOrderErrorMapper;

    @RabbitListener(queues = "dlx.queue")
    public void consumeDeadLetter(String msg) {
        log.error("收到死信消息: {}", msg);
        try {
            OrderMessage orderMessage = JSON.parseObject(msg, OrderMessage.class);
            WelfareOrderError error = new WelfareOrderError();
            error.setOrderId(orderMessage.getOrderId());
            error.setUserId(orderMessage.getUserId());
            error.setPackageId(orderMessage.getPackageId());
            error.setAddress(orderMessage.getAddress());
            error.setPayload(msg);
            error.setErrorMsg("订单入库失败，进入死信队列");
            error.setCreateTime(LocalDateTime.now());

            welfareOrderErrorMapper.insert(error);
            log.info("死信消息已记录到数据库: {}", orderMessage.getOrderId());
        } catch (Exception e) {
            log.error("处理死信消息失败", e);
        }
    }
}
