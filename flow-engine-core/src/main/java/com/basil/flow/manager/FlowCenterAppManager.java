package com.basil.flow.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.basil.flow.common.base.exception.AppException;
import com.basil.flow.common.base.exception.BusinessAssert;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.common.enums.*;
import com.basil.flow.common.util.AfterCommitExecutor;
import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import com.basil.flow.api.dto.WorkflowInstanceCreateDTO;
import com.basil.flow.model.po.*;
import com.basil.flow.service.workflow.*;
import com.basil.flow.common.enums.*;
import com.basil.flow.common.util.ListToPageUtil;
import com.basil.flow.core.GraphWorkflowEngine;
import com.basil.flow.core.SerialWorkflowEngine;
import com.basil.flow.core.WorkflowEngine;
import com.basil.flow.model.SimpleAccount;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.WorkflowSnapshotDTO;
import com.basil.flow.model.dataObject.workflow.ReplaceApprovalUserDO;
import com.basil.flow.model.dataObject.workflow.WorkflowApprovalListDO;
import com.basil.flow.model.dataObject.workflow.WorkflowBusinessDO;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.*;
import com.basil.flow.model.vo.workflow.WorkflowBusinessDetailVO;
import com.basil.flow.model.vo.workflow.WorkflowInstanceVO;
import com.basil.flow.model.vo.workflow.WorkflowRecordNodeApproveVO;
import com.basil.flow.model.vo.workflow.WorkflowRecordNodeVO;
import com.basil.flow.mq.producer.FlowEngineMqProducer;
import com.basil.flow.service.workflow.*;
import com.basil.flow.common.permission.User;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
public class FlowCenterAppManager {
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private EmsWorkflowInstanceNodeRecipientService instanceNodeRecipientService;
    @Resource
    private AfterCommitExecutor afterCommitExecutor;
    @Resource
    private FlowEngineMqProducer flowEngineMqProducer;
    @Resource
    private EmsWorkflowInstanceNodeHierarchyService instanceNodeHierarchyService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private EmsWorkflowService workflowService;
    @Resource
    private SerialWorkflowEngine serialWorkflowEngine;
    @Resource
    private GraphWorkflowEngine graphWorkflowEngine;
    @Resource
    private EmsWorkflowDistributeService workflowDistributeService;
    @Resource
    private EmsWorkflowNotifyRecordService instanceNotifyRecordService;

    /**
     * 流程中心-查询所有审批中的工作流
     */
    public PageModel getWorkflowInstanceList(WorkflowApprovalListDO workflowApprovalListDO) {
        log.info("WorkflowManagerAppManager-getWorkflowInstanceList：workflowApprovalListDO={}", workflowApprovalListDO);
        List<WorkflowInstanceVO> workflowInstanceVOS = new java.util.ArrayList<>();
        WorkflowApprovalListParamDTO paramDTO = BeanUtil.copyProperties(workflowApprovalListDO, WorkflowApprovalListParamDTO.class);
        paramDTO.setBusinessTypeList(BusinessTypeEnum.getByType(workflowApprovalListDO.getWorkflowType()));
        List<EmsWorkflowInstancePO> instancePOList = workflowInstanceService.getAllInstanceList(paramDTO);
        log.info("非超管账户，数据权限过滤,过滤前数据量={}", instancePOList.size());

        //获取当前账户的数据权限
        List<String> submitAccountList = instancePOList.stream().map(EmsWorkflowInstancePO::getSubmitUserCode).collect(Collectors.toList());
        submitAccountList = submitAccountList.stream().distinct().collect(Collectors.toList());
        AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
        List<AccountDTO> accountList = accountQueryService.listAccountsByCodes(submitAccountList);
        Map<String, String> accountNameMap = accountList.stream().collect(Collectors.toMap(AccountDTO::getAccountCode, AccountDTO::getEmployeeName));


        //查询审批中的流程实例列表

        //获取流程名称
        List<String> workflowCodes = instancePOList.stream().map(EmsWorkflowInstancePO::getWorkflowCode).collect(Collectors.toList());
        List<EmsWorkflowPO> workflowList = workflowService.getWorkflowList(workflowCodes);
        Map<String, String> workflowNameMap = workflowList.stream().collect(Collectors.toMap(EmsWorkflowPO::getWorkflowCode, EmsWorkflowPO::getWorkflowName));
        //获取当前处理人信息
        List<String> instanceCodes = instancePOList.stream().map(EmsWorkflowInstancePO::getWorkflowInstanceCode).collect(Collectors.toList());
        List<EmsWorkflowInstanceNodeRecipientPO> allRecipients = instanceNodeRecipientService.getByInstanceCodeList(instanceCodes);
        Map<String, List<SimpleAccount>> instanceApproverMap = allRecipients.stream()
                .filter(r -> WorkflowStatusEnum.APPROVING.getCode().equals(r.getStatus()))
                .collect(Collectors.groupingBy(
                        EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode,
                        Collectors.mapping(r -> {
                            SimpleAccount vo = new SimpleAccount();
                            vo.setAccountCode(r.getApprovalUserCode());
                            vo.setAccountName(r.getApprovalUserName());
                            return vo;
                        }, Collectors.toList())
                ));
        Map<String, String> instanceCurrentNodeMap = allRecipients.stream()
                .filter(r -> WorkflowStatusEnum.APPROVING.getCode().equals(r.getStatus()))
                .collect(Collectors.toMap(
                        EmsWorkflowInstanceNodeRecipientPO::getWorkflowInstanceCode,
                        EmsWorkflowInstanceNodeRecipientPO::getWorkflowNodeCode
                        , (v1, v2) -> v1));

        List<EmsWorkflowInstanceNodePO> instanceNodePOS = workflowInstanceNodeService.getApprovingByInstanceCodeList(instanceCodes);
        Map<String, EmsWorkflowInstanceNodePO> instanceNodeMap = instanceNodePOS.stream().collect(Collectors.toMap(EmsWorkflowInstanceNodePO::getWorkflowInstanceCode, v -> v));
        for (EmsWorkflowInstancePO instancePO : instancePOList) {
            WorkflowInstanceVO vo = new WorkflowInstanceVO();
            vo.setWorkflowInstanceCode(instancePO.getWorkflowInstanceCode());
            vo.setWorkflowInstanceNodeCode(instanceCurrentNodeMap.get(instancePO.getWorkflowInstanceCode()));
            vo.setWorkflowName(workflowNameMap.get(instancePO.getWorkflowCode()));
            vo.setWorkflowType(BusinessTypeEnum.getByCode(instancePO.getBusinessType()) != null ? BusinessTypeEnum.getByCode(instancePO.getBusinessType()).getType() : null);
            vo.setBusinessType(instancePO.getBusinessType());
            vo.setSubmitTime(instancePO.getBeginTime());
            vo.setSubmitUserName(accountNameMap.getOrDefault(instancePO.getSubmitUserCode(), instancePO.getSubmitUserCode()));
            vo.setSubmitUserCode(instancePO.getSubmitUserCode());
            vo.setWorkflowInstanceStatus(instancePO.getStatus());
            vo.setCurrentDealUser(instanceApproverMap.getOrDefault(instancePO.getWorkflowInstanceCode(), Collections.emptyList()));
            EmsWorkflowInstanceNodePO instanceNodePO = instanceNodeMap.get(instancePO.getWorkflowInstanceCode());
            if (instanceNodePO != null) {
                vo.setWaitTime(calculateWaitTime(instanceNodePO.getNodeArrivalTime()));
            }
            workflowInstanceVOS.add(vo);
        }
        //如果有当前处理人参数，则过滤
        if (ObjectUtil.isNotEmpty(workflowApprovalListDO.getCurrentApproveUserCode())) {
            workflowInstanceVOS = workflowInstanceVOS.stream().filter(instanceVO -> {
                List<String> dealUserCodeList = instanceVO.getCurrentDealUser().stream().map(SimpleAccount::getAccountCode).collect(Collectors.toList());
                return dealUserCodeList.contains(workflowApprovalListDO.getCurrentApproveUserCode());
            }).collect(Collectors.toList());
        }

        List<WorkflowInstanceVO> workflowInstanceVOPageList = ListToPageUtil.page(workflowInstanceVOS, workflowApprovalListDO.getPageNo(), workflowApprovalListDO.getPageSize());
        return PageModel.builder().list(workflowInstanceVOPageList).totalCount((long) workflowInstanceVOS.size()).build();
    }

    /**
     * 计算等待时间
     */
    private String calculateWaitTime(Date beginTime) {
        if (beginTime == null) {
            return "";
        }
        long diff = System.currentTimeMillis() - beginTime.getTime();
        if (diff < 0) {
            return "";
        }
        long days = diff / (1000 * 60 * 60 * 24);
        long hours = (diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
        long minutes = (diff % (1000 * 60 * 60)) / (1000 * 60);
        if (days > 0) {
            return days + "天" + hours + "小时" + minutes + "分";
        } else if (hours > 0) {
            return hours + "小时" + minutes + "分";
        } else {
            return minutes + "分";
        }
    }

    /**
     * 审批节点替换审批人
     * 替换过程中校验原审批人的审批状态，已处理的不能替换，只有待处理的才能替换
     */
    @Transactional(rollbackFor = Exception.class)
    public void replaceApprovalUser(ReplaceApprovalUserDO param, User user) {
        log.info("WorkflowManagerAppManager-replaceApprovalUser：param={}", param);
        //校验当前实例状态
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceCode(param.getWorkflowInstanceCode());
        BusinessAssert.isTrue(WorkflowStatusEnum.APPROVING.getCode().equals(instancePO.getStatus()),
                FlowErrorEnum.WORKFLOW_INSTANCE_STATUS_ERROR);
        //校验原审批人和新审批人不一致
        BusinessAssert.isTrue(!Objects.equals(param.getOldApproveUserCode(), param.getNewApproveUserCode()),
                FlowErrorEnum.RECIPIENT_REPLACE_NO_CHANGE_ERROR);
        //查询节点下所有审批人
        List<EmsWorkflowInstanceNodeRecipientPO> recipientList = instanceNodeRecipientService.getByInstanceAndNodeCode(
                param.getWorkflowInstanceCode(), param.getWorkflowInstanceNodeCode());
        //找到原审批人
        EmsWorkflowInstanceNodeRecipientPO recipient = recipientList.stream()
                .filter(r -> param.getOldApproveUserCode().equals(r.getApprovalUserCode()))
                .findFirst().orElse(null);
        BusinessAssert.notNull(recipient, FlowErrorEnum.WORKFLOW_INSTANCE_NODE_RECIPIENT_NOT_EXIST);
        //校验审批状态，已处理的不能替换
        BusinessAssert.isTrue(!WorkflowStatusEnum.isNodeDealt(recipient.getStatus()),
                FlowErrorEnum.WORKFLOW_INSTANCE_NODE_RECIPIENT_DEALT_ERROR);
        //获取新审批人信息

        AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
        List<AccountDTO> accountList = accountQueryService.listAccountsByCodes(Collections.singletonList(param.getNewApproveUserCode()));

        BusinessAssert.notEmpty(accountList, FlowErrorEnum.ACCOUNT_NOT_EXIST);
        String newApproveUserName = accountList.get(0).getEmployeeName();
        //更新审批人审批层次
        updateInstanceNodeHierarchy(param.getWorkflowInstanceCode(), recipient.getHierarchyCode(), param.getOldApproveUserCode(), param.getNewApproveUserCode(), user);
        //更新审批人审批事项
        log.info("WorkflowManagerAppManager-replaceApprovalUser：更新审批人审批事项");
        instanceNodeRecipientService.updateApprovalUser(
                recipient.getRecipientCode(), param.getWorkflowInstanceCode(),
                param.getNewApproveUserCode(), newApproveUserName);
        log.info("WorkflowManagerAppManager-replaceApprovalUser：更新审批人审批事项完成");
        afterCommitExecutor.execute(() -> {
            log.info("WorkflowManagerAppManager-replaceApprovalUser：推送oa消息");
            //推送原审批人oa已办消息
            flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), null, WorkflowSendOaEventTypeEnum.APPROVAL_DONE, param.getOldApproveUserCode());
            //推送新审批人oa待办消息
            flowEngineMqProducer.sendOaEvent(instancePO.getWorkflowCode(), instancePO.getWorkflowInstanceCode(), null, WorkflowSendOaEventTypeEnum.APPROVAL_TODO, param.getNewApproveUserCode());

        });
    }

    private void updateInstanceNodeHierarchy(String workflowInstanceCode, String hierarchyCode, String oldApproveUserCode, String newApproveUserCode, User user) {
        log.info("WorkflowManagerAppManager-updateInstanceNodeHierarchy：workflowInstanceCode={},hierarchyCode={},oldApproveUserCode={},newApproveUserCode={}", workflowInstanceCode, hierarchyCode, oldApproveUserCode, newApproveUserCode);
        EmsWorkflowInstanceNodeHierarchyPO hierarchyPo = instanceNodeHierarchyService.getByInstanceAndHierarchyCode(workflowInstanceCode, hierarchyCode);
        String approveUserCode = hierarchyPo.getApprovalUserCode();
        if (approveUserCode.contains(oldApproveUserCode)) {
            log.info("WorkflowManagerAppManager-updateInstanceNodeHierarchy：替换审批人审批层次");
            approveUserCode = approveUserCode.replace(oldApproveUserCode, newApproveUserCode);
            hierarchyPo.setApprovalUserCode(approveUserCode);
            hierarchyPo.setRemark("替换审批人");
            hierarchyPo.setGmtModified(new Date());
            hierarchyPo.setModifier(user.getUserCode());
            instanceNodeHierarchyService.updateById(hierarchyPo);
        }
    }

    public String createInstance(WorkflowInstanceCreateDTO createDTO) {
        log.info("WorkflowManagerAppManager-createInstance：createDTO={}", createDTO);
        // 1. 查找流程定义
        EmsWorkflowPO workflowPO;
        if (ObjectUtil.isNotEmpty(createDTO.getWorkflowCode())) {
            workflowPO = workflowService.getByWorkflowCode(createDTO.getWorkflowCode());
        } else {
            EmsWorkflowDistributePO workflowDistributePO = workflowDistributeService.getByBusinessTypeAndOrgCode(createDTO.getBusinessType(), createDTO.getCompanyCode());
            BusinessAssert.isTrue(workflowDistributePO != null, FlowErrorEnum.WORKFLOW_NOT_EXIST);
            workflowPO = workflowService.getByWorkflowCode(workflowDistributePO.getWorkflowCode());
        }
        if (workflowPO == null) {
            throw new AppException(FlowErrorEnum.WORKFLOW_NOT_EXIST);
        }
        WorkflowEngine workflowEngine = null;
        if(WorkflowEngineTypeEnum.SERIAL.getCode().equals(workflowPO.getEngineType())) {
            workflowEngine = serialWorkflowEngine;
        } else if(WorkflowEngineTypeEnum.GRAPH.getCode().equals(workflowPO.getEngineType())) {
            workflowEngine = graphWorkflowEngine;
        }
        // 2. 创建实例
        String instanceCode = workflowEngine.createWorkflowInstance(
                workflowPO,
                createDTO.getCompanyCode(),
                createDTO.getSubmitUserCode(),
                createDTO.getBusinessCode(),
                createDTO.getBusinessType(),
                createDTO.getBusinessSnapshot()
        );
        // 3. 启动流程
        workflowEngine.startWorkflow(instanceCode);
         return instanceCode;
    }


    public WorkflowBusinessDetailVO getBusinessDocWorkflowDetail(WorkflowBusinessDO workflowBusinessDO) {
        log.info("WorkflowManagerAppManager-getBusinessDocWorkflowDetail:workflowBusinessDO={}", workflowBusinessDO);
        WorkflowBusinessDetailVO workflowBusinessDetailVO = new WorkflowBusinessDetailVO();
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceBusinessCode(workflowBusinessDO.getWorkflowInstanceCode());
        BusinessAssert.notNull(instancePO, FlowErrorEnum.WORKFLOW_BUSINESS_DOC_NOT_EXIST);
        //获取流程中所有参与人员编码信息
        List<String> instanceUserCodeList = new ArrayList<>();
        List<EmsWorkflowInstanceNodeRecipientPO> recipientPoList = instanceNodeRecipientService.getByInstanceCode(workflowBusinessDO.getWorkflowInstanceCode());
        instanceUserCodeList.add(instancePO.getSubmitUserCode());
        if (ObjectUtil.isNotEmpty(recipientPoList)) {
            instanceUserCodeList.addAll(recipientPoList.stream().map(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode).collect(Collectors.toList()));
        }
        List<EmsWorkflowNotifyRecordPO> instanceNotifyRecordPOList = instanceNotifyRecordService.getByInstanceCode(workflowBusinessDO.getWorkflowInstanceCode());
        if (ObjectUtil.isNotEmpty(instanceNotifyRecordPOList)) {
            instanceUserCodeList.addAll(instanceNotifyRecordPOList.stream().map(EmsWorkflowNotifyRecordPO::getNotifyUserCode).collect(Collectors.toList()));
        }
//        //如果需要控制查看权限的，需要校验查看人是否在流程中
//        if (workflowBusinessDO.getNeedViewAuth()) {
//            //只有流程中的参与人员才能查看流程详情
//            BusinessAssert.isTrue(instanceUserCodeList.contains(user.getAccountCode()), EmsErrorEnum.ACCOUNT_NO_PERMISSION_IN_WORKFLOW_INSTANCE);
//        }
        workflowBusinessDetailVO.setWorkflowInstanceCode(instancePO.getWorkflowInstanceCode());
        workflowBusinessDetailVO.setWorkflowInstanceStatus(instancePO.getStatus());
        workflowBusinessDetailVO.setBusinessType(instancePO.getBusinessType());
        workflowBusinessDetailVO.setBusinessCode(instancePO.getBusinessCode());
        workflowBusinessDetailVO.setBusinessDocDetail(instancePO.getBusinessSnapshot());

        AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
        AccountDTO accountDTO = accountQueryService.getAccountsByCode(instancePO.getSubmitUserCode());
        if (ObjectUtil.isNotEmpty(accountDTO)) {
            workflowBusinessDetailVO.setSubmitUser(accountDTO.getEmployeeName());
        }
        workflowBusinessDetailVO.setSubmitEmployeeId(instancePO.getSubmitUserCode());
        workflowBusinessDetailVO.setSubmitTime(instancePO.getBeginTime());
        workflowBusinessDetailVO.setWorkflowInstanceDesc(instancePO.getDescription());
        workflowBusinessDetailVO.setWorkflowRecordNodeVOList(getDocWorkflowApproveList(instancePO.getWorkflowInstanceCode(), instancePO.getBusinessCode(), instancePO.getBusinessType()));
        return workflowBusinessDetailVO;
    }

    private List<WorkflowRecordNodeVO> getDocWorkflowApproveList(String workflowInstanceCode, String businessCode, String businessType) {
        log.info("WorkflowManagerAppManager-getDocWorkflowApproveList:workflowInstanceCode={}，businessCode={}，businessType={}", workflowInstanceCode, businessCode, businessType);
        //查询业务单据所有流程实例中的审批层次
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceBusinessCode(workflowInstanceCode);
        if (ObjectUtil.isEmpty(instancePO)) {
            return Collections.emptyList();
        }

        //查询实例审批节点
        List<EmsWorkflowInstanceNodePO> instanceNodePOS = workflowInstanceNodeService.getByInstanceCode(instancePO.getWorkflowInstanceCode());
        //查询节点审批人
        List<EmsWorkflowInstanceNodeHierarchyPO> instanceNodeHierarchyPOList = instanceNodeHierarchyService.getByInstanceCode(instancePO.getWorkflowInstanceCode());
        Map<String, List<EmsWorkflowInstanceNodeHierarchyPO>> nodeHierarchyPOMap = instanceNodeHierarchyPOList.stream().collect(Collectors.groupingBy(EmsWorkflowInstanceNodeHierarchyPO::getWorkflowNodeCode));
        //查询节点审批人审批状态
        List<EmsWorkflowInstanceNodeRecipientPO> instanceNodeRecipientPOList = instanceNodeRecipientService.getByInstanceCode(instancePO.getWorkflowInstanceCode());
        Map<String, List<EmsWorkflowInstanceNodeRecipientPO>> nodeRecipientPOMap = instanceNodeRecipientPOList.stream().collect(Collectors.groupingBy(EmsWorkflowInstanceNodeRecipientPO::getWorkflowNodeCode));
        //构建审批节点记录信息
        List<WorkflowRecordNodeVO> workflowRecordNodeVOList = new java.util.ArrayList<>();
        Map<String, String> nodeNameMap = getInstanceNodeNameMap(instancePO.getWorkflowSnapshot());
        for (EmsWorkflowInstanceNodePO instanceNodePO : instanceNodePOS) {
            if (WorkflowStatusEnum.INVALID.getCode().equals(instanceNodePO.getNodeStatus()) && !WorkflowNodeTypeEnum.END.getCode().equals(instanceNodePO.getNodeType())) {
                continue;
            }
            WorkflowRecordNodeVO workflowRecordNodeVO = new WorkflowRecordNodeVO();
            workflowRecordNodeVO.setWorkflowNodeName(nodeNameMap.get(instanceNodePO.getWorkflowNodeCode()));
            if (WorkflowNodeTypeEnum.END.getCode().equals(instanceNodePO.getNodeType()) && WorkflowStatusEnum.REJECTED.getCode().equals(instancePO.getStatus())) {
                //对于拒绝状态的实例，结束节点本来是没有执行的，但页面又需要显示一个结束节点，所以这里设置虚拟的结束节点
                workflowRecordNodeVO.setWorkflowNodeStatus(WorkflowStatusEnum.APPROVED.getCode());
                workflowRecordNodeVO.setNodeArriveTime(instancePO.getEndTime());
            } else {
                workflowRecordNodeVO.setWorkflowNodeStatus(instanceNodePO.getNodeStatus());
                workflowRecordNodeVO.setNodeArriveTime(instanceNodePO.getNodeArrivalTime());
            }
            workflowRecordNodeVO.setWorkflowInstanceCode(instancePO.getWorkflowInstanceCode());
            workflowRecordNodeVO.setWorkflowNodeCode(instanceNodePO.getWorkflowNodeCode());
            workflowRecordNodeVO.setNodeDealTime(instanceNodePO.getNodeDealTime());
            workflowRecordNodeVO.setApprovalMethod(instanceNodePO.getApprovalMethod());
            workflowRecordNodeVO.setWorkflowNodeType(instanceNodePO.getNodeType());
            workflowRecordNodeVO.setNodeApproveVOList(getNodeApproveVOList(instanceNodePO, nodeHierarchyPOMap.getOrDefault(instanceNodePO.getWorkflowNodeCode(), Collections.emptyList()), nodeRecipientPOMap.getOrDefault(instanceNodePO.getWorkflowNodeCode(), Collections.emptyList())));
            workflowRecordNodeVOList.add(workflowRecordNodeVO);
        }
        return workflowRecordNodeVOList;
    }

    private List<WorkflowRecordNodeApproveVO> getNodeApproveVOList(EmsWorkflowInstanceNodePO instanceNodePO, List<EmsWorkflowInstanceNodeHierarchyPO> nodeHierarchyPOList, List<EmsWorkflowInstanceNodeRecipientPO> nodeRecipientPOList) {
        log.info("WorkflowManagerAppManager-getNodeApproveVOList:instanceNodePO={},nodeHierarchyPOList={},nodeRecipientPOList={}", instanceNodePO, nodeHierarchyPOList, nodeRecipientPOList);
        List<WorkflowRecordNodeApproveVO> workflowRecordNodeApproveVOList = new ArrayList<>();
        Map<String, List<EmsWorkflowInstanceNodeRecipientPO>> nodeRecipientPOMap = nodeRecipientPOList.stream().collect(Collectors.groupingBy(EmsWorkflowInstanceNodeRecipientPO::getHierarchyCode));
        List<String> userCodeList = new java.util.ArrayList<>();
        for (EmsWorkflowInstanceNodeHierarchyPO nodeHierarchyPO : nodeHierarchyPOList) {
            if (StrUtil.isEmpty(nodeHierarchyPO.getApprovalUserCode())) {
                //如果审批层次表审批人为空，系统会自动审批通过，且审批人为”系统“
                EmsWorkflowInstanceNodeRecipientPO nodeHirRecipientPO = CollUtil.getFirst(nodeRecipientPOMap.getOrDefault(nodeHierarchyPO.getHierarchyCode(), Collections.emptyList()));
                WorkflowRecordNodeApproveVO workflowRecordNodeApproveVO = new WorkflowRecordNodeApproveVO();
                //找到审批层次对应的审批事项
                if (nodeHirRecipientPO != null) {
                    //如果审批事项为空，说明审批流程未运行到该节点的层次
                    workflowRecordNodeApproveVO.setWorkflowNodeApprovalUserCode(nodeHirRecipientPO.getApprovalUserCode());
                    workflowRecordNodeApproveVO.setWorkflowNodeApprovalUserName(nodeHirRecipientPO.getApprovalUserName());
                    workflowRecordNodeApproveVO.setStatus(nodeHirRecipientPO.getStatus());
                    workflowRecordNodeApproveVO.setArriveTime(nodeHirRecipientPO.getArriveTime());
                    workflowRecordNodeApproveVO.setWorkflowNodeApprovalTime(nodeHirRecipientPO.getApprovalTime());
                    workflowRecordNodeApproveVO.setWorkflowNodeApprovalRemark(nodeHirRecipientPO.getApprovalOpinion());
                    workflowRecordNodeApproveVOList.add(workflowRecordNodeApproveVO);
                }
                continue;
            }
            List<String> approvalUserCodeList = Arrays.asList(nodeHierarchyPO.getApprovalUserCode().split(","));
            userCodeList.addAll(approvalUserCodeList);
            List<EmsWorkflowInstanceNodeRecipientPO> nodeHirRecipientPOList = nodeRecipientPOMap.getOrDefault(nodeHierarchyPO.getHierarchyCode(), Collections.emptyList());
            Map<String, EmsWorkflowInstanceNodeRecipientPO> nodeHirRecipientPOMap = nodeHirRecipientPOList.stream().collect(Collectors.toMap(EmsWorkflowInstanceNodeRecipientPO::getApprovalUserCode, nodeHirRecipientPO -> nodeHirRecipientPO, (k1, k2) -> k1));
            for (String approvalUserCode : approvalUserCodeList) {
                WorkflowRecordNodeApproveVO workflowRecordNodeApproveVO = new WorkflowRecordNodeApproveVO();
                workflowRecordNodeApproveVO.setWorkflowNodeApprovalUserCode(approvalUserCode);
                EmsWorkflowInstanceNodeRecipientPO approveRecipientPO = nodeHirRecipientPOMap.get(approvalUserCode);
                if (approveRecipientPO != null) {
                    log.info("WorkflowManagerAppManager-getNodeApproveVOList-设置节点审批人:approveRecipientPO={}", approveRecipientPO);
                    //如果存在审批事项，就重新更新状态
                    workflowRecordNodeApproveVO.setStatus(approveRecipientPO.getStatus());
                    workflowRecordNodeApproveVO.setArriveTime(approveRecipientPO.getArriveTime());
                    workflowRecordNodeApproveVO.setApprovalMethod(approveRecipientPO.getApprovalMethod());
                    if (WorkflowStatusEnum.isNodeDealt(approveRecipientPO.getStatus())) {
                        workflowRecordNodeApproveVO.setWorkflowNodeApprovalTime(approveRecipientPO.getApprovalTime());
                        workflowRecordNodeApproveVO.setWorkflowNodeApprovalRemark(approveRecipientPO.getApprovalOpinion());
                    }
                }
                workflowRecordNodeApproveVOList.add(workflowRecordNodeApproveVO);
            }
        }
        if (ObjectUtil.isNotEmpty(userCodeList)) {
            userCodeList = userCodeList.stream().distinct().collect(Collectors.toList());

            AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
            List<AccountDTO> accountDTOList = accountQueryService.listAccountsByCodes(userCodeList);
            Map<String, String> accountNameMap = accountDTOList.stream().collect(Collectors.toMap(AccountDTO::getAccountCode, AccountDTO::getEmployeeName));
            workflowRecordNodeApproveVOList.forEach(workflowRecordNodeApproveVO -> {
                workflowRecordNodeApproveVO.setWorkflowNodeApprovalUserName(accountNameMap.get(workflowRecordNodeApproveVO.getWorkflowNodeApprovalUserCode()));
            });
        }
        return workflowRecordNodeApproveVOList;
    }

    private Map<String, String> getInstanceNodeNameMap(String workflowSnapshot) {
        WorkflowSnapshotDTO workflowSnapshotDTO = JSONObject.parseObject(workflowSnapshot, WorkflowSnapshotDTO.class);
        List<WorkflowNodeDTO> workflowNodeDTOS = workflowSnapshotDTO.getWorkflowNodeList();
        return workflowNodeDTOS.stream().collect(Collectors.toMap(WorkflowNodeDTO::getWorkflowNodeCode, WorkflowNodeDTO::getWorkflowNodeName));
    }
}
