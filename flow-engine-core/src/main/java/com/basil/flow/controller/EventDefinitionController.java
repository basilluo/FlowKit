package com.basil.flow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.basil.flow.api.dto.EventCategoryEnum;
import com.basil.flow.api.dto.EventDefinitionDTO;
import com.basil.flow.api.dto.EventDefinitionVO;
import com.basil.flow.api.param.FlowEventHandler;
import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.core.event.EventHandlerRegistry;
import com.basil.flow.model.po.EventDefinitionPO;
import com.basil.flow.service.EventDefinitionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 事件定义管理 Controller
 *
 * @author luole
 */
@Slf4j
@RestController
@RequestMapping("/flow/eventDefinition")
public class EventDefinitionController extends BaseController {

    @Resource
    private EventDefinitionService eventDefinitionService;

    /**
     * 分页查询事件定义列表
     */
    @PostMapping("/list")
    public BaseResult<PageModel<List<EventDefinitionVO>>> list(@RequestBody EventQueryDTO queryDTO) {
        IPage<EventDefinitionPO> page = eventDefinitionService.pageList(
                queryDTO.getPageNo(),
                queryDTO.getPageSize(),
                queryDTO.getEventCode(),
                queryDTO.getEventName(),
                queryDTO.getCategory(),
                queryDTO.getStatus()
        );

        List<EventDefinitionVO> voList = page.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        PageModel<List<EventDefinitionVO>> pageModel = PageModel.<List<EventDefinitionVO>>builder()
                .list(voList)
                .totalCount(page.getTotal())
                .build();
        return success(pageModel);
    }

    /**
     * 获取事件定义详情
     */
    @PostMapping("/detail")
    public BaseResult<EventDefinitionVO> detail(@RequestParam String eventCode) {
        EventDefinitionPO po = eventDefinitionService.getByEventCode(eventCode);
        if (po == null) {
            return BaseResult.fail("事件不存在");
        }
        return success(toVO(po));
    }

    /**
     * 新增事件定义
     */
    @PostMapping("/add")
    public BaseResult<String> add(@RequestBody EventDefinitionDTO dto) {
        applyCategoryDefaults(dto);

        // 检查事件编码是否已存在
        EventDefinitionPO exist = eventDefinitionService.getByEventCode(dto.getEventCode());
        if (exist != null) {
            return BaseResult.fail("事件编码已存在: " + dto.getEventCode());
        }

        EventDefinitionPO po = new EventDefinitionPO();
        BeanUtils.copyProperties(dto, po);
        po.setStatus("ENABLED");
        eventDefinitionService.save(po);

        log.info("新增事件定义: eventCode={}, eventName={}, category={}", dto.getEventCode(), dto.getEventName(), dto.getCategory());
        return success("新增成功");
    }

    /**
     * 编辑事件定义
     */
    @PostMapping("/edit")
    public BaseResult<String> edit(@RequestBody EventDefinitionDTO dto) {
        EventDefinitionPO po = eventDefinitionService.getByEventCode(dto.getEventCode());
        if (po == null) {
            return BaseResult.fail("事件不存在");
        }

        applyCategoryDefaults(dto);

        BeanUtils.copyProperties(dto, po);
        eventDefinitionService.updateById(po);

        log.info("编辑事件定义: eventCode={}, eventName={}, category={}", dto.getEventCode(), dto.getEventName(), dto.getCategory());
        return success("编辑成功");
    }

    /**
     * 删除事件定义
     */
    @PostMapping("/delete")
    public BaseResult<String> delete(@RequestParam String eventCode) {
        EventDefinitionPO po = eventDefinitionService.getByEventCode(eventCode);
        if (po == null) {
            return BaseResult.fail("事件不存在");
        }
        if (Boolean.TRUE.equals(po.getBuiltIn())) {
            return BaseResult.fail("内置事件不允许删除");
        }

        eventDefinitionService.removeById(po.getId());
        log.info("删除事件定义: eventCode={}", eventCode);
        return success("删除成功");
    }

    /**
     * 获取事件分类选项（含内置处理器的 Bean 名称和参数 Schema）
     * <p>
     * 合并了原来的 categoryOptions 和 registeredHandlers 两个接口。
     * 前端选择分类时可直接获取对应的 beanName 和 paramSchema。
     */
    @PostMapping("/categoryOptions")
    public BaseResult<List<CategoryOptionVO>> categoryOptions() {
        // 内置分类：从枚举中获取 handler 信息，从注册表获取 paramSchema
        Map<String, FlowEventHandler> handlerMap = EventHandlerRegistry.getAllHandlers().stream()
                .collect(Collectors.toMap(FlowEventHandler::getEventCode, h -> h, (a, b) -> a));

        List<CategoryOptionVO> options = new ArrayList<>();
        for (EventCategoryEnum e : EventCategoryEnum.values()) {
            CategoryOptionVO opt = new CategoryOptionVO();
            opt.setCode(e.getCode());
            opt.setDesc(e.getDesc());
            opt.setBuiltIn(e.isBuiltIn());

            if (e.isBuiltIn() && e.getHandlerEventCode() != null) {
                opt.setBeanName(e.getHandlerBeanName());
                FlowEventHandler handler = handlerMap.get(e.getHandlerEventCode());
                if (handler != null) {
                    opt.setParamSchema(handler.getParamSchema());
                }
            }
            options.add(opt);
        }
        return success(options);
    }

    private EventDefinitionVO toVO(EventDefinitionPO po) {
        EventDefinitionVO vo = new EventDefinitionVO();
        BeanUtils.copyProperties(po, vo);
        return vo;
    }

    /**
     * 根据分类自动设置 beanName / builtIn
     */
    private void applyCategoryDefaults(EventDefinitionDTO dto) {
        if (EventCategoryEnum.CUSTOM.getCode().equals(dto.getCategory())) {
            if (dto.getBeanName() == null || dto.getBeanName().trim().isEmpty()) {
                throw new IllegalArgumentException("自定义事件必须指定 Bean 名称");
            }
            dto.setBuiltIn(false);
        } else {
            EventCategoryEnum category = EventCategoryEnum.getByCode(dto.getCategory());
            if (category != null && category.isBuiltIn()) {
                dto.setBeanName(category.getHandlerBeanName());
            }
            dto.setBuiltIn(true);
        }
    }

    // ====== 内部类 ======

    /**
     * 事件查询参数
     */
    @lombok.Data
    public static class EventQueryDTO {
        private int pageNo = 1;
        private int pageSize = 10;
        private String eventCode;
        private String eventName;
        private String category;
        private String status;
    }

    /**
     * 分类选项 VO
     */
    @lombok.Data
    public static class CategoryOptionVO {
        private String code;
        private String desc;
        private boolean builtIn;
        private String beanName;
        private String paramSchema;
    }
}
