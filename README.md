# FlowKit

轻量级可嵌入的 Java 工作流引擎 SDK。提供流程模板设计、创建实例、审批/驳回/加签/转交、条件分支路由等完整工作流能力。

第三方项目通过 Maven 引入 SDK 模块，注入 `WorkflowEngine` 即可在应用内直接调用工作流能力，无需独立部署工作流服务。

---

## 特性

- **完整的流程操作**：创建实例、提交审批、通过/驳回、加签、转交、替换审批人
- **条件分支**：支持 if / elif / else 多分支路由，条件组支持 AND / OR / NOT 递归嵌套
- **可插拔审批规则**：内置指定人、提交人、直属上级等规则，通过 SPI 扩展自定义规则
- **业务参数条件**：通过 SPI 注册业务参数，条件判断可引用业务单据中的任意字段
- **流程快照**：实例创建时快照流程定义，运行期间不受模板变更影响
- **分布式安全**：Redis 分布式锁 + 事务后置执行，保证并发场景下的数据一致性
- **前端设计器**：基于 Vue3 + Element Plus 的画布式流程设计器（可独立部署用于流程模板管理）
- **事件系统**：支持在流程节点上配置后处理事件，内置消息通知、数据同步、集成调用三种类型，支持自定义扩展和异步执行

---

## 模块说明

```
FlowKit/
├── biz-flow-common/     # 基础模块（BasePO、BaseResult、Redis 工具、异常、枚举）
├── biz-flow-api/        # SDK 接口层：DTO、SPI 扩展点定义
├── biz-flow/            # 持久层：PO 实体、Mapper、Service（MyBatis-Plus）
├── flow-engine-core/    # 引擎核心：WorkflowEngine 接口及全部引擎实现
├── flow-server/         # 本地验证服务（仅用于开发和调试，非集成必需）
├── flow-ui/             # 前端流程设计器（可选，用于流程模板可视化管理）
└── devops/              # Dockerfile
```

**第三方集成只需引入 2 个模块**：

| 模块 | 作用 |
|---|---|
| `flow-engine-core` | 引擎核心，包含 `WorkflowEngine` 接口及全部流程执行逻辑 |
| `flow-ui` | 简易前端页面，也配置流程 |

`flow-server` 仅用于本地验证和开发调试，不参与集成。

---

## 技术栈

| 组件 | 版本 |
|---|---|
| Java | 1.8+ |
| Spring Boot | 2.7.18 |
| MyBatis-Plus | 3.5.3.1 |
| MySQL | 8.0 |
| Redis | 任意版本 |

---

## 快速集成

### 1. 添加 Maven 依赖

在你的项目中引入 FlowKit：

```xml
<dependency>
    <groupId>com.basil.flow</groupId>
    <artifactId>flow-engine-core</artifactId>
    <version>open_3.0-SNAPSHOT</version>
</dependency>
```

`flow-engine-core` 会传递依赖 `biz-flow` 和 `biz-flow-api`。如需单独引用 DTO 和 SPI 接口：

```xml
<dependency>
    <groupId>com.basil.flow</groupId>
    <artifactId>biz-flow-api</artifactId>
    <version>open_3.0-SNAPSHOT</version>
</dependency>
```

```xml
<dependency>
    <groupId>com.basil.flow</groupId>
    <artifactId>flow-ui</artifactId>
    <version>open_3.0-SNAPSHOT</version>
</dependency>
```

### 2. 配置基础设施

FlowKit 需要 MySQL 和 Redis。在你的 `application.yml` 中确保以下配置存在：

```yaml
spring:
  datasource:
    druid:
      url: jdbc:mysql://localhost:3306/flow-kit?useUnicode=true&characterEncoding=utf-8&serverTimezone=GMT%2B8
      username: root
      password: your_password
      driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
    database: 0

mybatis-plus:
  global-config:
    db-config:
      select-strategy: not_empty
      update-strategy: not_null
```

### 3. 初始化数据库

在你的数据库中创建 FlowKit 所需的表，见 init_db.sql。

### 4. 实现 SPI 接口

FlowKit 通过 SPI 接口与你的业务系统对接。**必须实现**的接口：

#### 用户账号服务 `AccountQueryService`

FlowKit 通过此接口查询审批人信息，需对接你的用户体系：

```java
@Component
public class MyAccountQueryService implements AccountQueryService {

    @Override
    public List<AccountDTO> listAccountsByCodes(List<String> accountCodes) {
        // 从你的用户系统批量查询账号
    }

    @Override
    public AccountDTO getAccountsByCode(String accountCode) {
        // 查询单个账号
    }

    @Override
    public AccountDTO getSuperiorAccount(String accountCode) {
        // 查询直属上级（"直属上级审批"规则依赖此方法）
    }

    @Override
    public List<AccountDTO> getAllAccountList() {
        // 查询全部账号（用于流程设计时的审批人选择）
    }
}
```

`AccountDTO` 字段：

| 字段 | 类型 | 说明 |
|---|---|---|
| `accountCode` | String | 账号编码（唯一标识） |
| `employeeName` | String | 姓名 |
| `activeStatus` | Integer | 在职状态：1=在职，0=离职 |
| `status` | Integer | 启用状态：1=启用，0=禁用 |

#### 组织架构服务 `OrganizationQueryService`

```java
@Component
public class MyOrganizationQueryService implements OrganizationQueryService {

    @Override
    public List<OrganizationDTO> listOrganizationsByCodes(List<String> orgCodes) { ... }

    @Override
    public OrganizationDTO getOrganizationByCode(String orgCode) { ... }

    @Override
    public List<OrganizationDTO> listAllOrganizations() { ... }
}
```

> 如果你暂时不需要对接组织和用户体系，FlowKit 提供了默认的空实现（`DefaultAccountQueryService`、`DefaultOrganizationQueryService`），可用于本地开发和测试。

---

## 前端页面

FlowKit 提供基于 Vue3 + Element Plus 的前端界面，包含审批中心、流程设计器、流程分配和模拟提交等功能模块。

### 审批中心

工作流实例的统一管理页面，支持按审批编码查询，展示流程编码、流程名称、状态、业务类型、提交人、提交时间、当前处理人等信息，可进行审批详情查看和替换审批人操作。

![审批中心-工作流实例列表](flow-ui/img/img_v3_02181_c3ae4cef-2cdb-4243-8f8f-bc8e980c096g.jpg)

### 审批详情

点击"审批详情"可查看流程的完整审批链路，包括各节点的审批人、审批状态、到达时间等信息，支持实时追踪流程进度。

![审批详情弹窗](flow-ui/img/img_v3_02181_38b6b86c-a70b-4a2c-85d9-fa8c4280d0eg.jpg)

### 流程设计器

画布式流程设计器，左侧提供节点类型面板（开始、审批、抄送、条件分支、结束），支持拖拽连线快速构建审批流程。

![流程设计器画布](flow-ui/img/img_v3_02181_076e16fd-4850-4152-9dc7-30540318902g.jpg)

### 节点属性配置

选中节点后右侧显示属性面板，可配置节点名称、审批方式、条件分支等内容。支持 if / elif / else 多分支配置，每个分支可独立编辑或删除。

![节点属性-条件分支配置](flow-ui/img/img_v3_02181_be4caa37-dd93-4ccd-a5ec-6701961b068g.jpg)

### 条件配置

点击"编辑条件"打开条件配置弹窗，支持定义条件组（AND / OR 逻辑），选择业务参数作为左值，配置运算符和右值，实现灵活的条件分支路由。

![条件配置弹窗](flow-ui/img/img_v3_02181_b347fb48-5edb-4edb-b8cb-2f554dcf7f4g.jpg)

### 事件定义

事件定义管理页面，支持创建和管理事件。事件分为四种类型：

| 分类              | 说明       | Bean 名称                   | 参数说明                                                  |
|-----------------|----------|---------------------------|-------------------------------------------------------|
| **NOTIFY**      | 消息通知（内置） | `notifyEventHandler`      | 通知类型、模板编码、接收人，支持 `${submitUserCode}` 等占位符             |
| **DATA**        | 数据同步（内置） | `dataEventHandler`        | 数据源标识、同步类型                                            |
| **INTEGRATION** | 集成调用（内置） | `integrationEventHandler` | API 地址、请求方式、请求头、请求体，支持 `${workflowInstanceCode}` 等占位符 |
| **CUSTOM**      | 自定义事件    | 用户指定                      | 用户自行实现 `FlowEventHandler` 接口                          |

新增内置类型事件时，系统自动带出对应的 Bean 名称和参数模板，用户只需填写事件编码、名称和具体参数值即可。

### 节点事件配置

在图引擎流程设计器中，选中任意节点后，右侧属性面板底部提供"节点事件"配置区域：

1. 点击"配置事件"按钮，弹出事件选择对话框
2. 从下拉列表选择已定义的事件（支持过滤）
3. 选择后自动带出该事件的参数模板，可直接修改占位符或硬编码值
4. 确认后事件绑定到当前节点，触发时机固定为"节点执行后"

流程运行时，节点执行完成后自动触发绑定的事件。支持同步和异步两种执行模式，由事件定义的 `defaultAsync` 字段控制。

---

## WorkflowEngine 接口

`WorkflowEngine` 是 FlowKit 对外提供的核心入口，封装了工作流的全部操作能力。通过 Spring 注入即可使用：

```java
@Resource
private WorkflowEngine workflowEngine;
```

根据流程模板的 `engineType` 自动选择引擎实现（`SerialWorkflowEngine` 或 `GraphWorkflowEngine`），调用方无需关心底层引擎差异。

### 核心方法

| 方法 | 说明 |
|---|---|
| `createWorkflowInstance(...)` | 创建流程实例，解析执行路径，生成快照 |
| `startWorkflow(instanceCode)` | 启动流程，执行第一个节点 |
| `approveWorkflow(...)` | 审批通过，推进到下一节点 |
| `rejectWorkflow(...)` | 审批驳回，流程终止 |
| `transferWorkflow(...)` | 转交审批任务给其他人 |
| `addSignWorkflow(...)` | 加签（增加审批人） |
| `cancelWorkflow(...)` | 撤回/取消流程 |
| `retreatWorkflow(...)` | 退回上一步 |


### 调用示例

```java
// 1. 创建并启动流程实例
String instanceCode = workflowEngine.createWorkflowInstance(
    workflowPO,        // 流程模板
    null,              // associationCode（关联编码，可选）
    "user001",         // 提交人
    "EXP-2026-001",    // 业务编码
    "EXPENSE",         // 业务类型
    "{\"amount\":5000}" // 业务快照 JSON（用于条件判断）
);
workflowEngine.startWorkflow(instanceCode);

// 2. 审批通过
workflowEngine.approveWorkflow(
    instanceCode,      // 流程实例编码
    recipientCode,     // 审批事项编码
    "user002",         // 审批人编码
    "张三",            // 审批人姓名
    "同意"             // 审批意见
);

// 3. 审批驳回
workflowEngine.rejectWorkflow(
    instanceCode, recipientCode, "user002", "张三", "金额超标"
);
```

---

## 自定义扩展

### 自定义审批规则 `ApprovalRule`

FlowKit 通过注册表模式管理审批规则。内置规则：

| 规则编码 | 说明 | 参数 |
|---|---|---|
| `designated_employee` | 指定人员 | 账号编码 |
| `direct_supervisor` | 直属上级 | 无 |
| `submitter` | 提交人本人 | 无 |
| `designated_position` | 指定岗位（预留） | 岗位编码 |
| `direct_up_supervisor` | 上级的上级（预留） | 无 |

添加自定义规则只需实现接口并注册为 Spring Bean：

```java
@Component
public class DepartmentHeadRule implements ApprovalRule {

    @Override
    public String getCode() {
        return "department_head";
    }

    @Override
    public String getDesc() {
        return "部门负责人审批";
    }

    @Override
    public List<String> getUserCode(BusinessParam businessParam, String... args) {
        // businessParam 包含：submitUserCode、organizationCode、businessCode、businessType
        // args 为模板配置时传入的额外参数
        String orgCode = businessParam.getOrganizationCode();
        // 查询部门负责人...
        return Collections.singletonList(headAccountCode);
    }
}
```

`ApprovalRuleRegistry` 在应用启动时自动扫描并注册所有 `ApprovalRule` 实现。流程模板设计界面也会自动拉取已注册的规则列表供选择。

### 自定义业务参数 `BusinessWorkflowParamBase`

用于在条件判断中引用业务单据的字段。例如"报销金额 > 10000 时需要总监审批"：

```java
@Component
public class AmountParam implements BusinessWorkflowParamBase {

    @Override
    public String getCode() {
        return "amount";       // 条件配置时的左值编码
    }

    @Override
    public String getName() {
        return "报销金额";      // 条件配置界面的显示名称
    }

    @Override
    public String getFieldType() {
        return "Number";       // 值类型：String / Number / Array
    }

    @Override
    public String getValue(ParamBaseDTO paramBase) {
        // 从业务快照 JSON 中提取值
        JSONObject snapshot = JSON.parseObject(paramBase.getBusinessSnapshot());
        return snapshot.getString("amount");
    }
}
```

注册后：
- 流程设计器的条件配置界面会自动显示"报销金额"作为可选左值
- 流程实例创建时，引擎通过 `getValue()` 获取实际值进行条件判断

### 自定义事件处理器 `FlowEventHandler`

实现 `FlowEventHandler` 接口并注册为 Spring Bean，即可作为自定义事件被节点引用：

```java

@Component
public class MyCustomEventHandler implements FlowEventHandler {

    @Override
    public String getEventCode() {
        return "my_custom_event";
    }

    @Override
    public String getEventName() {
        return "我的自定义事件";
    }

    @Override
    public String getParamSchema() {
        return "{\n" +
                "    \"action\": \"${businessType}\",\n" +
                "    \"instanceCode\": \"${workflowInstanceCode}\"\n" +
                "}";
    }

    @Override
    public EventExecuteResult execute(Map<String, Object> params) {
        EventContext context = (EventContext) params.get("context");
        // 从 context 获取流程信息，执行业务逻辑
        return EventExecuteResult.success("执行成功");
    }
}
```

在事件定义页面选择"自定义事件"类型，填写 Bean 名称（如 `myCustomEventHandler`），即可在流程节点中配置使用。

`EventHandlerRegistry` 在应用启动时自动扫描并注册所有 `FlowEventHandler` 实现。

### 事件执行机制

```
节点执行完成
    │
    ▼
AbstractWorkflowNodeStrategy.afterExecute()
    │
    ├── 构建 EventContext（workflowCode, instanceCode, nodeCode, submitUserCode 等）
    │
    ▼
EventHandlerExecutor.trigger("AFTER_LEAVE", context)
    │
    ├── 查询节点绑定的事件配置（按 execOrder 排序）
    │
    ├── 逐个执行：
    │     ├── 解析处理器（内置从注册表获取，自定义从 Spring 容器按 beanName 获取）
    │     ├── 构建参数（paramSchema 中的 ${xxx} 占位符替换为上下文实际值）
    │     └── 同步/异步执行（由事件定义的 defaultAsync 控制）
    │
    ▼
节点后续逻辑（MQ 推送等）
```

支持的占位符：`${workflowCode}`、`${workflowInstanceCode}`、`${workflowNodeCode}`、`${submitUserCode}`、`${businessCode}`、
`${businessType}`、`${businessSnapshot}`。

---

## 架构设计

### 双引擎模式

```
┌──────────────────────────────────────────────────────┐
│                  WorkflowEngine 接口                   │
│  createInstance / start / approve / reject / transfer │
└──────────────────────┬───────────────────────────────┘
                       │
          ┌────────────┴────────────┐
          ▼                         ▼
┌───────────────────┐     ┌──────────────────┐
│  Serial Engine    │     │  Graph Engine    │
│  engineType = 0   │     │  engineType = 1  │
│                   │     │                  │
│  按 serialNum     │     │  图拓扑行走       │
│  线性推进         │     │  LOGIC 节点解析   │
│  节点条件过滤     │     │  if/elif/else    │
└───────────────────┘     └──────────────────┘
          │                         │
          └────────────┬────────────┘
                       ▼
          ┌──────────────────────────┐
          │   运行时快照 (Snapshot)   │
          │  创建时确定执行路径       │
          │  运行时按 serialNum 推进  │
          └──────────────────────────┘
```

**序列号引擎**：节点按 `serialNum` 排序，创建实例时评估每个节点的条件组，不在路径上的节点被跳过。适合简单线性审批。

**图引擎**：节点通过连线构成有向图，LOGIC 节点包含 if / elif / else 分支。创建实例时 `GraphPathResolver` 从 START 节点出发解析条件分支，生成线性执行路径。适合复杂多分支审批。

### 节点策略

```
AbstractWorkflowNodeStrategy
  ├── ApprovalWorkflowNode (type=0)  → 创建审批事项，等待人工处理
  ├── NotifyWorkflowNode   (type=1)  → 创建抄送通知，自动通过
  ├── LogicWorkflowNode    (type=2)  → 图引擎已在创建时解析，运行时透传
  └── TailWorkflowNode     (type=4)  → 结束节点，完成流程实例
```


---

## 条件组系统

条件组支持递归嵌套，用于节点进入条件（序列号引擎）和分支条件（图引擎）。

```
条件组 (AND)
├── 条件项：报销金额 > 1000
├── 条件项：费用类型 = 差旅
└── 子条件组 (OR)
    ├── 条件项：部门 = 技术部
    └── 条件项：部门 = 产品部
```

### 运算符

| 编码 | 符号 | 说明 |
|---|---|---|
| EQ | = | 等于 |
| NE | != | 不等于 |
| GT | > | 大于 |
| GE | >= | 大于等于 |
| LT | < | 小于 |
| LE | <= | 小于等于 |
| BETWEEN | between | 区间 |
| IN | in | 包含于 |
| NOT_IN | not in | 不包含于 |
| LIKE | like | 模糊匹配 |
| STARTS_WITH | startsWith | 前缀匹配 |
| ENDS_WITH | endsWith | 后缀匹配 |
| IS_NULL | isNull | 为空 |
| IS_NOT_NULL | isNotNull | 不为空 |

### 内置固定参数

| 编码 | 说明 |
|---|---|
| SUBMITTER_CODE | 提交人编码 |
| SUBMITTER_DEPT_CODE | 提交人部门编码 |
| BIZ_ORGANIZATION_CODE | 业务组织编码 |
| BUSINESS_TYPE_CODE | 业务类型编码 |

---

## 数据库表结构

### 流程定义

| 表名                                | 说明        |
|-----------------------------------|-----------|
| `t_workflow`                      | 流程模板主表    |
| `t_workflow_node`                 | 流程节点      |
| `t_workflow_node_recipient`       | 节点审批人规则   |
| `t_workflow_transition`           | 连线（图引擎）   |
| `t_workflow_node_branch`          | 条件分支（图引擎） |
| `t_workflow_condition_group`      | 条件组（支持嵌套） |
| `t_workflow_condition_item`       | 条件项       |
| `t_workflow_parameter_definition` | 业务参数定义    |

### 流程实例

| 表名                                   | 说明             |
|--------------------------------------|----------------|
| `t_workflow_instance`                | 流程实例（含快照 JSON） |
| `t_workflow_instance_node`           | 实例节点           |
| `t_workflow_instance_node_hierarchy` | 节点审批层级         |
| `t_workflow_instance_node_recipient` | 实例审批事项         |
| `t_workflow_instance_notify_record`  | 抄送通知记录         |
| `t_workflow_log`                     | 流程日志           |

### 分配与推送

| 表名                       | 说明                 |
|--------------------------|--------------------|
| `t_workflow_distribute`  | 业务类型 + 组织 → 流程模板映射 |
| `t_ems_push_task`        | 消息推送任务             |
| `t_ems_push_task_record` | 推送记录               |

### 事件系统

| 表名                      | 说明                                    |
|-------------------------|---------------------------------------|
| `t_event_definition`    | 事件定义表（事件编码、名称、分类、参数 Schema、异步配置等）     |
| `t_workflow_node_event` | 节点事件绑定表（节点与事件的关联关系、触发时机、执行顺序、节点级参数配置） |

> 所有表共享基础字段：`id`、`gmt_create`、`gmt_modified`、`creator`、`modifier`、`is_deleted`、`remark`。

---

## 状态码

### 流程实例状态

| 值 | 说明 |
|---|---|
| 0 | 已提交 |
| 1 | 审批中 |
| 2 | 已通过 |
| -1 | 已驳回 |
| 9 | 已结束 |

### 节点状态

| 值 | 说明 |
|---|---|
| 0 | 待处理 |
| 1 | 处理中 |
| 2 | 已通过 |
| -1 | 已驳回 |
| 4 | 已失效 |

---

## 本地验证

项目自带 `flow-server` 模块用于本地开发验证，无需集成到业务项目即可体验完整功能：

```bash
# 1. 编译
mvn clean install -DskipTests

# 2. 启动后端（需要 MySQL 和 Redis）
cd flow-server
mvn spring-boot:run

# 3. 启动前端流程设计器
cd flow-ui
npm install && npm run dev
```

- 后端：`http://localhost:8080`
- 前端设计器：`http://localhost:3000`

---

## License

Apache License 2.0
=======
一款轻量级、可简单集成的审批流程引擎sdk工具
>>>>>>> 626066567fc404f5b2cf86a3611be5d61946e7c5
