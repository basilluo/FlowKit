package com.basil.flow.service.impl.workflow;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.basil.flow.common.enums.WorkflowPushTaskStateEnum;
import com.basil.flow.mapper.workflow.EmsPushTaskMapper;
import com.basil.flow.model.po.EmsPushTaskPO;
import com.basil.flow.service.workflow.EmsPushTaskService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 审批推送任务表 服务实现类
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
@Service
public class EmsPushTaskServiceImpl extends ServiceImpl<EmsPushTaskMapper, EmsPushTaskPO> implements EmsPushTaskService {

    @Override
    public EmsPushTaskPO getByCode(String taskCode) {
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsPushTaskPO::getTaskCode, taskCode)
                .eq(EmsPushTaskPO::getIsDeleted, false);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<EmsPushTaskPO> getByWorkflowCode(String workflowCode, Integer taskStatus, String channel) {
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsPushTaskPO::getWorkflowInstanceCode, workflowCode)
                .eq(EmsPushTaskPO::getPushStatus, taskStatus)
                .eq(EmsPushTaskPO::getChannelCode, channel)
                .eq(EmsPushTaskPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsPushTaskPO> getByCodes(List<String> allTaskCodeList) {
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsPushTaskPO::getTaskCode, allTaskCodeList)
                .eq(EmsPushTaskPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsPushTaskPO> getPushFailList(String pushChannel) {
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsPushTaskPO::getPushStatus, WorkflowPushTaskStateEnum.PUSH_FAIL.getCode())
                .eq(EmsPushTaskPO::getChannelCode, pushChannel)
                .eq(EmsPushTaskPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsPushTaskPO> getBatchByWorkflowCodes(ArrayList<String> workflowInstanceCodes, String pushChannel) {
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(EmsPushTaskPO::getWorkflowInstanceCode, workflowInstanceCodes)
                .eq(EmsPushTaskPO::getChannelCode, pushChannel)
                .eq(EmsPushTaskPO::getIsDeleted, false);
        return this.list(queryWrapper);
    }

    @Override
    public List<EmsPushTaskPO> getByInstanceCodeAndUserCodeList(String workflowInstanceCode, List<String> userCodeList) {
        if (ObjectUtil.isEmpty(userCodeList) || StrUtil.isEmpty(workflowInstanceCode)) {
            return Collections.emptyList();
        }
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsPushTaskPO::getWorkflowInstanceCode, workflowInstanceCode)
                .in(EmsPushTaskPO::getReceiverAccountCode, userCodeList)
                .eq(EmsPushTaskPO::getIsDeleted, false)
                .orderByAsc(EmsPushTaskPO::getId);
        return this.list(queryWrapper);
    }

    @Override
    public EmsPushTaskPO getLastPushTask(String workflowInstanceCode, String accountCode) {
        QueryWrapper<EmsPushTaskPO> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(EmsPushTaskPO::getWorkflowInstanceCode, workflowInstanceCode)
                .eq(EmsPushTaskPO::getReceiverAccountCode, accountCode)
                .eq(EmsPushTaskPO::getIsDeleted, false)
                .orderByDesc(EmsPushTaskPO::getId);
        return this.getOne(queryWrapper);
    }
}
