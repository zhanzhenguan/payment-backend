/*
 Navicat Premium Dump SQL

 Source Server         : vm-main-mysql
 Source Server Type    : MySQL
 Source Server Version : 80045 (8.0.45)
 Source Host           : 192.168.136.128:3306
 Source Schema         : payment_demo

 Target Server Type    : MySQL
 Target Server Version : 80045 (8.0.45)
 File Encoding         : 65001

 Date: 07/12/2026 15:58:50
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_order_info
-- ----------------------------
DROP TABLE IF EXISTS `t_order_info`;
CREATE TABLE `t_order_info`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '订单id',
  `title` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单标题',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商户订单编号',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户id',
  `product_id` bigint NULL DEFAULT NULL COMMENT '支付产品id',
  `total_fee` int NULL DEFAULT NULL COMMENT '订单金额(分)',
  `code_url` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单二维码连接',
  `order_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '订单状态',
  `payment_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付类型',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_order_info
-- ----------------------------
INSERT INTO `t_order_info` VALUES (1, 'Java课程', 'ORDER_20261007165428904', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6TqLVenl4GQ4', '超时已关闭', '微信', '2026-10-07 08:54:28', '2026-11-15 14:47:43');
INSERT INTO `t_order_info` VALUES (2, '大数据课程', 'ORDER_20261007165451849', NULL, 2, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6hiTAbhAzKTr', '超时已关闭', '微信', '2026-10-07 08:54:51', '2026-11-15 14:47:44');
INSERT INTO `t_order_info` VALUES (3, 'AI课程', 'ORDER_20261007171516997', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6Zo7YwbG6UW2', '超时已关闭', '微信', '2026-10-07 09:15:16', '2026-11-15 14:47:45');
INSERT INTO `t_order_info` VALUES (4, 'AI课程', 'ORDER_20261007180357201', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6TqLVegW7DGt', '超时已关闭', '微信', '2026-10-07 10:03:57', '2026-11-15 14:47:46');
INSERT INTO `t_order_info` VALUES (5, 'AI课程', 'ORDER_20261007181930762', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN7m1Gb17cvwIt', '用户已取消', '微信', '2026-10-07 10:19:30', '2026-11-15 14:47:47');
INSERT INTO `t_order_info` VALUES (6, 'Java课程', 'ORDER_20261007182001808', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6ByHLmxX7K1U', '用户已取消', '微信', '2026-10-07 10:20:01', '2026-11-15 14:47:48');
INSERT INTO `t_order_info` VALUES (7, 'Java课程', 'ORDER_20261007193426017', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN7m1Gb17HoQFo', '超时已关闭', '微信', '2026-10-07 11:34:26', '2026-11-15 14:47:49');
INSERT INTO `t_order_info` VALUES (8, '前端课程', 'ORDER_20261007193454324', NULL, 3, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6eV9yRJfkZoW', '超时已关闭', '微信', '2026-10-07 11:34:54', '2026-11-15 14:47:50');
INSERT INTO `t_order_info` VALUES (9, 'AI课程', 'ORDER_20261007193506507', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN7eSs74tEwjFi', '已退款', '微信', '2026-10-07 11:35:06', '2026-11-15 14:47:50');
INSERT INTO `t_order_info` VALUES (10, 'Java课程', 'ORDER_20261008221707152', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6os7E8fXkvYU', '超时已关闭', '微信', '2026-10-08 14:17:07', '2026-11-15 14:47:51');
INSERT INTO `t_order_info` VALUES (11, 'Java课程', 'ORDER_20261008222010288', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN7ndybG8aaNGn', '已退款', '微信', '2026-10-08 14:20:10', '2026-11-15 14:47:52');
INSERT INTO `t_order_info` VALUES (12, 'Java课程', 'ORDER_20261008223159907', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN75lu1OmdHMRJ', '超时已关闭', '微信', '2026-10-08 14:31:59', '2026-11-15 14:47:53');
INSERT INTO `t_order_info` VALUES (13, 'AI课程', 'ORDER_20261008223206608', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN749C19v7gURu', '超时已关闭', '微信', '2026-10-08 14:32:06', '2026-11-15 14:47:54');
INSERT INTO `t_order_info` VALUES (14, '大数据课程', 'ORDER_20261008223801890', NULL, 2, 1, 'weixin://wxpay/bizpayurl?pr=5QQN6pDZEMV83w3Z', '用户已取消', '微信', '2026-10-08 14:38:01', '2026-11-15 14:47:54');
INSERT INTO `t_order_info` VALUES (15, 'AI课程', 'ORDER_20261008223805952', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN749C19zerx68', '用户已取消', '微信', '2026-10-08 14:38:05', '2026-11-15 14:47:57');
INSERT INTO `t_order_info` VALUES (16, 'AI课程', 'ORDER_20261115224636278', NULL, 5, 1, NULL, '超时已关闭', '支付宝', '2026-11-15 14:46:37', '2026-11-15 14:54:01');
INSERT INTO `t_order_info` VALUES (17, 'Java课程', 'ORDER_20261115224718816', NULL, 1, 1, 'weixin://wxpay/bizpayurl?pr=5QQN8GeMUI7qSZfp', '用户已取消', '微信', '2026-11-15 14:47:18', '2026-11-15 15:26:21');
INSERT INTO `t_order_info` VALUES (18, 'AI课程', 'ORDER_20261115225536960', NULL, 5, 1, NULL, '超时已关闭', '支付宝', '2026-11-15 14:55:36', '2026-11-15 14:56:00');
INSERT INTO `t_order_info` VALUES (19, 'AI课程', 'ORDER_20261115225740317', NULL, 5, 1, NULL, '超时已关闭', '支付宝', '2026-11-15 14:57:40', '2026-11-15 14:58:01');
INSERT INTO `t_order_info` VALUES (20, '前端课程', 'ORDER_20261115231532964', NULL, 3, 1, 'weixin://wxpay/bizpayurl?pr=5QQN8ICwW1BA72T9', '用户已取消', '微信', '2026-11-15 15:15:32', '2026-11-15 15:26:23');
INSERT INTO `t_order_info` VALUES (21, '前端课程', 'ORDER_20261115231535401', NULL, 3, 1, NULL, '已退款', '支付宝', '2026-11-15 15:15:36', '2026-11-15 15:33:45');
INSERT INTO `t_order_info` VALUES (22, 'AI课程', 'ORDER_20261115233438049', NULL, 5, 1, 'weixin://wxpay/bizpayurl?pr=5QQN846UzF5H106e', '已退款', '微信', '2026-11-15 15:34:38', '2026-11-15 15:40:03');
INSERT INTO `t_order_info` VALUES (23, 'AI课程', 'ORDER_20261115234338641', NULL, 5, 1, NULL, '已退款', '支付宝', '2026-11-15 15:43:38', '2026-11-15 15:49:14');
INSERT INTO `t_order_info` VALUES (24, '大数据课程', 'ORDER_20261115234854023', NULL, 2, 1, NULL, '超时已关闭', '支付宝', '2026-11-15 15:48:54', '2026-11-15 15:49:01');
INSERT INTO `t_order_info` VALUES (25, '大数据课程', 'ORDER_20261115234919739', NULL, 2, 1, NULL, '超时已关闭', '支付宝', '2026-11-15 15:49:19', '2026-11-15 15:49:31');
INSERT INTO `t_order_info` VALUES (26, '前端课程', 'ORDER_20261115235118251', NULL, 3, 1, NULL, '超时已关闭', '支付宝', '2026-11-15 15:51:18', '2026-11-15 15:51:31');
INSERT INTO `t_order_info` VALUES (27, '大课程', 'ORDER_20261115235334130', NULL, 6, 1, NULL, '已退款', '支付宝', '2026-11-15 15:53:35', '2026-11-15 15:56:03');
INSERT INTO `t_order_info` VALUES (28, '大课程', 'ORDER_20261116000040233', NULL, 6, 1, NULL, '支付成功', '支付宝', '2026-11-15 16:00:41', '2026-11-15 16:00:56');

-- ----------------------------
-- Table structure for t_payment_info
-- ----------------------------
DROP TABLE IF EXISTS `t_payment_info`;
CREATE TABLE `t_payment_info`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '支付记录id',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商户订单编号',
  `transaction_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付系统交易编号',
  `payment_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付类型',
  `trade_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易类型',
  `trade_state` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '交易状态',
  `payer_total` int NULL DEFAULT NULL COMMENT '支付金额(分)',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '通知参数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_payment_info
-- ----------------------------
INSERT INTO `t_payment_info` VALUES (1, 'ORDER_20261007193506507', '4500000483202610079449552556', '微信', 'NATIVE', 'SUCCESS', 1, '{\"amount\":{\"currency\":\"CNY\",\"payer_currency\":\"CNY\",\"payer_total\":1,\"total\":1},\"appid\":\"wx74862e0dfcf69954\",\"attach\":\"\",\"bank_type\":\"OTHERS\",\"mchid\":\"1558950191\",\"out_trade_no\":\"ORDER_20261007193506507\",\"payer\":{\"openid\":\"oHwsHuELf04wBPbhGvnoqPNc7FUU\"},\"promotion_detail\":[],\"success_time\":\"2026-10-07T19:35:21+08:00\",\"trade_state\":\"SUCCESS\",\"trade_state_desc\":\"支付成功\",\"trade_type\":\"NATIVE\",\"transaction_id\":\"4500000483202610079449552556\"}', '2026-10-07 11:35:30', '2026-10-07 11:35:30');
INSERT INTO `t_payment_info` VALUES (2, 'ORDER_20261008222010288', '4500000490202610089681487959', '微信', 'NATIVE', 'SUCCESS', 1, '{\"amount\":{\"currency\":\"CNY\",\"payer_currency\":\"CNY\",\"payer_total\":1,\"total\":1},\"appid\":\"wx74862e0dfcf69954\",\"attach\":\"\",\"bank_type\":\"OTHERS\",\"mchid\":\"1558950191\",\"out_trade_no\":\"ORDER_20261008222010288\",\"payer\":{\"openid\":\"oHwsHuFi5MJ5bDewcb15BfC5HlNs\"},\"promotion_detail\":[],\"success_time\":\"2026-10-08T22:20:29+08:00\",\"trade_state\":\"SUCCESS\",\"trade_state_desc\":\"支付成功\",\"trade_type\":\"NATIVE\",\"transaction_id\":\"4500000490202610089681487959\"}', '2026-10-08 14:20:30', '2026-10-08 14:20:30');
INSERT INTO `t_payment_info` VALUES (3, 'ORDER_20261115231535401', '2026111522001436520510629356', '支付宝', '电脑网站支付', 'TRADE_SUCCESS', 1, '{\"code\":\"10000\",\"msg\":\"Success\",\"buyer_logon_id\":\"bcf***@sandbox.com\",\"buyer_pay_amount\":\"0.00\",\"buyer_user_id\":\"2088722049236528\",\"buyer_user_type\":\"PRIVATE\",\"invoice_amount\":\"0.00\",\"out_trade_no\":\"ORDER_20261115231535401\",\"point_amount\":\"0.00\",\"receipt_amount\":\"0.00\",\"send_pay_date\":\"2026-11-15 23:15:52\",\"total_amount\":\"0.01\",\"trade_no\":\"2026111522001436520510629356\",\"trade_status\":\"TRADE_SUCCESS\"}', '2026-11-15 15:16:00', '2026-11-15 15:16:00');
INSERT INTO `t_payment_info` VALUES (4, 'ORDER_20261115233438049', '4500000526202611158206338890', '微信', 'NATIVE', 'SUCCESS', 1, '{\"amount\":{\"currency\":\"CNY\",\"payer_currency\":\"CNY\",\"payer_total\":1,\"total\":1},\"appid\":\"wx74862e0dfcf69954\",\"attach\":\"\",\"bank_type\":\"OTHERS\",\"mchid\":\"1558950191\",\"out_trade_no\":\"ORDER_20261115233438049\",\"payer\":{\"openid\":\"oHwsHuELf04wBPbhGvnoqPNc7FUU\"},\"promotion_detail\":[],\"success_time\":\"2026-11-15T23:35:07+08:00\",\"trade_state\":\"SUCCESS\",\"trade_state_desc\":\"支付成功\",\"trade_type\":\"NATIVE\",\"transaction_id\":\"4500000526202611158206338890\"}', '2026-11-15 15:39:30', '2026-11-15 15:39:30');
INSERT INTO `t_payment_info` VALUES (5, 'ORDER_20261115234338641', '2026111522001436520510630451', '支付宝', '电脑网站支付', 'TRADE_SUCCESS', 1, '{\"gmt_create\":\"2026-11-15 23:43:47\",\"charset\":\"UTF-8\",\"gmt_payment\":\"2026-11-15 23:43:55\",\"notify_time\":\"2026-11-15 23:43:56\",\"subject\":\"AI课程\",\"buyer_id\":\"2088722049236528\",\"invoice_amount\":\"0.01\",\"version\":\"1.0\",\"notify_id\":\"2026111501222234356136520510725290\",\"fund_bill_list\":\"[{\\\"amount\\\":\\\"0.01\\\",\\\"fundChannel\\\":\\\"ALIPAYACCOUNT\\\"}]\",\"notify_type\":\"trade_status_sync\",\"out_trade_no\":\"ORDER_20261115234338641\",\"total_amount\":\"0.01\",\"trade_status\":\"TRADE_SUCCESS\",\"trade_no\":\"2026111522001436520510630451\",\"auth_app_id\":\"9021000141683027\",\"receipt_amount\":\"0.01\",\"point_amount\":\"0.00\",\"buyer_pay_amount\":\"0.01\",\"app_id\":\"9021000141683027\",\"seller_id\":\"2088721049263453\"}', '2026-11-15 15:43:57', '2026-11-15 15:43:57');
INSERT INTO `t_payment_info` VALUES (6, 'ORDER_20261115235334130', '2026111522001436520510630453', '支付宝', '电脑网站支付', 'TRADE_SUCCESS', 1, '{\"gmt_create\":\"2026-11-15 23:53:44\",\"charset\":\"UTF-8\",\"gmt_payment\":\"2026-11-15 23:53:52\",\"notify_time\":\"2026-11-15 23:53:53\",\"subject\":\"大课程\",\"buyer_id\":\"2088722049236528\",\"invoice_amount\":\"0.01\",\"version\":\"1.0\",\"notify_id\":\"2026111501222235352136520510726305\",\"fund_bill_list\":\"[{\\\"amount\\\":\\\"0.01\\\",\\\"fundChannel\\\":\\\"ALIPAYACCOUNT\\\"}]\",\"notify_type\":\"trade_status_sync\",\"out_trade_no\":\"ORDER_20261115235334130\",\"total_amount\":\"0.01\",\"trade_status\":\"TRADE_SUCCESS\",\"trade_no\":\"2026111522001436520510630453\",\"auth_app_id\":\"9021000141683027\",\"receipt_amount\":\"0.01\",\"point_amount\":\"0.00\",\"buyer_pay_amount\":\"0.01\",\"app_id\":\"9021000141683027\",\"seller_id\":\"2088721049263453\"}', '2026-11-15 15:53:56', '2026-11-15 15:53:56');
INSERT INTO `t_payment_info` VALUES (7, 'ORDER_20261116000040233', '2026111622001436520510629359', '支付宝', '电脑网站支付', 'TRADE_SUCCESS', 1, '{\"gmt_create\":\"2026-11-16 00:00:45\",\"charset\":\"UTF-8\",\"gmt_payment\":\"2026-11-16 00:00:54\",\"notify_time\":\"2026-11-16 00:00:55\",\"subject\":\"大课程\",\"buyer_id\":\"2088722049236528\",\"invoice_amount\":\"0.01\",\"version\":\"1.0\",\"notify_id\":\"2026111601222000054136520510724109\",\"fund_bill_list\":\"[{\\\"amount\\\":\\\"0.01\\\",\\\"fundChannel\\\":\\\"ALIPAYACCOUNT\\\"}]\",\"notify_type\":\"trade_status_sync\",\"out_trade_no\":\"ORDER_20261116000040233\",\"total_amount\":\"0.01\",\"trade_status\":\"TRADE_SUCCESS\",\"trade_no\":\"2026111622001436520510629359\",\"auth_app_id\":\"9021000141683027\",\"receipt_amount\":\"0.01\",\"point_amount\":\"0.00\",\"buyer_pay_amount\":\"0.01\",\"app_id\":\"9021000141683027\",\"seller_id\":\"2088721049263453\"}', '2026-11-15 16:00:56', '2026-11-15 16:00:56');

-- ----------------------------
-- Table structure for t_product
-- ----------------------------
DROP TABLE IF EXISTS `t_product`;
CREATE TABLE `t_product`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品id',
  `title` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品名称',
  `price` int NULL DEFAULT NULL COMMENT '价格（分）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_product
-- ----------------------------
INSERT INTO `t_product` VALUES (1, 'Java课程', 1, '2026-10-07 08:53:44', '2026-10-07 08:53:44');
INSERT INTO `t_product` VALUES (2, '大数据课程', 1, '2026-10-07 08:53:44', '2026-10-07 08:53:44');
INSERT INTO `t_product` VALUES (3, '前端课程', 1, '2026-10-07 08:53:44', '2026-10-07 08:53:44');
INSERT INTO `t_product` VALUES (4, 'UI课程', 1, '2026-10-07 08:53:44', '2026-10-07 08:53:44');
INSERT INTO `t_product` VALUES (5, 'AI课程', 1, '2026-10-07 09:14:36', '2026-10-07 09:14:36');
INSERT INTO `t_product` VALUES (6, '测试课程', 1, '2026-11-15 15:53:27', '2026-11-15 15:53:27');

-- ----------------------------
-- Table structure for t_refund_info
-- ----------------------------
DROP TABLE IF EXISTS `t_refund_info`;
CREATE TABLE `t_refund_info`  (
  `id` bigint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '退款单id',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商户订单编号',
  `refund_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商户退款单编号',
  `refund_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '支付系统退款单号',
  `total_fee` int NULL DEFAULT NULL COMMENT '原订单金额(分)',
  `refund` int NULL DEFAULT NULL COMMENT '退款金额(分)',
  `reason` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款原因',
  `refund_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退款状态',
  `content_return` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '申请退款返回参数',
  `content_notify` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '退款结果通知参数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_refund_info
-- ----------------------------
INSERT INTO `t_refund_info` VALUES (1, 'ORDER_20261007193506507', 'REFUND_20261007193552518', '50303608872026100783806248423', 1, 1, '买错了', 'SUCCESS', '{\"amount\":{\"currency\":\"CNY\",\"discount_refund\":0,\"from\":[],\"payer_refund\":1,\"payer_total\":1,\"refund\":1,\"refund_fee\":0,\"settlement_refund\":1,\"settlement_total\":1,\"total\":1},\"channel\":\"ORIGINAL\",\"create_time\":\"2026-10-07T19:35:52+08:00\",\"funds_account\":\"UNAVAILABLE\",\"out_refund_no\":\"REFUND_20261007193552518\",\"out_trade_no\":\"ORDER_20261007193506507\",\"promotion_detail\":[],\"refund_id\":\"50303608872026100783806248423\",\"status\":\"SUCCESS\",\"success_time\":\"2026-10-07T19:36:05+08:00\",\"transaction_id\":\"4500000483202610079449552556\",\"user_received_account\":\"支付用户零钱\"}', NULL, '2026-10-07 11:35:51', '2026-10-07 11:36:30');
INSERT INTO `t_refund_info` VALUES (2, 'ORDER_20261008222010288', 'REFUND_20261008222041537', '50303908912026100811158663623', 1, 1, '买错了', 'SUCCESS', '{\"amount\":{\"currency\":\"CNY\",\"discount_refund\":0,\"from\":[],\"payer_refund\":1,\"payer_total\":1,\"refund\":1,\"refund_fee\":0,\"settlement_refund\":1,\"settlement_total\":1,\"total\":1},\"channel\":\"ORIGINAL\",\"create_time\":\"2026-10-08T22:20:42+08:00\",\"funds_account\":\"UNAVAILABLE\",\"out_refund_no\":\"REFUND_20261008222041537\",\"out_trade_no\":\"ORDER_20261008222010288\",\"promotion_detail\":[],\"refund_id\":\"50303908912026100811158663623\",\"status\":\"SUCCESS\",\"success_time\":\"2026-10-08T22:20:45+08:00\",\"transaction_id\":\"4500000490202610089681487959\",\"user_received_account\":\"支付用户零钱\"}', NULL, '2026-10-08 14:20:41', '2026-10-08 14:21:00');
INSERT INTO `t_refund_info` VALUES (4, 'ORDER_20261115231535401', 'REFUND_20261115233344729', NULL, 1, 1, '不喜欢', 'REFUND_SUCCESS', '{\"alipay_trade_refund_response\":{\"code\":\"10000\",\"msg\":\"Success\",\"buyer_logon_id\":\"bcf***@sandbox.com\",\"buyer_user_id\":\"2088722049236528\",\"fund_change\":\"N\",\"gmt_refund_pay\":\"2026-11-15 23:28:47\",\"out_trade_no\":\"ORDER_20261115231535401\",\"refund_fee\":\"0.01\",\"send_back_fee\":\"0.00\",\"trade_no\":\"2026111522001436520510629356\"},\"sign\":\"fssapvFaeEvxGTmd9ytcJ/hfEVphNFgTYobpWqD7PbquGfy2Q/Se+L6+Rm7u4om5DaLGa7G9QPRhnwzJEY21/ofCmpnTKhDwRPHKWSlxsDB6O6UEp+o1OEaO2O+j+KNlDdKwm74M6PG8+yy1UfY/tjlMny414rBK4SdU0wwrbv5m83bDrrKNpRqllj3iuVxYTAjCy/3arITw+3qhmIQAuHsCGk2b8QHHZAyZrZTdC5ucNDm1adJPtpm0Xdc8c8uLueQV/xRuOJg5nUya78UglVcmiqi2/ZyDgvMspqi0Ei/22bf2iQKPxuP22/45uVeXbaiHlUItz/p4/wCd9ba6fQ==\"}', NULL, '2026-11-15 15:33:45', '2026-11-15 15:33:45');
INSERT INTO `t_refund_info` VALUES (5, 'ORDER_20261115233438049', 'REFUND_20261115233945612', '50301008972026111598391909775', 1, 1, '不喜欢', 'SUCCESS', '{\"amount\":{\"currency\":\"CNY\",\"discount_refund\":0,\"from\":[],\"payer_refund\":1,\"payer_total\":1,\"refund\":1,\"refund_fee\":0,\"settlement_refund\":1,\"settlement_total\":1,\"total\":1},\"channel\":\"ORIGINAL\",\"create_time\":\"2026-11-15T23:39:45+08:00\",\"funds_account\":\"UNAVAILABLE\",\"out_refund_no\":\"REFUND_20261115233945612\",\"out_trade_no\":\"ORDER_20261115233438049\",\"promotion_detail\":[],\"refund_id\":\"50301008972026111598391909775\",\"status\":\"PROCESSING\",\"transaction_id\":\"4500000526202611158206338890\",\"user_received_account\":\"支付用户零钱\"}', '{\"mchid\":\"1558950191\",\"out_trade_no\":\"ORDER_20261115233438049\",\"transaction_id\":\"4500000526202611158206338890\",\"out_refund_no\":\"REFUND_20261115233945612\",\"refund_id\":\"50301008972026111598391909775\",\"refund_status\":\"SUCCESS\",\"success_time\":\"2026-11-15T23:39:58+08:00\",\"amount\":{\"total\":1,\"refund\":1,\"payer_total\":1,\"payer_refund\":1},\"user_received_account\":\"支付用户零钱\"}', '2026-11-15 15:39:45', '2026-11-15 15:40:03');
INSERT INTO `t_refund_info` VALUES (6, 'ORDER_20261115234338641', 'REFUND_20261115234912264', NULL, 1, 1, '买错了', 'REFUND_SUCCESS', '{\"alipay_trade_refund_response\":{\"code\":\"10000\",\"msg\":\"Success\",\"buyer_logon_id\":\"bcf***@sandbox.com\",\"buyer_user_id\":\"2088722049236528\",\"fund_change\":\"Y\",\"gmt_refund_pay\":\"2026-11-15 23:49:13\",\"out_trade_no\":\"ORDER_20261115234338641\",\"refund_fee\":\"0.01\",\"send_back_fee\":\"0.00\",\"trade_no\":\"2026111522001436520510630451\"},\"sign\":\"e6ZuxT6t+cgAGdfwjaonYLIBZaDKP87iLGNWwNveSOmN2g5baxywg4qHY9/T7QWSucWBAjtISeJZ0Q89dfCB6VvG8nCHRQe8hT48A1kS9FacW87CQ6a3+alWljCtBrR6OgJgNddXpNvi9rQBslo4qjf1MfqIRsIGdCLCGjN1jDFFHzm0fdd79MZRbJQ5ulPS2TR3wVe0mznDT8V4+uoy9fowIyhgpsEzhJqgDEj08dX6+7CSrdGRx4Olqe8867tw6r0FrCcV9DAXJZza6cgGzEFB8U2y4KTDVkPIyNlSjh3W0jXQnYcmARUpO59ypDeoMCy7W6AKcrmw/gFVj7kXgQ==\"}', NULL, '2026-11-15 15:49:13', '2026-11-15 15:49:14');
INSERT INTO `t_refund_info` VALUES (7, 'ORDER_20261115235334130', 'REFUND_20261115235601327', NULL, 1, 1, '买错了', 'REFUND_SUCCESS', '{\"alipay_trade_refund_response\":{\"code\":\"10000\",\"msg\":\"Success\",\"buyer_logon_id\":\"bcf***@sandbox.com\",\"buyer_user_id\":\"2088722049236528\",\"fund_change\":\"Y\",\"gmt_refund_pay\":\"2026-11-15 23:56:02\",\"out_trade_no\":\"ORDER_20261115235334130\",\"refund_fee\":\"0.01\",\"send_back_fee\":\"0.00\",\"trade_no\":\"2026111522001436520510630453\"},\"sign\":\"A7G1OZIiaBFdaNybLFpuBMQKePsAofgXyYjBnT3wnyQpxxQbAyFXP/NH4jrB7wfuJSWLK0uyl/jkbN5Egkz8Nr1qEeNlp9af42aKspJGCXE4YjuvSNCDswISi7LPsfc0v5qGl3HkSYhWJe0qXL0ZAfzNz2bl5iVgt9Obwoo3ne7wbrcyfq3Xguwglyj1XiyxX47hQDksSA6Mnnsjw1LXIbMqcK1ZOMRw2zZMueo4LB8OQkWNpe5/vhy+ttXrqlrtnsA5ihcWO7hdGxzpB+/mfq58QFy8FH+pygesJIwiOSmJuMjoLJy3fn+ZR83/2KUFXvpBWPmyAdtVCL0icNWpZw==\"}', NULL, '2026-11-15 15:56:01', '2026-11-15 15:56:03');

SET FOREIGN_KEY_CHECKS = 1;
