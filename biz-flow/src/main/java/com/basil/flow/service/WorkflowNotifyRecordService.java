package com.basil.flow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.WorkflowNotifyRecordPO;

import java.util.List;

/**
 * <p>
 * 审批抄送通知表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface WorkflowNotifyRecordService extends IService<WorkflowNotifyRecordPO> {

    IPage<WorkflowNotifyRecordPO> getListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize);

    List<WorkflowNotifyRecordPO> getByInstanceAndNotifyCode(String workflowInstanceCode, List<String> notifyCodeList);

    List<WorkflowNotifyRecordPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode);

    List<WorkflowNotifyRecordPO> getAccountNotifyListInInstance(String workflowInstanceCode, String accountCode);

    List<WorkflowNotifyRecordPO> getByInstanceCode(String workflowInstanceCode);

    IPage<WorkflowNotifyRecordPO> getListByAccountCodedDistinct(WorkflowApprovalListParamDTO paramDTO);
}
