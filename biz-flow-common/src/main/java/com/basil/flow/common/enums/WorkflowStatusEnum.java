package com.basil.flow.common.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author luole
 * description:工作流状态枚举
 */
@AllArgsConstructor
@Getter
public enum WorkflowStatusEnum {

    //审批处理状态
    /**
     * 已提交（草稿状态）
     */
    SUBMITTED(0, "已提交"),

    /**
     * 审批中
     */
    APPROVING(1, "处理中"),

    /**
     * 已审批通过（人工+自动）
     */
    APPROVED(2, "已审批通过"),

    /**
     * 已挂起
     */
    SUSPENDED(3, "已挂起"),
    /**
     * 已失效
     */
    INVALID(4, "已失效"),
    /**
     * 待处理
     */
    PENDING(5, "待处理"),
    /**
     * 系统代通过(未找到审批人或已离职时、提交)
     *
     */
    SYSTEM_APPROVED(6, "系统代审批通过"),

    /**
     * 已驳回
     */
    REJECTED(-1, "已驳回"),
    /**
     * 已结束
     */
    FINISHED(9, "已结束");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String desc;

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static WorkflowStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WorkflowStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static String getDescByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (WorkflowStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status.desc;
            }
        }
        return null;
    }

    public static boolean isNodeDealt(Integer code) {
        if (code == null) {
            return false;
        }
        WorkflowStatusEnum status = getByCode(code);
        return status == APPROVED || status == INVALID || status == REJECTED || status == SYSTEM_APPROVED;

    }


    /**
     * 工作流状态文案转换
     */
    public static String settlementAuditConvert(Integer workflowStatus) {
        if (ObjectUtil.isEmpty(workflowStatus)) {
            return "未提交";
        }
        if (ObjectUtil.equal(workflowStatus, WorkflowStatusEnum.FINISHED.getCode())) {
            return "已通过";
        }
        if (ObjectUtil.equal(workflowStatus, WorkflowStatusEnum.REJECTED.getCode())) {
            return "已拒绝";
        }
        return "处理中";

    }


}
