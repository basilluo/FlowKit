package com.basil.flow.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.basil.flow.common.base.exception.BusinessAssert;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.api.account.AccountDTO;
import com.basil.flow.api.account.AccountQueryService;
import com.basil.flow.common.constants.NumberConstants;
import com.basil.flow.common.constants.RedisKeyConstants;
import com.basil.flow.common.enums.FlowErrorEnum;
import com.basil.flow.common.enums.SequenceEnum;
import com.basil.flow.common.enums.WorkflowEngineTypeEnum;
import com.basil.flow.common.enums.WorkflowNodeTypeEnum;
import com.basil.flow.model.dataObject.workflow.*;
import com.basil.flow.model.po.*;
import com.basil.flow.model.vo.workflow.*;
import com.basil.flow.service.workflow.*;
import com.basil.flow.common.enums.*;
import com.basil.flow.core.approvalRule.ApprovalRuleRegistry;
import com.basil.flow.model.dataObject.workflow.*;
import com.basil.flow.model.po.*;
import com.basil.flow.model.vo.workflow.*;
import com.basil.flow.service.WorkflowConditionGroupService;
import com.basil.flow.service.WorkflowConditionItemService;
import com.basil.flow.service.WorkflowNodeBranchService;
import com.basil.flow.service.workflow.*;
import com.basil.flow.common.permission.User;
import com.basil.flow.common.redis.RedisDistributedLock;
import com.basil.flow.common.redis.SequenceGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批流程模板管理业务编排层
 *
 * @author luole
 */
@Component
@Slf4j
public class FlowManagerAppManager {

    @Resource
    private EmsWorkflowService workflowService;
    @Resource
    private EmsWorkflowNodeService workflowNodeService;
    @Resource
    private EmsWorkflowNodeRecipientService workflowNodeRecipientService;
    @Resource
    private EmsWorkflowDistributeService workflowDistributeService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private SequenceGenerator sequenceGenerator;
    @Resource
    private WorkflowConditionGroupService conditionGroupService;
    @Resource
    private WorkflowConditionItemService conditionItemService;
    @Resource
    private WorkflowNodeBranchService workflowNodeBranchService;
    @Resource
    private EmsWorkflowTransitionService workflowTransitionService;


    /**
     * 新增审批流程模板
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{user.userCode}",
            keepSeconds = "5", errorMsg = "正在创建审批流程，请稍后重试")
    public String add(WorkflowTemplateAddDO addDO, User user) {
        log.info("WorkflowManagerAppManager-add:addDO={},user={}", addDO, user);

        // 1. 校验流程名称唯一
        EmsWorkflowPO existByName = workflowService.getByName(addDO.getWorkflowName());
        BusinessAssert.isTrue(existByName == null, FlowErrorEnum.WORKFLOW_NAME_DUPLICATE);

        // 2. 若设为默认，自动取消其他默认流程
        if (Boolean.TRUE.equals(addDO.getIsDefault())) {
            workflowService.clearDefaultWorkflow();
        }

        // 3. 校验节点
        validateAddNodes(addDO.getNodeList());

        // 4. 校验分配规则
        validateDistributions(addDO.getDistributeList(), null);

        // 5. 生成流程编码
        String workflowCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CODE);

        // 6. 保存主表
        EmsWorkflowPO workflowPO = BeanUtil.copyProperties(addDO, EmsWorkflowPO.class);
        workflowPO.setWorkflowCode(workflowCode);
        workflowPO.setCreator(user.getUserCode());
        workflowService.save(workflowPO);

        // 7. 保存节点和接收者规则
        saveNodesAndRecipients(workflowCode, addDO.getNodeList());

        return workflowCode;
    }

    /**
     * 编辑审批流程模板（增量更新策略）
     * <p>
     * 对比前端参数与数据库已有数据，按差异做新增/修改/软删除，保留未变更数据的编码与审计信息。
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{editDO.workflowCode}",
            keepSeconds = "5", errorMsg = "正在编辑审批流程，请稍后重试")
    public void edit(WorkflowTemplateEditDO editDO, User user) {
        log.info("WorkflowManagerAppManager-edit:editDO={},user={}", editDO, user);

        // 1. 校验模板存在
        EmsWorkflowPO existWorkflow = workflowService.getByWorkflowCode(editDO.getWorkflowCode());
        BusinessAssert.notNull(existWorkflow, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        // 2. 校验名称唯一（排除自身）
        EmsWorkflowPO existByName = workflowService.getByNameExcludingCode(editDO.getWorkflowName(), editDO.getWorkflowCode());
        BusinessAssert.isTrue(existByName == null, FlowErrorEnum.WORKFLOW_NAME_DUPLICATE);

        // 3. 若设为默认，自动取消其他默认流程
        if (Boolean.TRUE.equals(editDO.getIsDefault())) {
            if (!Boolean.TRUE.equals(existWorkflow.getIsDefault())) {
                workflowService.clearDefaultWorkflow();
            }
        }

        // 4. 校验节点
        validateEditNodes(editDO.getNodeList());

        // 5. 更新主表（仅当字段有变化时才 set，避免无意义的 update）
        boolean mainChanged = false;
        if (!Objects.equals(existWorkflow.getWorkflowName(), editDO.getWorkflowName())) {
            existWorkflow.setWorkflowName(editDO.getWorkflowName());
            mainChanged = true;
        }
        if (!Objects.equals(existWorkflow.getIsDefault(), editDO.getIsDefault())) {
            existWorkflow.setIsDefault(editDO.getIsDefault());
            mainChanged = true;
        }
        if (!Objects.equals(existWorkflow.getStatus(), editDO.getStatus())) {
            existWorkflow.setStatus(editDO.getStatus());
            mainChanged = true;
        }
        if (!Objects.equals(existWorkflow.getDescription(), editDO.getDescription())) {
            existWorkflow.setDescription(editDO.getDescription());
            mainChanged = true;
        }
        if (mainChanged) {
                existWorkflow.setModifier(user.getUserCode());
            existWorkflow.setGmtModified(new Date());
            workflowService.updateById(existWorkflow);
        }

        // 6. 增量更新节点 + 接收者规则
        updateNodesIncrementally(editDO.getWorkflowCode(), editDO.getNodeList(), user);

        // 7. 增量更新分配规则（按业务键 businessType + organizationCode 对比）
        //updateDistributionsIncrementally(editDO.getWorkflowCode(), editDO.getDistributeList());
    }

    /**
     * 审批流程模板详情
     */
    public WorkflowTemplateDetailVO detail(WorkflowTemplateDetailDO detailDO) {
        log.info("WorkflowManagerAppManager-detail:detailDO={}", detailDO);

        // 1. 查询主表
        EmsWorkflowPO workflowPO = workflowService.getByWorkflowCode(detailDO.getWorkflowCode());
        BusinessAssert.notNull(workflowPO, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        WorkflowTemplateDetailVO detailVO = BeanUtil.copyProperties(workflowPO, WorkflowTemplateDetailVO.class);

        // 2. 查询节点（按序号排序）
        List<EmsWorkflowNodePO> nodePOList = workflowNodeService.getByWorkflowCode(detailDO.getWorkflowCode());
        nodePOList.sort(Comparator.comparingInt(EmsWorkflowNodePO::getSerialNum));

        if (ObjectUtil.isNotEmpty(nodePOList)) {
            // 3. 查询所有接收者规则
            List<String> nodeCodes = nodePOList.stream()
                    .map(EmsWorkflowNodePO::getWorkflowNodeCode)
                    .collect(Collectors.toList());
            List<EmsWorkflowNodeRecipientPO> recipientPOList = workflowNodeRecipientService.getByWorkflowNodeList(nodeCodes);
            // 3.1. 按接受者类型或者参数值描述
            List<String> accountCodes = recipientPOList.stream()
                    .filter(recipientPO -> Objects.equals(NumberConstants.ZERO, recipientPO.getParamType()))
                    .map(EmsWorkflowNodeRecipientPO::getParamValue)
                    .flatMap(val -> Arrays.stream(val.split(",")))
                    .map(String::trim)
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());
            AccountQueryService accountQueryService = SpringUtil.getBean(AccountQueryService.class);
            List<AccountDTO> accountList = accountQueryService.listAccountsByCodes(accountCodes);
            Map<String, String> accountNameMap = accountList.stream()
                    .collect(Collectors.toMap(AccountDTO::getAccountCode, AccountDTO::getEmployeeName));
            Map<String, List<EmsWorkflowNodeRecipientPO>> recipientMap = recipientPOList.stream()
                    .collect(Collectors.groupingBy(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode));

            // 3.2 查询所有条件组和条件项
            List<WorkflowConditionGroupPO> allConditionGroups = conditionGroupService.getTopGroupsByNodeCodeList(nodeCodes);
            Map<String, WorkflowConditionGroupPO> conditionGroupMap = allConditionGroups.stream()
                    .collect(Collectors.toMap(WorkflowConditionGroupPO::getNodeCode, v -> v, (v1, v2) -> v1));

            // 4. 组装节点 VO
            List<WorkflowNodeVO> nodeVOList = nodePOList.stream().map(nodePO -> {
                WorkflowNodeVO nodeVO = BeanUtil.copyProperties(nodePO, WorkflowNodeVO.class);
                List<EmsWorkflowNodeRecipientPO> nodeRecipients = recipientMap.getOrDefault(nodePO.getWorkflowNodeCode(), Collections.emptyList());
                List<WorkflowNodeRecipientVO> recipientVOList = nodeRecipients.stream()
                        .map(recipientPO -> {
                            WorkflowNodeRecipientVO recipientVO = BeanUtil.copyProperties(recipientPO, WorkflowNodeRecipientVO.class);
                            if (Objects.equals(NumberConstants.ZERO, recipientPO.getParamType())) {
                                List<WorkflowNodeRecipientParamVO> recipientParamVOS = Arrays.stream(recipientPO.getParamValue().split(","))
                                        .map(String::trim)
                                        .map(code -> {
                                            WorkflowNodeRecipientParamVO recipientParamVO = new WorkflowNodeRecipientParamVO();
                                            recipientParamVO.setParamValue(code);
                                            recipientParamVO.setParamValueDesc(accountNameMap.get(code));
                                            return recipientParamVO;
                                        })
                                        .collect(Collectors.toList());
                                recipientVO.setParamList(recipientParamVOS);
                            }
                            return recipientVO;
                        })
                        .collect(Collectors.toList());
                nodeVO.setRecipientList(recipientVOList);

                // 组装条件组 VO
                WorkflowConditionGroupPO nodeConditionGroup = conditionGroupMap.getOrDefault(nodePO.getWorkflowNodeCode(), null);
                if(nodeConditionGroup != null) {
                    nodeVO.setConditionGroup(buildConditionGroupVO(nodeConditionGroup));
                }

                return nodeVO;
            }).collect(Collectors.toList());
            detailVO.setNodeList(nodeVOList);
        } else {
            detailVO.setNodeList(Collections.emptyList());
        }

        // 5. 查询分配规则
        //List<EmsWorkflowDistributePO> distributePOList = workflowDistributeService.getByWorkflowCode(detailDO.getWorkflowCode());
        //detailVO.setDistributeList(BeanUtil.copyToList(distributePOList, WorkflowDistributeVO.class));

        return detailVO;
    }

    /**
     * 审批流程模板分页列表
     */
    public PageModel<List<WorkflowTemplateListVO>> list(WorkflowTemplateListDO listDO) {
        log.info("WorkflowManagerAppManager-list:listDO={}", listDO);

        // 如果有业务类型筛选，先查出对应的 workflowCode 列表
        List<String> filteredWorkflowCodes = null;
        if (StrUtil.isNotBlank(listDO.getBusinessType())) {
            List<EmsWorkflowDistributePO> distributes = workflowDistributeService.getByBusinessType(listDO.getBusinessType());
            if (ObjectUtil.isEmpty(distributes)) {
                return PageModel.<List<WorkflowTemplateListVO>>builder()
                        .list(Collections.emptyList())
                        .totalCount(0L)
                        .build();
            }
            filteredWorkflowCodes = distributes.stream()
                    .map(EmsWorkflowDistributePO::getWorkflowCode)
                    .distinct()
                    .collect(Collectors.toList());
        }

        // 分页查询
        IPage<EmsWorkflowPO> page = workflowService.pageList(
                listDO.getWorkflowName(),
                listDO.getStatus(),
                filteredWorkflowCodes,
                listDO.getPageNo(),
                listDO.getPageSize()
        );

        List<WorkflowTemplateListVO> voList = BeanUtil.copyToList(page.getRecords(), WorkflowTemplateListVO.class);

        return PageModel.<List<WorkflowTemplateListVO>>builder()
                .list(voList)
                .totalCount(page.getTotal())
                .build();
    }

    /**
     * 删除审批流程模板（软删除）
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{deleteDO.workflowCode}",
            keepSeconds = "5", errorMsg = "正在删除审批流程，请稍后重试")
    public void delete(WorkflowTemplateDeleteDO deleteDO, User user) {
        log.info("WorkflowManagerAppManager-delete:deleteDO={},user={}", deleteDO, user);

        String workflowCode = deleteDO.getWorkflowCode();

        // 1. 校验模板存在
        EmsWorkflowPO workflowPO = workflowService.getByWorkflowCode(workflowCode);
        BusinessAssert.notNull(workflowPO, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        // 2. 检查无活跃实例
        long activeCount = workflowInstanceService.countActiveByWorkflowCode(workflowCode);
        BusinessAssert.isTrue(activeCount == 0, FlowErrorEnum.WORKFLOW_HAS_RUNNING_INSTANCE);

        // 3. 获取所有节点
        List<EmsWorkflowNodePO> nodes = workflowNodeService.getByWorkflowCode(workflowCode);
        if (ObjectUtil.isNotEmpty(nodes)) {
            List<String> nodeCodes = nodes.stream()
                    .map(EmsWorkflowNodePO::getWorkflowNodeCode)
                    .collect(Collectors.toList());

            // 删除接收者规则
            workflowNodeRecipientService.softDeleteByWorkflowNodeCodes(nodeCodes);

            // 删除条件组及其条件项
            deleteConditionGroupsByNodeCodes(nodeCodes);

            // 删除分支
            workflowNodeBranchService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowNodeBranchPO>()
                    .in(WorkflowNodeBranchPO::getWorkflowNodeCode, nodeCodes));
        }

        // 删除连线
        workflowTransitionService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<EmsWorkflowTransitionPO>()
                .eq(EmsWorkflowTransitionPO::getWorkflowCode, workflowCode));

        // 4. 软删除节点
        workflowNodeService.softDeleteByWorkflowCode(workflowCode);

        // 5. 软删除分配规则
        workflowDistributeService.softDeleteByWorkflowCode(workflowCode);

        // 6. 软删除主表
        workflowPO.setIsDeleted(true);
        workflowPO.setModifier(user.getUserCode());
        workflowPO.setGmtModified(new Date());
        workflowService.updateById(workflowPO);
    }

    /**
     * 删除节点下的所有条件组及其条件项
     */
    private void deleteConditionGroupsByNodeCodes(List<String> nodeCodes) {
        if (ObjectUtil.isEmpty(nodeCodes)) {
            return;
        }

        // 查询节点下的所有条件组（包括节点级和分支级）
        List<WorkflowConditionGroupPO> groups = conditionGroupService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowConditionGroupPO>()
                        .in(WorkflowConditionGroupPO::getNodeCode, nodeCodes)
                        .or()
                        .in(WorkflowConditionGroupPO::getNodeCode,
                                nodeCodes.stream().map(code -> code + ":%").collect(Collectors.toList()))
        );

        // 也查询节点:分支 格式的条件组
        for (String nodeCode : nodeCodes) {
            List<WorkflowConditionGroupPO> branchGroups = conditionGroupService.list(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowConditionGroupPO>()
                            .likeRight(WorkflowConditionGroupPO::getNodeCode, nodeCode + ":")
            );
            groups.addAll(branchGroups);
        }

        // 去重
        groups = groups.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(WorkflowConditionGroupPO::getGroupCode))),
                        ArrayList::new
                ));

        // 递归删除条件组及其条件项
        for (WorkflowConditionGroupPO group : groups) {
            deleteConditionGroupRecursive(group.getGroupCode());
        }
    }

    /**
     * 启用/禁用审批流程模板
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{changeStatusDO.workflowCode}",
            keepSeconds = "5", errorMsg = "正在修改审批流程状态，请稍后重试")
    public void changeStatus(WorkflowTemplateChangeStatusDO changeStatusDO, User user) {
        log.info("WorkflowManagerAppManager-changeStatus:changeStatusDO={},user={}", changeStatusDO, user);

        // 1. 校验模板存在
        EmsWorkflowPO workflowPO = workflowService.getByWorkflowCode(changeStatusDO.getWorkflowCode());
        BusinessAssert.notNull(workflowPO, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        // 2. 无变化直接返回
        if (changeStatusDO.getStatus().equals(workflowPO.getStatus())) {
            return;
        }

        // 3. 禁用时检查无活跃实例
        if (changeStatusDO.getStatus() == 0) {
            long activeCount = workflowInstanceService.countActiveByWorkflowCode(changeStatusDO.getWorkflowCode());
            BusinessAssert.isTrue(activeCount == 0, FlowErrorEnum.WORKFLOW_HAS_RUNNING_INSTANCE);
        }

        // 4. 更新状态
        workflowPO.setStatus(changeStatusDO.getStatus());
        workflowPO.setModifier(user.getUserCode());
        workflowPO.setGmtModified(new Date());
        workflowService.updateById(workflowPO);
    }

    /**
     * 复制审批流程模板
     * <p>
     * 复制源流程的所有信息（主表、节点、接收者规则、分支、条件组、连线），生成全新的流程编码和节点编码。
     * 支持序列号引擎和图引擎两种类型的工作流。
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{user.userCode}",
            keepSeconds = "5", errorMsg = "正在复制审批流程，请稍后重试")
    public String copy(WorkflowTemplateCopyDO copyDO, User user) {
        log.info("WorkflowManagerAppManager-copy:copyDO={},user={}", copyDO, user);

        // 1. 校验源流程存在
        EmsWorkflowPO sourceWorkflow = workflowService.getByWorkflowCode(copyDO.getSourceWorkflowCode());
        BusinessAssert.notNull(sourceWorkflow, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        // 2. 校验新流程名称唯一
        EmsWorkflowPO existByName = workflowService.getByName(copyDO.getNewWorkflowName());
        BusinessAssert.isTrue(existByName == null, FlowErrorEnum.WORKFLOW_NAME_DUPLICATE);

        // 3. 生成新流程编码，复制主表
        String newWorkflowCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CODE);
        EmsWorkflowPO newWorkflow = new EmsWorkflowPO();
        newWorkflow.setWorkflowCode(newWorkflowCode);
        newWorkflow.setWorkflowName(copyDO.getNewWorkflowName());
        newWorkflow.setIsDefault(false);  // 复制的流程不设为默认
        newWorkflow.setStatus(0);  // 复制的流程默认禁用
        newWorkflow.setEngineType(sourceWorkflow.getEngineType()); // 复制的流程继承源流程的引擎类型
        newWorkflow.setEngineType(sourceWorkflow.getEngineType());
        newWorkflow.setDescription(sourceWorkflow.getDescription());
        newWorkflow.setCreator(user.getUserCode());
        workflowService.save(newWorkflow);

        // 4. 复制节点和接收者规则
        List<EmsWorkflowNodePO> sourceNodes = workflowNodeService.getByWorkflowCode(copyDO.getSourceWorkflowCode());
        List<String> sourceNodeCodes = sourceNodes.stream()
                .map(EmsWorkflowNodePO::getWorkflowNodeCode)
                .collect(Collectors.toList());
        List<EmsWorkflowNodeRecipientPO> sourceRecipients = workflowNodeRecipientService.getByWorkflowNodeList(sourceNodeCodes);
        Map<String, List<EmsWorkflowNodeRecipientPO>> sourceNodeRecipientMap = sourceRecipients.stream()
                .collect(Collectors.groupingBy(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode));
        List<EmsWorkflowNodeRecipientPO> addNodeRecipientList = new ArrayList<>();
        // 旧节点编码 -> 新节点编码映射（用于图引擎复制分支和连线）
        Map<String, String> oldToNewNodeCodeMap = new HashMap<>();

        if (ObjectUtil.isNotEmpty(sourceNodes)) {
            // 按序号排序
            sourceNodes.sort(Comparator.comparingInt(EmsWorkflowNodePO::getSerialNum));

            List<EmsWorkflowNodePO> newNodeList = new ArrayList<>();
            List<String> newNodeCodes = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_NODE_CODE, sourceNodes.size());
            for (int i = 0; i < sourceNodes.size(); i++) {
                EmsWorkflowNodePO sourceNode = sourceNodes.get(i);
                String newNodeCode = newNodeCodes.get(i);

                // 记录旧->新节点编码映射
                oldToNewNodeCodeMap.put(sourceNode.getWorkflowNodeCode(), newNodeCode);

                // 复制节点
                EmsWorkflowNodePO newNode = new EmsWorkflowNodePO();
                newNode.setWorkflowNodeCode(newNodeCode);
                newNode.setWorkflowCode(newWorkflowCode);
                newNode.setWorkflowNodeName(sourceNode.getWorkflowNodeName());
                newNode.setSerialNum(sourceNode.getSerialNum());
                newNode.setApprovalMethod(sourceNode.getApprovalMethod());
                newNode.setNodeType(sourceNode.getNodeType());
                newNode.setRecipientType(sourceNode.getRecipientType());
                newNode.setLayout(sourceNode.getLayout()); // 复制画布坐标（图引擎需要）
                newNode.setCreator(user.getUserCode());
                newNodeList.add(newNode);

                // 复制该节点的接收者规则
                List<EmsWorkflowNodeRecipientPO> nodeRecipientPoList = sourceNodeRecipientMap.get(sourceNode.getWorkflowNodeCode());
                if (ObjectUtil.isNotEmpty(nodeRecipientPoList)) {
                    List<String> newRecipientCodes = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_NODE_RECIPIENT_CODE, nodeRecipientPoList.size());
                    for (int j = 0; j < nodeRecipientPoList.size(); j++) {
                        EmsWorkflowNodeRecipientPO sourceRecipient = nodeRecipientPoList.get(j);
                        EmsWorkflowNodeRecipientPO newRecipient = new EmsWorkflowNodeRecipientPO();
                        newRecipient.setWorkflowNodeRecipientCode(newRecipientCodes.get(j));
                        newRecipient.setWorkflowNodeCode(newNodeCode);
                        newRecipient.setApprovalRuleType(sourceRecipient.getApprovalRuleType());
                        newRecipient.setParamType(sourceRecipient.getParamType());
                        newRecipient.setParamValue(sourceRecipient.getParamValue());
                        newRecipient.setCreator(user.getUserCode());
                        addNodeRecipientList.add(newRecipient);
                    }
                }
            }
            workflowNodeService.saveBatch(newNodeList);
            workflowNodeRecipientService.saveBatch(addNodeRecipientList);
        }

        // 5. 复制节点级条件组（序列号引擎和图引擎的节点都可能有条件组）
        if (ObjectUtil.isNotEmpty(oldToNewNodeCodeMap)) {
            // 构建源节点编码列表，用于查询源条件组
            List<String> sourceNodeCodesList = new ArrayList<>(oldToNewNodeCodeMap.keySet());
            List<WorkflowConditionGroupPO> sourceTopGroups = conditionGroupService.getTopGroupsByNodeCodeList(sourceNodeCodesList);

            if (ObjectUtil.isNotEmpty(sourceTopGroups)) {
                for (WorkflowConditionGroupPO sourceGroup : sourceTopGroups) {
                    String oldNodeCode = sourceGroup.getNodeCode();
                    String newNodeCode = oldToNewNodeCodeMap.get(oldNodeCode);
                    if (newNodeCode != null) {
                        String newGroupCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE);
                        copyConditionGroupRecursive(sourceGroup.getGroupCode(), newGroupCode, null,
                                newWorkflowCode, newNodeCode, user);
                    }
                }
            }
        }

        // 6. 图引擎：复制分支、条件组和连线
        if (WorkflowEngineTypeEnum.GRAPH.getCode().equals(sourceWorkflow.getEngineType())) {
            // 5a. 复制分支（LOGIC节点的分支）
            List<WorkflowNodeBranchPO> sourceBranches = workflowNodeBranchService.getByWorkflowCode(copyDO.getSourceWorkflowCode());
            Map<String, String> oldToNewBranchCodeMap = new HashMap<>();

            if (ObjectUtil.isNotEmpty(sourceBranches)) {
                List<WorkflowNodeBranchPO> newBranchList = new ArrayList<>();
                List<String> newBranchCodes = sequenceGenerator.getBatchIncreaseSeq(
                        SequenceEnum.WORKFLOW_BRANCH_NODE_RECIPIENT_CODE, sourceBranches.size());

                for (int i = 0; i < sourceBranches.size(); i++) {
                    WorkflowNodeBranchPO sourceBranch = sourceBranches.get(i);
                    String newBranchNodeCode = newBranchCodes.get(i);

                    // 记录旧->新分支编码映射
                    oldToNewBranchCodeMap.put(sourceBranch.getBranchNodeCode(), newBranchNodeCode);

                    WorkflowNodeBranchPO newBranch = new WorkflowNodeBranchPO();
                    newBranch.setWorkflowCode(newWorkflowCode);
                    newBranch.setWorkflowNodeCode(oldToNewNodeCodeMap.get(sourceBranch.getWorkflowNodeCode()));
                    newBranch.setBranchNodeCode(newBranchNodeCode);
                    newBranch.setBranchName(sourceBranch.getBranchName());
                    newBranch.setBranchType(sourceBranch.getBranchType());
                    newBranch.setSortOrder(sourceBranch.getSortOrder());
                    newBranch.setEnabled(sourceBranch.getEnabled());

                    // 转换目标节点编码
                    if (sourceBranch.getTargetNodeCode() != null) {
                        newBranch.setTargetNodeCode(oldToNewNodeCodeMap.get(sourceBranch.getTargetNodeCode()));
                    }

                    // 复制条件组（分支的条件组）
                    if (sourceBranch.getConditionGroupCode() != null) {
                        String newConditionGroupCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE);
                        newBranch.setConditionGroupCode(newConditionGroupCode);
                        copyConditionGroupRecursive(sourceBranch.getConditionGroupCode(), newConditionGroupCode,
                                null, newWorkflowCode, newBranchNodeCode, user);
                    }

                    newBranchList.add(newBranch);
                }
                workflowNodeBranchService.saveBatch(newBranchList);
            }

            // 5b. 复制连线（节点之间的连接）
            List<EmsWorkflowTransitionPO> sourceTransitions = workflowTransitionService.getByWorkflowCode(copyDO.getSourceWorkflowCode());
            if (ObjectUtil.isNotEmpty(sourceTransitions)) {
                List<EmsWorkflowTransitionPO> newTransitions = new ArrayList<>();
                for (EmsWorkflowTransitionPO sourceTransition : sourceTransitions) {
                    EmsWorkflowTransitionPO newTransition = new EmsWorkflowTransitionPO();
                    newTransition.setWorkflowCode(newWorkflowCode);
                    newTransition.setFromNodeCode(oldToNewNodeCodeMap.get(sourceTransition.getFromNodeCode()));
                    newTransition.setToNodeCode(oldToNewNodeCodeMap.get(sourceTransition.getToNodeCode()));

                    // 转换 transitionName（存储的是 sourceHandle/branchNodeCode）
                    String transitionName = sourceTransition.getTransitionName();
                    if (transitionName != null && !"default".equals(transitionName)) {
                        String mappedBranchCode = oldToNewBranchCodeMap.get(transitionName);
                        if (mappedBranchCode != null) {
                            transitionName = mappedBranchCode;
                        }
                    }
                    newTransition.setTransitionName(transitionName);
                    newTransition.setPriority(sourceTransition.getPriority());
                    newTransition.setCreator(user.getUserCode());
                    newTransitions.add(newTransition);
                }
                workflowTransitionService.saveBatch(newTransitions);
            }
        }

        return newWorkflowCode;
    }

    /**
     * 递归复制条件组树（条件组 + 条件项）
     *
     * @param oldGroupCode       源条件组编码
     * @param newGroupCode       新条件组编码（已预生成）
     * @param newParentGroupCode 新父条件组编码（顶层为null）
     * @param newWorkflowCode    新流程编码
     * @param newNodeCode        新节点编码（或分支编码）
     * @param user               操作人
     */
    private void copyConditionGroupRecursive(String oldGroupCode, String newGroupCode, String newParentGroupCode,
                                              String newWorkflowCode, String newNodeCode, User user) {
        WorkflowConditionGroupPO sourceGroup = conditionGroupService.getByGroupCode(oldGroupCode);
        if (sourceGroup == null) {
            return;
        }

        // 复制当前条件组
        WorkflowConditionGroupPO newGroup = new WorkflowConditionGroupPO();
        newGroup.setGroupCode(newGroupCode);
        newGroup.setWorkflowCode(newWorkflowCode);
        newGroup.setNodeCode(newNodeCode);
        newGroup.setParentGroupCode(newParentGroupCode);
        newGroup.setLogicType(sourceGroup.getLogicType());
        newGroup.setGroupName(sourceGroup.getGroupName());
        newGroup.setDescription(sourceGroup.getDescription());
        newGroup.setIsImplicit(sourceGroup.getIsImplicit());
        newGroup.setSortOrder(sourceGroup.getSortOrder());
        newGroup.setEnabled(sourceGroup.getEnabled());
        newGroup.setTransitionId(sourceGroup.getTransitionId());
        newGroup.setCreator(user.getUserCode());
        conditionGroupService.save(newGroup);

        // 复制条件项
        List<WorkflowConditionItemPO> sourceItems = conditionItemService.getItemsByGroupCode(oldGroupCode);
        if (ObjectUtil.isNotEmpty(sourceItems)) {
            for (WorkflowConditionItemPO sourceItem : sourceItems) {
                WorkflowConditionItemPO newItem = new WorkflowConditionItemPO();
                newItem.setGroupCode(newGroupCode);
                newItem.setLeftValueType(sourceItem.getLeftValueType());
                newItem.setLeftConstantCode(sourceItem.getLeftConstantCode());
                newItem.setLeftParameterCode(sourceItem.getLeftParameterCode());
                newItem.setOperatorCode(sourceItem.getOperatorCode());
                newItem.setRightValueType(sourceItem.getRightValueType());
                newItem.setRightLiteralValue(sourceItem.getRightLiteralValue());
                newItem.setDescription(sourceItem.getDescription());
                newItem.setSortOrder(sourceItem.getSortOrder());
                newItem.setEnabled(sourceItem.getEnabled());
                newItem.setCreator(user.getUserCode());
                conditionItemService.save(newItem);
            }
        }

        // 递归复制子条件组
        List<WorkflowConditionGroupPO> childGroups = conditionGroupService.getChildGroupsByParentCode(oldGroupCode);
        if (ObjectUtil.isNotEmpty(childGroups)) {
            for (WorkflowConditionGroupPO childGroup : childGroups) {
                String newChildGroupCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE);
                copyConditionGroupRecursive(childGroup.getGroupCode(), newChildGroupCode, newGroupCode,
                        newWorkflowCode, newNodeCode, user);
            }
        }
    }

    // ===================== 私有方法：增量更新 =====================

    /**
     * 增量更新节点及其接收者规则
     * <p>
     * 根据 workflowNodeCode 识别"同一条记录"：
     * - 新列表中有、DB 中无 → 新增
     * - 两边都有 → 更新节点字段 + 增量更新其接收者规则
     * - DB 中有、新列表中无 → 软删除节点及其接收者
     */
    private void updateNodesIncrementally(String workflowCode,
                                          List<WorkflowNodeEditDO> newNodeList,
                                          User user) {
        List<EmsWorkflowNodePO> oldNodeList = workflowNodeService.getByWorkflowCode(workflowCode);
        Map<String, EmsWorkflowNodePO> oldNodeMap = oldNodeList.stream()
                .collect(Collectors.toMap(EmsWorkflowNodePO::getWorkflowNodeCode, n -> n));

        // 新列表中涉及到的 nodeCode（用于识别"要删除的"）
        Set<String> newNodeCodes = newNodeList.stream()
                .map(WorkflowNodeEditDO::getWorkflowNodeCode)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toSet());

        // 新增 / 更新
        List<EmsWorkflowNodePO> addNodeList = new ArrayList<>();
        List<EmsWorkflowNodePO> updateNodeList = new ArrayList<>();
        List<EmsWorkflowNodeRecipientPO> addRecipientList = new ArrayList<>();
        List<EmsWorkflowNodeRecipientPO> updateRecipientList = new ArrayList<>();
        for (WorkflowNodeEditDO editNode : newNodeList) {
            if (StrUtil.isBlank(editNode.getWorkflowNodeCode())
                    || !oldNodeMap.containsKey(editNode.getWorkflowNodeCode())) {
                // —— 新增节点
                String newNodeCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_NODE_CODE);
                EmsWorkflowNodePO nodePO = BeanUtil.copyProperties(editNode, EmsWorkflowNodePO.class);
                nodePO.setWorkflowCode(workflowCode);
                nodePO.setWorkflowNodeCode(newNodeCode);
                nodePO.setCreator(user.getUserCode());
                addNodeList.add(nodePO);

                // 新增接收者规则
                if (ObjectUtil.isNotEmpty(editNode.getRecipientList())) {
                    for (WorkflowNodeRecipientEditDO r : editNode.getRecipientList()) {
                        EmsWorkflowNodeRecipientPO rPO = new EmsWorkflowNodeRecipientPO();
                        rPO.setWorkflowNodeRecipientCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_NODE_RECIPIENT_CODE));
                        rPO.setWorkflowNodeCode(newNodeCode);
                        rPO.setApprovalRuleType(r.getApprovalRuleType());
                        rPO.setParamType(r.getParamType());
                        // 将 paramValueList 转换为逗号分隔的字符串
                        if (ObjectUtil.isNotEmpty(r.getParamValueList())) {
                            rPO.setParamValue(String.join(",", r.getParamValueList()));
                        }
                        rPO.setCreator(user.getUserCode());
                        addRecipientList.add(rPO);
                    }
                }

                // 新增条件组
                if (editNode.getConditionGroup() != null) {
                    saveConditionGroupFromEdit(workflowCode, newNodeCode, editNode.getConditionGroup());
                }
            } else {
                // —— 更新节点（仅当字段有变化）
                EmsWorkflowNodePO oldNode = oldNodeMap.get(editNode.getWorkflowNodeCode());
                boolean nodeChanged = !Objects.equals(oldNode.getWorkflowNodeName(), editNode.getWorkflowNodeName())
                        || !Objects.equals(oldNode.getSerialNum(), editNode.getSerialNum())
                        || !Objects.equals(oldNode.getApprovalMethod(), editNode.getApprovalMethod())
                        || !Objects.equals(oldNode.getNodeType(), editNode.getNodeType())
                        || !Objects.equals(oldNode.getRecipientType(), editNode.getRecipientType());
                if (nodeChanged) {
                    oldNode.setWorkflowNodeName(editNode.getWorkflowNodeName());
                    oldNode.setSerialNum(editNode.getSerialNum());
                    oldNode.setApprovalMethod(editNode.getApprovalMethod());
                    oldNode.setNodeType(editNode.getNodeType());
                    oldNode.setRecipientType(editNode.getRecipientType());
                        oldNode.setModifier(user.getUserCode());
                    oldNode.setGmtModified(new Date());
                    updateNodeList.add(oldNode);
                }

                // 增量更新该节点的接收者规则
                updateRecipientIncrementally(oldNode.getWorkflowNodeCode(), editNode.getRecipientList(), user);

                // 更新条件组（简化处理：删除旧条件组，重新保存新条件组）
                updateConditionGroupIncrementally(workflowCode, oldNode.getWorkflowNodeCode(), editNode.getConditionGroup());
            }
        }
        if (ObjectUtil.isNotEmpty(addNodeList)) {
            workflowNodeService.saveBatch(addNodeList);
        }
        if (ObjectUtil.isNotEmpty(updateNodeList)) {
            workflowNodeService.updateBatchById(updateNodeList);
        }
        if (ObjectUtil.isNotEmpty(addRecipientList)) {
            workflowNodeRecipientService.saveBatch(addRecipientList);
        }
        if (ObjectUtil.isNotEmpty(updateRecipientList)) {
            workflowNodeRecipientService.updateBatchById(updateRecipientList);
        }

        // 删除：DB 中存在但新列表中不存在的节点
        for (EmsWorkflowNodePO oldNode : oldNodeList) {
            if (!newNodeCodes.contains(oldNode.getWorkflowNodeCode())) {
                workflowNodeRecipientService.softDeleteByWorkflowNodeCode(oldNode.getWorkflowNodeCode());
                // 删除条件组
                deleteConditionGroupsByNodeCode(oldNode.getWorkflowNodeCode());
                workflowNodeService.softDeleteByWorkflowNodeCode(oldNode.getWorkflowNodeCode());
            }
        }
    }

    /**
     * 增量更新某节点下的接收者规则
     * <p>
     * 根据 workflowNodeRecipientCode 识别"同一条记录"：
     * - workflowNodeRecipientCode 为空 → 新增
     * - workflowNodeRecipientCode 有值且数据库存在 → 更新（仅当内容变化）
     * - 数据库中存在但新列表中不包含的 workflowNodeRecipientCode → 软删除
     */
    private void updateRecipientIncrementally(String workflowNodeCode,
                                              List<WorkflowNodeRecipientEditDO> newRecipientList,
                                              User user) {
        // 1. 查询该节点下所有未删除的接收者规则
        List<EmsWorkflowNodeRecipientPO> oldRecipientList =
                workflowNodeRecipientService.getByWorkflowNodeCode(workflowNodeCode);

        // 2. 按 workflowNodeRecipientCode 建立映射
        Map<String, EmsWorkflowNodeRecipientPO> oldMap = oldRecipientList.stream()
                .filter(r -> StrUtil.isNotBlank(r.getWorkflowNodeRecipientCode()))
                .collect(Collectors.toMap(EmsWorkflowNodeRecipientPO::getWorkflowNodeRecipientCode, r -> r));

        // 3. 收集新列表中存在的 workflowNodeRecipientCode（用于判断删除）
        Set<String> newCodes = new HashSet<>();

        List<EmsWorkflowNodeRecipientPO> addRecipientList = new ArrayList<>();
        List<EmsWorkflowNodeRecipientPO> updateRecipientList = new ArrayList<>();

        // 4. 遍历新列表，判断新增或更新
        if (ObjectUtil.isNotEmpty(newRecipientList)) {
            for (WorkflowNodeRecipientEditDO editR : newRecipientList) {
                // 将 paramValueList 转换为逗号分隔的字符串
                String paramValueStr = ObjectUtil.isNotEmpty(editR.getParamValueList())
                        ? String.join(",", editR.getParamValueList()) : "";

                if (StrUtil.isNotBlank(editR.getWorkflowNodeRecipientCode())
                        && oldMap.containsKey(editR.getWorkflowNodeRecipientCode())) {
                    // 更新：workflowNodeRecipientCode 有值且数据库存在
                    newCodes.add(editR.getWorkflowNodeRecipientCode());
                    EmsWorkflowNodeRecipientPO oldR = oldMap.get(editR.getWorkflowNodeRecipientCode());

                    // 判断内容是否有变化
                    boolean contentChanged = !Objects.equals(oldR.getApprovalRuleType(), editR.getApprovalRuleType())
                            || !Objects.equals(oldR.getParamType(), editR.getParamType())
                            || !Objects.equals(oldR.getParamValue(), paramValueStr);

                    if (contentChanged) {
                        oldR.setApprovalRuleType(editR.getApprovalRuleType());
                        oldR.setParamType(editR.getParamType());
                        oldR.setParamValue(paramValueStr);
                        oldR.setModifier(user.getUserCode());
                        oldR.setGmtModified(new Date());
                        updateRecipientList.add(oldR);
                    }
                } else {
                    // 新增：workflowNodeRecipientCode 为空或数据库中不存在
                    EmsWorkflowNodeRecipientPO rPO = new EmsWorkflowNodeRecipientPO();
                    rPO.setWorkflowNodeRecipientCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_NODE_RECIPIENT_CODE));
                    rPO.setWorkflowNodeCode(workflowNodeCode);
                    rPO.setApprovalRuleType(editR.getApprovalRuleType());
                    rPO.setParamType(editR.getParamType());
                    rPO.setParamValue(paramValueStr);
                    rPO.setCreator(user.getUserCode());
                    addRecipientList.add(rPO);
                }
            }
        }

        // 5. 软删除：数据库中存在但新列表中不包含的记录
        for (EmsWorkflowNodeRecipientPO oldR : oldRecipientList) {
            if (StrUtil.isNotBlank(oldR.getWorkflowNodeRecipientCode())
                    && !newCodes.contains(oldR.getWorkflowNodeRecipientCode())) {
                oldR.setIsDeleted(true);
                oldR.setModifier(user.getUserCode());
                oldR.setGmtModified(new Date());
                updateRecipientList.add(oldR);
            }
        }

        // 6. 批量执行
        if (ObjectUtil.isNotEmpty(addRecipientList)) {
            workflowNodeRecipientService.saveBatch(addRecipientList);
        }
        if (ObjectUtil.isNotEmpty(updateRecipientList)) {
            workflowNodeRecipientService.updateBatchById(updateRecipientList);
        }
    }

    /**
     * 增量更新分配规则
     * <p>
     * 分配规则无独立编码，使用业务键 (businessType + organizationCode) 识别：
     * - 新列表有、DB 无 → 新增
     * - 两边都有 → 跳过（分配规则只有这两个字段，存在即相同）
     * - DB 有、新列表无 → 软删除
     */
    private void updateDistributionsIncrementally(String workflowCode,
                                                  List<WorkflowDistributeAddDO> newDistributeList) {
        List<EmsWorkflowDistributePO> oldDistributeList =
                workflowDistributeService.getByWorkflowCode(workflowCode);
        Map<String, EmsWorkflowDistributePO> oldMap = oldDistributeList.stream()
                .collect(Collectors.toMap(
                        d -> d.getBusinessType() + ":" + d.getOrganizationCode(),
                        d -> d));

        Set<String> newKeys = new HashSet<>();
        if (ObjectUtil.isNotEmpty(newDistributeList)) {
            for (WorkflowDistributeAddDO d : newDistributeList) {
                String key = d.getBusinessType() + ":" + d.getOrganizationCode();
                if (newKeys.add(key) && !oldMap.containsKey(key)) {
                    // 新增
                    EmsWorkflowDistributePO po = BeanUtil.copyProperties(d, EmsWorkflowDistributePO.class);
                    po.setWorkflowCode(workflowCode);
                    workflowDistributeService.save(po);
                }
            }
        }

        // 软删除：DB 中存在但新列表中不存在的分配规则
        for (EmsWorkflowDistributePO old : oldDistributeList) {
            String key = old.getBusinessType() + ":" + old.getOrganizationCode();
            if (!newKeys.contains(key)) {
                old.setIsDeleted(true);
                workflowDistributeService.updateById(old);
            }
        }
    }

    // ===================== 私有方法：校验与保存 =====================

    /**
     * 校验新增节点列表
     */
    private void validateAddNodes(List<WorkflowNodeAddDO> nodeList) {
        // 校验序号唯一
        List<Integer> serialNums = nodeList.stream()
                .map(WorkflowNodeAddDO::getSerialNum)
                .collect(Collectors.toList());
        long distinctCount = serialNums.stream().distinct().count();
        BusinessAssert.isTrue(serialNums.size() == distinctCount, FlowErrorEnum.WORKFLOW_NODE_SERIAL_NUM_DUPLICATE);

        // 校验开始节点和结束节点
        long startCount = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.START.getCode().equals(n.getNodeType()))
                .count();
        long endCount = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.END.getCode().equals(n.getNodeType()))
                .count();
        BusinessAssert.isTrue(startCount == 1, FlowErrorEnum.WORKFLOW_NODE_START_ONLY_ONE);
        BusinessAssert.isTrue(endCount == 1, FlowErrorEnum.WORKFLOW_NODE_END_ONLY_ONE);

        // 校验开始节点在首位，结束节点在末位
        int minSerial = Collections.min(serialNums);
        int maxSerial = Collections.max(serialNums);
        WorkflowNodeAddDO startNode = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.START.getCode().equals(n.getNodeType()))
                .findFirst().orElse(null);
        WorkflowNodeAddDO endNode = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.END.getCode().equals(n.getNodeType()))
                .findFirst().orElse(null);
        BusinessAssert.isTrue(startNode != null && startNode.getSerialNum() == minSerial,
                FlowErrorEnum.WORKFLOW_NODE_START_END_INVALID);
        BusinessAssert.isTrue(endNode != null && endNode.getSerialNum() == maxSerial,
                FlowErrorEnum.WORKFLOW_NODE_START_END_INVALID);

        // 校验审批节点至少有一个接收者规则
        /*for (WorkflowNodeAddDO node : nodeList) {
            if (WorkflowNodeTypeEnum.APPROVAL.getCode().equals(node.getNodeType())) {
                BusinessAssert.isTrue(ObjectUtil.isNotEmpty(node.getRecipientList()),
                        EmsErrorEnum.WORKFLOW_NODE_RECIPIENT_EMPTY);
            }
        }*/
    }

    /**
     * 校验编辑节点列表
     */
    private void validateEditNodes(List<WorkflowNodeEditDO> nodeList) {
        // 校验序号唯一
        List<Integer> serialNums = nodeList.stream()
                .map(WorkflowNodeEditDO::getSerialNum)
                .collect(Collectors.toList());
        long distinctCount = serialNums.stream().distinct().count();
        BusinessAssert.isTrue(serialNums.size() == distinctCount, FlowErrorEnum.WORKFLOW_NODE_SERIAL_NUM_DUPLICATE);

        // 校验开始节点和结束节点
        long startCount = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.START.getCode().equals(n.getNodeType()))
                .count();
        long endCount = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.END.getCode().equals(n.getNodeType()))
                .count();
        BusinessAssert.isTrue(startCount == 1, FlowErrorEnum.WORKFLOW_NODE_START_ONLY_ONE);
        BusinessAssert.isTrue(endCount == 1, FlowErrorEnum.WORKFLOW_NODE_END_ONLY_ONE);

        // 校验开始节点在首位，结束节点在末位
        int minSerial = Collections.min(serialNums);
        int maxSerial = Collections.max(serialNums);
        WorkflowNodeEditDO startNode = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.START.getCode().equals(n.getNodeType()))
                .findFirst().orElse(null);
        WorkflowNodeEditDO endNode = nodeList.stream()
                .filter(n -> WorkflowNodeTypeEnum.END.getCode().equals(n.getNodeType()))
                .findFirst().orElse(null);
        BusinessAssert.isTrue(startNode != null && startNode.getSerialNum() == minSerial,
                FlowErrorEnum.WORKFLOW_NODE_START_END_INVALID);
        BusinessAssert.isTrue(endNode != null && endNode.getSerialNum() == maxSerial,
                FlowErrorEnum.WORKFLOW_NODE_START_END_INVALID);

        // 校验审批节点至少有一个接收者规则
        /*for (WorkflowNodeEditDO node : nodeList) {
            if (WorkflowNodeTypeEnum.APPROVAL.getCode().equals(node.getNodeType())) {
                BusinessAssert.isTrue(ObjectUtil.isNotEmpty(node.getRecipientList()),
                        EmsErrorEnum.WORKFLOW_NODE_RECIPIENT_EMPTY);
            }
        }*/
    }

    /**
     * 校验分配规则
     *
     * @param distributeList      分配规则列表
     * @param excludeWorkflowCode 排除的流程编码（编辑时排除自身）
     */
    private void validateDistributions(List<WorkflowDistributeAddDO> distributeList, String excludeWorkflowCode) {
        if (ObjectUtil.isEmpty(distributeList)) {
            return;
        }

        // 校验列表内无重复的 (businessType, organizationCode)
        Set<String> uniqueKeys = new HashSet<>();
        for (WorkflowDistributeAddDO dist : distributeList) {
            String key = dist.getBusinessType() + ":" + dist.getOrganizationCode();
            BusinessAssert.isTrue(uniqueKeys.add(key), FlowErrorEnum.WORKFLOW_DISTRIBUTE_CONFLICT);
        }

        // 校验与已有分配规则不冲突
        for (WorkflowDistributeAddDO dist : distributeList) {
            EmsWorkflowDistributePO existing = workflowDistributeService.getByBusinessTypeAndOrgCode(
                    dist.getBusinessType(), dist.getOrganizationCode());
            if (existing != null) {
                if (excludeWorkflowCode == null) {
                    // 新增场景，有任何已存在的都冲突
                    BusinessAssert.isTrue(false, FlowErrorEnum.WORKFLOW_DISTRIBUTE_CONFLICT);
                } else if (!excludeWorkflowCode.equals(existing.getWorkflowCode())) {
                    // 编辑场景，排除自身
                    BusinessAssert.isTrue(false, FlowErrorEnum.WORKFLOW_DISTRIBUTE_CONFLICT);
                }
            }
        }
    }

    /**
     * 保存节点和接收者规则（新增场景）
     */
    private void saveNodesAndRecipients(String workflowCode, List<WorkflowNodeAddDO> nodeList) {
        if (ObjectUtil.isEmpty(nodeList)) {
            return;
        }
        List<EmsWorkflowNodePO> addNodes = new ArrayList<>();
        List<EmsWorkflowNodeRecipientPO> addRecipients = new ArrayList<>();
        List<String> workflowNodeCodes = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_NODE_CODE, nodeList.size());
        for (WorkflowNodeAddDO nodeAddDO : nodeList) {
            String workflowNodeCode = workflowNodeCodes.get(nodeList.indexOf(nodeAddDO));

            EmsWorkflowNodePO nodePO = BeanUtil.copyProperties(nodeAddDO, EmsWorkflowNodePO.class);
            nodePO.setWorkflowCode(workflowCode);
            nodePO.setWorkflowNodeCode(workflowNodeCode);
            addNodes.add(nodePO);

            // 保存接收者规则
            if (ObjectUtil.isNotEmpty(nodeAddDO.getRecipientList())) {
                List<String> recipientCodes = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_NODE_RECIPIENT_CODE, nodeAddDO.getRecipientList().size());
                for (WorkflowNodeRecipientAddDO recipientAddDO : nodeAddDO.getRecipientList()) {
                    EmsWorkflowNodeRecipientPO recipientPO = new EmsWorkflowNodeRecipientPO();
                    recipientPO.setWorkflowNodeRecipientCode(recipientCodes.get(nodeAddDO.getRecipientList().indexOf(recipientAddDO)));
                    recipientPO.setWorkflowNodeCode(workflowNodeCode);
                    recipientPO.setApprovalRuleType(recipientAddDO.getApprovalRuleType());
                    recipientPO.setParamType(recipientAddDO.getParamType());
                    // 将 paramValueList 转换为逗号分隔的字符串
                    if (ObjectUtil.isNotEmpty(recipientAddDO.getParamValueList())) {
                        recipientPO.setParamValue(String.join(",", recipientAddDO.getParamValueList()));
                    }
                    addRecipients.add(recipientPO);
                }
            }

            // 保存条件组和条件项
            if (nodeAddDO.getConditionGroup() != null) {
                saveConditionGroups(workflowCode, workflowNodeCode, Collections.singletonList(nodeAddDO.getConditionGroup()), null);
            }
        }
        if (ObjectUtil.isNotEmpty(addNodes)) {
            workflowNodeService.saveBatch(addNodes);
        }
        if (ObjectUtil.isNotEmpty(addRecipients)) {
            workflowNodeRecipientService.saveBatch(addRecipients);
        }
    }
    private void saveConditionGroups(String workflowCode, String nodeCode,
                                     List<WorkflowConditionGroupAddDO> groups, String parentGroupCode){
        saveConditionGroups(null, workflowCode, nodeCode, groups, parentGroupCode);
    }
    /**
     * 递归保存条件组和条件项
     * */

    private void saveConditionGroups(String groupCode,String workflowCode, String nodeCode,
                                      List<WorkflowConditionGroupAddDO> groups, String parentGroupCode) {
        if (ObjectUtil.isEmpty(groups)) {
            return;
        }

        for (WorkflowConditionGroupAddDO groupAddDO : groups) {
            // 保存条件组
            WorkflowConditionGroupPO groupPO = new WorkflowConditionGroupPO();
            if(groupCode == null) {
                groupPO.setGroupCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE));
            }else {
                groupPO.setGroupCode(groupCode);
            }
            groupPO.setWorkflowCode(workflowCode);
            groupPO.setNodeCode(nodeCode);
            groupPO.setParentGroupCode(parentGroupCode);
            groupPO.setLogicType(groupAddDO.getLogicType());
            groupPO.setGroupName(groupAddDO.getGroupName());
            groupPO.setDescription(groupAddDO.getDescription());
            groupPO.setIsImplicit(groupAddDO.getIsImplicit());
            groupPO.setSortOrder(groupAddDO.getSortOrder());
            groupPO.setEnabled(true);
            conditionGroupService.save(groupPO);

            String currentGroupCode = groupPO.getGroupCode();

            // 保存条件项
            if (ObjectUtil.isNotEmpty(groupAddDO.getItemList())) {
                for (WorkflowConditionItemAddDO itemAddDO : groupAddDO.getItemList()) {
                    WorkflowConditionItemPO itemPO = new WorkflowConditionItemPO();
                    itemPO.setGroupCode(currentGroupCode);
                    itemPO.setLeftValueType(itemAddDO.getLeftValueType());
                    itemPO.setLeftConstantCode(itemAddDO.getLeftConstantCode());
                    itemPO.setLeftParameterCode(itemAddDO.getLeftParameterCode());
                    itemPO.setOperatorCode(itemAddDO.getOperatorCode());
                    itemPO.setRightValueType(itemAddDO.getRightValueType());
                    itemPO.setRightLiteralValue(itemAddDO.getRightLiteralValue());
                    itemPO.setDescription(itemAddDO.getDescription());
                    itemPO.setSortOrder(itemAddDO.getSortOrder());
                    itemPO.setEnabled(true);
                    conditionItemService.save(itemPO);
                }
            }

            // 递归保存子条件组
            if (ObjectUtil.isNotEmpty(groupAddDO.getChildGroups())) {
                saveConditionGroups(workflowCode, nodeCode, groupAddDO.getChildGroups(), currentGroupCode);
            }
        }
    }

    /**
     * 从编辑DO保存单个条件组
     */
    private void saveConditionGroupFromEdit(String workflowCode, String nodeCode,
                                             WorkflowConditionGroupEditDO groupEditDO) {
        if (groupEditDO == null) {
            return;
        }
        saveConditionGroupFromEditRecursive(workflowCode, nodeCode, groupEditDO, null);
    }

    /**
     * 递归保存单个条件组
     */
    private void saveConditionGroupFromEditRecursive(String workflowCode, String nodeCode,
                                                      WorkflowConditionGroupEditDO groupEditDO,
                                                      String parentGroupCode) {
        // 保存条件组
        WorkflowConditionGroupPO groupPO = new WorkflowConditionGroupPO();
        groupPO.setGroupCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE));
        groupPO.setWorkflowCode(workflowCode);
        groupPO.setNodeCode(nodeCode);
        groupPO.setParentGroupCode(parentGroupCode);
        groupPO.setLogicType(groupEditDO.getLogicType());
        groupPO.setGroupName(groupEditDO.getGroupName());
        groupPO.setDescription(groupEditDO.getDescription());
        groupPO.setIsImplicit(groupEditDO.getIsImplicit());
        groupPO.setSortOrder(groupEditDO.getSortOrder());
        groupPO.setEnabled(true);
        conditionGroupService.save(groupPO);

        String currentGroupCode = groupPO.getGroupCode();

        // 保存条件项
        if (ObjectUtil.isNotEmpty(groupEditDO.getItemList())) {
            for (WorkflowConditionItemEditDO itemEditDO : groupEditDO.getItemList()) {
                WorkflowConditionItemPO itemPO = new WorkflowConditionItemPO();
                itemPO.setGroupCode(currentGroupCode);
                itemPO.setLeftValueType(itemEditDO.getLeftValueType());
                itemPO.setLeftConstantCode(itemEditDO.getLeftConstantCode());
                itemPO.setLeftParameterCode(itemEditDO.getLeftParameterCode());
                itemPO.setOperatorCode(itemEditDO.getOperatorCode());
                itemPO.setRightValueType(itemEditDO.getRightValueType());
                itemPO.setRightLiteralValue(itemEditDO.getRightLiteralValue());
                itemPO.setDescription(itemEditDO.getDescription());
                itemPO.setSortOrder(itemEditDO.getSortOrder());
                itemPO.setEnabled(true);
                conditionItemService.save(itemPO);
            }
        }

        // 递归保存子条件组
        if (ObjectUtil.isNotEmpty(groupEditDO.getChildGroups())) {
            for (WorkflowConditionGroupEditDO child : groupEditDO.getChildGroups()) {
                saveConditionGroupFromEditRecursive(workflowCode, nodeCode, child, currentGroupCode);
            }
        }
    }

    /**
     * 从编辑DO保存条件组列表（保留兼容）
     */
    private void saveConditionGroupsFromEdit(String workflowCode, String nodeCode,
                                              List<WorkflowConditionGroupEditDO> groups, String parentGroupCode) {
        if (ObjectUtil.isEmpty(groups)) {
            return;
        }

        for (WorkflowConditionGroupEditDO groupEditDO : groups) {
            saveConditionGroupFromEditRecursive(workflowCode, nodeCode, groupEditDO, parentGroupCode);
        }
    }

    /**
     * 更新条件组（单个，简化策略：删除旧条件组，重新保存新条件组）
     */
    private void updateConditionGroupIncrementally(String workflowCode, String nodeCode,
                                                    WorkflowConditionGroupEditDO newConditionGroup) {
        // 1. 删除旧条件组
        deleteConditionGroupsByNodeCode(nodeCode);

        // 2. 保存新条件组
        if (newConditionGroup != null) {
            saveConditionGroupFromEdit(workflowCode, nodeCode, newConditionGroup);
        }
    }

    /**
     * 更新条件组（列表，保留兼容）
     */
    private void updateConditionGroupsIncrementally(String workflowCode, String nodeCode,
                                                     List<WorkflowConditionGroupEditDO> newConditionGroups) {
        // 1. 删除旧条件组
        deleteConditionGroupsByNodeCode(nodeCode);

        // 2. 保存新条件组
        if (ObjectUtil.isNotEmpty(newConditionGroups)) {
            saveConditionGroupsFromEdit(workflowCode, nodeCode, newConditionGroups, null);
        }
    }

    /**
     * 删除节点下的所有条件组
     */
    private void deleteConditionGroupsByNodeCode(String nodeCode) {
        // 获取节点下的所有条件组
        List<WorkflowConditionGroupPO> groups = conditionGroupService.getTopGroupsByNodeCodeList(Collections.singletonList(nodeCode));
        for (WorkflowConditionGroupPO group : groups) {
            deleteConditionGroupRecursive(String.valueOf(group.getId()));
        }
    }

    /**
     * 递归删除条件组
     */
    private void deleteConditionGroupRecursive(String groupCode) {
        // 先删除子条件组
        List<WorkflowConditionGroupPO> childGroups = conditionGroupService.getChildGroupsByParentCode(groupCode);
        for (WorkflowConditionGroupPO child : childGroups) {
            deleteConditionGroupRecursive(String.valueOf(child.getId()));
        }

        // 删除条件项
        List<WorkflowConditionItemPO> items = conditionItemService.getItemsByGroupCode(groupCode);
        for (WorkflowConditionItemPO item : items) {
            conditionItemService.removeById(item.getId());
        }

        // 删除条件组
        conditionGroupService.removeById(groupCode);
    }

    private WorkflowConditionGroupVO buildConditionGroupVO(WorkflowConditionGroupPO groupPO) {

        WorkflowConditionGroupVO groupVO = new WorkflowConditionGroupVO();
        groupVO.setGroupCode(groupPO.getGroupCode());
        groupVO.setParentGroupCode(groupPO.getParentGroupCode());
        groupVO.setLogicType(groupPO.getLogicType());
        groupVO.setGroupName(groupPO.getGroupName());
        groupVO.setDescription(groupPO.getDescription());
        groupVO.setIsImplicit(groupPO.getIsImplicit());
        groupVO.setSortOrder(groupPO.getSortOrder());

        // 查询条件项
        List<WorkflowConditionItemPO> itemPOList = conditionItemService.getEnabledItemsByGroupCode(groupPO.getGroupCode());
        List<WorkflowConditionItemVO> itemVOList = itemPOList.stream().map(itemPO -> {
            WorkflowConditionItemVO itemVO = new WorkflowConditionItemVO();
            itemVO.setItemCode(itemPO.getId());
            itemVO.setLeftValueType(itemPO.getLeftValueType());
            itemVO.setLeftConstantCode(itemPO.getLeftConstantCode());
            itemVO.setLeftParameterCode(itemPO.getLeftParameterCode());
            itemVO.setOperatorCode(itemPO.getOperatorCode());
            itemVO.setRightValueType(itemPO.getRightValueType());
            itemVO.setRightLiteralValue(itemPO.getRightLiteralValue());
            itemVO.setDescription(itemPO.getDescription());
            itemVO.setSortOrder(itemPO.getSortOrder());
            return itemVO;
        }).collect(Collectors.toList());
        groupVO.setItemList(itemVOList);

        // 递归查询子条件组
        List<WorkflowConditionGroupPO> childGroups = conditionGroupService.getChildGroupsByParentCode(String.valueOf(groupPO.getId()));
        groupVO.setChildGroups(buildConditionGroupVOList(childGroups));

        return groupVO;

    }
    /**
     * 构建条件组VO列表（递归处理嵌套）
     */
    private List<WorkflowConditionGroupVO> buildConditionGroupVOList(List<WorkflowConditionGroupPO> groupPOList) {
        if (ObjectUtil.isEmpty(groupPOList)) {
            return Collections.emptyList();
        }

        return groupPOList.stream().map(this::buildConditionGroupVO).collect(Collectors.toList());
    }

    /**
     * 获取审批规则列表
     */
    public List<WorkflowApprovalRuleListVO> workflowApprovalRuleList() {
        log.info("workflowApprovalRuleList");
        return ApprovalRuleRegistry.getAllRules().stream().map(e -> {
            WorkflowApprovalRuleListVO vo = new WorkflowApprovalRuleListVO();
            vo.setApprovalRuleCode(e.getCode());
            vo.setApprovalRuleName(e.getDesc());
            return vo;
        }).collect(Collectors.toList());
    }

    // ==================== 图引擎流程管理 ====================

    /**
     * 图引擎-新增流程模板
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{user.userCode}",
            keepSeconds = "5", errorMsg = "正在创建审批流程，请稍后重试")
    public String graphAdd(GraphWorkflowTemplateAddDO addDO, User user) {
        log.info("FlowManagerAppManager-graphAdd: workflowName={}, user={}", addDO.getWorkflowName(), user);

        // 1. 校验流程名称唯一
        EmsWorkflowPO existByName = workflowService.getByName(addDO.getWorkflowName());
        BusinessAssert.isTrue(existByName == null, FlowErrorEnum.WORKFLOW_NAME_DUPLICATE);

        // 2. 生成流程编码
        String workflowCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CODE);

        // 3. 保存主表（引擎类型=1表示图驱动）
        EmsWorkflowPO workflowPO = new EmsWorkflowPO();
        workflowPO.setWorkflowCode(workflowCode);
        workflowPO.setWorkflowName(addDO.getWorkflowName());
        workflowPO.setDescription(addDO.getDescription());
        workflowPO.setStatus(addDO.getStatus());
        workflowPO.setIsDefault(false);
        workflowPO.setEngineType(1); // 图驱动
        workflowPO.setCreator(user.getUserCode());
        workflowService.save(workflowPO);

        // 4. 保存节点（需要先建立前端ID到节点编码的映射）
        Map<String, String> nodeIdToCodeMap = new HashMap<>();
        List<EmsWorkflowNodePO> nodePOList = new ArrayList<>();
        for (GraphWorkflowNodeAddDO nodeAddDO : addDO.getNodeList()) {
            EmsWorkflowNodePO nodePO = new EmsWorkflowNodePO();
            String nodeCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_NODE_CODE);
            nodePO.setWorkflowCode(workflowCode);
            nodePO.setWorkflowNodeCode(nodeCode);
            nodePO.setWorkflowNodeName(nodeAddDO.getWorkflowNodeName());
            nodePO.setNodeType(nodeAddDO.getNodeType());
            nodePO.setApprovalMethod(nodeAddDO.getApprovalMethod());
            nodePO.setRecipientType(nodeAddDO.getRecipientType());
            nodePO.setLayout(nodeAddDO.getLayout());
            nodePOList.add(nodePO);

            // 记录映射
            if (nodeAddDO.getNodeId() != null) {
                nodeIdToCodeMap.put(nodeAddDO.getNodeId(), nodeCode);
            }
        }
        workflowNodeService.saveBatch(nodePOList);

        // 5. 保存接收者规则
        for (int i = 0; i < addDO.getNodeList().size(); i++) {
            GraphWorkflowNodeAddDO nodeAddDO = addDO.getNodeList().get(i);
            EmsWorkflowNodePO nodePO = nodePOList.get(i);
            if (nodeAddDO.getRecipientList() != null) {
                saveGraphRecipients(workflowCode, nodePO.getWorkflowNodeCode(), nodeAddDO.getRecipientList());
            }
        }

        // 6. 保存条件分支节点的分支配置
        Map<String, String> branchIdToCodeMap = new HashMap<>();
        for (int i = 0; i < addDO.getNodeList().size(); i++) {
            GraphWorkflowNodeAddDO nodeAddDO = addDO.getNodeList().get(i);
            EmsWorkflowNodePO nodePO = nodePOList.get(i);
            if (nodeAddDO.getBranches() != null && !nodeAddDO.getBranches().isEmpty()) {
                Map<String, String> nodeBranchMap = saveGraphBranches(workflowCode, nodePO.getWorkflowNodeCode(), nodeAddDO.getBranches(), nodeIdToCodeMap);
                branchIdToCodeMap.putAll(nodeBranchMap);
            }
        }

        // 7. 保存连线（转换为 Transition）
        if (addDO.getEdgeList() != null) {
            saveGraphTransitions(workflowCode, addDO.getEdgeList(), nodeIdToCodeMap, branchIdToCodeMap);
        }

        return workflowCode;
    }

    /**
     * 图引擎-编辑流程模板
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "#{editDO.workflowCode}",
            keepSeconds = "5", errorMsg = "正在编辑审批流程，请稍后重试")
    public void graphEdit(GraphWorkflowTemplateEditDO editDO, User user) {
        log.info("FlowManagerAppManager-graphEdit: workflowCode={}", editDO.getWorkflowCode());

        // 1. 校验模板存在
        EmsWorkflowPO existWorkflow = workflowService.getByWorkflowCode(editDO.getWorkflowCode());
        BusinessAssert.notNull(existWorkflow, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        // 2. 校验名称唯一
        EmsWorkflowPO existByName = workflowService.getByNameExcludingCode(editDO.getWorkflowName(), editDO.getWorkflowCode());
        BusinessAssert.isTrue(existByName == null, FlowErrorEnum.WORKFLOW_NAME_DUPLICATE);

        // 3. 更新主表
        existWorkflow.setWorkflowName(editDO.getWorkflowName());
        existWorkflow.setDescription(editDO.getDescription());
        existWorkflow.setStatus(editDO.getStatus());
        workflowService.updateById(existWorkflow);

        String workflowCode = editDO.getWorkflowCode();

        // 4. 删除旧的节点和关联数据
        List<EmsWorkflowNodePO> oldNodes = workflowNodeService.getByWorkflowCode(workflowCode);
        List<String> oldNodeCodes = oldNodes.stream().map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());

        // 删除旧的接收者
        if (!oldNodeCodes.isEmpty()) {
            workflowNodeRecipientService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<EmsWorkflowNodeRecipientPO>()
                    .in(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode, oldNodeCodes));
        }
        // 删除旧的分支
        workflowNodeBranchService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowNodeBranchPO>()
                .eq(WorkflowNodeBranchPO::getWorkflowCode, workflowCode));
        // 删除旧的连线
        workflowTransitionService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<EmsWorkflowTransitionPO>()
                .eq(EmsWorkflowTransitionPO::getWorkflowCode, workflowCode));
        // 删除旧的节点
        workflowNodeService.remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<EmsWorkflowNodePO>()
                .eq(EmsWorkflowNodePO::getWorkflowCode, workflowCode));

        // 5. 重新保存节点
        Map<String, String> nodeIdToCodeMap = new HashMap<>();
        List<EmsWorkflowNodePO> nodePOList = new ArrayList<>();
        for (GraphWorkflowNodeAddDO nodeAddDO : editDO.getNodeList()) {
            EmsWorkflowNodePO nodePO = new EmsWorkflowNodePO();
            String nodeCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_NODE_CODE);
            nodePO.setWorkflowCode(workflowCode);
            nodePO.setWorkflowNodeCode(nodeCode);
            nodePO.setWorkflowNodeName(nodeAddDO.getWorkflowNodeName());
            nodePO.setNodeType(nodeAddDO.getNodeType());
            nodePO.setApprovalMethod(nodeAddDO.getApprovalMethod());
            nodePO.setRecipientType(nodeAddDO.getRecipientType());
            nodePO.setLayout(nodeAddDO.getLayout());
            nodePOList.add(nodePO);

            if (nodeAddDO.getNodeId() != null) {
                nodeIdToCodeMap.put(nodeAddDO.getNodeId(), nodeCode);
            }
        }
        workflowNodeService.saveBatch(nodePOList);

        // 6. 保存接收者
        for (int i = 0; i < editDO.getNodeList().size(); i++) {
            GraphWorkflowNodeAddDO nodeAddDO = editDO.getNodeList().get(i);
            EmsWorkflowNodePO nodePO = nodePOList.get(i);
            if (nodeAddDO.getRecipientList() != null) {
                saveGraphRecipients(workflowCode, nodePO.getWorkflowNodeCode(), nodeAddDO.getRecipientList());
            }
        }

        // 7. 保存分支
        Map<String, String> branchIdToCodeMap = new HashMap<>();
        for (int i = 0; i < editDO.getNodeList().size(); i++) {
            GraphWorkflowNodeAddDO nodeAddDO = editDO.getNodeList().get(i);
            EmsWorkflowNodePO nodePO = nodePOList.get(i);
            if (nodeAddDO.getBranches() != null && !nodeAddDO.getBranches().isEmpty()) {
                Map<String, String> nodeBranchMap = saveGraphBranches(workflowCode, nodePO.getWorkflowNodeCode(), nodeAddDO.getBranches(), nodeIdToCodeMap);
                branchIdToCodeMap.putAll(nodeBranchMap);
            }
        }

        // 8. 保存连线
        if (editDO.getEdgeList() != null) {
            saveGraphTransitions(workflowCode, editDO.getEdgeList(), nodeIdToCodeMap, branchIdToCodeMap);
        }
    }

    /**
     * 图引擎-流程详情
     */
    public GraphWorkflowDetailVO graphDetail(String workflowCode) {
        log.info("FlowManagerAppManager-graphDetail: workflowCode={}", workflowCode);

        EmsWorkflowPO workflowPO = workflowService.getByWorkflowCode(workflowCode);
        BusinessAssert.notNull(workflowPO, FlowErrorEnum.WORKFLOW_NOT_EXIST);

        GraphWorkflowDetailVO vo = new GraphWorkflowDetailVO();
        vo.setWorkflowCode(workflowPO.getWorkflowCode());
        vo.setWorkflowName(workflowPO.getWorkflowName());
        vo.setDescription(workflowPO.getDescription());
        vo.setStatus(workflowPO.getStatus());
        vo.setEngineType(workflowPO.getEngineType());
        vo.setCreator(workflowPO.getCreator());
        vo.setGmtCreate(workflowPO.getGmtCreate());
        vo.setGmtModified(workflowPO.getGmtModified());

        // 获取节点列表
        List<EmsWorkflowNodePO> nodePOList = workflowNodeService.getByWorkflowCode(workflowCode);
        List<String> nodeCodes = nodePOList.stream().map(EmsWorkflowNodePO::getWorkflowNodeCode).collect(Collectors.toList());

        // 获取接收者
        List<EmsWorkflowNodeRecipientPO> recipientPOList = workflowNodeRecipientService.getByWorkflowNodeList(nodeCodes);
        Map<String, List<EmsWorkflowNodeRecipientPO>> recipientMap = recipientPOList.stream()
                .collect(Collectors.groupingBy(EmsWorkflowNodeRecipientPO::getWorkflowNodeCode));

        // 获取分支
        List<WorkflowNodeBranchPO> branchPOList = workflowNodeBranchService.getByWorkflowCode(workflowCode);
        Map<String, List<WorkflowNodeBranchPO>> branchMap = branchPOList.stream()
                .collect(Collectors.groupingBy(WorkflowNodeBranchPO::getWorkflowNodeCode));

        //获取分支条件组
        List<WorkflowConditionGroupPO> nodeConditionGroups = conditionGroupService.getGroupsByWorkflowCode(workflowCode);
        Map<String, List<WorkflowConditionGroupPO>> conditionGroupMap = nodeConditionGroups.stream()
                .collect(Collectors.groupingBy(WorkflowConditionGroupPO::getNodeCode));
        // 获取连线
        List<EmsWorkflowTransitionPO> transitionPOList = workflowTransitionService.getByWorkflowCode(workflowCode);

        // 构建节点 VO
        List<GraphWorkflowNodeVO> nodeVOList = new ArrayList<>();
        for (EmsWorkflowNodePO nodePO : nodePOList) {
            GraphWorkflowNodeVO nodeVO = new GraphWorkflowNodeVO();
            nodeVO.setWorkflowNodeCode(nodePO.getWorkflowNodeCode());
            nodeVO.setNodeId(nodePO.getWorkflowNodeCode()); // 暂时使用节点编码作为ID
            nodeVO.setWorkflowNodeName(nodePO.getWorkflowNodeName());
            nodeVO.setNodeType(nodePO.getNodeType());
            nodeVO.setApprovalMethod(nodePO.getApprovalMethod());
            nodeVO.setRecipientType(nodePO.getRecipientType());
            nodeVO.setLayout(nodePO.getLayout());

            // 接收者
            List<EmsWorkflowNodeRecipientPO> recipients = recipientMap.get(nodePO.getWorkflowNodeCode());
            if (recipients != null) {
                nodeVO.setRecipientList(buildRecipientVOList(recipients));
            }

            // 分支
            List<WorkflowNodeBranchPO> branches = branchMap.get(nodePO.getWorkflowNodeCode());
            if (branches != null) {
                nodeVO.setBranches(buildBranchVOList(branches,conditionGroupMap));
            }

            nodeVOList.add(nodeVO);
        }
        vo.setNodeList(nodeVOList);

        // 构建连线 VO
        List<GraphWorkflowEdgeVO> edgeVOList = transitionPOList.stream().map(t -> {
            GraphWorkflowEdgeVO edgeVO = new GraphWorkflowEdgeVO();
            edgeVO.setEdgeId(String.valueOf(t.getId()));
            edgeVO.setSourceNodeCode(t.getFromNodeCode());
            edgeVO.setTargetNodeCode(t.getToNodeCode());
            edgeVO.setSourceHandle(t.getTransitionName()); // 使用 transitionName 存储 sourceHandle
            return edgeVO;
        }).collect(Collectors.toList());
        vo.setEdgeList(edgeVOList);

        return vo;
    }

    // ==================== 图引擎辅助方法 ====================

    private void saveGraphRecipients(String workflowCode, String nodeCode, List<WorkflowNodeRecipientAddDO> recipientAddDOs) {
        List<EmsWorkflowNodeRecipientPO> recipientPOList = new ArrayList<>();
        for (WorkflowNodeRecipientAddDO addDO : recipientAddDOs) {
            EmsWorkflowNodeRecipientPO po = new EmsWorkflowNodeRecipientPO();
            String recipientCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_NODE_RECIPIENT_CODE);
            po.setWorkflowNodeRecipientCode(recipientCode);
            po.setWorkflowNodeCode(nodeCode);
            po.setApprovalRuleType(addDO.getApprovalRuleType());
            po.setParamType(addDO.getParamType());
            if (addDO.getParamValueList() != null) {
                po.setParamValue(String.join(",", addDO.getParamValueList()));
            }
            recipientPOList.add(po);
        }
        if (!recipientPOList.isEmpty()) {
            workflowNodeRecipientService.saveBatch(recipientPOList);
        }
    }

    private Map<String, String> saveGraphBranches(String workflowCode, String nodeCode,
                                    List<GraphNodeBranchAddDO> branchAddDOs,
                                    Map<String, String> nodeIdToCodeMap) {
        Map<String, String> branchIdToCodeMap = new HashMap<>();
        List<WorkflowNodeBranchPO> branchPOList = new ArrayList<>();
        List<String> branchCodes = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_BRANCH_NODE_RECIPIENT_CODE, branchAddDOs.size());
        Iterator<String> branchCodesIterator = branchCodes.iterator();
        for (GraphNodeBranchAddDO addDO : branchAddDOs) {
            WorkflowNodeBranchPO po = new WorkflowNodeBranchPO();
            po.setWorkflowCode(workflowCode);
            po.setWorkflowNodeCode(nodeCode);
            String branchNodeCode = null;
            if (branchCodesIterator.hasNext()) {
                branchNodeCode = branchCodesIterator.next();
                po.setBranchNodeCode(branchNodeCode);
            }
            po.setBranchName(addDO.getBranchName());
            po.setBranchType(addDO.getBranchType());
            po.setSortOrder(addDO.getSortOrder());
            po.setEnabled(true);

            // 建立前端 branchId 到后端 branchNodeCode 的映射
            if (addDO.getBranchId() != null && branchNodeCode != null) {
                branchIdToCodeMap.put(addDO.getBranchId(), branchNodeCode);
            }

            // 转换目标节点ID为节点编码
            if (addDO.getTargetNodeId() != null) {
                String targetNodeCode = nodeIdToCodeMap.get(addDO.getTargetNodeId());
                po.setTargetNodeCode(targetNodeCode);
            }

            // 保存条件组（如果有）
            if (addDO.getConditionGroup() != null) {
                // 使用分支编码作为条件组的标识
                po.setConditionGroupCode(sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE));

                saveConditionGroups(po.getConditionGroupCode(),workflowCode, po.getBranchNodeCode(), Collections.singletonList(addDO.getConditionGroup()),null);
                // 保存条件组，使用分支编码作为 nodeCode 的一部分来区分
                //saveBranchConditionGroup(workflowCode,nodeCode, po.getConditionGroupCode(), addDO.getConditionGroup());
            }

            branchPOList.add(po);
        }
        if (!branchPOList.isEmpty()) {
            workflowNodeBranchService.saveBatch(branchPOList);
        }
        return branchIdToCodeMap;
    }

    /**
     * 保存分支的条件组（单个）
     */
    private void saveBranchConditionGroup(String groupCode,String workflowCode, String nodeCode,
                                           WorkflowConditionGroupAddDO groupAddDO) {
        if (groupAddDO == null) {
            return;
        }

        // 保存条件组，使用 节点编码_分支编码 作为 groupCode
        WorkflowConditionGroupPO groupPO = new WorkflowConditionGroupPO();
        groupPO.setGroupCode(groupCode);
        groupPO.setWorkflowCode(workflowCode);
        groupPO.setNodeCode(nodeCode); // 使用 节点:分支 标识
        groupPO.setLogicType(groupAddDO.getLogicType());
        groupPO.setGroupName(groupAddDO.getGroupName());
        groupPO.setDescription(groupAddDO.getDescription());
        groupPO.setIsImplicit(groupAddDO.getIsImplicit());
        groupPO.setSortOrder(groupAddDO.getSortOrder());
        groupPO.setEnabled(true);
        conditionGroupService.save(groupPO);

        // 保存条件项
        if (ObjectUtil.isNotEmpty(groupAddDO.getItemList())) {
            for (WorkflowConditionItemAddDO itemAddDO : groupAddDO.getItemList()) {
                WorkflowConditionItemPO itemPO = new WorkflowConditionItemPO();
                itemPO.setGroupCode(groupCode);
                itemPO.setLeftValueType(itemAddDO.getLeftValueType());
                itemPO.setLeftConstantCode(itemAddDO.getLeftConstantCode());
                itemPO.setLeftParameterCode(itemAddDO.getLeftParameterCode());
                itemPO.setOperatorCode(itemAddDO.getOperatorCode());
                itemPO.setRightValueType(itemAddDO.getRightValueType());
                itemPO.setRightLiteralValue(itemAddDO.getRightLiteralValue());
                itemPO.setDescription(itemAddDO.getDescription());
                itemPO.setSortOrder(itemAddDO.getSortOrder());
                itemPO.setEnabled(true);
                conditionItemService.save(itemPO);
            }
        }

        // 递归保存子条件组
        if (ObjectUtil.isNotEmpty(groupAddDO.getChildGroups())) {
            saveBranchChildConditionGroups(workflowCode, nodeCode, groupAddDO.getChildGroups(), groupCode);
        }
    }

    /**
     * 递归保存子条件组
     */
    private void saveBranchChildConditionGroups(String workflowCode, String nodeCode,
                                                 List<WorkflowConditionGroupAddDO> groups, String parentGroupCode) {
        if (ObjectUtil.isEmpty(groups)) {
            return;
        }

        for (WorkflowConditionGroupAddDO groupAddDO : groups) {
            String groupCode = sequenceGenerator.getIncreaseSeq(SequenceEnum.WORKFLOW_CONDITION_GROUP_CODE);
            WorkflowConditionGroupPO groupPO = new WorkflowConditionGroupPO();
            groupPO.setGroupCode(groupCode);
            groupPO.setWorkflowCode(workflowCode);
            groupPO.setNodeCode(nodeCode);
            groupPO.setParentGroupCode(parentGroupCode);
            groupPO.setLogicType(groupAddDO.getLogicType());
            groupPO.setGroupName(groupAddDO.getGroupName());
            groupPO.setDescription(groupAddDO.getDescription());
            groupPO.setIsImplicit(groupAddDO.getIsImplicit());
            groupPO.setSortOrder(groupAddDO.getSortOrder());
            groupPO.setEnabled(true);
            conditionGroupService.save(groupPO);

            // 保存条件项
            if (ObjectUtil.isNotEmpty(groupAddDO.getItemList())) {
                for (WorkflowConditionItemAddDO itemAddDO : groupAddDO.getItemList()) {
                    WorkflowConditionItemPO itemPO = new WorkflowConditionItemPO();
                    itemPO.setGroupCode(groupCode);
                    itemPO.setLeftValueType(itemAddDO.getLeftValueType());
                    itemPO.setLeftConstantCode(itemAddDO.getLeftConstantCode());
                    itemPO.setLeftParameterCode(itemAddDO.getLeftParameterCode());
                    itemPO.setOperatorCode(itemAddDO.getOperatorCode());
                    itemPO.setRightValueType(itemAddDO.getRightValueType());
                    itemPO.setRightLiteralValue(itemAddDO.getRightLiteralValue());
                    itemPO.setDescription(itemAddDO.getDescription());
                    itemPO.setSortOrder(itemAddDO.getSortOrder());
                    itemPO.setEnabled(true);
                    conditionItemService.save(itemPO);
                }
            }

            // 递归保存子条件组
            if (ObjectUtil.isNotEmpty(groupAddDO.getChildGroups())) {
                saveBranchChildConditionGroups(workflowCode, nodeCode, groupAddDO.getChildGroups(), groupCode);
            }
        }
    }

    private void saveGraphTransitions(String workflowCode, List<GraphWorkflowEdgeAddDO> edgeAddDOs,
                                       Map<String, String> nodeIdToCodeMap,
                                       Map<String, String> branchIdToCodeMap) {
        List<EmsWorkflowTransitionPO> transitionPOList = new ArrayList<>();
        for (GraphWorkflowEdgeAddDO addDO : edgeAddDOs) {
            EmsWorkflowTransitionPO po = new EmsWorkflowTransitionPO();
            po.setWorkflowCode(workflowCode);

            // 转换节点ID为节点编码
            String fromNodeCode = nodeIdToCodeMap.get(addDO.getSourceNodeId());
            String toNodeCode = nodeIdToCodeMap.get(addDO.getTargetNodeId());

            if (fromNodeCode != null && toNodeCode != null) {
                po.setFromNodeCode(fromNodeCode);
                po.setToNodeCode(toNodeCode);
                // 将前端的 sourceHandle (branchId) 转换为后端的 branchNodeCode
                String sourceHandle = addDO.getSourceHandle();
                if (sourceHandle != null && !"default".equals(sourceHandle)) {
                    String branchNodeCode = branchIdToCodeMap.get(sourceHandle);
                    if (branchNodeCode != null) {
                        sourceHandle = branchNodeCode;
                    }
                }
                // 使用 transitionName 存储 sourceHandle 信息
                po.setTransitionName(sourceHandle);
                transitionPOList.add(po);
            }
        }
        if (!transitionPOList.isEmpty()) {
            workflowTransitionService.saveBatch(transitionPOList);
        }
    }

    private List<WorkflowNodeRecipientVO> buildRecipientVOList(List<EmsWorkflowNodeRecipientPO> recipientPOList) {
        return recipientPOList.stream().map(po -> {
            WorkflowNodeRecipientVO vo = new WorkflowNodeRecipientVO();
            vo.setWorkflowNodeRecipientCode(po.getWorkflowNodeRecipientCode());
            vo.setRuleCode(po.getRuleCode());
            vo.setApprovalRuleType(po.getApprovalRuleType());
            vo.setParamType(po.getParamType());

            // 解析 paramValue
            if (po.getParamValue() != null && !po.getParamValue().isEmpty()) {
                List<WorkflowNodeRecipientParamVO> paramList = Arrays.stream(po.getParamValue().split(","))
                        .map(v -> {
                            WorkflowNodeRecipientParamVO paramVO = new WorkflowNodeRecipientParamVO();
                            paramVO.setParamValue(v);
                            paramVO.setParamValueDesc(v);
                            return paramVO;
                        })
                        .collect(Collectors.toList());
                vo.setParamList(paramList);
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private List<GraphWorkflowNodeBranchVO> buildBranchVOList(List<WorkflowNodeBranchPO> branchPOList,Map<String, List<WorkflowConditionGroupPO>> conditionGroupMap ) {
        return branchPOList.stream().map(po -> {
            GraphWorkflowNodeBranchVO vo = new GraphWorkflowNodeBranchVO();
            vo.setBranchId(po.getBranchNodeCode());
            vo.setBranchName(po.getBranchName());
            vo.setBranchType(po.getBranchType());
            vo.setTargetNodeCode(po.getTargetNodeCode());
            vo.setSortOrder(po.getSortOrder());

            // 查询条件组（单个）
            if (po.getConditionGroupCode() != null && !po.getConditionGroupCode().isEmpty()) {
                WorkflowConditionGroupVO conditionGroup = buildConditionGroupVOByBranch(po.getBranchNodeCode());
                vo.setConditionGroup(conditionGroup);
            }

            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 根据分支查询条件组（返回单个）
     */
    private WorkflowConditionGroupVO buildConditionGroupVOByBranch(String branchNodeCode) {
        // 使用 节点编码:分支编码 作为 nodeCode 查询条件组

        // 查询顶层条件组
        List<WorkflowConditionGroupPO> groups = conditionGroupService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowConditionGroupPO>()
                        .eq(WorkflowConditionGroupPO::getNodeCode, branchNodeCode)
                        .isNull(WorkflowConditionGroupPO::getParentGroupCode)
                        .eq(WorkflowConditionGroupPO::getEnabled, true)
        );

        // 返回第一个条件组（每个分支只有一个）
        if (groups.isEmpty()) {
            return null;
        }
        return buildConditionGroupVORecursive(groups.get(0));
    }

    /**
     * 递归构建条件组 VO 列表
     */
    private List<WorkflowConditionGroupVO> buildConditionGroupVOListRecursive(List<WorkflowConditionGroupPO> groupPOList) {
        if (ObjectUtil.isEmpty(groupPOList)) {
            return Collections.emptyList();
        }

        return groupPOList.stream().map(groupPO -> {
            WorkflowConditionGroupVO groupVO = new WorkflowConditionGroupVO();
            groupVO.setGroupCode(groupPO.getGroupCode());
            groupVO.setParentGroupCode(groupPO.getParentGroupCode());
            groupVO.setLogicType(groupPO.getLogicType());
            groupVO.setGroupName(groupPO.getGroupName());
            groupVO.setDescription(groupPO.getDescription());
            groupVO.setIsImplicit(groupPO.getIsImplicit());
            groupVO.setSortOrder(groupPO.getSortOrder());

            // 查询条件项
            List<WorkflowConditionItemPO> itemPOList = conditionItemService.list(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowConditionItemPO>()
                            .eq(WorkflowConditionItemPO::getGroupCode, groupPO.getGroupCode())
                            .eq(WorkflowConditionItemPO::getEnabled, true)
                            .orderByAsc(WorkflowConditionItemPO::getSortOrder)
            );

            List<WorkflowConditionItemVO> itemVOList = itemPOList.stream().map(itemPO -> {
                WorkflowConditionItemVO itemVO = new WorkflowConditionItemVO();
                itemVO.setItemCode(itemPO.getId());
                itemVO.setLeftValueType(itemPO.getLeftValueType());
                itemVO.setLeftConstantCode(itemPO.getLeftConstantCode());
                itemVO.setLeftParameterCode(itemPO.getLeftParameterCode());
                itemVO.setOperatorCode(itemPO.getOperatorCode());
                itemVO.setRightValueType(itemPO.getRightValueType());
                itemVO.setRightLiteralValue(itemPO.getRightLiteralValue());
                itemVO.setDescription(itemPO.getDescription());
                itemVO.setSortOrder(itemPO.getSortOrder());
                return itemVO;
            }).collect(Collectors.toList());
            groupVO.setItemList(itemVOList);

            // 递归查询子条件组
            List<WorkflowConditionGroupPO> childGroups = conditionGroupService.getChildGroupsByParentCode(groupPO.getGroupCode());
            groupVO.setChildGroups(buildConditionGroupVOListRecursive(childGroups));

            return groupVO;
        }).collect(Collectors.toList());
    }

    /**
     * 递归构建单个条件组 VO
     */
    private WorkflowConditionGroupVO buildConditionGroupVORecursive(WorkflowConditionGroupPO groupPO) {
        if (groupPO == null) {
            return null;
        }

        WorkflowConditionGroupVO groupVO = new WorkflowConditionGroupVO();
        groupVO.setGroupCode(groupPO.getGroupCode());
        groupVO.setParentGroupCode(groupPO.getParentGroupCode());
        groupVO.setLogicType(groupPO.getLogicType());
        groupVO.setGroupName(groupPO.getGroupName());
        groupVO.setDescription(groupPO.getDescription());
        groupVO.setIsImplicit(groupPO.getIsImplicit());
        groupVO.setSortOrder(groupPO.getSortOrder());

        // 查询条件项
        List<WorkflowConditionItemPO> itemPOList = conditionItemService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<WorkflowConditionItemPO>()
                        .eq(WorkflowConditionItemPO::getGroupCode, groupPO.getGroupCode())
                        .eq(WorkflowConditionItemPO::getEnabled, true)
                        .orderByAsc(WorkflowConditionItemPO::getSortOrder)
        );

        List<WorkflowConditionItemVO> itemVOList = itemPOList.stream().map(itemPO -> {
            WorkflowConditionItemVO itemVO = new WorkflowConditionItemVO();
            itemVO.setItemCode(itemPO.getId());
            itemVO.setLeftValueType(itemPO.getLeftValueType());
            itemVO.setLeftConstantCode(itemPO.getLeftConstantCode());
            itemVO.setLeftParameterCode(itemPO.getLeftParameterCode());
            itemVO.setOperatorCode(itemPO.getOperatorCode());
            itemVO.setRightValueType(itemPO.getRightValueType());
            itemVO.setRightLiteralValue(itemPO.getRightLiteralValue());
            itemVO.setDescription(itemPO.getDescription());
            itemVO.setSortOrder(itemPO.getSortOrder());
            return itemVO;
        }).collect(Collectors.toList());
        groupVO.setItemList(itemVOList);

        // 递归查询子条件组
        List<WorkflowConditionGroupPO> childGroups = conditionGroupService.getChildGroupsByParentCode(groupPO.getGroupCode());
        groupVO.setChildGroups(buildConditionGroupVOListRecursive(childGroups));

        return groupVO;
    }

}
