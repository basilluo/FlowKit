-- =============================================
-- 测试数据 — 会议创建审批（含 XOR 排他网关）
-- =============================================

-- 清理上一次测试残留数据
DELETE
FROM t_workflow_instance_token;
DELETE
FROM t_workflow_instance_node_recipient;
DELETE
FROM t_workflow_instance_node_hierarchy;
DELETE
FROM t_workflow_instance_node;
DELETE
FROM t_workflow_instance_notify_record;
DELETE
FROM t_workflow_instance;
DELETE FROM t_ems_push_task_record;
DELETE FROM t_ems_push_task;
DELETE
FROM t_workflow_log;
DELETE
FROM t_workflow_gateway;
DELETE
FROM t_workflow_transition;
DELETE
FROM t_workflow_node_recipient;
DELETE
FROM t_workflow_node;
DELETE
FROM t_workflow;

-- 流程定义
INSERT INTO t_workflow (workflow_code, workflow_name, business_type, status, company_code, description, creator,
                        is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', '会议创建审批', 'meeting_create', 1, 'COMPANY_001', '测试流程', 'admin', 0, NOW(), NOW());

-- 节点
INSERT INTO t_workflow_node (workflow_code, workflow_node_code, workflow_node_name, serial_num, approval_method,
                             node_type, recipient_type, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'START', '开始', 1, 1, 3, 2, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node (workflow_code, workflow_node_code, workflow_node_name, serial_num, approval_method,
                             node_type, recipient_type, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'NODE_MGR', '部门经理审批', 2, 1, 0, 1, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node (workflow_code, workflow_node_code, workflow_node_name, serial_num, approval_method,
                             node_type, recipient_type, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'XOR_AMOUNT', '金额判断', 3, 1, 2, 2, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node (workflow_code, workflow_node_code, workflow_node_name, serial_num, approval_method,
                             node_type, recipient_type, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'NODE_AUTO', '自动通过', 4, 1, 0, 2, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node (workflow_code, workflow_node_code, workflow_node_name, serial_num, approval_method,
                             node_type, recipient_type, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'NODE_GM', '总经理审批', 5, 1, 0, 1, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node (workflow_code, workflow_node_code, workflow_node_name, serial_num, approval_method,
                             node_type, recipient_type, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'END', '结束', 6, 1, 4, 2, 'admin', 0, NOW(), NOW());

-- 节点接收人
INSERT INTO t_workflow_node_recipient (workflow_node_code, approval_rule_type, rule_code, param_type, param_value,
                                       creator, is_deleted, gmt_create, gmt_modified)
VALUES ('START', 'submitter', NULL, 0, '', 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node_recipient (workflow_node_code, approval_rule_type, rule_code, param_type, param_value,
                                       creator, is_deleted, gmt_create, gmt_modified)
VALUES ('NODE_MGR', 'designated_employee', NULL, 0, 'EMP_MGR_001', 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_node_recipient (workflow_node_code, approval_rule_type, rule_code, param_type, param_value,
                                       creator, is_deleted, gmt_create, gmt_modified)
VALUES ('NODE_GM', 'designated_employee', NULL, 0, 'EMP_GM_001', 'admin', 0, NOW(), NOW());

-- 连线
INSERT INTO t_workflow_transition (workflow_code, transition_code, transition_name, from_node_code, to_node_code,
                                   condition_expr, priority, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'T1', '开始→经理', 'START', 'NODE_MGR', NULL, 0, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_transition (workflow_code, transition_code, transition_name, from_node_code, to_node_code,
                                   condition_expr, priority, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'T2', '经理→网关', 'NODE_MGR', 'XOR_AMOUNT', NULL, 0, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_transition (workflow_code, transition_code, transition_name, from_node_code, to_node_code,
                                   condition_expr, condition_desc, priority, creator, is_deleted, gmt_create,
                                   gmt_modified)
VALUES ('WF_MEETING_CREATE', 'T3', '≤5000→自动通过', 'XOR_AMOUNT', 'NODE_AUTO', 'amount <= 5000', '金额≤5000', 1, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_transition (workflow_code, transition_code, transition_name, from_node_code, to_node_code,
                                   condition_expr, condition_desc, priority, creator, is_deleted, gmt_create,
                                   gmt_modified)
VALUES ('WF_MEETING_CREATE', 'T4', '>5000→总经理', 'XOR_AMOUNT', 'NODE_GM', 'amount > 5000', '金额>5000', 2, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_transition (workflow_code, transition_code, transition_name, from_node_code, to_node_code,
                                   condition_expr, priority, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'T5', '自动通过→结束', 'NODE_AUTO', 'END', NULL, 0, 'admin', 0, NOW(), NOW());
INSERT INTO t_workflow_transition (workflow_code, transition_code, transition_name, from_node_code, to_node_code,
                                   condition_expr, priority, creator, is_deleted, gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'T6', '总经理→结束', 'NODE_GM', 'END', NULL, 0, 'admin', 0, NOW(), NOW());

-- 网关
INSERT INTO t_workflow_gateway (workflow_code, gateway_code, gateway_type, default_target, creator, is_deleted,
                                gmt_create, gmt_modified)
VALUES ('WF_MEETING_CREATE', 'XOR_AMOUNT', 1, 'NODE_GM', 'admin', 0, NOW(), NOW());
