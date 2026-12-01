package com.basil.flow.mapper.workflow;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodeRecipientPO;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 审批流实例节点接收人处理表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowInstanceNodeRecipientMapper extends BaseMapper<EmsWorkflowInstanceNodeRecipientPO> {

    IPage<EmsWorkflowInstanceNodeRecipientPO> selectDoneListWithDistinct(IPage<EmsWorkflowInstanceNodeRecipientPO> page, @Param("condition") WorkflowApprovalListParamDTO paramDTO);

    Long countDoneListWithDistinct(@Param("condition") WorkflowApprovalListParamDTO paramDTO);

    IPage<EmsWorkflowInstanceNodeRecipientPO> getToDoListByAccountCode(IPage<EmsWorkflowInstanceNodeRecipientPO> page, @Param("condition") WorkflowApprovalListParamDTO paramDTO);
}
