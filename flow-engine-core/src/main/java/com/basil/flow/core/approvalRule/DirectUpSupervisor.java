package com.basil.flow.core.approvalRule;

import com.basil.flow.api.dto.BusinessParam;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class DirectUpSupervisor implements ApprovalRule {
    @Override
    public String getCode() {
        return "direct_up_supervisor";
    }
    @Override
    public String getDesc() {
        return "直属上上级";
    }
    @Override
    public List<String> getUserCode(BusinessParam businessParam, String... args) {
        log.info("获取直属上上级审批人编码：businessParam={},args={}", businessParam, Arrays.toString(args));
        return Collections.emptyList();
    }
}
