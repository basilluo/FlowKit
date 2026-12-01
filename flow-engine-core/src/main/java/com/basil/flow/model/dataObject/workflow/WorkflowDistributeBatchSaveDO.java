package com.basil.flow.model.dataObject.workflow;

import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * 审批流分配规则批量保存请求体
 * <p>
 * 前端在分配列表页编辑后，把当前流程下的"完整分配关系"一次提交。
 * 每条分配自带 workflowCode，后端按 (businessType, organizationCode) 业务键
 * 对比数据库已有数据，自动做新增/修改/软删除。
 *
 * @author luole
 */
@Data
public class WorkflowDistributeBatchSaveDO {

    /**
     * 新增
     */
    @Valid
    private List<WorkflowDistributeAddDO> addDistributeList;
    /**
     * 修改
     */
    @Valid
    private List<WorkflowDistributeUpdateDO> UpdateDistributeList;
    /**
     * 删除
     */
    private List<String> deleteDistributeList;
}
