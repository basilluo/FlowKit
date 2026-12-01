package com.basil.flow.api.account;

import java.util.List;

/**
 * 账户查询服务 — 由业务方（调用流程引擎的项目）实现此接口，注入到 Spring 容器中。
 * <p>
 * 流程引擎内部通过此接口查询账户信息，不再依赖具体的账户实现。</p>
 */
public interface AccountQueryService {

    /**
     * 根据账户编码列表批量查询账户信息
     *
     * @param accountCodes 账户编码列表
     * @return 账户信息列表，返回空列表表示未查询到任何账户
     */
    List<AccountDTO> listAccountsByCodes(List<String> accountCodes);
    /**
     * 根据账户编码列表批量查询账户信息
     *
     * @param accountCode 账户编码列表
     * @return 账户信息列表，返回空列表表示未查询到任何账户
     */
    AccountDTO getAccountsByCode(String accountCode);

    /**
     * 查询指定账户的直属上级账户编码
     *
     * @param accountCode 账户编码
     * @return 直属上级的账户编码，若无上级则返回 null
     */
    AccountDTO getSuperiorAccount(String accountCode);
    /**
     * 查询所有账户列表
     *
     * @return 所有账户列表，返回空列表表示未查询到任何账户
     */
    List<AccountDTO> getAllAccountList();
}
