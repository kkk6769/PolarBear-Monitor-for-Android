# 🐻‍❄️ PolarBear Panel Mobile

[![GitHub](https://img.shields.io/badge/GitHub-kkk6769%2FPolarBear--Monitor--for--Android-blue?logo=github)](https://github.com/kkk6769/PolarBear-Monitor-for-Android)
[![minSdk](https://img.shields.io/badge/minSdk-24-green)](https://developer.android.com)

[PolarBear Monitor](https://github.com/kkk6769/PolarBear-Monitor) 的官方 Android 手机端。实时查看服务器监控面板，并通过 FCM 接收「下线 / CPU / 内存 / 磁盘过载」告警推送。

## 特性

- **实时面板** — REST 初始加载 + WebSocket 每秒实时刷新，无需手动下拉
- **概览统计** — 总计 / 在线 / 离线 / 网络（上下行速率 + 累计流量）四卡片
- **服务器卡片** — 在线脉冲灯、国旗、CPU / 内存 / 磁盘进度条、上下行速率与累计流量、运行时间 · 系统 · 地区
- **服务器详情页** — 完整信息（运行时间 / 架构 / 内存 / 磁盘 / 地区 / 系统 / CPU / 负载 / 累计流量）+ 近 60 秒实时面积图（CPU / 内存+Swap / 磁盘 / 网络上下行）
- **深浅主题** — 跟随系统 / 浅色 / 深色，默认深色，一键切换
- **中英双语** — 运行时切换，国家名按语言本地化
- **FCM 告警推送** — 服务器下线 / CPU / 内存 / 磁盘过载时收到手机通知，点击直达面板
- **断线自动重连** — WebSocket 断开后 2s 自动重连

## 技术栈

| 层 | 技术 |
|------|------|
| 语言 | Kotlin |
| 构建 | Gradle 9.6 + AGP 9.5.3（内置 Kotlin） |
| UI | Android View 体系 + Material 3 + 自定义面积图 `AreaChartView` |
| 网络 | OkHttp（REST + WebSocket）、Gson、Coil（国旗） |
| 推送 | Firebase Cloud Messaging（BoM 34.0.0） |
| SDK | compileSdk 37 / minSdk 24 / targetSdk 37 |

## 要求

- Android 7.0+（API 24）
- 手机能访问 Dashboard（同一局域网，或公网可达）
- 接收推送需设备具备 Google Play 服务（FCM）

## 构建

```bash
# 需要 JDK 17+（推荐 Android Studio 自带 JBR）
./gradlew assembleDebug
# 或 Windows
gradlew.bat assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

## 使用

1. 安装 APK，在「设置」里填写 Dashboard 地址（形如 `http://<IP>:8000`）。
2. 主界面即显示服务器实时面板。
3. 点任意服务器卡片进入详情页查看实时图表。
4. 首次启动授权通知权限后，即可接收告警推送。

## 配置

| 项 | 位置 | 说明 |
|------|------|------|
| Dashboard 地址 | 设置页 | 形如 `http://<IP>:8000`，保存后立即生效 |
| 主题 | Header 图标 / 设置页 | 跟随系统 / 浅色 / 深色 |
| 语言 | Header「中 / EN」/ 设置页 | 中文 / English |

## 对接的 Dashboard API

| 方法 | 路径 | 说明 |
|------|------|------|
| `GET` | `/api/v1/servers` | 初始加载服务器列表 |
| `WS` | `/ws` | WebSocket 实时数据推送 |
| `POST` | `/api/v1/push/register` | 上报 FCM token（body：`{"token","platform":"android"}`） |

## 项目结构

```
app/src/main/java/PolarBear/Panel/Mobile/Workplace/
├── App.kt                             # Application：主题/语言/通知渠道/连接初始化
├── MainActivity.kt                    # 面板主页（概览 + 列表）
├── ServerDetailActivity.kt            # 服务器详情（信息 + 图表）
├── SettingsActivity.kt                # 设置（地址/主题/语言）
├── ServerAdapter.kt                   # 列表适配器（概览/卡片/页脚）
├── HeaderView.kt                      # 顶部栏组件
├── AreaChartView.kt                   # 自绘实时面积图
├── net/Repository.kt                  # REST + WebSocket + 历史缓存（单例）
├── PushRegistrar.kt                   # FCM token 拉取与上报
├── PolarBearFirebaseMessagingService.kt
├── model/Models.kt                    # 数据模型（对齐 ServerDisplay JSON）
├── Prefs.kt / Format.kt / Appearance.kt / Insets.kt
```

## 关联项目

- 服务端：[PolarBear Monitor](https://github.com/kkk6769/PolarBear-Monitor)（Go 后端 + React 前端）
- 推送链路：服务端告警引擎 → FCM → 本 App

## 推送通知配置

完整图文教程（Firebase 申请 → 文件放置 → 编译 → 验证 → 排错）见 **[FCM-SETUP.md](FCM-SETUP.md)**。

## 说明

- `google-services.json` 是 Firebase 的公开客户端配置，已随仓库提供；`service-account.json` 是服务端使用的私钥文件，未包含在本仓库中，请勿提交或公开。
- 收到推送的前提：服务端已开启告警（`POLARBEAR_ALERT_ENABLED=true`）并配置好 FCM `service-account.json`。
