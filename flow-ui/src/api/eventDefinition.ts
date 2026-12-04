import axios from 'axios'
import type {PageModel, BaseResult, EventCategoryOption} from '@/types/event'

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

/** 分页查询事件定义列表 */
export async function getEventDefinitionList(params: {
    pageNo: number
    pageSize: number
    eventCode?: string
    eventName?: string
    category?: string
    status?: string
}): Promise<PageModel<any[]>> {
    return http.post('/flow/eventDefinition/list', params) as any
}

/** 获取事件定义详情 */
export async function getEventDefinitionDetail(eventCode: string): Promise<any> {
    return http.post('/flow/eventDefinition/detail', {eventCode}) as any
}

/** 新增事件定义 */
export async function addEventDefinition(data: any): Promise<string> {
    return http.post('/flow/eventDefinition/add', data) as any
}

/** 编辑事件定义 */
export async function editEventDefinition(data: any): Promise<string> {
    return http.post('/flow/eventDefinition/edit', data) as any
}

/** 删除事件定义 */
export async function deleteEventDefinition(eventCode: string): Promise<string> {
    return http.post('/flow/eventDefinition/delete', {eventCode}) as any
}

/** 获取事件分类选项（含内置处理器的 beanName 和 paramSchema） */
export async function getCategoryOptions(): Promise<EventCategoryOption[]> {
    return http.post('/flow/eventDefinition/categoryOptions', {}) as any
}

/** 获取所有启用的事件定义（用于节点事件配置下拉选择） */
export async function getEnabledEventDefinitions(): Promise<any[]> {
    return http.post('/flow/eventDefinition/list', {pageNo: 1, pageSize: 1000, status: 'ENABLED'}) as any
}
