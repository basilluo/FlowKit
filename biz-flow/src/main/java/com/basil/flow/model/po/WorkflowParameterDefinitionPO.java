package com.basil.flow.model.po;
import com.baomidou.mybatisplus.annotation.TableName;
import com.basil.flow.common.base.model.BasePO;
import lombok.Data;

import java.io.Serializable;
/**
 * <p>
 * 工作流参数定义表
 * </p>
 *
 * @author 
 * @since 2026-11-18
 */
@Data
@TableName("t_workflow_parameter_definition")
public class WorkflowParameterDefinitionPO extends BasePO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 参数编码（唯一标识，如 MEETING_AMOUNT）
     */
    private String paramCode;

    /**
     * 参数名称（显示名，如 会议金额）
     */
    private String paramName;

    /**
     * 业务类型 BusinessTypeEnum
     */
    private String businessType;

    /**
     * 是否启用：1-启用, 0-禁用
     */
    private Boolean enabled;

}
