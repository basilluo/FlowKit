package com.basil.flow.controller;

import cn.hutool.extra.spring.SpringUtil;
import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.param.BusinessWorkflowParamBase;
import com.basil.flow.common.enums.BusinessTypeEnum;
import com.basil.flow.common.enums.WorkflowFixedParamEnum;
import com.basil.flow.manager.FlowManagerAppManager;
import com.basil.flow.model.dataObject.workflow.*;
import com.basil.flow.model.dataObject.workflow.*;
import com.basil.flow.model.po.EmsWorkflowPO;
import com.basil.flow.model.vo.workflow.ConditionLeftValueOptionVO;
import com.basil.flow.model.vo.workflow.GraphWorkflowDetailVO;
import com.basil.flow.model.vo.workflow.WorkflowApprovalRuleListVO;
import com.basil.flow.model.vo.workflow.WorkflowSimpleVO;
import com.basil.flow.model.vo.workflow.WorkflowTemplateDetailVO;
import com.basil.flow.model.vo.workflow.WorkflowTemplateListVO;
import com.basil.flow.service.workflow.EmsWorkflowService;
import com.basil.flow.common.permission.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批流程模板管理
 *
 * @author luole
 */
@Slf4j
@RestController
@RequestMapping("/flow/workflowManager")
public class FlowManagerController extends BaseController {

    @Resource
    private FlowManagerAppManager flowManagerAppManager;
    @Resource
    private EmsWorkflowService workflowService;

    /**
     * 新增审批流程模板
     */
    @PostMapping("/add")
    public BaseResult<String> add(@Validated @RequestBody WorkflowTemplateAddDO addDO) {
        return success(flowManagerAppManager.add(addDO, UserContext.getUser()));
    }

    /**
     * 编辑审批流程模板
     */
    @PostMapping("/edit")
    public BaseResult<String> edit(@Validated @RequestBody WorkflowTemplateEditDO editDO) {
        flowManagerAppManager.edit(editDO, UserContext.getUser());
        return success("成功");
    }

    /**
     * 审批流程模板详情
     */
    @PostMapping("/detail")
    public BaseResult<WorkflowTemplateDetailVO> detail(@Validated @RequestBody WorkflowTemplateDetailDO detailDO) {
        return success(flowManagerAppManager.detail(detailDO));
    }

    /**
     * 审批流程模板分页列表
     */
    @PostMapping("/list")
    public BaseResult<PageModel<List<WorkflowTemplateListVO>>> list(@Validated @RequestBody WorkflowTemplateListDO listDO) {
        return success(flowManagerAppManager.list(listDO));
    }

    /**
     * 删除审批流程模板
     */
    @PostMapping("/delete")
    public BaseResult<String> delete(@Validated @RequestBody WorkflowTemplateDeleteDO deleteDO) {
        flowManagerAppManager.delete(deleteDO, UserContext.getUser());
        return success("成功");
    }

    /**
     * 启用/禁用审批流程模板
     */
    @PostMapping("/changeStatus")
    public BaseResult<String> changeStatus(@Validated @RequestBody WorkflowTemplateChangeStatusDO changeStatusDO) {
        flowManagerAppManager.changeStatus(changeStatusDO, UserContext.getUser());
        return success("成功");
    }

    /**
     * 复制审批流程模板
     */
    @PostMapping("/copy")
    public BaseResult<String> copy(@Validated @RequestBody WorkflowTemplateCopyDO copyDO) {
        String newWorkflowCode = flowManagerAppManager.copy(copyDO, UserContext.getUser());
        return success(newWorkflowCode);
    }

    /**
     * 审批流程简易下拉列表（仅 workflowCode / workflowName / status，未删除）
     */
    @PostMapping("/simpleList")
    public BaseResult<List<WorkflowSimpleVO>> simpleList() {
        List<EmsWorkflowPO> all = workflowService.list();
        List<WorkflowSimpleVO> voList = all.stream()
                .filter(po -> po.getIsDeleted() == null || !po.getIsDeleted())
                .sorted(Comparator.comparing(EmsWorkflowPO::getGmtCreate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(po -> new WorkflowSimpleVO()
                        .setWorkflowCode(po.getWorkflowCode())
                        .setWorkflowName(po.getWorkflowName())
                        .setStatus(po.getStatus()))
                .collect(Collectors.toList());
        return success(voList);
    }

    /**
     * 业务类型枚举下拉（来源于 BusinessTypeEnum）
     */
    @PostMapping("/businessTypeOptions")
    public BaseResult<List<Map<String, String>>> businessTypeOptions() {
        List<Map<String, String>> list = new java.util.ArrayList<>();
        for (BusinessTypeEnum e : BusinessTypeEnum.values()) {
            Map<String, String> m = new HashMap<>();
            m.put("value", e.getCode());
            m.put("label", e.getName());
            list.add(m);
        }
        return success(list);
    }

    /**
     * 审批规则列表
     *
     */
    @PostMapping("/workflowApprovalRuleList")
    public BaseResult<List<WorkflowApprovalRuleListVO>> workflowApprovalRuleList() {
        return success(flowManagerAppManager.workflowApprovalRuleList());
    }

    /**
     * 条件左值下拉选项（工作流固定参数 + 业务参数）
     */
    @PostMapping("/conditionLeftValueOptions")
    public BaseResult<List<ConditionLeftValueOptionVO>> conditionLeftValueOptions() {
        List<ConditionLeftValueOptionVO> options = new ArrayList<>();

        // 1. 添加工作流固定参数
        for (WorkflowFixedParamEnum fixedParam : WorkflowFixedParamEnum.values()) {
            ConditionLeftValueOptionVO option = new ConditionLeftValueOptionVO()
                    .setCode(fixedParam.getCode())
                    .setName(fixedParam.getName())
                    .setType("FIXED")
                    .setFieldType(fixedParam.getFieldType().getCode())
                    .setTypeLabel("固定参数");
            options.add(option);
        }

        // 2. 添加业务参数（从Spring容器获取所有BusinessWorkflowParamBase实现类）
        try {
            Map<String, BusinessWorkflowParamBase> paramBeans = SpringUtil.getBeansOfType(BusinessWorkflowParamBase.class);
            for (BusinessWorkflowParamBase param : paramBeans.values()) {
                ConditionLeftValueOptionVO option = new ConditionLeftValueOptionVO()
                        .setCode(param.getCode())
                        .setName(param.getName())
                        .setType("BUSINESS")
                        .setFieldType(param.getFieldType())
                        .setTypeLabel("业务参数");
                options.add(option);
            }
        } catch (Exception e) {
            log.warn("获取业务参数实现类失败", e);
        }

        return success(options);
    }

    // ==================== 图引擎流程接口 ====================

    /**
     * 图引擎-新增流程模板
     */
    @PostMapping("/graph/add")
    public BaseResult<String> graphAdd(@Validated @RequestBody GraphWorkflowTemplateAddDO addDO) {
        return success(flowManagerAppManager.graphAdd(addDO, UserContext.getUser()));
    }

    /**
     * 图引擎-编辑流程模板
     */
    @PostMapping("/graph/edit")
    public BaseResult<String> graphEdit(@Validated @RequestBody GraphWorkflowTemplateEditDO editDO) {
        flowManagerAppManager.graphEdit(editDO, UserContext.getUser());
        return success("成功");
    }

    /**
     * 图引擎-流程详情
     */
    @PostMapping("/graph/detail")
    public BaseResult<GraphWorkflowDetailVO> graphDetail(@RequestBody Map<String, String> params) {
        String workflowCode = params.get("workflowCode");
        return success(flowManagerAppManager.graphDetail(workflowCode));
    }
}
