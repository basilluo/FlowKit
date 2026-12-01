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
    if (err.code === 'ECONNREFUSED' || err.message?.includes('ECONNREFUSED')) {
      throw new Error('无法连接到后端服务，请确认后端已启动')
    }
    if (err.code === 'ECONNABORTED') {
      throw new Error('请求超时，请稍后重试')
    }
    throw new Error(err.response?.data?.message || err.message || '网络错误')
  },
)

export interface BaseResult<T> {
  success: boolean
  data: T
  message: string
}

export interface PageModel<T> {
  list: T
  totalCount: number
  pageNo: number
  pageSize: number
}

/** 分配规则查询参数 */
export interface DistributeQueryParams {
  workflowCode?: string
  businessType?: string
  organizationCode?: string
  pageNo: number
  pageSize: number
}

/** 分配规则列表项 */
export interface DistributeListItem {
  distributeCode?: string
  workflowCode: string
  workflowName?: string
  businessType: string
  organizationCode: string
  isEnabled: boolean
  creator?: string
  gmtCreate?: string
  gmtModified?: string
}

/** 新增分配规则 */
export interface DistributeAddItem {
  workflowCode: string
  businessType: string
  organizationCode: string
  isEnabled: boolean
}

/** 修改分配规则 */
export interface DistributeUpdateItem {
  distributeCode: string
  workflowCode: string
  businessType: string
  organizationCode: string
  isEnabled: boolean
}

/** 批量保存请求体 */
export interface DistributeBatchSaveRequest {
  addDistributeList: DistributeAddItem[]
  updateDistributeList: DistributeUpdateItem[]
  deleteDistributeList: string[]
}

/** 查询分配规则列表 */
export async function listDistributeRules(params: DistributeQueryParams): Promise<PageModel<DistributeListItem[]>> {
  return http.post('/flow/workflowDistribute/list', params) as any
}

/** 批量保存分配规则 */
export async function batchSaveDistributeRules(data: DistributeBatchSaveRequest): Promise<string> {
  return http.post('/flow/workflowDistribute/batchSave', data) as any
}

/** 组织机构 */
export interface OrganizationDTO {
  orgCode: string
  orgName: string
  parentOrgCode?: string
  level?: number
  orgType?: string
  status?: number
  leaderAccountCode?: string
}

/** 查询组织机构列表 */
export async function listOrganizations(): Promise<OrganizationDTO[]> {
  return http.get('/flow/inner/organization/list') as any
}
