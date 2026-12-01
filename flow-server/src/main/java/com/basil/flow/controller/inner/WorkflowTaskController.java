package com.basil.flow.controller.inner;

import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.dto.WorkflowApproveDTO;
import com.basil.flow.core.SerialWorkflowEngine;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeRecipientService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 工作流任务（审批事项）管理 — 供业务方通过 SDK（Feign）远程调用
 */
@Slf4j
@RestController
@RequestMapping("/flow/inner/task")
public class WorkflowTaskController extends BaseController {

    @Resource
    private SerialWorkflowEngine workflowEngine;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService nodeRecipientService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;

    /**
     * 审批通过
     */
    @PostMapping("/approve")
    public BaseResult<Void> approve(@RequestBody WorkflowApproveDTO approveDTO) {
        log.info("审批通过:{}", approveDTO);
        workflowEngine.approveWorkflow(
                approveDTO.getWorkflowInstanceCode(),
                approveDTO.getRecipientCode(),
                approveDTO.getApprovalUserCode(),
                approveDTO.getApprovalUserName(),
                approveDTO.getRemark()
        );
        return success();
    }

    /**
     * 审批驳回
     */
    @PostMapping("/reject")
    public BaseResult<Void> reject(@RequestBody WorkflowApproveDTO approveDTO) {
        log.info("审批驳回:{}", approveDTO);
        workflowEngine.rejectWorkflow(
                approveDTO.getWorkflowInstanceCode(),
                approveDTO.getRecipientCode(),
                approveDTO.getApprovalUserCode(),
                approveDTO.getApprovalUserName(),
                approveDTO.getRemark()
        );
        return success();
    }
}
