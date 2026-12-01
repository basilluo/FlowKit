<template>
  <div class="workflow-distribute">
    <div class="page-header">
      <h2>审批流程分配</h2>
      <el-button type="primary" @click="goBack">返回</el-button>
    </div>

    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="审批流程">
          <el-select
            v-model="query.workflowCode"
            filterable
            clearable
            placeholder="全部流程"
            :loading="workflowLoading"
            style="width: 240px"
          >
            <el-option
              v-for="w in workflowOptions"
              :key="w.workflowCode"
              :label="w.workflowName"
              :value="w.workflowCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="组织机构">
          <el-select
            v-model="query.organizationCode"
            filterable
            clearable
            placeholder="全部机构"
            :loading="orgLoading"
            style="width: 260px"
          >
            <el-option
              v-for="o in orgOptions"
              :key="o.orgCode"
              :label="o.orgName"
              :value="o.orgCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select
            v-model="query.businessType"
            clearable
            placeholder="全部类型"
            style="width: 220px"
          >
            <el-option
              v-for="b in businessTypeOptions"
              :key="b.value"
              :label="b.label"
              :value="b.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <el-card class="table-card">
      <div class="table-toolbar">
        <div class="title">分配规则列表</div>
        <div>
          <el-button type="primary" plain @click="addRow">+ 添加一行</el-button>
          <el-button type="primary" :loading="saving" @click="batchSave">保存</el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="rows"
        border
        style="width: 100%"
        v-loading="loading"
        empty-text="暂无分配关系，请点击「+ 添加一行」"
      >
        <el-table-column type="index" label="#" width="50" align="center" />

        <el-table-column label="审批流程" min-width="280">
          <template #default="scope">
            <el-select
              v-model="scope.row.workflowCode"
              filterable
              placeholder="请选择审批流程"
              :loading="workflowLoading"
              style="width: 100%"
            >
              <el-option
                v-for="w in workflowOptions"
                :key="w.workflowCode"
                :label="w.workflowName"
                :value="w.workflowCode"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column label="业务类型" width="240">
          <template #default="scope">
            <el-select
              v-model="scope.row.businessType"
              placeholder="请选择业务类型"
              style="width: 100%"
            >
              <el-option
                v-for="b in businessTypeOptions"
                :key="b.value"
                :label="b.label"
                :value="b.value"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column label="分配机构" min-width="320">
          <template #default="scope">
            <el-select
              v-model="scope.row.organizationCode"
              filterable
              placeholder="请选择分配机构"
              :loading="orgLoading"
              style="width: 100%"
            >
              <el-option
                v-for="o in orgOptions"
                :key="o.orgCode"
                :label="o.orgName"
                :value="o.orgCode"
              />
            </el-select>
          </template>
        </el-table-column>

        <el-table-column label="启用" width="90" align="center">
          <template #default="scope">
            <el-switch v-model="scope.row.isEnabled" />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="90" align="center">
          <template #default="scope">
            <el-button type="danger" link size="small" @click="removeRow(scope.$index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.pageNo"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>

      <div class="tips">
        同一 (业务类型, 机构) 全局唯一，不可重复分配给不同审批流
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  listDistributeRules,
  batchSaveDistributeRules,
  listOrganizations,
  type DistributeListItem,
  type DistributeQueryParams,
  type OrganizationDTO,
} from '@/api/workflowDistribute'
import { getWorkflowSimpleList, getBusinessTypeOptions } from '@/api/workflowDefinition'
import type { EnumOption } from '@/types/workflow'

const router = useRouter()

// 查询条件
const query = reactive<DistributeQueryParams>({
  workflowCode: '',
  organizationCode: '',
  businessType: '',
  pageNo: 1,
  pageSize: 10,
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0,
})

// 表格数据
const rows = ref<DistributeListItem[]>([])
const originalDistributeCodes = ref<string[]>([])
const originalRows = ref<DistributeListItem[]>([])

// 下拉选项
const workflowOptions = ref<any[]>([])
const workflowLoading = ref(false)
const orgOptions = ref<OrganizationDTO[]>([])
const orgLoading = ref(false)
const businessTypeOptions = ref<EnumOption[]>([])

// 加载状态
const loading = ref(false)
const saving = ref(false)

// 返回
const goBack = () => {
  router.push('/workflow/definition/list')
}

// 加载初始数据
const loadInitialData = async () => {
  // 并行加载所有数据（包括下拉选项和表格数据）
  await Promise.allSettled([
    loadWorkflowOptions(),
    loadOrgOptions(),
    loadBusinessTypeOptions(),
    loadDistributeList(1),
  ])
}

// 加载流程下拉
const loadWorkflowOptions = async () => {
  workflowLoading.value = true
  try {
    const data = await getWorkflowSimpleList()
    workflowOptions.value = data || []
  } catch (error) {
    console.error('加载流程列表失败', error)
  } finally {
    workflowLoading.value = false
  }
}

// 加载业务类型下拉
const loadBusinessTypeOptions = async () => {
  try {
    const data = await getBusinessTypeOptions()
    businessTypeOptions.value = data || []
  } catch (error) {
    console.error('加载业务类型失败', error)
  }
}

// 加载机构下拉（使用 OrganizationQueryService）
const loadOrgOptions = async () => {
  orgLoading.value = true
  try {
    const data = await listOrganizations()
    orgOptions.value = data || []
  } catch (error) {
    console.error('加载机构列表失败', error)
    orgOptions.value = []
  } finally {
    orgLoading.value = false
  }
}

// 加载分配列表
const loadDistributeList = async (pageNo: number = 1) => {
  loading.value = true
  try {
    const params: DistributeQueryParams = {
      pageNo,
      pageSize: pagination.pageSize,
    }
    if (query.workflowCode) params.workflowCode = query.workflowCode
    if (query.organizationCode) params.organizationCode = query.organizationCode
    if (query.businessType) params.businessType = query.businessType

    const data = await listDistributeRules(params)

    rows.value = (data.list || []).map((d: any) => ({
      distributeCode: d.distributeCode || '',
      workflowCode: d.workflowCode || '',
      businessType: d.businessType || '',
      organizationCode: d.organizationCode || '',
      isEnabled: d.isEnabled !== false,
    }))

    // 保存原始数据
    originalDistributeCodes.value = rows.value
      .filter((r) => r.distributeCode)
      .map((r) => r.distributeCode!)

    originalRows.value = JSON.parse(JSON.stringify(rows.value))

    pagination.pageNo = pageNo
    pagination.total = data.totalCount || rows.value.length
  } catch (error) {
    console.error('加载分配列表失败', error)
    ElMessage.error('加载分配列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  loadDistributeList(1)
}

// 重置
const resetQuery = () => {
  query.workflowCode = ''
  query.organizationCode = ''
  query.businessType = ''
  handleSearch()
}

// 翻页
const handlePageChange = (page: number) => {
  loadDistributeList(page)
}

// 切换每页条数
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  loadDistributeList(1)
}

// 添加一行
const addRow = () => {
  rows.value.push({
    workflowCode: '',
    businessType: '',
    organizationCode: '',
    isEnabled: true,
  })
}

// 删除一行
const removeRow = (index: number) => {
  rows.value.splice(index, 1)
}

// 校验
const validateRows = (): string | null => {
  for (let i = 0; i < rows.value.length; i++) {
    const r = rows.value[i]
    if (!r.workflowCode) return `第 ${i + 1} 行：请选择审批流程`
    if (!r.businessType) return `第 ${i + 1} 行：请选择业务类型`
    if (!r.organizationCode) return `第 ${i + 1} 行：请选择分配机构`
  }
  return null
}

// 批量保存
const batchSave = async () => {
  if (rows.value.length === 0) {
    ElMessage.warning('请至少添加一条分配关系')
    return
  }

  const err = validateRows()
  if (err) {
    ElMessage.warning(err)
    return
  }

  saving.value = true

  try {
    // 构建原始数据的映射
    const originalMap: Record<string, DistributeListItem> = {}
    originalRows.value.forEach((r) => {
      if (r.distributeCode) {
        originalMap[r.distributeCode] = r
      }
    })

    // 区分新增和修改
    const addList: any[] = []
    const updateList: any[] = []

    rows.value.forEach((r) => {
      if (r.distributeCode) {
        // 有 distributeCode，检查是否有修改
        const original = originalMap[r.distributeCode]
        if (original) {
          const isChanged =
            original.workflowCode !== r.workflowCode ||
            original.businessType !== r.businessType ||
            original.organizationCode !== r.organizationCode ||
            original.isEnabled !== r.isEnabled

          if (isChanged) {
            updateList.push({
              distributeCode: r.distributeCode,
              workflowCode: r.workflowCode,
              businessType: r.businessType,
              organizationCode: r.organizationCode,
              isEnabled: r.isEnabled !== false,
            })
          }
        }
      } else {
        // 无 distributeCode 为新增
        addList.push({
          workflowCode: r.workflowCode,
          businessType: r.businessType,
          organizationCode: r.organizationCode,
          isEnabled: r.isEnabled !== false,
        })
      }
    })

    // 收集已删除的记录
    const currentCodes = rows.value
      .filter((r) => r.distributeCode)
      .map((r) => r.distributeCode!)

    const deleteList = originalDistributeCodes.value.filter(
      (code) => !currentCodes.includes(code)
    )

    const payload = {
      addDistributeList: addList,
      updateDistributeList: updateList,
      deleteDistributeList: deleteList,
    }

    await batchSaveDistributeRules(payload)
    ElMessage.success('保存成功')

    // 重新加载列表
    await loadDistributeList(pagination.pageNo)
  } catch (error) {
    console.error('保存失败', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 初始化
onMounted(() => {
  loadInitialData()
})
</script>

<style scoped lang="less">
.workflow-distribute {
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

    .pagination-wrapper {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }

    .tips {
      margin-top: 12px;
      color: #909399;
      font-size: 12px;
    }
  }
}
</style>
