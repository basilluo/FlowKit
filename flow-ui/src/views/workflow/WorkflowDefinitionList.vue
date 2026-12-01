<template>
  <div class="definition-list">
    <div class="page-header">
      <h2>流程定义列表</h2>
    </div>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="流程名称">
          <el-input
            v-model="query.workflowName"
            placeholder="请输入流程名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
            <el-option
              v-for="s in STATUS_OPTIONS"
              :key="s.value"
              :label="s.label"
              :value="s.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <div class="table-toolbar">
        <div class="title">模板列表</div>
        <el-button type="primary" @click="goAdd">新增模板</el-button>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
      >
        <el-table-column prop="workflowCode" label="流程编码" width="140" show-overflow-tooltip />
        <el-table-column prop="workflowName" label="流程名称" min-width="220" show-overflow-tooltip />
        <el-table-column label="引擎类型" width="120" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.engineType === 1 ? 'success' : 'primary'" size="small">
              {{ scope.row.engineType === 1 ? '图驱动' : '序列号' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="是否默认" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.isDefault ? 'primary' : 'info'" size="small">
              {{ scope.row.isDefault ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="scope">
            <span :class="scope.row.status === 1 ? 'status-tag-enabled' : 'status-tag-disabled'">
              {{ statusLabel(scope.row.status) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
        <el-table-column prop="gmtCreate" label="创建时间" width="170" show-overflow-tooltip />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="goDetail(scope.row)">详情</el-button>
            <el-button type="primary" link size="small" @click="goEdit(scope.row)">编辑</el-button>
            <el-button type="success" link size="small" @click="handleCopy(scope.row)">复制</el-button>
            <el-button type="warning" link size="small" @click="handleChangeStatus(scope.row)">
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNo"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <!-- 复制弹窗 -->
    <el-dialog v-model="copyDialogVisible" title="复制审批流程" width="400px" :close-on-click-modal="false">
      <el-form :model="copyForm" label-width="100px">
        <el-form-item label="新流程名称" required>
          <el-input
            v-model="copyForm.newWorkflowName"
            placeholder="请输入新流程名称"
            maxlength="50"
            show-word-limit
            @keyup.enter="submitCopy"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="copyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="copyLoading" @click="submitCopy">确定</el-button>
      </template>
    </el-dialog>

    <!-- 选择引擎类型弹窗 -->
    <el-dialog v-model="engineDialogVisible" title="选择流程引擎类型" width="500px" :close-on-click-modal="false">
      <div class="engine-type-selector">
        <div
          class="engine-type-card"
          :class="{ active: selectedEngineType === 0 }"
          @click="selectedEngineType = 0"
        >
          <div class="card-icon">
            <el-icon :size="32"><Sort /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-title">序列号驱动</div>
            <div class="card-desc">节点按序号顺序执行，适合简单的线性审批流程</div>
          </div>
        </div>
        <div
          class="engine-type-card"
          :class="{ active: selectedEngineType === 1 }"
          @click="selectedEngineType = 1"
        >
          <div class="card-icon">
            <el-icon :size="32"><Share /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-title">图驱动</div>
            <div class="card-desc">支持条件分支、并行等复杂流程，通过拖拽设计</div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="engineDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEngineType">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Sort, Share } from '@element-plus/icons-vue'
import {
  listWorkflowTemplates,
  deleteWorkflowTemplate,
  changeWorkflowTemplateStatus,
  copyWorkflowTemplate,
} from '@/api/workflowDefinition'
import type { WorkflowTemplateListVO } from '@/types/workflow'

const router = useRouter()

const STATUS_OPTIONS = [
  { value: 1, label: '启用' },
  { value: 0, label: '禁用' },
]

// 查询条件
const query = reactive({
  workflowName: '',
  status: undefined as number | undefined,
  pageNo: 1,
  pageSize: 10,
})

// 表格数据
const tableData = ref<WorkflowTemplateListVO[]>([])
const total = ref(0)
const loading = ref(false)

// 复制弹窗
const copyDialogVisible = ref(false)
const copyForm = reactive({
  sourceWorkflowCode: '',
  newWorkflowName: '',
})
const copyLoading = ref(false)

// 引擎类型选择弹窗
const engineDialogVisible = ref(false)
const selectedEngineType = ref<number>(0)

// 加载列表
const fetchData = async () => {
  loading.value = true
  try {
    const params: any = {
      pageNo: query.pageNo,
      pageSize: query.pageSize,
    }
    if (query.workflowName) params.workflowName = query.workflowName
    if (query.status !== undefined && query.status !== null) params.status = query.status

    const data = await listWorkflowTemplates(params)
    tableData.value = data.list || []
    total.value = data.totalCount || 0
  } catch (error) {
    console.error('加载列表失败', error)
    ElMessage.error('加载列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  query.pageNo = 1
  fetchData()
}

// 重置
const resetSearch = () => {
  query.workflowName = ''
  query.status = undefined
  query.pageNo = 1
  fetchData()
}

// 翻页
const handlePageChange = (page: number) => {
  query.pageNo = page
  fetchData()
}

// 切换每页条数
const handleSizeChange = (size: number) => {
  query.pageSize = size
  query.pageNo = 1
  fetchData()
}

// 状态标签
const statusLabel = (val: number) => {
  const opt = STATUS_OPTIONS.find((s) => s.value === val)
  return opt ? opt.label : String(val)
}

// 跳转新增 - 打开引擎类型选择弹框
const goAdd = () => {
  selectedEngineType.value = 0
  engineDialogVisible.value = true
}

// 确认引擎类型后跳转
const confirmEngineType = () => {
  engineDialogVisible.value = false
  if (selectedEngineType.value === 1) {
    // 图驱动
    router.push('/workflow/graph-designer/create')
  } else {
    // 序列号驱动
    router.push('/workflow/definition/create')
  }
}

// 跳转详情 - 根据引擎类型跳转
const goDetail = (row: WorkflowTemplateListVO) => {
  if (row.engineType === 1) {
    // 图驱动 - 跳转到图设计器查看模式（可复用编辑页面，设置为只读）
    router.push(`/workflow/graph-designer/detail/${row.workflowCode}`)
  } else {
    // 序列号驱动
    router.push(`/workflow/definition/detail/${row.workflowCode}`)
  }
}

// 跳转编辑 - 根据引擎类型跳转
const goEdit = (row: WorkflowTemplateListVO) => {
  if (row.engineType === 1) {
    router.push(`/workflow/graph-designer/edit/${row.workflowCode}`)
  } else {
    router.push(`/workflow/definition/edit/${row.workflowCode}`)
  }
}

// 删除
const handleDelete = (row: WorkflowTemplateListVO) => {
  ElMessageBox.confirm(
    `确认删除流程「${row.workflowName}」？删除后不可恢复。`,
    '删除确认',
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' },
  )
    .then(async () => {
      await deleteWorkflowTemplate(row.workflowCode)
      ElMessage.success('删除成功')
      fetchData()
    })
    .catch(() => {})
}

// 启禁用
const handleChangeStatus = (row: WorkflowTemplateListVO) => {
  const newStatus = row.status === 1 ? 0 : 1
  const text = newStatus === 1 ? '启用' : '禁用'
  ElMessageBox.confirm(
    `确认${text}流程「${row.workflowName}」？`,
    `${text}确认`,
    { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' },
  )
    .then(async () => {
      await changeWorkflowTemplateStatus(row.workflowCode, newStatus)
      ElMessage.success(`${text}成功`)
      fetchData()
    })
    .catch(() => {})
}

// 复制 - 打开弹窗
const handleCopy = (row: WorkflowTemplateListVO) => {
  copyForm.sourceWorkflowCode = row.workflowCode
  copyForm.newWorkflowName = row.workflowName + '_副本'
  copyDialogVisible.value = true
}

// 提交复制
const submitCopy = async () => {
  if (!copyForm.newWorkflowName || !copyForm.newWorkflowName.trim()) {
    ElMessage.warning('请输入新流程名称')
    return
  }
  copyLoading.value = true
  try {
    await copyWorkflowTemplate({
      sourceWorkflowCode: copyForm.sourceWorkflowCode,
      newWorkflowName: copyForm.newWorkflowName.trim(),
    })
    ElMessage.success('复制成功')
    copyDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('复制失败', error)
    ElMessage.error('复制失败')
  } finally {
    copyLoading.value = false
  }
}

// 初始化
onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="less">
.definition-list {
  padding: 20px;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 20px;
      font-weight: 500;
    }
  }

  .search-card {
    margin-bottom: 20px;

    .search-form {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
    }
  }

  .table-card {
    .table-toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;

      .title {
        font-size: 16px;
        font-weight: 500;
      }
    }

    .status-tag-enabled {
      color: #67c23a;
    }

    .status-tag-disabled {
      color: #909399;
    }

    .pagination-wrap {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}

// 引擎类型选择器样式
.engine-type-selector {
  display: flex;
  gap: 16px;
  padding: 16px 0;

  .engine-type-card {
    flex: 1;
    padding: 20px;
    border: 2px solid #e4e7ed;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.3s;
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;

    &:hover {
      border-color: #409eff;
      background: #f5f7fa;
    }

    &.active {
      border-color: #409eff;
      background: #ecf5ff;
    }

    .card-icon {
      width: 64px;
      height: 64px;
      border-radius: 12px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      margin-bottom: 12px;
    }

    .card-content {
      .card-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 8px;
      }

      .card-desc {
        font-size: 12px;
        color: #909399;
        line-height: 1.5;
      }
    }
  }
}
</style>
