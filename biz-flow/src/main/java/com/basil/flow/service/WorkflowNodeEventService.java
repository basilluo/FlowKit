package com.basil.flow.service;

import com.basil.flow.model.po.WorkflowNodeEventPO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 节点事件绑定表 服务类
 *
 * @author luole
 */
public interface WorkflowNodeEventService extends IService<WorkflowNodeEventPO> {

    /**
     * 根据节点编码查询事件绑定列表
     */
    List<WorkflowNodeEventPO> getByNodeCode(String nodeCode);

    /**
     * 根据流程编码删除所有事件绑定
     */
    void deleteByWorkflowCode(String workflowCode);
}
