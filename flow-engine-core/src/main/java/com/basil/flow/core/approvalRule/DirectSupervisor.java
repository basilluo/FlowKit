package com.basil.flow.core.approvalRule;

import cn.hutool.extra.spring.SpringUtil;
import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import com.basil.flow.api.dto.BusinessParam;
import com.basil.flow.api.param.ApprovalRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @Author luole
 * description:审批规则-直属上级
 */
@Slf4j
@Component
public class DirectSupervisor implements ApprovalRule {
    @Override
    public String getCode() {
        return "direct_supervisor";
    }
    @Override
    public String getDesc() {
        return "直属上级";
    }

    @Override
    public List<String> getUserCode(BusinessParam businessParam, String... args) {
        log.info("获取直属上级审批人编码：businessParam={},rag={}", businessParam, Arrays.toString(args));
        List<String> userCodeList = Arrays.asList(args);
        AccountQueryService accountService = SpringUtil.getBean(AccountQueryService.class);
        AccountDTO accountListDTO = accountService.getSuperiorAccount(businessParam.getSubmitUserCode());
        if (accountListDTO == null) {
            return Collections.emptyList();
        }
        log.info("获取直属上级审批人编码结果：{}", accountListDTO);
        return Collections.singletonList(accountListDTO.getAccountCode());
    }
}
