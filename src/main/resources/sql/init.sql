CREATE DATABASE IF NOT EXISTS welfare_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE welfare_db;

-- 礼包表
CREATE TABLE IF NOT EXISTS `welfare_package` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) NOT NULL COMMENT '礼包标题',
  `description` varchar(255) DEFAULT NULL COMMENT '礼包描述',
  `total_stock` int(11) NOT NULL DEFAULT '0' COMMENT '总库存',
  `start_time` datetime DEFAULT NULL COMMENT '开始抢购时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束抢购时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='福利礼包表';

-- 订单表
CREATE TABLE IF NOT EXISTS `welfare_order` (
  `order_id` varchar(64) NOT NULL COMMENT '订单ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `package_id` bigint(20) NOT NULL COMMENT '礼包ID',
  `address` varchar(255) DEFAULT NULL COMMENT '收货地址',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `status` int(11) DEFAULT '0' COMMENT '状态: 0-已创建, 1-已完成, -1-已取消',
  PRIMARY KEY (`order_id`),
  KEY `idx_user_pkg` (`user_id`, `package_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='福利订单表';

-- 插入测试数据
INSERT INTO `welfare_package` (`id`, `title`, `description`, `total_stock`, `start_time`, `end_time`) 
VALUES (1001, '新手福利大礼包', '包含代金券和实物奖品', 100, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY));
