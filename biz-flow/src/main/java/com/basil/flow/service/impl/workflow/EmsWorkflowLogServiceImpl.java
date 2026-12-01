package com.basil.flow.service.impl.workflow;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.common.util.AfterCommitExecutor;
import com.basil.flow.mapper.workflow.EmsWorkflowLogMapper;
import com.basil.flow.model.po.EmsWorkflowLogPO;
import com.basil.flow.service.workflow.EmsWorkflowLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 审批流程日志表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
@Slf4j
public class EmsWorkflowLogServiceImpl extends ServiceImpl<EmsWorkflowLogMapper, EmsWorkflowLogPO> implements EmsWorkflowLogService {
    private AfterCommitExecutor afterCommitExecutor;

    /**
     * 审批节点处理日志记录
     */
    public void log(String workflowInstanceCode, String nodeCode, String logText) {
        afterCommitExecutor.execute(() -> {
            log.info("审批节点处理日志记录：workflowInstanceCode={},nodeCode={},logText={}", workflowInstanceCode, nodeCode, logText);
            EmsWorkflowLogPO workflowLogPO = new EmsWorkflowLogPO();
            workflowLogPO.setWorkflowInstanceCode(workflowInstanceCode);
            workflowLogPO.setWorkflowNodeCode(nodeCode);
            workflowLogPO.setLogText(logText);
            save(workflowLogPO);
        });

    }
}
