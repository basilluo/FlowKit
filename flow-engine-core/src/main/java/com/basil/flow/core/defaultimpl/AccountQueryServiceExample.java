package com.basil.flow.core.defaultimpl;

import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AccountQueryService 外部实现示例
 * <p>
 * 【使用说明】
 * 1. 将此示例代码复制到你的项目中
 * 2. 修改为你的真实业务逻辑
 * 3. 添加 @Component 注解，让 Spring 自动扫描
 * </p>
 * <p>
 * 【实现原理】
 * - flow-engine-core 提供了 DefaultAccountQueryService 作为默认实现（测试桩）
 * - 默认实现使用了 @ConditionalOnMissingBean 注解
 * - 当你的项目提供了 AccountQueryService 的实现时，默认实现会自动失效
 * - Spring 会使用你提供的实现
 * </p>
 * <p>
 * 【注意事项】
 * - 你的实现类必须添加 @Component 或 @Service 注解
 * - 你的实现类必须在 flow-engine-core 的包扫描路径之外（避免冲突）
 * - 建议在启动类上添加 @ComponentScan 扫描你的实现类所在包
 * </p>
 *
 * @author FlowEngine
 */
// @Component  // 取消注释以启用
public class AccountQueryServiceExample implements AccountQueryService {

    // @Autowired  // 注入你的业务 Service
    // private UserService userService;

    @Override
    public List<AccountDTO> listAccountsByCodes(List<String> accountCodes) {
        if (accountCodes == null || accountCodes.isEmpty()) {
            return Collections.emptyList();
        }

        // TODO: 替换为你的真实业务逻辑
        // 示例：从数据库查询用户信息
        // List<User> users = userService.selectByAccountCodes(accountCodes);
        // return users.stream()
        //     .map(user -> new AccountDTO(user.getAccountCode(), user.getEmployeeName()))
        //     .collect(Collectors.toList());

        // 这里是示例代码，实际使用时请删除
        return accountCodes.stream()
                .map(code -> new AccountDTO(code, "真实用户_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public AccountDTO getAccountsByCode(String accountCode) {
        // TODO: 替换为你的真实业务逻辑
        // User user = userService.selectByAccountCode(accountCode);
        // if (user != null) {
        //     return new AccountDTO(user.getAccountCode(), user.getEmployeeName());
        // }
        // return null;

        // 这里是示例代码，实际使用时请删除
        return new AccountDTO(accountCode, "真实用户_" + accountCode);
    }

    @Override
    public AccountDTO getSuperiorAccount(String accountCode) {
        // TODO: 替换为你的真实业务逻辑
        // 查询用户的直属上级
        // User user = userService.selectByAccountCode(accountCode);
        // if (user != null && user.getManagerCode() != null) {
        //     return user.getManagerCode();
        // }
        // return null;

        // 这里是示例代码，实际使用时请删除
        return null;
    }

    @Override
    public List<AccountDTO> getAllAccountList() {
        return Collections.emptyList();
    }
}
