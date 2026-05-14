# SeedCollector（安卓基础版骨架）

基于需求规格说明书（`docs/林草种质资源野外采集与复采系统_需求规格说明书_V1.0_2026-04-09.md`）搭建的 Android 多模块工程，目标是先落地 V1 最小功能闭环，并预留后续扩展接口。

## 技术框架

- Kotlin + Jetpack Compose
- Android Jetpack（Navigation / ViewModel / Lifecycle）
- 分层接口设计（`core:contract`）
- 可替换数据实现（当前为 `core:data` 内存实现）

## 模块划分

- `app`：UI 与页面路由（登录、任务、采集、轨迹、同步）
- `core:model`：统一业务模型（Task / CollectionPoint / Sample / Track / Sync）
- `core:contract`：仓储与能力接口（可供多人并行开发）
- `core:data`：基础假实现（InMemory + Fake Gateway），用于联调演示

## 当前已实现的基础功能（V1 基础）

1. 登录（Mock 登录，支持会话状态）
2. 任务列表（任务刷新、进入采集/轨迹）
3. 采集点草稿创建（经纬度 + 描述）
4. 样品记录新增（物种、数量、成熟度、袋签）
5. 袋签二维码池校验与扫码绑定（当前为内存版后端模拟）
6. 轨迹开始/暂停/继续/结束（当前为模拟轨迹）
7. 同步中心（待同步队列 + 一键同步）

## 已预留的扩展接口（重点）

位于 `core/contract/src/main/java/com/seed/core/contract/`：

- `AuthRepository`
- `TaskRepository`
- `CollectionRepository`
- `TrackRepository`
- `SyncRepository`
- `QrScannerGateway`
- `QrCodeRepository`
- `MediaGateway`
- `WeatherGateway`
- `AiIdentifyGateway`

后续同事可直接替换实现层，不改动上层 UI：

- 接入真实后端 API（替换 InMemory Repository）
- 接入 Room + DataStore（离线可靠存储）
- 接入定位 SDK（真实轨迹）
- 接入扫码 SDK、二维码标签池后端、拍照上传、天气 API
- 接入本地 AI 推理 SDK（只改 `AiIdentifyGateway`）

## 二维码标签池链路

当前实现内置一组模拟袋签标签（如 `BAG-000001`）。采集员点击“扫码验签”后，App 先通过 `QrScannerGateway` 读取二维码，再通过 `QrCodeRepository` 查询标签池；只有状态为 `UNUSED` 的标签会写入样品袋签编号。保存样品后进入同步队列，同步时会再次校验并把二维码状态更新为 `BOUND`，关联样品、采集点和任务。后续接真实后端时替换 `QrCodeRepository` 实现即可。

## 下一步建议（团队并行）

- A 组：`TaskRepository` + `AuthRepository` 对接后端
- B 组：`CollectionRepository` + Room 本地库
- C 组：`TrackRepository` 对接 GPS/北斗与后台服务
- D 组：`SyncRepository` 做断点续传、冲突策略、重试机制

## 运行说明

1. 用 Android Studio 打开项目根目录；
2. 等待 Gradle Sync；
3. 运行 `app` 模块。

> 当前仓库是骨架工程，未提交真实服务端地址与生产配置。
