package org.xdclass.mockdemo.welfare.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("welfare_order_error")
public class WelfareOrderError implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderId;

    private Long userId;

    private Long packageId;

    private String address;

    private String errorMsg;

    private String payload;

    private LocalDateTime createTime;
}
