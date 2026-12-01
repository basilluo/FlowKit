package com.basil.flow.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.basil.flow.common.base.exception.BusinessAssert;
import com.basil.flow.common.base.model.PageModel;
import com.basil.flow.api.organization.OrganizationDTO;
import com.basil.flow.api.organization.OrganizationQueryService;
import com.basil.flow.common.constants.RedisKeyConstants;
import com.basil.flow.common.enums.BusinessTypeEnum;
import com.basil.flow.common.enums.FlowErrorEnum;
import com.basil.flow.common.enums.SequenceEnum;
import com.basil.flow.model.dataObject.workflow.WorkflowDistributeAddDO;
import com.basil.flow.model.dataObject.workflow.WorkflowDistributeBatchSaveDO;
import com.basil.flow.model.dataObject.workflow.WorkflowDistributeQueryDO;
import com.basil.flow.model.dataObject.workflow.WorkflowDistributeUpdateDO;
import com.basil.flow.model.po.EmsWorkflowDistributePO;
import com.basil.flow.model.po.EmsWorkflowPO;
import com.basil.flow.model.vo.workflow.WorkflowDistributeListVO;
import com.basil.flow.service.workflow.EmsWorkflowDistributeService;
import com.basil.flow.service.workflow.EmsWorkflowService;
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
 * 审批流分配规则管理 业务编排层
 *
 * @author luole
 */
@Component
@Slf4j
public class FlowTemplateDistributeAppManager {

    @Resource
    private EmsWorkflowDistributeService workflowDistributeService;
    @Resource
    private EmsWorkflowService workflowService;
    @Resource
    private SequenceGenerator sequenceGenerator;

    /**
     * 分页查询分配规则
     */
    public PageModel<List<WorkflowDistributeListVO>> list(WorkflowDistributeQueryDO queryDO) {
        log.info("WorkflowDistributeAppManager-list:queryDO={}", queryDO);

        IPage<EmsWorkflowDistributePO> page = workflowDistributeService.pageList(
                queryDO.getWorkflowCode(),
                queryDO.getBusinessType(),
                queryDO.getOrganizationCode(),
                queryDO.getPageNo(),
                queryDO.getPageSize()
        );

        List<WorkflowDistributeListVO> voList = BeanUtil.copyToList(page.getRecords(), WorkflowDistributeListVO.class);

        // 关联 workflowName 方便前端展示
        if (ObjectUtil.isNotEmpty(voList)) {
            List<String> workflowCodes = voList.stream()
                    .map(WorkflowDistributeListVO::getWorkflowCode)
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());
            if (ObjectUtil.isNotEmpty(workflowCodes)) {
                Map<String, String> nameMap = workflowCodes.stream()
                        .map(workflowService::getByWorkflowCode)
                        .filter(ObjectUtil::isNotEmpty)
                        .collect(Collectors.toMap(EmsWorkflowPO::getWorkflowCode, EmsWorkflowPO::getWorkflowName, (a, b) -> a));
                voList.forEach(vo -> vo.setWorkflowName(nameMap.get(vo.getWorkflowCode())));
            }
        }

        return PageModel.<List<WorkflowDistributeListVO>>builder()
                .list(voList)
                .totalCount(page.getTotal())
                .build();
    }

    /**
     * 批量保存分配关系
     * <p>
     * 前端将新增、修改、删除的分配规则分开传递：
     * - addDistributeList：新增列表（无 distributeCode，自动生成）
     * - updateDistributeList：修改列表（有 distributeCode，根据 distributeCode 更新）
     * - deleteDistributeList：删除列表（distributeCode 集合，软删除）
     * <p>
     * 唯一性校验：(businessType, organizationCode) 全局唯一，不可重复
     */
    @Transactional(rollbackFor = Exception.class)
    @RedisDistributedLock(key = RedisKeyConstants.WORKFLOW_TEMPLATE_OPERATE_KEY + "batchSave",
            keepSeconds = "15", errorMsg = "正在批量保存审批流分配规则，请稍后重试")
    public String batchSave(WorkflowDistributeBatchSaveDO batchSaveDO, User user) {
        log.info("WorkflowDistributeAppManager-batchSave:batchSaveDO={},user={}", batchSaveDO, user);

        List<WorkflowDistributeAddDO> addList = batchSaveDO.getAddDistributeList();
        List<WorkflowDistributeUpdateDO> updateList = batchSaveDO.getUpdateDistributeList();
        List<String> deleteCodes = batchSaveDO.getDeleteDistributeList();

        // ========== 1. 唯一性校验：(businessType, organizationCode) 全局唯一 ==========

        // 1.1 收集本次提交中所有涉及的 (businessType, organizationCode) 组合
        Set<String> bizKeySet = new HashSet<>();
        // 用于记录 bizKey -> (businessType, organizationCode) 的映射，方便生成错误提示
        Map<String, String[]> bizKeyDetailMap = new HashMap<>();

        //获取所有机构信息
        OrganizationQueryService organizationQueryService = SpringUtil.getBean(OrganizationQueryService.class);
        List<OrganizationDTO> organizationDTOList = organizationQueryService.listAllOrganizations();
        Map<String, String> orgNameMap = organizationDTOList.stream().collect(Collectors.toMap(OrganizationDTO::getOrgCode, OrganizationDTO::getOrgName, (a, b) -> a));
        // 新增列表的唯一性校验
        if (ObjectUtil.isNotEmpty(addList)) {
            for (WorkflowDistributeAddDO item : addList) {
                String bizKey = bizKey(item.getBusinessType(), item.getOrganizationCode());
                boolean added = bizKeySet.add(bizKey);
                if (!added) {
                    bizKeyDetailMap.putIfAbsent(bizKey, new String[]{item.getBusinessType(), item.getOrganizationCode()});
                    String errorMsg = buildConflictMsg(item.getBusinessType(), orgNameMap.get(item.getOrganizationCode()));
                    BusinessAssert.isTrue(false, FlowErrorEnum.WORKFLOW_DISTRIBUTE_CONFLICT, errorMsg);
                }
                bizKeyDetailMap.put(bizKey, new String[]{item.getBusinessType(), item.getOrganizationCode()});
            }
        }
        // 修改列表的唯一性校验
        if (ObjectUtil.isNotEmpty(updateList)) {
            for (WorkflowDistributeUpdateDO item : updateList) {
                String bizKey = bizKey(item.getBusinessType(), item.getOrganizationCode());
                boolean added = bizKeySet.add(bizKey);
                if (!added) {
                    String errorMsg = buildConflictMsg(item.getBusinessType(), orgNameMap.get(item.getOrganizationCode()));
                    BusinessAssert.isTrue(false, FlowErrorEnum.WORKFLOW_DISTRIBUTE_CONFLICT, errorMsg);
                }
                bizKeyDetailMap.put(bizKey, new String[]{item.getBusinessType(), item.getOrganizationCode()});
            }
        }

        // 1.2 查询数据库中已存在的记录，排除即将删除的记录
        Set<String> deleteCodeSet = ObjectUtil.isNotEmpty(deleteCodes) ? new HashSet<>(deleteCodes) : new HashSet<>();

        // 查询新增/修改涉及的 workflowCode 下的所有已存在记录
        Set<String> involvedWorkflowCodes = new HashSet<>();
        if (ObjectUtil.isNotEmpty(addList)) {
            addList.stream().map(WorkflowDistributeAddDO::getWorkflowCode).filter(StrUtil::isNotBlank).forEach(involvedWorkflowCodes::add);
        }
        if (ObjectUtil.isNotEmpty(updateList)) {
            updateList.stream().map(WorkflowDistributeUpdateDO::getWorkflowCode).filter(StrUtil::isNotBlank).forEach(involvedWorkflowCodes::add);
        }

        // 查询所有相关流程下的已存在记录（排除待删除的）
        Map<String, EmsWorkflowDistributePO> existBizKeyMap = new HashMap<>();
        if (!involvedWorkflowCodes.isEmpty()) {
            List<EmsWorkflowDistributePO> existList = workflowDistributeService.getByWorkflowCodeList(involvedWorkflowCodes);
            if (ObjectUtil.isNotEmpty(existList)) {
                for (EmsWorkflowDistributePO po : existList) {
                    // 排除即将删除的记录
                    if (!deleteCodeSet.contains(po.getDistributeCode())) {
                        String bizKey = bizKey(po.getBusinessType(), po.getOrganizationCode());
                        existBizKeyMap.put(bizKey, po);
                    }
                }
            }
        }

        // 1.3 校验新增/修改的 (businessType, organizationCode) 是否与数据库已存在记录冲突
        for (String bizKey : bizKeySet) {
            EmsWorkflowDistributePO existPo = existBizKeyMap.get(bizKey);
            if (existPo != null) {
                // 检查是否是修改自身（修改的 distributeCode 与已存在记录相同）
                boolean isSelfUpdate = ObjectUtil.isNotEmpty(updateList) && updateList.stream()
                        .anyMatch(item -> item.getDistributeCode().equals(existPo.getDistributeCode()));
                // 不是修改自身，则冲突
                if (!isSelfUpdate) {
                    String[] detail = bizKeyDetailMap.get(bizKey);
                    String errorMsg = buildConflictMsg(detail[0], orgNameMap.get(detail[1]));
                    BusinessAssert.isTrue(false, FlowErrorEnum.WORKFLOW_DISTRIBUTE_CONFLICT, errorMsg);
                }
            }
        }

        // ========== 2. 处理新增列表 ==========
        if (ObjectUtil.isNotEmpty(addList)) {
            // 校验 workflowCode 存在
            Set<String> workflowCodes = addList.stream()
                    .map(WorkflowDistributeAddDO::getWorkflowCode)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toSet());
            List<EmsWorkflowPO> workflowList = workflowService.getByWorkflowCodeList(new ArrayList<>(workflowCodes));
            Map<String, EmsWorkflowPO> workflowMap = workflowList.stream().collect(Collectors.toMap(EmsWorkflowPO::getWorkflowCode, po -> po));
            for (String workflowCode : workflowCodes) {
                BusinessAssert.notNull(workflowMap.get(workflowCode), FlowErrorEnum.WORKFLOW_NOT_EXIST);
            }

            // 批量新增
            List<EmsWorkflowDistributePO> batchAddList = new java.util.ArrayList<>();
            List<String> distributeCodeList = sequenceGenerator.getBatchIncreaseSeq(SequenceEnum.WORKFLOW_DISTRIBUTE_CODE, addList.size());
            for (WorkflowDistributeAddDO item : addList) {
                EmsWorkflowDistributePO po = BeanUtil.copyProperties(item, EmsWorkflowDistributePO.class);
                po.setDistributeCode(distributeCodeList.get(addList.indexOf(item)));
                po.setCreator(user.getUserCode());
                batchAddList.add(po);
            }
            workflowDistributeService.saveBatch(batchAddList);
        }

        // ========== 3. 处理修改列表 ==========
        if (ObjectUtil.isNotEmpty(updateList)) {
            List<String> updateWorkflowCodes = updateList.stream()
                    .map(WorkflowDistributeUpdateDO::getWorkflowCode)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
            List<EmsWorkflowPO> updateWorkflowList = workflowService.getByWorkflowCodeList(updateWorkflowCodes);
            Map<String, EmsWorkflowPO> updateWorkflowMap = updateWorkflowList.stream().collect(Collectors.toMap(EmsWorkflowPO::getWorkflowCode, po -> po));
            // 收集所有 distributeCode
            Set<String> updateCodes = updateList.stream()
                    .map(WorkflowDistributeUpdateDO::getDistributeCode)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toSet());

            // 批量查询已存在的记录
            Map<String, EmsWorkflowDistributePO> existCodeMap = new HashMap<>();
            if (!updateCodes.isEmpty()) {
                List<EmsWorkflowDistributePO> existList = workflowDistributeService.listByDistributeCodes(updateCodes);
                if (ObjectUtil.isNotEmpty(existList)) {
                    existCodeMap = existList.stream()
                            .collect(Collectors.toMap(EmsWorkflowDistributePO::getDistributeCode, po -> po));
                }
            }

            // 校验并更新
            List<EmsWorkflowDistributePO> batchUpdateList = new java.util.ArrayList<>();
            for (WorkflowDistributeUpdateDO item : updateList) {
                BusinessAssert.isTrue(StrUtil.isNotBlank(item.getDistributeCode()),
                        FlowErrorEnum.WORKFLOW_DISTRIBUTE_NOT_EXIST);

                EmsWorkflowDistributePO existPo = existCodeMap.get(item.getDistributeCode());
                BusinessAssert.notNull(existPo, FlowErrorEnum.WORKFLOW_DISTRIBUTE_NOT_EXIST);

                // 校验 workflowCode 存在
                if (StrUtil.isNotBlank(item.getWorkflowCode())) {
                    BusinessAssert.notNull(updateWorkflowMap.get(item.getWorkflowCode()), FlowErrorEnum.WORKFLOW_NOT_EXIST);
                }

                // 更新字段
                existPo.setWorkflowCode(item.getWorkflowCode());
                existPo.setBusinessType(item.getBusinessType());
                existPo.setOrganizationCode(item.getOrganizationCode());
                existPo.setIsEnabled(item.getIsEnabled());
                existPo.setModifier(user.getUserCode());
                existPo.setGmtModified(new Date());
                batchUpdateList.add(existPo);
            }
            workflowDistributeService.updateBatchById(batchUpdateList);
        }

        // ========== 4. 处理删除列表（软删除） ==========
        if (ObjectUtil.isNotEmpty(deleteCodes)) {
            List<EmsWorkflowDistributePO> deleteList = workflowDistributeService.listByDistributeCodes(deleteCodeSet);

            if (ObjectUtil.isNotEmpty(deleteList)) {
                List<EmsWorkflowDistributePO> batchDeleteList = new java.util.ArrayList<>();
                for (EmsWorkflowDistributePO po : deleteList) {
                    po.setIsDeleted(true);
                    po.setModifier(user.getUserCode());
                    po.setGmtModified(new Date());
                    batchDeleteList.add(po);
                }
                workflowDistributeService.updateBatchById(batchDeleteList);
            }
        }

        return "成功";
    }

    private String bizKey(String businessType, String organizationCode) {
        return (businessType == null ? "" : businessType) + ":" +
                (organizationCode == null ? "" : organizationCode);
    }

    /**
     * 构建分配冲突的错误提示信息
     *
     * @param businessType     业务类型编码
     * @param organizationName 机构编码
     * @return 错误提示字符串
     */
    private String buildConflictMsg(String businessType, String organizationName) {
        String bizTypeName = businessType;
        BusinessTypeEnum bizTypeEnum = BusinessTypeEnum.getByCode(businessType);
        if (bizTypeEnum != null) {
            bizTypeName = bizTypeEnum.getName();
        }
        return "分配冲突：业务类型【" + bizTypeName + "】+ 机构【" + organizationName + "】已存在分配规则，不可重复分配";
    }
}
