<template>
  <div class="instance-detail">
    <el-page-header @back="$router.back()">
      <template #content>
        <span class="page-title">审批详情</span>
      </template>
    </el-page-header>

    <template v-if="detail">
      <!-- 基本信息 -->
      <el-card shadow="never" class="section-card">
        <template #header><span>基本信息</span></template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="实例编码">{{ detail.workflowInstanceCode }}</el-descriptions-item>
          <el-descriptions-item label="业务类型">{{ detail.businessType }}</el-descriptions-item>
          <el-descriptions-item label="业务单号">{{ detail.businessCode }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ detail.submitUser }}</el-descriptions-item>
          <el-descriptions-item label="提交人工号">{{ detail.submitEmployeeId }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.submitTime }}</el-descriptions-item>
          <el-descriptions-item label="当前状态" :span="3">
            <el-tag :type="statusType(detail.workflowInstanceStatus)" size="small">
              {{ StatusMap[detail.workflowInstanceStatus] || '--' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.workflowInstanceDesc" label="描述" :span="3">
            {{ detail.workflowInstanceDesc }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 业务单据快照 -->
      <el-card shadow="never" class="section-card">
        <template #header><span>业务单据</span></template>
        <div class="business-doc-placeholder">
          业务单据快照
        </div>
      </el-card>

      <!-- 审批记录 -->
      <el-card shadow="never" class="section-card">
        <template #header><span>审批记录（{{ detail.workflowRecordNodeVOList?.length || 0 }}）</span></template>
        <div class="approval-timeline">
          <div
            v-for="(node, ni) in detail.workflowRecordNodeVOList || []"
            :key="node.workflowNodeCode"
            class="timeline-node"
          >
            <div class="timeline-dot" :class="dotClass(node.workflowNodeStatus)" />
            <div v-if="ni < (detail.workflowRecordNodeVOList?.length || 0) - 1" class="timeline-line" />

            <div class="timeline-content">
              <div class="node-header">
                <span class="node-name">{{ node.workflowNodeName }}</span>
                <el-tag size="small" :type="nodeStatusType(node.workflowNodeType === 3 && node.workflowNodeStatus === 2 ? 0 : node.workflowNodeStatus)">
                  {{ nodeStatusLabel(node.workflowNodeType === 3 && node.workflowNodeStatus === 2 ? 0 : node.workflowNodeStatus) }}
                </el-tag>
                <span class="node-type-tag">{{ nodeTypeLabel(node.workflowNodeType) }}</span>
                <span v-if="node.workflowNodeType !== 3 && node.workflowNodeType !== 4 && node.approvalMethod === 2" class="approval-method">会签</span>
                <span v-if="node.workflowNodeType !== 3 && node.workflowNodeType !== 4 && node.approvalMethod !== 2" class="approval-method">或签</span>
              </div>

              <div v-if="node.workflowNodeType === 3 && node.nodeDealTime" class="approver-time" style="margin-bottom: 8px; font-size: 12px; color: #666;">
                提交时间：{{ node.nodeDealTime }}
              </div>

              <template v-if="node.workflowNodeType !== 4">
              <div v-if="node.nodeApproveVOList?.length" class="approver-list">
                <div
                  v-for="(approve, ai) in node.nodeApproveVOList"
                  :key="ai"
                  class="approver-item"
                >
                  <div class="approver-avatar">
                    {{ approve.workflowNodeApprovalUserName?.charAt(0) || '?' }}
                  </div>
                  <div class="approver-info">
                    <div class="approver-name">
                      <span v-if="node.workflowNodeType === 3" style="font-size: 12px; color: #909399; margin-right: 4px;">提交人:</span>
                      {{ approve.workflowNodeApprovalUserName }}
                      <span class="approver-code">({{ approve.workflowNodeApprovalUserCode }})</span>
                    </div>
                    <div v-if="node.workflowNodeType !== 3" class="approver-status">
                      <el-tag size="small" :type="approveStatusType(approve.status)" round>
                        {{ approveStatusLabel(approve.status, approve.approvalMethod) }}
                      </el-tag>
                    </div>
                    <div v-if="node.workflowNodeType !== 3" class="approver-time">
                      <template v-if="approve.arriveTime">到达: {{ approve.arriveTime }}</template>
                      <template v-if="approve.workflowNodeApprovalTime"> &nbsp;|&nbsp; 处理: {{ approve.workflowNodeApprovalTime }}</template>
                    </div>
                    <div v-if="approve.workflowNodeApprovalRemark" class="approver-remark">
                      {{ approve.workflowNodeApprovalRemark }}
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="no-approver">暂无审批人</div>
              </template>
            </div>
          </div>
        </div>
      </el-card>
    </template>

    <div v-else v-loading="loading" style="height:300px;display:flex;align-items:center;justify-content:center">
      加载中...
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getInstanceDetail } from '@/api/workflowDetail'
import type { WorkflowInstanceDetail } from '@/api/workflowDetail'

const route = useRoute()
const loading = ref(false)
const detail = ref<WorkflowInstanceDetail>()

const StatusMap: Record<number, string> = {
  0: '已提交', 1: '处理中', 2: '已通过', 3: '已挂起',
  4: '已失效', 5: '待处理', '-1': '已驳回', 9: '已结束',
}

const NodeTypeMap: Record<number, string> = {
  0: '审批', 1: '抄送', 3: '开始', 4: '结束',
}

function statusType(s: number): string {
  if (s === 2 || s === 9) return 'success'
  if (s === -1 || s === 4) return 'danger'
  if (s === 1 || s === 5) return 'warning'
  return 'info'
}

function nodeStatusType(s: number): string {
  if (s === 2) return 'success'
  if (s === -1) return 'danger'
  if (s === 1 || s === 5) return 'warning'
  if (s === 4) return 'info'
  return 'info'
}

function nodeStatusLabel(s: number): string {
  return StatusMap[s] || '--'
}

function nodeTypeLabel(t: number): string {
  return NodeTypeMap[t] || '--'
}

function dotClass(s: number): string {
  if (s === 2) return 'dot-approved'
  if (s === -1) return 'dot-rejected'
  if (s === 1 || s === 5) return 'dot-pending'
  if (s === 4) return 'dot-invalid'
  return 'dot-default'
}

function approveStatusType(status: number): string {
  if (status === 2) return 'success'
  if (status === -1) return 'danger'
  if (status === 1 || status === 5) return 'warning'
  if (status === 4) return 'info'
  return 'info'
}

function approveStatusLabel(status: number, method: number): string {
  if (status === 2) return method === 2 ? '自动通过' : '已通过'
  if (status === -1) return '已驳回'
  if (status === 1 || status === 5) return '待审批'
  if (status === 4) return '已失效'
  return '--'
}

onMounted(async () => {
  const instanceCode = route.params.instanceCode as string
  const accountCode = route.query.accountCode as string || ''
  if (!instanceCode) {
    ElMessage.error('缺少实例编码')
    return
  }

  loading.value = true
  try {
    const data = await getInstanceDetail({
      workflowInstanceCode: instanceCode,
      accountCode: accountCode,
    })
    detail.value = data
  } catch (e: any) {
    ElMessage.error('加载失败: ' + e.message)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.instance-detail {
  padding: 20px;
}
.page-title {
  font-size: 16px;
  font-weight: 600;
}
.section-card {
  margin-bottom: 16px;
}
.business-doc-placeholder {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 14px;
  background: #fafafa;
  border-radius: 4px;
}

/* 时间线 */
.approval-timeline {
  padding: 8px 0;
}
.timeline-node {
  display: flex;
  position: relative;
  padding-left: 30px;
  padding-bottom: 20px;
}
.timeline-dot {
  position: absolute;
  left: 0;
  top: 4px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 2px solid #d9d9d9;
  background: #fff;
  z-index: 2;
}
.timeline-dot.dot-approved { border-color: #67c23a; background: #e1f3d8; }
.timeline-dot.dot-rejected { border-color: #f56c6c; background: #fde2e2; }
.timeline-dot.dot-pending { border-color: #e6a23c; background: #faecd8; }
.timeline-dot.dot-invalid { border-color: #909399; background: #e9e9e9; }
.timeline-dot.dot-default { border-color: #d9d9d9; }

.timeline-line {
  position: absolute;
  left: 6px;
  top: 18px;
  bottom: -4px;
  width: 2px;
  background: #e4e7ed;
  z-index: 1;
}

.timeline-content {
  flex: 1;
  margin-left: 16px;
}
.node-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}
.node-name {
  font-weight: 600;
  font-size: 14px;
  color: #333;
}
.node-type-tag {
  font-size: 11px;
  color: #999;
  background: #f5f5f5;
  padding: 0 6px;
  border-radius: 3px;
  line-height: 18px;
}
.approval-method {
  font-size: 11px;
  color: #999;
}

.approver-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.approver-item {
  display: flex;
  gap: 10px;
  padding: 10px 12px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
}
.approver-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  flex-shrink: 0;
}
.approver-info {
  flex: 1;
  min-width: 0;
}
.approver-name {
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 2px;
}
.approver-code {
  font-size: 11px;
  color: #999;
  font-weight: 400;
}
.approver-status {
  margin-bottom: 2px;
}
.approver-time {
  font-size: 11px;
  color: #999;
}
.approver-remark {
  margin-top: 4px;
  font-size: 12px;
  color: #666;
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
}
.no-approver {
  font-size: 12px;
  color: #999;
  font-style: italic;
}
</style>
