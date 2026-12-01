package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowNotifyRecordPO;

import java.util.List;

/**
 * <p>
 * 审批抄送通知表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowNotifyRecordService extends IService<EmsWorkflowNotifyRecordPO> {

    IPage<EmsWorkflowNotifyRecordPO> getListByAccountCode(String associationCode, String accountCode, Integer pageNo, Integer pageSize);

    List<EmsWorkflowNotifyRecordPO> getByInstanceAndNotifyCode(String workflowInstanceCode, List<String> notifyCodeList);

    List<EmsWorkflowNotifyRecordPO> getByInstanceAndNodeCode(String workflowInstanceCode, String workflowNodeCode);

    List<EmsWorkflowNotifyRecordPO> getAccountNotifyListInInstance(String workflowInstanceCode, String accountCode);

    List<EmsWorkflowNotifyRecordPO> getByInstanceCode(String workflowInstanceCode);

    IPage<EmsWorkflowNotifyRecordPO> getListByAccountCodedDistinct(WorkflowApprovalListParamDTO paramDTO);
}
