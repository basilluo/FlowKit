export interface ApprovalListItem {
  workflowInstanceCode: string
  workflowCode: string
  workflowName: string
  status: number
  submitUserName: string
  createTime: string
  dealTime: string
  recipientCode: string
  businessCode: string
  businessType: string
}

export interface SimpleAccount {
  accountCode: string
  accountName: string
}

export interface WorkflowInstanceVO {
  workflowInstanceCode: string
  workflowName: string
  workflowType: string
  businessType: string
  submitTime: string
  submitUserName: string
  submitUserCode: string
  workflowInstanceStatus: number
  workflowInstanceNodeCode: string
  currentDealUser: SimpleAccount[]
  waitTime: string
}

export interface PageModel<T> {
  list: T
  totalCount: number
}

export interface BaseResult<T> {
  success: boolean
  data: T
  message: string
}

export const WorkflowStatusMap: Record<number, string> = {
  0: '已提交',
  1: '处理中',
  2: '已审批通过',
  3: '已挂起',
  4: '已失效',
  5: '待处理',
  6: '系统代审批通过',
  '-1': '已驳回',
  9: '已结束',
}

export const ApprovalActionMap = {
  APPROVE: '通过',
  REJECT: '驳回',
}
