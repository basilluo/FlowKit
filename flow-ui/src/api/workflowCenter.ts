import axios from 'axios'
import type { ApprovalListItem, PageModel, BaseResult } from '@/types/workflowCenter'

// 检测当前部署的 context-path（如 /ems）
const getContextPath = () => {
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
      throw new Error('无法连接到后端服务')
    }
    throw new Error(err.response?.data?.message || err.message || '网络错误')
  },
)

/** 待办事项列表 */
export async function getTodoList(params: { associationCode: string; accountCode: string; pageNo: number; pageSize: number }): Promise<PageModel<ApprovalListItem[]>> {
  return http.post('/flow/center/getWorkflowToDoList', params) as any
}

/** 已办事项列表 */
export async function getDoneList(params: { associationCode: string; accountCode: string; pageNo: number; pageSize: number }): Promise<PageModel<ApprovalListItem[]>> {
  return http.post('/flow/center/getWorkflowDoneList', params) as any
}

/** 抄送我的列表 */
export async function getNotifyList(params: { associationCode: string; accountCode: string; pageNo: number; pageSize: number }): Promise<PageModel<ApprovalListItem[]>> {
  return http.post('/flow/center/getWorkflowNotifyList', params) as any
}

/** 我发起的列表 */
export async function getSubmitList(params: { associationCode: string; accountCode: string; pageNo: number; pageSize: number }): Promise<PageModel<ApprovalListItem[]>> {
  return http.post('/flow/center/getWorkflowSubmitList', params) as any
}

/** 审批通过 */
export async function approveWorkflow(params: { workflowInstanceCode: string; recipientCode: string; approvalAction: string; approvalOpinion?: string; accountCode: string }): Promise<boolean> {
  return http.post('/flow/center/approveOrReject', params) as any
}

/** 提交审批流程 */
export async function submitWorkflow(params: {
  workflowCode?: string
  companyCode: string
  submitUserCode: string
  businessCode: string
  businessType: string
  businessSnapshot?: string
}): Promise<string> {
  return http.post('/flow/center/create', params) as any
}

/** 查询所有工作流实例列表 */
export async function getWorkflowInstanceList(params: {
  associationCode: string
  workflowInstanceCode?: string
  workflowType?: string
  submitUserCode?: string
  submitTimeStart?: string
  submitTimeEnd?: string
  currentApproveUserCode?: string
  pageNo: number
  pageSize: number
}) {
  return http.post('/flow/center/getWorkflowInstanceList', params) as any
}

/** 替换审批人 */
export async function replaceApprovalUser(params: {
  workflowInstanceCode: string
  workflowInstanceNodeCode: string
  oldApproveUserCode: string
  newApproveUserCode: string
}) {
  return http.post('/flow/center/replaceApprovalUser', params) as any
}

/** 审批详情 */
export async function getBusinessDocWorkflowDetail(params: {
  workflowInstanceCode?: string
  businessType?: string
  businessCode?: string
  accountCode?: string
}) {
  return http.post('/flow/center/getBusinessDocWorkflowDetail', params) as any
}
