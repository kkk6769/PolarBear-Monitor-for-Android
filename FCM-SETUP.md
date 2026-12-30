# 📲 PolarBear Panel Mobile — 通知（FCM 推送）配置说明

> 这篇教你从零开始，把「服务器掉线 / CPU / 内存 / 磁盘过载 → 手机收到推送通知」这条链路跑通。
> 写得很啰嗦，照着做就行。

---

## 一、先搞懂整条链路（很重要）

推送不是 App 一个人能完成的，需要 **App + Dashboard 服务端 + Firebase** 三方配合：

```
① 手机 App                         ② 你的服务器(Dashboard)              ③ Firebase 云
┌──────────────┐                 ┌───────────────────────┐            ┌──────────────┐
│ 拿 FCM token │──上报 token────▶│ 存进 push_tokens 表    │            │              │
│              │                 │  检测到告警(掉线/过载)  │──OAuth2──▶│  FCM 服务     │
│  收到通知 ◀──┼─────────────────┼───────────────────────┼──推送──────│              │
└──────────────┘                 └───────────────────────┘            └──────────────┘
```

三句话总结：
1. **App**：向 Firebase 要一个「设备 token」，然后把这个 token 报给你的 Dashboard。
2. **Dashboard**：检测到告警时，用 `service-account.json` 去 Firebase 换权限，再让 Firebase 把通知推给那个 token。
3. **Firebase**：中间的信使，负责「把通知送到手机」。

所以你会看到有两个 Firebase 文件，作用完全不同：

| 文件 | 给谁用 | 放哪 | 能提交 git 吗 |
|------|--------|------|--------------|
| `google-services.json` | **App 用**（告诉 App 连哪个 Firebase 项目） | `app/` 目录 | ✅ 可以（公开配置，没有私钥） |
| `service-account.json` | **服务端用**（服务端代表你发推送的「钥匙」） | 服务器上 | ❌ 绝对不能！含私钥 |

> ⚠️ **`service-account.json` 是私钥**，泄露 = 别人能冒充你的项目发推送、操作你的 Firebase。永远别提交 git、别放进 App、别发给别人。

---

## 二、准备工作（需要什么）

1. **一台能装 App 的安卓手机**（接收推送需要手机有 **Google Play 服务**；华为/部分国内 ROM 没有 GMS 会收不到推送，但看面板没问题）。
2. **电脑能编译**：装好 JDK 17+（推荐直接装 Android Studio，自带 JBR）。
3. **一个 Google 账号**（去 Firebase 控制台要用）。
4. **已经跑起来的 PolarBear Monitor Dashboard**（没有的话先部署服务端，见 [PolarBear Monitor](https://github.com/kkk6769/PolarBear-Monitor)）。

---

## 三、申请 Firebase（一次性，约 5 分钟）

### 第 1 步：创建 Firebase 项目

1. 打开 https://console.firebase.google.com/ 并登录 Google 账号。
2. 点「**Add project / 添加项目**」。
3. 项目名随便起，比如 `PolarBear Monitor`。
4. 后面几步一路「继续」即可（Google Analytics 可开可不开，不影响推送）。

### 第 2 步：注册 Android 应用（拿到 google-services.json）

1. 在刚建的项目里，点中间的 **Android 图标**（🐻 下面的机器人图标）。
2. 填「**Android package name（软件包名）**」：

   ```
   PolarBear.Panel.Mobile
   ```

   > ⚠️ **这个包名必须一字不差**，就是本项目的 `applicationId`。填错会导致 App 初始化 Firebase 失败。

3. 其它项可跳过，点「**Register app / 注册应用**」。
4. 下一步会给你一个 **`google-services.json`** 文件，点「**Download / 下载**」。
5. **把这个文件放到本项目的 `app/` 目录下**（路径：`app/google-services.json`）。
6. 之后 Firebase 控制台还让你做「添加依赖」之类，**不用做**——本项目代码里已经配好了。

### 第 3 步：生成服务账号私钥（拿到 service-account.json）

这个文件是给**服务端**用的，不是给 App 用的。

1. 在 Firebase 控制台，点左上角 **齿轮 ⚙️ → Project settings / 项目设置**。
2. 切到「**Service accounts / 服务账号**」标签页。
3. 点「**Generate new private key / 生成新的私钥**」。
4. 会下载一个 `service-account.json`。
5. **把它放到你的服务器上**（比如 `/opt/polarbear/service-account.json`），然后给 Dashboard 设置环境变量：

   ```bash
   POLARBEAR_FCM_CREDENTIALS=/opt/polarbear/service-account.json
   POLARBEAR_ALERT_ENABLED=true
   ```

   > 用服务端 `install.sh` 装的话，脚本会引导你填这些；手动部署就自己在服务里加环境变量。

---

## 四、文件放哪（一张表看明白）

```
本项目仓库（你的电脑/代码仓库）          服务器
├── app/
│   └── google-services.json   ← 第2步下载的，放这里
├── ... 其它代码 ...
└── (没有 service-account.json，别放这里)

服务器
└── /opt/polarbear/
    └── service-account.json   ← 第3步下载的，放这里
```

再强调一次：
- `app/google-services.json`：**放进代码仓库没问题**（公开配置）。
- `service-account.json`：**只在服务器上**，代码仓库的 `.gitignore` 已经把它屏蔽了。

---

## 五、编译 App

### 1. 先确认文件就位

```
app/google-services.json   ← 必须在！
```

### 2. 编译

Windows（命令行）：
```bat
gradlew.bat assembleDebug
```

macOS / Linux：
```bash
./gradlew assembleDebug
```

> 首次编译会自动下载依赖（Gradle + Firebase SDK 等），需要联网，耐心等几分钟。

### 3. 产物位置

```
app/build/outputs/apk/debug/app-debug.apk
```

把这个 APK 装到手机上即可。

---

## 六、手机上跑起来 + 验证

1. 安装 `app-debug.apk`。
2. 打开 App → 进「设置」→ 填你的 Dashboard 地址（如 `http://192.168.1.5:8000`）→ 保存。
3. 首次启动会弹「允许通知」权限，点**允许**（不给权限就收不到通知）。
4. 验证 token 上报（电脑连手机开 USB 调试）：
   ```bash
   adb logcat -s PushRegistrar
   ```
   看到下面两行就说明 App 端 OK 了：
   ```
   PushRegistrar: token ready: xxxxxxxxxx...
   PushRegistrar: report http=200 resp={"ok":true}
   ```
5. 再看**服务端日志**，出现下面这行就说明整个链路通了：
   ```
   [push] registered token platform=android
   ```

---

## 七、服务端开启告警（推送能发的关键）

App 只是「上报 token」，真正「发通知」是服务端在告警时触发的。服务端需要开启告警：

| 环境变量 | 默认 | 说明 |
|----------|------|------|
| `POLARBEAR_ALERT_ENABLED` | `false` | 必须设 `true` 才开告警推送 |
| `POLARBEAR_ALERT_CPU` | `90` | CPU 阈值 % |
| `POLARBEAR_ALERT_MEM` | `90` | 内存阈值 % |
| `POLARBEAR_ALERT_DISK` | `90` | 磁盘阈值 % |
| `POLARBEAR_ALERT_DURATION` | `10` | 过载持续多少秒才告警 |
| `POLARBEAR_ALERT_OFFLINE_DURATION` | `10` | 掉线多少秒才告警 |
| `POLARBEAR_ALERT_COOLDOWN` | `300` | 同一告警冷却秒数 |
| `POLARBEAR_FCM_CREDENTIALS` | 空 | `service-account.json` 的路径 |

设置完重启 Dashboard，日志出现 `[alert] FCM notifier ready` 即成功。

---

## 八、常见问题排查

| 现象 | 原因 | 处理 |
|------|------|------|
| 编译报「找不到 google-services.json」 | 文件没放对 | 放到 `app/google-services.json` |
| 编译报 package_name 不匹配 | Firebase 注册的包名写错了 | 必须是 `PolarBear.Panel.Mobile` |
| 手机 logcat 没有 `PushRegistrar` 日志 | Firebase 没初始化 | 检查 `app/google-services.json` + `applicationId` |
| `getToken failed` | 手机连不上 Google / 无 Play 服务 | 换有 GMS 的手机、检查网络 |
| `dashboard url not set, skip report` | 没填 Dashboard 地址 | 去设置里填 |
| `report http=404` | 服务端没有 `/api/v1/push/register` 接口 | 升级 Dashboard 到支持推送的版本 |
| `report http=200` 但收不到通知 | 服务端没开告警 / 没配 service-account.json | 检查第七节环境变量 |
| 服务端日志 `no registered tokens` | App 的 token 没报上去 | 按第六节重新验证 |

---

## 九、App 端哪些代码已经写好了（不用你改）

| 文件 | 作用 |
|------|------|
| `PushRegistrar.kt` | 拿 FCM token + 上报到 `/api/v1/push/register` |
| `PolarBearFirebaseMessagingService.kt` | token 轮换重报 + 收到推送弹通知 |
| `MainActivity.kt` | 启动时申请通知权限 + 触发 token 上报 |
| `App.kt` | 创建通知渠道 |
| `AndroidManifest.xml` | 声明 FCM service + 通知权限 |

你只需要做**第三节（申请 Firebase）和第四节（放文件）**，代码基本不用动。
