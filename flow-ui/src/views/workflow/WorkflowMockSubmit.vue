<template>
  <div class="mock-submit">
    <el-page-header @back="$router.push('/')">
      <template #content><span class="page-title">模拟提交</span></template>
    </el-page-header>

    <el-card shadow="never" class="section-card">
      <template #header><span>发起审批流程</span></template>

      <el-form :model="form" label-width="120px" size="small" class="submit-form">
        <el-form-item label="审批流程" required>
          <el-select v-model="form.workflowCode" filterable placeholder="选择流程定义" style="width:100%">
            <el-option
              v-for="wf in workflowList"
              :key="wf.workflowCode"
              :label="wf.workflowName"
              :value="wf.workflowCode"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="业务类型" required>
          <el-select v-model="form.businessType" style="width:100%">
            <el-option v-for="b in businessTypeOptions" :key="b.value" :label="b.label" :value="b.value" />
          </el-select>
        </el-form-item>

        <el-form-item label="业务单号" required>
          <el-input v-model="form.businessCode" placeholder="如 BIZ_001" />
        </el-form-item>

        <el-form-item label="提交人" required>
          <el-select v-model="form.submitUserCode" filterable placeholder="选择提交人" style="width:100%">
            <el-option
              v-for="u in userList"
              :key="u.accountCode"
              :label="u.employeeName + ' (' + u.accountCode + ')'"
              :value="u.accountCode"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="协会编码">
          <el-input v-model="form.associationCode" placeholder="COMPANY_001" />
        </el-form-item>

        <el-form-item label="公司编码">
          <el-input v-model="form.companyCode" placeholder="COMPANY_001" />
        </el-form-item>

        <el-form-item label="业务快照(JSON)">
          <el-input
            v-model="form.businessSnapshot"
            type="textarea"
            :rows="4"
            placeholder='如 {"amount": 3000}'
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交审批</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <div class="result-area">
        <el-alert
          v-if="result"
          :title="result.success ? '提交成功' : '提交失败'"
          :type="result.success ? 'success' : 'error'"
          :description="result.message"
          show-icon
          :closable="false"
        />
        <div v-if="result?.instanceCode" class="instance-code">
          实例编码：<el-tag>{{ result.instanceCode }}</el-tag>
          <el-button size="small" link type="primary" @click="viewInstance(result.instanceCode)">查看详情</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getWorkflowSimpleList, getBusinessTypeOptions } from '@/api/workflowDefinition'
import { submitWorkflow } from '@/api/workflowCenter'
import { getAccountList } from '@/api/account'
import type { WorkflowSimpleVO, EnumOption } from '@/types/workflow'
import type { AccountDTO } from '@/api/account'

const router = useRouter()
const submitting = ref(false)
const workflowList = ref<WorkflowSimpleVO[]>([])
const userList = ref<AccountDTO[]>([])
const businessTypeOptions = ref<EnumOption[]>([])

const form = ref({
  workflowCode: '',
  businessType: 'meeting_create',
  businessCode: '',
  submitUserCode: '',
  associationCode: 'COMPANY_001',
  companyCode: 'COMPANY_001',
  businessSnapshot: '{"amount": 3000}',
})

const result = ref<{ success: boolean; message: string; instanceCode?: string } | null>(null)

async function handleSubmit() {
  if (!form.value.submitUserCode) { ElMessage.warning('请选择提交人'); return }
  if (!form.value.businessCode) { ElMessage.warning('请输入业务单号'); return }
  if (!form.value.businessType) { ElMessage.warning('请选择业务类型'); return }

  submitting.value = true
  result.value = null
  try {
    const instanceCode = await submitWorkflow({
      workflowCode: form.value.workflowCode || undefined,
      submitUserCode: form.value.submitUserCode,
      businessCode: form.value.businessCode,
      businessType: form.value.businessType,
      companyCode: form.value.companyCode,
      businessSnapshot: form.value.businessSnapshot || undefined,
    })
    result.value = {
      success: true,
      message: '审批流程已发起',
      instanceCode: instanceCode,
    }
    ElMessage.success('提交成功')
  } catch (e: any) {
    result.value = {
      success: false,
      message: e.message || '提交失败',
    }
    ElMessage.error(e.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  form.value = {
    workflowCode: '',
    businessType: 'meeting_create',
    businessCode: '',
    submitUserCode: '',
    associationCode: 'COMPANY_001',
    companyCode: 'COMPANY_001',
    businessSnapshot: '{"amount": 3000}',
  }
  result.value = null
}

function viewInstance(instanceCode: string) {
  router.push(`/workflow/instance/detail/${instanceCode}`)
}

onMounted(async () => {
  try {
    const [wfList, users, btList] = await Promise.all([
      getWorkflowSimpleList(),
      getAccountList(),
      getBusinessTypeOptions(),
    ])
    workflowList.value = wfList || []
    userList.value = users
    businessTypeOptions.value = btList || []
  } catch (e: any) {
    ElMessage.warning('加载数据失败: ' + e.message)
  }
})
</script>

<style scoped>
.mock-submit {
  padding: 20px;
}
.page-title {
  font-size: 16px;
  font-weight: 600;
}
.section-card {
  max-width: 720px;
  margin-top: 16px;
}
.submit-form {
  margin-top: 8px;
}
.result-area {
  margin-top: 8px;
}
.instance-code {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
