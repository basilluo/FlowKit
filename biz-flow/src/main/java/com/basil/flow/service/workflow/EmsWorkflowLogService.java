package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsWorkflowLogPO;

/**
 * <p>
 * 审批流程日志表 服务类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
public interface EmsWorkflowLogService extends IService<EmsWorkflowLogPO> {
    /**
     * 审批节点处理日志记录
     */
    void log(String workflowInstanceCode, String nodeCode, String logText);
}
