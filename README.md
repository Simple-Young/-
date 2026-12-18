# 调试助手 (debug_assist)

现场设备调试助手 Android App。用于 zigbee / PLC 中枢网关的现场调试：SSH / Telnet 终端、TFTP / HTTP 文件服务、MQTT、网关信息与数据库查看、设备控制、命令下发、固件与 IPK 升级。

## 功能

| 页面 | 功能 |
|---|---|
| 设备扫描 | /24 局域网端口扫描 + UDP 心跳发现，识别 zigbee / PLC 中枢网关与路由器；内置小米路由器 API 客户端 |
| 网关详情 | 原生网关概览（8080 HTTP API）、子设备列表与控制、空调网关控制、场景、网关日志、数据库查看、子设备配网、固件 / IPK 升级 |
| SSH / Telnet | sshj / commons-net 交互式终端，从扫描结果进入 |
| 文件服务 | 内置 TFTP 服务器（自实现 RFC1350，RRQ / WRQ / 重传 / blksize 协商）+ HTTP 文件服务器（NanoHTTPD），随 App 自启 |
| MQTT 日志 | 连接网关 broker 订阅 / 发布，消息落本地 SQLite，支持按 MAC / Code / messageType 筛选和历史查询 |
| 命令下发 | 本地 / 云端两种通道，自动携带设备身份字段（MAC / model / deviceId 等） |
| 关于 | 版本与构建 Commit；「检查更新」读取版本清单 JSON |

内置服务默认端口：TFTP **1069**¹、HTTP 8080、MQTT 1883。

¹ Android 非 root 无法绑定特权端口（<1024），故 TFTP 默认 1069。

## 构建

要求：JDK 17、Android SDK（platform 35、build-tools 34.0.0）。

```bash
./gradlew assembleDebug                  # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest         # JVM 单元测试
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

网络依赖走阿里云镜像（`settings.gradle.kts`），Gradle 发行包走腾讯镜像（`gradle/wrapper/gradle-wrapper.properties`）；GitHub Actions 上自动直连官方源。

其他检查：

```bash
python3 -m unittest discover -s tools/commitdoc/tests -t .   # 提交记录文档生成器的测试
python3 scripts/ci/smoke.py --serial emulator-5554           # 模拟器冒烟（先启动一台模拟器，只操作模拟器）
```

## 分支与自动化流程

```
debug（日常开发）─推送→ 单元测试 + 构建 → 模拟器冒烟 → 发版 → master（发布线）
```

流程定义在 `.github/workflows/pipeline.yml`，各步骤的脚本在 `scripts/ci/`。

- **debug**：日常开发分支。每次推送都跑完整流水线，当次构建的 debug 包在该次运行的 Artifact（`debug-apk`）里下载。
- **master**：发布线，只在发版时由 `debug` 快进更新（仓库保持线性历史）；直接推送 `master` 只跑测试。
- **发版时机**：推送到 `debug` 的提交里 `versionName` 还没有对应的 `v<版本>` 标签时，测试通过后自动发版。
- **发版做了什么**：`master` 快进到该提交 → 打注解标签 → 用仓库 Secrets 构建并校验签名包 → 创建 GitHub Release（APK、`gateway_local_upgrade_manual.docx/.md`、`latest.json`）→ 增量生成提交记录文档并把该提交同时推到 `master` 和 `debug`。
- **手动触发发版**：`python3 scripts/bump_version.py patch|minor|major`（改版本号、提交并推送 `debug`），或直接修改 `app/build.gradle.kts` 里的版本号后推送 `debug`。
- **手动运行（Actions → pipeline → Run workflow）**：`build-only` 只构建并校验签名包（不改动分支、标签和 Release）；`release` 强制走完整发版。

发版作业可以安全重跑：标签、Release、`master` 和文档只在落后时才会被推进。

### 发布包（release）

签名材料是 4 个仓库 Secret（Settings → Secrets and variables → Actions）：

| Secret | 内容 |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | release 密钥库文件的 base64（`base64 -w0 debug-assist-release.jks`） |
| `RELEASE_KEYSTORE_PASSWORD` | 密钥库口令 |
| `RELEASE_KEY_ALIAS` | 密钥别名 |
| `RELEASE_KEY_PASSWORD` | 密钥口令 |

密钥库与口令不进仓库：本机构建时放在 `~/.config/debug-assist/signing/release-signing.properties`（`storeFile` / `storePassword` / `keyAlias` / `keyPassword`），换机器用环境变量 `DEBUG_ASSIST_SIGNING` 指向该文件；文件不存在时只会产出未签名包。密钥务必另行备份——丢了就无法覆盖升级。发布证书的 SHA-256 指纹写在 `scripts/ci/release.py` 里，流水线会校验签名包确实由它签出。

不必手工粘贴这 4 个值：`GH_TOKEN=<对该仓库有 Secrets 读写权限的 token> python3 scripts/ci/set_secrets.py` 会读取本机的密钥库和属性文件直接写入（需要 `pip install pynacl`；加 `--dry-run` 只检查本地文件）。

release 包与 debug 包签名不同，已装 debug 版的设备需要先卸载再安装。

### App 内「检查更新」

「关于」页的更新服务器地址填 `https://github.com/Simple-Young/-/releases/latest/download/latest.json`，每次发版会自动更新这份清单（`versionName` / `versionCode` / `commit` / `apkUrl` / `sha256` / `notes`）。

### 提交记录文档

`docs/git提交记录文档.md` 在发版时由 `tools/commitdoc/` 增量生成：按 diff 提取每个提交新增 / 删除 / 修改的 Kotlin 函数，再按规则写出概括（KDoc 首句）、输入（参数）、输出（返回类型）和数据库操作（函数体内的 SQLite / SQL 调用）。已入档的小节不会被改写；合并提交和只改这份文档的提交不入档。手动运行：

```bash
python3 -m tools.commitdoc.update            # 补上尚未入档的提交
python3 -m tools.commitdoc.update --check    # 只检查是否落后（落后时退出码为 1）
python3 -m tools.commitdoc.update --dry-run  # 预览将要追加的内容
```

## 验证方式（开发机 ↔ 手机同一局域网）

```bash
# HTTP: App 启动后
curl http://<手机IP>:8080/

# TFTP: App 启动后（tftp 客户端或 raw UDP）
tftp <手机IP> 1069

# SSH/Telnet: 手机连本机 sshd / telnetd 或真实网关
```

## 关键实现注意点

- **sshj + Android**：连接前必须 `Security.removeProvider("BC")` + 替换为完整 BouncyCastleProvider，否则握手随机失败；ed25519 需要 `net.i2p.crypto:eddsa`。
- **slf4j 唯一绑定**：依赖树里只能有 `slf4j-android` 一个绑定。
- **终端读取**：按 chunk 读而非按行（设备可能不发换行）；ANSI 转义用正则剥离，不做 VT100 模拟。
- **内置服务**：TFTP / HTTP 在 `Application` 启动时随进程拉起；`DebugServerService`（dataSync 类型）只负责常驻通知，系统拒绝启动它时（如锁屏状态下被拉起）只记日志，不让 App 崩溃。
- **HTTP 文件服务**：响应带固定 `Content-Length`（网关等嵌入式 curl 不支持 chunked）；根目录判断按路径段比较，防止越权访问同级目录。
