package com.basil.flow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.basil.flow.model.po.EventDefinitionPO;
import com.basil.flow.mapper.EventDefinitionMapper;
import com.basil.flow.service.EventDefinitionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 事件定义表 服务实现类
 *
 * @author luole
 */
@Service
public class EventDefinitionServiceImpl extends ServiceImpl<EventDefinitionMapper, EventDefinitionPO> implements EventDefinitionService {

    @Override
    public EventDefinitionPO getByEventCode(String eventCode) {
        return this.getOne(new LambdaQueryWrapper<EventDefinitionPO>()
                .eq(EventDefinitionPO::getEventCode, eventCode));
    }

    @Override
    public IPage<EventDefinitionPO> pageList(int pageNo, int pageSize, String eventCode, String eventName, String category, String status) {
        LambdaQueryWrapper<EventDefinitionPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(eventCode), EventDefinitionPO::getEventCode, eventCode)
                .like(StringUtils.isNotBlank(eventName), EventDefinitionPO::getEventName, eventName)
                .eq(StringUtils.isNotBlank(category), EventDefinitionPO::getCategory, category)
                .eq(StringUtils.isNotBlank(status), EventDefinitionPO::getStatus, status)
                .orderByDesc(EventDefinitionPO::getGmtCreate);
        return this.page(new Page<>(pageNo, pageSize), wrapper);
    }
}
