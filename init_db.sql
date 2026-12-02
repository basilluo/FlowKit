/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80046
 Source Host           : localhost:3306
 Source Schema         : flow-engine

 Target Server Type    : MySQL
 Target Server Version : 80046
 File Encoding         : 65001

 Date: 02/12/2026 11:21:43
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_ems_push_task
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_push_task`;
CREATE TABLE `t_ems_push_task`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `task_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '任务唯一编码',
  `workflow_instance_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '工作流实例编码',
  `channel_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'oa' COMMENT '推送渠道',
  `push_submit_time` datetime NULL DEFAULT NULL COMMENT '推送开始时间',
  `push_success_time` datetime NULL DEFAULT NULL COMMENT '推送成功时间',
  `next_push_time` datetime NULL DEFAULT NULL COMMENT '下次推送时间',
  `push_num` int NULL DEFAULT 1 COMMENT '推送次数',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '错误信息',
  `push_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '推送类型，0-待办，2-已办，4-完结，8-抄送',
  `submitter_account_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '提交人账户',
  `receiver_account_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '接收人账户',
  `push_status` tinyint NOT NULL DEFAULT 0 COMMENT '推送状态，0：待推送，1：推送中，2：推送成功，3：推送失败',
  `type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '类型，push-推送消息，del-删除消息',
  `pc_url` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT 'web端跳转地址',
  `app_url` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '移动端端跳转地址',
  `is_closed` tinyint NOT NULL DEFAULT 0 COMMENT '0-未关闭，1-已关闭',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '推送标题',
  `push_deal_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'audit' COMMENT 'audit:审批，subimmitter:提交人处理通知',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_code`(`task_code`) USING BTREE,
  INDEX `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批推送任务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_push_task_record
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_push_task_record`;
CREATE TABLE `t_ems_push_task_record`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `task_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '任务唯一编码',
  `workflow_instance_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '工作流实例编码',
  `channel_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'oa' COMMENT '渠道',
  `req_param` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '请求参数',
  `resp_param` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '返回参数',
  `success` tinyint NOT NULL DEFAULT 1 COMMENT '0-失败，1-成功',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_code`(`task_code`) USING BTREE,
  INDEX `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批记录推送记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow`;
CREATE TABLE `t_ems_workflow`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程编码',
  `workflow_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程名称',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态(1正常 0禁用)',
  `is_default` tinyint(1) NULL DEFAULT NULL COMMENT '是否默认',
  `engine_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '流程引擎类型 0：序列号驱动 1：连线驱动',
  `description` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '描述说明',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_code`(`workflow_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 63 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程定义表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_distribute
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_distribute`;
CREATE TABLE `t_ems_workflow_distribute`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `distribute_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '分配编码',
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '流程编码',
  `business_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '业务类型:meeting_create:会议创建，meeting_completed:会议完成，meeting_settlement:会议结算，outer_create:院外创建，outer_completed:院外完成，outer_settlement:结算结算',
  `organization_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '省公司（协会）编码',
  `is_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用0：否 1：是',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_code`(`workflow_code`) USING BTREE,
  INDEX `idx_organization_code`(`organization_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批模版分配表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_gateway
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_gateway`;
CREATE TABLE `t_ems_workflow_gateway`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '所属流程编码',
  `gateway_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '网关编码（与 workflow_node_code 一一对应）',
  `gateway_type` tinyint NOT NULL COMMENT '网关类型: 1-排他网关(XOR) 2-并行网关(AND) 3-包容网关(OR) 4-汇聚网关',
  `default_target` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '默认跳转目标节点编码',
  `is_deleted` tinyint NULL DEFAULT 0,
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modifier` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_gateway`(`workflow_code`, `gateway_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 46 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程网关定义表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_instance
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_instance`;
CREATE TABLE `t_ems_workflow_instance`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批业务编码',
  `submit_user_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '提交用户编码',
  `association_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '协会编码',
  `business_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '审批业务类型:meeting_create:会议创建，meeting_completed:会议完成，meeting_settlement:会议结算，outer_create:院外创建，outer_completed:院外完成，outer_settlement:结算结算',
  `business_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '业务单据编码',
  `status` int NULL DEFAULT 0 COMMENT '审批状态(0:已提交 1:审批中 2:通过 -1:驳回 9:已结束)',
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批流程编码',
  `current_serial_num` int NOT NULL DEFAULT 0 COMMENT '当前节点序号',
  `begin_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流程开始时间',
  `end_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流程结束时间',
  `business_snapshot` json NULL COMMENT '业务单据快照',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '实例运行描述',
  `workflow_snapshot` json NULL COMMENT '工作流快照',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_submit_user_code`(`submit_user_code`) USING BTREE,
  INDEX `idx_workflow_code`(`workflow_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 71 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程实例表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_instance_node
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_instance_node`;
CREATE TABLE `t_ems_workflow_instance_node`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '流程实例编码',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '节点编码',
  `node_type` int NOT NULL DEFAULT 0 COMMENT '节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点',
  `node_status` tinyint NOT NULL DEFAULT 0 COMMENT '节点状态 0待处理 1处理中 2已通过 -1已驳回',
  `approval_method` int NOT NULL DEFAULT 1 COMMENT '审批方式(1:任意一人 2:所有人员 3:指定人员)',
  `node_arrival_time` datetime NULL DEFAULT NULL,
  `node_deal_time` datetime NULL DEFAULT NULL,
  `serial_num` int NOT NULL DEFAULT 0 COMMENT '实例节点运行时序列号',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_instance_node`(`workflow_instance_code`, `workflow_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 307 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '审批流实例节点表(节点级别)' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_instance_node_hierarchy
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_instance_node_hierarchy`;
CREATE TABLE `t_ems_workflow_instance_node_hierarchy`  (
  `id` int(10) UNSIGNED ZEROFILL NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `hierarchy_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批层次编码',
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批实例编码',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程节点编码',
  `approval_user_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批人编码',
  `posted_flag` int NOT NULL DEFAULT 0 COMMENT '是否生产代办事项 0：未审批 1：已审批（已抄送）',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_approval_user_code`(`approval_user_code`) USING BTREE,
  INDEX `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 165 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程实例节点审批层次表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_instance_node_recipient
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_instance_node_recipient`;
CREATE TABLE `t_ems_workflow_instance_node_recipient`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `hierarchy_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批实例层次编码',
  `association_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '协会编码',
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批流程实例编码',
  `recipient_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '处理编码',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程节点编码',
  `recipient_type` int NOT NULL DEFAULT 1 COMMENT '接收类型(1:任意一人 2:所有人员)',
  `node_type` int NOT NULL DEFAULT 0 COMMENT '节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点',
  `approval_method` int NOT NULL DEFAULT 1 COMMENT '审批方式 1:人工审批 2:自动通过 ',
  `approval_user_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批人编码',
  `approval_user_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批人姓名',
  `transfer_user_code` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '转交人编码',
  `transfer_user_name` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '转交人姓名',
  `status` int NULL DEFAULT 0 COMMENT '审批状态(0：已提交，1:审批中 2:通过 3:挂起 -1:驳回)',
  `approval_time` datetime NULL DEFAULT NULL COMMENT '审批时间',
  `arrive_time` datetime NULL DEFAULT NULL COMMENT '业务到达时间',
  `approval_opinion` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批意见',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_code`(`recipient_code`) USING BTREE,
  INDEX `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE,
  INDEX `idx_approval_user_code`(`approval_user_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 64 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流实例节点接收人处理表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_instance_notify_record
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_instance_notify_record`;
CREATE TABLE `t_ems_workflow_instance_notify_record`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批流程code',
  `association_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '协会编码',
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程实例编码',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程节点编码',
  `notify_user_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '通知员工编码',
  `notify_user_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '通知员工名称',
  `notify_status` tinyint NOT NULL DEFAULT 0 COMMENT '抄送状态：0：待抄送，1已抄送',
  `notify_time` datetime NULL DEFAULT NULL COMMENT '通知时间',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_code`(`workflow_code`) USING BTREE,
  INDEX `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE,
  INDEX `idx_notify_user_code`(`notify_user_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批抄送通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_instance_token
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_instance_token`;
CREATE TABLE `t_ems_workflow_instance_token`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `token_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '令牌编码',
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '实例编码',
  `node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '当前所在节点编码',
  `token_status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0-活跃 1-已消费 2-挂起',
  `parent_token_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '父令牌编码（用于并行分支追踪）',
  `arrive_time` datetime NULL DEFAULT NULL COMMENT '到达当前节点时间',
  `is_deleted` tinyint NULL DEFAULT 0,
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_token`(`token_code`) USING BTREE,
  INDEX `idx_instance`(`workflow_instance_code`, `token_status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 53 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程运行时令牌表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_log
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_log`;
CREATE TABLE `t_ems_workflow_log`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '审批流程实例编码',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批节点编码',
  `log_text` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '日志描述',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  `audit_remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_node
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_node`;
CREATE TABLE `t_ems_workflow_node`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程编码',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程节点编码',
  `workflow_node_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程节点名称',
  `serial_num` int NOT NULL DEFAULT 0 COMMENT '节点序号',
  `approval_method` int NOT NULL DEFAULT 1 COMMENT '审批方式(1:任意一人 2:所有人员 3:指定人员)',
  `node_type` int NOT NULL DEFAULT 0 COMMENT '节点类型：0：审批节点 1：抄送节点 2:逻辑分支节点 3：开始节点 4：结束节点',
  `recipient_type` int NOT NULL DEFAULT 1 COMMENT '节点接收类型 1:人工审批 2:自动通过 ',
  `layout` json NULL COMMENT '画布坐标位置',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  `entry_function` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '进入条件函数（用于逻辑/网关节点的判定函数标识）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_code`(`workflow_code`) USING BTREE,
  INDEX `idx_workflow_node_code`(`workflow_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 558 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程节点定义表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_node_recipient
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_node_recipient`;
CREATE TABLE `t_ems_workflow_node_recipient`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `workflow_node_recipient_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '节点接收者规则编码1',
  `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '流程节点编码',
  `approval_rule_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批规则类型(direct_supervisor直属上级 direct_up_supervisor直属上上级  designated_employee指定员工 designated_position指定岗位 submitter 提交人自己)',
  `rule_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '审批规则编码',
  `param_type` int NULL DEFAULT NULL COMMENT '参数类型 0:指定人员 1：指定岗位',
  `param_value` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '参数值',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow_node_code`(`workflow_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 275 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程节点接收者表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_ems_workflow_transition
-- ----------------------------
DROP TABLE IF EXISTS `t_ems_workflow_transition`;
CREATE TABLE `t_ems_workflow_transition`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '所属流程编码',
  `transition_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '连线编码',
  `transition_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '连线名称（如\"通过分支\"\"金额>1000\"）',
  `from_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '源节点编码',
  `to_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标节点编码',
  `condition_expr` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'SPEL/Groovy 条件表达式，空表示无条件',
  `condition_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件描述（UI 展示用，如\"金额 > 1000\"）',
  `priority` int NULL DEFAULT 0 COMMENT '优先级（多个 outgoing 边时，按优先级判断）',
  `is_deleted` tinyint NULL DEFAULT 0,
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_from`(`workflow_code`, `from_node_code`) USING BTREE,
  INDEX `idx_to`(`workflow_code`, `to_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 495 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程流转连线表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_workflow_condition_group
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_condition_group`;
CREATE TABLE `t_workflow_condition_group`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `workflow_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '所属工作流编码',
  `group_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '条件组编码',
  `parent_group_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '父条件组code，NULL表示顶层组',
  `transition_id` bigint NULL DEFAULT NULL COMMENT '关联的连线ID（顶层组时使用）',
  `node_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '关联的节点code（节点级条件时使用）',
  `logic_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'AND' COMMENT '逻辑类型：AND-且, OR-或, NOT-非',
  `group_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件组名称，便于识别',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件组描述',
  `is_implicit` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否隐式组：1-系统自动创建（单条件场景），0-用户创建',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序号（同级组之间的顺序）',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用, 0-禁用',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_workflow`(`workflow_code`) USING BTREE COMMENT '按工作流查询',
  INDEX `idx_parent`(`parent_group_code`) USING BTREE COMMENT '按父组查询（加载子组）',
  INDEX `idx_transition`(`transition_id`) USING BTREE COMMENT '按连线查询',
  INDEX `idx_node`(`node_code`) USING BTREE COMMENT '按节点查询'
) ENGINE = InnoDB AUTO_INCREMENT = 57 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '工作流条件组表（支持嵌套）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_workflow_condition_item
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_condition_item`;
CREATE TABLE `t_workflow_condition_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `group_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '所属条件组编码',
  `left_value_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '左值类型：CONSTANT-常量字段, PARAMETER-工作流参数',
  `left_constant_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '常量字段编码（left_value_type=CONSTANT时使用，对应Java枚举）',
  `left_parameter_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '工作流参数编码（left_value_type=PARAMETER时使用）',
  `operator_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '操作符编码（对应Java枚举OperatorEnum）',
  `right_value_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '右值类型：String 字符，Number 数字 Array 数组',
  `right_literal_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '字面量值（right_value_type=LITERAL时使用，JSON存储支持多类型）',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件描述（便于阅读）',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序号（同组内条件项的顺序）',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用, 0-禁用',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_group`(`group_code`) USING BTREE COMMENT '按条件组查询',
  INDEX `idx_left_param`(`left_parameter_code`) USING BTREE COMMENT '按左值参数查询'
) ENGINE = InnoDB AUTO_INCREMENT = 60 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '工作流条件项表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_workflow_node_branch
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_node_branch`;
CREATE TABLE `t_workflow_node_branch`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `workflow_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '工作流编码',
  `workflow_node_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '工作流节点编码',
  `branch_node_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '分支编码（节点内唯一，如 if, elif_1, elif_2, else）',
  `branch_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '分支名称',
  `branch_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '分支类型：CONDITION-条件分支, ELSE-兜底分支, DEFAULT-默认分支',
  `condition_group_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '条件组编码',
  `target_node_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '下个工作流节点编码',
  `sort_order` int NOT NULL DEFAULT 0,
  `enabled` tinyint(1) NULL DEFAULT 1,
  `is_deleted` tinyint NULL DEFAULT 0,
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gmt_create` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `modifier` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_node_branch`(`workflow_node_code`, `branch_node_code`) USING BTREE,
  INDEX `idx_node`(`workflow_node_code`) USING BTREE,
  INDEX `idx_target`(`target_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 91 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程分支表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for t_workflow_parameter_definition
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_parameter_definition`;
CREATE TABLE `t_workflow_parameter_definition`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `param_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '参数编码（唯一标识，如 MEETING_AMOUNT）',
  `param_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '参数名称（显示名，如 会议金额）',
  `business_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '业务类型',
  `enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用, 0-禁用',
  `gmt_create` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `creator` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '创建人',
  `gmt_modified` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `modifier` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
  `remark` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
  `sync_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_workflow_param`(`param_code`) USING BTREE COMMENT '工作流内参数编码唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '工作流参数定义表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
