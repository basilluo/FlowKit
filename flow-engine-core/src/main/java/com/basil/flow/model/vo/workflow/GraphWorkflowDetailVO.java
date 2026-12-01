package com.basil.flow.model.vo.workflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 图引擎流程模板详情响应体
 *
 * @author luole
 */
@Data
public class GraphWorkflowDetailVO {

    /**
     * 流程编码
     */
    private String workflowCode;

    /**
     * 流程名称
     */
    private String workflowName;

    /**
     * 状态 1=启用 0=禁用
     */
    private Integer status;

    /**
     * 描述
     */
    private String description;

    /**
     * 引擎类型（固定为1）
     */
    private Integer engineType = 1;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtCreate;

    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date gmtModified;

    /**
     * 节点列表
     */
    private List<GraphWorkflowNodeVO> nodeList;

    /**
     * 连线列表
     */
    private List<GraphWorkflowEdgeVO> edgeList;
}
