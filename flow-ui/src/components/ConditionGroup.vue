<template>
  <div class="condition-group" :style="{ marginLeft: depth * 16 + 'px' }">
    <div class="group-header">
      <el-select v-model="model.logicType" size="small" style="width: 100px">
        <el-option value="AND" label="且(AND)" />
        <el-option value="OR" label="或(OR)" />
        <el-option value="NOT" label="非(NOT)" />
      </el-select>
      <el-input
        v-model="model.groupName"
        size="small"
        placeholder="条件组名称(可选)"
        style="width: 150px; margin-left: 8px"
      />
      <div class="group-actions">
        <el-button type="primary" link size="small" @click="addItem">+ 条件</el-button>
        <el-button type="primary" link size="small" @click="addChildGroup">+ 子组</el-button>
        <el-button v-if="depth > 0" type="danger" link size="small" @click="$emit('remove')">删除</el-button>
      </div>
    </div>

    <!-- 条件项列表 -->
    <div v-if="model.itemList && model.itemList.length > 0" class="item-list">
      <div v-for="(item, index) in model.itemList" :key="index" class="condition-item">
        <!-- 左值类型 -->
        <el-select v-model="item.leftValueType" size="small" style="width: 110px" @change="onLeftTypeChange(item)">
          <el-option value="CONSTANT" label="固定参数" />
          <el-option value="PARAMETER" label="业务参数" />
        </el-select>

        <!-- 左值选择 -->
        <el-select
          v-if="item.leftValueType === 'CONSTANT'"
          v-model="item.leftConstantCode"
          size="small"
          style="width: 150px"
          placeholder="选择固定参数"
          filterable
        >
          <el-option
            v-for="opt in fixedParamOptions"
            :key="opt.code"
            :label="opt.name"
            :value="opt.code"
          />
        </el-select>
        <el-select
          v-else
          v-model="item.leftParameterCode"
          size="small"
          style="width: 150px"
          placeholder="选择业务参数"
          filterable
        >
          <el-option
            v-for="opt in businessParamOptions"
            :key="opt.code"
            :label="opt.name"
            :value="opt.code"
          />
        </el-select>

        <!-- 操作符 -->
        <el-select v-model="item.operatorCode" size="small" style="width: 120px" placeholder="操作符">
          <el-option
            v-for="op in operatorOptions"
            :key="op.code"
            :label="op.name"
            :value="op.code"
          />
        </el-select>

        <!-- 右值 -->
        <el-input
          v-model="item.rightLiteralValue"
          size="small"
          placeholder="条件值"
          style="flex: 1; min-width: 120px"
        />

        <!-- 删除按钮 -->
        <el-button type="danger" link size="small" @click="removeItem(index)">删除</el-button>
      </div>
    </div>

    <!-- 子条件组 -->
    <div v-if="model.childGroups && model.childGroups.length > 0" class="child-groups">
      <ConditionGroup
        v-for="(child, index) in model.childGroups"
        :key="index"
        v-model="model.childGroups[index]"
        :left-value-options="leftValueOptions"
        :operator-options="operatorOptions"
        :depth="depth + 1"
        @remove="removeChildGroup(index)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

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

const props = defineProps<{
  modelValue: ConditionGroupType
  leftValueOptions: LeftValueOption[]
  operatorOptions: OperatorOption[]
  depth: number
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: ConditionGroupType): void
  (e: 'remove'): void
}>()

const model = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val),
})

const fixedParamOptions = computed(() =>
  props.leftValueOptions.filter((opt) => opt.type === 'FIXED')
)

const businessParamOptions = computed(() =>
  props.leftValueOptions.filter((opt) => opt.type === 'BUSINESS')
)

const addItem = () => {
  const current = model.value.itemList || []
  model.value = {
    ...model.value,
    itemList: [
      ...current,
      {
        leftValueType: 'CONSTANT',
        leftConstantCode: '',
        operatorCode: 'EQ',
        rightValueType: 'STRING',
        rightLiteralValue: '',
      },
    ],
  }
}

const removeItem = (index: number) => {
  const newList = [...model.value.itemList]
  newList.splice(index, 1)
  model.value = {
    ...model.value,
    itemList: newList,
  }
}

const addChildGroup = () => {
  const current = model.value.childGroups || []
  model.value = {
    ...model.value,
    childGroups: [
      ...current,
      {
        logicType: 'AND',
        groupName: '',
        itemList: [],
        childGroups: [],
      },
    ],
  }
}

const removeChildGroup = (index: number) => {
  const newList = [...model.value.childGroups]
  newList.splice(index, 1)
  model.value = {
    ...model.value,
    childGroups: newList,
  }
}

const onLeftTypeChange = (item: ConditionItem) => {
  item.leftConstantCode = ''
  item.leftParameterCode = ''
}
</script>

<style scoped lang="less">
.condition-group {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  background: #fff;
  margin-bottom: 8px;

  .group-header {
    display: flex;
    align-items: center;
    margin-bottom: 8px;

    .group-actions {
      margin-left: auto;
      display: flex;
      gap: 8px;
    }
  }

  .item-list {
    padding-left: 12px;
    border-left: 2px solid #e4e7ed;
  }

  .condition-item {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    flex-wrap: wrap;
  }

  .child-groups {
    margin-top: 8px;
    padding-left: 12px;
    border-left: 2px solid #c0c4cc;
  }
}
</style>
