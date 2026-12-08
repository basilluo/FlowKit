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
    value: string
    label: string
}

/** 事件定义 VO */
export interface EventDefinitionVO {
    eventCode: string
    eventName: string
    eventDesc?: string
    beanName?: string
    category: string
    paramSchema?: string
    defaultAsync?: boolean
    defaultTimeout?: number
    defaultRetryTimes?: number
    defaultFailStrategy?: string
    status: string
    builtIn?: boolean
    gmtCreate?: string
    gmtModified?: string
}

/** 事件分类选项（含内置处理器的 beanName 和 paramSchema） */
export interface EventCategoryOption {
    code: string
    desc: string
    builtIn: boolean
    beanName?: string
    paramSchema?: string
}
