package com.basil.flow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.WorkflowInstanceNodeRecipientPO;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 审批流实例节点接收人处理表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface WorkflowInstanceNodeRecipientMapper extends BaseMapper<WorkflowInstanceNodeRecipientPO> {

    IPage<WorkflowInstanceNodeRecipientPO> selectDoneListWithDistinct(IPage<WorkflowInstanceNodeRecipientPO> page, @Param("condition") WorkflowApprovalListParamDTO paramDTO);

    Long countDoneListWithDistinct(@Param("condition") WorkflowApprovalListParamDTO paramDTO);

    IPage<WorkflowInstanceNodeRecipientPO> getToDoListByAccountCode(IPage<WorkflowInstanceNodeRecipientPO> page, @Param("condition") WorkflowApprovalListParamDTO paramDTO);
}
