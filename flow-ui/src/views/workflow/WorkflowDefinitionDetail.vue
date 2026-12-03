<template>
  <div class="workflow-definition-detail">
    <el-page-header @back="goBack">
      <template #content>
        <span class="page-title">{{ pageTitle }}</span>
      </template>
      <template #extra v-if="mode === 'view'">
        <el-button type="primary" size="small" @click="enterEdit">编辑</el-button>
      </template>
      <template #extra v-else>
        <el-button @click="goBack">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-page-header>

    <div class="page-card" v-loading="loading">
      <!-- 查看模式 -->
      <template v-if="mode === 'view' && detail">
        <div class="detail-section">
          <div class="section-title">基本信息</div>
          <div class="detail-item">
            <div class="label">流程编码</div>
            <div class="value">{{ detail.workflowCode }}</div>
          </div>
          <div class="detail-item">
            <div class="label">流程名称</div>
            <div class="value">{{ detail.workflowName }}</div>
          </div>
          <div class="detail-item">
            <div class="label">引擎类型</div>
            <div class="value">{{ detail.engineType === 1 ? '图驱动' : '序列号驱动' }}</div>
          </div>
          <div class="detail-item">
            <div class="label">是否默认</div>
            <div class="value">{{ detail.isDefault ? '是' : '否' }}</div>
          </div>
          <div class="detail-item">
            <div class="label">状态</div>
            <div class="value">{{ statusLabel(detail.status) }}</div>
          </div>
          <div class="detail-item">
            <div class="label">描述</div>
            <div class="value">{{ detail.description || '-' }}</div>
          </div>
          <div class="detail-item">
            <div class="label">创建人</div>
            <div class="value">{{ detail.creator || '-' }}</div>
          </div>
          <div class="detail-item">
            <div class="label">创建时间</div>
            <div class="value">{{ detail.gmtCreate || '-' }}</div>
          </div>
          <div class="detail-item">
            <div class="label">修改时间</div>
            <div class="value">{{ detail.gmtModified || '-' }}</div>
          </div>
        </div>

        <div class="detail-section">
          <div class="section-title">流程节点（{{ (detail.nodeList || []).length }}）</div>
          <div v-if="detail.nodeList && detail.nodeList.length">
            <el-card
              v-for="n in detail.nodeList"
              :key="n.workflowNodeCode"
              shadow="never"
              style="margin-bottom: 8px"
            >
              <div style="font-weight: 600; margin-bottom: 6px">
                节点 {{ n.serialNum }}：{{ n.workflowNodeName }}
              </div>
              <div class="detail-item">
                <div class="label">节点类型</div>
                <div class="value">{{ nodeTypeLabel(n.nodeType) }}</div>
              </div>
              <div class="detail-item">
                <div class="label">审批方式</div>
                <div class="value">{{ approvalMethodLabel(n.approvalMethod) }}</div>
              </div>
              <div class="detail-item">
                <div class="label">接收类型</div>
                <div class="value">{{ recipientTypeLabel(n.recipientType) || '-' }}</div>
              </div>
              <div v-if="n.recipientList && n.recipientList.length" style="margin-top: 6px">
                <div style="color: #909399; font-size: 12px">接收人列表：</div>
                <div
                  v-for="(r, ridx) in n.recipientList"
                  :key="r.ruleCode || ridx"
                  style="font-size: 12px; color: #606266; line-height: 1.6"
                >
                  · 审批规则：{{ ruleTypeLabel(r.approvalRuleType) }} · 数据类型：{{
                    paramTypeLabel(r.paramType)
                  }}
                  · {{ formatRecipientParam(r) }}
                </div>
              </div>
              <div style="margin-top: 8px">
                <el-button type="primary" link size="small" @click="openConditionDrawer(n, 'view')">
                  审批条件
                  <el-badge
                    v-if="n.conditionGroup"
                    value="1"
                    style="margin-left: 4px"
                  />
                </el-button>
              </div>
            </el-card>
          </div>
          <div class="empty-block" v-else>暂无节点</div>
        </div>
      </template>

      <div class="empty-block" v-else-if="mode === 'view' && !loading && !detail">无数据</div>

      <!-- 编辑/新增模式 -->
      <el-form v-if="!isReadonly" :model="form" label-width="110px" size="default">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="流程名称" required>
              <el-input
                v-model="form.workflowName"
                placeholder="请输入流程名称"
                maxlength="50"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="引擎类型" required>
              <el-select v-model="form.engineType" style="width: 180px">
                <el-option label="序列号驱动" :value="0" />
                <el-option label="图驱动" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="4">
            <el-form-item label="是否默认">
              <el-switch v-model="form.isDefault" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 180px">
                <el-option
                  v-for="s in STATUS_OPTIONS"
                  :key="s.value"
                  :label="s.label"
                  :value="s.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="请输入描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-divider content-position="left">流程节点</el-divider>
        <div class="node-list">
          <div class="node-item" v-for="(node, idx) in form.nodeList" :key="idx">
            <div class="node-header">
              <div class="node-title">节点 {{ node.serialNum }}</div>
              <el-button type="danger" link size="small" @click="removeNode(idx)">删除节点</el-button>
            </div>
            <el-row :gutter="12">
              <el-col :span="4">
                <el-form-item label="节点序号" required>
                  <el-input
                    v-model="node.serialNum"
                    placeholder="序号"
                    @input="formatSerialNum(node)"
                    maxlength="3"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="节点名称" required>
                  <el-input
                    v-model="node.workflowNodeName"
                    placeholder="请输入节点名称"
                    maxlength="50"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="5">
                <el-form-item label="节点类型" required>
                  <el-select v-model="node.nodeType" style="width: 180px" @change="handleNodeTypeChange(node)">
                    <el-option
                      v-for="n in NODE_TYPE_OPTIONS"
                      :key="n.value"
                      :label="n.label"
                      :value="n.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="5">
                <el-form-item label="审批方式" required>
                  <el-select v-model="node.approvalMethod" style="width: 180px">
                    <el-option
                      v-for="a in APPROVAL_METHOD_OPTIONS"
                      :key="a.value"
                      :label="a.label"
                      :value="a.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="4">
                <el-form-item label="接收类型">
                  <el-select v-model="node.recipientType" style="width: 180px" clearable>
                    <el-option
                      v-for="r in RECIPIENT_TYPE_OPTIONS"
                      :key="r.value"
                      :label="r.label"
                      :value="r.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <div class="recipient-list">
              <div
                style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px"
              >
                <span style="color: #606266; font-size: 13px">接收者规则</span>
                <el-button type="primary" link size="small" @click="addRecipient(node)">
                  + 添加接收人
                </el-button>
              </div>
              <div class="recipient-item" v-for="(r, ridx) in node.recipientList" :key="ridx">
                <el-select v-model="r.approvalRuleType" style="width: 180px" placeholder="审批规则">
                  <el-option
                    v-for="rt in approvalRuleOptions"
                    :key="rt.value"
                    :label="rt.label"
                    :value="rt.value"
                  />
                </el-select>
                <el-select v-model="r.paramType" style="width: 140px" placeholder="数据类型">
                  <el-option
                    v-for="pt in PARAM_TYPE_OPTIONS"
                    :key="pt.value"
                    :label="pt.label"
                    :value="pt.value"
                  />
                </el-select>
                <el-select
                  v-model="r.paramValue"
                  multiple
                  filterable
                  collapse-tags
                  collapse-tags-tooltip
                  :loading="accountLoading"
                  placeholder="请选择人员"
                  style="flex: 1; min-width: 220px"
                >
                  <el-option
                    v-for="opt in accountOptions"
                    :key="opt.value"
                    :label="opt.label"
                    :value="opt.value"
                  />
                </el-select>
                <el-button type="danger" link @click="removeRecipient(node, ridx)">删除</el-button>
              </div>
              <div
                class="empty-block"
                v-if="!node.recipientList || node.recipientList.length === 0"
              >
                暂未配置接收人
              </div>
            </div>

            <!-- 审批条件按钮 -->
            <div style="margin-top: 12px">
              <el-button type="primary" plain size="small" @click="openConditionDrawer(node, 'edit')">
                审批条件
                <el-badge
                  v-if="node.conditionGroup"
                  value="1"
                  style="margin-left: 4px"
                />
              </el-button>
            </div>
          </div>
          <div class="empty-block" v-if="!form.nodeList || form.nodeList.length === 0">
            暂无节点，请点击下方按钮添加
          </div>
        </div>
        <el-button type="primary" plain style="margin-top: 12px" @click="addNode">
          + 添加节点
        </el-button>
      </el-form>
    </div>

    <!-- 审批条件抽屉 -->
    <el-drawer
      v-model="conditionDrawer_visible"
      :title="conditionDrawer_title"
      direction="rtl"
      size="500px"
      :close-on-click-modal="false"
    >
      <div v-if="conditionDrawer_mode === 'view' && conditionDrawer_nodeData">
        <div v-if="conditionDrawer_nodeData.conditionGroup">
          <div
            style="margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px"
          >
            <div style="font-weight: 600; margin-bottom: 8px">
              条件组：{{ conditionDrawer_nodeData.conditionGroup.logicType }}
              <span v-if="conditionDrawer_nodeData.conditionGroup.groupName" style="color: #909399; font-weight: normal">
                （{{ conditionDrawer_nodeData.conditionGroup.groupName }}）
              </span>
            </div>
            <div v-if="conditionDrawer_nodeData.conditionGroup.itemList && conditionDrawer_nodeData.conditionGroup.itemList.length">
              <div
                v-for="(item, iidx) in conditionDrawer_nodeData.conditionGroup.itemList"
                :key="iidx"
                style="font-size: 13px; color: #606266; line-height: 1.8"
              >
                · {{ formatConditionItem(item) }}
              </div>
            </div>
            <div v-else style="color: #c0c4cc; font-size: 12px">暂无条件</div>
          </div>
        </div>
        <div v-else class="empty-block">暂未配置条件</div>
      </div>
      <div v-else-if="conditionDrawer_mode === 'edit' && conditionDrawer_nodeData">
        <ConditionDefinition
          v-model="conditionDrawer_nodeData.conditionGroupList"
          :left-value-options="leftValueOptions"
          :operator-options="operatorOptions"
        />
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getWorkflowTemplateDetail,
  addWorkflowTemplate,
  editWorkflowTemplate,
  getBusinessTypeOptions,
  getApprovalRuleList,
  getConditionLeftValueOptions,
  getOperatorOptions,
} from '@/api/workflowDefinition'
import { getAccountList } from '@/api/account'
import type {
  WorkflowTemplateDetailVO,
  WorkflowNodeVO,
  WorkflowNodeRecipientVO,
  EnumOption,
  ConditionLeftValueOption,
  OperatorOption,
} from '@/types/workflow'
import ConditionDefinition from '@/components/ConditionDefinition.vue'

const route = useRoute()
const router = useRouter()

// 枚举选项
const STATUS_OPTIONS = [
  { value: 1, label: '启用' },
  { value: 0, label: '禁用' },
]
const NODE_TYPE_OPTIONS = [
  { value: 0, label: '审批' },
  { value: 1, label: '抄送' },
  { value: 3, label: '开始' },
  { value: 4, label: '结束' },
]
const APPROVAL_METHOD_OPTIONS = [
  { value: 1, label: '或签（任意一人审批）' },
  { value: 2, label: '会签（全部人审批）' },
]
const RECIPIENT_TYPE_OPTIONS = [
  { value: 1, label: '人工审批' },
  { value: 2, label: '自动通过' },
]
const PARAM_TYPE_OPTIONS = [{ value: 0, label: '人员' }]

// 模式
const mode = ref<'view' | 'edit' | 'new'>('view')

const isReadonly = computed(() => mode.value === 'view')
const pageTitle = computed(() => {
  if (mode.value === 'new') return '新增审批流程模板'
  if (mode.value === 'edit') return '编辑审批流程模板'
  return '审批流程模板详情'
})

// 状态
const loading = ref(false)
const saving = ref(false)
const detail = ref<WorkflowTemplateDetailVO | null>(null)

// 条件抽屉状态
const conditionDrawer_visible = ref(false)
const conditionDrawer_mode = ref<'view' | 'edit'>('view')
const conditionDrawer_title = ref('审批条件')
const conditionDrawer_nodeData = ref<any>(null)

// 表单（编辑/新增模式）
interface FormNodeRecipient {
  workflowNodeRecipientCode: string | null
  approvalRuleType: string
  paramType: number
  paramValue: string[]
  paramLabelMap: Record<string, string>
}

interface ConditionItem {
  leftValueType: string
  leftConstantCode?: string
  leftParameterCode?: string
  operatorCode: string
  rightValueType?: string
  rightLiteralValue?: string
  description?: string
  sortOrder?: number
}

interface ConditionGroup {
  logicType: string
  groupName?: string
  itemList: ConditionItem[]
  childGroups: ConditionGroup[]
}

interface FormNode {
  workflowNodeCode: string
  workflowNodeName: string
  serialNum: number
  approvalMethod: number
  nodeType: number
  recipientType: number
  recipientList: FormNodeRecipient[]
  conditionGroup: ConditionGroup | null
  // 用于 ConditionDefinition 组件的包装（该组件需要数组格式）
  conditionGroupList: ConditionGroup[]
}

const form = reactive({
  workflowCode: '',
  workflowName: '',
  engineType: 0, // 0=序列号驱动 1=图驱动
  isDefault: false,
  status: 1,
  description: '',
  nodeList: [] as FormNode[],
})

// 下拉选项
const approvalRuleOptions = ref<EnumOption[]>([])
const accountOptions = ref<{ label: string; value: string }[]>([])
const accountLoading = ref(false)
const leftValueOptions = ref<ConditionLeftValueOption[]>([])
const operatorOptions = ref<OperatorOption[]>([])

// 操作符选项（固定）
const OPERATOR_OPTIONS = [
  { code: 'EQ', name: '等于', symbol: '=' },
  { code: 'NE', name: '不等于', symbol: '!=' },
  { code: 'GT', name: '大于', symbol: '>' },
  { code: 'GE', name: '大于等于', symbol: '>=' },
  { code: 'LT', name: '小于', symbol: '<' },
  { code: 'LE', name: '小于等于', symbol: '<=' },
  { code: 'IN', name: '包含于', symbol: 'in' },
  { code: 'NOT_IN', name: '不包含于', symbol: 'not in' },
  { code: 'LIKE', name: '包含', symbol: 'like' },
  { code: 'NOT_LIKE', name: '不包含', symbol: 'not like' },
  { code: 'IS_NULL', name: '为空', symbol: 'is null' },
  { code: 'IS_NOT_NULL', name: '不为空', symbol: 'is not null' },
]

// 加载详情
const loadDetail = async (code: string, fillForm: boolean) => {
  if (!code) {
    ElMessage.error('缺少流程编码')
    return
  }
  try {
    const data = await getWorkflowTemplateDetail(code)

    if (fillForm) {
      // 编辑模式：回填表单
      form.workflowCode = data.workflowCode
      form.workflowName = data.workflowName
      form.engineType = data.engineType ?? 0
      form.isDefault = !!data.isDefault
      form.status = data.status === 0 ? 0 : 1
      form.description = data.description || ''
      form.nodeList = (data.nodeList || []).map((n: any) => ({
        workflowNodeCode: n.workflowNodeCode || '',
        workflowNodeName: n.workflowNodeName || '',
        serialNum: n.serialNum,
        approvalMethod: n.approvalMethod,
        nodeType: n.nodeType,
        recipientType: n.recipientType,
        recipientList: (n.recipientList || []).map((r: any) => {
          const paramValues = (r.paramList || []).map((p: any) => p.paramValue).filter((s: any) => !!s)
          const paramLabelMap: Record<string, string> = {}
          ;(r.paramList || []).forEach((p: any) => {
            if (p.paramValue) {
              paramLabelMap[p.paramValue] = p.paramValueDesc || p.paramValue
            }
          })
          return {
            workflowNodeRecipientCode: r.workflowNodeRecipientCode || null,
            approvalRuleType: r.approvalRuleType || '',
            paramType: r.paramType == null ? 0 : r.paramType,
            paramValue: paramValues,
            paramLabelMap,
          }
        }),
        conditionGroup: n.conditionGroup || null,
        conditionGroupList: n.conditionGroup ? [n.conditionGroup] : [],
      }))

      // 将已知的 paramValue -> paramValueDesc 映射添加到 accountOptions
      form.nodeList.forEach((n) => {
        ;(n.recipientList || []).forEach((r) => {
          if (r.paramLabelMap && r.paramType === 0) {
            Object.keys(r.paramLabelMap).forEach((value) => {
              const label = r.paramLabelMap[value]
              const displayLabel = value ? value + (label ? ' - ' + label : '') : label
              const exists = accountOptions.value.some((opt) => opt.value === value)
              if (!exists) {
                accountOptions.value.push({ value, label: displayLabel })
              }
            })
          }
        })
      })
    } else {
      // 查看模式：存储详情
      detail.value = data
    }
  } catch (error) {
    console.error('加载详情失败', error)
    ElMessage.error('加载详情失败')
    throw error
  }
}

// 加载枚举选项
const loadOptions = async () => {
  try {
    const ruleList = await getApprovalRuleList()
    approvalRuleOptions.value = (ruleList || []).map((item) => ({
      value: item.approvalRuleCode,
      label: item.approvalRuleName,
    }))

    // 加载条件左值选项
    try {
      const leftValues = await getConditionLeftValueOptions()
      leftValueOptions.value = leftValues || []
    } catch (e) {
      console.warn('加载条件左值选项失败', e)
    }

    // 使用固定操作符选项
    operatorOptions.value = OPERATOR_OPTIONS
  } catch (error) {
    console.error('加载选项失败', error)
  }
}

// 加载人员列表
const loadAccountOptions = async () => {
  accountLoading.value = true
  try {
    const list = await getAccountList()
    accountOptions.value = (list || []).map((a: any) => ({
      label: a.accountCode + (a.employeeName ? ' - ' + a.employeeName : ''),
      value: a.accountCode,
    }))
  } catch (error) {
    console.error('加载人员列表失败', error)
  } finally {
    accountLoading.value = false
  }
}

// 返回列表
const goBack = () => {
  router.push('/workflow/definition/list')
}

// 进入编辑模式
const enterEdit = async () => {
  const code = detail.value?.workflowCode
  if (!code) return
  mode.value = 'edit'
  await loadDetail(code, true)
}

// 节点操作
const formatSerialNum = (node: FormNode) => {
  if (node.serialNum === null || node.serialNum === undefined) {
    node.serialNum = '' as any
    return
  }
  const val = node.serialNum.toString().replace(/[^0-9]/g, '')
  node.serialNum = val ? parseInt(val, 10) : ('' as any)
}

const addNode = () => {
  form.nodeList.push({
    workflowNodeCode: '',
    workflowNodeName: '',
    serialNum: form.nodeList.length + 1,
    approvalMethod: 1,
    nodeType: 0,
    recipientType: 1,
    recipientList: [],
    conditionGroup: null,
    conditionGroupList: [],
  })
}

const handleNodeTypeChange = (node: FormNode) => {
  if (node.nodeType === 3) {
    node.approvalMethod = 1
    node.recipientType = 2
    node.recipientList = [
      {
        workflowNodeRecipientCode: null,
        approvalRuleType: 'submitter',
        paramType: 0,
        paramValue: [],
        paramLabelMap: {},
      },
    ]
  } else if (node.nodeType === 4) {
    node.approvalMethod = 1
    node.recipientType = 2
  }
}

const removeNode = (idx: number) => {
  form.nodeList.splice(idx, 1)
  form.nodeList.forEach((n, i) => {
    n.serialNum = i + 1
  })
}

// 打开条件抽屉
const openConditionDrawer = (node: any, mode: 'view' | 'edit') => {
  conditionDrawer_mode.value = mode
  conditionDrawer_nodeData.value = node
  conditionDrawer_title.value = `审批条件 - 节点 ${node.serialNum}：${node.workflowNodeName}`
  conditionDrawer_visible.value = true
}

const addRecipient = (node: FormNode) => {
  node.recipientList = node.recipientList || []
  node.recipientList.push({
    workflowNodeRecipientCode: null,
    approvalRuleType: 'designated_employee',
    paramType: 0,
    paramValue: [],
    paramLabelMap: {},
  })
}

const removeRecipient = (node: FormNode, idx: number) => {
  node.recipientList.splice(idx, 1)
}

// 格式化接收人参数显示（查看模式）
const formatRecipientParam = (r: WorkflowNodeRecipientVO) => {
  if (!r.paramList || r.paramList.length === 0) return '-'
  return r.paramList.map((p) => p.paramValueDesc || p.paramValue).filter((s) => !!s).join(', ')
}

// 格式化条件项显示（查看模式）
const formatConditionItem = (item: any) => {
  const leftValue =
    item.leftValueType === 'CONSTANT'
      ? leftValueOptions.value.find((o) => o.code === item.leftConstantCode)?.name || item.leftConstantCode
      : leftValueOptions.value.find((o) => o.code === item.leftParameterCode)?.name || item.leftParameterCode
  const operator = OPERATOR_OPTIONS.find((o) => o.code === item.operatorCode)?.symbol || item.operatorCode
  const rightValue = item.rightLiteralValue || '-'
  return `${leftValue} ${operator} ${rightValue}`
}

// 枚举标签
const statusLabel = (v: number) => STATUS_OPTIONS.find((s) => s.value === v)?.label || String(v)
const nodeTypeLabel = (v: number) =>
  NODE_TYPE_OPTIONS.find((n) => n.value === v)?.label || String(v)
const approvalMethodLabel = (v: number) =>
  APPROVAL_METHOD_OPTIONS.find((a) => a.value === v)?.label || String(v)
const recipientTypeLabel = (v: number) =>
  RECIPIENT_TYPE_OPTIONS.find((r) => r.value === v)?.label || ''
const ruleTypeLabel = (v: string) =>
  approvalRuleOptions.value.find((r) => r.value === v)?.label || v
const paramTypeLabel = (v: number) => PARAM_TYPE_OPTIONS.find((p) => p.value === v)?.label || ''

// 构建单个条件组payload
const buildConditionGroupPayload = (g: ConditionGroup): any => {
  return {
    logicType: g.logicType,
    groupName: g.groupName || '',
    itemList: (g.itemList || []).map((item) => ({
      leftValueType: item.leftValueType,
      leftConstantCode: item.leftConstantCode,
      leftParameterCode: item.leftParameterCode,
      operatorCode: item.operatorCode,
      rightValueType: item.rightValueType || 'STRING',
      rightLiteralValue: item.rightLiteralValue,
      description: item.description,
      sortOrder: item.sortOrder,
    })),
    childGroups: (g.childGroups || []).map((child) => buildConditionGroupPayload(child)),
  }
}

// 构建条件组payload（列表，保留兼容）
const buildConditionGroupsPayload = (groups: ConditionGroup[]): any[] => {
  return groups.map((g) => buildConditionGroupPayload(g))
}

// 提交表单
const submitForm = async () => {
  if (!form.workflowName) {
    ElMessage.warning('请输入流程名称')
    return
  }
  if (form.workflowName.length > 50) {
    ElMessage.warning('流程名称不超过 50 个字')
    return
  }
  if (!form.nodeList || form.nodeList.length === 0) {
    ElMessage.warning('请至少添加一个流程节点')
    return
  }
  for (let i = 0; i < form.nodeList.length; i++) {
    const n = form.nodeList[i]
    if (!n.workflowNodeName) {
      ElMessage.warning(`第 ${i + 1} 个节点名称不能为空`)
      return
    }
    if (n.nodeType === null || n.nodeType === undefined) {
      ElMessage.warning(`第 ${i + 1} 个节点类型不能为空`)
      return
    }
    if (n.approvalMethod === null || n.approvalMethod === undefined) {
      ElMessage.warning(`第 ${i + 1} 个节点审批方式不能为空`)
      return
    }
  }

  saving.value = true
  try {
    // 构建 payload
    const payload: any = {
      workflowName: form.workflowName,
      engineType: form.engineType,
      isDefault: form.isDefault,
      status: form.status,
      description: form.description,
      nodeList: form.nodeList.map((n) => {
        const node: any = {
          workflowNodeName: n.workflowNodeName,
          serialNum: n.serialNum,
          approvalMethod: n.approvalMethod,
          nodeType: n.nodeType,
          recipientType: n.recipientType,
          recipientList: (n.recipientList || []).map((r) => {
            const recipient: any = {
              approvalRuleType: r.approvalRuleType,
              paramType: r.paramType,
              paramValueList: (r.paramValue || []).filter((v) => !!v),
            }
            // 编辑模式：保留 workflowNodeRecipientCode
            if (r.workflowNodeRecipientCode) {
              recipient.workflowNodeRecipientCode = r.workflowNodeRecipientCode
            }
            return recipient
          }),
          // 条件组（单个对象，从 conditionGroupList 取第一个）
          conditionGroup: n.conditionGroupList && n.conditionGroupList.length > 0
            ? buildConditionGroupPayload(n.conditionGroupList[0])
            : null,
        }
        // 编辑模式：保留 workflowNodeCode
        if (n.workflowNodeCode) {
          node.workflowNodeCode = n.workflowNodeCode
        }
        return node
      }),
    }

    if (mode.value === 'edit') {
      payload.workflowCode = form.workflowCode
      await editWorkflowTemplate(payload)
      ElMessage.success('编辑成功')
      // 切换回查看模式并重新加载数据
      mode.value = 'view'
      await loadDetail(form.workflowCode, false)
    } else {
      await addWorkflowTemplate(payload)
      ElMessage.success('新增成功')
      router.push('/workflow/definition/list')
    }
  } catch (error) {
    console.error('保存失败', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 初始化
onMounted(async () => {
  loading.value = true

  // 根据路由确定初始模式
  const path = route.path
  if (path.includes('/create')) {
    mode.value = 'new'
  } else if (path.includes('/edit/')) {
    mode.value = 'edit'
  } else {
    mode.value = 'view'
  }

  try {
    await loadOptions()
    await loadAccountOptions()

    const workflowCode = route.params.workflowCode as string
    if (mode.value === 'edit' || mode.value === 'view') {
      await loadDetail(workflowCode, mode.value === 'edit')
    } else if (mode.value === 'new') {
      // 新增模式：初始化空表单
      form.workflowCode = ''
      form.workflowName = ''
      form.isDefault = false
      form.status = 1
      form.description = ''
      form.nodeList = []
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="less">
.workflow-definition-detail {
  padding: 20px;

  .page-title {
    font-size: 16px;
    font-weight: 600;
  }

  .page-card {
    background: #fff;
    border-radius: 4px;
    padding: 20px;
    margin-top: 16px;
    min-height: calc(100vh - 180px);
  }

  .detail-section {
    margin-bottom: 24px;

    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #ebeef5;
    }
  }

  .detail-item {
    display: flex;
    padding: 6px 0;
    font-size: 13px;

    .label {
      width: 120px;
      color: #909399;
      flex-shrink: 0;
    }
    .value {
      color: #303133;
      flex: 1;
      word-break: break-all;
    }
  }

  .node-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .node-item {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    padding: 16px;
    background: #fafafa;

    .node-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
    }

    .node-title {
      font-weight: 600;
      color: #303133;
      font-size: 14px;
    }
  }

  .recipient-list {
    margin-top: 8px;
    padding-left: 12px;
    border-left: 2px solid #dcdfe6;
  }

  .recipient-item {
    display: flex;
    gap: 8px;
    align-items: center;
    margin-bottom: 8px;
  }

  .empty-block {
    color: #c0c4cc;
    padding: 24px 0;
    text-align: center;
    font-size: 13px;
  }
}
</style>
