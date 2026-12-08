<template>
  <div class="event-definition-list">
    <el-page-header @back="$router.push('/')">
      <template #content><span class="page-title">事件定义</span></template>
    </el-page-header>

    <!-- 查询区域 -->
    <el-card shadow="never" class="section-card">
      <el-form :inline="true" :model="queryForm" size="small">
        <el-form-item label="事件编码">
          <el-input v-model="queryForm.eventCode" placeholder="请输入事件编码" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="事件名称">
          <el-input v-model="queryForm.eventName" placeholder="请输入事件名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryForm.category" placeholder="请选择分类" clearable style="width: 140px">
            <el-option v-for="c in categoryOptions" :key="c.code" :label="c.desc" :value="c.code" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="启用" value="ENABLED" />
            <el-option label="禁用" value="DISABLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表区域 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>事件定义列表</span>
          <el-button type="primary" size="small" @click="openDialog('add')">新增事件</el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border style="width: 100%">
        <el-table-column prop="eventCode" label="事件编码" min-width="150" />
        <el-table-column prop="eventName" label="事件名称" min-width="150" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryTagType(row.category)">
              {{ getCategoryLabel(row.category) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="beanName" label="Bean名称" min-width="180">
          <template #default="{ row }">
            <span v-if="row.builtIn" class="built-in-tag">内置</span>
            <span v-else>{{ row.beanName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="defaultAsync" label="默认异步" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.defaultAsync ? 'success' : 'info'" size="small">
              {{ row.defaultAsync ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ENABLED' ? 'success' : 'danger'" size="small">
              {{ row.status === 'ENABLED' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gmtCreate" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog('edit', row)">编辑</el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
              :disabled="row.builtIn"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNo"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'add' ? '新增事件定义' : '编辑事件定义'"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="120px" size="default">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="事件编码" prop="eventCode">
              <el-input v-model="form.eventCode" placeholder="请输入事件编码" :disabled="dialogMode === 'edit'" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="事件分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%" @change="handleCategoryChange">
                <el-option v-for="c in categoryOptions" :key="c.code" :label="c.desc" :value="c.code" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="事件名称" prop="eventName">
          <el-input v-model="form.eventName" placeholder="请输入事件名称" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="事件描述">
          <el-input v-model="form.eventDesc" type="textarea" :rows="2" placeholder="请输入事件描述" maxlength="500" show-word-limit />
        </el-form-item>

        <!-- 自定义事件才显示 Bean 名称 -->
        <el-form-item label="Bean名称" prop="beanName" v-if="form.category === 'CUSTOM'">
          <el-input v-model="form.beanName" placeholder="请输入 Spring Bean 名称" />
        </el-form-item>

        <el-row :gutter="8">
          <el-col :span="8">
            <el-form-item label="默认异步">
              <el-switch v-model="form.defaultAsync" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="超时时间(秒)">
              <el-input-number v-model="form.defaultTimeout" :min="1" :max="300" style="width: 120px" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="重试次数">
              <el-input-number v-model="form.defaultRetryTimes" :min="0" :max="10" style="width: 120px" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="失败策略">
          <el-select v-model="form.defaultFailStrategy" style="width: 100%">
            <el-option label="继续" value="CONTINUE" />
            <el-option label="中断" value="ABORT" />
            <el-option label="重试" value="RETRY" />
          </el-select>
        </el-form-item>

        <el-form-item label="参数Schema">
          <el-input
            v-model="form.paramSchema"
            type="textarea"
            :rows="6"
            placeholder='请输入 JSON Schema 格式的参数定义'
          />
          <div style="color: #909399; font-size: 12px; margin-top: 4px">
            JSON Schema 格式，用于定义事件执行时需要的参数
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getEventDefinitionList,
  addEventDefinition,
  editEventDefinition,
  deleteEventDefinition,
  getCategoryOptions,
} from '@/api/eventDefinition'
import type { EventDefinitionVO, EventCategoryOption } from '@/types/event'

// 查询表单
const queryForm = reactive({
  eventCode: '',
  eventName: '',
  category: '',
  status: '',
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0,
})

// 表格数据
const tableData = ref<EventDefinitionVO[]>([])
const loading = ref(false)

// 分类选项
const categoryOptions = ref<EventCategoryOption[]>([])

// 弹窗
const dialogVisible = ref(false)
const dialogMode = ref<'add' | 'edit'>('add')
const saving = ref(false)
const formRef = ref()

// 表单
const form = reactive({
  eventCode: '',
  eventName: '',
  eventDesc: '',
  beanName: '',
  category: 'CUSTOM',
  paramSchema: '',
  defaultAsync: false,
  defaultTimeout: 30,
  defaultRetryTimes: 0,
  defaultFailStrategy: 'CONTINUE',
})

// 表单校验规则
const formRules = {
  eventCode: [{ required: true, message: '请输入事件编码', trigger: 'blur' }],
  eventName: [{ required: true, message: '请输入事件名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择事件分类', trigger: 'change' }],
  beanName: [
    {
      required: true,
      message: '自定义事件必须指定 Bean 名称',
      trigger: 'blur',
      validator: (_rule: any, value: string, callback: any) => {
        if (form.category === 'CUSTOM' && (!value || value.trim() === '')) {
          callback(new Error('自定义事件必须指定 Bean 名称'))
        } else {
          callback()
        }
      },
    },
  ],
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const data = await getEventDefinitionList({
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
      ...queryForm,
    })
    tableData.value = data.list || []
    pagination.total = data.totalCount || 0
  } catch (e: any) {
    ElMessage.error('加载数据失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

// 加载分类选项
async function loadCategoryOptions() {
  try {
    categoryOptions.value = await getCategoryOptions()
  } catch (e: any) {
    ElMessage.warning('加载分类选项失败: ' + e.message)
  }
}

// 搜索
function handleSearch() {
  pagination.pageNo = 1
  loadData()
}

// 重置
function handleReset() {
  queryForm.eventCode = ''
  queryForm.eventName = ''
  queryForm.category = ''
  queryForm.status = ''
  pagination.pageNo = 1
  loadData()
}

// 分类变更 — 仅新增模式下内置类型自动带出 beanName 和 paramSchema
function handleCategoryChange(category: string) {
  if (dialogMode.value === 'edit') return
  const option = categoryOptions.value.find((c) => c.code === category)
  if (option && option.builtIn) {
    form.beanName = option.beanName || ''
    form.paramSchema = option.paramSchema || ''
  } else {
    form.beanName = ''
    form.paramSchema = ''
  }
}

// 打开弹窗
function openDialog(mode: 'add' | 'edit', row?: EventDefinitionVO) {
  dialogMode.value = mode
  dialogVisible.value = true

  if (mode === 'edit' && row) {
    Object.assign(form, {
      eventCode: row.eventCode,
      eventName: row.eventName,
      eventDesc: row.eventDesc || '',
      beanName: row.beanName || '',
      category: row.category,
      paramSchema: row.paramSchema || '',
      defaultAsync: row.defaultAsync || false,
      defaultTimeout: row.defaultTimeout || 30,
      defaultRetryTimes: row.defaultRetryTimes || 0,
      defaultFailStrategy: row.defaultFailStrategy || 'CONTINUE',
    })
  } else {
    resetForm()
  }
}

// 重置表单
function resetForm() {
  form.eventCode = ''
  form.eventName = ''
  form.eventDesc = ''
  form.beanName = ''
  form.category = 'CUSTOM'
  form.paramSchema = ''
  form.defaultAsync = false
  form.defaultTimeout = 30
  form.defaultRetryTimes = 0
  form.defaultFailStrategy = 'CONTINUE'
  formRef.value?.clearValidate()
}

// 提交
async function handleSubmit() {
  await formRef.value?.validate()

  saving.value = true
  try {
    if (dialogMode.value === 'add') {
      await addEventDefinition(form)
      ElMessage.success('新增成功')
    } else {
      await editEventDefinition(form)
      ElMessage.success('编辑成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

// 删除
async function handleDelete(row: EventDefinitionVO) {
  await ElMessageBox.confirm(`确认删除事件定义 "${row.eventName}" 吗？`, '删除确认', {
    type: 'warning',
  })

  try {
    await deleteEventDefinition(row.eventCode)
    ElMessage.success('删除成功')
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '删除失败')
  }
}

// 获取分类标签
function getCategoryLabel(code: string): string {
  const option = categoryOptions.value.find((c) => c.code === code)
  return option?.desc || code
}

// 获取分类标签类型
function getCategoryTagType(category: string): string {
  const typeMap: Record<string, string> = {
    NOTIFY: 'primary',
    DATA: 'success',
    INTEGRATION: 'warning',
    CUSTOM: 'info',
  }
  return typeMap[category] || 'info'
}

onMounted(async () => {
  await loadCategoryOptions()
  await loadData()
})
</script>

<style scoped>
.event-definition-list {
  padding: 20px;
}
.page-title {
  font-size: 16px;
  font-weight: 600;
}
.section-card {
  margin-top: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.built-in-tag {
  color: #409eff;
  font-size: 12px;
}
</style>
