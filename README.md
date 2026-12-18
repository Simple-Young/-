# 调试助手 (debug_assist)

现场设备调试助手 Android App。用于网关设备的现场调试：SSH/Telnet 终端、TFTP/HTTP 文件服务、MQTT 客户端与内置 broker。

## 功能

| 页面 | 功能 | 端口默认值 |
|---|---|---|
| SSH | sshj 客户端，交互式终端，密码认证 | 22 |
| Telnet | commons-net 客户端，选项协商 | 23 |
| 文件服务 | TFTP 服务器（自实现 RFC1350，RRQ/WRQ/重传）+ HTTP 文件服务器（NanoHTTPD） | TFTP **1069**¹ / HTTP 8080 |
| MQTT 客户端 | Paho 异步客户端，订阅/发布，自动重连 | 1883 |
| MQTT 服务端 | 嵌入式 Moquette broker（纯内存），允许匿名 | 1883 |

¹ Android 非 root 无法绑定特权端口（<1024），故 TFTP 默认 1069。

## 构建

要求：JDK 17+、Android SDK（platform 34）。

```bash
./gradlew assembleDebug
# 产物: app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

网络依赖走阿里云镜像（`settings.gradle.kts`），Gradle 发行包走腾讯镜像（`gradle/wrapper/gradle-wrapper.properties`）。

### 发布包（release）

`master` 为发布线，`debug` 分支存放 debug 包。发布包用独立密钥签名，密钥库与口令放在仓库外（`~/.config/debug-assist/signing/`，务必另行备份；换机器时用环境变量 `DEBUG_ASSIST_SIGNING` 指向属性文件），缺少该文件时只会产出未签名包。

```bash
./gradlew assembleRelease
# 产物: app/build/outputs/apk/release/app-release.apk（关于页显示的 Commit 即构建时的 HEAD）
```

release 包与 debug 包签名不同，已装 debug 版的设备需要先卸载再安装。

## 验证方式（开发机 ↔ 手机同一局域网）

```bash
# HTTP: 手机启动文件服务后
curl http://<手机IP>:8080/

# TFTP: 手机启动 TFTP 后（tftp 客户端或 raw UDP）
tftp <手机IP> 1069

# MQTT broker: 手机 MQTT 服务端页启动后
mosquitto_sub -h <手机IP> -t 'test/#' &
mosquitto_pub -h <手机IP> -t test/x -m hello

# SSH/Telnet: 手机连本机 sshd / telnetd 或真实网关
```

## 关键实现注意点

- **sshj + Android**：连接前必须 `Security.removeProvider("BC")` + 替换为完整 BouncyCastleProvider，否则握手随机失败；ed25519 需要 `net.i2p.crypto:eddsa`。
- **Moquette 必须 0.15**：0.17 存在会话卡在 CONNECTING、SUBSCRIBE 被静默丢弃的回归；0.15 不设置 `moquette.path` 时完全内存运行（Android 要求）。
- **slf4j 唯一绑定**：Moquette 会传递引入 `slf4j-reload4j`，已在 `app/build.gradle.kts` exclude；树里只能有 `slf4j-android` 一个绑定。
- **终端读取**：按 chunk 读而非按行（设备可能不发换行）；ANSI 转义用正则剥离，不做 VT100 模拟。
- **前台服务**：TFTP/HTTP/broker 由 `DebugServerService`（dataSync 类型）承载；SSH/Telnet/MQTT 客户端随进程存活。
