package com.basil.flow.service;

import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AccountQueryService 测试桩实现
 *
 * 在缺少业务方实现的本地开发环境中使用，返回虚构的员工数据。
 * 生产环境应由调用方（如 ems-server）提供真实实现。
 */
@Component
public class StubAccountQueryService implements AccountQueryService {

    @Override
    public List<AccountDTO> listAccountsByCodes(List<String> accountCodes) {
        if (accountCodes == null || accountCodes.isEmpty()) {
            return Collections.emptyList();
        }
        return accountCodes.stream()
                .map(code -> new AccountDTO(code, "测试用户_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public AccountDTO getAccountsByCode(String accountCode) {
        return new AccountDTO(accountCode, "测试用户_" + accountCode);
    }

    @Override
    public AccountDTO getSuperiorAccount(String accountCode) {
        // 虚构层级：任何人都属于 EMP_MGR_001
        return new AccountDTO(accountCode, "测试用户_" + accountCode);
    }

    @Override
    public List<AccountDTO> getAllAccountList() {
        return Collections.singletonList(new AccountDTO("EMP_MGR_001", "测试用户_EMP_MGR_001"));
    }
}
