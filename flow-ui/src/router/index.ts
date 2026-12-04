import { createRouter, createWebHistory } from 'vue-router'

// 检测当前部署的 context-path（如 /ems）
const getContextPath = () => {
  const path = window.location.pathname
  const flowUiIndex = path.indexOf('/flow-ui')
  if (flowUiIndex > 0) {
    return path.substring(0, flowUiIndex)
  }
  return ''
}

// 构建完整的 base path：context-path + /flow-ui/
const getBasePath = () => {
  const contextPath = getContextPath()
  return contextPath ? `${contextPath}/flow-ui/` : '/flow-ui/'
}

const router = createRouter({
  // 使用动态检测的 base path，支持不同项目的 context-path
  history: createWebHistory(getBasePath()),
  routes: [
    {
      path: '/',
      redirect: '/workflow/center',
    },
    {
      path: '/workflow/center',
      name: 'WorkflowCenter',
      component: () => import('@/views/workflow/WorkflowCenter.vue'),
      meta: { title: '审批中心' },
    },
    {
      path: '/workflow/definition/list',
      name: 'WorkflowDefinitionList',
      component: () => import('@/views/workflow/WorkflowDefinitionList.vue'),
      meta: { title: '流程定义列表' },
    },
    {
      path: '/workflow/definition/create',
      name: 'WorkflowDefinitionCreate',
      component: () => import('@/views/workflow/WorkflowDefinitionDetail.vue'),
      meta: { title: '创建流程定义' },
    },
    {
      path: '/workflow/definition/edit/:workflowCode',
      name: 'WorkflowDefinitionEdit',
      component: () => import('@/views/workflow/WorkflowDefinitionDetail.vue'),
      meta: { title: '编辑流程定义' },
    },
    {
      path: '/workflow/definition/detail/:workflowCode',
      name: 'WorkflowDefinitionDetail',
      component: () => import('@/views/workflow/WorkflowDefinitionDetail.vue'),
      meta: { title: '流程定义详情' },
    },
    {
      path: '/workflow/graph-designer/create',
      name: 'WorkflowGraphDesignerCreate',
      component: () => import('@/views/workflow/WorkflowGraphDesigner.vue'),
      meta: { title: '创建图驱动流程' },
    },
    {
      path: '/workflow/graph-designer/edit/:workflowCode',
      name: 'WorkflowGraphDesignerEdit',
      component: () => import('@/views/workflow/WorkflowGraphDesigner.vue'),
      meta: { title: '编辑图驱动流程' },
    },
    {
      path: '/workflow/graph-designer/detail/:workflowCode',
      name: 'WorkflowGraphDesignerDetail',
      component: () => import('@/views/workflow/WorkflowGraphDesigner.vue'),
      meta: { title: '图驱动流程详情' },
    },
    {
      path: '/workflow/instance/detail/:instanceCode',
      name: 'WorkflowInstanceDetail',
      component: () => import('@/views/workflow/WorkflowInstanceDetail.vue'),
      meta: { title: '审批详情' },
    },
    {
      path: '/workflow/mock-submit',
      name: 'WorkflowMockSubmit',
      component: () => import('@/views/workflow/WorkflowMockSubmit.vue'),
      meta: { title: '模拟提交' },
    },
      {
          path: '/event/definition',
          name: 'EventDefinitionList',
          component: () => import('@/views/event/EventDefinitionList.vue'),
          meta: {title: '事件定义'},
      },
  ],
})

export default router
