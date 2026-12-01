package com.basil.flow.service;

import com.basil.flow.model.po.WorkflowParameterDefinitionPO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 工作流参数定义表 服务类
 * </p>
 *
 * @author
 * @since 2026-11-18
 */
public interface WorkflowParameterDefinitionService extends IService<WorkflowParameterDefinitionPO> {

    /**
     * 根据参数编码获取参数定义
     *
     * @param paramCode 参数编码
     * @return 参数定义
     */
    WorkflowParameterDefinitionPO getByParamCode(String paramCode);

    /**
     * 获取所有启用的参数定义
     *
     * @return 参数定义列表
     */
    List<WorkflowParameterDefinitionPO> getEnabledParameters();

    /**
     * 检查参数编码是否已存在
     *
     * @param paramCode 参数编码
     * @return 是否存在
     */
    boolean existsByParamCode(String paramCode);

    /**
     * 根据业务类型获取启用的参数定义
     *
     * @param businessType 业务类型
     * @return 参数定义列表
     */
    List<WorkflowParameterDefinitionPO> getEnabledByBusinessType(String businessType);

    /**
     * 根据业务类型获取所有可用的参数编码（用于条件左值选择）
     *
     * @param businessType 业务类型
     * @return 参数编码列表
     */
    List<String> getParamCodesByBusinessType(String businessType);
}
