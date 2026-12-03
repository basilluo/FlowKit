package com.basil.flow.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.WorkflowNotifyRecordPO;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 审批抄送通知表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface WorkflowNotifyRecordMapper extends BaseMapper<WorkflowNotifyRecordPO> {

    IPage<WorkflowNotifyRecordPO> getListByAccountCodedDistinct(Page<WorkflowNotifyRecordPO> page, @Param("condition") WorkflowApprovalListParamDTO paramDTO);
}
