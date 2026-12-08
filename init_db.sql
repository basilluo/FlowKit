/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80046
 Source Host           : localhost:3306
 Source Schema         : flow-kit

 Target Server Type    : MySQL
 Target Server Version : 80046
 File Encoding         : 65001

 Date: 03/12/2026 16:21:53
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for t_event_definition
-- ----------------------------
DROP TABLE IF EXISTS `t_event_definition`;
CREATE TABLE `t_event_definition`
(
    `id`                    bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `event_code`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '事件编码（全局唯一）',
    `event_name`            varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '事件名称',
    `event_desc`            varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '事件描述',
    `bean_name`             varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Spring Bean名称',
    `category`              varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'CUSTOM' COMMENT '分类：NOTIFY-通知, DATA-数据, INTEGRATION-集成, CUSTOM-自定义',
    `param_schema`          json NULL COMMENT '参数Schema（JSON Schema格式）',
    `default_async`         tinyint(1) NOT NULL DEFAULT 0 COMMENT '默认是否异步',
    `default_timeout`       int                                                           NOT NULL DEFAULT 30 COMMENT '默认超时时间（秒）',
    `default_retry_times`   int                                                           NOT NULL DEFAULT 0 COMMENT '默认重试次数',
    `default_fail_strategy` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT 'CONTINUE' COMMENT '默认失败策略：CONTINUE-继续, ABORT-中断, RETRY-重试',
    `status`                varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED-启用, DISABLED-禁用',
    `built_in`              tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否内置事件',
    `gmt_create`            datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`          datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`              varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`            tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`             datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_event_code`(`event_code`) USING BTREE,
    INDEX                   `idx_category`(`category`) USING BTREE,
    INDEX                   `idx_status`(`status`) USING BTREE,
    INDEX                   `idx_bean`(`bean_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '事件定义表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_event_definition
-- ----------------------------

-- ----------------------------
-- Table structure for t_workflow
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow`;
CREATE TABLE `t_workflow`
(
    `id`            int                                                           NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workflow_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL COMMENT '流程编码',
    `workflow_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程名称',
    `status`        int                                                           NOT NULL DEFAULT 1 COMMENT '状态(1正常 0禁用)',
    `is_default`    tinyint(1) NULL DEFAULT NULL COMMENT '是否默认',
    `engine_type`   tinyint(1) NOT NULL DEFAULT 1 COMMENT '流程引擎类型 0：序列号驱动 1：连线驱动',
    `description`   varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '描述说明',
    `gmt_create`    datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`  datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`    tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`        varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX           `idx_workflow_code`(`workflow_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程定义表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow
-- ----------------------------
INSERT INTO `t_workflow`
VALUES (1, 'WF00001', '测试1', 1, 0, 1, '', '2026-12-03 16:04:35', 'unknow', NULL, '', 0, '', '2026-12-03 16:04:35');
INSERT INTO `t_workflow`
VALUES (2, 'WF00002', '默认流程', 1, 1, 0, '默认流程', '2026-12-03 16:07:56', 'unknow', '2026-12-03 16:08:28', '', 0,
        '', '2026-12-03 16:08:28');

-- ----------------------------
-- Table structure for t_workflow_condition_group
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_condition_group`;
CREATE TABLE `t_workflow_condition_group`
(
    `id`                bigint                                                         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workflow_code`     varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '所属工作流编码',
    `group_code`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '条件组编码',
    `parent_group_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '父条件组code，NULL表示顶层组',
    `transition_id`     bigint NULL DEFAULT NULL COMMENT '关联的连线ID（顶层组时使用）',
    `node_code`         varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '关联的节点code（节点级条件时使用）',
    `logic_type`        varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT 'AND' COMMENT '逻辑类型：AND-且, OR-或, NOT-非',
    `group_name`        varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件组名称，便于识别',
    `description`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件组描述',
    `is_implicit`       tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否隐式组：1-系统自动创建（单条件场景），0-用户创建',
    `sort_order`        int                                                            NOT NULL DEFAULT 0 COMMENT '排序号（同级组之间的顺序）',
    `enabled`           tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用, 0-禁用',
    `gmt_create`        datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`           varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`      datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`          varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`        tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`            varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`         datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX               `idx_workflow`(`workflow_code`) USING BTREE COMMENT '按工作流查询',
    INDEX               `idx_parent`(`parent_group_code`) USING BTREE COMMENT '按父组查询（加载子组）',
    INDEX               `idx_transition`(`transition_id`) USING BTREE COMMENT '按连线查询',
    INDEX               `idx_node`(`node_code`) USING BTREE COMMENT '按节点查询'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '工作流条件组表（支持嵌套）' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_condition_group
-- ----------------------------
INSERT INTO `t_workflow_condition_group`
VALUES (1, 'WF00001', 'WCG000001', NULL, NULL, 'WBNR00001', 'AND', NULL, NULL, 0, 0, 1, '2026-12-03 16:04:36', '', NULL,
        '', 0, '', '2026-12-03 16:04:36');
INSERT INTO `t_workflow_condition_group`
VALUES (2, 'WF00001', 'WCG000002', NULL, NULL, 'WBNR00002', 'AND', NULL, NULL, 0, 0, 1, '2026-12-03 16:04:36', '', NULL,
        '', 0, '', '2026-12-03 16:04:36');

-- ----------------------------
-- Table structure for t_workflow_condition_item
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_condition_item`;
CREATE TABLE `t_workflow_condition_item`
(
    `id`                  bigint                                                         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `group_code`          varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '所属条件组编码',
    `left_value_type`     varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '左值类型：CONSTANT-常量字段, PARAMETER-工作流参数',
    `left_constant_code`  varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '常量字段编码（left_value_type=CONSTANT时使用，对应Java枚举）',
    `left_parameter_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '工作流参数编码（left_value_type=PARAMETER时使用）',
    `operator_code`       varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '操作符编码（对应Java枚举OperatorEnum）',
    `right_value_type`    varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '右值类型：String 字符，Number 数字 Array 数组',
    `right_literal_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '字面量值（right_value_type=LITERAL时使用，JSON存储支持多类型）',
    `description`         varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '条件描述（便于阅读）',
    `sort_order`          int                                                            NOT NULL DEFAULT 0 COMMENT '排序号（同组内条件项的顺序）',
    `enabled`             tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用, 0-禁用',
    `gmt_create`          datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`             varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`        datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`            varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`          tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`              varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`           datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                 `idx_group`(`group_code`) USING BTREE COMMENT '按条件组查询',
    INDEX                 `idx_left_param`(`left_parameter_code`) USING BTREE COMMENT '按左值参数查询'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '工作流条件项表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_condition_item
-- ----------------------------
INSERT INTO `t_workflow_condition_item`
VALUES (1, 'WCG000001', 'PARAMETER', NULL, 'ownerCode', 'EQ', 'STRING', 'A', NULL, 0, 1, '2026-12-03 16:04:36', '',
        NULL, '', 0, '', '2026-12-03 16:04:36');
INSERT INTO `t_workflow_condition_item`
VALUES (2, 'WCG000002', 'PARAMETER', NULL, 'ownerCode', 'EQ', 'STRING', 'B', NULL, 0, 1, '2026-12-03 16:04:36', '',
        NULL, '', 0, '', '2026-12-03 16:04:36');

-- ----------------------------
-- Table structure for t_workflow_instance
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_instance`;
CREATE TABLE `t_workflow_instance`
(
    `id`                     int                                                            NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批业务编码',
    `submit_user_code`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '提交用户编码',
    `business_type`          varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL COMMENT '审批业务类型',
    `business_code`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '业务单据编码',
    `status`                 int NULL DEFAULT 0 COMMENT '审批状态(0:已提交 1:审批中 2:通过 -1:驳回 9:已结束)',
    `workflow_code`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批流程编码',
    `current_serial_num`     int                                                            NOT NULL DEFAULT 0 COMMENT '当前节点序号',
    `begin_time`             datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流程开始时间',
    `end_time`               datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '流程结束时间',
    `business_snapshot`      json NULL COMMENT '业务单据快照',
    `description`            varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '实例运行描述',
    `workflow_snapshot`      json NULL COMMENT '工作流快照',
    `gmt_create`             datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`                varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`           datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`             tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                 varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`              datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                    `idx_submit_user_code`(`submit_user_code`) USING BTREE,
    INDEX                    `idx_workflow_code`(`workflow_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程实例表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_instance
-- ----------------------------
INSERT INTO `t_workflow_instance`
VALUES (1, 'WFI0001', 'EMP_MGR_001', 'meeting_create', 'BIZ_001', 1, 'WF00001', 0, '2026-12-03 16:05:12',
        '2026-12-03 16:05:12', '{
    \"ownerCode\": \"A\"}', '', '{
    \"workflow\": {\"description\": \"\", \"workflowCode\": \"WF00001\", \"workflowName\": \"测试1\"}, \"transitionList\": [{\"priority\": 0, \"toNodeCode\": \"WFN000003\", \"fromNodeCode\": \"WFN000001\", \"transitionName\": \"default\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000004\", \"fromNodeCode\": \"WFN000003\", \"transitionName\": \"default\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000005\", \"fromNodeCode\": \"WFN000004\", \"transitionName\": \"WBNR00001\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000006\", \"fromNodeCode\": \"WFN000004\", \"transitionName\": \"WBNR00002\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000007\", \"fromNodeCode\": \"WFN000004\", \"transitionName\": \"WBNR00003\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000002\", \"fromNodeCode\": \"WFN000005\", \"transitionName\": \"default\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000002\", \"fromNodeCode\": \"WFN000006\", \"transitionName\": \"default\"}, {\"priority\": 0, \"toNodeCode\": \"WFN000002\", \"fromNodeCode\": \"WFN000007\", \"transitionName\": \"default\"}], \"workflowNodeList\": [{\"nodeType\": 3, \"serialNum\": 0, \"workflowCode\": \"WF00001\", \"recipientType\": 2, \"approvalMethod\": 1, \"workflowNodeCode\": \"WFN000001\", \"workflowNodeName\": \"开始\", \"nodeRecipientList\": [{\"ruleCode\": \"\", \"paramType\": 0, \"paramValue\": \"\", \"approvalRuleType\": \"submitter\", \"workflowNodeCode\": \"WFN000001\"}]}, {\"nodeType\": 0, \"serialNum\": 10, \"workflowCode\": \"WF00001\", \"recipientType\": 1, \"approvalMethod\": 1, \"workflowNodeCode\": \"WFN000003\", \"workflowNodeName\": \"审批\", \"nodeRecipientList\": [{\"ruleCode\": \"\", \"paramType\": 0, \"paramValue\": \"EMP_MGR_001\", \"approvalRuleType\": \"designated_employee\", \"workflowNodeCode\": \"WFN000003\"}]}, {\"nodeType\": 0, \"serialNum\": 20, \"workflowCode\": \"WF00001\", \"recipientType\": 1, \"approvalMethod\": 1, \"workflowNodeCode\": \"WFN000005\", \"workflowNodeName\": \"审批\", \"nodeRecipientList\": [{\"ruleCode\": \"\", \"paramType\": 0, \"paramValue\": \"EMP_MGR_001\", \"approvalRuleType\": \"designated_employee\", \"workflowNodeCode\": \"WFN000005\"}]}, {\"nodeType\": 4, \"serialNum\": 30, \"workflowCode\": \"WF00001\", \"recipientType\": 2, \"approvalMethod\": 1, \"workflowNodeCode\": \"WFN000002\", \"workflowNodeName\": \"结束\"}]}',
        '2026-12-03 16:05:12', 'EMP_MGR_001', '2026-12-03 16:05:13', '', 0, '', '2026-12-03 16:05:12');

-- ----------------------------
-- Table structure for t_workflow_instance_node
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_instance_node`;
CREATE TABLE `t_workflow_instance_node`
(
    `id`                     int                                                           NOT NULL AUTO_INCREMENT,
    `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '流程实例编码',
    `workflow_node_code`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '节点编码',
    `node_type`              int                                                           NOT NULL DEFAULT 0 COMMENT '节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点',
    `node_status`            tinyint                                                       NOT NULL DEFAULT 0 COMMENT '节点状态 0待处理 1处理中 2已通过 -1已驳回',
    `approval_method`        int                                                           NOT NULL DEFAULT 1 COMMENT '审批方式(1:任意一人 2:所有人员 3:指定人员)',
    `node_arrival_time`      datetime NULL DEFAULT NULL,
    `node_deal_time`         datetime NULL DEFAULT NULL,
    `serial_num`             int                                                           NOT NULL DEFAULT 0 COMMENT '实例节点运行时序列号',
    `gmt_create`             datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`                varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`           datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`             tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                 varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`              datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_instance_node`(`workflow_instance_code`, `workflow_node_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '审批流实例节点表(节点级别)' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_instance_node
-- ----------------------------
INSERT INTO `t_workflow_instance_node`
VALUES (1, 'WFI0001', 'WFN000001', 3, 5, 1, NULL, NULL, 0, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');
INSERT INTO `t_workflow_instance_node`
VALUES (2, 'WFI0001', 'WFN000003', 0, 5, 1, NULL, NULL, 10, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');
INSERT INTO `t_workflow_instance_node`
VALUES (3, 'WFI0001', 'WFN000005', 0, 5, 1, NULL, NULL, 20, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');
INSERT INTO `t_workflow_instance_node`
VALUES (4, 'WFI0001', 'WFN000002', 4, 5, 1, NULL, NULL, 30, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');

-- ----------------------------
-- Table structure for t_workflow_instance_node_hierarchy
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_instance_node_hierarchy`;
CREATE TABLE `t_workflow_instance_node_hierarchy`
(
    `id`                     int(10) UNSIGNED ZEROFILL NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `hierarchy_code`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批层次编码',
    `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批实例编码',
    `workflow_node_code`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '流程节点编码',
    `approval_user_code`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批人编码',
    `posted_flag`            int                                                            NOT NULL DEFAULT 0 COMMENT '是否生产代办事项 0：未审批 1：已审批（已抄送）',
    `gmt_create`             datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`                varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`           datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`             tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                 varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`              datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                    `idx_approval_user_code`(`approval_user_code`) USING BTREE,
    INDEX                    `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 165 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程实例节点审批层次表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_instance_node_hierarchy
-- ----------------------------
INSERT INTO `t_workflow_instance_node_hierarchy`
VALUES (0000000165, 'WFH0001', 'WFI0001', 'WFN000001', 'EMP_MGR_001', 0, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');
INSERT INTO `t_workflow_instance_node_hierarchy`
VALUES (0000000166, 'WFH0002', 'WFI0001', 'WFN000003', 'EMP_MGR_001', 0, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');
INSERT INTO `t_workflow_instance_node_hierarchy`
VALUES (0000000167, 'WFH0003', 'WFI0001', 'WFN000005', 'EMP_MGR_001', 0, '2026-12-03 16:05:12', '', NULL, '', 0, '',
        '2026-12-03 16:05:12');

-- ----------------------------
-- Table structure for t_workflow_instance_node_recipient
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_instance_node_recipient`;
CREATE TABLE `t_workflow_instance_node_recipient`
(
    `id`                     int                                                            NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `hierarchy_code`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批实例层次编码',
    `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批流程实例编码',
    `recipient_code`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '处理编码',
    `workflow_node_code`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '流程节点编码',
    `recipient_type`         int                                                            NOT NULL DEFAULT 1 COMMENT '接收类型(1:任意一人 2:所有人员)',
    `node_type`              int                                                            NOT NULL DEFAULT 0 COMMENT '节点类型：0：审批节点 1：抄送节点 2:逻辑节点 3：开始节点 4：结束节点',
    `approval_method`        int                                                            NOT NULL DEFAULT 1 COMMENT '审批方式 1:人工审批 2:自动通过 ',
    `approval_user_code`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批人编码',
    `approval_user_name`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '审批人姓名',
    `transfer_user_code`     varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '转交人编码',
    `transfer_user_name`     varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '转交人姓名',
    `status`                 int NULL DEFAULT 0 COMMENT '审批状态(0：已提交，1:审批中 2:通过 3:挂起 -1:驳回)',
    `approval_time`          datetime NULL DEFAULT NULL COMMENT '审批时间',
    `arrive_time`            datetime NULL DEFAULT NULL COMMENT '业务到达时间',
    `approval_opinion`       varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '审批意见',
    `gmt_create`             datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`                varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`           datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci   NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`             tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                 varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`              datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                    `idx_workflow_code`(`recipient_code`) USING BTREE,
    INDEX                    `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE,
    INDEX                    `idx_approval_user_code`(`approval_user_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流实例节点接收人处理表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_instance_node_recipient
-- ----------------------------

-- ----------------------------
-- Table structure for t_workflow_instance_notify_record
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_instance_notify_record`;
CREATE TABLE `t_workflow_instance_notify_record`
(
    `id`                     int                                                           NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workflow_code`          varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '审批流程code',
    `workflow_instance_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程实例编码',
    `workflow_node_code`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程节点编码',
    `notify_user_code`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '通知员工编码',
    `notify_user_name`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '通知员工名称',
    `notify_status`          tinyint                                                       NOT NULL DEFAULT 0 COMMENT '抄送状态：0：待抄送，1已抄送',
    `notify_time`            datetime NULL DEFAULT NULL COMMENT '通知时间',
    `gmt_create`             datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`                varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`           datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`               varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`             tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                 varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`              datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                    `idx_workflow_code`(`workflow_code`) USING BTREE,
    INDEX                    `idx_workflow_instance_code`(`workflow_instance_code`) USING BTREE,
    INDEX                    `idx_notify_user_code`(`notify_user_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批抄送通知表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_instance_notify_record
-- ----------------------------

-- ----------------------------
-- Table structure for t_workflow_node
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_node`;
CREATE TABLE `t_workflow_node`
(
    `id`                 int                                                           NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workflow_code`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程编码',
    `workflow_node_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程节点编码',
    `workflow_node_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程节点名称',
    `serial_num`         int                                                           NOT NULL DEFAULT 0 COMMENT '节点序号',
    `approval_method`    int                                                           NOT NULL DEFAULT 1 COMMENT '审批方式(1:任意一人 2:所有人员 3:指定人员)',
    `node_type`          int                                                           NOT NULL DEFAULT 0 COMMENT '节点类型：0：审批节点 1：抄送节点 2:逻辑分支节点 3：开始节点 4：结束节点',
    `recipient_type`     int                                                           NOT NULL DEFAULT 1 COMMENT '节点接收类型 1:人工审批 2:自动通过 ',
    `layout`             json NULL COMMENT '画布坐标位置',
    `gmt_create`         datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`            varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`       datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`         tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`             varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`          datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    `entry_function`     varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '进入条件函数（用于逻辑/网关节点的判定函数标识）',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                `idx_workflow_code`(`workflow_code`) USING BTREE,
    INDEX                `idx_workflow_node_code`(`workflow_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 558 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程节点定义表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_node
-- ----------------------------
INSERT INTO `t_workflow_node`
VALUES (558, 'WF00001', 'WFN000001', '开始', 0, 1, 3, 2, '{
  \"x\": 28.999969482421875, \"y\": 205.00001907348633}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (559, 'WF00001', 'WFN000002', '结束', 0, 1, 4, 2, '{
  \"x\": 1512.000030517578, \"y\": 265.0000190734863}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (560, 'WF00001', 'WFN000003', '审批', 0, 1, 0, 1, '{
  \"x\": 307.1750183105469, \"y\": 201.20000076293945}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (561, 'WF00001', 'WFN000004', '条件分支', 0, 1, 2, 1, '{
  \"x\": 618.1999816894531, \"y\": 220.20000076293945}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (562, 'WF00001', 'WFN000005', '审批', 0, 1, 0, 1, '{
  \"x\": 995.1999816894532, \"y\": 147.20000076293945}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (563, 'WF00001', 'WFN000006', '审批', 0, 1, 0, 1, '{
  \"x\": 1013.1999816894532, \"y\": 305.20000076293945}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (564, 'WF00001', 'WFN000007', '审批', 0, 1, 0, 1, '{
  \"x\": 1000.1999816894532, \"y\": 443.20000076293945}', '2026-12-03 16:04:35', '', NULL, '', 0, '',
        '2026-12-03 16:04:35', NULL);
INSERT INTO `t_workflow_node`
VALUES (565, 'WF00002', 'WFN000008', '提交', 1, 1, 3, 2, NULL, '2026-12-03 16:07:56', '', NULL, '', 0, '',
        '2026-12-03 16:07:56', NULL);
INSERT INTO `t_workflow_node`
VALUES (566, 'WF00002', 'WFN000009', '结束', 2, 1, 4, 2, NULL, '2026-12-03 16:07:56', '', NULL, '', 0, '',
        '2026-12-03 16:07:56', NULL);

-- ----------------------------
-- Table structure for t_workflow_node_branch
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_node_branch`;
CREATE TABLE `t_workflow_node_branch`
(
    `id`                   bigint                                                        NOT NULL AUTO_INCREMENT,
    `workflow_code`        varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '工作流编码',
    `workflow_node_code`   varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '工作流节点编码',
    `branch_node_code`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '分支编码（节点内唯一，如 if, elif_1, elif_2, else）',
    `branch_name`          varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '分支名称',
    `branch_type`          varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '分支类型：CONDITION-条件分支, ELSE-兜底分支, DEFAULT-默认分支',
    `condition_group_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '条件组编码',
    `target_node_code`     varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '' COMMENT '下个工作流节点编码',
    `sort_order`           int                                                           NOT NULL DEFAULT 0,
    `enabled`              tinyint(1) NULL DEFAULT 1,
    `is_deleted`           tinyint NULL DEFAULT 0,
    `creator`              varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `gmt_create`           datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `gmt_modified`         datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `modifier`             varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL DEFAULT '',
    `remark`               varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_node_branch`(`workflow_node_code`, `branch_node_code`) USING BTREE,
    INDEX                  `idx_node`(`workflow_node_code`) USING BTREE,
    INDEX                  `idx_target`(`target_node_code`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程分支表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_node_branch
-- ----------------------------
INSERT INTO `t_workflow_node_branch`
VALUES (1, 'WF00001', 'WFN000004', 'WBNR00001', '条件1', 'CONDITION', 'WCG000001', 'WFN000005', 1, 1, 0, NULL,
        '2026-12-03 16:04:36', '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_node_branch`
VALUES (2, 'WF00001', 'WFN000004', 'WBNR00002', '条件2', 'CONDITION', 'WCG000002', 'WFN000006', 1, 1, 0, NULL,
        '2026-12-03 16:04:36', '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_node_branch`
VALUES (3, 'WF00001', 'WFN000004', 'WBNR00003', '默认', 'ELSE', '', 'WFN000007', 999, 1, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);

-- ----------------------------
-- Table structure for t_workflow_node_event
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_node_event`;
CREATE TABLE `t_workflow_node_event`
(
    `id`            bigint                                                        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `workflow_code` bigint                                                        NOT NULL COMMENT '工作流code',
    `node_code`     bigint                                                        NOT NULL COMMENT '节点code',
    `event_code`    bigint                                                        NOT NULL COMMENT '事件定义code',
    `trigger_point` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '触发时机(BEFORE_ENTER：进入节点前 AFTER_LEAVE：离开节点后)',
    `exec_order`    int                                                           NOT NULL DEFAULT 0 COMMENT '执行顺序（小的先执行）',
    `enabled`       tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
    `param_schema` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '参数配置（JSON 格式，节点级别可覆盖事件定义的默认值）',
    `gmt_create`    datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`  datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`    tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`        varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `uk_node_event_trigger`(`node_code`, `event_code`, `trigger_point`) USING BTREE,
    INDEX           `idx_node`(`node_code`) USING BTREE,
    INDEX           `idx_workflow`(`workflow_code`) USING BTREE,
    INDEX           `idx_event`(`event_code`) USING BTREE,
    INDEX           `idx_node_trigger`(`node_code`, `trigger_point`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '节点事件绑定表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of t_workflow_node_event
-- ----------------------------

-- ----------------------------
-- Table structure for t_workflow_node_recipient
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_node_recipient`;
CREATE TABLE `t_workflow_node_recipient`
(
    `id`                           int                                                           NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workflow_node_recipient_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '节点接收者规则编码1',
    `workflow_node_code`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '流程节点编码',
    `approval_rule_type`           varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审批规则类型(direct_supervisor直属上级 direct_up_supervisor直属上上级  designated_employee指定员工 designated_position指定岗位 submitter 提交人自己)',
    `rule_code`                    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '审批规则编码',
    `param_type`                   int NULL DEFAULT NULL COMMENT '参数类型 0:指定人员 1：指定岗位',
    `param_value`                  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '参数值',
    `gmt_create`                   datetime                                                      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `creator`                      varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
    `gmt_modified`                 datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `modifier`                     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
    `is_deleted`                   tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
    `remark`                       varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
    `sync_time`                    datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX                          `idx_workflow_node_code`(`workflow_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 275 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审批流程节点接收者表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_node_recipient
-- ----------------------------
INSERT INTO `t_workflow_node_recipient`
VALUES (275, 'WNR000001', 'WFN000001', 'submitter', '', 0, '', '2026-12-03 16:04:36', '', NULL, '', 0, '',
        '2026-12-03 16:04:36');
INSERT INTO `t_workflow_node_recipient`
VALUES (276, 'WNR000002', 'WFN000003', 'designated_employee', '', 0, 'EMP_MGR_001', '2026-12-03 16:04:36', '', NULL, '',
        0, '', '2026-12-03 16:04:36');
INSERT INTO `t_workflow_node_recipient`
VALUES (277, 'WNR000003', 'WFN000005', 'designated_employee', '', 0, 'EMP_MGR_001', '2026-12-03 16:04:36', '', NULL, '',
        0, '', '2026-12-03 16:04:36');
INSERT INTO `t_workflow_node_recipient`
VALUES (278, 'WNR000004', 'WFN000006', 'designated_employee', '', 0, 'EMP_MGR_001', '2026-12-03 16:04:36', '', NULL, '',
        0, '', '2026-12-03 16:04:36');
INSERT INTO `t_workflow_node_recipient`
VALUES (279, 'WNR000005', 'WFN000007', 'designated_employee', '', 0, 'EMP_MGR_001', '2026-12-03 16:04:36', '', NULL, '',
        0, '', '2026-12-03 16:04:36');
INSERT INTO `t_workflow_node_recipient`
VALUES (280, 'WNR000006', 'WFN000008', 'submitter', '', 0, '', '2026-12-03 16:07:56', '', NULL, '', 0, '',
        '2026-12-03 16:07:56');

-- ----------------------------
-- Table structure for t_workflow_parameter_definition
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_parameter_definition`;
CREATE TABLE `t_workflow_parameter_definition`  (
                                                    `id`            bigint                                                         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                    `param_code`    varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL COMMENT '参数编码（唯一标识，如 MEETING_AMOUNT）',
                                                    `param_name`    varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci  NOT NULL COMMENT '参数名称（显示名，如 会议金额）',
                                                    `business_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci   NOT NULL DEFAULT '' COMMENT '业务类型',
                                                    `enabled`       tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用, 0-禁用',
                                                    `gmt_create`    datetime                                                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                    `creator`       varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '创建人',
                                                    `gmt_modified`  datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
                                                    `modifier`      varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci  NOT NULL DEFAULT '' COMMENT '修改人',
                                                    `is_deleted`    tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 1-无效 0-有效',
                                                    `remark`        varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '备注',
                                                    `sync_time`     datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据操作时间',
                                                    PRIMARY KEY (`id`) USING BTREE,
                                                    UNIQUE INDEX `uk_workflow_param`(`param_code`) USING BTREE COMMENT '工作流内参数编码唯一'
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '工作流参数定义表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_parameter_definition
-- ----------------------------

-- ----------------------------
-- Table structure for t_workflow_transition
-- ----------------------------
DROP TABLE IF EXISTS `t_workflow_transition`;
CREATE TABLE `t_workflow_transition`
(
    `id`              bigint                                                       NOT NULL AUTO_INCREMENT,
    `workflow_code`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '所属流程编码',
    `transition_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '连线编码',
    `transition_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '' COMMENT '连线名称（如\"通过分支\"\"金额>1000\"）',
    `from_node_code`  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '源节点编码',
    `to_node_code`    varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '目标节点编码',
    `priority`        int NULL DEFAULT 0 COMMENT '优先级（多个 outgoing 边时，按优先级判断）',
    `is_deleted`      tinyint NULL DEFAULT 0,
    `creator`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    `gmt_create`      datetime NULL DEFAULT CURRENT_TIMESTAMP,
    `gmt_modified`    datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `modifier`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
    `remark`          varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    PRIMARY KEY (`id`) USING BTREE,
    INDEX             `idx_from`(`workflow_code`, `from_node_code`) USING BTREE,
    INDEX             `idx_to`(`workflow_code`, `to_node_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 495 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '流程流转连线表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of t_workflow_transition
-- ----------------------------
INSERT INTO `t_workflow_transition`
VALUES (495, 'WF00001', '', 'default', 'WFN000001', 'WFN000003', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (496, 'WF00001', '', 'default', 'WFN000003', 'WFN000004', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (497, 'WF00001', '', 'WBNR00001', 'WFN000004', 'WFN000005', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (498, 'WF00001', '', 'WBNR00002', 'WFN000004', 'WFN000006', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (499, 'WF00001', '', 'WBNR00003', 'WFN000004', 'WFN000007', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (500, 'WF00001', '', 'default', 'WFN000005', 'WFN000002', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (501, 'WF00001', '', 'default', 'WFN000006', 'WFN000002', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);
INSERT INTO `t_workflow_transition`
VALUES (502, 'WF00001', '', 'default', 'WFN000007', 'WFN000002', 0, 0, NULL, '2026-12-03 16:04:36',
        '2026-12-03 16:04:36', '', NULL);

SET FOREIGN_KEY_CHECKS = 1;
