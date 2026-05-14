# SeedCollector 项目架构说明（基于当前仓库实现）

- 文档日期：2026-04-09
- 适用范围：`app`、`core:model`、`core:contract`、`core:data`
- 目标：说明当前 Android 多模块骨架工程的结构分层、运行流、扩展点与演进方向

---

## 1. 架构总览

当前项目采用 **多模块 + 接口分层 + 可替换实现** 的方式搭建 V1 骨架：

- `app` 负责 UI、路由、ViewModel 与用户交互；
- `core:model` 提供统一业务数据模型；
- `core:contract` 提供仓储/网关接口（上层依赖抽象）；
- `core:data` 提供当前可运行的 InMemory/Fake 实现。

该架构的核心思想是：**先跑通业务闭环，再逐步替换数据实现（网络/数据库/设备能力）**。

---

## 2. 模块依赖关系

### 2.1 Gradle 模块

- `:app`
- `:core:model`
- `:core:contract`
- `:core:data`

### 2.2 编译期依赖图

```mermaid
graph LR
    app[:app] --> model[:core:model]
    app --> contract[:core:contract]
    app --> data[:core:data]

    contract --> model
    data --> model
    data --> contract
```

### 2.3 依赖解读

- `contract -> model`：接口使用统一模型对象；
- `data -> contract`：实现接口；
- `app` 直接依赖 `data`（用于拿 `DefaultAppContainer`），当前属于“轻量手动 DI”方案；
- 从分层思想看，`app` 主要通过 `contract` 与 `model`编程，`data` 可被替换。

---

## 3. 分层职责与关键文件

| 层级 | 职责 | 关键文件 |
|---|---|---|
| UI / 导航层（app） | 页面展示、交互、路由跳转 | `app/src/main/java/com/seed/app/navigation/AppNavHost.kt` |
| 表现层（ViewModel） | UI 状态管理、调用仓储接口、流程编排 | `feature/*/*ViewModel.kt` |
| 领域契约层（contract） | 仓储接口与扩展网关抽象 | `core/contract/.../*.kt` |
| 数据实现层（data） | InMemory 仓储、Fake 外部能力、容器装配 | `core/data/.../*.kt` |
| 业务模型层（model） | 任务、采集、轨迹、同步、会话等统一模型 | `core/model/.../*.kt` |

---

## 4. 运行时架构（启动与装配）

### 4.1 启动入口

1. `MainActivity` 创建 `DefaultAppContainer`；
2. `SeedCollectApp` 初始化 `NavController`；
3. `AppNavHost` 注册路由并把 Repository/Gateway 传入各 Screen。

### 4.2 依赖注入方式

当前为 **手动注入**：

- `DefaultAppContainer` 直接持有全部仓储与网关实例；
- 页面通过 `viewModel(factory = simpleViewModelFactory { ... })` 创建 ViewModel；
- ViewModel 构造函数拿到 `contract` 层接口（以及必要网关）。

---

## 5. 核心业务流

### 5.1 登录流

- `LoginScreen` -> `LoginViewModel.login()`
- 调用 `AuthRepository.login(account, password)`
- `InMemoryAuthRepository` 生成 `UserSession` 并更新 `session: StateFlow<UserSession?>`
- 成功后通过 `LoginEvent.LoginSuccess` 导航到任务页

### 5.2 采集流（采集点 + 样品）

- `CollectionViewModel.createPoint()`：
  - 调 `CollectionRepository.createCollectionPoint(...)`
  - 成功后向 `SyncRepository.enqueue(...)` 加入 `BizType.COLLECTION_POINT`
- `CollectionViewModel.addSample()`：
  - 调 `CollectionRepository.addSample(...)`
  - 成功后向同步队列加入 `BizType.SAMPLE`
- `fillBagCodeByScan()`：调用 `QrScannerGateway.scanCode()` 读取袋签，再通过 `QrCodeRepository.getLabel()` 校验二维码池状态
- `addSample()`：保存带 `bagCode` 的样品草稿，并加入 `BizType.SAMPLE` 同步队列
- `SyncRepository.syncAll()`：同步样品时通过 `QrCodeRepository.bindToSample()` 将二维码状态改为已绑定

### 5.3 轨迹流

- `TrackViewModel.start/pause/resume/stop()` 调 `TrackRepository`
- `stop()` 后若状态为 `FINISHED`，向同步队列加入 `BizType.TRACK`

### 5.4 同步流

- `SyncViewModel` 订阅 `SyncRepository.observeQueue()`
- `syncAll()` 调用 `SyncRepository.syncAll()`
- `InMemorySyncRepository` 根据规则更新每条 `SyncItem` 状态并返回 `SyncSummary`

---

## 6. 状态管理与并发模型

### 6.1 状态管理

- UI 层：每个功能模块一个 `UiState`（`MutableStateFlow` + `collectAsStateWithLifecycle`）；
- 事件流：登录使用 `MutableSharedFlow<LoginEvent>`；
- 仓储层：任务、采集点、轨迹、同步队列均通过 `Flow/StateFlow` 向上游暴露。

### 6.2 并发与一致性

`core:data` 中涉及共享可变状态的位置，普遍使用 `Mutex.withLock` 保证原子更新：

- `InMemoryCollectionRepository`
- `InMemoryTrackRepository`
- `InMemorySyncRepository`

这使得当前单进程内存实现在并发调用场景下具备基础一致性。

---

## 7. 可扩展点（已预留）

`core:contract` 已定义以下可替换边界：

### 7.1 仓储接口

- `AuthRepository`
- `TaskRepository`
- `CollectionRepository`
- `TrackRepository`
- `SyncRepository`

### 7.2 外部能力网关

- `QrScannerGateway`
- `QrCodeRepository`
- `MediaGateway`
- `WeatherGateway`
- `AiIdentifyGateway`

未来可在 `core:data` 中新增真实实现（HTTP API / Room / SDK），并在 `AppContainer` 替换绑定，不影响上层页面逻辑。二维码池后端替换点是 `QrCodeRepository`，手机扫码 SDK 替换点是 `QrScannerGateway`。

---

## 8. 当前架构评估

### 8.1 优点

1. **模块边界清晰**：模型、契约、实现、UI 解耦；
2. **联调成本低**：InMemory + Fake 可离线演示完整主链路；
3. **扩展友好**：真实后端、定位、扫码、AI 可按接口替换；
4. **团队并行性好**：可按 Repository/Gateway 切分开发。

### 8.2 当前局限

1. **依赖注入较原始**：`app` 直接依赖 `core:data`，装配集中在 Activity；
2. **持久化缺失**：暂无 Room/DataStore，进程重启后状态丢失；
3. **同步能力仍是演示级**：无断点续传、冲突解决、重试策略编排；
4. **缺少测试体系**：当前仓库基本无单元测试/集成测试；
5. **安全与配置未工程化**：token、环境配置、日志脱敏等尚未纳入。

---

## 9. 建议的下一阶段演进（按优先级）

1. **离线可靠存储**：引入 Room + DataStore，替换 InMemory；
2. **真实数据源接入**：实现 API Repository，并做本地/远端合并策略；
3. **依赖注入升级**：引入 Hilt/Koin（或继续手动 DI 但拆分模块装配）；
4. **同步引擎升级**：状态机化同步任务、重试/退避/冲突策略；
5. **测试补齐**：先覆盖 `core:data` 与 ViewModel 的关键用例；
6. **能力网关落地**：扫码、定位、媒体、天气、AI 分步接入真实 SDK/API。

---

## 10. 关键代码索引（便于快速定位）

```text
app/src/main/java/com/seed/app/MainActivity.kt
app/src/main/java/com/seed/app/navigation/AppNavHost.kt
app/src/main/java/com/seed/app/feature/*/*Screen.kt
app/src/main/java/com/seed/app/feature/*/*ViewModel.kt

core/model/src/main/java/com/seed/core/model/*.kt
core/contract/src/main/java/com/seed/core/contract/*.kt
core/data/src/main/java/com/seed/core/data/AppContainer.kt
core/data/src/main/java/com/seed/core/data/InMemory*.kt
core/data/src/main/java/com/seed/core/data/FakeGateways.kt
```

> 结论：该项目已经具备“可运行、可演示、可扩展”的 V1 骨架架构，适合作为后续真实能力逐步替换的基础工程。
