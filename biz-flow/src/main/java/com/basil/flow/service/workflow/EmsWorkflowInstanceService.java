package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;

import java.util.List;

/**
 * <p>
 * 审批流程实例表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowInstanceService extends IService<EmsWorkflowInstancePO> {

    EmsWorkflowInstancePO getByInstanceCode(String workflowInstanceCode);

    void endWorkflowInstance(String workflowInstanceCode, Integer status, String remark);

    List<EmsWorkflowInstancePO> getWorkflowInstanceCodeList(List<String> instanceCodes);

    EmsWorkflowInstancePO getByInstanceBusinessCode(String workflowInstanceCode);

    IPage<EmsWorkflowInstancePO> getListBySubmitUser(WorkflowApprovalListParamDTO paramDTO);

    /**
     * 根据审批业务编码和类型获取审批主表信息
     *
     * @param businessCodeList 业务编码
     * @param businessTypeList     业务类型
     * @return 审批流业务实例信息
     */
    List<EmsWorkflowInstancePO> getByBusinessCodeListAndType(List<String> businessTypeList, List<String> businessCodeList);


    List<EmsWorkflowInstancePO> listByBusinessCode(String businessCode);

    /**
     * 分页查询审批中的流程实例列表
     *
     * @param paramDTO 查询参数
     * @return 分页结果
     */
    IPage<EmsWorkflowInstancePO> getApprovingPageList(WorkflowApprovalListParamDTO paramDTO);

    List<EmsWorkflowInstancePO> getApprovingList(WorkflowApprovalListParamDTO paramDTO);
    List<EmsWorkflowInstancePO> getAllInstanceList(WorkflowApprovalListParamDTO paramDTO);

    /**
     * 统计指定模板的活跃实例数量（状态为已提交或审批中）
     */
    long countActiveByWorkflowCode(String workflowCode);
}
