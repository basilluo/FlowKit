package com.basil.flow.api.param;



import com.basil.flow.api.dto.BusinessParam;

import java.util.List;

/**
 * @Author luole
 * description:审批规则接口
 * 新增审批规则需要再ApprovalRuleTypeEnum 新增一条数据
 */
public interface ApprovalRule {
    String getCode();

    /**
     * 审批规则显示名称，如 "直属上级"
     */
    String getDesc();
    /**
     * @param businessParam 业务上下文参数
     * @param args      审批人参数
     *                  获取审批人编码
     * @return
     */
    List<String> getUserCode(BusinessParam businessParam, String... args);
}
