package com.basil.flow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @Author ali
 * @Date 2025/6/17 15:15
 * @Version 1.0
 */

@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum WorkflowPageButtonEnum {

    ANNOTATION("annotation", "发起批注"),
    MODIFY_DATA("modifyData", "编辑数据"),
    TRANSFER("transfer", "转交"),
    CARBON_COPY("carbonCopy", "审批抄送"),
    REJECT("reject", "拒绝"),
    AGREE("agree", "同意"),
    SUBMITTER_CARBON_COPY("submitterCarbonCopy", "提交人抄送节点"),
    DEAL("deal", "处理"),


    ;

    private String code;

    private String desc;


}
