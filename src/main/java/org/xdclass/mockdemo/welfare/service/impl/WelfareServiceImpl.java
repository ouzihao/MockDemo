package org.xdclass.mockdemo.welfare.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.xdclass.mockdemo.welfare.dto.GrabRequest;
import org.xdclass.mockdemo.welfare.dto.OrderMessage;
import org.xdclass.mockdemo.welfare.dto.Result;
import org.xdclass.mockdemo.welfare.dto.WelfarePackageDTO;
import org.xdclass.mockdemo.welfare.entity.WelfareOrder;
import org.xdclass.mockdemo.welfare.entity.WelfarePackage;
import org.xdclass.mockdemo.welfare.mapper.WelfareOrderMapper;
import org.xdclass.mockdemo.welfare.mapper.WelfarePackageMapper;
import org.xdclass.mockdemo.welfare.service.WelfareService;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class WelfareServiceImpl implements WelfareService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private WelfareOrderMapper orderMapper;

    @Autowired
    private WelfarePackageMapper packageMapper;

    private DefaultRedisScript<Long> deductScript;

    private DefaultRedisScript<Long> rollbackScript;

    @PostConstruct
    public void init() {
        deductScript = new DefaultRedisScript<>();
        deductScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("stock_deduct.lua")));
        deductScript.setResultType(Long.class);

        rollbackScript = new DefaultRedisScript<>();
        rollbackScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("stock_rollback.lua")));
        rollbackScript.setResultType(Long.class);
    }

    @Override
    public Result<String> grabWelfare(GrabRequest req) {
        String stockKey = "welfare:stock:" + req.getPackageId();
        String userRecordKey = "welfare:record:" + req.getPackageId() + ":" + req.getUserId();

        // 1. 执行 Lua 脚本进行原子扣减
        List<String> keys = Arrays.asList(stockKey, userRecordKey);
        Long result = redisTemplate.execute(deductScript, keys);

        if (result == null) {
            return Result.error("系统异常");
        }

        if (result == -1) {
            return Result.error("您已经领取过该福利啦！");
        } else if (result == 0) {
            return Result.error("手慢了，福利已发完！");
        }

        // 2. 扣减成功，生成订单并异步发送到 Kafka
        String orderId = IdUtil.getSnowflakeNextIdStr();
        OrderMessage msg = new OrderMessage(orderId, req.getUserId(), req.getPackageId(), req.getAddress());

        kafkaTemplate.send("welfare-order-topic", JSON.toJSONString(msg));

        // 3. 快速返回
        return Result.success("抢购成功，正在处理发货！", orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> cancelOrder(String orderId, Long userId) {
        // 1. 查询订单
        WelfareOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            return Result.error("非法操作");
        }
        if (order.getStatus() != 0) { // 假设 0 为初始状态
            return Result.error("订单状态不支持取消");
        }

        // 2. 更新订单状态为已取消 (-1)
        WelfareOrder updateOrder = new WelfareOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setStatus(-1);
        
        int rows = orderMapper.updateById(updateOrder);
        if (rows == 0) {
            return Result.error("取消失败，订单状态可能已变更");
        }

        // 3. 回滚 Redis 库存和用户记录
        String stockKey = "welfare:stock:" + order.getPackageId();
        String userRecordKey = "welfare:record:" + order.getPackageId() + ":" + userId;
        
        List<String> keys = Arrays.asList(stockKey, userRecordKey);
        // 使用 rollbackScript
        Long rollbackResult = redisTemplate.execute(rollbackScript, keys);

        return Result.success("订单取消成功", null);
    }

    @Override
    public List<WelfarePackageDTO> getWelfarePackageList() {
        List<WelfarePackage> packages = packageMapper.selectList(null);
        List<WelfarePackageDTO> dtoList = new ArrayList<>();

        if (packages != null) {
            for (WelfarePackage pkg : packages) {
                WelfarePackageDTO dto = new WelfarePackageDTO();
                BeanUtils.copyProperties(pkg, dto);

                // 从 Redis 获取实时库存
                String stockKey = "welfare:stock:" + pkg.getId();
                String stockStr = redisTemplate.opsForValue().get(stockKey);

                if (stockStr != null) {
                    dto.setCurrentStock(Integer.parseInt(stockStr));
                } else {
                    dto.setCurrentStock(0);
                }
                dtoList.add(dto);
            }
        }
        return dtoList;
    }
}