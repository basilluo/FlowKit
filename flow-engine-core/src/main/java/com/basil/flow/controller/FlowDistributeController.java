package com.basil.flow.controller;

import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.manager.FlowTemplateDistributeAppManager;
import com.basil.flow.model.dataObject.workflow.WorkflowDistributeBatchSaveDO;
import com.basil.flow.model.dataObject.workflow.WorkflowDistributeQueryDO;
import com.basil.flow.model.vo.workflow.WorkflowDistributeListVO;
import com.basil.flow.common.permission.UserContext;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 审批流分配规则管理
 * <p>
 * 只暴露两个接口：
 * - /list 查询分配列表（在分配列表页展示）
 * - /batchSave 批量保存（在列表页编辑后一次性提交新增/修改/删除）
 *
 * @author luole
 */
@RestController
@RequestMapping("/flow/workflowDistribute")
public class FlowDistributeController extends BaseController {

    @Resource
    private FlowTemplateDistributeAppManager flowTemplateDistributeAppManager;

    /**
     * 审批流分配规则分页列表
     */
    @PostMapping("/list")
    public BaseResult<PageModel<List<WorkflowDistributeListVO>>> list(@Validated @RequestBody WorkflowDistributeQueryDO queryDO) {
        return success(flowTemplateDistributeAppManager.list(queryDO));
    }

    /**
     * 批量保存分配关系（新增/修改/删除一次性提交）
     */
    @PostMapping("/batchSave")
    public BaseResult<String> batchSave(@Validated @RequestBody WorkflowDistributeBatchSaveDO batchSaveDO) {
        return success(flowTemplateDistributeAppManager.batchSave(batchSaveDO, UserContext.getUser()));
    }
}
