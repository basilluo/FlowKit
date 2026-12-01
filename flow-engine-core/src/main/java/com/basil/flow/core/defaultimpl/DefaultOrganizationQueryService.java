package com.basil.flow.core.defaultimpl;

import com.basil.flow.api.organization.OrganizationDTO;
import com.basil.flow.api.organization.OrganizationQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OrganizationQueryService 默认实现（测试桩）
 * <p>
 * 当外部项目没有提供自己的实现时，使用此默认实现。
 * 生产环境应该由调用方提供真实实现。
 * </p>
 * <p>
 * 使用 @ConditionalOnMissingBean 注解，当 Spring 容器中已经存在
 * OrganizationQueryService 的实现时，此默认实现不会生效。
 * </p>
 *
 * @author FlowEngine
 */
@Slf4j
@Component
@ConditionalOnMissingBean(OrganizationQueryService.class)
public class DefaultOrganizationQueryService implements OrganizationQueryService {

    @Override
    public List<OrganizationDTO> listOrganizationsByCodes(List<String> orgCodes) {
        if (orgCodes == null || orgCodes.isEmpty()) {
            return Collections.emptyList();
        }
        log.warn("使用默认组织机构查询实现（测试桩），生产环境请提供真实实现。orgCodes={}", orgCodes);
        return orgCodes.stream()
                .map(code -> new OrganizationDTO(code, "测试部门_" + code, "PARENT_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public OrganizationDTO getOrganizationByCode(String orgCode) {
        log.warn("使用默认组织机构查询实现（测试桩），生产环境请提供真实实现。orgCode={}", orgCode);
        return new OrganizationDTO(orgCode, "测试部门_" + orgCode, "PARENT_" + orgCode);
    }
    @Override
    public List<OrganizationDTO> listAllOrganizations() {
        log.warn("使用默认组织机构查询实现（测试桩），生产环境请提供真实实现。");
        return Collections.emptyList();
    }
}
