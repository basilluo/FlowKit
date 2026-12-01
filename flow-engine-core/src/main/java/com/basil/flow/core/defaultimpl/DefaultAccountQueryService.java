package com.basil.flow.core.defaultimpl;

import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AccountQueryService 默认实现（测试桩）
 * <p>
 * 当外部项目没有提供自己的实现时，使用此默认实现。
 * 生产环境应该由调用方提供真实实现。
 * </p>
 * <p>
 * 使用 @ConditionalOnMissingBean 注解，当 Spring 容器中已经存在
 * AccountQueryService 的实现时，此默认实现不会生效。
 * </p>
 *
 * @author FlowEngine
 */
@Slf4j
@Component
@ConditionalOnMissingBean(AccountQueryService.class)
public class DefaultAccountQueryService implements AccountQueryService {

    @Override
    public List<AccountDTO> listAccountsByCodes(List<String> accountCodes) {
        if (accountCodes == null || accountCodes.isEmpty()) {
            return Collections.emptyList();
        }
        log.warn("使用默认账户查询实现（测试桩），生产环境请提供真实实现。accountCodes={}", accountCodes);
        return accountCodes.stream()
                .map(code -> new AccountDTO(code, "测试用户_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public AccountDTO getAccountsByCode(String accountCode) {
        log.warn("使用默认账户查询实现（测试桩），生产环境请提供真实实现。accountCode={}", accountCode);
        return new AccountDTO(accountCode, "测试用户_" + accountCode);
    }

    @Override
    public AccountDTO getSuperiorAccount(String accountCode) {
        log.warn("使用默认上级查询实现（测试桩），生产环境请提供真实实现。accountCode={}", accountCode);
        // 默认返回 null，表示没有上级
        return null;
    }

    @Override
    public List<AccountDTO> getAllAccountList() {
        return Collections.emptyList();
    }
}
