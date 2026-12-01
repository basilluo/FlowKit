package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowDistributePO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 审批模版分配表 服务类
 * </p>
 *
 * @author
 * @since 2026-08-05
 */
public interface EmsWorkflowDistributeService extends IService<EmsWorkflowDistributePO> {

    EmsWorkflowDistributePO getByBusinessTypeAndOrgCode(String businessType, String companyCode);

    /**
     * 根据分配编码集合批量查询分配规则
     */
    List<EmsWorkflowDistributePO> listByDistributeCodes(Set<String> distributeCodes);

    /**
     * 根据流程编码查询分配规则
     */
    List<EmsWorkflowDistributePO> getByWorkflowCode(String workflowCode);

    /**
     * 根据业务类型查询分配规则
     */
    List<EmsWorkflowDistributePO> getByBusinessType(String businessType);

    /**
     * 根据流程编码软删除分配规则
     */
    void softDeleteByWorkflowCode(String workflowCode);

    /**
     * 分页查询分配规则
     */
    IPage<EmsWorkflowDistributePO> pageList(String workflowCode, String businessType,
                                            String organizationCode,
                                            int pageNo, int pageSize);


    List<EmsWorkflowDistributePO> getByWorkflowCodeList(Set<String> workflowCodes);
}
