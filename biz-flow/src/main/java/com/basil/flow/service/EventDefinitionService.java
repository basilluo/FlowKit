package com.basil.flow.service;

import com.basil.flow.model.po.EventDefinitionPO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 事件定义表 服务类
 *
 * @author luole
 */
public interface EventDefinitionService extends IService<EventDefinitionPO> {

    /**
     * 根据事件编码查询
     */
    EventDefinitionPO getByEventCode(String eventCode);

    /**
     * 分页查询事件定义
     */
    IPage<EventDefinitionPO> pageList(int pageNo, int pageSize, String eventCode, String eventName, String category, String status);
}
