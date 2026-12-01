package com.basil.flow.common.enums;

import com.basil.flow.common.base.model.SystemState;

/**
 * @Author luole
 * description:
 */
public enum FlowErrorEnum implements SystemState {
    DATA_NOT_EXIST(69250001, "数据不存在"),
    ACCOUNT_NOT_EXIST(69250007, "账号已停用"),

    /**
     * 审批流程相关 开始
     */
    WORKFLOW_NOT_EXIST(69250026, "审批流程不存在"),
    WORKFLOW_APPROVAL_ACTION_NOT_EXIST(69250027, "无效的审批动作"),
    WORKFLOW_INSTANCE_STATUS_ERROR(69250028, "审批流程已结束，无需审批"),
    WORKFLOW_INSTANCE_NODE_RECIPIENT_NOT_EXIST(69250029, "审批流程实例节点审批事项不存在"),
    WORKFLOW_INSTANCE_NODE_RECIPIENT_STATUS_ERROR(69250030, "审批流程实例节点审批事项状态异常"),
    APPROVAL_RULE_NOT_EXIST(69250031, "审批规则不存在"),
    NODE_STRATEGY_NOT_FOUND(69250032, "节点策略不存在"),
    WORKFLOW_INSTANCE_RECIPIENT_INVALID_ERROR(69250033, "节点已通过，无待审批事项"),
    WORKFLOW_INSTANCE_FINISHED_ERROR(69250034, "审批流程已结束"),
    WORKFLOW_BUSINESS_DOC_NOT_EXIST(69250035, "业务单据审批详情不存在"),
    WORKFLOW_INSTANCE_NODE_RECIPIENT_USER_ERROR(69250036, "当前用户无操作权限"),
    ACCOUNT_NO_PERMISSION_IN_WORKFLOW_INSTANCE(69250037, "账号无流程查看权限"),

    FILE_UPLOAD_ERROR(69250038, "文件上传失败"),
    FILE_IMPORT_ERROR(69250039, "excel导入失败"),
    FILE_EXCHANGE_ERROR(69250040, "导入文件转换异常"),
    WORKFLOW_INSTANCE_NODE_RECIPIENT_DEALT_ERROR(69250041, "审批人已处理，无法替换"),
    RECIPIENT_REPLACE_NO_CHANGE_ERROR(69250042, "替换审批人与原审批人无变化，无法替换"),

    // 审批流程模板管理相关
    WORKFLOW_NAME_DUPLICATE(69250043, "审批流程名称已存在"),
    WORKFLOW_NODE_SERIAL_NUM_DUPLICATE(69250044, "节点序号重复"),
    WORKFLOW_NODE_START_END_INVALID(69250045, "开始节点必须在首位，结束节点必须在末位"),
    WORKFLOW_NODE_RECIPIENT_EMPTY(69250046, "审批节点必须配置至少一个接收者规则"),
    WORKFLOW_DISTRIBUTE_CONFLICT(69250047, "该业务类型+组织的流程分配已存在"),
    WORKFLOW_HAS_RUNNING_INSTANCE(69250048, "存在运行中的流程实例，无法删除或禁用"),
    WORKFLOW_NODE_START_ONLY_ONE(69250049, "开始节点只能有一个"),
    WORKFLOW_NODE_END_ONLY_ONE(69250050, "结束节点只能有一个"),
    WORKFLOW_DISTRIBUTE_NOT_EXIST(69250051, "审批流分配规则不存在"),
    ;

    private Integer code;
    private String message;

    FlowErrorEnum(Integer code, String msg) {
        this.code = code;
        this.message = msg;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}
