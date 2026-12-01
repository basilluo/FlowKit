package com.basil.flow.service.workflow;

import com.baomidou.mybatisplus.extension.service.IService;
import com.basil.flow.model.po.EmsPushTaskPO;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 审批推送任务表 服务类
 * </p>
 *
 * @author
 * @since 2026-05-08
 */
public interface EmsPushTaskService extends IService<EmsPushTaskPO> {

    EmsPushTaskPO getByCode(String taskCode);

    List<EmsPushTaskPO> getByWorkflowCode(String workflowCode, Integer taskStatus, String channel);

    List<EmsPushTaskPO> getByCodes(List<String> allTaskCodeList);

    List<EmsPushTaskPO> getPushFailList(String pushChannel);

    List<EmsPushTaskPO> getBatchByWorkflowCodes(ArrayList<String> newArrayList, String pushChannel);

    List<EmsPushTaskPO> getByInstanceCodeAndUserCodeList(String workflowInstanceCode, List<String> userCodeList);

    EmsPushTaskPO getLastPushTask(String workflowInstanceCode, String accountCode);
}
