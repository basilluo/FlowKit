<template>
  <div class="graph-designer">
    <!-- 顶部工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <el-divider direction="vertical" />
        <el-input
          v-model="workflowName"
          placeholder="请输入流程名称"
          style="width: 200px"
          clearable
          :disabled="isViewMode"
        />
        <el-input
          v-model="workflowDesc"
          placeholder="流程描述（可选）"
          style="width: 200px; margin-left: 12px"
          clearable
          :disabled="isViewMode"
        />
      </div>
      <div class="toolbar-right">
        <template v-if="!isViewMode">
          <el-button @click="goBack">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存流程</el-button>
        </template>
        <template v-else>
          <el-button type="primary" @click="goToEdit">编辑</el-button>
        </template>
      </div>
    </div>

    <div class="designer-content">
      <!-- 左侧节点面板 -->
      <div class="node-panel" v-if="!isViewMode">
        <div class="panel-header">节点类型</div>
        <div class="node-list">
          <div
            v-for="item in nodeTypeList"
            :key="item.type"
            class="node-item"
            draggable="true"
            @dragstart="handleDragStart($event, item)"
          >
            <div class="node-icon" :style="{ background: item.color }">
              <el-icon :size="20"><component :is="item.icon" /></el-icon>
            </div>
            <div class="node-name">{{ item.name }}</div>
          </div>
        </div>
      </div>

      <!-- 中间画布容器 -->
      <div
        class="canvas-container"
        ref="canvasContainerRef"
        @mousedown="startCanvasDrag"
        @mousemove="handleCanvasMouseMove"
        @mouseup="endCanvasDrag"
        @mouseleave="endCanvasDrag"
        @wheel.prevent="handleWheel"
      >
        <!-- 缩放控制 -->
        <div class="zoom-controls">
          <el-button-group>
            <el-button size="small" @click="zoomOut">
              <el-icon><ZoomOut /></el-icon>
            </el-button>
            <el-button size="small" @click="resetZoom">{{ Math.round(zoom * 100) }}%</el-button>
            <el-button size="small" @click="zoomIn">
              <el-icon><ZoomIn /></el-icon>
            </el-button>
          </el-button-group>
        </div>

        <!-- 可缩放和拖拽的画布 -->
        <div
          class="canvas"
          ref="canvasRef"
          :style="{
            transform: `translate(${canvasOffset.x}px, ${canvasOffset.y}px) scale(${zoom})`,
            transformOrigin: '0 0',
          }"
          @dragover.prevent="handleDragOver"
          @drop="handleDrop"
          @click="handleCanvasClick"
        >
          <!-- 网格背景 -->
          <div class="grid-bg"></div>

          <!-- 连线层 -->
          <svg class="edge-layer" ref="svgRef">
            <defs>
              <marker
                id="arrowhead"
                markerWidth="10"
                markerHeight="7"
                refX="9"
                refY="3.5"
                orient="auto"
              >
                <polygon points="0 0, 10 3.5, 0 7" fill="#6366f1" />
              </marker>
            </defs>
            <g v-for="edge in edges" :key="edge.id">
              <!-- 透明的宽路径用于捕获鼠标事件 -->
              <path
                :d="getEdgePath(edge)"
                stroke="transparent"
                stroke-width="12"
                fill="none"
                class="edge-hit-area"
                @mouseenter="!isViewMode && (hoverEdgeId = edge.id)"
                @mouseleave="!isViewMode && (hoverEdgeId = null)"
              />
              <!-- 实际显示的连线 -->
              <path
                :d="getEdgePath(edge)"
                :stroke="!isViewMode && hoverEdgeId === edge.id ? '#ff4d4f' : '#6366f1'"
                stroke-width="2"
                fill="none"
                marker-end="url(#arrowhead)"
                class="edge-path"
                @mouseenter="!isViewMode && (hoverEdgeId = edge.id)"
                @mouseleave="!isViewMode && (hoverEdgeId = null)"
              />
              <!-- 连线删除按钮（仅在编辑模式下显示） -->
              <g
                v-if="!isViewMode && hoverEdgeId === edge.id"
                class="edge-delete"
                @click.stop="deleteEdge(edge.id)"
                @mouseenter="hoverEdgeId = edge.id"
                @mouseleave="hoverEdgeId = null"
              >
                <circle
                  :cx="getEdgeCenter(edge).x"
                  :cy="getEdgeCenter(edge).y"
                  r="10"
                  fill="#ff4d4f"
                  class="delete-btn"
                  style="cursor: pointer"
                />
                <text
                  :x="getEdgeCenter(edge).x"
                  :y="getEdgeCenter(edge).y + 4"
                  text-anchor="middle"
                  fill="#fff"
                  font-size="12"
                  style="pointer-events: none"
                >
                  x
                </text>
              </g>
            </g>
            <!-- 正在绘制的连线 -->
            <path
              v-if="drawingEdge"
              :d="getDrawingEdgePath()"
              stroke="#6366f1"
              stroke-width="2"
              stroke-dasharray="5,5"
              fill="none"
            />
          </svg>

          <!-- 节点层 -->
          <div
            v-for="node in nodes"
            :key="node.id"
            class="canvas-node"
            :class="{
              selected: selectedNodeId === node.id,
              'is-logic': node.type === GraphNodeType.LOGIC,
            }"
            :style="{ left: node.x + 'px', top: node.y + 'px' }"
            @mousedown.stop="!isViewMode && startDragNode($event, node)"
            @click.stop="handleNodeClick(node)"
          >
            <!-- 节点头部（上半部分：节点描述） -->
            <div class="node-header" :style="{ background: getNodeTypeColor(node.type) }">
              <el-icon :size="14"><component :is="getNodeTypeIcon(node.type)" /></el-icon>
              <span class="node-title">{{ node.name }}</span>
            </div>

            <!-- 节点内容（下半部分） -->
            <div class="node-content">
              <!-- 普通节点的内容区域 -->
              <div class="node-body" v-if="node.type !== GraphNodeType.LOGIC">
                <!-- 普通节点内容 -->
              </div>

              <!-- 条件分支节点的分支列表 -->
              <div class="branch-list" v-if="node.type === GraphNodeType.LOGIC && node.data?.branches">
                <div
                  v-for="(branch, index) in node.data.branches"
                  :key="branch.branchId"
                  class="branch-item"
                  :class="{
                    'has-target': branch.targetNodeId,
                    'is-fixed': branch.branchType === 'ELSE'
                  }"
                >
                  <span class="branch-label">{{ branch.branchName }}</span>
                  <!-- 加号放在右侧边框上 -->
                  <div
                    class="branch-handle"
                    @mousedown.stop="!isViewMode && startDrawEdge($event, node.id, branch.branchId)"
                  >
                    <div class="handle handle-output">
                      <el-icon :size="10"><Plus /></el-icon>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 输入连接点（实心点，放在左侧中间 - 下半部分的中间） -->
            <div
              v-if="node.type !== GraphNodeType.START"
              class="handle handle-input"
              @mouseup.stop="!isViewMode && finishDrawEdge(node.id)"
            ></div>

            <!-- 普通节点的输出加号（放在右侧边框上 - 下半部分的中间） -->
            <div
              v-if="node.type !== GraphNodeType.LOGIC && node.type !== GraphNodeType.END"
              class="node-output-handle"
              @mousedown.stop="!isViewMode && startDrawEdge($event, node.id, 'default')"
            >
              <div class="handle handle-output">
                <el-icon :size="10"><Plus /></el-icon>
              </div>
            </div>

            <!-- 删除按钮 -->
            <div class="node-delete" @click.stop="deleteNode(node.id)" v-if="!isViewMode">
              <el-icon><Close /></el-icon>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧属性面板 -->
      <div class="property-panel" v-if="selectedNode">
        <div class="panel-header">
          <span>节点属性</span>
          <el-button link @click="selectedNodeId = null">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="panel-content">
          <el-form label-position="top" :disabled="isViewMode">
            <el-form-item label="节点名称">
              <el-input v-model="selectedNode.name" @change="updateNodeName" />
            </el-form-item>

            <!-- 审批节点、开始节点、结束节点设置 -->
            <template v-if="selectedNode.type === GraphNodeType.APPROVAL ||
                            selectedNode.type === GraphNodeType.START ||
                            selectedNode.type === GraphNodeType.END">
              <el-form-item label="审批方式">
                <el-select v-model="selectedNode.data!.approvalMethod" style="width: 100%">
                  <el-option
                    v-for="a in APPROVAL_METHOD_OPTIONS"
                    :key="a.value"
                    :label="a.label"
                    :value="a.value"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="接收类型">
                <el-select
                  v-model="selectedNode.data!.recipientType"
                  style="width: 100%"
                  clearable
                  placeholder="请选择"
                >
                  <el-option
                    v-for="r in RECIPIENT_TYPE_OPTIONS"
                    :key="r.value"
                    :label="r.label"
                    :value="r.value"
                  />
                </el-select>
              </el-form-item>

              <!-- 接收者规则列表（开始节点和审批节点显示） -->
              <div class="recipient-section" v-if="selectedNode.type !== GraphNodeType.END">
                <div class="section-header">
                  <span>接收者规则</span>
                  <el-button type="primary" link size="small" @click="addRecipient">
                    + 添加接收人
                  </el-button>
                </div>
                <div
                  class="recipient-item"
                  v-for="(recipient, ridx) in selectedNode.data!.recipientList"
                  :key="ridx"
                >
                  <el-select
                    v-model="recipient.approvalRuleType"
                    style="width: 100%"
                    placeholder="审批规则"
                    size="small"
                  >
                    <el-option
                      v-for="rt in approvalRuleOptions"
                      :key="rt.value"
                      :label="rt.label"
                      :value="rt.value"
                    />
                  </el-select>
                  <el-select
                    v-model="recipient.paramValue"
                    multiple
                    filterable
                    collapse-tags
                    collapse-tags-tooltip
                    :loading="accountLoading"
                    placeholder="请选择人员"
                    style="width: 100%; margin-top: 8px"
                    size="small"
                  >
                    <el-option
                      v-for="opt in accountOptions"
                      :key="opt.value"
                      :label="opt.label"
                      :value="opt.value"
                    />
                  </el-select>
                  <el-button
                    type="danger"
                    link
                    size="small"
                    @click="removeRecipient(ridx)"
                    style="margin-top: 4px"
                  >
                    删除
                  </el-button>
                </div>
                <div
                  v-if="!selectedNode.data!.recipientList?.length"
                  class="empty-tip"
                >
                  暂未配置接收人
                </div>
              </div>
            </template>

            <!-- 抄送节点设置 -->
            <template v-if="selectedNode.type === GraphNodeType.NOTIFY">
              <div class="recipient-section">
                <div class="section-header">
                  <span>抄送人</span>
                  <el-button type="primary" link size="small" @click="addRecipient">
                    + 添加抄送人
                  </el-button>
                </div>
                <div
                  class="recipient-item"
                  v-for="(recipient, ridx) in selectedNode.data!.recipientList"
                  :key="ridx"
                >
                  <el-select
                    v-model="recipient.approvalRuleType"
                    style="width: 100%"
                    placeholder="抄送规则"
                    size="small"
                  >
                    <el-option
                      v-for="rt in approvalRuleOptions"
                      :key="rt.value"
                      :label="rt.label"
                      :value="rt.value"
                    />
                  </el-select>
                  <el-select
                    v-model="recipient.paramValue"
                    multiple
                    filterable
                    collapse-tags
                    collapse-tags-tooltip
                    :loading="accountLoading"
                    placeholder="请选择人员"
                    style="width: 100%; margin-top: 8px"
                    size="small"
                  >
                    <el-option
                      v-for="opt in accountOptions"
                      :key="opt.value"
                      :label="opt.label"
                      :value="opt.value"
                    />
                  </el-select>
                  <el-button
                    type="danger"
                    link
                    size="small"
                    @click="removeRecipient(ridx)"
                    style="margin-top: 4px"
                  >
                    删除
                  </el-button>
                </div>
                <div
                  v-if="!selectedNode.data!.recipientList?.length"
                  class="empty-tip"
                >
                  暂未配置抄送人
                </div>
              </div>
            </template>

            <!-- 条件分支节点设置 -->
            <template v-if="selectedNode.type === GraphNodeType.LOGIC">
              <el-divider content-position="left">条件分支</el-divider>
              <div class="branch-list">
                <div
                  v-for="(branch, index) in selectedNode.data!.branches"
                  :key="branch.branchId"
                  class="branch-config"
                >
                  <div class="branch-header">
                    <el-tag
                      :type="branch.branchType === 'ELSE' ? 'info' : 'primary'"
                      size="small"
                    >
                      {{ branch.branchType === 'ELSE' ? 'else' : index === 0 ? 'if' : 'elif' }}
                    </el-tag>
                    <el-input
                      v-model="branch.branchName"
                      size="small"
                      style="width: 120px; margin-left: 8px"
                    />
                    <el-button
                      v-if="branch.branchType !== 'ELSE' && !isFirstConditionBranch(index)"
                      link
                      type="danger"
                      @click="removeBranch(index)"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                  <div class="branch-condition" v-if="branch.branchType !== 'ELSE' && !isViewMode">
                    <!-- 有条件组时显示编辑和删除按钮 -->
                    <template v-if="branch.conditionGroup">
                      <el-button
                        type="primary"
                        plain
                        size="small"
                        @click="openConditionDrawer(branch)"
                      >
                        <el-icon><Setting /></el-icon>
                        编辑条件
                      </el-button>
                      <el-button
                        type="danger"
                        plain
                        size="small"
                        @click="removeBranchCondition(branch)"
                      >
                        <el-icon><Delete /></el-icon>
                        删除条件
                      </el-button>
                    </template>
                    <!-- 无条件组时显示添加按钮 -->
                    <template v-else>
                      <el-button
                        type="primary"
                        plain
                        size="small"
                        @click="openConditionDrawer(branch)"
                      >
                        <el-icon><Plus /></el-icon>
                        添加条件
                      </el-button>
                    </template>
                  </div>
                  <!-- 查看模式下显示条件状态（使用原生元素避免被 el-form disabled 禁用） -->
                  <div class="branch-condition" v-if="branch.branchType !== 'ELSE' && isViewMode">
                    <div
                      v-if="branch.conditionGroup"
                      class="view-condition-btn"
                      @click="openViewConditionDrawer(branch)"
                    >
                      <el-icon><View /></el-icon>
                      <span>查看条件</span>
                    </div>
                    <span v-else class="condition-status no-condition">
                      无条件
                    </span>
                  </div>
                </div>
                <el-button
                  v-if="!isViewMode"
                  type="primary"
                  plain
                  size="small"
                  @click="addElifBranch"
                  style="width: 100%; margin-top: 12px"
                >
                  <el-icon><Plus /></el-icon>
                  添加 elif 分支
                </el-button>
              </div>
            </template>

            <!-- 节点事件配置 -->
            <el-divider content-position="left">节点事件</el-divider>
            <div class="event-section">
              <el-button
                v-if="!isViewMode"
                type="primary"
                plain
                size="small"
                @click="openEventDialog"
                style="width: 100%"
              >
                <el-icon><Plus /></el-icon>
                配置事件
              </el-button>
              <div class="event-list" v-if="selectedNode.data?.eventList?.length">
                <div
                  v-for="(event, index) in selectedNode.data!.eventList"
                  :key="event.eventId"
                  class="event-item"
                >
                  <span class="event-name">{{ event.eventName }}</span>
                  <el-tag size="small" type="info" style="margin-left: auto; flex-shrink: 0">{{ getTriggerPointLabel(event.triggerPoint) }}</el-tag>
                  <el-button
                    v-if="!isViewMode"
                    link
                    type="danger"
                    size="small"
                    @click="removeEvent(index)"
                    style="flex-shrink: 0"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div v-else class="empty-hint">暂未配置事件</div>
            </div>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 条件配置抽屉 -->
    <el-drawer
      v-model="conditionDrawerVisible"
      title="条件配置"
      size="600px"
      :close-on-click-modal="false"
    >
      <div class="condition-drawer-content">
        <!-- 使用 ConditionDefinition 组件编辑条件组 -->
        <ConditionDefinition
          v-model="editingConditionGroupList"
          :left-value-options="leftValueOptions"
          :operator-options="operatorOptions"
        />
      </div>
      <template #footer>
        <el-button @click="conditionDrawerVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCondition">保存</el-button>
      </template>
    </el-drawer>

    <!-- 查看条件抽屉（只读） -->
    <el-drawer
      v-model="viewConditionDrawerVisible"
      :title="`查看条件 - ${viewingBranchName}`"
      size="500px"
    >
      <div class="view-condition-content" v-if="viewingConditionGroup">
        <div class="condition-group-view" style="margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px">
          <div style="font-weight: 600; margin-bottom: 8px">
            条件组：{{ logicTypeLabel(viewingConditionGroup.logicType) }}
            <span v-if="viewingConditionGroup.groupName" style="color: #909399; font-weight: normal">
              （{{ viewingConditionGroup.groupName }}）
            </span>
          </div>
          <div v-if="viewingConditionGroup.itemList && viewingConditionGroup.itemList.length">
            <div
              v-for="(item, iidx) in viewingConditionGroup.itemList"
              :key="iidx"
              style="font-size: 13px; color: #606266; line-height: 1.8"
            >
              · {{ formatConditionItem(item) }}
            </div>
          </div>
          <div v-else style="color: #c0c4cc; font-size: 12px">暂无条件</div>
        </div>
        <!-- 递归渲染子条件组 -->
        <template v-if="viewingConditionGroup.childGroups && viewingConditionGroup.childGroups.length">
          <div
            v-for="(childGroup, gidx) in viewingConditionGroup.childGroups"
            :key="gidx"
            style="margin-bottom: 16px; padding: 12px; background: #f5f7fa; border-radius: 4px; margin-left: 16px"
          >
            <div style="font-weight: 600; margin-bottom: 8px">
              子条件组：{{ logicTypeLabel(childGroup.logicType) }}
              <span v-if="childGroup.groupName" style="color: #909399; font-weight: normal">
                （{{ childGroup.groupName }}）
              </span>
            </div>
            <div v-if="childGroup.itemList && childGroup.itemList.length">
              <div
                v-for="(item, iidx) in childGroup.itemList"
                :key="iidx"
                style="font-size: 13px; color: #606266; line-height: 1.8"
              >
                · {{ formatConditionItem(item) }}
              </div>
            </div>
            <div v-else style="color: #c0c4cc; font-size: 12px">暂无条件</div>
          </div>
        </template>
      </div>
      <div v-else class="empty-block" style="text-align: center; color: #c0c4cc; padding: 40px">
        暂未配置条件
      </div>
      <template #footer>
        <el-button @click="viewConditionDrawerVisible = false">关闭</el-button>
      </template>
    </el-drawer>

    <!-- 节点事件配置对话框 -->
    <el-dialog
      v-model="eventDialogVisible"
      title="配置节点事件"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="eventForm" label-width="100px" size="default">
        <el-form-item label="选择事件">
          <el-select
            v-model="eventForm.eventCode"
            placeholder="请选择事件定义"
            style="width: 100%"
            filterable
            @change="onEventChange"
          >
            <el-option
              v-for="evt in enabledEvents"
              :key="evt.eventCode"
              :label="evt.eventName"
              :value="evt.eventCode"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="触发时机">
          <el-select v-model="eventForm.triggerPoint" style="width: 100%">
            <el-option
              v-for="opt in triggerPointOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="参数配置">
          <el-input
            v-model="eventForm.paramSchema"
            type="textarea"
            :rows="6"
            placeholder="选择事件后自动带出参数格式，可在此基础上修改"
          />
          <div style="color: #909399; font-size: 12px; margin-top: 4px">
            JSON 格式，支持 ${workflowInstanceCode} 等占位符，执行时自动替换
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="eventDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddEvent">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  VideoPlay,
  VideoPause,
  Promotion,
  Share,
  Plus,
  Close,
  Delete,
  Setting,
  CircleCheck,
  User,
  Bell,
  ZoomIn,
  ZoomOut,
  View,
} from '@element-plus/icons-vue'
import {
  GraphNodeType,
  type CanvasNode,
  type CanvasEdge,
  type NodeBranch,
  type GraphConditionGroup,
  type GraphConditionItem,
  type EnumOption,
  type NodeEvent,
} from '@/types/workflow'
import {
  getApprovalRuleList,
  getConditionLeftValueOptions,
  graphAddWorkflowTemplate,
  graphEditWorkflowTemplate,
  graphGetWorkflowDetail,
} from '@/api/workflowDefinition'
import { getAccountList } from '@/api/account'
import { getEnabledEventDefinitions } from '@/api/eventDefinition'
import ConditionDefinition from '@/components/ConditionDefinition.vue'

const route = useRoute()
const router = useRouter()

// 流程基本信息
const workflowName = ref('')
const workflowDesc = ref('')
const workflowCode = computed(() => route.params.workflowCode as string)
const isEdit = computed(() => !!route.params.workflowCode)
const isViewMode = computed(() => route.name === 'WorkflowGraphDesignerDetail')
const saving = ref(false)

// 节点类型列表
const nodeTypeList = [
  { type: GraphNodeType.START, name: '开始', icon: VideoPlay, color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { type: GraphNodeType.APPROVAL, name: '审批', icon: User, color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { type: GraphNodeType.NOTIFY, name: '抄送', icon: Bell, color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { type: GraphNodeType.LOGIC, name: '条件分支', icon: Share, color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  { type: GraphNodeType.END, name: '结束', icon: VideoPause, color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' },
]

// 画布数据
const nodes = ref<CanvasNode[]>([])
const edges = ref<CanvasEdge[]>([])
const selectedNodeId = ref<string | null>(null)

// 缩放和画布拖拽
const zoom = ref(1)
const canvasOffset = reactive({ x: 0, y: 0 })
const isCanvasDragging = ref(false)
const canvasDragStart = reactive({ x: 0, y: 0, offsetX: 0, offsetY: 0 })

// 拖拽状态
const draggingNode = ref<CanvasNode | null>(null)
const dragOffset = ref({ x: 0, y: 0 })
const isNodeDragging = ref(false)
const nodeDragStartPos = reactive({ x: 0, y: 0 })

// 连线绘制状态
const drawingEdge = ref<{
  sourceNodeId: string
  sourceHandle: string
  startX: number
  startY: number
  endX: number
  endY: number
} | null>(null)

// 悬停的连线ID
const hoverEdgeId = ref<string | null>(null)

// DOM refs
const canvasRef = ref<HTMLElement | null>(null)
const canvasContainerRef = ref<HTMLElement | null>(null)
const svgRef = ref<SVGElement | null>(null)

// 条件配置抽屉
const conditionDrawerVisible = ref(false)
const editingBranch = ref<NodeBranch | null>(null)
const editingConditionGroupList = ref<any[]>([])

// 查看条件抽屉（只读）
const viewConditionDrawerVisible = ref(false)
const viewingConditionGroup = ref<GraphConditionGroup | null>(null)
const viewingBranchName = ref('')

// 节点事件相关
const eventDialogVisible = ref(false)
const enabledEvents = ref<any[]>([])
const eventForm = reactive({
  eventCode: '',
  triggerPoint: 'AFTER_LEAVE',
  paramSchema: '',
})

// 触发时机选项
const triggerPointOptions = [
  { value: 'AFTER_LEAVE', label: '节点执行后' },
  { value: 'BEFORE_EXECUTE', label: '节点执行前' },
]

// 加载启用的事件定义列表
async function loadEnabledEvents() {
  try {
    const result: any = await getEnabledEventDefinitions()
    enabledEvents.value = result?.list || result || []
  } catch (e: any) {
    console.warn('加载事件定义列表失败', e)
  }
}

// 打开事件配置对话框
function openEventDialog() {
  eventForm.eventCode = ''
  eventForm.triggerPoint = 'AFTER_LEAVE'
  eventForm.paramSchema = ''
  eventDialogVisible.value = true
}

// 选择事件变化时，自动带出参数格式
function onEventChange(eventCode: string) {
  const selectedEvent = enabledEvents.value.find((e) => e.eventCode === eventCode)
  if (selectedEvent && selectedEvent.paramSchema) {
    eventForm.paramSchema = selectedEvent.paramSchema
  } else {
    eventForm.paramSchema = ''
  }
}

// 确认添加事件
function confirmAddEvent() {
  if (!eventForm.eventCode) {
    ElMessage.warning('请选择事件')
    return
  }

  const selectedEvent = enabledEvents.value.find((e) => e.eventCode === eventForm.eventCode)
  if (!selectedEvent) return

  const node = selectedNode.value
  if (!node) {
    ElMessage.warning('请先选择一个节点')
    return
  }

  if (!node.data) {
    node.data = {}
  }
  if (!node.data.eventList) {
    node.data.eventList = []
  }

  // 检查是否已添加（同一事件 + 同一触发时机）
  if (node.data.eventList.some((e: NodeEvent) => e.eventCode === eventForm.eventCode && e.triggerPoint === eventForm.triggerPoint)) {
    ElMessage.warning('该事件在此触发时机下已添加')
    return
  }

  node.data.eventList.push({
    eventId: `evt_${Date.now()}`,
    eventCode: selectedEvent.eventCode,
    eventName: selectedEvent.eventName,
    triggerPoint: eventForm.triggerPoint,
    paramSchema: eventForm.paramSchema || undefined,
  })

  eventDialogVisible.value = false
  ElMessage.success('事件配置成功')
}

// 删除节点事件
function removeEvent(index: number) {
  if (!selectedNode.value?.data?.eventList) return
  selectedNode.value.data.eventList.splice(index, 1)
}

// 获取触发时机标签
function getTriggerPointLabel(triggerPoint: string): string {
  const opt = triggerPointOptions.find((o) => o.value === triggerPoint)
  return opt?.label || triggerPoint
}

// 格式化条件项显示（查看模式）
const formatConditionItem = (item: any) => {
  const leftValue =
    item.leftValueType === 'CONSTANT'
      ? leftValueOptions.value.find((o: any) => o.code === item.leftConstantCode)?.name || item.leftConstantCode
      : leftValueOptions.value.find((o: any) => o.code === item.leftParameterCode)?.name || item.leftParameterCode
  const operator = OPERATOR_OPTIONS.find((o) => o.code === item.operatorCode)?.symbol || item.operatorCode
  const rightValue = item.rightLiteralValue || '-'
  return `${leftValue} ${operator} ${rightValue}`
}

const logicTypeLabel = (type: string) => {
  const map: Record<string, string> = { AND: '且(AND)', OR: '或(OR)', NOT: '非(NOT)' }
  return map[type] || type
}

// 打开查看条件抽屉
const openViewConditionDrawer = (branch: NodeBranch) => {
  viewingConditionGroup.value = branch.conditionGroup || null
  viewingBranchName.value = branch.branchName
  viewConditionDrawerVisible.value = true
}

// 下拉选项
const approvalRuleOptions = ref<EnumOption[]>([])
const accountOptions = ref<{ label: string; value: string }[]>([])
const accountLoading = ref(false)
const leftValueOptions = ref<any[]>([])

// 操作符选项
const OPERATOR_OPTIONS = [
  { code: 'EQ', name: '等于', symbol: '=' },
  { code: 'NE', name: '不等于', symbol: '!=' },
  { code: 'GT', name: '大于', symbol: '>' },
  { code: 'GE', name: '大于等于', symbol: '>=' },
  { code: 'LT', name: '小于', symbol: '<' },
  { code: 'LE', name: '小于等于', symbol: '<=' },
  { code: 'IN', name: '包含于', symbol: 'in' },
  { code: 'NOT_IN', name: '不包含于', symbol: 'not in' },
]
const operatorOptions = ref(OPERATOR_OPTIONS)

// 审批方式选项
const APPROVAL_METHOD_OPTIONS = [
  { value: 1, label: '或签（任意一人审批）' },
  { value: 2, label: '会签（全部人审批）' },
]

// 接收类型选项
const RECIPIENT_TYPE_OPTIONS = [
  { value: 1, label: '人工审批' },
  { value: 2, label: '自动通过' },
]

// 计算属性
const selectedNode = computed(() =>
  nodes.value.find((n) => n.id === selectedNodeId.value)
)

// 固定参数选项
const fixedParamOptions = computed(() =>
  leftValueOptions.value.filter((opt: any) => opt.type === 'FIXED')
)

// 业务参数选项
const businessParamOptions = computed(() =>
  leftValueOptions.value.filter((opt: any) => opt.type === 'BUSINESS')
)

// 初始化
onMounted(async () => {
  await loadOptions()
  await loadEnabledEvents()

  if (isEdit.value) {
    await loadGraphWorkflow()
  } else {
    initDefaultNodes()
  }

  document.addEventListener('mousemove', handleMouseMove)
  document.addEventListener('mouseup', handleMouseUp)
})

onUnmounted(() => {
  document.removeEventListener('mousemove', handleMouseMove)
  document.removeEventListener('mouseup', handleMouseUp)
})

// 初始化默认节点
const initDefaultNodes = () => {
  nodes.value = [
    {
      id: generateId(),
      type: GraphNodeType.START,
      name: '开始',
      x: 100,
      y: 200,
      data: {
        approvalMethod: 1, // 或签
        recipientType: 2, // 自动通过
        recipientList: [
          {
            approvalRuleType: 'submitter', // 提交人
            paramType: 0,
            paramValue: [],
          },
        ],
      },
    },
    {
      id: generateId(),
      type: GraphNodeType.END,
      name: '结束',
      x: 700,
      y: 200,
      data: {
        approvalMethod: 1, // 或签
        recipientType: 2, // 自动通过
        recipientList: [],
      },
    },
  ]
}

// 加载下拉选项
const loadOptions = async () => {
  try {
    const ruleList = await getApprovalRuleList()
    approvalRuleOptions.value = (ruleList || []).map((item) => ({
      value: item.approvalRuleCode,
      label: item.approvalRuleName,
    }))

    try {
      const leftValues = await getConditionLeftValueOptions()
      leftValueOptions.value = leftValues || []
    } catch (e) {
      console.warn('加载条件左值选项失败', e)
    }

    await loadAccountOptions()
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

// 加载图引擎流程数据
const loadGraphWorkflow = async () => {
  try {
    const data = await graphGetWorkflowDetail(workflowCode.value)
    workflowName.value = data.workflowName || ''
    workflowDesc.value = data.description || ''

    // 加载节点
    if (data.nodeList && data.nodeList.length > 0) {
      nodes.value = data.nodeList.map((node: any) => {
        let layout = { x: 100, y: 200 }
        try {
          if (node.layout) {
            layout = JSON.parse(node.layout)
          }
        } catch (e) {
          console.warn('解析布局失败', e)
        }
        const nodeData = {
          id: node.nodeId || node.workflowNodeCode,
          type: node.nodeType,
          name: node.workflowNodeName,
          x: layout.x || 100,
          y: layout.y || 200,
          data: {
            approvalMethod: node.approvalMethod,
            recipientType: node.recipientType,
            recipientList: node.recipientList?.map((r: any) => ({
              approvalRuleType: r.approvalRuleType,
              paramType: r.paramType,
              paramValue: r.paramList?.map((p: any) => p.paramValue) || [],
            })) || [],
            branches: node.branches?.map((b: any) => ({
              branchId: b.branchId || b.branchNodeCode || generateId(),
              branchName: b.branchName,
              branchType: b.branchType,
              targetNodeId: b.targetNodeCode,
              sortOrder: b.sortOrder,
              conditionGroup: b.conditionGroup,
            })),
            eventList: node.eventList?.map((e: any) => ({
              eventId: `evt_${e.eventCode}`,
              eventCode: e.eventCode,
              eventName: e.eventName,
              triggerPoint: e.triggerPoint,
              paramSchema: e.paramSchema,
            })) || [],
          },
        }
        // 加载条件分支节点完成
        return nodeData
      })
    } else {
      initDefaultNodes()
    }

    // 加载连线
    if (data.edgeList && data.edgeList.length > 0) {
      edges.value = data.edgeList.map((edge: any) => ({
        id: edge.edgeId || generateId(),
        sourceNodeId: edge.sourceNodeCode,
        targetNodeId: edge.targetNodeCode,
        sourceHandle: edge.sourceHandle || 'default',
      }))
    }
  } catch (error) {
    console.error('加载流程数据失败', error)
    ElMessage.error('加载流程数据失败')
    initDefaultNodes()
  }
}

// 生成唯一ID
const generateId = () => 'node_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)

// 获取节点类型颜色
const getNodeTypeColor = (type: GraphNodeType) => {
  const item = nodeTypeList.find((n) => n.type === type)
  return item?.color || '#909399'
}

// 获取节点类型图标
const getNodeTypeIcon = (type: GraphNodeType) => {
  const item = nodeTypeList.find((n) => n.type === type)
  return item?.icon || VideoPlay
}

// 缩放控制
const zoomIn = () => {
  zoom.value = Math.min(zoom.value + 0.1, 2)
}

const zoomOut = () => {
  zoom.value = Math.max(zoom.value - 0.1, 0.5)
}

const resetZoom = () => {
  zoom.value = 1
  canvasOffset.x = 0
  canvasOffset.y = 0
}

// 滚轮缩放
const handleWheel = (e: WheelEvent) => {
  const delta = e.deltaY > 0 ? -0.05 : 0.05
  zoom.value = Math.max(0.5, Math.min(2, zoom.value + delta))
}

// 画布拖拽
const startCanvasDrag = (e: MouseEvent) => {
  // 只有在空白处点击时才开始拖拽画布
  if ((e.target as HTMLElement).closest('.canvas-node')) return
  if ((e.target as HTMLElement).closest('.handle')) return

  isCanvasDragging.value = true
  canvasDragStart.x = e.clientX
  canvasDragStart.y = e.clientY
  canvasDragStart.offsetX = canvasOffset.x
  canvasDragStart.offsetY = canvasOffset.y
}

const handleCanvasMouseMove = (e: MouseEvent) => {
  if (isCanvasDragging.value) {
    canvasOffset.x = canvasDragStart.offsetX + (e.clientX - canvasDragStart.x)
    canvasOffset.y = canvasDragStart.offsetY + (e.clientY - canvasDragStart.y)
  }
}

const endCanvasDrag = () => {
  isCanvasDragging.value = false
}

// 拖拽开始
const handleDragStart = (e: DragEvent, item: typeof nodeTypeList[0]) => {
  e.dataTransfer!.setData('nodeType', String(item.type))
  e.dataTransfer!.setData('nodeName', item.name)
}

// 拖拽经过画布
const handleDragOver = (e: DragEvent) => {
  e.dataTransfer!.dropEffect = 'copy'
}

// 放置到画布
const handleDrop = (e: DragEvent) => {
  const nodeType = Number(e.dataTransfer!.getData('nodeType'))
  const nodeName = e.dataTransfer!.getData('nodeName')
  if (!nodeName) return

  // 使用 canvasContainerRef 的位置（不受 transform 影响）
  const containerRect = canvasContainerRef.value!.getBoundingClientRect()

  // 计算鼠标在画布上的位置（考虑缩放和偏移）
  const x = (e.clientX - containerRect.left - canvasOffset.x) / zoom.value - 90
  const y = (e.clientY - containerRect.top - canvasOffset.y) / zoom.value - 30

  const newNode: CanvasNode = {
    id: generateId(),
    type: nodeType,
    name: nodeName,
    x,
    y,
    data: {
      recipientList: [],
    },
  }

  if (nodeType === GraphNodeType.APPROVAL) {
    newNode.data!.approvalMethod = 1
    newNode.data!.recipientType = 1
  }

  if (nodeType === GraphNodeType.LOGIC) {
    newNode.data!.branches = [
      { branchId: generateId(), branchName: '条件1', branchType: 'CONDITION', sortOrder: 1 },
      { branchId: generateId(), branchName: '默认', branchType: 'ELSE', sortOrder: 999 },
    ]
  }

  nodes.value.push(newNode)
}

// 开始拖拽节点
const startDragNode = (e: MouseEvent, node: CanvasNode) => {
  draggingNode.value = node
  isNodeDragging.value = false
  nodeDragStartPos.x = e.clientX
  nodeDragStartPos.y = e.clientY

  const nodeEl = (e.target as HTMLElement).closest('.canvas-node') as HTMLElement
  const rect = nodeEl.getBoundingClientRect()
  dragOffset.value = {
    x: e.clientX - rect.left,
    y: e.clientY - rect.top,
  }
}

// 鼠标移动
const handleMouseMove = (e: MouseEvent) => {
  // 拖拽节点
  if (draggingNode.value) {
    const dx = e.clientX - nodeDragStartPos.x
    const dy = e.clientY - nodeDragStartPos.y
    if (Math.abs(dx) > 3 || Math.abs(dy) > 3) {
      isNodeDragging.value = true
    }

    const rect = canvasContainerRef.value!.getBoundingClientRect()
    draggingNode.value.x = (e.clientX - rect.left - dragOffset.value.x - canvasOffset.x) / zoom.value
    draggingNode.value.y = (e.clientY - rect.top - dragOffset.value.y - canvasOffset.y) / zoom.value
    return
  }

  // 绘制连线
  if (drawingEdge.value) {
    const rect = canvasContainerRef.value!.getBoundingClientRect()
    drawingEdge.value.endX = (e.clientX - rect.left - canvasOffset.x) / zoom.value
    drawingEdge.value.endY = (e.clientY - rect.top - canvasOffset.y) / zoom.value
  }
}

// 鼠标释放
const handleMouseUp = () => {
  draggingNode.value = null
  drawingEdge.value = null
}

// 处理节点点击
const handleNodeClick = (node: CanvasNode) => {
  // 只有不是拖拽时才选中节点
  if (!isNodeDragging.value) {
    selectedNodeId.value = node.id
  }
}

// 点击画布空白处
const handleCanvasClick = (e: MouseEvent) => {
  if ((e.target as HTMLElement).closest('.canvas-node')) return
  if (!isCanvasDragging.value || (Math.abs(canvasOffset.x - canvasDragStart.offsetX) < 3 && Math.abs(canvasOffset.y - canvasDragStart.offsetY) < 3)) {
    selectedNodeId.value = null
  }
}

// 删除节点
const deleteNode = (nodeId: string) => {
  nodes.value = nodes.value.filter((n) => n.id !== nodeId)
  edges.value = edges.value.filter(
    (e) => e.sourceNodeId !== nodeId && e.targetNodeId !== nodeId
  )
  if (selectedNodeId.value === nodeId) {
    selectedNodeId.value = null
  }
}

// 开始绘制连线
const startDrawEdge = (e: MouseEvent, nodeId: string, handle: string) => {
  const node = nodes.value.find((n) => n.id === nodeId)
  if (!node) return

  // 获取加号元素的实际位置
  const handleEl = (e.target as HTMLElement).closest('.handle-output') as HTMLElement
  const containerRect = canvasContainerRef.value!.getBoundingClientRect()

  let startX: number
  let startY: number

  if (handleEl) {
    // 从加号元素的位置开始
    const handleRect = handleEl.getBoundingClientRect()
    startX = (handleRect.right - containerRect.left - canvasOffset.x) / zoom.value
    startY = (handleRect.top + handleRect.height / 2 - containerRect.top - canvasOffset.y) / zoom.value
  } else {
    // 降级：使用节点右侧中间
    const nodeEl = (e.target as HTMLElement).closest('.canvas-node') as HTMLElement
    const nodeRect = nodeEl.getBoundingClientRect()
    startX = (nodeRect.right - containerRect.left - canvasOffset.x) / zoom.value
    startY = (nodeRect.top + nodeRect.height / 2 - containerRect.top - canvasOffset.y) / zoom.value
  }

  drawingEdge.value = {
    sourceNodeId: nodeId,
    sourceHandle: handle,
    startX,
    startY,
    endX: startX,
    endY: startY,
  }
}

// 完成绘制连线
const finishDrawEdge = (targetNodeId: string) => {
  if (!drawingEdge.value) return
  if (drawingEdge.value.sourceNodeId === targetNodeId) return

  const exists = edges.value.some(
    (e) =>
      e.sourceNodeId === drawingEdge.value!.sourceNodeId &&
      e.targetNodeId === targetNodeId &&
      e.sourceHandle === drawingEdge.value!.sourceHandle
  )
  if (exists) return

  if (drawingEdge.value.sourceHandle !== 'default') {
    edges.value = edges.value.filter(
      (e) =>
        !(
          e.sourceNodeId === drawingEdge.value!.sourceNodeId &&
          e.sourceHandle === drawingEdge.value!.sourceHandle
        )
    )
    const sourceNode = nodes.value.find((n) => n.id === drawingEdge.value!.sourceNodeId)
    if (sourceNode?.data?.branches) {
      const branch = sourceNode.data.branches.find(
        (b) => b.branchId === drawingEdge.value!.sourceHandle
      )
      if (branch) {
        branch.targetNodeId = targetNodeId
      }
    }
  }

  edges.value.push({
    id: generateId(),
    sourceNodeId: drawingEdge.value.sourceNodeId,
    targetNodeId: targetNodeId,
    sourceHandle: drawingEdge.value.sourceHandle,
  })

  drawingEdge.value = null
}

// 删除连线
const deleteEdge = (edgeId: string) => {
  const edge = edges.value.find((e) => e.id === edgeId)
  if (edge?.sourceHandle && edge.sourceHandle !== 'default') {
    const sourceNode = nodes.value.find((n) => n.id === edge.sourceNodeId)
    if (sourceNode?.data?.branches) {
      const branch = sourceNode.data.branches.find((b) => b.branchId === edge.sourceHandle)
      if (branch) {
        branch.targetNodeId = undefined
      }
    }
  }
  edges.value = edges.value.filter((e) => e.id !== edgeId)
  hoverEdgeId.value = null
}

// 获取连线路径
const getEdgePath = (edge: CanvasEdge) => {
  const sourceNode = nodes.value.find((n) => n.id === edge.sourceNodeId)
  const targetNode = nodes.value.find((n) => n.id === edge.targetNodeId)
  if (!sourceNode || !targetNode) return ''

  // 节点尺寸
  const sourceWidth = sourceNode.type === GraphNodeType.LOGIC ? 220 : 180
  const headerHeight = 36
  const branchItemHeight = 36 // 每个分支项固定高度
  const contentCenterOffset = 20 // 下半部分内容的中心偏移

  let startX = sourceNode.x + sourceWidth
  let startY: number

  // 条件分支节点：从每个分支的加号位置出发
  if (sourceNode.type === GraphNodeType.LOGIC && edge.sourceHandle && edge.sourceHandle !== 'default') {
    const branches = sourceNode.data?.branches || []
    const branchIndex = branches.findIndex(
      (b) => b.branchId === edge.sourceHandle
    )
    // 调试日志已清理
    if (branchIndex >= 0) {
      // 计算加号的 Y 位置
      // header(36) + branchIndex * branchItemHeight(36) + 分支内居中(18)
      startY = sourceNode.y + headerHeight + branchIndex * branchItemHeight + branchItemHeight / 2
    } else {
      startY = sourceNode.y + headerHeight + contentCenterOffset
    }
  } else {
    // 普通节点：从下半部分的中间出发
    // header(36) + 下半部分居中(20)
    startY = sourceNode.y + headerHeight + contentCenterOffset
  }

  // 目标节点的入口点（在下半部分的中间）
  const endX = targetNode.x
  const endY = targetNode.y + headerHeight + contentCenterOffset

  const midX = (startX + endX) / 2

  return `M ${startX} ${startY} C ${midX} ${startY}, ${midX} ${endY}, ${endX} ${endY}`
}

// 获取绘制中的连线路径
const getDrawingEdgePath = () => {
  if (!drawingEdge.value) return ''
  const { startX, startY, endX, endY } = drawingEdge.value
  const midX = (startX + endX) / 2
  return `M ${startX} ${startY} C ${midX} ${startY}, ${midX} ${endY}, ${endX} ${endY}`
}

// 获取连线中心点
const getEdgeCenter = (edge: CanvasEdge) => {
  const sourceNode = nodes.value.find((n) => n.id === edge.sourceNodeId)
  const targetNode = nodes.value.find((n) => n.id === edge.targetNodeId)
  if (!sourceNode || !targetNode) return { x: 0, y: 0 }
  const sourceWidth = sourceNode.type === GraphNodeType.LOGIC ? 220 : 180
  return {
    x: (sourceNode.x + sourceWidth + targetNode.x) / 2,
    y: (sourceNode.y + targetNode.y + 80) / 2,
  }
}

// 更新节点名称
const updateNodeName = () => {}

// 添加 elif 分支
const addElifBranch = () => {
  if (!selectedNode.value?.data?.branches) return
  const branches = selectedNode.value.data.branches
  const elseIndex = branches.findIndex((b) => b.branchType === 'ELSE')
  // 计算新的 sortOrder（在 else 之前）
  const conditionCount = branches.filter(b => b.branchType === 'CONDITION').length
  const newBranch: NodeBranch = {
    branchId: generateId(),
    branchName: `条件${conditionCount + 1}`,
    branchType: 'CONDITION',
    sortOrder: elseIndex,
  }
  branches.splice(elseIndex, 0, newBranch)
}

// 判断是否是第一个条件分支（if）
const isFirstConditionBranch = (index: number): boolean => {
  if (!selectedNode.value?.data?.branches) return false
  const branches = selectedNode.value.data.branches
  // 第一个 CONDITION 类型的分支是 if
  for (let i = 0; i < index; i++) {
    if (branches[i].branchType === 'CONDITION') {
      return false
    }
  }
  return branches[index]?.branchType === 'CONDITION'
}

// 移除分支（不能删除 if 和 else）
const removeBranch = (index: number) => {
  if (!selectedNode.value?.data?.branches) return
  const branch = selectedNode.value.data.branches[index]
  // if (第一个 CONDITION) 和 else 不能删除
  if (branch.branchType === 'ELSE') {
    ElMessage.warning('默认分支不能删除')
    return
  }
  // 检查是否是第一个条件分支（if）
  const conditionBranches = selectedNode.value.data.branches.filter(b => b.branchType === 'CONDITION')
  if (conditionBranches.length <= 1 && branch.branchType === 'CONDITION') {
    ElMessage.warning('至少需要保留一个条件分支')
    return
  }
  selectedNode.value.data.branches.splice(index, 1)
}

// 打开条件配置抽屉
const openConditionDrawer = (branch: NodeBranch) => {
  editingBranch.value = branch

  // 如果分支已有条件组数据，加载到编辑区域（转为数组）
  if (branch.conditionGroup) {
    editingConditionGroupList.value = [JSON.parse(JSON.stringify(branch.conditionGroup))]
  } else {
    // 初始化为空数组（不自动创建条件组）
    editingConditionGroupList.value = []
  }

  conditionDrawerVisible.value = true
}

// 删除分支的条件组
const removeBranchCondition = (branch: NodeBranch) => {
  ElMessageBox.confirm('确认删除该分支的条件配置？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    branch.conditionGroup = undefined
    branch.conditionGroupCode = undefined
    ElMessage.success('条件已删除')
  }).catch(() => {})
}

// 保存条件
const saveCondition = () => {
  if (editingBranch.value) {
    // 如果有条件组，保存第一个（ConditionDefinition 组件只允许一个条件组）
    if (editingConditionGroupList.value.length > 0) {
      editingBranch.value.conditionGroupCode = 'cond_' + Date.now()
      editingBranch.value.conditionGroup = JSON.parse(JSON.stringify(editingConditionGroupList.value[0]))
    } else {
      // 如果没有条件组，清空
      editingBranch.value.conditionGroupCode = undefined
      editingBranch.value.conditionGroup = undefined
    }
  }
  conditionDrawerVisible.value = false
  ElMessage.success('条件已保存')
}

// 添加接收人
const addRecipient = () => {
  if (!selectedNode.value) return
  if (!selectedNode.value.data) {
    selectedNode.value.data = {}
  }
  if (!selectedNode.value.data.recipientList) {
    selectedNode.value.data.recipientList = []
  }
  selectedNode.value.data.recipientList.push({
    approvalRuleType: '',
    paramType: 0,
    paramValue: [],
  })
}

// 删除接收人
const removeRecipient = (index: number) => {
  if (!selectedNode.value?.data?.recipientList) return
  selectedNode.value.data.recipientList.splice(index, 1)
}

// 返回
const goBack = () => {
  router.push('/workflow/definition/list')
}

// 跳转到编辑模式
const goToEdit = () => {
  router.push(`/workflow/graph-designer/edit/${workflowCode.value}`)
}

// 保存流程
const handleSave = async () => {
  if (!workflowName.value) {
    ElMessage.warning('请输入流程名称')
    return
  }

  saving.value = true
  try {
    // 构建节点数据
    const nodeList = nodes.value.map((node) => ({
      nodeId: node.id,
      workflowNodeName: node.name,
      nodeType: node.type,
      approvalMethod: node.data?.approvalMethod,
      recipientType: node.data?.recipientType,
      layout: JSON.stringify({ x: node.x, y: node.y }),
      recipientList: node.data?.recipientList?.map((r) => ({
        approvalRuleType: r.approvalRuleType,
        paramType: r.paramType,
        paramValueList: r.paramValue,
      })),
      branches: node.data?.branches?.map((b) => ({
        branchId: b.branchId,
        branchName: b.branchName,
        branchType: b.branchType,
        targetNodeId: b.targetNodeId,
        sortOrder: b.sortOrder,
        conditionGroup: b.conditionGroup,
      })),
      eventList: node.data?.eventList?.map((e) => ({
        eventId: e.eventId,
        eventCode: e.eventCode,
        triggerPoint: e.triggerPoint,
        paramSchema: e.paramSchema,
      })),
    }))

    // 构建连线数据
    const edgeList = edges.value.map((edge) => ({
      edgeId: edge.id,
      sourceNodeId: edge.sourceNodeId,
      targetNodeId: edge.targetNodeId,
      sourceHandle: edge.sourceHandle,
    }))

    const payload = {
      workflowName: workflowName.value,
      description: workflowDesc.value,
      status: 1,
      nodeList,
      edgeList,
    }

    if (isEdit.value) {
      await graphEditWorkflowTemplate({ ...payload, workflowCode: workflowCode.value })
    } else {
      await graphAddWorkflowTemplate(payload)
    }

    ElMessage.success('保存成功')
    router.push('/workflow/definition/list')
  } catch (error) {
    console.error('保存失败', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped lang="less">
.graph-designer {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;

  .toolbar {
    height: 56px;
    background: #fff;
    border-bottom: 1px solid #e4e7ed;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;

    .toolbar-left,
    .toolbar-right {
      display: flex;
      align-items: center;
      gap: 12px;
    }
  }

  .designer-content {
    flex: 1;
    display: flex;
    overflow: hidden;

    .node-panel {
      width: 200px;
      background: #fff;
      border-right: 1px solid #e4e7ed;

      .panel-header {
        height: 44px;
        line-height: 44px;
        padding: 0 16px;
        font-weight: 600;
        border-bottom: 1px solid #e4e7ed;
      }

      .node-list {
        padding: 16px;

        .node-item {
          display: flex;
          align-items: center;
          padding: 12px;
          border-radius: 8px;
          cursor: grab;
          margin-bottom: 8px;
          border: 1px solid #e4e7ed;
          transition: all 0.2s;

          &:hover {
            border-color: #409eff;
            box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
          }

          &:active {
            cursor: grabbing;
          }

          .node-icon {
            width: 36px;
            height: 36px;
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #fff;
            margin-right: 12px;
          }

          .node-name {
            font-size: 14px;
            color: #303133;
          }
        }
      }
    }

    .canvas-container {
      flex: 1;
      position: relative;
      overflow: hidden;
      cursor: grab;

      &:active {
        cursor: grabbing;
      }

      .zoom-controls {
        position: absolute;
        top: 16px;
        right: 16px;
        z-index: 10;
        background: #fff;
        border-radius: 8px;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        padding: 4px;
      }

      .canvas {
        position: absolute;
        top: 0;
        left: 0;
        width: 5000px;
        height: 5000px;
        transition: none;

        .grid-bg {
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          bottom: 0;
          background-image: radial-gradient(circle, #d0d0d0 1px, transparent 1px);
          background-size: 20px 20px;
          pointer-events: none;
        }

        .edge-layer {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          pointer-events: none;

          .edge-path {
            pointer-events: none;
          }

          .edge-hit-area {
            pointer-events: stroke;
            cursor: pointer;
          }

          .edge-delete {
            pointer-events: all;
            cursor: pointer;

            .delete-btn {
              opacity: 0.9;
            }
          }
        }

        .canvas-node {
          position: absolute;
          width: 180px;
          background: #fff;
          border-radius: 12px;
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
          cursor: move;
          user-select: none;
          transition: box-shadow 0.2s;

          &:hover {
            box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
          }

          &.selected {
            box-shadow: 0 0 0 2px #409eff, 0 6px 20px rgba(64, 158, 255, 0.3);
          }

          &.is-logic {
            width: 220px;
          }

          .node-header {
            height: 36px;
            display: flex;
            align-items: center;
            padding: 0 12px;
            color: #fff;
            border-radius: 12px 12px 0 0;

            .node-title {
              margin-left: 8px;
              font-size: 13px;
              font-weight: 500;
            }
          }

          // 节点内容区域（下半部分）
          .node-content {
            position: relative;
          }

          .node-body {
            min-height: 40px;
            padding: 12px;
          }

          // 普通节点的输出加号（放在右侧边框 - 下半部分的中间）
          .node-output-handle {
            position: absolute;
            right: -10px;
            // header(36) + 下半部分居中
            top: calc(36px + 20px);
          }

          // 条件分支列表
          .branch-list {
            border-top: 1px solid #e4e7ed;

            .branch-item {
              position: relative;
              display: flex;
              align-items: center;
              height: 36px;
              padding: 0 12px;
              border-bottom: 1px solid #f0f0f0;

              &:last-child {
                border-bottom: none;
                border-radius: 0 0 12px 12px;
              }

              .branch-label {
                font-size: 12px;
                color: #606266;
                background: #f5f7fa;
                padding: 4px 10px;
                border-radius: 4px;
              }

              &.has-target .branch-label {
                background: #e6f7ff;
                color: #1890ff;
              }

              // 加号放在右侧边框上
              .branch-handle {
                position: absolute;
                right: -10px;
                top: 50%;
                transform: translateY(-50%);
              }
            }
          }

          .node-delete {
            position: absolute;
            top: -8px;
            right: -8px;
            width: 20px;
            height: 20px;
            border-radius: 50%;
            background: #ff4d4f;
            color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            opacity: 0;
            transition: opacity 0.2s;
          }

          &:hover .node-delete {
            opacity: 1;
          }
        }

        // 连接点样式
        .handle {
          cursor: crosshair;
          transition: all 0.2s;

          // 输出点 - 带加号的圆圈
          &.handle-output {
            width: 20px;
            height: 20px;
            border-radius: 50%;
            background: #e6f4ff;
            border: 2px solid #91caff;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #409eff;

            &:hover {
              background: #409eff;
              border-color: #409eff;
              color: #fff;
              transform: scale(1.2);
            }
          }

          // 输入点 - 实心小圆点（放在左侧 - 下半部分的中间）
          &.handle-input {
            position: absolute;
            left: -6px;
            // header(36) + 下半部分居中(20)
            top: calc(36px + 20px);
            width: 12px;
            height: 12px;
            border-radius: 50%;
            background: #91caff;
            border: 2px solid #fff;
            box-shadow: 0 0 0 1px #91caff;

            &:hover {
              background: #409eff;
              box-shadow: 0 0 0 1px #409eff;
              transform: translateY(-50%) scale(1.2);
            }
          }
        }
      }
    }

    .property-panel {
      width: 320px;
      background: #fff;
      border-left: 1px solid #e4e7ed;
      overflow-y: auto;

      .panel-header {
        height: 44px;
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 0 16px;
        font-weight: 600;
        border-bottom: 1px solid #e4e7ed;
        position: sticky;
        top: 0;
        background: #fff;
        z-index: 1;
      }

      .panel-content {
        padding: 16px;

        .recipient-section {
          margin-top: 12px;

          .section-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 8px;

            span {
              font-size: 13px;
              color: #606266;
            }
          }

          .recipient-item {
            padding: 12px;
            background: #f9f9f9;
            border-radius: 8px;
            margin-bottom: 8px;
          }

          .empty-tip {
            padding: 16px;
            text-align: center;
            color: #c0c4cc;
            font-size: 12px;
            background: #f9f9f9;
            border-radius: 8px;
          }
        }

        .branch-list {
          .branch-config {
            padding: 12px;
            background: #f9f9f9;
            border-radius: 8px;
            margin-bottom: 12px;

            .branch-header {
              display: flex;
              align-items: center;
            }

            .branch-condition {
              margin-top: 12px;
              display: flex;
              align-items: center;
              gap: 8px;

              .condition-status {
                display: flex;
                align-items: center;
                gap: 4px;
                font-size: 12px;
                color: #67c23a;
              }

              .view-condition-btn {
                display: inline-flex;
                align-items: center;
                gap: 4px;
                padding: 5px 11px;
                font-size: 12px;
                color: #409eff;
                background: #ecf5ff;
                border: 1px solid #b3d8ff;
                border-radius: 3px;
                cursor: pointer;
                transition: all 0.2s;

                &:hover {
                  color: #fff;
                  background: #409eff;
                  border-color: #409eff;
                }
              }
            }
          }
        }
      }
    }
  }
}

.condition-drawer-content {
  padding: 16px;

  .condition-items {
    .condition-item {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;
      padding: 12px;
      background: #f9f9f9;
      border-radius: 8px;
      flex-wrap: wrap;
    }
  }
}

.event-section {
  padding: 8px 0;

  .event-list {
    margin-top: 12px;
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .event-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 12px;
    background: #f9f9f9;
    border-radius: 8px;
    min-height: 40px;
    flex-wrap: wrap;

    .el-tag {
      flex-shrink: 0;
    }

    .event-name {
      flex: 1;
      font-size: 13px;
      color: #303133;
      word-break: break-all;
      min-width: 100px;
    }
  }

  .empty-hint {
    margin-top: 8px;
    padding: 12px;
    text-align: center;
    color: #c0c4cc;
    font-size: 12px;
    background: #fafafa;
    border-radius: 8px;
  }
}
</style>
