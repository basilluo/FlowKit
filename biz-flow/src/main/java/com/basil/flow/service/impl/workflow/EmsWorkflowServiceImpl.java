package com.basil.flow.service.impl.workflow;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowMapper;
import com.basil.flow.model.po.EmsWorkflowPO;
import com.basil.flow.service.workflow.EmsWorkflowService;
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
public class EmsWorkflowServiceImpl extends ServiceImpl<EmsWorkflowMapper, EmsWorkflowPO> implements EmsWorkflowService {


    @Override
    public List<EmsWorkflowPO> getWorkflowList(List<String> workflowCodes) {
        if (ObjectUtil.isEmpty(workflowCodes)) {
            return Collections.emptyList();
        }
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(EmsWorkflowPO::getWorkflowCode, workflowCodes)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public EmsWorkflowPO getByWorkflowCode(String workflowCode) {
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowPO::getWorkflowCode, workflowCode)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public EmsWorkflowPO getDefaultWorkflow() {
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowPO::getIsDefault, true)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public EmsWorkflowPO getByName(String workflowName) {
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowPO::getWorkflowName, workflowName)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public EmsWorkflowPO getByNameExcludingCode(String workflowName, String excludeCode) {
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowPO::getWorkflowName, workflowName)
                .ne(EmsWorkflowPO::getWorkflowCode, excludeCode)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public void clearDefaultWorkflow() {
        UpdateWrapper<EmsWorkflowPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(EmsWorkflowPO::getIsDefault, false)
                .eq(EmsWorkflowPO::getIsDefault, true)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public IPage<EmsWorkflowPO> pageList(String workflowName, Integer status, List<String> workflowCodes, Integer pageNo, Integer pageSize) {
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(EmsWorkflowPO::getIsDeleted, false)
                .like(StrUtil.isNotBlank(workflowName), EmsWorkflowPO::getWorkflowName, workflowName)
                .eq(status != null, EmsWorkflowPO::getStatus, status)
                .in(ObjectUtil.isNotEmpty(workflowCodes), EmsWorkflowPO::getWorkflowCode, workflowCodes)
                .orderByDesc(EmsWorkflowPO::getGmtCreate);
        return this.page(new Page<>(pageNo, pageSize), queryWrapper);
    }

    @Override
    public List<EmsWorkflowPO> getByWorkflowCodeList(List<String> updateWorkflowCodes) {
        QueryWrapper<EmsWorkflowPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().in(EmsWorkflowPO::getWorkflowCode, updateWorkflowCodes)
                .eq(EmsWorkflowPO::getIsDeleted, false);
        return baseMapper.selectList(queryWrapper);
    }
}
