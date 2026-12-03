package com.basil.flow.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.WorkflowMapper;
import com.basil.flow.model.po.WorkflowPO;
import com.basil.flow.service.WorkflowService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 审批流程定义表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class WorkflowServiceImpl extends ServiceImpl<WorkflowMapper, WorkflowPO> implements WorkflowService {


    @Override
    public List<WorkflowPO> getWorkflowList(List<String> workflowCodes) {
        if (ObjectUtil.isEmpty(workflowCodes)) {
            return Collections.emptyList();
        }
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(WorkflowPO::getWorkflowCode, workflowCodes)
                .eq(WorkflowPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public WorkflowPO getByWorkflowCode(String workflowCode) {
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowPO::getWorkflowCode, workflowCode)
                .eq(WorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public WorkflowPO getDefaultWorkflow() {
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowPO::getIsDefault, true)
                .eq(WorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public WorkflowPO getByName(String workflowName) {
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowPO::getWorkflowName, workflowName)
                .eq(WorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public WorkflowPO getByNameExcludingCode(String workflowName, String excludeCode) {
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowPO::getWorkflowName, workflowName)
                .ne(WorkflowPO::getWorkflowCode, excludeCode)
                .eq(WorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void clearDefaultWorkflow() {
        UpdateWrapper<WorkflowPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(WorkflowPO::getIsDefault, false)
                .eq(WorkflowPO::getIsDefault, true)
                .eq(WorkflowPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public IPage<WorkflowPO> pageList(String workflowName, Integer status, Integer pageNo, Integer pageSize) {
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(WorkflowPO::getIsDeleted, false)
                .like(StrUtil.isNotBlank(workflowName), WorkflowPO::getWorkflowName, workflowName)
                .eq(status != null, WorkflowPO::getStatus, status)
                .orderByDesc(WorkflowPO::getGmtCreate);
        return this.page(new Page<>(pageNo, pageSize), queryWrapper);
    }

    @Override
    public List<WorkflowPO> getByWorkflowCodeList(List<String> updateWorkflowCodes) {
        QueryWrapper<WorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(WorkflowPO::getWorkflowCode, updateWorkflowCodes)
                .eq(WorkflowPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }
}
