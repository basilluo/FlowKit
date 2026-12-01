package com.basil.flow.core.approvalRule;

import com.basil.flow.api.dto.BusinessParam;
import org.springframework.stereotype.Component;
import com.basil.flow.api.param.ApprovalRule;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @Author luole
 * description:
 */
@Component
public class DesignatedPosition implements ApprovalRule {
    @Override
    public String getCode() {
        return "designated_position";
    }
    @Override
    public String getDesc() {
        return "指定岗位";
    }
    @Override
    public List<String> getUserCode(BusinessParam businessParam, String... args) {
        List<String> positionList = Arrays.asList(args);
        return Collections.emptyList();
    }
}
