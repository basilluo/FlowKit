package com.basil.flow.service;

import com.basil.flow.model.po.WorkflowConditionItemPO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 工作流条件项表 服务类
 * </p>
 *
 * @author
 * @since 2026-11-18
 */
public interface WorkflowConditionItemService extends IService<WorkflowConditionItemPO> {

    /**
     * 获取条件组下的启用条件项
     *
     * @param groupCode 条件组编码
     * @return 条件项列表（按排序号排序）
     */
    List<WorkflowConditionItemPO> getEnabledItemsByGroupCode(String groupCode);

    /**
     * 获取条件组下的所有条件项
     *
     * @param groupCode 条件组编码
     * @return 条件项列表
     */
    List<WorkflowConditionItemPO> getItemsByGroupCode(String groupCode);

    /**
     * 根据编码获取条件项
     *
     * @param conditionItemCode 条件项编码
     * @return 条件项
     */
    WorkflowConditionItemPO getByItemCode(String conditionItemCode);
}
