<template>
  <div class="condition-definition">
    <div class="condition-header">
      <span class="condition-title">条件定义</span>
      <el-button
        v-if="!modelValue || modelValue.length === 0"
        type="primary"
        link
        size="small"
        @click="addGroup"
      >
        + 添加条件组
      </el-button>
      <el-button
        v-else
        type="danger"
        link
        size="small"
        @click="removeGroup(0)"
      >
        删除条件组
      </el-button>
    </div>

    <div v-if="modelValue && modelValue.length > 0" class="condition-groups">
      <ConditionGroup
        v-for="(group, index) in modelValue"
        :key="index"
        v-model="modelValue[index]"
        :left-value-options="leftValueOptions"
        :operator-options="operatorOptions"
        :depth="0"
      />
    </div>
    <div v-else class="empty-text">暂未配置条件</div>
  </div>
</template>

<script setup lang="ts">
import ConditionGroup from './ConditionGroup.vue'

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

interface ConditionGroupType {
  logicType: string
  groupName?: string
  itemList: ConditionItem[]
  childGroups: ConditionGroupType[]
}

interface LeftValueOption {
  code: string
  name: string
  type: string
  fieldType: string
  typeLabel: string
}

interface OperatorOption {
  code: string
  name: string
  symbol: string
}

defineProps<{
  modelValue: ConditionGroupType[]
  leftValueOptions: LeftValueOption[]
  operatorOptions: OperatorOption[]
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: ConditionGroupType[]): void
}>()

const modelValue = defineModel<ConditionGroupType[]>({ default: () => [] })

const addGroup = () => {
  const current = modelValue.value || []
  modelValue.value = [
    ...current,
    {
      logicType: 'AND',
      groupName: '',
      itemList: [],
      childGroups: [],
    },
  ]
}

const removeGroup = (index: number) => {
  const newList = [...modelValue.value]
  newList.splice(index, 1)
  modelValue.value = newList
}
</script>

<style scoped lang="less">
.condition-definition {
  margin-top: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;

  .condition-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;

    .condition-title {
      font-size: 13px;
      font-weight: 600;
      color: #606266;
    }
  }

  .condition-groups {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .empty-text {
    color: #c0c4cc;
    font-size: 12px;
    text-align: center;
    padding: 12px 0;
  }
}
</style>
