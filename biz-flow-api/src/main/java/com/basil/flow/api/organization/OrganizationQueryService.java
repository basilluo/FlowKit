package com.basil.flow.api.organization;

import java.util.List;

/**
 * 组织机构查询服务 — 由业务方（调用流程引擎的项目）实现此接口，注入到 Spring 容器中。
 * <p>
 * 流程引擎内部通过此接口查询组织机构信息，不再依赖具体的组织机构实现。
 * </p>
 * <p>
 * 【使用场景】
 * - 审批规则中根据组织机构查找审批人
 * - 多级审批时获取组织机构层级关系
 * - 部门负责人的自动识别
 * </p>
 *
 * @author FlowEngine
 */
public interface OrganizationQueryService {

    /**
     * 根据组织机构编码列表批量查询组织机构信息
     *
     * @param orgCodes 组织机构编码列表
     * @return 组织机构信息列表，返回空列表表示未查询到任何组织机构
     */
    List<OrganizationDTO> listOrganizationsByCodes(List<String> orgCodes);

    /**
     * 根据组织机构编码查询单个组织机构信息
     *
     * @param orgCode 组织机构编码
     * @return 组织机构信息，未找到时返回 null
     */
    OrganizationDTO getOrganizationByCode(String orgCode);
    /**
     * 获取所有机构信息
     *
     * @return 组织机构信息列表，返回空列表表示未查询到任何组织机构
     */
    List<OrganizationDTO> listAllOrganizations();
}
