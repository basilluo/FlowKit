package com.basil.flow.api.param;


import com.basil.flow.api.dto.ParamBaseDTO;

/**
 * 业务参数枚举
 * 定义业务单据上的信息值，这些参数需要从业务快照中获取
 * 实际可用的业务参数需要在 t_workflow_parameter_definition 表中配置并分配给对应的业务类型
 */
public interface BusinessWorkflowParamBase {
    String getCode();
    String getName();
    String getFieldType();
    String getValue(ParamBaseDTO paramBase);

}
