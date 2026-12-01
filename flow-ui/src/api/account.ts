import axios from 'axios'

export interface AccountDTO {
  accountCode: string
  employeeName: string
}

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

/** 获取可选的用户列表 */
export function getAccountList() {
  return http.get<AccountDTO[]>('/flow/account/list') as any
}
