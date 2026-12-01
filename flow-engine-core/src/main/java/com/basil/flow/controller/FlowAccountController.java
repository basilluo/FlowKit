package com.basil.flow.controller;

import cn.hutool.extra.spring.SpringUtil;
import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 账户查询 — 供前端选择审批人使用
 */
@Slf4j
@RestController
@RequestMapping("/flow/account")
public class FlowAccountController extends BaseController {

    /**
     * 获取所有可选的审批人列表
     */
    @GetMapping("/list")
    public BaseResult<List<AccountDTO>> list() {
        AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
        List<AccountDTO> list = accountQueryService.getAllAccountList();
        return success(list);
    }
}
