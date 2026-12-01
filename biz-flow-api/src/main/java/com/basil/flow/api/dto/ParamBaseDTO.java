package com.basil.flow.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ParamBaseDTO {
    private String businessCode;
    private String businessType;
    private String workflowInstanceCode;
    private String submitterCode;
    private String bizOrganizationCode;
    private String businessSnapshot;
}
