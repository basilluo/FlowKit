package com.basil.flow.service.impl.workflow;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.mapper.workflow.EmsWorkflowNodeRecipientMapper;
import com.basil.flow.model.po.EmsWorkflowNodeRecipientPO;
import com.basil.flow.service.workflow.EmsWorkflowNodeRecipientService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 审批流程节点接收者表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-04-27
 */
@Service
public class EmsWorkflowNodeRecipientServiceImpl extends ServiceImpl<EmsWorkflowNodeRecipientMapper, EmsWorkflowNodeRecipientPO> implements EmsWorkflowNodeRecipientService {

    @Override
    public List<EmsWorkflowNodeRecipientPO> getByWorkflowNodeList(List<String> nodeCodeList) {
        QueryWrapper<EmsWorkflowNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode, nodeCodeList)
                .eq(EmsWorkflowNodeRecipientPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public List<EmsWorkflowNodeRecipientPO> getByWorkflowNodeCode(String workflowNodeCode) {
        QueryWrapper<EmsWorkflowNodeRecipientPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowNodeRecipientPO::getIsDeleted, false);
        return list(queryWrapper);
    }

    @Override
    public void softDeleteByWorkflowNodeCodes(List<String> workflowNodeCodes) {
        if (ObjectUtil.isEmpty(workflowNodeCodes)) {
            return;
        }
        UpdateWrapper<EmsWorkflowNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(EmsWorkflowNodeRecipientPO::getIsDeleted, true)
                .in(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode, workflowNodeCodes)
                .eq(EmsWorkflowNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }

    @Override
    public void softDeleteByWorkflowNodeCode(String workflowNodeCode) {
        UpdateWrapper<EmsWorkflowNodeRecipientPO> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda().set(EmsWorkflowNodeRecipientPO::getIsDeleted, true)
                .eq(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode, workflowNodeCode)
                .eq(EmsWorkflowNodeRecipientPO::getIsDeleted, false);
        baseMapper.update(null, updateWrapper);
    }
}
