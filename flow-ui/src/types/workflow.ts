// ====== 通用类型 ======

export interface BaseResult<T> {
  success: boolean
  data: T
  message: string
}

export interface PageModel<T> {
  list: T
  totalCount: number
}

export interface EnumOption {
  value: string | number
  label: string
}

// ====== 引擎类型 ======

export enum WorkflowEngineType {
  SERIAL = 0, // 序列号驱动
  GRAPH = 1, // 图驱动
}

// ====== 图驱动流程设计类型 ======

/** 节点类型 */
export enum GraphNodeType {
  START = 3, // 开始节点
  END = 4, // 结束节点
  APPROVAL = 0, // 审批节点
  NOTIFY = 1, // 抄送节点
  LOGIC = 2, // 条件分支逻辑节点
}

/** 画布节点 */
export interface CanvasNode {
  id: string
  type: GraphNodeType
  name: string
  x: number
  y: number
  data?: {
    approvalMethod?: number
    recipientType?: number
    recipientList?: NodeRecipient[]
    branches?: NodeBranch[] // 条件分支节点的分支配置
    conditionGroups?: GraphConditionGroup[] // 节点条件组
  }
}

/** 节点接收者 */
export interface NodeRecipient {
  approvalRuleType: string
  paramType: number
  paramValue: string[]
  paramLabelMap?: Record<string, string>
}

/** 节点分支（条件分支节点使用） */
export interface NodeBranch {
  branchId: string // 前端唯一标识，用于关联连线
  branchName: string
  branchType: 'CONDITION' | 'ELSE'
  conditionGroupCode?: string
  conditionGroup?: GraphConditionGroup // 条件组（单个）
  targetNodeId?: string // 连接的目标节点ID
  sortOrder: number
}

/** 画布连线 */
export interface CanvasEdge {
  id: string
  sourceNodeId: string
  targetNodeId: string
  sourceHandle?: string // 分支编码（用于条件分支节点的多出口）
}

/** 条件组 */
export interface GraphConditionGroup {
  groupCode?: string
  parentGroupCode?: string
  logicType: string
  groupName?: string
  description?: string
  enabled: boolean
  itemList: GraphConditionItem[]
  childGroups?: GraphConditionGroup[]
}

/** 条件项 */
export interface GraphConditionItem {
  itemCode?: number
  leftValueType: string
  leftConstantCode?: string
  leftParameterCode?: string
  operatorCode: string
  rightValueType?: string
  rightLiteralValue?: string
  description?: string
  enabled: boolean
  sortOrder?: number
}

// ====== 列表 VO ======

export interface WorkflowTemplateListVO {
  workflowCode: string
  workflowName: string
  isDefault: boolean
  status: number
  engineType?: number // 引擎类型：0-序列号驱动，1-图驱动
  description: string
  creator: string
  gmtCreate: string
  gmtModified: string
}

// ====== 详情 VO ======

export interface WorkflowTemplateDetailVO {
  workflowCode: string
  workflowName: string
  isDefault: boolean
  status: number
  description: string
  creator: string
  gmtCreate: string
  gmtModified: string
  nodeList: WorkflowNodeVO[]
  distributeList: WorkflowDistributeVO[]
}

// ====== 节点 VO ======

export interface WorkflowNodeVO {
  workflowNodeCode: string
  workflowNodeName: string
  serialNum: number
  approvalMethod: number
  nodeType: number
  recipientType: number
  recipientList: WorkflowNodeRecipientVO[]
  conditionGroup?: ConditionGroupVO
}

// ====== 接收者 VO ======

export interface WorkflowNodeRecipientVO {
  workflowNodeRecipientCode: string
  ruleCode: string
  approvalRuleType: string
  paramType: number
  paramList: WorkflowNodeRecipientParamVO[]
}

export interface WorkflowNodeRecipientParamVO {
  paramValue: string
  paramValueDesc: string
}

// ====== 分配规则 VO ======

export interface WorkflowDistributeVO {
  businessType: string
  organizationCode: string
}

// ====== 新增请求 DO ======

export interface WorkflowTemplateAddDO {
  workflowName: string
  isDefault: boolean
  status: number
  description?: string
  nodeList: WorkflowNodeAddDO[]
  distributeList?: WorkflowDistributeAddDO[]
}

export interface WorkflowNodeAddDO {
  workflowNodeName: string
  serialNum: number
  approvalMethod: number
  nodeType: number
  recipientType?: number
  recipientList?: WorkflowNodeRecipientAddDO[]
  conditionGroup?: ConditionGroupVO
}

export interface WorkflowNodeRecipientAddDO {
  approvalRuleType: string
  paramType?: number
  paramValueList?: string[]
}

export interface WorkflowDistributeAddDO {
  businessType: string
  workflowCode: string
  organizationCode: string
  isEnabled?: boolean
}

// ====== 编辑请求 DO ======

export interface WorkflowTemplateEditDO extends WorkflowTemplateAddDO {
  workflowCode: string
  nodeList: WorkflowNodeEditDO[]
}

export interface WorkflowNodeEditDO extends WorkflowNodeAddDO {
  workflowNodeCode?: string
  recipientList?: WorkflowNodeRecipientEditDO[]
  conditionGroup?: ConditionGroupVO
}

export interface WorkflowNodeRecipientEditDO extends WorkflowNodeRecipientAddDO {
  workflowNodeRecipientCode?: string
}

// ====== 下拉 VO ======

export interface WorkflowSimpleVO {
  workflowCode: string
  workflowName: string
  status: number
}

export interface WorkflowApprovalRuleListVO {
  approvalRuleCode: string
  approvalRuleName: string
}

// ====== 条件定义 ======

export interface ConditionLeftValueOption {
  code: string
  name: string
  type: string
  fieldType: string
  typeLabel: string
}

export interface OperatorOption {
  code: string
  name: string
  symbol: string
}

export interface ConditionItemVO {
  itemCode?: number
  leftValueType: string
  leftConstantCode?: string
  leftParameterCode?: string
  operatorCode: string
  rightValueType?: string
  rightLiteralValue?: string
  description?: string
  sortOrder?: number
}

export interface ConditionGroupVO {
  groupCode?: string
  parentGroupCode?: string
  logicType: string
  groupName?: string
  description?: string
  isImplicit?: boolean
  sortOrder?: number
  itemList: ConditionItemVO[]
  childGroups: ConditionGroupVO[]
}
