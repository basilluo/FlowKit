package com.basil.flow.core.approvalRule;

import com.basil.flow.api.dto.BusinessParam;
import org.springframework.stereotype.Component;
import com.basil.flow.api.param.ApprovalRule;

import java.util.Arrays;
import java.util.List;

/**
 * @Author luole
 * description:
 */
@Component
public class DesignatedEmployee implements ApprovalRule {
    @Override
    public String getCode() {
        return "designated_employee";
    }
    @Override
    public String getDesc() {
        return "指定员工";
    }
    /**
     * 获取审批人编码
     *
     * @return
     */
    @Override
    public List<String> getUserCode(BusinessParam businessParam, String... args) {
        return Arrays.asList(args);
    }
}
