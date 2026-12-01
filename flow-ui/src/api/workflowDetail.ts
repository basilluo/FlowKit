import axios from 'axios'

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
    throw new Error(err.response?.data?.message || err.message || '网络错误')
  },
)

export interface WorkflowInstanceDetail {
  submitUser: string
  submitEmployeeId: string
  submitTime: string
  workflowInstanceStatus: number
  workflowInstanceCode: string
  businessType: string
  businessCode: string
  businessDocDetail: string
  workflowInstanceDesc: string
  workflowRecordNodeVOList: WorkflowRecordNode[]
}

export interface WorkflowRecordNode {
  workflowInstanceCode: string
  workflowNodeCode: string
  workflowNodeType: number
  approvalMethod: number
  workflowNodeName: string
  workflowNodeStatus: number
  businessType: string | null
  nodeArriveTime: string
  nodeDealTime: string
  nodeApproveVOList: WorkflowNodeApproval[]
}

export interface WorkflowNodeApproval {
  workflowNodeApprovalUserCode: string
  workflowNodeApprovalUserName: string
  status: number
  approvalMethod: number
  arriveTime: string
  workflowNodeApprovalTime: string
  workflowNodeApprovalRemark: string
}

/** 获取审批实例详情 */
export async function getInstanceDetail(params: { workflowInstanceCode: string; accountCode: string }): Promise<WorkflowInstanceDetail> {
  return http.post('/flow/center/getBusinessDocWorkflowDetail', params) as any
}
