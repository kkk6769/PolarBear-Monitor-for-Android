# PolarBear Panel Mobile — 开发进度

> 最后更新：2026-12-30

---

## 已完成

### 面板（Phase 1）

| 功能 | 说明 |
|------|------|
| REST 初始加载 | `GET /api/v1/servers`，OkHttp 异步 |
| WebSocket 实时 | `/ws` 每秒推送，断线 2s 自动重连 |
| 全局数据仓库 | `Repository` 单例：servers / connected / history（300 条），跨页面共享连接 |
| 概览卡片 | 总计 / 在线 / 离线 / 网络（速率 + 累计流量） |
| 服务器卡片 | 在线灯、国旗、CPU/MEM/磁盘进度、上下行、运行时间·系统·地区 |
| 详情页 | 信息区 + 5 张实时面积图（CPU / 内存+Swap / 磁盘 / 上行 / 下行） |
| 自定义图表 | `AreaChartView` 自绘，无第三方图表依赖 |
| 空态 | 未配置地址 / 等待数据两种空态 |

### 主题与国际化

| 功能 | 说明 |
|------|------|
| 深浅主题 | 跟随系统 / 浅色 / 深色，默认深色，`AppCompatDelegate` 运行时切换 |
| 双语 | `values`（英文）/ `values-zh`（中文），`setApplicationLocales` 切换 |
| 配色 | 对齐 Web 前端（深色 `#16161c` / 浅色 `#f5f5f7`，强调色 `#00D4FF`） |
| 状态栏适配 | `Insets.kt` 应用系统栏 inset，避免内容被状态栏遮挡 |

### 推送（Phase 2）

| 功能 | 说明 |
|------|------|
| FCM 接入 | google-services 插件 + firebase-messaging（BoM 34.0.0） |
| token 上报 | `PushRegistrar` → `POST /api/v1/push/register` |
| 通知 | 通知渠道、前台 data/notification 消息、点击进 App |
| 权限 | Android 13+ 运行时申请 `POST_NOTIFICATIONS` |
| 修复 | 去掉「token 已存即短路」，改为 token + 地址就绪即上报，失败可重试 |

### 其它

| 功能 | 说明 |
|------|------|
| 应用图标 | 北极熊图标（自适应 + 各密度旧式） |
| 设置页 | Dashboard 地址 / 主题 / 语言 |

---

## 待办

- 服务器列表搜索 / 筛选
- 下拉刷新
- 自定义告警阈值（当前由服务端控制）
- 通知点击直达对应服务器详情页

---

## 已知限制

- 详情页图表仅保留最近 60 秒实时数据，无长期历史
- 接收推送依赖 Google Play 服务（FCM），无 GMS 的设备仅能看面板、不能收推送
- 无 TLS 校验（App 端按明文 HTTP 访问，与 Dashboard 同网段使用）
- 仅中文 / 英文两种语言
