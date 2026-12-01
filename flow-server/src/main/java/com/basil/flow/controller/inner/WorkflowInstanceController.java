package com.basil.flow.controller.inner;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.basil.flow.common.base.exception.AppException;
import com.basil.flow.common.base.exception.BusinessAssert;
import com.basil.flow.common.base.model.BaseResult;
import com.basil.flow.common.base.web.BaseController;
import com.basil.flow.api.dto.PageResult;
import com.basil.flow.api.dto.WorkflowInstanceCreateDTO;
import com.basil.flow.api.dto.WorkflowInstanceDTO;
import com.basil.flow.api.dto.WorkflowNodeProgressDTO;
import com.basil.flow.common.enums.FlowErrorEnum;
import com.basil.flow.common.enums.WorkflowStatusEnum;
import com.basil.flow.core.SerialWorkflowEngine;
import com.basil.flow.model.WorkflowNodeDTO;
import com.basil.flow.model.WorkflowSnapshotDTO;
import com.basil.flow.model.dto.WorkflowApprovalListParamDTO;
import com.basil.flow.model.po.EmsWorkflowDistributePO;
import com.basil.flow.model.po.EmsWorkflowInstanceNodePO;
import com.basil.flow.model.po.EmsWorkflowInstancePO;
import com.basil.flow.model.po.EmsWorkflowPO;
import com.basil.flow.service.workflow.EmsWorkflowDistributeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceNodeService;
import com.basil.flow.service.workflow.EmsWorkflowInstanceService;
import com.basil.flow.service.workflow.EmsWorkflowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工作流实例管理 — 供业务方通过 SDK（Feign）远程调用
 */
@Slf4j
@RestController
@RequestMapping("/inner/instance")
public class WorkflowInstanceController extends BaseController {

    @Resource
    private SerialWorkflowEngine workflowEngine;
    @Resource
    private EmsWorkflowService workflowService;
    @Resource
    private EmsWorkflowInstanceService workflowInstanceService;
    @Resource
    private EmsWorkflowInstanceNodeService workflowInstanceNodeService;
    @Resource
    private EmsWorkflowDistributeService workflowDistributeService;

    /**
     * 创建工作流实例并启动
     *
     * @param createDTO 创建参数
     * @return 审批实例编码
     */
    @PostMapping("/create")
    public BaseResult<String> createInstance(@RequestBody WorkflowInstanceCreateDTO createDTO) {
        log.info("创建工作流实例:{}", createDTO);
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
        log.info("创建工作流实例成功:instanceCode={}", instanceCode);
        return success(instanceCode);
    }

    /**
     * 查询实例详情（含节点进度）
     *
     * @param instanceCode 实例编码
     * @return 实例详情
     */
    @GetMapping("/{instanceCode}")
    public BaseResult<WorkflowInstanceDTO> getInstance(@PathVariable("instanceCode") String instanceCode) {
        EmsWorkflowInstancePO instancePO = workflowInstanceService.getByInstanceCode(instanceCode);
        if (instancePO == null) {
            throw new AppException(FlowErrorEnum.DATA_NOT_EXIST);
        }
        return success(toDTO(instancePO));
    }

    /**
     * 根据业务编码查询最新工作流实例
     *
     * @param businessCode 业务编码
     * @return 实例详情
     */
    @GetMapping("/byBusinessCode")
    public BaseResult<WorkflowInstanceDTO> getByBusinessCode(@RequestParam("businessCode") String businessCode) {
        List<EmsWorkflowInstancePO> instanceList = workflowInstanceService.listByBusinessCode(businessCode);
        if (ObjectUtil.isEmpty(instanceList)) {
            throw new AppException(FlowErrorEnum.DATA_NOT_EXIST);
        }
        // 返回最新的实例
        instanceList.sort(Comparator.comparing(EmsWorkflowInstancePO::getId).reversed());
        return success(toDTO(instanceList.get(0)));
    }

    /**
     * 查询我发起的审批列表
     */
    @GetMapping("/my")
    public BaseResult<PageResult<WorkflowInstanceDTO>> getMyInstances(
            @RequestParam("associationCode") String associationCode,
            @RequestParam("accountCode") String accountCode,
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize) {
        WorkflowApprovalListParamDTO paramDTO = new WorkflowApprovalListParamDTO();
        paramDTO.setOrganizationCode(associationCode);
        paramDTO.setSubmitUserCode(accountCode);
        paramDTO.setPageNo(pageNo);
        paramDTO.setPageSize(pageSize);
        com.baomidou.mybatisplus.core.metadata.IPage<EmsWorkflowInstancePO> pageResult =
                workflowInstanceService.getListBySubmitUser(paramDTO);
        List<WorkflowInstanceDTO> dtoList = pageResult.getRecords().stream()
                .map(this::toSimpleDTO)
                .collect(Collectors.toList());
        PageResult<WorkflowInstanceDTO> page = new PageResult<>(
                dtoList, pageResult.getTotal(), pageNo, pageSize);
        return success(page);
    }

    // ========== 内部转换方法 ==========

    private WorkflowInstanceDTO toDTO(EmsWorkflowInstancePO po) {
        WorkflowInstanceDTO dto = toSimpleDTO(po);
        // 解析快照得到节点进度
        if (ObjectUtil.isNotEmpty(po.getWorkflowSnapshot())) {
            try {
                WorkflowSnapshotDTO snapshot = JSONUtil.toBean(po.getWorkflowSnapshot(), WorkflowSnapshotDTO.class);
                List<EmsWorkflowInstanceNodePO> nodePOList = workflowInstanceNodeService.getByInstanceCode(po.getWorkflowInstanceCode());
                Map<String, Integer> nodeStatusMap = nodePOList.stream()
                        .collect(Collectors.toMap(EmsWorkflowInstanceNodePO::getWorkflowNodeCode,
                                EmsWorkflowInstanceNodePO::getNodeStatus, (a, b) -> b));

                List<WorkflowNodeProgressDTO> progressList = new ArrayList<>();
                if (snapshot.getWorkflowNodeList() != null) {
                    for (WorkflowNodeDTO nodeDTO : snapshot.getWorkflowNodeList()) {
                        WorkflowNodeProgressDTO progress = new WorkflowNodeProgressDTO();
                        progress.setWorkflowNodeCode(nodeDTO.getWorkflowNodeCode());
                        progress.setWorkflowNodeName(nodeDTO.getWorkflowNodeName());
                        progress.setNodeType(nodeDTO.getNodeType());
                        progress.setSerialNum(nodeDTO.getSerialNum());
                        Integer nodeStatus = nodeStatusMap.get(nodeDTO.getWorkflowNodeCode());
                        progress.setNodeStatus(nodeStatus);
                        progress.setNodeStatusDesc(nodeStatus != null
                                ? WorkflowStatusEnum.getByCode(nodeStatus) != null
                                ? WorkflowStatusEnum.getByCode(nodeStatus).getDesc() : ""
                                : WorkflowStatusEnum.PENDING.getDesc());
                        progressList.add(progress);
                    }
                }
                dto.setNodeProgressList(progressList);
            } catch (Exception e) {
                log.warn("解析工作流快照失败:instanceCode={}", po.getWorkflowInstanceCode(), e);
            }
        }
        return dto;
    }

    private WorkflowInstanceDTO toSimpleDTO(EmsWorkflowInstancePO po) {
        WorkflowInstanceDTO dto = new WorkflowInstanceDTO();
        dto.setWorkflowInstanceCode(po.getWorkflowInstanceCode());
        dto.setWorkflowCode(po.getWorkflowCode());
        dto.setAssociationCode(po.getAssociationCode());
        dto.setSubmitUserCode(po.getSubmitUserCode());
        dto.setBusinessCode(po.getBusinessCode());
        dto.setBusinessType(po.getBusinessType());
        dto.setStatus(po.getStatus());
        if (po.getStatus() != null) {
            WorkflowStatusEnum statusEnum = WorkflowStatusEnum.getByCode(po.getStatus());
            dto.setStatusDesc(statusEnum != null ? statusEnum.getDesc() : "");
        }
        dto.setBeginTime(po.getBeginTime());
        dto.setEndTime(po.getEndTime());
        dto.setBusinessSnapshot(po.getBusinessSnapshot());
        dto.setDescription(po.getDescription());
        return dto;
    }
}
