package com.basil.flow.controller;

import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.dto.WorkflowApproveDTO;
import com.basil.flow.api.dto.WorkflowInstanceCreateDTO;
import com.basil.flow.core.SerialWorkflowEngine;
import com.basil.flow.manager.FlowCenterAppManager;
import com.basil.flow.model.dataObject.workflow.ReplaceApprovalUserDO;
import com.basil.flow.model.dataObject.workflow.WorkflowApprovalListDO;
import com.basil.flow.model.dataObject.workflow.WorkflowBusinessDO;
import com.basil.flow.model.vo.workflow.WorkflowBusinessDetailVO;
import com.basil.flow.model.vo.workflow.WorkflowInstanceVO;
import com.basil.flow.common.permission.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/flow/center")
@Slf4j
public class FlowCenterController extends BaseController {

    @Resource
    private FlowCenterAppManager flowCenterAppManager;
    @Resource
    private SerialWorkflowEngine workflowEngine;
    /**
     * 流程中心-查询所有的工作流实例
     *
     */
    @PostMapping("/getWorkflowInstanceList")
    public BaseResult<PageModel<List<WorkflowInstanceVO>>> getWorkflowInstanceList(@RequestBody @Validated WorkflowApprovalListDO workflowApprovalListDO) {
        return success(flowCenterAppManager.getWorkflowInstanceList(workflowApprovalListDO));
    }

    /**
     * 替换审批人
     *
     */
    @PostMapping("/replaceApprovalUser")
    public BaseResult<String> replaceApprovalUser(@RequestBody @Validated ReplaceApprovalUserDO param) {
        flowCenterAppManager.replaceApprovalUser(param, UserContext.getUser());
        return success("success");
    }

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

    /**
     * 创建工作流实例并启动
     *
     * @param createDTO 创建参数
     * @return 审批实例编码
     */
    @PostMapping("/create")
    public BaseResult<String> createInstance(@RequestBody WorkflowInstanceCreateDTO createDTO) {
        log.info("创建工作流实例:{}", createDTO);
        String instanceCode = flowCenterAppManager.createInstance(createDTO);
        log.info("创建工作流实例成功:instanceCode={}", instanceCode);
        return success(instanceCode);
    }

    /**
     * 审批详情
     */
    @PostMapping("/getBusinessDocWorkflowDetail")
    public BaseResult<WorkflowBusinessDetailVO> getBusinessDocWorkflowDetail(@RequestBody @Validated WorkflowBusinessDO workflowBusinessDO) {
        return success(flowCenterAppManager.getBusinessDocWorkflowDetail(workflowBusinessDO));
    }
}
