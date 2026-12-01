package com.basil.flow.core.defaultimpl;

import com.basil.flow.api.organization.OrganizationDTO;
import com.basil.flow.api.organization.OrganizationQueryService;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OrganizationQueryService 外部实现示例
 * <p>
 * 【使用说明】
 * 1. 将此示例代码复制到你的项目中
 * 2. 修改为你的真实业务逻辑
 * 3. 添加 @Component 或 @Service 注解，让 Spring 自动扫描
 * </p>
 * <p>
 * 【实现原理】
 * - flow-engine-core 提供了 DefaultOrganizationQueryService 作为默认实现（测试桩）
 * - 默认实现使用了 @ConditionalOnMissingBean 注解
 * - 当你的项目提供了 OrganizationQueryService 的实现时，默认实现会自动失效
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
public class OrganizationQueryServiceExample implements OrganizationQueryService {

    // @Autowired  // 注入你的业务 Service
    // private OrganizationService organizationService;

    @Override
    public List<OrganizationDTO> listOrganizationsByCodes(List<String> orgCodes) {
        if (orgCodes == null || orgCodes.isEmpty()) {
            return Collections.emptyList();
        }

        // TODO: 替换为你的真实业务逻辑
        // 示例：从数据库查询组织机构信息
        // List<Organization> orgs = organizationService.selectByCodes(orgCodes);
        // return orgs.stream()
        //     .map(org -> {
        //         OrganizationDTO dto = new OrganizationDTO(org.getOrgCode(), org.getOrgName());
        //         dto.setParentOrgCode(org.getParentOrgCode());
        //         dto.setLevel(org.getLevel());
        //         dto.setOrgType(org.getOrgType());
        //         dto.setStatus(org.getStatus());
        //         dto.setLeaderAccountCode(org.getLeaderAccountCode());
        //         return dto;
        //     })
        //     .collect(Collectors.toList());

        // 这里是示例代码，实际使用时请删除
        return orgCodes.stream()
                .map(code -> new OrganizationDTO(code, "真实部门_" + code, "PARENT_" + code))
                .collect(Collectors.toList());
    }

    @Override
    public OrganizationDTO getOrganizationByCode(String orgCode) {
        // TODO: 替换为你的真实业务逻辑
        // Organization org = organizationService.selectByCode(orgCode);
        // if (org != null) {
        //     OrganizationDTO dto = new OrganizationDTO(org.getOrgCode(), org.getOrgName());
        //     dto.setParentOrgCode(org.getParentOrgCode());
        //     dto.setLevel(org.getLevel());
        //     dto.setOrgType(org.getOrgType());
        //     dto.setStatus(org.getStatus());
        //     dto.setLeaderAccountCode(org.getLeaderAccountCode());
        //     return dto;
        // }
        // return null;

        // 这里是示例代码，实际使用时请删除
        return new OrganizationDTO(orgCode, "真实部门_" + orgCode, "PARENT_" + orgCode);
    }

    @Override
    public List<OrganizationDTO> listAllOrganizations() {
        return Collections.singletonList(new OrganizationDTO("001", "真实部门_001", "PARENT_001"));
    }
}
