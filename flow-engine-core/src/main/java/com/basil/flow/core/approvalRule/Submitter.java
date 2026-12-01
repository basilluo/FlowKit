package com.basil.flow.core.approvalRule;

import com.basil.flow.api.dto.BusinessParam;
import org.springframework.stereotype.Component;
import com.basil.flow.api.param.ApprovalRule;

import java.util.Collections;
import java.util.List;

/**
 * @Author luole
 * description:
 */
@Component
public class Submitter implements ApprovalRule {
    @Override
    public String getCode() {
        return "submitter";
    }
    @Override
    public String getDesc() {
        return "提交人";
    }
    /**
     * 获取审批人编码
     *
     * @return
     */
    @Override
    public List<String> getUserCode(BusinessParam businessParam, String... args) {
        return Collections.singletonList(businessParam.getSubmitUserCode());
    }
}
