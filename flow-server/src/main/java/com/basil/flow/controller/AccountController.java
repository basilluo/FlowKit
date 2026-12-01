package com.basil.flow.controller;

import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.account.AccountDTO;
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
@RequestMapping("/inner/account")
public class AccountController extends BaseController {

    /**
     * 获取所有可选的审批人列表
     */
    @GetMapping("/list")
    public BaseResult<List<AccountDTO>> list() {
        //AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
        List<AccountDTO> list = new java.util.ArrayList<>();
        list.add(new AccountDTO("EMP001", "提交人_EMP001"));
        list.add(new AccountDTO("EMP_MGR_001", "张经理"));
        list.add(new AccountDTO("EMP_GM_001", "李总"));
        return success(list);
    }
}
