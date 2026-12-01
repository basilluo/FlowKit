package com.basil.flow.service.workflowParam;

import cn.hutool.json.JSONUtil;
import com.basil.flow.api.dto.ParamBaseDTO;
import com.basil.flow.api.param.BusinessWorkflowParamBase;
import com.basil.flow.common.enums.FieldType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 业务参数枚举
 * 定义业务单据上的信息值，这些参数需要从业务快照中获取
 * 实际可用的业务参数需要在 t_workflow_parameter_definition 表中配置并分配给对应的业务类型
 */
@Getter
@AllArgsConstructor
@Component
public class ActivityOwnerCode implements BusinessWorkflowParamBase {

    @Override
    public String getCode() {
        return "ownerCode";
    }

    @Override
    public String getName() {
        return "会议负责人编码";
    }

    @Override
    public String getFieldType() {
        return FieldType.STRING.getCode();
    }


    @Override
    public String getValue(ParamBaseDTO paramBase) {
        Map<String, Object> snapshot = JSONUtil.toBean(paramBase.getBusinessSnapshot(), Map.class);
        return (String) snapshot.get("ownerCode");
    }

}
