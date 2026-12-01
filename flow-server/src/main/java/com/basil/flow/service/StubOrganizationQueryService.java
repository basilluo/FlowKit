package com.basil.flow.service;

import com.basil.flow.api.organization.OrganizationDTO;
import com.basil.flow.api.organization.OrganizationQueryService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OrganizationQueryService 测试桩实现
 * <p>
 * 在缺少业务方实现的本地开发环境中使用，返回虚构的组织机构数据。
 * 生产环境应由调用方（如 ems-server）提供真实实现。
 * </p>
 *
 * @author FlowEngine
 */
@Component
public class StubOrganizationQueryService implements OrganizationQueryService {

    @Override
    public List<OrganizationDTO> listOrganizationsByCodes(List<String> orgCodes) {
        if (orgCodes == null || orgCodes.isEmpty()) {
            return Collections.emptyList();
        }
        return orgCodes.stream()
                .map(code -> {
                    OrganizationDTO dto = new OrganizationDTO(code, "测试部门_" + code);
                    dto.setParentOrgCode("PARENT_" + code);
                    dto.setLevel(2);
                    dto.setOrgType("DEPARTMENT");
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public OrganizationDTO getOrganizationByCode(String orgCode) {
        OrganizationDTO dto = new OrganizationDTO(orgCode, "测试部门_" + orgCode);
        dto.setParentOrgCode("PARENT_" + orgCode);
        dto.setLevel(2);
        dto.setOrgType("DEPARTMENT");
        return dto;
    }
    @Override
    public List<OrganizationDTO> listAllOrganizations() {
        OrganizationDTO dto = new OrganizationDTO("001", "测试部门_001");
        dto.setParentOrgCode("PARENT_001");
        dto.setLevel(2);
        dto.setOrgType("DEPARTMENT");
        return Collections.singletonList(dto);
    }
}
