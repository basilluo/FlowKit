<template>
  <div class="workflow-center">
    <div class="page-header">
      <h2>审批中心</h2>
    </div>

    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="query" class="search-form">
        <el-form-item label="审批编码">
          <el-input
            v-model="query.workflowInstanceCode"
            placeholder="请输入审批编码"
            clearable
            style="width: 240px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <div class="table-toolbar">
        <div class="title">工作流实例列表</div>
      </div>

      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
        empty-text="暂无数据"
      >
        <el-table-column prop="workflowInstanceCode" label="流程编码" width="180" show-overflow-tooltip />
        <el-table-column prop="workflowName" label="流程名称" min-width="180" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.workflowInstanceStatus)" size="small">
              {{ getStatusLabel(scope.row.workflowInstanceStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="业务类型" width="140">
          <template #default="scope">
            {{ getBusinessTypeLabel(scope.row.businessType) }}
          </template>
        </el-table-column>
        <el-table-column prop="submitUserName" label="提交人" width="120" />
        <el-table-column label="提交时间" width="170">
          <template #default="scope">
            {{ scope.row.submitTime }}
          </template>
        </el-table-column>
        <el-table-column label="当前处理人" min-width="180">
          <template #default="scope">
            <template v-if="scope.row.currentDealUser && scope.row.currentDealUser.length > 0">
              <span v-for="(user, index) in scope.row.currentDealUser" :key="user.accountCode">
                {{ user.accountName }}<span v-if="index < scope.row.currentDealUser.length - 1">、</span>
              </span>
            </template>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="scope">
            <el-button
              type="primary"
              link
              size="small"
              @click="handleViewApprovalDetail(scope.row)"
            >
              审批详情
            </el-button>
            <el-button
              v-if="scope.row.workflowInstanceStatus === 1"
              type="primary"
              link
              size="small"
              @click="handleReplaceUser(scope.row)"
            >
              替换审批人
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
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
    </el-card>

    <!-- 替换审批人弹窗 -->
    <el-dialog
      v-model="replaceDialogVisible"
      title="替换审批人"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="replaceForm" label-width="100px">
        <el-form-item label="流程实例">
          <div>{{ currentInstance?.workflowInstanceCode }}</div>
        </el-form-item>
        <el-form-item label="流程名称">
          <div>{{ currentInstance?.workflowName }}</div>
        </el-form-item>
        <el-form-item label="当前处理人">
          <el-select
            v-model="replaceForm.oldApproveUserCode"
            placeholder="请选择原处理人"
            style="width: 100%"
          >
            <el-option
              v-for="user in currentInstance?.currentDealUser || []"
              :key="user.accountCode"
              :label="user.accountName"
              :value="user.accountCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="新处理人">
          <el-select
            v-model="replaceForm.newApproveUserCode"
            filterable
            placeholder="请选择新处理人"
            style="width: 100%"
          >
            <el-option
              v-for="user in userList"
              :key="user.accountCode"
              :label="user.employeeName + ' (' + user.accountCode + ')'"
              :value="user.accountCode"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replaceDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="replaceLoading" @click="submitReplace">确定</el-button>
      </template>
    </el-dialog>

    <!-- 审批详情弹窗 -->
    <el-dialog
      v-model="approvalDetailVisible"
      title="审批详情"
      width="750px"
      :close-on-click-modal="false"
    >
      <div v-loading="approvalDetailLoading">
        <template v-if="approvalDetailData">
          <!-- 基本信息 -->
          <div class="detail-section">
            <div class="detail-row">
              <span class="detail-label">提交人：</span>
              <span>{{ approvalDetailData.submitUser || '-' }}</span>
              <span class="detail-label" style="margin-left: 24px">提交时间：</span>
              <span>{{ approvalDetailData.submitTime || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">业务类型：</span>
              <span>{{ getBusinessTypeLabel(approvalDetailData.businessType) }}</span>
              <span class="detail-label" style="margin-left: 24px">业务单号：</span>
              <span>{{ approvalDetailData.businessCode || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">审批状态：</span>
              <el-tag :type="getStatusType(approvalDetailData.workflowInstanceStatus)" size="small">
                {{ getStatusLabel(approvalDetailData.workflowInstanceStatus) }}
              </el-tag>
              <span v-if="approvalDetailData.workflowInstanceDesc" style="margin-left: 12px; color: #909399">
                {{ approvalDetailData.workflowInstanceDesc }}
              </span>
            </div>
          </div>

          <!-- 审批流程记录 -->
          <div class="detail-section">
            <div class="section-title">审批流程</div>
            <div
              v-if="approvalDetailData.workflowRecordNodeVOList && approvalDetailData.workflowRecordNodeVOList.length"
              class="approval-flow"
            >
              <div
                v-for="(node, index) in approvalDetailData.workflowRecordNodeVOList"
                :key="index"
                class="flow-node"
              >
                <!-- 节点头部 -->
                <div class="flow-node-header">
                  <div class="node-index">{{ index + 1 }}</div>
                  <div class="node-title">{{ node.workflowNodeName }}</div>
                  <el-tag :type="getNodeStatusType(node.workflowNodeType === 3 && node.workflowNodeStatus === 2 ? 0 : node.workflowNodeStatus)" size="small">
                    {{ getNodeStatusLabel(node.workflowNodeType === 3 && node.workflowNodeStatus === 2 ? 0 : node.workflowNodeStatus) }}
                  </el-tag>
                </div>
                <!-- 节点信息 -->
                <div class="flow-node-info">
                  <div class="info-item">
                    <span class="info-label">节点类型：</span>
                    <span>{{ getNodeTypeLabel(node.workflowNodeType) }}</span>
                  </div>
                  <div class="info-item" v-if="node.workflowNodeType !== 3 && node.workflowNodeType !== 4">
                    <span class="info-label">审批方式：</span>
                    <span>{{ node.approvalMethod === 1 ? '或签' : node.approvalMethod === 2 ? '会签' : '-' }}</span>
                  </div>
                  <div class="info-item" v-if="node.workflowNodeType !== 3 && node.nodeArriveTime">
                    <span class="info-label">到达时间：</span>
                    <span>{{ node.nodeArriveTime }}</span>
                  </div>
                  <div class="info-item" v-if="node.workflowNodeType === 3 && node.nodeDealTime">
                    <span class="info-label">提交时间：</span>
                    <span>{{ node.nodeDealTime }}</span>
                  </div>
                  <div class="info-item" v-if="node.workflowNodeType !== 3 && node.nodeDealTime">
                    <span class="info-label">处理时间：</span>
                    <span>{{ node.nodeDealTime }}</span>
                  </div>
                </div>
                <!-- 审批人列表（尾节点隐藏） -->
                <template v-if="node.workflowNodeType !== 4">
                  <div v-if="node.nodeApproveVOList && node.nodeApproveVOList.length" class="flow-approvers">
                    <div class="approvers-title">{{ node.workflowNodeType === 3 ? '提交人' : '审批人' }}</div>
                    <div
                      v-for="(approver, aidx) in node.nodeApproveVOList"
                      :key="aidx"
                      class="approver-card"
                    >
                      <div class="approver-main">
                        <span class="approver-name">{{ approver.workflowNodeApprovalUserName || '-' }}</span>
                        <el-tag v-if="node.workflowNodeType !== 3" :type="getApproverStatusType(approver.status)" size="small">
                          {{ getApproverStatusLabel(approver.status) }}
                        </el-tag>
                      </div>
                      <div class="approver-detail" v-if="node.workflowNodeType !== 3 && approver.arriveTime">
                        <span class="info-label">到达：</span>{{ approver.arriveTime }}
                      </div>
                      <div class="approver-detail" v-if="node.workflowNodeType !== 3 && approver.workflowNodeApprovalTime">
                        <span class="info-label">审批：</span>{{ approver.workflowNodeApprovalTime }}
                      </div>
                      <div class="approver-detail" v-if="approver.workflowNodeApprovalRemark">
                        <span class="info-label">意见：</span>{{ approver.workflowNodeApprovalRemark }}
                      </div>
                    </div>
                  </div>
                  <div v-else class="no-approver">暂无审批人</div>
                </template>
                <!-- 连接线 -->
                <div v-if="index < approvalDetailData.workflowRecordNodeVOList.length - 1" class="flow-connector"></div>
              </div>
            </div>
            <div v-else class="empty-text">暂无审批记录</div>
          </div>
        </template>
        <div v-else-if="!approvalDetailLoading" class="empty-text">暂无数据</div>
      </div>
      <template #footer>
        <el-button @click="approvalDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getWorkflowInstanceList, replaceApprovalUser, getBusinessDocWorkflowDetail } from '@/api/workflowCenter'
import { getAccountList } from '@/api/account'
import { getBusinessTypeOptions } from '@/api/workflowDefinition'
import { WorkflowStatusMap } from '@/types/workflowCenter'
import type { WorkflowInstanceVO } from '@/types/workflowCenter'
import type { AccountDTO } from '@/api/account'
import type { EnumOption } from '@/types/workflow'

// 查询条件
const query = reactive({
  workflowInstanceCode: '',
})

// 分页
const pagination = reactive({
  pageNo: 1,
  pageSize: 10,
  total: 0,
})

// 表格数据
const tableData = ref<WorkflowInstanceVO[]>([])
const loading = ref(false)

// 用户列表
const userList = ref<AccountDTO[]>([])

// 业务类型选项
const businessTypeOptions = ref<EnumOption[]>([])

// 替换审批人弹窗
const replaceDialogVisible = ref(false)
const replaceLoading = ref(false)
const currentInstance = ref<WorkflowInstanceVO | null>(null)
const replaceForm = reactive({
  oldApproveUserCode: '',
  newApproveUserCode: '',
})

// 审批详情弹窗
const approvalDetailVisible = ref(false)
const approvalDetailLoading = ref(false)
const approvalDetailData = ref<any>(null)

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      pageNo: pagination.pageNo,
      pageSize: pagination.pageSize,
    }
    if (query.workflowInstanceCode) {
      params.workflowInstanceCode = query.workflowInstanceCode
    }

    const data = await getWorkflowInstanceList(params)
    tableData.value = data.list || []
    pagination.total = data.totalCount || 0
  } catch (error) {
    console.error('加载数据失败', error)
    ElMessage.error('加载数据失败')
    tableData.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  pagination.pageNo = 1
  loadData()
}

// 重置
const resetQuery = () => {
  query.workflowInstanceCode = ''
  pagination.pageNo = 1
  loadData()
}

// 翻页
const handlePageChange = (page: number) => {
  pagination.pageNo = page
  loadData()
}

// 切换每页条数
const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  pagination.pageNo = 1
  loadData()
}

// 获取状态标签
const getStatusLabel = (status: number): string => {
  return WorkflowStatusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status: number): string => {
  if (status === 0) return 'info' // 已提交
  if (status === 1 || status === 5) return 'warning' // 处理中、待处理
  if (status === 2 || status === 6 || status === 9) return 'success' // 已审批通过、系统代审批通过、已结束
  if (status === 3) return 'info' // 已挂起
  if (status === -1 || status === 4) return 'danger' // 已驳回、已失效
  return 'info'
}

// 获取业务类型标签
const getBusinessTypeLabel = (code: string): string => {
  const opt = businessTypeOptions.value.find((o) => o.value === code)
  return opt ? opt.label : code
}

// 打开替换审批人弹窗
const handleReplaceUser = (row: WorkflowInstanceVO) => {
  currentInstance.value = row
  replaceForm.oldApproveUserCode = ''
  replaceForm.newApproveUserCode = ''
  replaceDialogVisible.value = true
}

// 提交替换审批人
const submitReplace = async () => {
  if (!replaceForm.oldApproveUserCode) {
    ElMessage.warning('请选择原处理人')
    return
  }
  if (!replaceForm.newApproveUserCode) {
    ElMessage.warning('请选择新处理人')
    return
  }
  if (replaceForm.oldApproveUserCode === replaceForm.newApproveUserCode) {
    ElMessage.warning('新处理人不能与原处理人相同')
    return
  }

  replaceLoading.value = true
  try {
    await replaceApprovalUser({
      workflowInstanceCode: currentInstance.value!.workflowInstanceCode,
      workflowInstanceNodeCode: currentInstance.value!.workflowInstanceNodeCode,
      oldApproveUserCode: replaceForm.oldApproveUserCode,
      newApproveUserCode: replaceForm.newApproveUserCode,
    })
    ElMessage.success('替换成功')
    replaceDialogVisible.value = false
    loadData()
  } catch (error: any) {
    console.error('替换失败', error)
    ElMessage.error(error.message || '替换失败')
  } finally {
    replaceLoading.value = false
  }
}

// 打开审批详情弹窗
const handleViewApprovalDetail = async (row: WorkflowInstanceVO) => {
  approvalDetailVisible.value = true
  approvalDetailLoading.value = true
  approvalDetailData.value = null
  try {
    const result = await getBusinessDocWorkflowDetail({
      workflowInstanceCode: row.workflowInstanceCode,
    })
    approvalDetailData.value = result
  } catch (error: any) {
    console.error('加载审批详情失败', error)
    ElMessage.error(error.message || '加载审批详情失败')
  } finally {
    approvalDetailLoading.value = false
  }
}

// 节点状态标签
const getNodeStatusLabel = (status: number): string => {
  return WorkflowStatusMap[status] || '未知'
}

// 节点状态类型
const getNodeStatusType = (status: number): string => {
  return getStatusType(status)
}

// 节点时间线类型
const getNodeTimelineType = (status: number): string => {
  return getStatusType(status)
}

// 节点类型标签
const getNodeTypeLabel = (type: number): string => {
  const map: Record<number, string> = {
    0: '审批节点',
    1: '抄送节点',
    3: '开始节点',
    4: '结束节点',
  }
  return map[type] || '未知'
}

// 审批人状态标签
const getApproverStatusLabel = (status: number): string => {
  return WorkflowStatusMap[status] || '未知'
}

// 审批人状态类型
const getApproverStatusType = (status: number): string => {
  return getStatusType(status)
}

// 加载用户列表
const loadUserList = async () => {
  try {
    userList.value = await getAccountList()
  } catch (error) {
    console.error('加载用户列表失败', error)
  }
}

// 加载业务类型选项
const loadBusinessTypeOptions = async () => {
  try {
    businessTypeOptions.value = await getBusinessTypeOptions()
  } catch (error) {
    console.error('加载业务类型失败', error)
  }
}

// 初始化
onMounted(() => {
  loadData()
  loadUserList()
  loadBusinessTypeOptions()
})
</script>

<style scoped lang="less">
.workflow-center {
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

    .pagination-wrap {
      margin-top: 16px;
      display: flex;
      justify-content: flex-end;
    }
  }
}

.detail-section {
  margin-bottom: 20px;

  .section-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
  }

  .detail-row {
    display: flex;
    align-items: center;
    margin-bottom: 10px;
    font-size: 13px;

    .detail-label {
      color: #909399;
    }
  }
}

.approval-flow {
  .flow-node {
    position: relative;
    padding: 12px 16px;
    background: #f5f7fa;
    border-radius: 6px;
    margin-bottom: 8px;

    .flow-node-header {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 10px;

      .node-index {
        width: 22px;
        height: 22px;
        background: #409eff;
        color: #fff;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        font-weight: 600;
      }

      .node-title {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }
    }

    .flow-node-info {
      padding-left: 32px;
      margin-bottom: 10px;

      .info-item {
        font-size: 12px;
        color: #606266;
        margin-bottom: 4px;

        .info-label {
          color: #909399;
        }
      }
    }

    .flow-approvers {
      margin-left: 32px;
      padding: 10px 12px;
      background: #fff;
      border-radius: 4px;
      border: 1px solid #ebeef5;

      .approvers-title {
        font-size: 12px;
        color: #909399;
        margin-bottom: 8px;
      }

      .approver-card {
        padding: 8px 0;
        border-bottom: 1px dashed #ebeef5;

        &:last-child {
          border-bottom: none;
          padding-bottom: 0;
        }

        .approver-main {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 4px;

          .approver-name {
            font-size: 13px;
            font-weight: 500;
            color: #303133;
          }
        }

        .approver-detail {
          font-size: 12px;
          color: #606266;
          margin-top: 2px;

          .info-label {
            color: #909399;
          }
        }
      }
    }

    .no-approver {
      margin-left: 32px;
      font-size: 12px;
      color: #c0c4cc;
    }

    .flow-connector {
      position: absolute;
      left: 50%;
      bottom: -10px;
      width: 2px;
      height: 12px;
      background: #dcdfe6;
      transform: translateX(-50%);
    }
  }
}

.empty-text {
  color: #c0c4cc;
  font-size: 13px;
  text-align: center;
  padding: 20px 0;
}
</style>
