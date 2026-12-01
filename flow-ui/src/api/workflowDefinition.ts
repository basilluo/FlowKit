import axios from 'axios'
import type {
  WorkflowTemplateListVO,
  WorkflowTemplateDetailVO,
  WorkflowTemplateAddDO,
  WorkflowTemplateEditDO,
  WorkflowSimpleVO,
  WorkflowApprovalRuleListVO,
  EnumOption,
  PageModel,
  BaseResult,
} from '@/types/workflow'

// 检测当前部署的 context-path（如 /ems）
const getContextPath = () => {
  // 从当前页面的 URL 中提取 context-path
  // 例如：http://localhost:8363/ems/flow-ui/ -> /ems
  const path = window.location.pathname
  const flowUiIndex = path.indexOf('/flow-ui')
  if (flowUiIndex > 0) {
    return path.substring(0, flowUiIndex)
  }
  return ''
}

const http = axios.create({
  timeout: 15000,
  baseURL: getContextPath(),
})

http.interceptors.response.use(
  (res) => {
    const data = res.data
    if (data.success) return data.data
    throw new Error(data.message || '请求失败')
  },
  (err) => {
    if (err.code === 'ECONNREFUSED' || err.message?.includes('ECONNREFUSED')) {
      throw new Error('无法连接到后端服务，请确认后端已启动')
    }
    if (err.code === 'ECONNABORTED') {
      throw new Error('请求超时，请稍后重试')
    }
    throw new Error(err.response?.data?.message || err.message || '网络错误')
  },
)

/** 分页查询流程模板列表 */
export async function listWorkflowTemplates(params: {
  workflowName?: string
  status?: number
  businessType?: string
  pageNo: number
  pageSize: number
}): Promise<PageModel<WorkflowTemplateListVO[]>> {
  return http.post('/flow/workflowManager/list', params) as any
}

/** 获取流程模板详情 */
export async function getWorkflowTemplateDetail(workflowCode: string): Promise<WorkflowTemplateDetailVO> {
  return http.post('/flow/workflowManager/detail', { workflowCode }) as any
}

/** 新增流程模板 */
export async function addWorkflowTemplate(data: WorkflowTemplateAddDO): Promise<string> {
  return http.post('/flow/workflowManager/add', data) as any
}

/** 编辑流程模板 */
export async function editWorkflowTemplate(data: WorkflowTemplateEditDO): Promise<string> {
  return http.post('/flow/workflowManager/edit', data) as any
}

/** 删除流程模板 */
export async function deleteWorkflowTemplate(workflowCode: string): Promise<string> {
  return http.post('/flow/workflowManager/delete', { workflowCode }) as any
}

/** 启用/禁用流程模板 */
export async function changeWorkflowTemplateStatus(workflowCode: string, status: number): Promise<string> {
  return http.post('/flow/workflowManager/changeStatus', { workflowCode, status }) as any
}

/** 复制流程模板 */
export async function copyWorkflowTemplate(data: {
  sourceWorkflowCode: string
  newWorkflowName: string
}): Promise<string> {
  return http.post('/flow/workflowManager/copy', data) as any
}

/** 简易下拉列表 */
export async function getWorkflowSimpleList(): Promise<WorkflowSimpleVO[]> {
  return http.post('/flow/workflowManager/simpleList', {}) as any
}

/** 业务类型枚举选项 */
export async function getBusinessTypeOptions(): Promise<EnumOption[]> {
  return http.post('/flow/workflowManager/businessTypeOptions', {}) as any
}

/** 审批规则枚举列表 */
export async function getApprovalRuleList(): Promise<WorkflowApprovalRuleListVO[]> {
  return http.post('/flow/workflowManager/workflowApprovalRuleList', {}) as any
}

/** 条件左值下拉选项 */
export async function getConditionLeftValueOptions(): Promise<any[]> {
  return http.post('/flow/workflowManager/conditionLeftValueOptions', {}) as any
}

/** 操作符选项（暂时使用固定值） */
export async function getOperatorOptions(): Promise<any[]> {
  // 操作符可以后续添加接口，目前前端固定
  return []
}

// ==================== 图引擎流程接口 ====================

/** 图引擎-新增流程模板 */
export async function graphAddWorkflowTemplate(data: any): Promise<string> {
  return http.post('/flow/workflowManager/graph/add', data) as any
}

/** 图引擎-编辑流程模板 */
export async function graphEditWorkflowTemplate(data: any): Promise<string> {
  return http.post('/flow/workflowManager/graph/edit', data) as any
}

/** 图引擎-流程详情 */
export async function graphGetWorkflowDetail(workflowCode: string): Promise<any> {
  return http.post('/flow/workflowManager/graph/detail', { workflowCode }) as any
}
