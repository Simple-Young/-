# 调试助手（debug_assist）Git 提交记录文档

| 项目 | 内容 |
|---|---|
| 仓库 | debug_assist（现场设备调试助手 Android App，Kotlin） |
| 提交范围 | `d5c7e03` → `99abb74`，共 **171** 个提交（2026-12-11 → 2026-12-18） |
| 生成时间 | 2026-12-18 10:00 |
| 作者 | AtlanTZ-Debian13、atlantz |

## 文档说明

每个提交按以下结构记录：

1. **提交更改描述**：本次提交改了什么、为什么、对使用者可见的效果；
2. **更改文件** / **更改函数**：涉及的新增 / 删除 / 修改的 Kotlin 函数清单（由脚本按 diff 逐行归属提取，与提交内容一一对应）；
3. **函数概括**：每个函数的简要概括，包括**输入**（参数与数据来源）、**输出**（返回值或副作用）以及**数据库操作**（App 本地 SQLite、网关侧数据库文件的建表 / 插入 / 查询 / 删除等；无则记 `—`）。

约定：

- 提交按时间顺序编号，按日期分章；
- Kotlin 源码路径省略公共前缀 `app/src/main/java/com/atlantz/debugassist/`，其余文件（构建脚本、Manifest、资源等）为相对仓库根的路径；
- 「位置」列的行号为该提交之后文件中的起始行（删除的函数为父提交中的行号）；
- Compose 函数的「输出」按副作用描述（渲染内容、回调、状态更新、网络 / MQTT / SSH / Telnet 请求）；
- 「其他变更说明」记录类型（class / object / data class）、属性 / 常量、import 等非函数行以及非 Kotlin 文件的改动。
- 自第 156 个提交起，「提交更改描述」与「函数概括」由脚本 `tools/commitdoc/` 按规则自动生成（概括取 KDoc 首句，输入 / 输出取自函数签名，数据库操作按函数体内的 SQLite / SQL 调用识别），未经人工或大模型润色。

## 统计

| 日期 | 提交数 | 变更文件数 | +新增行 | −删除行 | 新增函数 | 删除函数 | 修改函数 |
|---|---|---|---|---|---|---|---|
| 2026-12-11 | 21 | 96 | 7466 | 238 | 268 | 0 | 50 |
| 2026-12-12 | 61 | 110 | 3718 | 1067 | 60 | 5 | 127 |
| 2026-12-13 | 11 | 18 | 439 | 85 | 17 | 3 | 22 |
| 2026-12-14 | 46 | 101 | 3029 | 3369 | 51 | 74 | 102 |
| 2026-12-15 | 3 | 9 | 592 | 24 | 18 | 0 | 6 |
| 2026-12-16 | 13 | 19 | 562 | 175 | 6 | 0 | 25 |
| 2026-12-18 | 16 | 45 | 3590 | 276 | 67 | 0 | 10 |
| **合计** | **171** | **398** | **19396** | **5234** | **487** | **82** | **342** |

## 目录

- **一、2026-12-11（21 个提交）**

  - [1. `d5c7e03` feat: 现场设备调试助手首个里程碑](#commit-001)
  - [2. `e066672` feat: 日志双模式（rex 运行日志/启动日志）+ exec-stdin 文件传输](#commit-002)
  - [3. `425cc25` feat: Web Tab 重构为原生网关概览页（HTTP API 直连）](#commit-003)
  - [4. `e280e65` feat: 概览页新增子设备日志卡（POST /api/v1/log/list）](#commit-004)
  - [5. `9a5e5c6` fix: 子设备在线状态判断反转（与网关管理页 JS 语义对齐）](#commit-005)
  - [6. `0ca96a9` feat: 网关数据库查看功能（/root 下 SQLite）](#commit-006)
  - [7. `159bde4` feat: 子设备配网功能（HTTP 8080 + MQTT 双通道）](#commit-007)
  - [8. `6a9cb87` feat: 子设备卡片化详情 + 数据库元数据补充；配网移除 MQTT 通道](#commit-008)
  - [9. `d1edbc8` fix: 设备卡片显示格式对齐（厂商 REXENSE / 添加时间格式化）](#commit-009)
  - [10. `f1f0bf9` feat: 设备卡片元数据升级——厂商/版本号/DateCode 来自 database_rexsdk](#commit-010)
  - [11. `6e668e5` feat: 插件卡显示 MQTT 连接信息（gateway.db PluginConfInfo）](#commit-011)
  - [12. `706bbcc` feat: 一键重定向网关 MQTT 到 App 内嵌 broker（DNS 劫持方案）+ 恢复](#commit-012)
  - [13. `1debb43` feat: MQTT 组网——本地 broker 下发组网命令 + 组网成功设备上报展示](#commit-013)
  - [14. `471df13` feat: 子设备两列卡片布局 + 删除设备功能](#commit-014)
  - [15. `c40dc19` fix: MQTT 组网命令 join_second 改为字符串类型](#commit-015)
  - [16. `75ad940` feat: 终端改为手动连接 + 新增网关重启命令按钮](#commit-016)
  - [17. `698d3a3` feat: PLC 网关日志/数据库路径支持（jinyun 目录）+ 独立 telnet 流式日志](#commit-017)
  - [18. `5425ce2` fix: telnet 会话使用后发送 exit 正常登出，防止设备端会话残留堆积](#commit-018)
  - [19. `b52165d` fix: PLC 详情页等待 telnet 登录完成后再执行命令](#commit-019)
  - [20. `00e0cfd` feat: PLC 网关文件下载改用 TFTP 推送方案](#commit-020)
  - [21. `0e9114a` feat: 网关信息显示页面（zigbee + PLC）+ PLC 版本号/MQTT 信息读取](#commit-021)

- **二、2026-12-12（61 个提交）**

  - [22. `2f79b95` fix: 网关信息 Tab 加载前自动连接 SSH](#commit-022)
  - [23. `ff29c45` fix: PLC 网关信息 TFTP 下载加重试（手机 Wi-Fi UDP 入站偶发丢包）](#commit-023)
  - [24. `f81ce26` fix: PLC TFTP 下载改用系统分配临时端口，消除端口冲突](#commit-024)
  - [25. `4c7ea90` fix: 批量会话收集与临时端口（PLC 网关信息单会话批量加载）](#commit-025)
  - [26. `72c1c19` feat: PLC 网关信息 Tab 进入时自动连接终端并加载](#commit-026)
  - [27. `7081ad0` feat: PLC 网关信息单会话批量拉取（登录一次 + TFTP 推送全部文件）](#commit-027)
  - [28. `ac76d1c` feat: TFTP 支持 RFC2348 blksize 协商，PLC 传输用 -b 4096 提速](#commit-028)
  - [29. `1f60d92` refactor: PLC 信息拉取合并为 2 个文件，数据库 Tab 复用已拉快照](#commit-029)
  - [30. `fc3346c` feat: PLC 配网重写为 MQTT 下发（重定向到 App broker + zhiju 前缀 topic）](#commit-030)
  - [31. `17473d7` feat: 侧边栏网关会话管理 + MQTT 服务端集中劫持管理](#commit-031)
  - [32. `a9bce6a` feat: 网关信息保持连接期间只拉取一次，后续复用缓存](#commit-032)
  - [33. `480da0f` fix: 网关信息缓存提升到全局注册表，跨页面切换不再重新拉取](#commit-033)
  - [34. `b8cf916` feat: 网关连接 Tab 改为设备扫描，点击设备自动连接进侧边栏](#commit-034)
  - [35. `bf48838` feat: 侧边栏网关卡片显示 clientId](#commit-035)
  - [36. `587b562` fix: 详情页点底部/侧边栏「设备扫描」直接弹回扫描页](#commit-036)
  - [37. `c687d5e` feat: 设备扫描页显示设备 MAC 地址](#commit-037)
  - [38. `92769d0` chore: 验证权限方案不可行，恢复 targetSdk 34](#commit-038)
  - [39. `3a59ba8` fix: PLC 已登录会话不再重复发送账号密码等命令](#commit-039)
  - [40. `1caf173` fix: zigbee 网关侧边栏显示 clientId（wifi MAC）](#commit-040)
  - [41. `ba2522b` feat: MQTT 服务端页新增路由器级劫持方案](#commit-041)
  - [42. `76cb598` feat: 设备扫描页识别路由器](#commit-042)
  - [43. `28c3918` feat: MQTT 客户端页显示可连接 broker 列表](#commit-043)
  - [44. `a93b548` feat: MQTT 客户端页订阅/发布 topic 改为下拉选择](#commit-044)
  - [45. `d1f4db8` feat: MQTT 客户端页发布区增加命令模板（配网命令）](#commit-045)
  - [46. `553d2f7` fix: 设备扫描 popBackStack 补 saveState，修复 MQTT 页切走后内容清空](#commit-046)
  - [47. `670cdf7` fix: PLC 劫持备份改为仅首次执行，避免覆盖云端备份](#commit-047)
  - [48. `bbd89a2` feat: 底部 Tab 改为「命令下发」，网页版控制命令转本地 MQTT](#commit-048)
  - [49. `2bdaf83` feat: MQTT 客户端页精简为连接+订阅；命令下发页增加云端通道](#commit-049)
  - [50. `991951a` fix: 命令下发通道智能默认 + 本地通道未劫持时明确拒绝](#commit-050)
  - [51. `f210f05` feat: 删除 MQTT 服务端依赖，命令下发改经 MQTT 客户端直连网关 broker 或云端](#commit-051)
  - [52. `a49cf6a` fix: child_list 命令补 data[0].value 字段](#commit-052)
  - [53. `67476c8` fix: child_list 按用户确认模板生成（deviceId/model/parentDeviceId 留空，无 value）](#commit-053)
  - [54. `5186a6c` feat: 命令下发页按网页版重构为四下拉选择](#commit-054)
  - [55. `682324e` feat: 命令下发页去掉环境下拉；直连通道统一连 zigbee 中枢网关 broker](#commit-055)
  - [56. `1a974e7` feat: 命令下发页网关类型收敛为三种 + MAC 下拉选择](#commit-056)
  - [57. `350fa25` fix: 网关类型清单按下发通道分支——云端保持网页版全量，仅直连通道收敛为三种](#commit-057)
  - [58. `1fa1148` fix: 配网/查询设备列表锁定为网关级命令](#commit-058)
  - [59. `94d6382` fix: 网关级命令仍显示 MAC 下拉（上一次改动误将其一并隐藏）](#commit-059)
  - [60. `7206e74` feat: 直连下发增加 Model 号字段（随网关类型自动填充只读）](#commit-060)
  - [61. `a03c2c9` feat: MQTT 客户端页消息增加 MAC / Code 筛选](#commit-061)
  - [62. `636d565` fix: child_list 生成带网关 model/deviceId（不再留空）](#commit-062)
  - [63. `7c87663` feat: 详情页网关/子设备卡片增加固件升级入口（OTA 弹窗）](#commit-063)
  - [64. `3b6ac3d` fix: OTA 命令 topic 改为 {prefix}/{model}/{deviceId}/ota/ack（不走 command/down）](#commit-064)
  - [65. `a2313a7` revert: OTA 仍走 command/down（与前一条修正相反，以实测为准）](#commit-065)
  - [66. `be5199c` fix: 直连通道 MAC 下拉按网关类型过滤，保证 topic model 与 MAC 匹配](#commit-066)
  - [67. `54e8341` fix: 直连通道对 zigbee 中枢网关自身命令强制提示走云端](#commit-067)
  - [68. `534bc34` fix: zigbee 中枢网关直连 topic/payload model 用 R101Gateway](#commit-068)
  - [69. `9c8f560` Revert "fix: zigbee 中枢网关直连 topic/payload model 用 R101Gateway"](#commit-069)
  - [70. `da83929` fix: 详情页升级弹窗 zigbee gatewayModel 改用 MQTT 层 model（rg002）](#commit-070)
  - [71. `551e5ad` fix: 补 WebTab models 收集（上一提交遗漏导致编译失败）](#commit-071)
  - [72. `5417310` fix: 文件下载改固定长度响应（Content-Length），兼容嵌入式 curl](#commit-072)
  - [73. `6ebd17a` feat: 文件服务 HTTP 自动恢复（记住上次开关状态，App 重启后自动拉起）](#commit-073)
  - [74. `889c957` fix: GENERIC 设备详情页增加网关信息 Tab](#commit-074)
  - [75. `cb47cb6` feat: GENERIC 设备识别不准时自动升级 Tab 集](#commit-075)
  - [76. `05521bd` fix: IPK 安装改为推送到 /root 目录再 opkg install](#commit-076)
  - [77. `32e7cfd` feat: 识别到 OpenWrt 的设备显示 IPK 管理相关功能](#commit-077)
  - [78. `2ebe5fa` fix: IPK 安装改走 TFTP 传输（exec stdin 推大文件损坏导致 opkg 段错误）](#commit-078)
  - [79. `64c49a5` feat: IPK 安装改用 SCP 传输（网关 dropbear 自带 scp，二进制安全）](#commit-079)
  - [80. `bb2393c` feat: PLC 中枢网关本地升级功能（ota/gateway.img + update.md5 机制）](#commit-080)
  - [81. `ce55ff0` feat: PLC 网关信息卡增加固件升级按钮（MQTT 直连 OTA 弹窗）](#commit-081)
  - [82. `d17cc26` fix: zigbee MQTT 连接信息独立卡片 + 数据库空表状态提示](#commit-082)

- **三、2026-12-13（11 个提交）**

  - [83. `38e0b2d` fix: 切换 Wi-Fi/网络后自动刷新本机 IP](#commit-083)
  - [84. `adb070b` feat: 日志/数据库下载保存到 Download/DebugAssist 文件夹](#commit-084)
  - [85. `49845ce` fix: 终端日志保存也落到 Download/DebugAssist](#commit-085)
  - [86. `a297f98` feat: 数据库点击优先用本地缓存（不重复下载/不堆积副本）+ 每库「重新下载」按钮](#commit-086)
  - [87. `92b9abc` fix: Download 副本去重按文件名匹配删除（MIUI relative_path 带尾斜杠导致旧条目查不到）](#commit-087)
  - [88. `ec419b4` feat: PLC 网关信息加载失败自动重试一次](#commit-088)
  - [89. `ceb64eb` fix: 路由器查询移入 IO 线程修复主线程网络崩溃](#commit-089)
  - [90. `f4fbf20` feat: 小米路由器 API 客户端（实测协议）接入设备扫描](#commit-090)
  - [91. `9645619` debug: MiWifiClient 加登录/设备列表日志定位 enrich 未触发问题](#commit-091)
  - [92. `ba4320d` feat: 扫描页点击路由器卡片弹出设备列表（小米路由器 API + 密码提示输入）](#commit-092)
  - [93. `f1f271d` fix: 路由器请求 header 在写 body 前设置（修复请求提交后设头异常）；移除调试日志](#commit-093)

- **四、2026-12-14（46 个提交）**

  - [94. `7fb5e6d` feat: v0.2.0 路由器设备列表页 + hub MQTT 常驻连接 + PLC 升级补 clientId](#commit-094)
  - [95. `f5c771c` fix: zigbee 网关识别不依赖 8080 端口（SSH+MQTT 即判定）](#commit-095)
  - [96. `1b4ddf5` feat: IPK 传输/安装拆分为两步 + SCP 看门狗超时 + 安装后删除远端 ipk](#commit-096)
  - [97. `d318c80` fix: SCP 传完后关闭 stdin 发 EOF，远端 scp 退出不再卡死在传输中 100%](#commit-097)
  - [98. `39bb1e6` feat: IPK 包列表只显示 zigbee_bridge 业务包](#commit-098)
  - [99. `64c14bf` fix: 概览页「刷新」强制重新拉取（原来命中缓存版本号不变）+ 版本同步注册表](#commit-099)
  - [100. `befb19f` feat: PLC 网关信息延时分步拉取——文本先拉，数据库点击时才拉，子设备列表随数据库更新](#commit-100)
  - [101. `81c50ba` fix: 日志页按钮与日志文件卡片改 FlowRow 自动换行（小屏适配）](#commit-101)
  - [102. `0571be6` fix: 全局小屏适配——易溢出的按钮/筛选行改 FlowRow 自动换行](#commit-102)
  - [103. `e82afb0` feat: 扫描网段可手动输入（模拟器 NAT/多网卡场景）+ 模拟器启动脚本](#commit-103)
  - [104. `9eff4e2` revert: 去掉扫描页手动网段输入框（恢复按本机 IP 自动推导）](#commit-104)
  - [105. `5c125ef` refactor: zigbee 网关去掉独立「配网」「MQTT」Tab，配网与 MQTT 劫持移入网关信息页](#commit-105)
  - [106. `d85c557` refactor: 彻底删除 MQTT 重定向/内嵌 broker 功能；8080 HTTP 配网移到网关固件升级旁](#commit-106)
  - [107. `6129e45` feat: 日志页新增「全部下载」并去掉终端输出区；8080 HTTP 配网加确认弹窗与状态显示](#commit-107)
  - [108. `5ec6db1` feat: 移除「文件服务」Tab 改为内置自启（TFTP/HTTP 随 App 启动）；扫描页顶部显示已连接网关列表](#commit-108)
  - [109. `34eaf43` fix: 已连接网关栏移到底部常驻（所有页面可见），扫描页恢复原布局](#commit-109)
  - [110. `29e2d7e` feat: 已连接网关作为动态 Tab 显示在底部导航栏（点击进详情页）](#commit-110)
  - [111. `332c601` feat: 新增「已连接网关」底部 Tab（设备扫描与 MQTT 客户端之间），页面展示已连接网关，点击进详情页；详情页内再点同网关刷新重进](#commit-111)
  - [112. `1add0a4` fix: 详情页点底部「已连接网关」Tab 直接弹栈返回该页（栈中无该页则正常导航）](#commit-112)
  - [113. `53427fa` feat: 「已连接网关」列表回归侧边栏（Tab 移除），侧边栏/顶栏去掉「调试助手」标题，新增「关于」Tab（版本号+检查更新下载 APK）](#commit-113)
  - [114. `954cd8a` fix: 恢复底部「已连接网关」Tab（设备扫描与 MQTT 客户端之间），保留关于 Tab](#commit-114)
  - [115. `a91d0a1` feat: 底部「已连接网关」Tab 直接渲染当前网关详情页（不显示列表）；侧边栏只保留已连接网关列表，点击切换 Tab 详情](#commit-115)
  - [116. `df409a5` feat: 扫描页只显示路由器/zigbee/PLC 网关（MAC 前缀 C49894/4C5A00/1020BA 为主，端口指纹兜底），其余设备隐藏](#commit-116)
  - [117. `2d24322` feat: 详情页顶部显示网关类型标识（zigbee中枢网关/plc中枢网关）+ IP](#commit-117)
  - [118. `d6bfba9` feat: 设备列表独立 Tab（第二位）；网关信息移到第一位；Tab 标签缩短 + ScrollableTabRow 修复小屏两行折叠](#commit-118)
  - [119. `44c7594` feat: 设备卡片新增「控制」——扒自网关 8080 管理页：物模型读取(tsl/get)+属性读取(attribute/get)+属性下发(attribute/set 扁平格式实测)](#commit-119)
  - [120. `bad8ad4` feat: 控制弹窗只显示网页端可操作属性（开/关、暂停、亮度、色温、上电勿扰），点击选项即下发](#commit-120)
  - [121. `a437b60` fix: 属性下发载荷改为 {deviceName, items:{属性:值}}（反汇编 zigbee_bridge 确认），真机实测开关控制 0↔1 成功](#commit-121)
  - [122. `f0c2714` feat: 设备列表卡片升级——品类标签(productName/型号)+在线徽章+圆角卡片+元信息行，PLC 卡片同风格](#commit-122)
  - [123. `a3f496a` feat: 16路空调网关专用控制界面——通道选择(1-16)+开关/模式/风速/室内温度/目标温度步进，点击即下发](#commit-123)
  - [124. `0784008` feat: 空调控制读取通道图（channel_map 上报写日志，SSH 取最新 09010 记录解析），只显示有空调的通道并显示台数](#commit-124)
  - [125. `e150661` fix: 空调活跃通道以属性值推导（与网页端一致：通道 6-16 无值显示无），通道图日志仅兜底](#commit-125)
  - [126. `7dc4d16` fix: 空调控制下发时弹窗内容不再收起成加载圈（保持不动+顶部细进度条），仅首次加载显示加载圈](#commit-126)
  - [127. `da5e870` fix: 控制弹窗进度条与状态行改为固定高度占位，消除内容高度变化引起的弹窗重播动画](#commit-127)
  - [128. `9a0f03b` fix: 设备列表卡片与背景拉开对比——在线卡片用完整 surfaceVariant 深色，离线淡化+描边；PLC 卡片同色](#commit-128)
  - [129. `a8b2813` feat: zigbee 网关 MQTT 自动订阅 #；MQTT 客户端页改为「MQTT 日志」页——订阅消息流，按 topic MAC / payload code 筛选](#commit-129)
  - [130. `8faaa8a` chore: PLC 网关信息不再采集/展示 Wi-Fi(ssid) 与网卡(ifconfig) 信息，TFTP 载荷精简](#commit-130)
  - [131. `154aab2` fix: PLC 端口解析兼容数字（mqtt.info port 不带引号）；PLC 加载中显示 TFTP 接收进度（阶段+已接收KB）](#commit-131)
  - [132. `7a4741e` ui: PLC 加载进度显示在网关信息页（进度条+阶段文字）](#commit-132)
  - [133. `2ab3667` fix: PLC 网关信息加载复用详情页已登录的 telnet 会话（不再 oneShotBatch 二次连接互踢），会话未就绪才回退一次性连接](#commit-133)
  - [134. `ff9b6ef` feat: 关于页显示构建 Commit（GIT_HASH 注入 BuildConfig）；检查更新支持按 commit 比对](#commit-134)
  - [135. `c67ddef` feat: 直连通道下发 zigbee 网关自身命令时自动改走云端（不再拦截提示）](#commit-135)
  - [136. `6fd68f6` fix: 直连通道一律走中枢网关本地 broker MQTT（含 zigbee 网关自身命令），不转云端](#commit-136)
  - [137. `f246620` fix: MQTT 日志 payload 不再截断 400 字符——默认 4 行折叠，点击卡片展开全文](#commit-137)
  - [138. `34b9287` feat: MQTT 日志新增按 messageType 筛选（与 MAC/code 筛选并列，可组合）](#commit-138)
  - [139. `972988e` fix: PLC 信息加载加诊断（手机IP/TFTP端口/会话通道/收到文件）+12秒无文件自动补发+30秒超时](#commit-139)

- **五、2026-12-15（3 个提交）**

  - [140. `8d376f0` feat: MQTT 消息本地 SQLite 落库 + 历史查询页（topic/payload 模糊过滤、分页加载、清空库）；接收节流 1s 批量刷入内存防消息风暴闪退](#commit-140)
  - [141. `8b91455` feat: zigbee 详情页新增「场景」Tab——本地场景(8080 API)+云端徽章(按 /usr/scene 与 cloud 目录判定)+双控绑定(gateway.db BindInfo)](#commit-141)
  - [142. `1ada101` feat: 场景卡片点击展开触发条件/执行条件/执行动作明细，去掉本地/云端/类型徽章](#commit-142)

- **六、2026-12-16（13 个提交）**

  - [143. `3ed7d8c` feat: 命令下发页空调网关子设备支持多选（从中枢设备列表拉取，直连/云端均逐台下发）](#commit-143)
  - [144. `4ddfd1c` feat: 空调控制通道多选——选中多台空调一次性批量下发（电源/模式/风速/温度均生效）](#commit-144)
  - [145. `b9182f0` feat: 空调控制加「多选」模式按钮——默认单选，开启多选后可勾选多台批量下发](#commit-145)
  - [146. `4f1ab28` feat: zigbee 设备卡片新增「点名」按钮（POST /api/v1/device/identify，设备闪烁定位）](#commit-146)
  - [147. `b6044df` fix: 点名改为 toggle 切换设备开关状态（读 power 取反下发），设备真实动作可定位](#commit-147)
  - [148. `222ed28` fix: 点名先拉物模型预热 + 兼容布尔开关值（true/false），修复需先手动控制一次才生效的问题](#commit-148)
  - [149. `a1c1a1e` feat: 传感器类设备（水浸/门窗/烟雾/红外等）不显示点名按钮](#commit-149)
  - [150. `76f54b4` feat: 命令下发·场景删除——直连通道选中枢后场景 ID 改为下拉从网关获取，显示场景名称](#commit-150)
  - [151. `f8131c1` feat: 命令下发所有命令统一携带 deviceId/model/parentDeviceId 身份字段（分支清空后自动补齐）](#commit-151)
  - [152. `2c14991` feat: 网关详情页头部优化——左侧类型标签，右侧连接状态+IP 两行，状态栏只留 model/OTA/端口](#commit-152)
  - [153. `d8520a7` feat: 网关详情页头部移入顶栏（与三条杠同行）：左侧类型，右侧状态/IP/MAC](#commit-153)
  - [154. `75eefc7` fix: 详情头部真正移入顶栏——覆盖「已连接网关」Tab 入口，删除详情页残留头部行](#commit-154)
  - [155. `b92e145` fix: 详情顶栏 MAC 显示为 clientId 形式（无冒号大写），去掉 MAC 前缀](#commit-155)

- **七、2026-12-18（16 个提交）**

  - [156. `e8881d2` chore: 发布 v0.2.1——版本升至 0.2.1（versionCode 3），release 包改用独立签名（密钥在仓库外），debug 包移至 debug 分支](#commit-156)
  - [157. `65ee353` fix: HTTP 文件服务的根目录判断改为按路径段比较——此前同级目录（root 与 root2）会被误判为根目录之内，可被越权读取](#commit-157)
  - [158. `f427d10` test: 新增 JVM 单元测试 43 例——TFTP 回环收发（RRQ/WRQ/多块/blksize 协商/非法请求）、网关心跳解析、局域网扫描、路由器设备列表、ANSI 剥离、场景明细](#commit-158)
  - [159. `781906d` chore: 忽略 Python 字节码缓存与 Kotlin 会话目录（__pycache__/、*.pyc、.kotlin/）](#commit-159)
  - [160. `a9b59c9` feat: 提交记录文档生成器 tools/commitdoc——按规则增量更新《Git 提交记录文档》，不依赖大模型](#commit-160)
  - [161. `0b0edee` ci: 新增 GitHub Actions 流水线——推送后单元测试 + 构建 → 模拟器冒烟 → 自动发版（快进 master、打标签、建 Release、更新提交记录文档）](#commit-161)
  - [162. `95802cc` feat: 新增 scripts/bump_version.py——patch|minor|major 抬版本号并推送 debug，一步触发发版流程](#commit-162)
  - [163. `87c26ae` docs: README 改写分支与自动化流程说明（debug / master、发版时机、Secrets、检查更新、提交记录文档），修正过时的功能表（已删除的内嵌 broker、手动文件服务页）](#commit-163)
  - [164. `4d93095` feat: 新增 scripts/ci/set_secrets.py——把本机的发布密钥库和口令直接写入 GitHub 仓库 Secrets（免去手工粘贴），README 补充用法](#commit-164)
  - [165. `cf54096` fix(ci): 模拟器 Action 改为 reactivecircus/android-emulator-runner@v2——该 Action 没有大版本 v3，冒烟作业在 Set up job 即失败](#commit-165)
  - [166. `fb97881` feat: 网关信息页改为下拉刷新，去掉「刷新」按钮——zigbee（WebTab）与 PLC（PlcInfoTab）两处；PLC 页同时去掉顶部线性进度条，相关提示文案改为「下拉刷新」](#commit-166)
  - [167. `7967837` fix: 提示文案与升级手册同步下拉刷新——不再指向已删除的「刷新」按钮；手册里的 Tab 名由「网关概览」更正为「网关信息」（.md 与 .docx 同步）](#commit-167)
  - [168. `66ef71a` chore: 发布 v0.2.2——版本升至 0.2.2（versionCode 4）](#commit-168)
  - [169. `6a95ec5` fix(ci): set_secrets.py 写入 Secret 报 422（公钥不是最新版本）时重新取公钥并退避重试](#commit-169)
  - [170. `d3609de` ci: 发版增加 check-keystore（Secrets 解出的密钥库先核对证书指纹）；verify 失败时打印实际签名者](#commit-170)
  - [171. `99abb74` fix(ci): release.py verify 兼容新版 apksigner 的输出格式（runner 上按签名方案分列「V2 Signer: …」，旧脚本只认「Signer #1 …」而误报非发布证书）；--build-tools 指定后只用该目录](#commit-171)

## 一、2026-12-11（21 个提交）

<a id="commit-001"></a>

### 1. `d5c7e03` feat: 现场设备调试助手首个里程碑

**时间**：2026-12-11 13:39:33 +0800　**作者**：atlantz　**变更规模**：51 个文件，+4804 / −0 行

#### 1.1 提交更改描述

本项目首个里程碑（根提交，51 个文件、约 4800 行新增代码），一次性搭出「现场设备调试助手」App 的完整首版：应用骨架（`DebugAssistApp`/`MainActivity`、Compose 导航 `AppScaffold`/`AppNavHost` 与主题）加 `SettingsRepository`（DataStore 持久化 SSH/Telnet/MQTT 连接历史、按设备 IP 保存登录凭据以及 TFTP/HTTP/broker 的端口与根目录设置）。网络层新增 SSH（sshj，连接前替换完整 BouncyCastle 提供者）与 Telnet（commons-net，选项协商）两个交互终端会话管理器，自实现 RFC1350 的 TFTP 服务器（默认端口 1069，含 RRQ/WRQ 与超时重传）、基于 NanoHTTPD 的 HTTP 文件服务器（默认 8080，目录浏览并防目录穿越）、Paho 异步 MQTT 客户端封装，以及嵌入式 Moquette 0.15 纯内存 broker（默认 1883、允许匿名、带拦截器记录连接与报文）；另提供 /24 局域网端口扫描（按端口指纹识别 zigbee/plc 网关类型）与 UDP 18899 rexense 心跳广播发现（解析 MQTT/HTTP 端口、OTA 版本）。TFTP/HTTP/broker 由 `DebugServerService` 前台服务承载，通知渠道在 Application 创建时注册。UI 侧提供网关扫描页、网关详情工具页（终端、IPK 管理（SFTP 上传 + opkg 安装/卸载）、实时日志（可选来源并可保存到本机）、Web(8080)、MQTT 共五个标签），以及 SSH、Telnet、MQTT 客户端、文件服务、broker 各独立页面；构建侧一并提交 Gradle Kotlin DSL、version catalog、wrapper、阿里云/腾讯镜像配置、Manifest 与图标资源。用户安装后即可在局域网内扫描并发现网关、保存凭据一键连接终端、启动本机文件与 MQTT 服务辅助网关调试。

#### 1.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `.gitignore` | 6 | 0 |
| 新增 | `README.md` | 51 | 0 |
| 新增 | `app/build.gradle.kts` | 114 | 0 |
| 新增 | `app/proguard-rules.pro` | 31 | 0 |
| 新增 | `app/src/main/AndroidManifest.xml` | 35 | 0 |
| 新增 | `DebugAssistApp.kt` | 42 | 0 |
| 新增 | `MainActivity.kt` | 37 | 0 |
| 新增 | `data/SettingsRepository.kt` | 161 | 0 |
| 新增 | `net/broker/BrokerManager.kt` | 147 | 0 |
| 新增 | `net/http/FileServerHttpd.kt` | 104 | 0 |
| 新增 | `net/mqtt/MqttClientWrapper.kt` | 190 | 0 |
| 新增 | `net/scan/GatewayDiscovery.kt` | 141 | 0 |
| 新增 | `net/scan/LanScanner.kt` | 135 | 0 |
| 新增 | `net/ssh/SshSessionManager.kt` | 222 | 0 |
| 新增 | `net/telnet/TelnetSessionManager.kt` | 159 | 0 |
| 新增 | `net/tftp/SimpleTftpServer.kt` | 270 | 0 |
| 新增 | `service/DebugServerService.kt` | 87 | 0 |
| 新增 | `ui/broker/BrokerScreen.kt` | 130 | 0 |
| 新增 | `ui/broker/BrokerViewModel.kt` | 45 | 0 |
| 新增 | `ui/components/TerminalView.kt` | 127 | 0 |
| 新增 | `ui/files/FilesScreen.kt` | 160 | 0 |
| 新增 | `ui/files/FilesViewModel.kt` | 115 | 0 |
| 新增 | `ui/gateway/GatewayDetailScreen.kt` | 402 | 0 |
| 新增 | `ui/gateway/GatewayDetailViewModel.kt` | 248 | 0 |
| 新增 | `ui/gateway/GatewayScreen.kt` | 129 | 0 |
| 新增 | `ui/gateway/GatewayViewModel.kt` | 49 | 0 |
| 新增 | `ui/mqtt/MqttClientScreen.kt` | 245 | 0 |
| 新增 | `ui/mqtt/MqttClientViewModel.kt` | 57 | 0 |
| 新增 | `ui/navigation/AppNavHost.kt` | 132 | 0 |
| 新增 | `ui/ssh/SshScreen.kt` | 167 | 0 |
| 新增 | `ui/ssh/SshViewModel.kt` | 61 | 0 |
| 新增 | `ui/telnet/TelnetScreen.kt` | 130 | 0 |
| 新增 | `ui/telnet/TelnetViewModel.kt` | 74 | 0 |
| 新增 | `ui/theme/Theme.kt` | 39 | 0 |
| 新增 | `util/AnsiStripper.kt` | 25 | 0 |
| 新增 | `util/NetUtil.kt` | 26 | 0 |
| 新增 | `app/src/main/res/drawable/ic_launcher_foreground.xml` | 14 | 0 |
| 新增 | `app/src/main/res/drawable/ic_stat_server.xml` | 10 | 0 |
| 新增 | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | 5 | 0 |
| 新增 | `app/src/main/res/mipmap-anydpi/ic_launcher.xml` | 16 | 0 |
| 新增 | `app/src/main/res/values/colors.xml` | 4 | 0 |
| 新增 | `app/src/main/res/values/strings.xml` | 6 | 0 |
| 新增 | `app/src/main/res/values/themes.xml` | 4 | 0 |
| 新增 | `build.gradle.kts` | 6 | 0 |
| 新增 | `gradle.properties` | 14 | 0 |
| 新增 | `gradle/libs.versions.toml` | 49 | 0 |
| 新增 | `gradle/wrapper/gradle-wrapper.jar` | 二进制 | 二进制 |
| 新增 | `gradle/wrapper/gradle-wrapper.properties` | 7 | 0 |
| 新增 | `gradlew` | 252 | 0 |
| 新增 | `gradlew.bat` | 94 | 0 |
| 新增 | `settings.gradle.kts` | 30 | 0 |

#### 1.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `onCreate` | `DebugAssistApp.kt:13` |
| 新增 | `createNotificationChannels` | `DebugAssistApp.kt:20` |
| 新增 | `get` | `DebugAssistApp.kt:37` |
| 新增 | `settingsRepository` | `DebugAssistApp.kt:39` |
| 新增 | `onCreate` | `MainActivity.kt:19` |
| 新增 | `requestNotificationPermissionIfNeeded` | `MainActivity.kt:29` |
| 新增 | `toJson` | `data/SettingsRepository.kt:24` |
| 新增 | `fromJson` | `data/SettingsRepository.kt:27` |
| 新增 | `deviceCredKey` | `data/SettingsRepository.kt:55` |
| 新增 | `deviceCred` | `data/SettingsRepository.kt:63` |
| 新增 | `saveDeviceCred` | `data/SettingsRepository.kt:73` |
| 新增 | `readHistory` | `data/SettingsRepository.kt:83` |
| 新增 | `sshHistory` | `data/SettingsRepository.kt:91` |
| 新增 | `telnetHistory` | `data/SettingsRepository.kt:94` |
| 新增 | `mqttHistory` | `data/SettingsRepository.kt:97` |
| 新增 | `mqttTopics` | `data/SettingsRepository.kt:100` |
| 新增 | `addSshHistory` | `data/SettingsRepository.kt:106` |
| 新增 | `addTelnetHistory` | `data/SettingsRepository.kt:107` |
| 新增 | `addMqttHistory` | `data/SettingsRepository.kt:108` |
| 新增 | `addMqttTopic` | `data/SettingsRepository.kt:110` |
| 新增 | `prepend` | `data/SettingsRepository.kt:118` |
| 新增 | `tftpRoot` | `data/SettingsRepository.kt:132` |
| 新增 | `tftpPort` | `data/SettingsRepository.kt:135` |
| 新增 | `httpRoot` | `data/SettingsRepository.kt:136` |
| 新增 | `httpPort` | `data/SettingsRepository.kt:139` |
| 新增 | `brokerPort` | `data/SettingsRepository.kt:140` |
| 新增 | `setTftpRoot` | `data/SettingsRepository.kt:142` |
| 新增 | `setTftpPort` | `data/SettingsRepository.kt:143` |
| 新增 | `setHttpRoot` | `data/SettingsRepository.kt:144` |
| 新增 | `setHttpPort` | `data/SettingsRepository.kt:145` |
| 新增 | `setBrokerPort` | `data/SettingsRepository.kt:146` |
| 新增 | `defaultRoot` | `data/SettingsRepository.kt:148` |
| 新增 | `defaultRoot` | `data/SettingsRepository.kt:153` |
| 新增 | `get` | `data/SettingsRepository.kt:156` |
| 新增 | `log` | `net/broker/BrokerManager.kt:55` |
| 新增 | `msgLog` | `net/broker/BrokerManager.kt:61` |
| 新增 | `syncClients` | `net/broker/BrokerManager.kt:67` |
| 新增 | `start` | `net/broker/BrokerManager.kt:71` |
| 新增 | `getID` | `net/broker/BrokerManager.kt:88` |
| 新增 | `onConnect` | `net/broker/BrokerManager.kt:90` |
| 新增 | `onDisconnect` | `net/broker/BrokerManager.kt:101` |
| 新增 | `onSubscribe` | `net/broker/BrokerManager.kt:107` |
| 新增 | `onUnsubscribe` | `net/broker/BrokerManager.kt:111` |
| 新增 | `onPublish` | `net/broker/BrokerManager.kt:115` |
| 新增 | `onMessageAcknowledged` | `net/broker/BrokerManager.kt:123` |
| 新增 | `stop` | `net/broker/BrokerManager.kt:138` |
| 新增 | `log` | `net/http/FileServerHttpd.kt:28` |
| 新增 | `serve` | `net/http/FileServerHttpd.kt:34` |
| 新增 | `resolveSafely` | `net/http/FileServerHttpd.kt:50` |
| 新增 | `directoryListing` | `net/http/FileServerHttpd.kt:56` |
| 新增 | `serveFile` | `net/http/FileServerHttpd.kt:81` |
| 新增 | `guessMime` | `net/http/FileServerHttpd.kt:90` |
| 新增 | `formatSize` | `net/http/FileServerHttpd.kt:95` |
| 新增 | `escape` | `net/http/FileServerHttpd.kt:102` |
| 新增 | `log` | `net/mqtt/MqttClientWrapper.kt:54` |
| 新增 | `addMessage` | `net/mqtt/MqttClientWrapper.kt:60` |
| 新增 | `connect` | `net/mqtt/MqttClientWrapper.kt:65` |
| 新增 | `connectComplete` | `net/mqtt/MqttClientWrapper.kt:81` |
| 新增 | `connectionLost` | `net/mqtt/MqttClientWrapper.kt:93` |
| 新增 | `messageArrived` | `net/mqtt/MqttClientWrapper.kt:98` |
| 新增 | `deliveryComplete` | `net/mqtt/MqttClientWrapper.kt:110` |
| 新增 | `onSuccess` | `net/mqtt/MqttClientWrapper.kt:126` |
| 新增 | `onSuccess` | `net/mqtt/MqttClientWrapper.kt:144` |
| 新增 | `onSuccess` | `net/mqtt/MqttClientWrapper.kt:169` |
| 新增 | `onFailure` | `net/mqtt/MqttClientWrapper.kt:130` |
| 新增 | `onFailure` | `net/mqtt/MqttClientWrapper.kt:149` |
| 新增 | `onFailure` | `net/mqtt/MqttClientWrapper.kt:175` |
| 新增 | `subscribe` | `net/mqtt/MqttClientWrapper.kt:141` |
| 新增 | `unsubscribe` | `net/mqtt/MqttClientWrapper.kt:155` |
| 新增 | `publish` | `net/mqtt/MqttClientWrapper.kt:162` |
| 新增 | `disconnect` | `net/mqtt/MqttClientWrapper.kt:181` |
| 新增 | `gwTypeOfPorts` | `net/scan/GatewayDiscovery.kt:16` |
| 新增 | `start` | `net/scan/GatewayDiscovery.kt:60` |
| 新增 | `handlePacket` | `net/scan/GatewayDiscovery.kt:91` |
| 新增 | `appendRaw` | `net/scan/GatewayDiscovery.kt:117` |
| 新增 | `waitFor` | `net/scan/GatewayDiscovery.kt:125` |
| 新增 | `stop` | `net/scan/GatewayDiscovery.kt:135` |
| 新增 | `subnetHosts` | `net/scan/LanScanner.kt:76` |
| 新增 | `scan` | `net/scan/LanScanner.kt:83` |
| 新增 | `portOpen` | `net/scan/LanScanner.kt:119` |
| 新增 | `cancel` | `net/scan/LanScanner.kt:131` |
| 新增 | `installBouncyCastle` | `net/ssh/SshSessionManager.kt:57` |
| 新增 | `appendLine` | `net/ssh/SshSessionManager.kt:64` |
| 新增 | `system` | `net/ssh/SshSessionManager.kt:69` |
| 新增 | `error` | `net/ssh/SshSessionManager.kt:72` |
| 新增 | `connect` | `net/ssh/SshSessionManager.kt:75` |
| 新增 | `startReader` | `net/ssh/SshSessionManager.kt:109` |
| 新增 | `emitChunk` | `net/ssh/SshSessionManager.kt:135` |
| 新增 | `send` | `net/ssh/SshSessionManager.kt:156` |
| 新增 | `sendRaw` | `net/ssh/SshSessionManager.kt:167` |
| 新增 | `disconnect` | `net/ssh/SshSessionManager.kt:175` |
| 新增 | `execCmd` | `net/ssh/SshSessionManager.kt:185` |
| 新增 | `sftpPut` | `net/ssh/SshSessionManager.kt:201` |
| 新增 | `cleanup` | `net/ssh/SshSessionManager.kt:212` |
| 新增 | `appendLine` | `net/telnet/TelnetSessionManager.kt:47` |
| 新增 | `system` | `net/telnet/TelnetSessionManager.kt:52` |
| 新增 | `error` | `net/telnet/TelnetSessionManager.kt:55` |
| 新增 | `connect` | `net/telnet/TelnetSessionManager.kt:58` |
| 新增 | `startReader` | `net/telnet/TelnetSessionManager.kt:89` |
| 新增 | `emitChunk` | `net/telnet/TelnetSessionManager.kt:110` |
| 新增 | `send` | `net/telnet/TelnetSessionManager.kt:127` |
| 新增 | `sendRaw` | `net/telnet/TelnetSessionManager.kt:139` |
| 新增 | `disconnect` | `net/telnet/TelnetSessionManager.kt:147` |
| 新增 | `cleanup` | `net/telnet/TelnetSessionManager.kt:154` |
| 新增 | `log` | `net/tftp/SimpleTftpServer.kt:41` |
| 新增 | `start` | `net/tftp/SimpleTftpServer.kt:47` |
| 新增 | `stop` | `net/tftp/SimpleTftpServer.kt:70` |
| 新增 | `serveLoop` | `net/tftp/SimpleTftpServer.kt:91` |
| 新增 | `handleRequest` | `net/tftp/SimpleTftpServer.kt:112` |
| 新增 | `transferOut` | `net/tftp/SimpleTftpServer.kt:152` |
| 新增 | `transferIn` | `net/tftp/SimpleTftpServer.kt:198` |
| 新增 | `buildData` | `net/tftp/SimpleTftpServer.kt:247` |
| 新增 | `sendError` | `net/tftp/SimpleTftpServer.kt:257` |
| 新增 | `onBind` | `service/DebugServerService.kt:34` |
| 新增 | `onStartCommand` | `service/DebugServerService.kt:36` |
| 新增 | `startInForeground` | `service/DebugServerService.kt:43` |
| 新增 | `buildNotification` | `service/DebugServerService.kt:56` |
| 新增 | `start` | `service/DebugServerService.kt:82` |
| 新增 | `BrokerScreen` | `ui/broker/BrokerScreen.kt:32` |
| 新增 | `setPort` | `ui/broker/BrokerViewModel.kt:27` |
| 新增 | `start` | `ui/broker/BrokerViewModel.kt:29` |
| 新增 | `stop` | `ui/broker/BrokerViewModel.kt:38` |
| 新增 | `create` | `ui/broker/BrokerViewModel.kt:42` |
| 新增 | `TerminalView` | `ui/components/TerminalView.kt:49` |
| 新增 | `StatusBar` | `ui/components/TerminalView.kt:113` |
| 新增 | `FilesScreen` | `ui/files/FilesScreen.kt:30` |
| 新增 | `LogBox` | `ui/files/FilesScreen.kt:141` |
| 新增 | `defaultRoot` | `ui/files/FilesViewModel.kt:38` |
| 新增 | `setTftpRoot` | `ui/files/FilesViewModel.kt:44` |
| 新增 | `setTftpPort` | `ui/files/FilesViewModel.kt:45` |
| 新增 | `setHttpRoot` | `ui/files/FilesViewModel.kt:46` |
| 新增 | `setHttpPort` | `ui/files/FilesViewModel.kt:47` |
| 新增 | `startTftp` | `ui/files/FilesViewModel.kt:49` |
| 新增 | `stopTftp` | `ui/files/FilesViewModel.kt:69` |
| 新增 | `startHttp` | `ui/files/FilesViewModel.kt:77` |
| 新增 | `stopHttp` | `ui/files/FilesViewModel.kt:103` |
| 新增 | `create` | `ui/files/FilesViewModel.kt:112` |
| 新增 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:50` |
| 新增 | `TerminalTab` | `ui/gateway/GatewayDetailScreen.kt:108` |
| 新增 | `IpkTab` | `ui/gateway/GatewayDetailScreen.kt:129` |
| 新增 | `fileNameOf` | `ui/gateway/GatewayDetailScreen.kt:213` |
| 新增 | `LogTab` | `ui/gateway/GatewayDetailScreen.kt:224` |
| 新增 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:270` |
| 新增 | `MqttTab` | `ui/gateway/GatewayDetailScreen.kt:307` |
| 新增 | `defaultUser` | `ui/gateway/GatewayDetailViewModel.kt:36` |
| 新增 | `defaultPassword` | `ui/gateway/GatewayDetailViewModel.kt:37` |
| 新增 | `sshPort` | `ui/gateway/GatewayDetailViewModel.kt:69` |
| 新增 | `telnetPort` | `ui/gateway/GatewayDetailViewModel.kt:70` |
| 新增 | `httpPort` | `ui/gateway/GatewayDetailViewModel.kt:71` |
| 新增 | `mqttPort` | `ui/gateway/GatewayDetailViewModel.kt:72` |
| 新增 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:77` |
| 新增 | `sendCommand` | `ui/gateway/GatewayDetailViewModel.kt:117` |
| 新增 | `ipkLog` | `ui/gateway/GatewayDetailViewModel.kt:125` |
| 新增 | `listInstalledPackages` | `ui/gateway/GatewayDetailViewModel.kt:131` |
| 新增 | `removePackage` | `ui/gateway/GatewayDetailViewModel.kt:156` |
| 新增 | `installPackage` | `ui/gateway/GatewayDetailViewModel.kt:171` |
| 新增 | `setLogSource` | `ui/gateway/GatewayDetailViewModel.kt:191` |
| 新增 | `startLog` | `ui/gateway/GatewayDetailViewModel.kt:195` |
| 新增 | `stopLog` | `ui/gateway/GatewayDetailViewModel.kt:201` |
| 新增 | `saveLogs` | `ui/gateway/GatewayDetailViewModel.kt:209` |
| 新增 | `connectMqtt` | `ui/gateway/GatewayDetailViewModel.kt:232` |
| 新增 | `onCleared` | `ui/gateway/GatewayDetailViewModel.kt:238` |
| 新增 | `create` | `ui/gateway/GatewayDetailViewModel.kt:245` |
| 新增 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:32` |
| 新增 | `DeviceCard` | `ui/gateway/GatewayScreen.kt:96` |
| 新增 | `startScan` | `ui/gateway/GatewayViewModel.kt:29` |
| 新增 | `stopScan` | `ui/gateway/GatewayViewModel.kt:40` |
| 新增 | `create` | `ui/gateway/GatewayViewModel.kt:47` |
| 新增 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:36` |
| 新增 | `StatusBarText` | `ui/mqtt/MqttClientScreen.kt:204` |
| 新增 | `QosSelector` | `ui/mqtt/MqttClientScreen.kt:209` |
| 新增 | `MessageRow` | `ui/mqtt/MqttClientScreen.kt:223` |
| 新增 | `connect` | `ui/mqtt/MqttClientViewModel.kt:32` |
| 新增 | `subscribe` | `ui/mqtt/MqttClientViewModel.kt:39` |
| 新增 | `unsubscribe` | `ui/mqtt/MqttClientViewModel.kt:46` |
| 新增 | `publish` | `ui/mqtt/MqttClientViewModel.kt:48` |
| 新增 | `disconnect` | `ui/mqtt/MqttClientViewModel.kt:50` |
| 新增 | `create` | `ui/mqtt/MqttClientViewModel.kt:54` |
| 新增 | `AppScaffold` | `ui/navigation/AppNavHost.kt:41` |
| 新增 | `SshScreen` | `ui/ssh/SshScreen.kt:32` |
| 新增 | `loadCred` | `ui/ssh/SshViewModel.kt:31` |
| 新增 | `connect` | `ui/ssh/SshViewModel.kt:38` |
| 新增 | `send` | `ui/ssh/SshViewModel.kt:48` |
| 新增 | `disconnect` | `ui/ssh/SshViewModel.kt:52` |
| 新增 | `create` | `ui/ssh/SshViewModel.kt:58` |
| 新增 | `TelnetScreen` | `ui/telnet/TelnetScreen.kt:29` |
| 新增 | `loadCred` | `ui/telnet/TelnetViewModel.kt:31` |
| 新增 | `connect` | `ui/telnet/TelnetViewModel.kt:38` |
| 新增 | `autoLogin` | `ui/telnet/TelnetViewModel.kt:54` |
| 新增 | `send` | `ui/telnet/TelnetViewModel.kt:61` |
| 新增 | `disconnect` | `ui/telnet/TelnetViewModel.kt:65` |
| 新增 | `create` | `ui/telnet/TelnetViewModel.kt:71` |
| 新增 | `DebugAssistTheme` | `ui/theme/Theme.kt:26` |
| 新增 | `strip` | `util/AnsiStripper.kt:15` |
| 新增 | `normalizeNewlines` | `util/AnsiStripper.kt:23` |
| 新增 | `localIpv4Addresses` | `util/NetUtil.kt:9` |
| 新增 | `isPortValid` | `util/NetUtil.kt:25` |

#### 1.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

首版工程的类型层呈「数据—网络—界面」三层结构：数据层是 `SettingsRepository`（基于 DataStore Preferences 的单例仓库）与 `HostEntry`/`DeviceCred` 数据类；网络层包含 SSH（sshj）/Telnet（commons-net）会话管理器、自实现 RFC1350 TFTP 服务器、NanoHTTPD HTTP 文件服务器、Paho MQTT 客户端封装、内嵌 Moquette broker 管理器，以及 /24 局域网扫描与 UDP 18899 rexense 心跳发现；界面层是 Compose 页面加各自的 ViewModel（每个 ViewModel 都配有嵌套 `Factory`）和共享的 `TerminalView`/`TerminalLine` 终端组件，另有前台服务 `DebugServerService` 与全局 `ServerRegistry` 单例。所有类型均为本提交新增，运行状态普遍以私有 MutableStateFlow 加只读 StateFlow 对的形式暴露。非 Kotlin 文件则覆盖 Gradle 构建脚本与依赖版本清单、ProGuard 规则、AndroidManifest、图标与文案资源、wrapper 脚本及 README。

| 类型 | 文件 | 说明 |
|---|---|---|
| `DebugAssistApp` | `app/src/main/java/com/atlantz/debugassist/DebugAssistApp.kt` | Application 子类：初始化全局 `SettingsRepository` 并创建「调试服务」通知渠道 |
| `MainActivity` | `app/src/main/java/com/atlantz/debugassist/MainActivity.kt` | 唯一入口 Activity：申请通知权限后以 Compose 渲染 `AppScaffold` 主界面 |
| `HostEntry` | `app/src/main/java/com/atlantz/debugassist/data/SettingsRepository.kt` | data class：SSH/Telnet/MQTT 连接历史条目（host/port/user），带 JSON 序列化 |
| `SettingsRepository` | `app/src/main/java/com/atlantz/debugassist/data/SettingsRepository.kt` | DataStore Preferences 单例仓库：持久化连接历史、设备凭据与 TFTP/HTTP/broker 配置 |
| `Keys` | `app/src/main/java/com/atlantz/debugassist/data/SettingsRepository.kt` | 内部 object：集中定义历史、主题、服务器端口与设备凭据的 DataStore 偏好键 |
| `DeviceCred` | `app/src/main/java/com/atlantz/debugassist/data/SettingsRepository.kt` | data class：按设备保存的登录凭据（ip/user/password，明文存于应用私有 DataStore） |
| `BrokerClientInfo` | `app/src/main/java/com/atlantz/debugassist/net/broker/BrokerManager.kt` | data class：broker 已连客户端信息（clientId、来源地址、连接时间） |
| `BrokerState` | `app/src/main/java/com/atlantz/debugassist/net/broker/BrokerManager.kt` | enum：内嵌 broker 生命周期状态（STOPPED/STARTING/RUNNING/ERROR） |
| `BrokerManager` | `app/src/main/java/com/atlantz/debugassist/net/broker/BrokerManager.kt` | 内嵌 Moquette broker 管理器：启停服务，经拦截器维护客户端列表、消息与日志流 |
| `FileServerHttpd` | `app/src/main/java/com/atlantz/debugassist/net/http/FileServerHttpd.kt` | NanoHTTPD 只读 HTTP 文件服务器：目录列表与文件下载，拒绝越出根目录的路径 |
| `MqttMessageEvent` | `app/src/main/java/com/atlantz/debugassist/net/mqtt/MqttClientWrapper.kt` | data class：MQTT 收发消息事件（主题、载荷、QoS、retained、方向、时间戳） |
| `Direction` | `app/src/main/java/com/atlantz/debugassist/net/mqtt/MqttClientWrapper.kt` | `MqttMessageEvent` 内嵌 enum：消息方向 RECEIVED/PUBLISHED |
| `MqttClientState` | `app/src/main/java/com/atlantz/debugassist/net/mqtt/MqttClientWrapper.kt` | enum：MQTT 客户端连接状态（DISCONNECTED/CONNECTING/CONNECTED/ERROR） |
| `MqttClientWrapper` | `app/src/main/java/com/atlantz/debugassist/net/mqtt/MqttClientWrapper.kt` | Paho MqttAsyncClient 封装：连接/订阅/发布/断开，维护状态、消息、订阅与日志流 |
| `GwType` | `app/src/main/java/com/atlantz/debugassist/net/scan/GatewayDiscovery.kt` | enum：网关家族类型（ZIGBEE/PLC/GENERIC），由开放端口指纹推断 |
| `GatewayInfo` | `app/src/main/java/com/atlantz/debugassist/net/scan/GatewayDiscovery.kt` | data class：UDP 心跳解析出的网关信息（IP、型号、deviceId、MAC、http/mqtt 端口、OTA 版本） |
| `GatewayDiscovery` | `app/src/main/java/com/atlantz/debugassist/net/scan/GatewayDiscovery.kt` | 监听 UDP 18899 rexense 心跳广播：解析报文更新网关表，可阻塞等待指定网关 |
| `ScannedDevice` | `app/src/main/java/com/atlantz/debugassist/net/scan/LanScanner.kt` | data class：扫描发现的设备（IP 加开放端口），推导显示标签与设备类型 |
| `PortInfo` | `app/src/main/java/com/atlantz/debugassist/net/scan/LanScanner.kt` | data class：探测端口及其标签（如 22/SSH、1883/MQTT） |
| `ScanState` | `app/src/main/java/com/atlantz/debugassist/net/scan/LanScanner.kt` | enum：扫描状态（IDLE/SCANNING/DONE/CANCELLED） |
| `LanScanner` | `app/src/main/java/com/atlantz/debugassist/net/scan/LanScanner.kt` | /24 子网并发 TCP connect 扫描：按端口指纹识别设备类型并汇报进度 |
| `SshState` | `app/src/main/java/com/atlantz/debugassist/net/ssh/SshSessionManager.kt` | enum：SSH 连接状态（DISCONNECTED/CONNECTING/CONNECTED/ERROR） |
| `SshSessionManager` | `app/src/main/java/com/atlantz/debugassist/net/ssh/SshSessionManager.kt` | sshj 交互式 SSH 会话管理：连接、shell 收发、exec 单命令与 SFTP 上传 |
| `TelnetState` | `app/src/main/java/com/atlantz/debugassist/net/telnet/TelnetSessionManager.kt` | enum：Telnet 连接状态（DISCONNECTED/CONNECTING/CONNECTED/ERROR） |
| `TelnetSessionManager` | `app/src/main/java/com/atlantz/debugassist/net/telnet/TelnetSessionManager.kt` | commons-net TelnetClient 会话管理：选项协商、shell 收发与原始字节发送 |
| `SimpleTftpServer` | `app/src/main/java/com/atlantz/debugassist/net/tftp/SimpleTftpServer.kt` | 自实现 RFC1350 TFTP 服务器：RRQ/WRQ、512 字节块、ACK 确认与超时重传 |
| `ServerRegistry` | `app/src/main/java/com/atlantz/debugassist/service/DebugServerService.kt` | 全局 object：持有 TFTP/HTTP 服务器与 broker 实例，供 UI 与前台服务共享 |
| `DebugServerService` | `app/src/main/java/com/atlantz/debugassist/service/DebugServerService.kt` | 前台服务（dataSync）：显示运行中服务器通知，为调试服务器保活进程 |
| `BrokerViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/broker/BrokerViewModel.kt` | broker 页 ViewModel：透传 `BrokerManager` 状态流，启动/停止并持久化端口设置 |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/broker/BrokerViewModel.kt` | 嵌套 `ViewModelProvider.Factory`：注入全局 settings 构造 `BrokerViewModel` |
| `TerminalLine` | `app/src/main/java/com/atlantz/debugassist/ui/components/TerminalView.kt` | data class：终端渲染的一行（文本、类别、时间戳），供 SSH/Telnet/日志共用 |
| `Kind` | `app/src/main/java/com/atlantz/debugassist/ui/components/TerminalView.kt` | `TerminalLine` 内嵌 enum：行类别 OUTPUT/ECHO/SYSTEM/ERROR |
| `FilesViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/files/FilesViewModel.kt` | 文件服务页 ViewModel：TFTP/HTTP 服务器启停、配置持久化与传输日志流 |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/files/FilesViewModel.kt` | 嵌套 `ViewModelProvider.Factory`：注入全局 settings 构造 `FilesViewModel` |
| `IpkPackage` | `app/src/main/java/com/atlantz/debugassist/ui/gateway/GatewayDetailViewModel.kt` | data class：`opkg list_installed` 解析出的 IPK 包名与版本 |
| `GatewayDetailViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/gateway/GatewayDetailViewModel.kt` | 网关详情页 ViewModel：终端、IPK 管理、实时日志、Web 与 MQTT 工具的中枢 |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/gateway/GatewayDetailViewModel.kt` | 嵌套工厂：按路由参数 ip/type 构造 `GatewayDetailViewModel` |
| `GatewayViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/gateway/GatewayViewModel.kt` | 网关列表页 ViewModel：持有 `LanScanner`，启动/停止扫描并暴露进度与结果 |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/gateway/GatewayViewModel.kt` | 嵌套 `ViewModelProvider.Factory`：构造 `GatewayViewModel` |
| `MqttClientViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/mqtt/MqttClientViewModel.kt` | MQTT 客户端页 ViewModel：透传 wrapper 操作并把连接历史、主题历史写入设置 |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/mqtt/MqttClientViewModel.kt` | 嵌套 `ViewModelProvider.Factory`：注入全局 settings 构造 `MqttClientViewModel` |
| `Dest` | `app/src/main/java/com/atlantz/debugassist/ui/navigation/AppNavHost.kt` | enum：底部导航四个目的地（网关连接/文件服务/MQTT 客户端/MQTT 服务端），含路由与图标 |
| `SshViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/ssh/SshViewModel.kt` | SSH 页 ViewModel：连接/收发/断开，读写连接历史与设备凭据（一键连接） |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/ssh/SshViewModel.kt` | 嵌套 `ViewModelProvider.Factory`：注入全局 settings 构造 `SshViewModel` |
| `TelnetViewModel` | `app/src/main/java/com/atlantz/debugassist/ui/telnet/TelnetViewModel.kt` | Telnet 页 ViewModel：连接、交互式自动登录、收发断开与凭据保存 |
| `Factory` | `app/src/main/java/com/atlantz/debugassist/ui/telnet/TelnetViewModel.kt` | 嵌套 `ViewModelProvider.Factory`：注入全局 settings 构造 `TelnetViewModel` |
| `AnsiStripper` | `app/src/main/java/com/atlantz/debugassist/util/AnsiStripper.kt` | object 工具：用正则剥离终端输出的 ANSI 转义序列并归一化换行 |
| `NetUtil` | `app/src/main/java/com/atlantz/debugassist/util/NetUtil.kt` | object 工具：枚举本机非回环 IPv4 地址、校验端口号范围 |

- 属性方面：`DebugAssistApp.kt`/`MainActivity.kt` 含应用级 `settings` 仓库引用、通知渠道 ID `CHANNEL_SERVERS`、伴生单例 `app` 与通知权限启动器 `notifPermissionLauncher`；`SettingsRepository.kt` 含 `Context.dataStore` 扩展属性（名为 `debug_assist_settings` 的 DataStore）、单例 `instance` 及 `Keys` 中 9 个偏好键（SSH/Telnet/MQTT 历史、MQTT 主题、TFTP/HTTP 根目录与端口、broker 端口）。
- 网络层各管理器/服务器类（`BrokerManager`、`FileServerHttpd`、`MqttClientWrapper`、`GatewayDiscovery`、`LanScanner`、`SshSessionManager`、`TelnetSessionManager`、`SimpleTftpServer`）普遍以「私有 `_x` MutableStateFlow + 只读 `x` StateFlow」暴露状态、列表与日志，另有连接句柄（client/session/channel/socket/thread/running）、日志条数上限（500 或终端 5000 行）、TFTP 协议常量（`OP_RRQ`~`OP_ERR`、`BLOCK`=512、`TIMEOUT_MS`=2000、`MAX_RETRIES`=6）、UTF-8 `decoder` 与 `stripAnsi` 开关、SSH 的 `pending` 行缓冲和 `isConnected` 等。
- UI 层属性：各 ViewModel 以 `manager`/`wrapper`/`scanner` 持有网络层实例，用 `stateIn` 把 DataStore 配置流转成 `history`/`topics`/`brokerPort`/`tftpRoot`/`tftpPort`/`httpRoot`/`httpPort` 等界面状态，另有 `savedCred`、`ipkPackages`/`ipkLogs`、`logSource`/`logSaving`/`savedPath`、`localIp`、`terminalState`/`terminalLines`（PLC 走 Telnet、其余走 SSH 的门面）等，均配嵌套 `Factory`；`Theme.kt` 预置 `LightColors`/`DarkColors` 配色，`AnsiStripper` 定义 CSI/OSC/MISC/LONE_ESC 四个正则。
- 非函数范围改动均为新文件的包声明、import、类/伴生对象骨架与 KDoc 注释（79 处，覆盖全部 31 个 Kotlin 文件），其中 `GatewayDiscovery.kt` 注释完整记录 UDP 18899 rexense 心跳 JSON 报文格式，`SshSessionManager.kt` 说明 Android 精简 BC 提供者会导致 sshj 握手随机失败、须替换为完整 BouncyCastle。
- 非 Kotlin 文件：构建侧为根/模块 `build.gradle.kts`（compileSdk 35、minSdk 24、Compose、Java 17 + desugaring，Moquette 排除多余 slf4j 绑定、打包排除 netty 等 META-INF 冲突资源）、`gradle/libs.versions.toml` 统一依赖版本（sshj 0.38、bouncycastle 1.79、moquette 0.15、paho 1.2.5 等）、`proguard-rules.pro` 保留 sshj/bouncycastle/moquette/netty 等反射密集库；`settings.gradle.kts` 与 `gradle.properties` 配置阿里云镜像、超时与重试；wrapper 为标准三件套——`gradlew`/`gradlew.bat` 启动脚本、7 行文本 `gradle-wrapper.properties`（distributionUrl 指向腾讯镜像的 Gradle 8.9 发行包）与二进制的 `gradle-wrapper.jar`，另有 `.gitignore` 与 `README.md`。
- `AndroidManifest.xml` 声明 INTERNET、前台服务（dataSync）与 POST_NOTIFICATIONS 权限，注册 `DebugAssistApp`、`MainActivity`（singleTask、允许明文流量）与 `DebugServerService`；资源含自适应启动图标（终端提示符图形）、前台服务通知图标、`strings.xml`（应用名与通知渠道文案）、`themes.xml` 与 `colors.xml`；`README.md` 说明各页面功能、默认端口（TFTP 1069/HTTP 8080/MQTT 1883）、构建步骤与验证方式。

#### 1.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `onCreate`（新增） | Application 入口回调：记录全局单例 `app`、初始化 `SettingsRepository`，并创建前台服务用的通知渠道 | 无参；系统在应用创建时机回调，初始化成员 `app` 与 `settings` | 无返回；副作用：赋值全局 `app`、创建 `SettingsRepository` 单例、注册通知渠道 | — |
| `createNotificationChannels`（新增） | 创建 IMPORTANCE_LOW 级别的通知渠道 `CHANNEL_SERVERS`（不显示角标），供调试服务器前台服务推送常驻通知 | 无参；读取字符串资源 `notif_channel_servers` 及其描述 | 无返回；副作用：经 `NotificationManager` 注册通知渠道 | — |
| `get`（新增） | 返回全局 `DebugAssistApp` 单例；`app` 尚未初始化时抛出 `IllegalStateException("Application not created")` | 无参；读取伴生对象静态成员 `app` | `DebugAssistApp` 全局实例 | — |
| `settingsRepository`（新增） | 便捷入口：经全局 Application 单例返回其持有的 `SettingsRepository`，供各 ViewModel 获取设置仓库 | `context: Context`（仅满足调用签名，实现中未使用） | `SettingsRepository` 全局单例 | — |
| `onCreate`（新增） | Activity 入口：先按需申请通知权限，再用 Compose 渲染 `DebugAssistTheme` 主题下的 `AppScaffold` 主界面框架 | `savedInstanceState: Bundle?`（Activity 重建时的恢复状态，可空） | 无返回；副作用：触发通知权限请求，渲染应用主界面 | — |
| `requestNotificationPermissionIfNeeded`（新增） | Android 13（SDK 33）及以上且尚未授予 `POST_NOTIFICATIONS` 权限时，通过预注册的权限启动器发起系统授权弹窗 | 无参；读取系统 SDK 版本与当前通知权限授予状态 | 无返回；副作用：高版本未授权时弹出权限对话框，其余情况跳过 | — |
| `toJson`（新增） | 把连接历史条目序列化为含 `host`/`port`/`user` 字段的 `JSONObject`，供历史列表写入 DataStore | 无参；读取数据类自身属性 `host`/`port`/`user` | `JSONObject`（序列化后的主机条目） | — |
| `fromJson`（新增） | 从 `JSONObject` 还原连接历史条目，字段缺失时 `host`/`user` 回退空串、`port` 回退 0 | `o: JSONObject`（DataStore 中 JSON 数组里的单个条目） | `HostEntry`（host/port/user） | — |
| `deviceCredKey`（新增） | 按设备 IP 拼出 DataStore 存储键 `device_cred:<ip>`，实现每台网关各自保存一组登录凭据 | `ip: String`（网关设备 IP 地址） | `Preferences.Key<String>`（DataStore 字符串键） | — |
| `deviceCred`（新增） | 读取指定 IP 的已保存设备凭据：取 DataStore 值并解析 JSON 为 `DeviceCred`，未保存或数据损坏时返回 null | `ip: String`（设备 IP，用于生成存储键）；读取 DataStore `debug_assist_settings` | `Flow<DeviceCred?>`（随 DataStore 变化发射的凭据流，含 ip/user/password） | — |
| `saveDeviceCred`（新增） | 把用户名、密码打包为 JSON 写入该设备 IP 对应的 DataStore 键；IP 为空白时直接忽略（调试用途明文存储） | `ip: String`（设备 IP）、`user`/`password: String`（网关登录凭据） | 无返回（挂起函数）；副作用：更新 DataStore 键 `device_cred:<ip>` | — |
| `readHistory`（新增） | 从 DataStore 快照读取 JSON 数组并逐项反序列化为 `HostEntry` 列表；键不存在或数据损坏时回退空列表 | `prefs: Preferences`（DataStore 偏好快照）、`key: Preferences.Key<String>`（具体历史键） | `List<HostEntry>`（解析出的历史条目） | — |
| `sshHistory`（新增） | 以响应式 Flow 暴露 SSH 连接历史：DataStore 每次变更都重新解析 `ssh_history` 键并返回条目列表 | 无参；读取 DataStore 键 `ssh_history`（JSON 数组） | `Flow<List<HostEntry>>`（SSH 主机历史列表） | — |
| `telnetHistory`（新增） | 以响应式 Flow 暴露 Telnet 连接历史：DataStore 每次变更都重新解析 `telnet_history` 键并返回条目列表 | 无参；读取 DataStore 键 `telnet_history`（JSON 数组） | `Flow<List<HostEntry>>`（Telnet 主机历史列表） | — |
| `mqttHistory`（新增） | 以响应式 Flow 暴露 MQTT broker 连接历史：DataStore 每次变更都重新解析 `mqtt_history` 键并返回条目列表 | 无参；读取 DataStore 键 `mqtt_history`（JSON 数组） | `Flow<List<HostEntry>>`（MQTT 主机历史列表） | — |
| `mqttTopics`（新增） | 读取 MQTT 主题历史：把 `mqtt_topics` 键的换行分隔字符串拆分并过滤空白行，以 Flow 返回列表 | 无参；读取 DataStore 键 `mqtt_topics`（换行分隔的主题串） | `Flow<List<String>>`（订阅主题列表，写入侧最多保留 20 条） | — |
| `addSshHistory`（新增） | 向 SSH 历史追加一条主机记录，委托通用 `prepend` 完成去重、置顶并最多保留 5 条 | `entry: HostEntry`（host/port/user 连接条目） | 无返回（挂起函数）；副作用：更新 DataStore 键 `ssh_history` | — |
| `addTelnetHistory`（新增） | 向 Telnet 历史追加一条主机记录，委托通用 `prepend` 完成去重、置顶并最多保留 5 条 | `entry: HostEntry`（host/port/user 连接条目） | 无返回（挂起函数）；副作用：更新 DataStore 键 `telnet_history` | — |
| `addMqttHistory`（新增） | 向 MQTT 历史追加一条主机记录，委托通用 `prepend` 完成去重、置顶并最多保留 5 条 | `entry: HostEntry`（host/port/user 连接条目） | 无返回（挂起函数）；副作用：更新 DataStore 键 `mqtt_history` | — |
| `addMqttTopic`（新增） | 记录 MQTT 订阅主题：与旧列表去重后置顶插入，截取前 20 条，再以换行分隔写回 DataStore | `topic: String`（订阅主题名） | 无返回（挂起函数）；副作用：更新 DataStore 键 `mqtt_topics` | — |
| `prepend`（新增） | 历史写入通用逻辑：剔除与 `entry` 完全相同的旧条目后置顶插入，截取前 5 条序列化为 JSON 数组写回指定键 | `key: Preferences.Key<String>`（历史记录键）、`entry: HostEntry`（新条目） | 无返回（挂起函数）；副作用：把 JSON 数组写回 DataStore | — |
| `tftpRoot`（新增） | 读取 TFTP 服务根目录：键未配置或为空白时回退到默认文件根目录（应用外部私有目录） | 无参；读取 DataStore 键 `tftp_root` | `Flow<String>`（TFTP 根目录绝对路径） | — |
| `tftpPort`（新增） | 读取 TFTP 监听端口设置，未配置时默认 1069（Android 非 root 无法绑定特权端口 69） | 无参；读取 DataStore 键 `tftp_port` | `Flow<Int>`（端口号，默认 1069） | — |
| `httpRoot`（新增） | 读取 HTTP 文件服务根目录：键未配置或为空白时回退默认文件根目录（应用外部私有目录） | 无参；读取 DataStore 键 `http_root` | `Flow<String>`（HTTP 根目录绝对路径） | — |
| `httpPort`（新增） | 读取 HTTP 文件服务监听端口设置，未配置时默认 8080，供文件页展示与服务器启停使用 | 无参；读取 DataStore 键 `http_port` | `Flow<Int>`（端口号，默认 8080） | — |
| `brokerPort`（新增） | 读取内嵌 MQTT broker 监听端口设置，未配置时默认 1883，供 broker 页展示与启停使用 | 无参；读取 DataStore 键 `broker_port` | `Flow<Int>`（端口号，默认 1883） | — |
| `setTftpRoot`（新增） | 把用户在文件页设置的 TFTP 根目录路径持久化到 DataStore，供下次启动服务时读取 | `path: String`（TFTP 根目录绝对路径，来自文件页设置） | 无返回（挂起函数）；副作用：写入 DataStore 键 `tftp_root` | — |
| `setTftpPort`（新增） | 把用户设置的 TFTP 监听端口持久化到 DataStore，供 TFTP 服务器下次启动时读取 | `port: Int`（TFTP 监听端口，来自文件页设置） | 无返回（挂起函数）；副作用：写入 DataStore 键 `tftp_port` | — |
| `setHttpRoot`（新增） | 把用户设置的 HTTP 文件服务根目录路径持久化到 DataStore，供 HTTP 服务器下次启动时读取 | `path: String`（HTTP 根目录绝对路径，来自文件页设置） | 无返回（挂起函数）；副作用：写入 DataStore 键 `http_root` | — |
| `setHttpPort`（新增） | 把用户设置的 HTTP 文件服务监听端口持久化到 DataStore，供 HTTP 服务器下次启动时读取 | `port: Int`（HTTP 监听端口，来自文件页设置） | 无返回（挂起函数）；副作用：写入 DataStore 键 `http_port` | — |
| `setBrokerPort`（新增） | 把用户设置的内嵌 MQTT broker 监听端口持久化到 DataStore，供 broker 页启动时读取 | `port: Int`（broker 监听端口，来自 broker 页设置） | 无返回（挂起函数）；副作用：写入 DataStore 键 `broker_port` | — |
| `defaultRoot`（新增） | 实例级便捷重载：委托伴生对象的同名函数，返回当前应用上下文的默认文件根目录路径 | 无参；使用成员 `context`（应用上下文） | `String`（默认根目录绝对路径） | — |
| `defaultRoot`（新增） | 计算默认文件根目录：优先取应用外部私有目录 `getExternalFilesDir`，不可用时回退内部 `filesDir` | `context: Context`（用于查询目录的应用上下文） | `String`（目录绝对路径） | — |
| `get`（新增） | 双重检锁单例入口：按传入上下文的 applicationContext 创建并返回全局唯一的 `SettingsRepository` | `context: Context`（内部转用应用级 context 创建单例） | `SettingsRepository` 单例 | — |
| `log`（新增） | 给 broker 运行日志追加带 `HH:mm:ss` 时间戳的记录，超过 `maxEntries` 条时仅保留最新部分 | `msg: String`（日志文本） | 无返回；副作用：更新 `_logs` StateFlow，供 broker 页展示 | — |
| `msgLog`（新增） | 与运行日志分离的消息流水：给 MQTT 报文记录追加时间戳文本，并按 `maxEntries` 截断保留最新 | `msg: String`（消息流水文本，如主题与 payload） | 无返回；副作用：更新 `_messages` StateFlow，供 broker 页展示 | — |
| `syncClients`（新增） | 把在线客户端映射按接入时间升序排序后同步到客户端列表流，驱动 broker 页刷新客户端表格 | 无参；读取成员映射 `connectedClients` | 无返回；副作用：更新 `_clients` StateFlow | — |
| `start`（新增） | 启动内嵌 Moquette broker：配置端口、`0.0.0.0`、允许匿名并禁用 WebSocket，纯内存模式运行；拦截器记录接入/订阅/发布；已在运行或启动中直接返回成功，异常则置 ERROR | `port: Int`（MQTT 监听端口，来自 broker 页设置，默认 1883） | `Boolean` 是否启动成功；副作用：更新 `state`（STARTING/RUNNING/ERROR）、写运行与消息日志、维护在线客户端表 | — |
| `getID`（新增） | 拦截器标识方法（`start` 内匿名拦截器对象）：返回固定 ID `DebugAssistInterceptor` 供 Moquette 识别处理器 | 无参 | `String`（拦截器 ID） | — |
| `onConnect`（新增） | 客户端接入回调：以 clientId 登记在线客户端（地址暂取 username、记录接入时间），写接入日志并刷新客户端列表 | `msg: InterceptConnectMessage`（Moquette 连接事件，含 clientID/username） | 无返回；副作用：更新 `connectedClients` 与运行日志 | — |
| `onDisconnect`（新增） | 客户端断开回调：从在线客户端映射移除该 clientId，写断开日志并刷新客户端列表 | `msg: InterceptDisconnectMessage`（Moquette 断开事件，含 clientID） | 无返回；副作用：更新 `connectedClients` 与运行日志 | — |
| `onSubscribe`（新增） | 订阅回调：把客户端 ID、订阅的主题过滤器与请求 QoS 写入 broker 运行日志，便于观察订阅行为 | `msg: InterceptSubscribeMessage`（含 clientID/topicFilter/requestedQos） | 无返回；副作用：追加运行日志 | — |
| `onUnsubscribe`（新增） | 取消订阅回调：把客户端 ID 与被取消的主题过滤器写入 broker 运行日志，便于观察退订行为 | `msg: InterceptUnsubscribeMessage`（含 clientID/topicFilter） | 无返回；副作用：追加运行日志 | — |
| `onPublish`（新增） | 发布回调：把 payload 按 UTF-8 解码为文本，连同主题与来源 clientId 记入消息流水；不提前释放 buffer 以免破坏 Moquette 转发 | `msg: InterceptPublishMessage`（含 topicName/payload/clientID） | 无返回；副作用：追加消息流水日志 | — |
| `onMessageAcknowledged`（新增） | MQTT 消息确认回调，当前实现为空方法：预留钩子但不记录确认事件 | `msg: InterceptAcknowledgedMessage`（消息确认事件） | 无返回；无副作用 | — |
| `stop`（新增） | 停止 broker：调用 `stopServer` 关闭 Moquette，清空在线客户端与列表流，状态置 STOPPED 并写日志；未启动时直接返回 | 无参；读取成员 `server`（当前 Moquette `Server` 实例） | 无返回；副作用：停止服务、清空 `connectedClients`/`_clients`、更新 `_state` | — |
| `log`（新增） | 给 HTTP 文件服务日志追加带时间戳的记录，超过 `maxLogs` 条时仅保留最新部分 | `msg: String`（日志文本，如访问者 IP 与请求路径） | 无返回；副作用：更新 `_logs` StateFlow，供文件页展示 | — |
| `serve`（新增） | HTTP 请求处理入口：记访问日志后把 URI 限制在根目录内解析，目录返回列表页、文件流式返回，越界或不存在分别返回 403/404 | `session: IHTTPSession`（NanoHTTPD 请求，含 uri 与来源 IP） | `Response`（目录 HTML、文件流或 403/404 文本） | — |
| `resolveSafely`（新增） | 把请求 URI 解析为根目录内的规范文件，规范化后若路径越出根目录则返回 null，阻断目录穿越访问 | `uri: String`（请求路径） | `File?`（根目录内目标，越界为 null） | — |
| `directoryListing`（新增） | 生成目录列表 HTML：目录优先、同级按名称排序，含上级链接与文件大小，全部经 HTML 转义后返回 200 响应 | `dir: File`（目标目录）、`uri: String`（请求路径，用于构造相对链接） | `Response`（text/html 目录列表页） | — |
| `serveFile`（新增） | 以分块流式响应发送文件内容，MIME 类型按文件名推断；打开失败时返回 500 读取错误文本 | `f: File`（待发送的文件） | `Response`（200 文件流或 500 错误） | — |
| `guessMime`（新增） | 按文件名经 `URLConnection` 推断 MIME 类型，识别不出时回退 `application/octet-stream` | `f: File`（取其文件名参与推断） | `String`（MIME 类型字符串） | — |
| `formatSize`（新增） | 把文件字节数格式化为可读大小：不足 1KB 显示 B，其余按 KB/MB/GB 分档并保留一位小数 | `n: Long`（文件大小，字节） | `String`（如 `12.3 KB`） | — |
| `escape`（新增） | HTML 转义：把 `&`、`<`、`>`、双引号替换为对应实体，防止目录或文件名破坏列表页结构 | `s: String`（待转义文本） | `String`（转义后的安全文本） | — |
| `log`（新增） | 给 MQTT 客户端运行日志追加带时间戳的记录，最多保留 500 条，供 MQTT 客户端页展示 | `msg: String`（日志文本） | 无返回；副作用：更新 `_logs` StateFlow | — |
| `addMessage`（新增） | 把一条收/发的 MQTT 消息事件追加进消息列表，超过 `maxMessages`（500）条时仅保留最新部分 | `event: MqttMessageEvent`（含 topic/payload/qos/retained/方向/时间戳） | 无返回；副作用：更新 `_messages` StateFlow | — |
| `connect`（新增） | 建立 MQTT 连接：连接中或已连接则返回；创建 Paho 异步客户端并注册回调（重连恢复订阅、断线改状态、来消息入库），配置 cleanSession、自动重连、超时保活与可选账号后异步连接并更新状态 | `host` broker 地址、`port` 端口、`user`/`password` 可选凭据、`cleanSession` 默认 true；读取 `_state`、`_subscriptions` | 无返回；副作用：异步连接 broker，`_state` 置 CONNECTING/CONNECTED/ERROR 并写日志，回调负责恢复订阅与消息入库 | — |
| `connectComplete`（新增） | 连接（或重连）完成回调：写已连接/已重连日志，并遍历已保存的订阅逐个重新 subscribe，保证断线重连后订阅不丢失 | `reconnect` 是否为重连、`serverURI` 服务器地址；闭包读取 `_subscriptions` | 无返回；副作用：写连接日志，对每个已存 topic 调 `subscribe` 恢复订阅 | — |
| `connectionLost`（新增） | 连接断开回调：把客户端状态置为 DISCONNECTED，并将断开原因（为空记 unknown）写入运行日志 | `cause` 断开原因 `Throwable?` | 无返回；副作用：`_state` 置 DISCONNECTED、写断开日志 | — |
| `messageArrived`（新增） | 收到消息回调：把 topic、payload 文本、qos、retained 包装成方向为 RECEIVED 的消息事件，经 `addMessage` 存入消息列表供界面显示 | `topic` 主题、`message` Paho 消息（payload/qos/retained） | 无返回；副作用：构造 RECEIVED 方向的 `MqttMessageEvent` 加入 `_messages` | — |
| `deliveryComplete`（新增） | 消息投递完成回调，空实现不做任何处理，发布确认由 publish 的监听器负责 | `token` 投递令牌 `IMqttDeliveryToken?` | 无返回、无副作用（空实现） | — |
| `onSuccess`（新增） | 连接动作成功回调：把客户端状态置为 CONNECTED，界面据此显示已连接（日志由 `connectComplete` 输出） | `asyncActionToken` 连接动作令牌 | 无返回；副作用：`_state` 置 CONNECTED | — |
| `onSuccess`（新增） | 订阅成功回调：把 topic 到 qos 的映射加入订阅表保存（供重连后恢复），并写"已订阅"日志 | `asyncActionToken` 订阅动作令牌；闭包捕获 `topic`、`qos` | 无返回；副作用：`_subscriptions` 加入 topic→qos、写"已订阅"日志 | — |
| `onSuccess`（新增） | 发布成功回调：把本次发布的 topic、payload、qos、retained 包装成方向为 PUBLISHED 的事件入列，界面可看到已发出的消息 | `asyncActionToken` 发布动作令牌；闭包捕获 `topic`/`payload`/`qos`/`retained` | 无返回；副作用：构造 PUBLISHED 方向事件加入 `_messages` | — |
| `onFailure`（新增） | 连接动作失败回调：状态置 ERROR，并把失败原因（为空记 unknown）写入日志 | `asyncActionToken`、`exception` 失败异常 | 无返回；副作用：`_state` 置 ERROR、写连接失败日志 | — |
| `onFailure`（新增） | 订阅失败回调：把 topic 与失败原因写入日志，不改动订阅表 | `asyncActionToken`、`exception`；闭包捕获 `topic` | 无返回；副作用：写"订阅失败"日志 | — |
| `onFailure`（新增） | 发布失败回调：把 topic 与失败原因写入日志，消息不入列 | `asyncActionToken`、`exception`；闭包捕获 `topic` | 无返回；副作用：写"发布失败"日志 | — |
| `subscribe`（新增） | 订阅主题：未连接则写日志返回；否则向 broker 发异步 SUBSCRIBE，成功保存 topic 到 qos 的映射并写日志，失败写订阅失败日志 | `topic` 主题、`qos` 默认 1；读取 `client` | 无返回；副作用：发送 SUBSCRIBE，成功更新 `_subscriptions` 并写日志，失败写日志 | — |
| `unsubscribe`（新增） | 取消订阅：未连接直接返回；向 broker 发 UNSUBSCRIBE，从订阅表移除该 topic 并写"已取消订阅"日志 | `topic` 主题；读取 `client` | 无返回；副作用：发送 UNSUBSCRIBE、更新 `_subscriptions`、写日志 | — |
| `publish`（新增） | 发布消息：未连接写日志返回；把 payload 转 UTF-8 字节并设 qos/retained 后异步发布，成功以 PUBLISHED 事件入列，失败写日志 | `topic` 主题、`payload` 消息文本、`qos` 默认 1、`retained` 默认 false；读取 `client` | 无返回；副作用：异步发布消息，成功经 `addMessage` 记录 PUBLISHED 事件、失败写"发布失败"日志 | — |
| `disconnect`（新增） | 断开 MQTT：disconnect 并关闭客户端，清空 client 引用与全部订阅记录，状态置 DISCONNECTED 并写"已断开"日志 | 无参；读取 `client` | 无返回；副作用：调 `disconnect()`/`close()`，清空 `_subscriptions`，`_state` 置 DISCONNECTED | — |
| `gwTypeOfPorts`（新增） | 顶层工具函数，按开放端口组合判定网关类型：22+8080+1883 为 ZIGBEE，23+1883 为 PLC，其余（仅 SSH 或 Telnet 等）一律 GENERIC | `ports` 扫描得到的开放端口号集合 | `GwType` 枚举值（ZIGBEE/PLC/GENERIC） | — |
| `start`（新增） | 启动 UDP 心跳发现：绑定 0.0.0.0:18899 广播 socket，在守护线程里以 1 秒超时循环收包，按 UTF-8 解码后逐包交给 `handlePacket` 解析（rexense 心跳） | 无参；使用常量 `DISCOVERY_PORT`（18899）及成员 `running`/`socket`/`thread` | 无返回；副作用：启动 "udp-discovery" 守护线程监听心跳广播并逐包解析 | — |
| `handlePacket`（新增） | 解析 UDP 心跳报文：原文先入原始包列表，再解析 JSON（messageType=heartbeat、code=broadcast），取 value 里的 IP、型号、deviceId、MAC、HTTP/MQTT 端口、OTA 版本构造 `GatewayInfo` 按 IP 更新网关表 | `text` 报文 UTF-8 文本、`srcIp` 发包方 IP（报文缺 ip_address 时采用） | 无返回；副作用：更新 `_rawPackets` 与 `_gateways` | — |
| `appendRaw`（新增） | 把原始报文加 HH:mm:ss 时间戳（截前 400 字符）追加到列表，超过 200 条只保留最新 200 条，供界面查看原始心跳 | `text` 原始报文文本 | 无返回；副作用：更新 `_rawPackets`（时间戳、截断、限量） | — |
| `waitFor`（新增） | 等待指定 IP 的网关心跳：在 IO 线程每 200ms 轮询网关表，命中即提前返回，超过 timeoutMs 则返回当时值（可能为 null） | `ip` 网关 IP、`timeoutMs` 最长等待毫秒数（默认 5000）；轮询 `_gateways` | `GatewayInfo?` 命中返回该 IP 的网关信息，未等到为 null | — |
| `stop`（新增） | 停止心跳发现：清除运行标志使接收循环退出，关闭并置空 UDP socket 与线程引用 | 无参；读取 `running`/`socket`/`thread` | 无返回；副作用：置停止标志、关闭 UDP socket、清空引用 | — |
| `subnetHosts`（新增） | 由本机 IPv4 推导 /24 网段待扫主机：按点分段须满 4 段，取前 3 段做前缀生成 1–254 的地址并排除本机 | `localIp` 本机 IPv4 地址 | `List<String>` 同网段 1–254 的 IP 列表（排除本机；非 4 段返回空表） | — |
| `scan`（新增） | /24 端口扫描：清空结果与进度并置 SCANNING，用信号量限制并发（PARALLELISM）对每台主机探测端口表，命中端口按 IP 数值排序入设备列表并更新进度，结束置 DONE 或 CANCELLED | `localIp` 本机 IP（推导网段）、`ports` 端口清单（默认 `DEFAULT_PORTS`） | 无返回；副作用：并发探测并更新 `_devices`/`_progress`/`_state`（SCANNING→DONE/CANCELLED） | — |
| `portOpen`（新增） | TCP 探测单个端口：已取消直接返回 false，否则建 Socket 在 TIMEOUT_MS 内连接目标，成功为 true，异常视为端口关闭 | `host` 目标 IP、`port` 端口；受 `cancelled` 标志与常量 `TIMEOUT_MS` 控制 | `Boolean` 超时内能否建立 TCP 连接 | — |
| `cancel`（新增） | 取消扫描：置 cancelled 标志让未开始与进行中的探测短路，状态置 CANCELLED | 无参 | 无返回；副作用：`cancelled` 置 true、`_state` 置 CANCELLED | — |
| `installBouncyCastle`（新增） | 为 sshj 注册加密提供者：先移除同名 BouncyCastle 提供者再插入到首位，保证 Android 上 SSH 算法可用，失败静默 | 无参 | 无返回；副作用：把 BouncyCastle 重新注册为首位 JCE 安全提供者 | — |
| `appendLine`（新增） | 向终端缓冲追加一行：新行加入 `_lines`，超过 `maxLines` 上限只保留最新行，防止长会话内存膨胀 | `line` 终端行（文本+类型） | 无返回；副作用：追加 `_lines` 并按 `maxLines` 裁剪 | — |
| `system`（新增） | 以 SYSTEM 类型写一行系统提示（连接中、已连接、已断开等）到 SSH 终端 | `msg` 系统提示文本 | 无返回；副作用：经 `appendLine` 写入 SYSTEM 行 | — |
| `error`（新增） | 以 ERROR 类型写一行错误提示到 SSH 终端，让用户直接看到失败原因 | `msg` 错误文本 | 无返回；副作用：经 `appendLine` 写入 ERROR 行 | — |
| `connect`（新增） | 建立 SSH 交互会话：已在运行直接返回；清空终端置 CONNECTING 后用 sshj 连接（自定义配置启用 keepAlive、接受任意主机指纹、密码认证），开 session 分配 PTY 启动 shell，保存 `client`/`session`/`channel` 后起读线程置 CONNECTED；失败置 ERROR、写失败原因并 `cleanup` | `host`/`port` 目标地址端口、`user`/`password` 登录凭据；读取 `running` 运行标志 | 无返回；副作用：清空 `_lines` 并写连接提示，`_state` 置 CONNECTING/CONNECTED/ERROR，保存成员 `client`/`session`/`channel`，启动 ssh 读线程；失败时释放资源 | — |
| `startReader`（新增） | 启动 ssh-reader 守护线程：循环从 shell 输入流读最多 4096 字节、UTF-8 解码后经 `emitChunk` 上屏；流结束时置 DISCONNECTED、写"连接已断开"并清理资源 | `stream` shell 通道输入流 | 无返回；副作用：后台持续解码输出上屏；结束时更新状态并 `cleanup` | — |
| `emitChunk`（新增） | 输出分片转终端行：缓冲拼接、规范换行后按行切分（可选剥离 ANSI 转义）以 OUTPUT 行上屏；无换行尾段超 256 字符时保守刷出，适配无换行提示符 | `chunk` 解码后的输出片段 | 无返回；副作用：维护 `pending` 缓冲并按行写 OUTPUT 行 | — |
| `send`（新增） | 发送命令到 shell：先在终端回显 "> 命令"，再把命令加换行以 UTF-8 写入通道输出流并 flush，写失败时输出错误行 | `command` 命令文本；读取 `channel` | 无返回；副作用：终端回显并经 SSH 通道写出命令 | — |
| `sendRaw`（新增） | 向 shell 通道原样写入数据（不回显、不加换行），用于 Tab 补全、Ctrl+C 等控制输入，异常静默 | `data` 原始文本（可含控制字符）；读取 `channel` | 无返回；副作用：原样写入通道输出流并 flush，异常静默 | — |
| `disconnect`（新增） | 主动断开 SSH：运行标志置 false 并写"主动断开"提示，再经 `cleanup` 关闭通道、会话与客户端并置 DISCONNECTED | 无参；读取 `running` | 无返回；副作用：置停止标志、写提示，经 `cleanup` 释放连接并置 DISCONNECTED | — |
| `execCmd`（新增） | 在已连接 SSH 上一次性执行命令：新开 exec 会话执行并等待结束，把标准输出与标准错误合并为 UTF-8 字符串，结束后关闭会话；未连接抛异常 | `command` 待执行命令；读取 `client`（未连接抛 `IllegalStateException`） | 命令 stdout 与 stderr 合并的 UTF-8 `String`；副作用：临时 exec 会话用后关闭 | — |
| `sftpPut`（新增） | 经 SFTP 上传文件：新建 SFTP 客户端把本地文件写入远端路径，用完即关并返回远端路径；未连接抛异常 | `localFile` 本地 `File`、`remotePath` 远端目标路径；读取 `client`（未连接抛 `IllegalStateException`） | 远端路径 `String`；副作用：经 SFTP 上传文件 | — |
| `cleanup`（新增） | 释放 SSH 资源：逐一关闭 shell 通道、session 与 SSHClient（每步容错），引用置空并把状态置 DISCONNECTED | 无参；读取成员 `channel`/`session`/`client` | 无返回；副作用：逐个关闭连接对象并置空，`_state` 置 DISCONNECTED | — |
| `appendLine`（新增） | 向 Telnet 终端缓冲追加一行，超过 `maxLines` 上限只保留最新行，防止长会话内存膨胀 | `line` 终端行（文本+类型） | 无返回；副作用：追加 `_lines` 并按 `maxLines` 裁剪 | — |
| `system`（新增） | 以 SYSTEM 类型写一行系统提示（连接中、已连接、已断开等）到 Telnet 终端 | `msg` 系统提示文本 | 无返回；副作用：经 `appendLine` 写入 SYSTEM 行 | — |
| `error`（新增） | 以 ERROR 类型写一行错误提示到 Telnet 终端，便于直接看到失败原因 | `msg` 错误文本 | 无返回；副作用：经 `appendLine` 写入 ERROR 行 | — |
| `connect`（新增） | 建立 Telnet 交互会话：已在运行直接返回；清空终端置 CONNECTING，创建 commons-net TelnetClient 并注册 vt100 终端类型、回显、suppress-ga 选项协商（静默接受远端 WILL/ECHO），连接成功保存 `client` 并起读线程置 CONNECTED，失败置 ERROR、写失败原因并 `cleanup` | `host`/`port` 目标地址与端口；读取 `running` 运行标志 | 无返回；副作用：清空 `_lines` 并写连接提示，`_state` 置 CONNECTING/CONNECTED/ERROR，保存成员 `client`，启动 telnet 读线程；失败时释放资源 | — |
| `startReader`（新增） | 启动 telnet-reader 守护线程：循环从 socket 输入流读最多 4096 字节、UTF-8 解码后上屏；流结束时置 DISCONNECTED、写"连接已断开"并清理 | `stream` Telnet socket 输入流 | 无返回；副作用：后台解码输出上屏；流结束时置 DISCONNECTED、写提示并 `cleanup` | — |
| `emitChunk`（新增） | 输出分片转终端行：缓冲拼接、规范换行按行上屏（可选剥离 ANSI 转义），无换行尾段超 256 字符时刷出，适配无换行提示符 | `chunk` 解码后的输出片段 | 无返回；副作用：维护 `pending` 缓冲并按行写 OUTPUT 行 | — |
| `send`（新增） | 发送命令到 Telnet：终端回显 "> 命令" 后把命令加换行写 socket 输出流并 flush，写失败时输出错误行 | `command` 命令文本；读取 `client` 的输出流 | 无返回；副作用：终端回显并向 Telnet 连接写出命令 | — |
| `sendRaw`（新增） | 向 Telnet 连接原样写入数据（不回显、不加换行），用于发送控制字符，异常静默 | `data` 原始文本（可含控制字符） | 无返回；副作用：原样写入 socket 输出流并 flush，异常静默 | — |
| `disconnect`（新增） | 主动断开 Telnet：运行标志置 false 并写"主动断开"提示，经 `cleanup` 断开客户端并置 DISCONNECTED | 无参；读取 `running` | 无返回；副作用：置停止标志、写提示，经 `cleanup` 断开并置 DISCONNECTED | — |
| `cleanup`（新增） | 释放 Telnet 资源：容错断开 TelnetClient，client 置空并把状态置 DISCONNECTED | 无参；读取 `client` | 无返回；副作用：断开并置空 `client`，`_state` 置 DISCONNECTED | — |
| `log`（新增） | 写一条带 HH:mm:ss 时间戳的 TFTP 运行日志，超过 `maxLogs` 上限只保留最新若干条，供文件页展示 | `msg` 日志文本 | 无返回；副作用：加时间戳追加 `_logs` 并按 `maxLogs` 裁剪 | — |
| `start`（新增） | 启动 TFTP 服务：已在运行直接返回成功；确保根目录存在后绑定 UDP 端口（1 秒超时）并起 tftp-listener 守护线程进入 `serveLoop`，端口被占等失败写日志返回 false | 无参；读取成员 `rootDir`/`port`/`isRunning` | `Boolean` 是否启动成功；副作用：确保根目录、绑定 UDP 端口并启动守护线程，写启动/失败日志 | — |
| `stop`（新增） | 停止 TFTP 服务：运行标志置 false 并写"已停止"日志，关闭 UDP socket 并清空引用 | 无参；读取 `running`/`socket` | 无返回；副作用：置停止标志、写日志、关闭 socket | — |
| `serveLoop`（新增） | TFTP 主循环：用 516 字节缓冲循环收包（1 秒超时继续），解析操作码，RRQ/WRQ 交给 `handleRequest`，其他操作码回"非法操作"ERROR 包，socket 关闭时退出 | `s` 已绑定端口的 `DatagramSocket` | 无返回；副作用：循环收包并分发请求处理 | — |
| `handleRequest`（新增） | 解析 RRQ/WRQ 的文件名与模式：拒绝路径穿越与隐藏文件（只取末段文件名），仅支持 octet/netascii；读请求要求文件存在后交 `transferOut` 发送，写请求交 `transferIn` 接收，全程写日志并按需回 ERROR | `pkt` 请求报文、`op` 操作码（RRQ/WRQ） | 无返回；副作用：校验路径与模式后经 `transferOut` 发送或 `transferIn` 接收，写日志并按需回 ERROR 包 | — |
| `transferOut`（新增） | 发送文件（GET）：独立 socket 按 512 字节块（`BLOCK`）发 DATA 包并等待对应块号的 ACK，超时重传超过 `MAX_RETRIES` 中止，块号 16 位回绕，末块不足一块即完成并记录字节数 | `addr`/`clientPort` 客户端地址与端口、`file` 待发送 `File`、`name` 日志用文件名 | 无返回；副作用：分块发送 DATA 并等 ACK，写进度、完成或异常日志 | — |
| `transferIn`（新增） | 接收文件（PUT）：先回 ACK0，循环收 DATA 块按序写文件并逐块 ACK（重复块重发 ACK），收到不足一块完成；超时或异常删除半成品文件并写日志 | `addr`/`clientPort` 客户端地址与端口、`file` 写入目标 `File`、`name` 日志用文件名 | 无返回；副作用：逐块接收写入文件并 ACK，完成或异常/超时时清理（删半成品）并写日志 | — |
| `buildData`（新增） | 构造 TFTP DATA 报文：OP_DATA 操作码加 16 位块号（高低字节），后接本块数据，供发送文件时使用 | `block` 块号（16 位回绕）、`chunk` 数据缓冲、`len` 本块字节数 | DATA 报文 `ByteArray`（4 字节头+数据） | — |
| `sendError`（新增） | 构造并发送 TFTP ERROR 报文：OP_ERR 操作码加错误码与 US-ASCII 消息，经临时 socket 发给客户端，异常静默 | `addr`/`port` 目标地址端口、`code` TFTP 错误码、`msg` 错误文本 | 无返回；副作用：发送 ERROR 报文 | — |
| `onBind`（新增） | 系统回调：本前台服务不提供绑定接口，无论传入什么 Intent 都直接返回 null，只能以 startService 方式使用 | `intent` 绑定请求 Intent | `IBinder?` 恒为 null（不支持绑定） | — |
| `onStartCommand`（新增） | 系统回调：先进入前台显示常驻通知，再返回 START_STICKY 保持驻留；各服务器本体由 UI 经 `ServerRegistry` 启停，服务只负责在有服务运行时保活进程 | `intent`/`flags`/`startId` 系统回调参数 | `Int` START_STICKY；副作用：经 `startInForeground` 进入前台 | — |
| `startInForeground`（新增） | 进入前台：构建常驻通知，Android 10（API 29）及以上按 dataSync 前台服务类型 startForeground，旧版本直接以通知 id 启动 | 无参；读取系统版本 `Build.VERSION.SDK_INT` | 无返回；副作用：以 `NOTIF_ID` 与 `buildNotification` 的通知启动前台服务 | — |
| `buildNotification`（新增） | 构建前台常驻通知：点击回到 MainActivity，检查 `ServerRegistry` 中 TFTP/HTTP/MQTT broker 运行状态拼出"运行中: …"文案（全无则显示"调试服务运行中"），设为不可清除 | 无参；读取 `ServerRegistry` 的三个服务器运行状态 | `Notification` 常驻通知（内容列出运行中的服务） | — |
| `start`（新增） | 伴生对象便捷方法：构造指向 `DebugServerService` 的 Intent 并以 startForegroundService 启动前台服务 | `context` 任意上下文 | 无返回；副作用：启动 `DebugServerService` 前台服务 | — |
| `BrokerScreen`（新增） | MQTT broker 页面：显示运行状态与本机 IP 连接地址，提供端口输入（仅数字、运行中禁用，无效时默认 1883）与启动/停止按钮，以及已连接客户端、最近 20 条消息、最近 15 条运行日志卡片 | `vm` `BrokerViewModel`（默认经 `Factory` 创建）；读取 `NetUtil.localIpv4Addresses()` 本机 IP | 无返回；渲染 broker 页面：状态文本、端口输入与启动/停止按钮、客户端/消息/运行日志卡片 | — |
| `setPort`（新增） | 保存用户修改的 broker 监听端口：在 viewModel 协程里经 `SettingsRepository.setBrokerPort` 写入 SharedPreferences 持久化 | `port` broker 监听端口 | 无返回；副作用：持久化 broker 端口设置 | — |
| `start`（新增） | 启动嵌入式 broker：先持久化端口，再经 `BrokerManager.start` 在指定端口启动 Moquette broker，成功时拉起 `DebugServerService` 前台服务保活 | `port` 监听端口（界面无效输入时默认 1883） | 无返回；副作用：写端口设置、启动 broker、启动前台服务 | — |
| `stop`（新增） | 停止嵌入式 MQTT broker：直接委托 `BrokerManager.stop` 完成实际停止与状态更新 | 无参 | 无返回；副作用：停止 broker 并更新其状态 | — |
| `create`（新增） | ViewModelProvider.Factory 的创建方法：用 App 单例持有的 `SettingsRepository` 构造 `BrokerViewModel` 实例返回 | `modelClass` ViewModel 类型；读取 `DebugAssistApp.get().settings` | 新建的 `BrokerViewModel` 实例（强转为 `T`） | — |
| `TerminalView`（新增） | 通用终端组件：LazyColumn 按行渲染输出（OUTPUT/ECHO/SYSTEM/ERROR 四种配色、等宽字体）并在新行到达时自动滚动到底部；底部单行输入框在启用时接收命令，按发送键回调 onSend 并清空输入 | lines 终端行列表（TerminalLine，含文本与种类，来自 SSH/Telnet 会话的行流）、inputEnabled 是否允许输入、placeholder 输入框提示文案、modifier 布局修饰符 | 无返回；渲染终端输出列表与命令输入框，经 onSend 回调把用户输入的命令字符串交给调用方发送 | — |
| `StatusBar`（新增） | 通用顶部状态条组件：用 surfaceVariant 底色的 Surface 包一行 Text，横向填满并留白，显示传入的状态文本（如连接状态、网关型号与端口信息） | text 要显示的状态文案（String）；modifier 布局修饰符 | 无返回；渲染一行状态文本 | — |
| `FilesScreen`（新增） | 文件服务页：显示本机 IP，两张卡片分别管理 TFTP（默认 UDP 1069）与 HTTP 文件服务（默认 8080）——运行中可停止，停止时可编辑根目录与端口（只留数字）后启动，卡片底部用 LogBox 展示各自最近日志 | 无参；收集 vm（FilesViewModel）的 tftp/http 日志、运行状态、根目录、端口 StateFlow，本机 IP 来自 NetUtil.localIpv4Addresses() | 无返回；渲染 TFTP/HTTP 配置卡片、启动/停止按钮与日志框，点击时调用 vm.startTftp/stopTftp/startHttp/stopHttp | — |
| `LogBox`（新增） | 日志小卡片：取日志列表最后 8 条在 Card 内逐行等宽显示，为空时显示「（暂无日志）」；刻意用普通 Column 而非 LazyColumn，避免嵌套在可滚动列里因无限高度测量而崩溃 | logs 日志字符串列表（来自 TFTP/HTTP 服务器的 logs StateFlow） | 无返回；渲染最近 8 条日志文本 | — |
| `defaultRoot`（新增） | 返回文件服务的默认根目录：优先取应用外部私有目录（getExternalFilesDir）的绝对路径，取不到时回退应用内部 filesDir，作为 TFTP/HTTP 根目录初始值 | 无参；通过 DebugAssistApp.get() 取应用 Context | 返回默认根目录绝对路径 String | — |
| `setTftpRoot`（新增） | 把传入的 TFTP 根目录路径异步写入设置仓库（DataStore 键 TFTP_ROOT），供下次启动 TFTP 服务时使用 | path 新的 TFTP 根目录路径（String） | 返回 viewModelScope 启动的协程 Job；副作用：经 settings.setTftpRoot 持久化到 DataStore | — |
| `setTftpPort`（新增） | 把传入的 TFTP 监听端口异步写入设置仓库（DataStore 键 TFTP_PORT，默认 1069），供启动 TFTP 服务时使用 | port TFTP UDP 端口号（Int） | 返回协程 Job；副作用：经 settings.setTftpPort 持久化到 DataStore | — |
| `setHttpRoot`（新增） | 把传入的 HTTP 文件服务根目录路径异步写入设置仓库（DataStore 键 HTTP_ROOT），供启动 HTTP 服务时使用 | path 新的 HTTP 根目录路径（String） | 返回协程 Job；副作用：经 settings.setHttpRoot 持久化到 DataStore | — |
| `setHttpPort`（新增） | 把传入的 HTTP 文件服务监听端口异步写入设置仓库（DataStore 键 HTTP_PORT，默认 8080） | port HTTP TCP 端口号（Int） | 返回协程 Job；副作用：经 settings.setHttpPort 持久化到 DataStore | — |
| `startTftp`（新增） | 启动 TFTP 服务：已在运行则返回；先持久化根目录与端口，再以根目录和端口构造 SimpleTftpServer 并 start，成功则登记 ServerRegistry、置运行状态、收集服务器日志并拉起前台服务，失败则把日志写入 tftpLogs | root 根目录路径（String）、port UDP 端口（Int，UI 缺省 1069） | 无返回（Unit）；副作用：启动 UDP TFTP 服务器、更新 tftpRunning/tftpLogs、写设置、登记 ServerRegistry 与 DebugServerService 前台服务 | — |
| `stopTftp`（新增） | 停止 TFTP 服务：调用当前服务器的 stop 并把其最终日志写入 tftpLogs，清空本 VM 与 ServerRegistry 中的服务器引用，置 tftpRunning 为 false | 无参；读取成员 tftpServer（当前 SimpleTftpServer 实例） | 无返回（Unit）；副作用：停止 UDP 服务、更新 tftpRunning/tftpLogs、清空 ServerRegistry 登记 | — |
| `startHttp`（新增） | 启动 HTTP 文件服务：已在运行则返回；先持久化配置，根目录创建失败则记日志返回；否则构造 FileServerHttpd 并 start，成功登记 ServerRegistry、收集日志、拉起前台服务，异常记录启动失败原因 | root 根目录路径（String，不存在会尝试 mkdirs）、port TCP 端口（Int，UI 缺省 8080） | 无返回（Unit）；副作用：启动 HTTP 服务器、更新 httpRunning/httpLogs、写设置、登记 ServerRegistry 与前台服务 | — |
| `stopHttp`（新增） | 停止 HTTP 文件服务：调用当前 FileServerHttpd 的 stop，清空本 VM 与 ServerRegistry 中的服务器引用，置 httpRunning 为 false | 无参；读取成员 httpServer（当前 FileServerHttpd 实例） | 无返回（Unit）；副作用：停止 HTTP 服务器、更新 httpRunning、清空 ServerRegistry 登记 | — |
| `create`（新增） | ViewModelProvider.Factory 的创建方法：用应用级单例的 settings（SettingsRepository）构造并返回 FilesViewModel | modelClass 请求的 ViewModel 类（Class<T>）；依赖 DebugAssistApp.get().settings 单例 | 返回新建的 FilesViewModel（转型为 T） | — |
| `GatewayDetailScreen`（新增） | 网关工具页主页：以 ip 为 key 建 ViewModel，首次进入自动一键连接；状态栏显示连接状态与心跳发现的型号、OTA、HTTP/MQTT 端口，按 GwType 决定页签（ZIGBEE 五个、PLC 三个、GENERIC 两个）并切换渲染 | ip 网关 IP（String）、type 网关类型（GwType，来自扫描/路由参数）；连接状态与网关信息来自 vm.terminalState/gwInfo | 无返回；渲染状态栏、页签与各工具子页，首次进入经 vm.connectTerminal 自动连接 | — |
| `TerminalTab`（新增） | 终端子页：顶部「重连」按钮调用 connectTerminal，下方用 TerminalView 渲染 SSH/Telnet 终端输出，仅在已连接（SSH/Telnet 状态为 CONNECTED）时启用输入，用户命令经 sendCommand 下发 | vm 网关详情 ViewModel；收集 vm.terminalLines（终端行）与 vm.terminalState（连接状态） | 无返回；渲染重连按钮与终端视图，用户输入经 vm.sendCommand 发往网关 | — |
| `IpkTab`（新增） | IPK 管理子页：可刷新包列表、经系统文件选择器安装本地 IPK（选中后先复制到 cacheDir 再上传）、按包名或在列表中卸载，busy 时禁用按钮；下方显示最近 8 条操作日志与已安装包（名称、版本）列表 | vm 网关详情 ViewModel；收集 vm.ipkPackages/ipkLogs/busy；文件选择器以 */* 类型启动 | 无返回；渲染操作按钮、日志卡片与包列表，触发 vm.listInstalledPackages/removePackage/installPackage | — |
| `fileNameOf`（新增） | 从内容 URI 解析所选文件名：默认返回 package.ipk，经 ContentResolver 查询 OpenableColumns 的 DISPLAY_NAME 列，查到则返回实际显示名，供缓存副本命名与 SFTP 上传使用 | uri 文件选择器返回的内容 URI（Uri）；context 用于访问 ContentResolver 的 Context | 返回文件名字符串（查询不到时为默认值 package.ipk） | — |
| `LogTab`（新增） | 实时日志子页：日志命令输入框（默认 logread -f，可改 dmesg -w 等自定义，输入即调 setLogSource），「开始拉取」「停止」「保存日志」按钮分别触发 startLog/stopLog/saveLogs，保存后显示目标路径；下方只读 TerminalView 实时显示日志输出 | vm 网关详情 ViewModel；收集 vm.terminalLines/logSource/logSaving/savedPath | 无返回；渲染命令输入框、控制按钮与日志输出区，操作经 vm 对应方法下发 | — |
| `WebTab`（新增） | Web 管理子页：拼出 http://网关IP:httpPort 的地址，展示 URL 与「系统浏览器」按钮（ACTION_VIEW 打开外部浏览器），提示默认账号 admin/87654321，并用 AndroidView 内嵌启用 JavaScript 与 DOM 存储的 WebView 加载网关管理页 | vm 网关详情 ViewModel；读取 vm.ip 与 vm.httpPort()；LocalContext 用于启动浏览器与创建 WebView | 无返回；渲染 URL 文本、跳转按钮与内嵌 WebView 页面 | — |
| `MqttTab`（新增） | 网关 MQTT 子页：显示连接状态并可连接/断开（未连接时「连接网关 MQTT」调 connectMqtt）；连接后可订阅 Topic（默认 #，可带 QoS）、发布消息（QoS 1），倒序展示最近 20 条收发消息与最近 5 条日志 | vm 网关详情 ViewModel；收集 vm.mqtt 的 state/messages/logs；订阅与发布的 Topic、payload 来自输入框（rememberSaveable 保存） | 无返回；渲染状态文本、连接/断开与订阅/发布按钮、消息卡片和日志卡片，操作经 vm.mqtt 的 subscribe/publish/disconnect 下发 | — |
| `defaultUser`（新增） | 返回网关默认登录用户名：按已知平台缺省值，PLC 与其他类型两个分支均返回 root；未保存过该设备凭据时作为初始用户名用于自动连接 | 无参；读取构造时的成员 type（GwType 网关类型） | 返回默认用户名字符串 root | — |
| `defaultPassword`（新增） | 返回网关默认登录密码：PLC 网关为 1234321，其他类型为 admin；未保存过该设备凭据时作为初始密码用于自动连接 | 无参；读取成员 type（GwType 网关类型） | 返回默认密码字符串（PLC 为 1234321，其余为 admin） | — |
| `sshPort`（新增） | 返回该网关 SSH 终端使用的端口号：本版固定为 22，不随设备类型或心跳信息变化，供 SSH 连接使用 | 无参 | 返回 Int 22 | — |
| `telnetPort`（新增） | 返回该网关 Telnet 终端使用的端口号：本版固定为 23，PLC 网关走 Telnet 时即用此端口连接 | 无参 | 返回 Int 23 | — |
| `httpPort`（新增） | 返回网关 HTTP 管理页端口：初始默认 8080，若 UDP 心跳发现拿到网关上报的 httpPort 则被更新，Web 页签用它拼 URL | 无参；读取私有成员 httpPort（初始 8080，可被 GatewayInfo 更新） | 返回 Int 端口号（默认 8080） | — |
| `mqttPort`（新增） | 返回网关 MQTT broker 端口：初始默认 1883，若 UDP 心跳发现上报了 mqttPort 则被更新，MQTT 子页连接与状态展示都用它 | 无参；读取私有成员 mqttPort（初始 1883，可被 GatewayInfo 更新） | 返回 Int 端口号（默认 1883） | — |
| `connectTerminal`（新增） | 一键连接网关终端：已有连接协程则返回；先等 UDP 心跳发现最多 4 秒取回型号与 HTTP/MQTT 端口，再取已存凭据（无则用默认值），PLC 走 Telnet 并延时自动发送账号密码，其余走 SSH，成功后保存凭据 | 无参；读取成员 ip/type、GatewayDiscovery、ssh/telnet 会话管理器与 settings.deviceCred(ip)（DataStore 按设备凭据） | 无返回（Unit）；副作用：启动发现并更新 gwInfo 与端口成员、发起 Telnet 或 SSH 连接、发送登录凭据、经 saveDeviceCred 持久化 | — |
| `sendCommand`（新增） | 向网关下发一行终端命令：按设备类型选通道，PLC 走 Telnet 会话 send，其他类型走 SSH 会话 send，输出回显到终端行列表 | cmd 要执行的命令字符串（来自终端输入框） | 无返回（Unit）；副作用：经 telnet.send 或 ssh.send 把命令发往网关 | — |
| `ipkLog`（新增） | 追加一条 IPK 操作日志：用 HH:mm:ss 时间戳给消息加前缀后接到 ipkLogs 列表尾部，超过 300 条时只保留最后 300 条，防止列表无限增长 | msg 日志内容字符串 | 无返回（Unit）；副作用：更新 _ipkLogs StateFlow（时间戳前缀、截断至 300 条） | — |
| `listInstalledPackages`（新增） | 拉取网关已安装 IPK 包列表：置 busy 后经 SSH 执行 opkg list-installed，按行解析出包名与版本（按「 - 」拆分）写入 ipkPackages，并记录包数量或失败日志，结束复位 busy | 无参；依赖已连接的 SSH 会话（成员 ssh） | 无返回（Unit）；副作用：在网关执行 opkg 命令，更新 ipkPackages/ipkLogs/busy | — |
| `removePackage`（新增） | 卸载网关上的 IPK 包：置 busy 后经 SSH 执行 opkg remove <包名>，把命令输出（为空则用完成提示）写入 IPK 日志，异常记录失败原因，结束复位 busy | pkg 要卸载的包名（String，来自输入框或包列表项） | 无返回（Unit）；副作用：在网关执行 opkg remove，更新 ipkLogs/busy | — |
| `installPackage`（新增） | 安装本地 IPK：置 busy 后先经 SFTP 把文件上传到网关 /tmp/<文件名>，再经 SSH 执行 opkg install 该远程路径，上传与安装输出写入 IPK 日志，异常记录失败原因，结束复位 busy | localFile 本地 IPK 文件（File，来自文件选择器复制到 cacheDir 的副本） | 无返回（Unit）；副作用：sftpPut 上传、网关执行 opkg install，更新 ipkLogs/busy | — |
| `setLogSource`（新增） | 更新实时日志的拉取命令：把传入命令写入 _logSource StateFlow（默认 logread -f），后续 startLog 按它发送 | cmd 日志命令字符串（如 logread -f、dmesg -w） | 无返回（Unit）；副作用：更新 logSource StateFlow | — |
| `startLog`（新增） | 开始拉取网关实时日志：把当前 logSource 命令（默认 logread -f）按设备类型经 Telnet 或 SSH 会话发送，使终端开始持续输出日志 | 无参；读取 _logSource 当前值与成员 type、telnet/ssh 会话 | 无返回（Unit）；副作用：向网关发送日志跟踪命令，输出进入 terminalLines | — |
| `stopLog`（新增） | 停止日志拉取：按设备类型经 Telnet 或 SSH 会话发送原始 Ctrl-C 字符（0x03），中断正在 tail 的 logread -f 等命令 | 无参；读取成员 type 与 telnet/ssh 会话 | 无返回（Unit）；副作用：经 sendRaw 向网关发送 Ctrl-C | — |
| `saveLogs`（新增） | 保存终端日志为文件：在应用外部 logs 目录按 gateway_<IP>_<时间戳>.log 建文件，把 Telnet 或 SSH 会话行按「[时间] 文本」拼接写入，成功记录路径、失败置空并复位 logSaving | 无参；读取成员 ip/type 与 telnet/ssh 的 lines（含时间戳的终端行），目录取自 DebugAssistApp.get() | 无返回（Unit）；副作用：写出 .log 文件、更新 savedPath/logSaving | — |
| `connectMqtt`（新增） | 连接网关 MQTT broker：用当前网关 IP 与 mqttPort（默认 1883，可被心跳更新）且不带用户名密码调用 MqttClientWrapper.connect | 无参；读取成员 ip 与 mqttPort | 无返回（Unit）；副作用：发起 MQTT 连接，连接状态与消息经 mqtt 的 StateFlow 更新 | — |
| `onCleared`（新增） | ViewModel 销毁回调：先停止该网关的 UDP 心跳发现（关闭 socket 与监听线程），再调用父类清理逻辑 | 无参；读取成员 discovery（GatewayDiscovery 实例） | 无返回（Unit）；副作用：停止 UDP 心跳监听并释放其资源 | — |
| `create`（新增） | ViewModelProvider.Factory 的创建方法：按捕获的 ip 与 type、用应用级 settings 单例构造并返回 GatewayDetailViewModel，保证每个网关 IP 一份独立 ViewModel | modelClass 请求的 ViewModel 类；Factory 实例持有 ip（String）、type（GwType），settings 来自 DebugAssistApp.get() | 返回新建的 GatewayDetailViewModel（转型为 T） | — |
| `GatewayScreen`（新增） | 网关扫描主页：显示本机 IP 与扫描按钮（无网络时禁用），扫描中显示进度条与百分比并可停止；完成后列出设备卡片，无结果时提示检查网段与 SSH/Telnet/HTTP/MQTT 端口；点卡片回调 onOpenDevice 进入工具页 | onOpenDevice 点击设备回调（参数 ip 与 GwType）；vm 为 GatewayViewModel，收集 scanState/devices/progress/localIp | 无返回；渲染扫描控制区、进度与设备列表，点击触发 vm.startScan/stopScan 或 onOpenDevice | — |
| `DeviceCard`（新增） | 单个扫描结果卡片：显示设备 IP（等宽字体）与设备类型标签，按开放端口逐个渲染「标签:端口」AssistChip（如 SSH:22），底部提示「点击进入工具页」，整卡可点击触发 onOpen | device 扫描到的设备（ScannedDevice：ip、deviceType、openPorts、gwType）；onOpen 点击回调 | 无返回；渲染设备卡片，点击时回调 onOpen | — |
| `startScan`（新增） | 启动局域网扫描：本机 IP 为空时先用 NetUtil.localIpv4Addresses 补取，仍为空（无网络）则返回；否则在协程里调用 LanScanner.scan 扫描本机所在 /24 网段 | 无参；读取 _localIp 当前值，目标网段由本机 IPv4 推出 | 无返回（Unit）；副作用：保存 scanJob、启动端口扫描并更新扫描状态/设备列表/进度 | — |
| `stopScan`（新增） | 停止正在进行的局域网扫描：先调 scanner.cancel 置取消标志，再取消 scanJob 协程 | 无参；读取成员 scanner 与 scanJob | 无返回（Unit）；副作用：中断扫描（取消标志加协程取消） | — |
| `create`（新增） | ViewModelProvider.Factory 的创建方法：直接构造并返回不带外部依赖的 GatewayViewModel（其内部自建 LanScanner） | modelClass 请求的 ViewModel 类（Class<T>） | 返回新建的 GatewayViewModel（转型为 T） | — |
| `MqttClientScreen`（新增） | 独立 MQTT 客户端页：连接卡片填主机/端口（默认 1883）/可选账号并预填最近历史；订阅卡片支持通配 Topic、QoS 选择、退订与历史 Topic 芯片；发布卡片填 Topic/Payload/QoS；底部倒序展示最近 30 条收发消息 | vm 为 MqttClientViewModel（经 Factory 用 settings 单例创建）；收集 state/messages/subscriptions/history/topics，history 与 topics 来自 DataStore 的连接历史与常用 Topic | 无返回；渲染状态文本、连接/订阅/发布表单与消息列表，操作经 vm.connect/subscribe/unsubscribe/publish/disconnect 下发 | — |
| `StatusBarText`（新增） | 极简状态文本组件：以 labelMedium 排版渲染一行传入的状态文字，用于 MQTT 客户端页顶部显示连接状态 | text 状态文案字符串 | 无返回；渲染一行状态文本 | — |
| `QosSelector`（新增） | QoS 等级选择组件：横向排一排 Q0/Q1/Q2 三个 FilterChip，当前选中项高亮，点击某项经 onPick 回传对应等级（0–2），enabled 控制整体可否点选 | qos 当前选中的 QoS 等级（Int 0–2）；enabled 是否可点选（Boolean）；onPick 选中回调（参数为 0–2 的 Int） | 无返回；渲染三个 QoS 芯片并经 onPick 回传所选等级 | — |
| `MessageRow`（新增） | 渲染单条 MQTT 消息卡片：按收发方向标注箭头与主题，显示时间、QoS 及保留标志 R，载荷以等宽字体最多展示前 300 字符 | m：`MqttMessageEvent` 消息事件（含方向、主题、载荷、QoS、retained、时间戳） | 无返回；渲染一条消息卡片（方向箭头、主题、时间与 QoS、R 保留标记、截断到 300 字符的载荷） | — |
| `connect`（新增） | 在协程中经 `wrapper.connect` 连接 MQTT broker，用户名或密码为空白时按 null（匿名）处理，并把主机、端口、用户名追加进 MQTT 连接历史 | host：broker 地址；port：broker 端口；user/password：登录凭据，空白时传 null | 无返回；副作用：建立 MQTT 连接，`settings.addMqttHistory` 写入连接历史（DataStore） | — |
| `subscribe`（新增） | 在协程中调用 `wrapper.subscribe` 以指定 QoS 订阅主题，并把该主题写入 MQTT 主题历史供界面下次复用 | topic：要订阅的主题名；qos：服务质量等级（0/1/2） | 无返回；副作用：向 broker 发送 SUBSCRIBE，`settings.addMqttTopic` 记录主题历史 | — |
| `unsubscribe`（新增） | 单行透传：调用 `wrapper.unsubscribe`，向 broker 发送 UNSUBSCRIBE 取消对指定主题的订阅 | topic：要取消订阅的主题名 | 无返回；副作用：发出 UNSUBSCRIBE，wrapper 更新订阅列表与日志 | — |
| `publish`（新增） | 单行透传：调用 `wrapper.publish` 把消息发布到指定主题，服务质量等级由调用方指定 | topic：目标主题；payload：消息载荷；qos：服务质量等级 | 无返回；副作用：向 broker 发送 PUBLISH 报文 | — |
| `disconnect`（新增） | 单行透传：调用 `wrapper.disconnect` 断开与 MQTT broker 的连接并复位客户端状态 | 无参；使用 wrapper 内已建立的 MQTT 连接 | 无返回；副作用：断开连接，状态回为未连接 | — |
| `create`（新增） | 工厂创建方法：以应用单例 `DebugAssistApp.get().settings` 构造 `MqttClientViewModel` 并强转返回 | modelClass：请求的 ViewModel 类（未做类型匹配校验，直接强转） | 返回 `MqttClientViewModel` 实例（强转为 T） | — |
| `AppScaffold`（新增） | 应用主框架：底部导航栏按 `Dest` 枚举渲染页签并处理选中态与导航，`NavHost` 注册网关列表、网关详情（ip/type 参数）、文件服务、MQTT 客户端、broker 及预填 host/port 的 SSH、Telnet 路由 | 无参；读取 `Dest` 导航目的地枚举 | 无返回；渲染带底部导航的 NavHost 主界面，页面间经路由参数（ip、type、host、port）传值 | — |
| `SshScreen`（新增） | SSH 终端页：渲染连接状态栏与主机/端口/用户名/密码表单，从网关扫描进入时加载已存凭据并首次自动连接（一键连接），连接后经 `TerminalView` 收发命令并显示最近连接历史 | prefillHost/prefillPort：来自网关详情的路由预填参数（默认端口 22）；读取 `SshViewModel` 的 state/lines/history/savedCred | 无返回；渲染状态栏、连接表单、断开按钮与交互终端；触发 loadCred/connect/send/disconnect | — |
| `loadCred`（新增） | 按主机读取设备保存的登录凭据：主机非空时在协程中取 `settings.deviceCred(host)` 流的首值写入 `_savedCred`，供自动填充与一键连接 | host：设备 IP/主机名；数据来自 `SettingsRepository.deviceCred`（DataStore 流） | 无返回；副作用：更新 `_savedCred` StateFlow | — |
| `connect`（新增） | 在协程中经 `SshSessionManager.connect` 建立 SSH 会话，状态变为已连接时把主机/端口/用户名记入 SSH 历史并保存该设备凭据 | host：目标主机；port：SSH 端口；user/password：登录凭据 | 无返回；副作用：建立 SSH 连接；连接成功时 `addSshHistory` 记历史、`saveDeviceCred` 存凭据 | — |
| `send`（新增） | 在协程中把终端输入的命令经 `manager.send` 写入已建立的 SSH 会话，输出由 lines 流回显到终端 | command：用户在终端输入的命令文本；依赖已建立的 SSH 会话 | 无返回；副作用：命令写入 SSH shell 通道，回显经 lines 流刷新 | — |
| `disconnect`（新增） | 在协程中调用 `manager.disconnect` 断开 SSH 会话并清理 shell 通道与读取线程 | 无参；使用 manager 持有的当前 SSH 会话 | 无返回；副作用：关闭 SSH 会话，状态回为未连接 | — |
| `create`（新增） | 工厂创建方法：以应用单例 `DebugAssistApp.get().settings` 构造 `SshViewModel` 并强转返回 | modelClass：请求的 ViewModel 类 | 返回 `SshViewModel` 实例（强转为 T） | — |
| `TelnetScreen`（新增） | Telnet 终端页：渲染连接状态栏与主机/端口表单，从网关扫描进入时读取已存凭据自动连接并配合交互式登录，连接后经 `TerminalView` 收发命令并显示最近历史 | prefillHost/prefillPort：路由预填参数（默认端口 23）；读取 `TelnetViewModel` 的 state/lines/history/savedCred | 无返回；渲染状态栏、连接表单、断开按钮与交互终端；触发 loadCred/connect/send/disconnect | — |
| `loadCred`（新增） | 按主机读取设备保存的凭据：主机非空时在协程中取 `settings.deviceCred(host)` 流首值写入 `_savedCred`，供自动填充与自动登录 | host：设备 IP/主机名；数据来自 `SettingsRepository.deviceCred`（DataStore 流） | 无返回；副作用：更新 `_savedCred` StateFlow | — |
| `connect`（新增） | 在协程中经 `manager.connect` 建立 Telnet 连接，成功后记录历史；若提供用户名则保存设备凭据并延时发送用户名密码完成交互式自动登录 | host：目标主机；port：Telnet 端口；user/password：登录凭据（可空，默认空串） | 无返回；副作用：建立连接、`addTelnetHistory` 记历史、`saveDeviceCred` 存凭据、触发 `autoLogin` | — |
| `autoLogin`（新增） | 交互式自动登录：延时 1 秒发送用户名，再延时 0.8 秒，密码非空时发送密码，喂给网关的 login/password 提示符 | user：用户名；password：密码（可空）；依赖已连接的 Telnet 会话 | 无返回（suspend）；副作用：按延时经 `manager.send` 发送用户名与密码 | — |
| `send`（新增） | 在协程中把终端输入的命令经 `manager.send` 写入已建立的 Telnet 会话，输出由 lines 流回显到终端 | command：用户输入的命令文本；依赖已建立的 Telnet 会话 | 无返回；副作用：命令写入 Telnet 连接，回显经 lines 流刷新 | — |
| `disconnect`（新增） | 在协程中调用 `manager.disconnect` 断开 Telnet 连接并清理读取线程 | 无参；使用 manager 持有的当前 Telnet 连接 | 无返回；副作用：关闭连接，状态回为未连接 | — |
| `create`（新增） | 工厂创建方法：以应用单例 `DebugAssistApp.get().settings` 构造 `TelnetViewModel` 并强转返回 | modelClass：请求的 ViewModel 类 | 返回 `TelnetViewModel` 实例（强转为 T） | — |
| `DebugAssistTheme`（新增） | 应用全局主题：Android 12 及以上按深浅色使用系统动态取色，低版本回退到预置 `DarkColors`/`LightColors` 配色，并用 MaterialTheme 包裹内容 | darkTheme：是否深色模式（默认取系统设置）；content：子级 Composable；读取系统 SDK 版本与当前 context | 无返回；以 `MaterialTheme` 应用选定配色渲染全部界面 | — |
| `strip`（新增） | 依次按预置正则删除文本中的 OSC、CSI 转义序列、杂散转义与孤立 ESC 字符，把终端原始输出清洗成可显示的纯文本 | text：含 ANSI 转义序列的终端原始输出 | 返回去除 ANSI 转义序列后的 `String` | — |
| `normalizeNewlines`（新增） | 把文本中的 CRLF 与孤立 CR 统一替换为 LF，保证终端输出按行渲染时换行一致 | text：终端输出文本 | 返回换行统一为 LF 的 `String` | — |
| `localIpv4Addresses`（新增） | 遍历系统网络接口枚举本机 IPv4 地址：跳过未启用、回环接口与回环地址，按地址字节长度过滤，去重后返回，供文件服务与 broker 页展示访问地址 | 无参；读取系统 `NetworkInterface` 网络接口信息 | 返回本机 IPv4 地址 `List<String>`（去重）；异常时返回已收集部分（可能为空列表） | — |
| `isPortValid`（新增） | 校验端口号是否落在 1 到 65535 的合法区间内，供各页面端口输入校验使用 | port：待校验的端口号 | 返回 `Boolean`，端口在 1..65535 内为 true | — |

<a id="commit-002"></a>

### 2. `e066672` feat: 日志双模式（rex 运行日志/启动日志）+ exec-stdin 文件传输

**时间**：2026-12-11 13:44:06 +0800　**作者**：atlantz　**变更规模**：3 个文件，+233 / −20 行

#### 2.1 提交更改描述

日志 Tab 此前只能手输日志命令拉取输出，本次提交将其重构为双模式：「rex 运行日志」模式进入页面即经 SSH 执行 `ls -l` 列出网关 `/var/log/rex*` 日志文件（按名称倒序、解析大小与修改时间），以 Chip 供选择，可对选中文件 `tail -f` 实时查看或经 exec `cat` 下载到手机外部存储；「启动日志」模式通过重启 `/etc/init.d/zigbee_bridge` 捕获最完整的启动日志，界面用红色警示文案和 `AlertDialog` 二次确认提示该操作会重置网关的 MQTT 连接信息。文件传输方面，因网关 dropbear 未启用 SFTP subsystem，IPK 安装包上传由 `sftpPut` 改为 exec 通道 stdin 流式写入（`cat >`，新增 `execWithStdin`），远程文件下载改走 exec `cat` 捕获（新增 `fetchFile`），SFTP 下载保留为备选（新增 `sftpGet`）。提交正文还提及扫描卡片改点击进入详情、UDP 18899 心跳信息条生效，但本次 diff 实际改动集中在上述三个文件的日志与 SSH 文件传输逻辑。

#### 2.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/ssh/SshSessionManager.kt` | 48 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 78 | 19 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 107 | 1 |

#### 2.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `sftpGet` | `net/ssh/SshSessionManager.kt:211` |
| 新增 | `execWithStdin` | `net/ssh/SshSessionManager.kt:224` |
| 新增 | `fetchFile` | `net/ssh/SshSessionManager.kt:242` |
| 新增 | `setLogMode` | `ui/gateway/GatewayDetailViewModel.kt:247` |
| 新增 | `listRexLogs` | `ui/gateway/GatewayDetailViewModel.kt:252` |
| 新增 | `selectRexFile` | `ui/gateway/GatewayDetailViewModel.kt:283` |
| 新增 | `tailRexLog` | `ui/gateway/GatewayDetailViewModel.kt:288` |
| 新增 | `downloadRexLog` | `ui/gateway/GatewayDetailViewModel.kt:296` |
| 新增 | `restartZigbeeAndCaptureLog` | `ui/gateway/GatewayDetailViewModel.kt:320` |
| 修改 | `LogTab` | `ui/gateway/GatewayDetailScreen.kt:224` |
| 修改 | `installPackage` | `ui/gateway/GatewayDetailViewModel.kt:171` |

#### 2.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `RexLogFile`（`path`/`sizeKb`/`mtime`，描述一个 `/var/log/rex*` 日志文件）与枚举 `LogMode`（`REX`/`STARTUP`）。
- `GatewayDetailViewModel` 新增成对状态属性 `_rexFiles`/`rexFiles`、`_selectedRex`/`selectedRex`、`_logMode`/`logMode`（`StateFlow`），承载 rex 日志列表、当前选中文件与日志模式。
- `SshSessionManager` 为三个新函数补充 KDoc 注释，说明 exec-stdin 适用于缺少 SFTP 子系统的 dropbear 设备。

#### 2.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `sftpGet`（新增） | 经 SSH SFTP 把远程文件下载到本地：校验已连接后新建 SFTP 客户端执行 `get`，完成后返回本地文件路径，作为无 exec 通道时的备选下载方式 | `remotePath`（远程文件绝对路径）、`localFile`（本地目标 `java.io.File`）；读取成员 `client`（已建立的 SSH 连接，未连接抛异常） | 返回本地文件路径 `String`；副作用：把远程文件内容写入 `localFile` | — |
| `execWithStdin`（新增） | 在 SSH exec 通道执行命令并把字节数据写入其 stdin（关闭输出流即向远端传 EOF），等待命令结束、合并 stdout 与 stderr 为 UTF-8 字符串返回；用于 dropbear 无 SFTP 子系统的网关上以 `cat >` 流式上传文件 | `command`（远程命令字符串，如 `cat > '/tmp/x.ipk'`）、`data`（写入命令 stdin 的字节内容，如安装包文件字节）；读取成员 `client`（已建立的 SSH 连接） | 返回命令 stdout+stderr 合并文本 `String`；副作用：在网关执行命令并完成 stdin 数据写入（文件落盘） | — |
| `fetchFile`（新增） | 不依赖 SFTP 下载远程文件：经 exec 执行 `cat '<remotePath>'`，等待结束后把输出流字节写入本地文件并返回其路径 | `remotePath`（远程文件绝对路径）、`localFile`（本地目标 `java.io.File`）；读取成员 `client`（已建立的 SSH 连接） | 返回本地文件路径 `String`；副作用：把 exec `cat` 捕获的远程文件内容写入 `localFile` | — |
| `setLogMode`（新增） | 切换日志 Tab 的模式（rex 运行日志或启动日志），直接把目标模式写入 `_logMode` 状态流供 UI 响应 | `mode`（目标日志模式 `LogMode`，来自页面 FilterChip 点击） | 无返回；更新 `_logMode` StateFlow 驱动日志 Tab 在两种模式界面间切换 | — |
| `listRexLogs`（新增） | 列出网关 rex 运行日志文件：经 SSH 执行 `ls -l --block-size=K /var/log/rex*`，按 busybox `ls -l` 输出解析出文件名、大小（KB）与修改时间构造 `RexLogFile` 列表并按路径倒序，写入 `_rexFiles`；列表非空且当前未选中时默认选中第一个文件 | 无参；读取已建立的 SSH 会话 `ssh`（执行 `ls -l` 命令） | 无返回；更新 `_rexFiles`（日志文件列表）与 `_selectedRex`（默认选中项），失败时经 `ipkLog` 记录错误，全程置位/复位 `_busy` | — |
| `selectRexFile`（新增） | 记录用户在文件 Chip 中选中的 rex 日志文件路径，供后续实时查看与下载使用 | `path`（选中的日志文件远程绝对路径，来自 UI 文件 Chip 点击） | 无返回；更新 `_selectedRex` StateFlow | — |
| `tailRexLog`（新增） | 对选中的 rex 日志启动实时跟踪：按网关类型分流，PLC 网关经 telnet、其余经 SSH 发送 `tail -f <选中文件路径>`，输出实时进入终端日志区 | 无参；读取成员 `type`（当前网关类型）、`_selectedRex`（选中文件路径），使用已建立的 `telnet`/`ssh` 会话 | 无返回；副作用：向网关发送 `tail -f` 命令，日志持续输出到终端区 | — |
| `downloadRexLog`（新增） | 把选中的 rex 日志下载到手机：在应用外部 `logs` 目录（不可用时退回内部目录）按「原文件名_yyyyMMdd_HHmmss」创建本地文件，经 `ssh.fetchFile`（exec `cat`）拉取内容，并在 `_savedPath` 提示「已下载: 路径 (KB)」或失败原因 | 无参；读取 `_selectedRex`（选中文件路径）、应用 context（`DebugAssistApp.get()` 获取外部存储目录） | 无返回；更新 `_savedPath`（下载结果提示）与 `_logSaving`（下载中状态） | — |
| `restartZigbeeAndCaptureLog`（新增） | 捕获 zigbee 启动日志：仅当网关类型为 `GwType.ZIGBEE` 时，经 SSH 发送 `/etc/init.d/zigbee_bridge restart` 重启服务（会重置网关 MQTT 连接信息，UI 已要求确认），延时 3 秒后再发送 `tail -f /var/log/rex_gw_zbridge.log` 实时输出重启后的启动日志 | 无参；读取成员 `type`（网关类型，须为 `GwType.ZIGBEE`）、已建立的 `ssh` 会话 | 无返回；副作用：在网关执行服务重启与 `tail -f` 命令、启动日志进入终端区，更新 `_logSaving`，失败经 `ipkLog` 记录 | — |
| `LogTab`（修改） | 日志 Tab Composable 重构为双模式界面：顶部两个 FilterChip 切换「rex 运行日志/启动日志」并进入时经 `LaunchedEffect` 自动拉取文件列表；REX 模式渲染文件 Chip（前 3 个，显示文件名/时间/大小）与「实时查看/停止/下载」按钮；STARTUP 模式渲染红色警示文案（重启会重置网关 MQTT 连接信息），点击按钮弹出 `AlertDialog` 二次确认后调用 `restartZigbeeAndCaptureLog`；移除旧的自定义日志命令输入框与「开始拉取」按钮 | `vm`（`GatewayDetailViewModel`）；读取其 `terminalLines`/`logSaving`/`savedPath`/`logMode`/`rexFiles`/`selectedRex` 状态流 | 无返回；渲染模式切换 Chip、rex 文件选择器、操作按钮、启动日志警示与重启确认对话框及终端日志输出区 | — |
| `installPackage`（修改） | IPK 安装包上传通道由 SFTP（`sftpPut`）改为 exec 通道 stdin 流式写入：调用 `execWithStdin("cat > '<远程路径>'", 文件全部字节)`，适配网关 dropbear 无 SFTP subsystem 的情况；上传到 `/tmp/` 后执行 `opkg install` 的后续流程不变 | `localFile`（本地 IPK 安装包 `File`，读取其全部字节与大小） | 无返回；副作用：把安装包上传到网关 `/tmp/<文件名>` 并执行 `opkg install`，经 `ipkLog` 输出进度与安装输出，更新 `_busy` | — |

<a id="commit-003"></a>

### 3. `425cc25` feat: Web Tab 重构为原生网关概览页（HTTP API 直连）

**时间**：2026-12-11 13:53:14 +0800　**作者**：atlantz　**变更规模**：3 个文件，+313 / −27 行

#### 3.1 提交更改描述

本次提交把详情页的 Web Tab 从「内嵌 WebView 加载网关管理页」重构为原生网关概览页：逆向网关本地管理后端（Libuhttpd + Vue SPA，基路径 `/api/v1`）的 HTTP API，新增 `GatewayApiClient` 以 `HttpURLConnection` 直连，先 `POST /login` 用管理 Web 账号（出厂默认 admin/87654321，与 SSH 凭据独立）换取 token，后续请求经 `Authorization` 头鉴权，并聚合 `/gateway/basic-info`、`/gateway/version`、`/gateway/network`、`/device/list`、`/gateway/plugin/list` 五个接口组装概览数据。页面进入即自动拉取并提供「刷新」按钮，依次渲染网关信息卡（在线状态、型号、MAC、固件版本、设备总数与在线数）、Zigbee 网络参数卡、组件版本卡、插件卡（运行中/异常）与子设备列表卡（含在线/离线统计），各接口失败时对应部分降级为空而不阻断整体展示。对使用者的可见效果是无需再跳转系统浏览器或在网关登录页手输账号，即可在 App 内原生直读网关运行状态。

#### 3.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `net/gateway/GatewayApiClient.kt` | 149 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 134 | 27 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 30 | 0 |

#### 3.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `http` | `net/gateway/GatewayApiClient.kt:46` |
| 新增 | `ok` | `net/gateway/GatewayApiClient.kt:65` |
| 新增 | `login` | `net/gateway/GatewayApiClient.kt:72` |
| 新增 | `fetchOverview` | `net/gateway/GatewayApiClient.kt:85` |
| 新增 | `InfoLine` | `ui/gateway/GatewayDetailScreen.kt:459` |
| 新增 | `fetchOverview` | `ui/gateway/GatewayDetailViewModel.kt:82` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:329` |

#### 3.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增文件 `net/gateway/GatewayApiClient.kt`：新增类 `GatewayApiClient`（网关管理 API 客户端，构造参数 `host`/`httpPort`，`baseUrl` 为 `http://host:httpPort/api/v1`），新增成员 `username`/`password`（出厂默认 admin/87654321）、`token`、`baseUrl`。
- 新增数据模型 `GatewayOverview`（state/productKey/mac/version/deviceTotal/network/components/plugins/devices）及其嵌套数据类 `Component`（组件名+版本）、`Plugin`（名/版本/state）、`Device`（显示名/deviceName/productKey/online）。
- `GatewayDetailViewModel` 新增成员 `api`（`GatewayApiClient(ip, 8080)`，预置凭据）及成对状态属性 `_overview`/`overview`、`_overviewError`/`overviewError`、`_overviewLoading`/`overviewLoading`。
- `GatewayDetailScreen.kt` 文件级改动：分节注释由「Web」改为「网关概览（原生 HTTP API，替代 WebView）」，并新增相关 import。

#### 3.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `http`（新增） | 网关管理 API 的底层 HTTP 请求封装：用 `HttpURLConnection` 请求 `http://<host>:<httpPort>/api/v1<path>`，设 5 秒连接/15 秒读取超时与 JSON Content-Type，已有 token 时附加 `Authorization` 头，有请求体时写出其 UTF-8 字节，读取响应（2xx 取输入流、否则错误流）后断开连接并返回文本 | `method`（HTTP 方法字符串，如 GET/POST）、`path`（API 路径，拼接在 `baseUrl` 之后）、`body`（可选 JSON 请求体字符串，默认 null）；读取成员 `token`、`baseUrl`（由 host/httpPort 构成） | 返回响应体文本 `String`（成功为 `inputStream`、失败为 `errorStream` 内容，可能为空串）；副作用：向网关发起一次 HTTP 请求 | — |
| `ok`（新增） | 校验网关 API 响应是否业务成功：把响应文本解析为 `JSONObject`，仅当其 `code` 字段为 200 时返回该对象，解析失败或 code 非 200 一律返回 null | `text`（`http` 返回的响应文本） | 返回 `JSONObject?`（业务成功的响应 JSON，或 null） | — |
| `login`（新增） | 登录网关管理后端换取 token：传入凭据时先更新成员变量，`POST /login` 提交 `{"username":…,"password":…}` JSON，解析响应取 `data.token` 存入成员 `token` 供后续请求鉴权；响应无法解析、code 非 200（返回其 message）或未拿到 token 时返回相应错误文案 | `user`/`pass`（可选登录凭据，缺省使用成员 `username`/`password`，出厂默认 admin/87654321） | 返回 `String?`：成功为 null 且 token 已存入成员 `token`，失败为错误说明文案；副作用：向网关发送登录请求并保存 token | — |
| `fetchOverview`（新增） | 聚合五个网关 API 组装概览数据：无 token 先 `login()`，依次 GET `/gateway/basic-info`（state/产品 Key/MAC/固件版本）、`/gateway/version`（组件名与版本列表）、`/gateway/network`（PAN ID/信道/节点 ID/扩展 PAN ID/网络状态，滤除空值）、`/device/list`（显示名取 alias/productName/deviceName 依次回退、`status==1` 记为在线）、`/gateway/plugin/list`（插件名/版本/state），单个接口失败时对应部分置空后继续，汇总为 `GatewayOverview` 返回 | 无参；读取成员 `token`（为 null 时先调 `login()`）、`baseUrl` | 返回 `GatewayOverview`（网关状态、型号、MAC、固件版本、设备总数、Zigbee 网络参数、组件、插件、子设备列表）；副作用：向网关依次发出多个 HTTP GET 请求 | — |
| `InfoLine`（新增） | 概览卡片内的信息行 Composable：在一行内左右两端对齐地显示标签与等宽字体的值文本 | `label`（左侧标签文字，如「MAC」）、`value`（右侧值文字，如网关 MAC 地址） | 无返回；渲染一行「标签…值」两端对齐的 Row | — |
| `fetchOverview`（新增） | ViewModel 层拉取网关概览：在协程中置位 `_overviewLoading`、清空 `_overviewError`，调用 `api.fetchOverview()` 成功则把结果写入 `_overview`，异常时在 `_overviewError` 写入「获取失败: 原因（确认网关 Web 服务在 :8080）」，结束时复位加载状态 | 无参；读取成员 `api`（`GatewayApiClient`，指向当前网关 `ip` 与 HTTP 端口 8080） | 无返回；更新 `_overview`/`_overviewError`/`_overviewLoading` 状态流，驱动概览页渲染数据、错误提示与刷新按钮状态 | — |
| `WebTab`（修改） | Web Tab 由 WebView 内嵌网关管理页重构为原生概览页：进入时经 `LaunchedEffect` 自动调用 `vm.fetchOverview()`，可滚动列内依次渲染网关信息卡（`state==2` 显示「在线」、型号/MAC/固件版本/设备总数与在线数）、Zigbee 网络卡、组件版本卡、插件卡（`state==1` 显示「运行中」）、子设备列表卡（显示名/deviceName/productKey 与在线/离线标记及统计），顶部保留网关地址文本并新增「刷新」按钮；移除「系统浏览器」跳转、账号提示与 `AndroidView` WebView | `vm`（`GatewayDetailViewModel`）；读取其 `overview`/`overviewError`/`overviewLoading` 状态流及 `ip`、`httpPort()` | 无返回；渲染原生概览页五张卡片、错误文案与刷新按钮（加载中置灰） | — |

<a id="commit-004"></a>

### 4. `e280e65` feat: 概览页新增子设备日志卡（POST /api/v1/log/list）

**时间**：2026-12-11 14:01:14 +0800　**作者**：atlantz　**变更规模**：3 个文件，+136 / −0 行

#### 4.1 提交更改描述

本次提交在网关概览页（Web Tab）底部新增「子设备日志」卡：逆向 Vue 管理端日志模块得到 `POST /api/v1/log/list` 接口（无参数，网关直接返回其缓存的设备上报缓冲，内容含 motion 事件与电量/温度/模式等属性上报），`GatewayApiClient` 新增 `fetchDeviceLogs` 把响应 `data` 数组逐项解析为 `DeviceLogEntry`（time/level/deviceName/source/content）。界面提供「刷新」按钮手动拉取，按设备来源的 FilterChip 过滤（含「全部」），列表取过滤结果的最后 100 条倒序展示（最新在前），毫秒时间戳经 `formatLogTime` 本地化为「MM-dd HH:mm:ss」，空态分别提示点刷新拉取或当前过滤无日志。提交正文同时说明：`/log/download` 端点在当前固件上 404 未实现，日志文件下载仍走 SSH 的 rex 日志通道，故本卡只做在线查看。

#### 4.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 30 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 79 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 27 | 0 |

#### 4.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `fetchDeviceLogs` | `net/gateway/GatewayApiClient.kt:163` |
| 新增 | `formatLogTime` | `ui/gateway/GatewayDetailScreen.kt:533` |
| 新增 | `setLogSourceFilter` | `ui/gateway/GatewayDetailViewModel.kt:107` |
| 新增 | `fetchDeviceLogs` | `ui/gateway/GatewayDetailViewModel.kt:111` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:329` |

#### 4.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `DeviceLogEntry`（`timestampMs`/`level`/`deviceName`/`source`/`content`，对应 `POST /log/list` 返回的单条子设备日志）。
- `GatewayDetailViewModel` 新增成对状态属性 `_deviceLogs`/`deviceLogs`、`_deviceLogsLoading`/`deviceLogsLoading`、`_logSourceFilter`/`logSourceFilter`（null 表示不过滤）。
- `GatewayApiClient` 与 `GatewayDetailViewModel` 为新函数/成员补充注释，说明 `/log/list` 无参、网关返回全量日志缓冲及条目含义。

#### 4.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fetchDeviceLogs`（新增） | 经 `POST /log/list` 拉取网关缓存的子设备上报日志：无 token 先登录，响应经 `ok` 校验 code 为 200，解析 `data` 数组每项的 time（毫秒时间戳）/level/deviceName/source/content 构造 `DeviceLogEntry` 列表返回；响应不合法或无数据时返回空列表 | 无参；读取成员 `token`（为 null 时先调 `login()`） | 返回 `List<DeviceLogEntry>`（子设备日志：时间戳、级别、设备名、来源、内容）；副作用：向网关发出 `POST /log/list` 请求 | — |
| `formatLogTime`（新增） | 把子设备日志的毫秒时间戳格式化为本地显示文本「MM-dd HH:mm:ss」；时间戳为 0 或负数（缺失无效）时返回「?」 | `ms`（毫秒时间戳，来自 `DeviceLogEntry.timestampMs`） | 返回格式化时间字符串 `String`（无效时间戳时为「?」） | — |
| `setLogSourceFilter`（新增） | 设置子设备日志卡的来源过滤条件并写入状态流，null 表示不过滤（全部来源） | `source`（设备来源标识，来自日志卡 FilterChip 点击；null 表示全部） | 无返回；更新 `_logSourceFilter` StateFlow，驱动日志列表按 source 过滤重渲染 | — |
| `fetchDeviceLogs`（新增） | ViewModel 层拉取子设备日志：协程中置位 `_deviceLogsLoading` 后调用 `api.fetchDeviceLogs()`，结果写入 `_deviceLogs`；异常被静默忽略（界面无错误提示），结束时复位加载状态 | 无参；读取成员 `api`（`GatewayApiClient`，指向当前网关 ip 与 8080 端口） | 无返回；更新 `_deviceLogs`（日志列表）与 `_deviceLogsLoading`（拉取中状态）状态流 | — |
| `WebTab`（修改） | 概览页底部新增「子设备日志」卡：从 `vm` 收集日志列表、加载与过滤状态，由日志数据记忆化求出去重来源列表，渲染「全部」及前 3 个来源的 FilterChip（标签取 source 末 6 位）过滤；展示过滤后最后 100 条倒序（最新在前），每条渲染本地化时间（`formatLogTime`）、来源（空则显示 gateway，主色）与内容前 200 字符；卡头「刷新」按钮调用 `vm.fetchDeviceLogs()`（拉取中置灰），空态提示「点刷新拉取」或「当前过滤无日志」 | `vm`（`GatewayDetailViewModel`）；读取其 `deviceLogs`/`deviceLogsLoading`/`logSourceFilter` 状态流（及原有的 `overview`/`overviewError`/`overviewLoading`） | 无返回；渲染子设备日志卡（来源过滤 Chip、刷新按钮、日志条目列表、空态提示） | — |

<a id="commit-005"></a>

### 5. `9a5e5c6` fix: 子设备在线状态判断反转（与网关管理页 JS 语义对齐）

**时间**：2026-12-11 14:05:02 +0800　**作者**：atlantz　**变更规模**：1 个文件，+5 / −1 行

#### 5.1 提交更改描述

这是对上一提交概览页设备在线状态判断的修复：`/device/list` 返回的 `status` 字段语义经网关管理页前端 JS 源码确认为 0=在线、1=离线、大于等于 2 为未识别（管理页直接过滤不显示），而 App 此前误用 `status==1` 判为在线，导致在线/离线显示整体反转。本次在 `GatewayApiClient.fetchOverview` 解析设备列表时先取出 `status`（缺失按 -1），把 `status` 缺失或大于等于 2 的设备直接跳过、不进入设备列表（与管理页的过滤行为一致），仅 `status==0` 记为在线。修复后空调网关等 `status:0` 设备能正确显示在线，设备总数与网页端一致（23 台）。

#### 5.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 5 | 1 |

#### 5.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `fetchOverview` | `net/gateway/GatewayApiClient.kt:94` |

#### 5.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 5.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fetchOverview`（修改） | 修正子设备在线状态判断：`/device/list` 的 `status` 字段语义经网关管理页 JS 确认为 0=在线、1=离线、大于等于 2 未识别，原代码误把 `status==1` 当在线；现改为先读 `status`（缺失按 -1），缺失或大于等于 2 的设备直接跳过不进列表（对齐管理页过滤行为），`status==0` 记为在线，其余五个接口的聚合逻辑不变 | 无参；读取成员 `token`（为 null 时先调 `login()`）、`baseUrl`（由 host/httpPort 构成） | 返回 `GatewayOverview`（设备列表与 `deviceTotal` 按修正后的语义统计）；副作用：向网关依次发出多个 HTTP GET 请求 | — |

<a id="commit-006"></a>

### 6. `0ca96a9` feat: 网关数据库查看功能（/root 下 SQLite）

**时间**：2026-12-11 14:10:17 +0800　**作者**：atlantz　**变更规模**：2 个文件，+276 / −6 行

#### 6.1 提交更改描述

网关详情页新增「数据库」Tab（ZIGBEE/PLC/GENERIC 三类网关均加入该 Tab），用于现场查看网关 `/root` 目录下的 SQLite 数据库。进入 Tab 后经 SSH 执行 `ls -la /root/*.db /root/database*` 列出数据库文件（跳过 `-wal`/`-shm`），点击文件卡片通过 `ssh.fetchFile` 下载到手机缓存，再用 Android 内置 `SQLiteDatabase` 以只读方式打开；随后查 `sqlite_master` 列出带行数的表清单，点击表可浏览前 200 行，并提供自定义查询框且仅放行 `SELECT`/`PRAGMA`，防止写坏网关数据。提交正文记录真机验证结果：`gateway.db` 含 BaseInfo/BindInfo/ConfInfo/ModelMapperInfo/PluginConfInfo 五张表，ModelMapperInfo 的 26 行设备型号映射数据可正常渲染。同时 `onCleared` 中补充关闭本地打开的数据库句柄，避免 ViewModel 销毁后连接泄漏。

#### 6.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 128 | 3 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 148 | 3 |

#### 6.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `DatabaseTab` | `ui/gateway/GatewayDetailScreen.kt:554` |
| 新增 | `listDbFiles` | `ui/gateway/GatewayDetailViewModel.kt:424` |
| 新增 | `openDb` | `ui/gateway/GatewayDetailViewModel.kt:455` |
| 新增 | `browseTable` | `ui/gateway/GatewayDetailViewModel.kt:495` |
| 新增 | `runUserQuery` | `ui/gateway/GatewayDetailViewModel.kt:500` |
| 新增 | `runDbQuery` | `ui/gateway/GatewayDetailViewModel.kt:511` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:51` |
| 修改 | `onCleared` | `ui/gateway/GatewayDetailViewModel.kt:539` |

#### 6.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `DbFile`（path/sizeKb/mtime，数据库文件条目）、`DbTable`（name/rowCount，表名与行数）、`DbResult`（columns/rows，查询结果矩阵）。
- `GatewayDetailViewModel` 新增数据库状态流：`_dbFiles`/`dbFiles`、`_dbOpenFile`/`dbOpenFile`、`_dbTables`/`dbTables`、`_dbSelectedTable`/`dbSelectedTable`、`_dbRows`/`dbRows`、`_dbBusy`/`dbBusy`、`_dbError`/`dbError`，以及持有本地打开连接的成员 `dbHandle: SQLiteDatabase?`。
- `GatewayDetailScreen.kt` 新增 `clickable` import 与「数据库」分区注释。

#### 6.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DatabaseTab`（新增） | 渲染「数据库」Tab：进入时触发列出网关 /root 下数据库文件的卡片（名称/大小/修改时间），点击卡片下载并打开数据库，打开后展示带行数的表列表（点击浏览前 200 行）及仅允许 SELECT/PRAGMA 的自定义查询框与结果矩阵 | `vm: GatewayDetailViewModel`；读取其 `dbFiles`/`dbOpenFile`/`dbTables`/`dbSelectedTable`/`dbRows`/`dbBusy`/`dbError` 状态流 | 无返回；渲染文件卡片、表列表（含行数）、SQL 输入框与「N 行 × M 列」结果表（每格截断 40 字符），点击分别回调 `vm.openDb`/`vm.browseTable`/`vm.runUserQuery` | — |
| `listDbFiles`（新增） | 经 SSH 在网关执行 `ls -la /root/*.db /root/database*`，把以 `-` 开头且含 /root/ 的输出行解析为文件条目（路径、大小换算 KB、修改时间），过滤 -wal/-shm 后更新列表，异常时记录错误提示 | 无参；依赖已建立的 SSH 会话 `ssh` 执行远程命令 | 无返回；更新 `_dbFiles` 文件列表或 `_dbError` 错误文案，期间以 `_dbBusy` 置忙 | gateway.db / database_rexsdk 等（网关侧 /root，经 SSH `ls -la` 列出）· 列举文件路径/大小/修改时间 · 过滤 `-wal`/`-shm` |
| `openDb`（新增） | 把网关上的数据库文件经 SSH 下载到 App 缓存（`remote_` 前缀），关闭旧连接后用 SQLiteDatabase 只读打开；查 sqlite_master 取全部用户表并逐表 COUNT(*) 统计行数，重置选中表与查询结果 | `path: String`——网关侧数据库文件绝对路径（如 /root/gateway.db），来自 `listDbFiles` 的列表 | 无返回；更新 `_dbOpenFile`/`_dbTables`/`_dbSelectedTable`/`_dbRows`，失败时写 `_dbError`；副作用：下载文件到缓存、维护 `dbHandle` 连接 | gateway.db / database_rexsdk 等（网关侧文件，经 `ssh.fetchFile` 下载到 App 缓存后以 `SQLiteDatabase.openDatabase` OPEN_READONLY 打开）· SELECT name FROM sqlite_master（type='table' 且排除 sqlite_%）· 逐表 SELECT COUNT(*) 取行数 |
| `browseTable`（新增） | 生成指定表的浏览 SQL 并交给统一查询入口执行，查看该表前 200 行数据 | `name: String`——表名，来自已打开数据库的表列表 | 无返回；结果由 `runDbQuery` 写入 `_dbRows`/`_dbSelectedTable` 供界面渲染 | 经 `runDbQuery` 间接执行：`SELECT * FROM "<表名>" LIMIT 200`（App 本地打开的已下载网关库） |
| `runUserQuery`（新增） | 校验用户输入的 SQL 必须以 SELECT 或 PRAGMA 开头（调试工具不做写操作、防止写坏网关数据），非法则提示错误，合法则交给统一查询入口执行 | `sql: String`——用户在查询框输入的 SQL 文本 | 无返回；非法语句时写 `_dbError` 提示「仅允许 SELECT / PRAGMA」，合法语句经 `runDbQuery` 执行并更新结果状态 | 经 `runDbQuery` 间接执行：用户输入的 SELECT/PRAGMA 查询（仅做前缀校验） |
| `runDbQuery`（新增） | 在已打开的本地数据库句柄上 rawQuery 执行 SQL，提取列名并逐行读值（NULL 填充、最多 200 行）封装为 DbResult 更新状态，未下载数据库或查询出错时给出提示 | `sql: String`——待执行的查询语句；`tableName: String?`——结果归属的表名（浏览表时传表名、自定义查询传 null，仅用于界面标注） | 无返回；更新 `_dbRows`（列名+行数据）与 `_dbSelectedTable`，失败写 `_dbError`，期间以 `_dbBusy` 置忙 | gateway.db 等（App 本地 SQLite，已下载的网关库）· `rawQuery` 执行传入 SQL · 结果截取前 200 行，NULL 列以字符串填充 |
| `GatewayDetailScreen`（修改） | 三种网关类型的 Tab 列表均插入「数据库」项，并在 Tab 内容分发分支新增「数据库」渲染 `DatabaseTab(vm)`，使详情页可进入数据库查看功能 | `ip: String`——网关地址（兼作 ViewModel 缓存 key）；`type: GwType`——网关类型，决定 Tab 组合 | 无返回；渲染状态栏、TabRow 与对应 Tab 内容（新增 `DatabaseTab`） | — |
| `onCleared`（修改） | 在原有停止设备发现的逻辑之前新增关闭数据库句柄的兜底，ViewModel 销毁时用 runCatching 关闭本地打开的 SQLite 连接，避免句柄泄漏 | 无参；读取成员 `dbHandle`（当前打开的 SQLiteDatabase） | 无返回；副作用：关闭数据库连接（`discovery.stop()` 照旧停止发现） | dbHandle（App 本地 SQLiteDatabase，已下载的网关库）· `close` 关闭连接 |

<a id="commit-007"></a>

### 7. `159bde4` feat: 子设备配网功能（HTTP 8080 + MQTT 双通道）

**时间**：2026-12-11 14:31:24 +0800　**作者**：atlantz　**变更规模**：4 个文件，+233 / −3 行

#### 7.1 提交更改描述

详情页新增「配网」Tab（三类网关均加入），提供子设备配网（打开网关组网窗口）能力：可选组网方式 ZigBee/蓝牙/Z-Wave/PLC，并设置 10–600 秒的组网时长。提供两条下发通道：HTTP 通道经网关 8080 的 `POST /gateway/permit/join`（body `{"time":N}`，提交正文记录真机验证返回 `code=200 Success`）；MQTT 通道按 rexense 协议构造 `control.func` 命令（PLC 用 `start_plc_join`、其余用 `start_zigbee_join`），sequence 取时间戳×1000，topic 默认按 UDP 心跳信息自动构造为 `rexense/{model下划线}/{deviceId}/message/up`，也可在界面输入自定义 topic 覆盖。`MqttClientWrapper` 为此补充 `publishRaw`（发布控制命令且不记录进消息列表）与 `ensureConnected`（必要时建连并等待至多 12 秒）。整个配网过程通过带时间戳的日志列表（最多保留 200 条）展示，便于现场排查。

#### 7.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 14 | 0 |
| 修改 | `net/mqtt/MqttClientWrapper.kt` | 23 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 96 | 3 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 100 | 0 |

#### 7.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `postPermitJoin` | `net/gateway/GatewayApiClient.kt:167` |
| 新增 | `publishRaw` | `net/mqtt/MqttClientWrapper.kt:182` |
| 新增 | `ensureConnected` | `net/mqtt/MqttClientWrapper.kt:189` |
| 新增 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:678` |
| 新增 | `setPairingMethod` | `ui/gateway/GatewayDetailViewModel.kt:554` |
| 新增 | `setPairingSeconds` | `ui/gateway/GatewayDetailViewModel.kt:558` |
| 新增 | `setPairingMqttTopic` | `ui/gateway/GatewayDetailViewModel.kt:562` |
| 新增 | `pairLog` | `ui/gateway/GatewayDetailViewModel.kt:566` |
| 新增 | `pairingCode` | `ui/gateway/GatewayDetailViewModel.kt:572` |
| 新增 | `buildPairingJson` | `ui/gateway/GatewayDetailViewModel.kt:575` |
| 新增 | `startPairingHttp` | `ui/gateway/GatewayDetailViewModel.kt:606` |
| 新增 | `startPairingMqtt` | `ui/gateway/GatewayDetailViewModel.kt:620` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:51` |

#### 7.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `PairingLog`（time/message，配网日志条目）。
- `GatewayDetailViewModel` 新增配网状态：`_pairingLogs`/`pairingLogs`（日志列表）、`_pairingMethod`/`pairingMethod`（组网方式，默认 zigbee）、`_pairingSeconds`/`pairingSeconds`（时长，默认 60）及成员 `pairingMqttTopic`（自定义 topic，默认 null 表示自动构造）。
- `GatewayApiClient` 新增 `postPermitJoin`，附注释说明 rg002 真机返回 `{"code":200,"message":"Success"}`；`MqttClientWrapper` 新增 `publishRaw`/`ensureConnected` 及其注释。
- `GatewayDetailScreen.kt` 新增「配网」分区注释。

#### 7.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `postPermitJoin`（新增） | 打开网关组网窗口：未登录先 login 拿 token，再向网关 8080 POST /gateway/permit/join（body 为 `{"time":秒数}`），解析响应 JSON 拼出 code 与 message，非 JSON 时截取原文前 120 字 | `seconds: Int`——组网窗口时长（秒），来自配网页输入（10–600） | 返回 `String`——形如 `code=200 Success` 的响应摘要，或原始文本前 120 字符；副作用：发送 HTTP 请求（必要时先登录） | — |
| `publishRaw`（新增） | 向指定 topic 发布原始 MQTT 消息且不记录进消息列表（供控制命令使用），MQTT client 尚未建立时直接忽略 | `topic: String`——发布主题；`payload: String`——消息内容；`qos: Int`（默认 0）——服务质量等级 | 无返回；副作用：经 Paho client 发布 MqttMessage | — |
| `ensureConnected`（新增） | 已连接则直接返回成功，否则发起 MQTT 连接并每 300ms 轮询连接状态，最长等待 12 秒后按最终状态判定成败 | `host: String`——broker 地址（网关 IP）；`port: Int`——broker 端口 | 返回 `Boolean`——是否成功建立 MQTT 连接；副作用：可能触发 `connect` 并更新连接状态 | — |
| `PairingTab`（新增） | 渲染「配网」Tab：组网方式 FilterChip（ZigBee/蓝牙/Z-Wave/PLC）、组网时长输入（仅数字）、「通过 8080 HTTP 配网」与「通过 MQTT 下发」按钮、自定义 MQTT topic 输入框，并展示最近 12 条带时间戳的配网日志 | `vm: GatewayDetailViewModel`；读取其 `pairingMethod`/`pairingSeconds`/`pairingLogs` 状态流 | 无返回；渲染配网表单与日志卡片，交互回调 `vm.setPairingMethod`/`setPairingSeconds`/`setPairingMqttTopic`/`startPairingHttp`/`startPairingMqtt` | — |
| `setPairingMethod`（新增） | 记录用户选择的组网方式代码 | `m: String`——组网方式代码（zigbee/bluetooth/zwave/plc），来自 FilterChip 点击 | 无返回；更新 `_pairingMethod` 状态 | — |
| `setPairingSeconds`（新增） | 记录组网时长并强制限制在 10–600 秒范围内 | `s: Int`——用户输入的秒数 | 无返回；更新 `_pairingSeconds`（`coerceIn(10, 600)`） | — |
| `setPairingMqttTopic`（新增） | 保存自定义 MQTT 下发 topic，空白输入视为清除、恢复按 UDP 心跳自动构造 | `topic: String?`——自定义 topic，来自输入框（留空时传 null） | 无返回；更新成员 `pairingMqttTopic`（仅保留非空白值） | — |
| `pairLog`（新增） | 追加一条带 HH:mm:ss 时间戳的配网日志，列表超过 200 条时仅保留最新 200 条 | `msg: String`——日志内容 | 无返回；更新 `_pairingLogs` 日志列表 | — |
| `pairingCode`（新增） | 按当前组网方式返回 rexense 协议命令码：PLC 方式用 start_plc_join，其余方式用 start_zigbee_join | 无参；读取 `_pairingMethod` 当前组网方式 | 返回 `String`——命令码 `start_plc_join` 或 `start_zigbee_join` | — |
| `buildPairingJson`（新增） | 按 rexense 协议构造 control.func 配网命令 JSON：version 2.0、vendor rexense、timestamp 为当前毫秒、sequence 取时间戳×1000，data 数组携带 model/deviceId、命令码（`pairingCode`）与 value.join_second（时长）；网关信息缺失时以默认 model 及 mac/ip 兜底 | 无参；读取 `_gwInfo`（model/deviceId/mac）、`_pairingMethod`、`_pairingSeconds` 及成员 `ip` | 返回 `String`——完整 JSON 报文文本 | — |
| `startPairingHttp`（新增） | HTTP 8080 通道配网：先写日志说明开窗时长，随后调用 `api.postPermitJoin` 下发，把响应结果或异常信息记录进配网日志 | 无参；读取 `_pairingSeconds` 时长与成员 `api`（GatewayApiClient，指向网关 8080） | 无返回；副作用：向网关发送 POST /gateway/permit/join，过程与结果经 `pairLog` 写入日志 | — |
| `startPairingMqtt`（新增） | MQTT 通道配网：构造 control.func JSON 报文，topic 取自定义值或由 model（点号转下划线）与 deviceId 拼成 rexense/{model}/{deviceId}/message/up，确保 MQTT 已连接后以 QoS0 发布并记录日志 | 无参；读取 `_gwInfo`（model/deviceId）、`_pairingMethod`、`_pairingSeconds`、成员 `pairingMqttTopic`/`ip`/`mqtt` 及 `mqttPort()` 端口 | 无返回；副作用：经 `mqtt.ensureConnected` 建连、`mqtt.publishRaw` 发布命令报文，过程经 `pairLog` 记录 | — |
| `GatewayDetailScreen`（修改） | 三种网关类型的 Tab 列表在「数据库」之后新增「配网」项，并在 Tab 内容分发分支新增「配网」渲染 `PairingTab(vm)`，使详情页可进入配网功能 | `ip: String`——网关地址（兼作 ViewModel 缓存 key）；`type: GwType`——网关类型，决定 Tab 组合 | 无返回；渲染状态栏、TabRow 与对应 Tab 内容（新增 `PairingTab`） | — |

<a id="commit-008"></a>

### 8. `6a9cb87` feat: 子设备卡片化详情 + 数据库元数据补充；配网移除 MQTT 通道

**时间**：2026-12-11 14:47:03 +0800　**作者**：atlantz　**变更规模**：2 个文件，+88 / −43 行

#### 8.1 提交更改描述

详情页子设备展示升级为卡片式并补充来自网关数据库的元数据，同时配网功能收缩为单一 HTTP 通道。子设备卡片在名称、在线状态、deviceName/productKey 之外新增厂商、版本号、模组 ID、添加时间四行信息：厂商固定显示「智居」（取自心跳 vendor）；版本号/模组 ID/添加时间这些 HTTP API 不提供的字段，改为在概览刷新成功后经 SSH 把 `/root/gateway.db` 下载到手机缓存，用 Android 内置 SQLiteDatabase 只读打开，读 BaseInfo 表并以 MACAddress 匹配 deviceName 取 Version/CreateTime/ModelId。CreateTime 存在非标准时间基准的问题，按数值区间判断：落在合理 Unix 秒区间（10 亿–40 亿）的格式化为 `yyyy-MM-dd HH:mm`，否则原样显示原始值。配网 Tab 删除「通过 MQTT 下发」按钮与「MQTT 高级」自定义 topic 卡片，仅保留 8080 HTTP 配网通道。

#### 8.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 33 | 43 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 55 | 0 |

#### 8.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `enrichDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:111` |
| 新增 | `formatDbTime` | `ui/gateway/GatewayDetailViewModel.kt:140` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:332` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:691` |
| 修改 | `fetchOverview` | `ui/gateway/GatewayDetailViewModel.kt:82` |

#### 8.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `DeviceDbMeta`（version/createTime/modelId，来自 BaseInfo 的设备元数据）。
- `GatewayDetailViewModel` 新增 `_deviceMeta`/`deviceMeta` 状态（deviceName -> DeviceDbMeta 映射）及私有方法 `enrichDevicesFromDb`/`formatDbTime`，附注释说明用途（HTTP API 缺失字段的补充来源）。

#### 8.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `enrichDevicesFromDb`（新增） | 经 SSH 把网关 /root/gateway.db 下载到 App 缓存（meta_gateway.db）并以 SQLiteDatabase 只读打开，全表读取 BaseInfo 的 MACAddress/Version/CreateTime/ModelId，CreateTime 经 formatDbTime 格式化后按 MAC（即 deviceName）建立映射；整体 runCatching 包裹，失败静默不影响概览 | 无参；依赖已建立的 SSH 会话 `ssh` 与应用缓存目录 | 无返回；成功时更新 `_deviceMeta`（deviceName -> DeviceDbMeta 映射），失败静默忽略 | gateway.db（网关侧 /root，经 `ssh.fetchFile` 下载到 App 缓存后以 SQLiteDatabase OPEN_READONLY 打开）· SELECT MACAddress/Version/CreateTime/ModelId FROM BaseInfo · 全表扫描，MACAddress 作映射键 |
| `formatDbTime`（新增） | 把数据库读出的秒级时间戳格式化为 yyyy-MM-dd HH:mm 文本；仅当数值落在合理 Unix 秒区间（1000000000–4000000000）才格式化，否则原样返回（BaseInfo 可能使用设备相对时间基准） | `raw: Long`——BaseInfo.CreateTime 原始值（秒） | 返回 `String`——格式化后的时间文本，或原始数值字符串 | — |
| `WebTab`（修改） | 子设备列表改为卡片式：每台设备一张卡片，含名称、在线状态、deviceName/productKey，以及厂商（智居）、版本号、模组 ID、添加时间四行信息，后三项按 deviceName 从 deviceMeta 数据库元数据取值，缺失显示「—」；标题行合并设备总数与在线/离线统计 | `vm: GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading`/`deviceMeta` 状态流 | 无返回；渲染网关信息卡、Zigbee 网络卡、组件版本卡、插件卡与新的子设备卡片列表，刷新按钮回调 `vm.fetchOverview()` | — |
| `PairingTab`（修改） | 移除 MQTT 配网相关 UI（「通过 MQTT 下发」按钮与「MQTT 高级」自定义 topic 输入卡片），仅保留 8080 HTTP 配网按钮及组网方式/时长设置与配网日志展示 | `vm: GatewayDetailViewModel`；读取其 `pairingMethod`/`pairingSeconds`/`pairingLogs` 状态流 | 无返回；渲染精简后的配网表单与日志卡片，回调 `vm.setPairingMethod`/`setPairingSeconds`/`startPairingHttp` | — |
| `fetchOverview`（修改） | 在原有经 HTTP 拉取网关概览的流程中，成功取得概览后追加调用 enrichDevicesFromDb，用 gateway.db BaseInfo 元数据补充子设备卡片字段 | 无参；依赖成员 `api`（GatewayApiClient，指向网关 8080）与已建立的 SSH 会话 | 无返回；更新 `_overview`/`_overviewError`/`_overviewLoading`，并经 `enrichDevicesFromDb` 更新 `_deviceMeta` | 经 `enrichDevicesFromDb` 间接执行：下载 /root/gateway.db 后 SELECT BaseInfo（MACAddress/Version/CreateTime/ModelId） |

<a id="commit-009"></a>

### 9. `d1edbc8` fix: 设备卡片显示格式对齐（厂商 REXENSE / 添加时间格式化）

**时间**：2026-12-11 14:52:47 +0800　**作者**：atlantz　**变更规模**：2 个文件，+7 / −9 行

#### 9.1 提交更改描述

这是对上一个提交（子设备卡片化 + 数据库元数据补充）的显示修正。此前「添加时间」按标准 Unix 秒区间判断后再用 `yyyy-MM-dd HH:mm` 格式化，实测发现 `BaseInfo.CreateTime` 并非标准 Unix 时间，而是从网关固定基准起算的秒数；本提交以管理 Web 页显示为基准现场反推换算基准 B=946643971（以 RH-2GW32-ZH18 设备在管理页显示 2026/12/11 09:14 校准），改为统一按 `(raw + base)` 换算并格式化为 `yyyy/MM/dd HH:mm`，不再做区间判断、不再显示原始值。同时把子设备卡片的厂商标签由「智居」改为「REXENSE」，与真机显示保持一致。仅改动 `WebTab` 与 `formatDbTime` 两个函数，无新增或删除函数。

#### 9.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 1 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 6 | 8 |

#### 9.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:332` |
| 修改 | `formatDbTime` | `ui/gateway/GatewayDetailViewModel.kt:140` |

#### 9.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 9.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | 子设备卡片中的厂商标签由「智居」改为「REXENSE」，与真机管理页显示对齐；卡片其余内容（名称/在线状态/版本号/模组 ID/添加时间）与渲染逻辑不变 | `vm: GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading`/`deviceMeta` 状态流 | 无返回；渲染网关概览各卡片与子设备卡片列表（厂商行文案更新） | — |
| `formatDbTime`（修改） | 添加时间换算基准校准：放弃原 Unix 秒区间判断，改为统一按固定基准偏移换算——raw 秒数加上现场标定的基准 946643971（依据管理页显示反推）后转毫秒，格式化为 yyyy/MM/dd HH:mm | `raw: Long`——BaseInfo.CreateTime 原始值（自网关固定基准起算的秒数） | 返回 `String`——按 `yyyy/MM/dd HH:mm` 格式化后的添加时间文本 | — |

<a id="commit-010"></a>

### 10. `f1f0bf9` feat: 设备卡片元数据升级——厂商/版本号/DateCode 来自 database_rexsdk

**时间**：2026-12-11 14:55:58 +0800　**作者**：atlantz　**变更规模**：2 个文件，+55 / −15 行

#### 10.1 提交更改描述

设备卡片元数据来源升级为 `gateway.db` + `database_rexsdk` 双库合并：概览刷新成功后除继续下载读取 gateway.db 的 BaseInfo（添加时间 CreateTime 经基准校准换算、模组 ID ModelId）外，再经 SSH 下载 `/root/database_rexsdk`，从 SDKBase 表取 `ManufacturerName` 作为厂商（REXENSE），从 SDKExtend 表取 `SWBuildId` 作为版本号（真实 SDK 版本串，替代 BaseInfo 中的占位值）与 `DateCode` 作为新增的 DateCode 字段；三库结果按 MAC 合并进 DeviceDbMeta（SWBuildId 为空时回退 BaseInfo.Version，厂商为空时回退 REXENSE）。UI 上子设备卡片的厂商行改为动态显示 `meta.vendor`（缺失显示「—」），并新增「DateCode」行。`DeviceDbMeta` 数据类相应扩展 `vendor`/`dateCode` 两个字段。

#### 10.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 4 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 51 | 14 |

#### 10.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:332` |
| 修改 | `enrichDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:116` |

#### 10.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `DeviceDbMeta` 新增字段 `vendor`（来自 database_rexsdk.SDKBase.ManufacturerName）与 `dateCode`（来自 SDKExtend.DateCode），`version` 改注来源为 SDKExtend.SWBuildId。
- `enrichDevicesFromDb` 内新增局部数据类 `BaseRow`（version/createTime/modelId，承载 BaseInfo 查询的中间结果）。
- `GatewayDetailViewModel` 相关注释更新为「双库合并元数据」的说明。

#### 10.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | 子设备卡片的厂商标签由写死的 REXENSE 改为动态显示数据库合并元数据 meta.vendor（空白或缺失显示「—」），并新增 DateCode 行显示 meta.dateCode；其余卡片渲染不变 | `vm: GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading`/`deviceMeta` 状态流 | 无返回；渲染网关概览各卡片与子设备卡片列表（厂商、DateCode 行数据来自合并后的元数据） | — |
| `enrichDevicesFromDb`（修改） | 双库合并设备元数据：先经 SSH 下载 gateway.db 读 BaseInfo（MACAddress/Version/CreateTime/ModelId）为中间结果，再下载 database_rexsdk 读 SDKBase（MACAddr/ManufacturerName，厂商）与 SDKExtend（MACAddr/SWBuildId/DateCode），按 MAC 合并成 DeviceDbMeta（SWBuildId 为空回退 BaseInfo.Version，厂商为空回退 REXENSE）后整体更新状态 | 无参；依赖已建立的 SSH 会话 `ssh` 与应用缓存目录 | 无返回；成功时更新 `_deviceMeta`（deviceName -> DeviceDbMeta 映射，新增 vendor/dateCode），失败静默忽略 | gateway.db（网关侧 /root，经 `ssh.fetchFile` 下载后 SQLiteDatabase 只读打开）· SELECT MACAddress/Version/CreateTime/ModelId FROM BaseInfo；database_rexsdk（网关侧 /root，同法下载打开）· SELECT MACAddr/ManufacturerName FROM SDKBase、SELECT MACAddr/SWBuildId/DateCode FROM SDKExtend · 均全表扫描，按 MACAddr 关联合并 |

<a id="commit-011"></a>

### 11. `6e668e5` feat: 插件卡显示 MQTT 连接信息（gateway.db PluginConfInfo）

**时间**：2026-12-11 15:03:40 +0800　**作者**：atlantz　**变更规模**：2 个文件，+46 / −1 行

#### 11.1 提交更改描述

概览页插件卡下方新增「MQTT 连接信息」区，展示插件的 MQTT 接入配置：服务器、端口、Client ID、Device ID、Secure Key、授权 URL 六项。数据来自网关 `gateway.db` 的 PluginConfInfo 键值表（键 `p_mqtt_host`/`p_mqtt_port`/`p_client_id`/`p_device_id`/`p_secure_key`/`p_http_url`），在概览刷新成功后的 `enrichDevicesFromDb` 中随设备元数据一并查询后写入新状态 `pluginMqttInfo`，UI 按固定标签顺序渲染其中实际存在的字段。PluginConfInfo 的 Value 列可能是 BLOB，为此新增 `Cursor` 扩展 `valueOfBlob` 兜底按 UTF-8 解码；同时 gateway.db 连接的关闭时机从读 BaseInfo 后推迟到查完 PluginConfInfo 后。提交正文记录真机验证：KCPlugIn 插件 → `mqtt.ikingcity.com:1883` 全部字段正确显示。

#### 11.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 19 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 27 | 1 |

#### 11.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:332` |
| 修改 | `enrichDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:116` |

#### 11.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailViewModel` 新增 `_pluginMqttInfo`/`pluginMqttInfo` 状态（key -> value 映射，承载 PluginConfInfo 查询结果）。
- 新增 `Cursor` 扩展函数 `valueOfBlob`（内部先 `getBlob` 取字节，再按 UTF-8 解码，失败返回 null），用于 PluginConfInfo.Value 为 BLOB 时的兜底读取。

#### 11.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | 在插件卡内部新增「MQTT 连接信息」区：按固定标签顺序（服务器/端口/Client ID/Device ID/Secure Key/授权 URL）渲染 pluginMqttInfo 中实际存在的六个键值，映射为空时整块不显示；其余概览渲染不变 | `vm: GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading`/`deviceMeta`/`pluginMqttInfo` 状态流 | 无返回；渲染网关概览各卡片、子设备卡片与插件卡内的 MQTT 连接信息行 | — |
| `enrichDevicesFromDb`（修改） | 在设备元数据双库合并流程后追加：于已打开的 gateway.db 上查询 PluginConfInfo 的六个 MQTT 配置键值（Value 优先按文本读取、失败经 valueOfBlob 按 BLOB 解码），写入 _pluginMqttInfo；gateway.db 的关闭时机由读 BaseInfo 后推迟至此查询之后 | 无参；依赖已建立的 SSH 会话 `ssh`、应用缓存目录及上次刷新已下载的 gateway.db 本地副本 | 无返回；更新 `_deviceMeta`（设备元数据，逻辑不变）与新增的 `_pluginMqttInfo`（key -> value 映射），失败静默忽略 | gateway.db（网关侧 /root，经 `ssh.fetchFile` 下载后 SQLiteDatabase 只读打开）· SELECT Key/Value FROM PluginConfInfo WHERE Key IN (p_mqtt_host/p_mqtt_port/p_client_id/p_device_id/p_secure_key/p_http_url) ORDER BY SN · Value 兼容 BLOB，按 UTF-8 解码 |

<a id="commit-012"></a>

### 12. `706bbcc` feat: 一键重定向网关 MQTT 到 App 内嵌 broker（DNS 劫持方案）+ 恢复

**时间**：2026-12-11 15:22:33 +0800　**作者**：atlantz　**变更规模**：3 个文件，+297 / −0 行

#### 12.1 提交更改描述

直改网关 `gateway.db` 的 MQTT 配置此前无法生效：逆向发现 KCPlugIn 的 broker 地址由云端授权接口（GETPLUGINCONF，返回 `mqttBroker=mqtts://mqtt.ikingcity.com:1883`）动态下发，改库会被云端配置覆盖。本次提交改用 DNS 劫持方案：在配网 Tab 为 ZigBee 网关新增「网关 MQTT 重定向」卡片，状态检测读取网关库中的 `p_mqtt_host`，据此显示「云端模式 / 已重定向 → IP」；一键配置先把 App 内嵌 Moquette broker 启动在手机 IP:1883，自动备份 `PluginConfInfo` 的 6 项原配置到 DataStore，把库中 `p_mqtt_host`/`p_mqtt_port` 改为手机 IP:1883 并上传，再通过 dnsmasq `uci address` 与 `/etc/hosts` 双写把 `mqtt.ikingcity.com` 劫持到手机 IP，最后重启 `zigbee_bridge` 强制 KCPlugIn 断开重连（其 TCP 长连接不因 DNS 变化自动重连）。提供恢复按钮：解除 DNS 劫持、把备份逐键写回网关库并重启，即可还原云端连接。真机验证网关可连入 App broker，心跳与 `*/ota`、`*/command/down` 订阅消息均可见。

#### 12.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `data/SettingsRepository.kt` | 21 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 82 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 194 | 0 |

#### 12.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `gwMqttBackup` | `data/SettingsRepository.kt:120` |
| 新增 | `saveGwMqttBackup` | `data/SettingsRepository.kt:131` |
| 新增 | `MqttRedirectCard` | `ui/gateway/GatewayDetailScreen.kt:713` |
| 新增 | `hijackGatewayDns` | `ui/gateway/GatewayDetailViewModel.kt:780` |
| 新增 | `unhijackGatewayDns` | `ui/gateway/GatewayDetailViewModel.kt:793` |
| 新增 | `checkMqttRedirectState` | `ui/gateway/GatewayDetailViewModel.kt:802` |
| 新增 | `redirectMqttToApp` | `ui/gateway/GatewayDetailViewModel.kt:830` |
| 新增 | `restoreMqttConfig` | `ui/gateway/GatewayDetailViewModel.kt:906` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:790` |

#### 12.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailViewModel` 新增 4 对状态属性：`_mqttRedirectBusy`/`mqttRedirectBusy`（执行中标记）、`_mqttRedirectState`/`mqttRedirectState`（操作结果文案）、`_mqttBackupExists`/`mqttBackupExists`（是否已有备份）、`_mqttCurrentHost`/`mqttCurrentHost`（当前 broker host）；另新增 `mqttConfigKeys`（需备份的 6 个 `PluginConfInfo` 键：`p_mqtt_host`/`p_mqtt_port`/`p_client_id`/`p_device_id`/`p_secure_key`/`p_http_url`）与 `cloudMqttDomain`（`mqtt.ikingcity.com`）。
- `SettingsRepository`、`GatewayDetailScreen`、`GatewayDetailViewModel` 各增加分区注释（网关 MQTT 重定向、DNS 劫持原理、重启生效注意事项等），无其他非函数逻辑改动；本提交未改非 Kotlin 文件。

#### 12.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `gwMqttBackup`（新增） | 从本机 DataStore 读取按网关 IP 保存的 MQTT 原配置备份（键 `gwmqttbak:<ip>`），把 JSON 解析为键值 Map；键不存在或解析失败返回空 Map，供判断「是否有备份」及恢复流程使用 | `ip`：网关 IP，用于拼接 DataStore 键 `gwmqttbak:<ip>`；读取 `context.dataStore` 持久化数据 | 返回 `Flow<Map<String,String>>`：该网关备份的 MQTT 配置键值对，无备份时为空 Map | — |
| `saveGwMqttBackup`（新增） | 把网关 MQTT 原始配置 Map 逐项放入 `JSONObject` 序列化，写入 DataStore 键 `gwmqttbak:<ip>`，作为一键重定向前的自动备份，供恢复云端连接时读取 | `ip`：网关 IP，定位备份键；`config`：备份的 `PluginConfInfo` 键值对（来自网关库查询结果） | 无返回（suspend）；副作用：向 DataStore 写入备份 JSON（经 `deviceCredKey` 命名空间） | — |
| `MqttRedirectCard`（新增） | 配网 Tab 的「网关 MQTT 重定向」卡片：进入时触发状态检测，按当前 host 显示「云端模式 / 已重定向 → IP / ?」；「一键配置到 App MQTT」按钮先弹确认对话框再调用重定向，「恢复 MQTT 连接信息」按钮仅在有备份时可用，并展示操作结果文案 | `vm`：`GatewayDetailViewModel`，收集 `mqttRedirectBusy`/`mqttRedirectState`/`mqttBackupExists`/`mqttCurrentHost` 四个状态流 | 无返回；渲染状态标签、说明文案（含业务 topic 示例）、两个操作按钮、确认 `AlertDialog` 与结果提示文本 | — |
| `hijackGatewayDns`（新增） | 在网关上执行 DNS 劫持：`grep -q` 判重后向 `/etc/hosts` 追加「手机IP mqtt.ikingcity.com」，再 `uci add_list` 给 dnsmasq 加 `address=/mqtt.ikingcity.com/<手机IP>` 并 `commit`、重启 `dnsmasq`，使云端 MQTT 域名解析指向手机 | `phoneIp`：手机局域网 IPv4，劫持目标地址；经已建立的 SSH 会话下发命令；读取成员 `cloudMqttDomain` 域名常量 | 无返回（suspend）；副作用：经 `ssh.execCmd` 改网关 `/etc/hosts` 与 dnsmasq 配置并重启 dnsmasq，`pairLog` 记录「DNS 已劫持」 | — |
| `unhijackGatewayDns`（新增） | 解除 DNS 劫持：`sed -i` 删除 `/etc/hosts` 中含云端域名的行，`uci del_list` 移除 dnsmasq 的 address 条目并 `commit`、重启 `dnsmasq`，恢复网关对云端 MQTT 域名的正常解析 | `phoneIp`：手机局域网 IPv4，用于精确匹配要删除的 dnsmasq address 条目；经已建立的 SSH 会话下发命令；读取成员 `cloudMqttDomain` 域名常量 | 无返回（suspend）；副作用：经 `ssh.execCmd` 还原网关 hosts 与 dnsmasq 配置并重启 dnsmasq，`pairLog` 记录「DNS 劫持已解除」 | — |
| `checkMqttRedirectState`（新增） | 检测网关 MQTT 当前状态：先查 DataStore 备份是否存在并更新 `mqttBackupExists`；再经 SSH 拉取 `/root/gateway.db` 到本机缓存，只读打开并查询 `PluginConfInfo` 的 `p_mqtt_host`（`getString` 失败则按 Blob 转 UTF-8），写入 `mqttCurrentHost` 供卡片区分云端/重定向模式 | 无参；读取成员 `ip`（当前网关）、已建立的 SSH 会话、`settings.gwMqttBackup` 备份、App 缓存目录 | 无返回；副作用：更新 `_mqttBackupExists`、`_mqttCurrentHost` 状态流，拉取网关库文件到本机缓存（异常静默吞掉） | `gateway.db（网关侧，经 SSH 拉取后本机只读查询）· SELECT PluginConfInfo · Key='p_mqtt_host' 取 Value` |
| `redirectMqttToApp`（新增） | 一键把网关 MQTT 重定向到 App 内嵌 broker：取手机局域网 IP，确保内嵌 broker 已在 1883 端口运行（未运行则启动并拉起前台服务）；经 SSH 拉取 `/root/gateway.db`，首次执行时备份 `PluginConfInfo` 的 6 项 MQTT 配置到 DataStore，`UPDATE` 把 `p_mqtt_host` 改为手机 IP、`p_mqtt_port` 改为 1883；上传覆盖后执行 DNS 劫持并重启 `zigbee_bridge` 强制插件按新解析重连 | 无参；读取成员 `ip`（当前网关）、`ssh` 会话、`mqttConfigKeys` 备份键、`ServerRegistry.broker` 运行状态、`NetUtil` 本机 IPv4 | 无返回；副作用：更新 `_mqttRedirectState`/`_mqttCurrentHost`/`_mqttBackupExists`/`_mqttRedirectBusy`，在网关执行覆盖库文件、DNS 劫持、重启 zigbee_bridge 命令，`pairLog` 记录各步骤 | `gateway.db（网关侧，经 SSH 拉取后本机修改再上传）· SELECT+UPDATE PluginConfInfo · 首次备份 6 键原值，置 p_mqtt_host=手机IP、p_mqtt_port=1883` |
| `restoreMqttConfig`（新增） | 恢复重定向前备份的原始 MQTT 配置：从 DataStore 读备份（无备份则提示并返回），经 SSH 拉取 `/root/gateway.db`，把备份中属于 `mqttConfigKeys` 的键逐个 `UPDATE PluginConfInfo` 写回原值并上传覆盖；随后解除 DNS 劫持、重启 `zigbee_bridge` 使网关重连云端，并重新检测状态刷新界面 | 无参；读取成员 `ip`（当前网关）、`ssh` 会话、`mqttConfigKeys`（过滤写入键）、`settings.gwMqttBackup` 备份数据、`NetUtil` 本机 IPv4 | 无返回；副作用：更新 `_mqttRedirectState`/`_mqttRedirectBusy`，在网关执行上传库、解除劫持、重启 zigbee_bridge 命令，`pairLog` 记录，并调用 `checkMqttRedirectState` 刷新状态 | `gateway.db（网关侧，经 SSH 拉取后本机修改再上传）· UPDATE PluginConfInfo · 按备份逐键写回 p_mqtt_host/p_mqtt_port 等 6 键原值` |
| `PairingTab`（修改） | 配网 Tab：在组网方式卡片与配网日志之间新增判断，仅当 `vm.type` 为 `GwType.ZIGBEE` 时插入渲染 `MqttRedirectCard`（网关 MQTT 重定向仅对 ZigBee 中枢网关展示）；组网方式选择、时长输入、HTTP 配网与日志展示逻辑不变 | `vm`：`GatewayDetailViewModel`，收集 `pairingMethod`/`pairingSeconds`/`pairingLogs` 状态，读取 `vm.type`（当前网关类型） | 无返回；渲染组网方式卡片、（ZigBee 网关时）MQTT 重定向卡片与最近 12 条配网日志 | — |

<a id="commit-013"></a>

### 13. `1debb43` feat: MQTT 组网——本地 broker 下发组网命令 + 组网成功设备上报展示

**时间**：2026-12-11 15:28:30 +0800　**作者**：atlantz　**变更规模**：2 个文件，+184 / −0 行

#### 13.1 提交更改描述

本提交在配网 Tab 新增「MQTT 组网」卡，把组网命令改走 App 本地 MQTT 服务端下发（区别于既有「通过 8080 HTTP 配网」通道），前提是网关已被重定向到 App 内嵌 broker。执行时确保本地 broker 运行在 127.0.0.1:1883，按 UDP 心跳发现的网关型号与 ID 拼出业务 topic（`rexense/<model>/<gwId>/command/down` 等，从网关订阅记录逆向确认），用既有 `buildPairingJson`（`sequence` 取时间戳×1000）组装命令发布到 `command/down`，同时以独立 `MqttClientWrapper` 客户端订阅 `message/up` 与 `command/ack`。窗口期内解析上报 `data[]` 数组的 `deviceId`，凡不在当前子设备列表（overview）中且非网关自身的设备判定为组网成功设备，以卡片列表展示 deviceId/model/code/入网时间，并保留最近 30 条原始上报消息供查看。真机验证命令发布成功，本地 broker 能收到网关 `message/up` 心跳上报。

#### 13.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 74 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 110 | 0 |

#### 13.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `MqttPairingCard` | `ui/gateway/GatewayDetailScreen.kt:713` |
| 新增 | `startPairingViaLocalMqtt` | `ui/gateway/GatewayDetailViewModel.kt:718` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:861` |

#### 13.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `JoinedDevice`（`deviceId`/`model`/`code`/`time` 四字段），承载解析出的组网成功设备信息。
- `GatewayDetailViewModel` 新增成员：`pairingClient`（连本地 broker 的 `MqttClientWrapper`）、`_pairingWindowUntil`/`pairingWindowUntil`（窗口截止时间戳）、`_joinDevices`/`joinDevices`（组网成功设备列表）、`_pairingUpLog`/`pairingUpLog`（最近上报 topic/payload 列表）、`pairingCollector`（窗口期消息收集协程 Job）。
- `GatewayDetailScreen`、`GatewayDetailViewModel` 增加「MQTT 组网」分区注释，无非 Kotlin 文件变更。

#### 13.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `MqttPairingCard`（新增） | 配网 Tab 的「MQTT 组网（本地服务端下发）」卡片：点击「发送 MQTT 组网命令」调用 `startPairingViaLocalMqtt`；按 `pairingWindowUntil` 显示「窗口开启中」，展示组网成功设备卡片列表（deviceId/model/code/时间）与最近 8 条网关上报消息（topic 尾段 + payload 前 140 字符） | `vm`：`GatewayDetailViewModel`，收集 `pairingWindowUntil`/`joinDevices`/`pairingUpLog` 状态流 | 无返回；渲染说明文案、组网命令按钮、组网成功设备卡片列表与原始上报消息区 | — |
| `startPairingViaLocalMqtt`（新增） | 经 App 本地 broker 下发组网命令并解析新入网设备：确保内嵌 broker 运行在 1883（未运行则启动并拉起前台服务）；按 UDP 心跳信息拼 `rexense/<model>/<gwId>` 业务 topic，用 `pairingClient` 连 127.0.0.1:1883 订阅 `message/up` 与 `command/ack`；发布 `buildPairingJson` 组网命令后，在窗口期收集上报，解析 `data[]` 中不在子设备列表且非网关自身的 `deviceId` 记为组网成功，窗口结束收尾 | 无参；读取 `ServerRegistry.broker` 状态、`_gwInfo`/`discovery`（UDP 心跳发现）、`_pairingSeconds`（组网时长秒）、`_overview`（已知子设备名单）、成员 `pairingClient` | 无返回；副作用：启动本地 broker 与前台服务，MQTT 订阅/发布组网命令，更新 `_pairingWindowUntil`/`_joinDevices`/`_pairingUpLog`，启动 `pairingCollector` 协程，`pairLog` 记录各步骤 | — |
| `PairingTab`（修改） | 配网 Tab：在组网方式卡片与 MQTT 重定向卡片之间插入渲染 `MqttPairingCard`，提供本地 broker 下发的 MQTT 组网入口；组网方式选择、时长输入、HTTP 配网按钮、重定向卡与日志展示逻辑不变 | `vm`：`GatewayDetailViewModel`，收集 `pairingMethod`/`pairingSeconds`/`pairingLogs` 状态 | 无返回；渲染组网方式卡片、MQTT 组网卡、（ZigBee 时）MQTT 重定向卡片与最近 12 条配网日志 | — |

<a id="commit-014"></a>

### 14. `471df13` feat: 子设备两列卡片布局 + 删除设备功能

**时间**：2026-12-11 15:35:33 +0800　**作者**：atlantz　**变更规模**：3 个文件，+109 / −39 行

#### 14.1 提交更改描述

本提交改造网关详情页「Web」Tab 的子设备展示并新增删除设备能力。子设备列表由单列卡片改为两列一排（`chunked(2)` 分行、每卡 `weight(1f)` 等宽、奇数个时用 `Spacer` 补空位保持对齐），卡片改为紧凑布局：在线状态圆点行右侧放置「删除」按钮，名称、deviceId 与厂商/版本/模组/添加时间元数据（来自网关数据库）全部保留，在线设备的卡片用 `primaryContainer` 着色高亮。每张卡的「删除」按钮先弹确认对话框（提示操作不可撤销），确认后调用 ViewModel 的 `deleteDevice`：经 `GatewayApiClient` 向网关 HTTP 接口 `POST /device/remove`（请求体 `{"deviceName":...}`，参数格式经真机探测确认；接口对未知设备名也返回 Success），按响应 `code==200` 判定成功，成功后自动调用 `fetchOverview` 刷新设备列表与数据库元数据，失败则在页顶显示错误信息。

#### 14.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 16 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 73 | 39 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 20 | 0 |

#### 14.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `deleteDevice` | `net/gateway/GatewayApiClient.kt:181` |
| 新增 | `deleteDevice` | `ui/gateway/GatewayDetailViewModel.kt:213` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:332` |

#### 14.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayApiClient` 为新函数 `deleteDevice` 添加 KDoc 注释（说明接口与真机验证结论：网关对未知设备名也返回 Success），无逻辑改动。
- `GatewayDetailViewModel` 为新函数 `deleteDevice` 添加一行 KDoc 注释；无类型/属性变更，无非 Kotlin 文件改动。

#### 14.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `deleteDevice`（新增） | 网关 HTTP 接口删除子设备：无 `token` 时先 `login()`，向网关 `POST /device/remove`、请求体 `{"deviceName":"<名称>"}`；解析响应 JSON，`code==200` 视为成功返回空串，否则返回 `message` 或默认错误文案 | `deviceName`：要删除的子设备名（来自设备卡片，即网关设备唯一标识）；使用 `GatewayApiClient` 已配置的网关地址与 HTTP 会话 | 返回 `String`：成功为空串，失败为错误信息（接口 `message`、「删除失败」或「响应解析失败」） | — |
| `deleteDevice`（新增） | 页面侧删除子设备入口：置加载态后调用 `api.deleteDevice`，返回错误非空则在 `_overviewError` 显示「删除失败」，成功则清空错误并调用 `fetchOverview()` 自动刷新设备列表与数据库元数据，异常同样落到错误提示 | `deviceName`：要删除的子设备名（来自确认对话框传入的卡片数据）；读取成员 `api`（网关 HTTP 客户端） | 无返回；副作用：更新 `_overviewLoading`/`_overviewError` 状态流，成功时经 `fetchOverview` 重新拉取设备列表与元数据 | — |
| `WebTab`（修改） | 子设备卡片改为两列一排（`chunked(2)` + `weight(1f)`，奇数个补 `Spacer` 对齐），在线设备卡片着色高亮、紧凑布局保留全部元数据；每卡新增红色「删除」按钮，点击弹出确认 `AlertDialog`，确认后调用 `vm.deleteDevice` 从网关移除该设备 | `vm`：`GatewayDetailViewModel`，收集 `overview`/`overviewError`/`overviewLoading` 状态与 `deviceMeta` 设备元数据 | 无返回；渲染网关信息卡、Zigbee 网络卡、组件版本卡、插件卡、两列子设备卡片网格与删除确认对话框 | — |

<a id="commit-015"></a>

### 15. `c40dc19` fix: MQTT 组网命令 join_second 改为字符串类型

**时间**：2026-12-11 16:36:30 +0800　**作者**：atlantz　**变更规模**：1 个文件，+3 / −1 行

#### 15.1 提交更改描述

本提交修复上一个提交引入的 MQTT 组网命令不生效问题：对比平台下发（组网成功）与 App 下发（失败）的报文，唯一实质差异是 `value.join_second` 的类型——平台下发为字符串 `"60"`，App 下发为数字 `60`，而网关固件按字符串解析该字段，数字会被静默忽略。修改仅一处：`buildPairingJson` 中 `join_second` 的取值追加 `.toString()` 转为字符串，并加注释说明该结论；报文其余字段（`version`、`sequence=timestamp*1000` 等）不变。已真机验证：字符串版本的命令能触发网关返回「Permit join successful!」。

#### 15.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 1 |

#### 15.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `buildPairingJson` | `ui/gateway/GatewayDetailViewModel.kt:821` |

#### 15.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 15.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `buildPairingJson`（修改） | 组装经本地 broker 下发的组网命令 JSON 报文：按 `version 2.0`/`flowDirection 0`/`controlType control.func`/`vendor rexense` 协议头，`sequence` 取时间戳×1000 的字符串，`data[]` 填入网关 `model`/`deviceId` 与 `pairingCode()`，`value.join_second` 改为字符串形式（网关固件按字符串解析，数字会被静默忽略） | 无参；读取成员 `_gwInfo`（UDP 心跳发现的网关 model/deviceId/mac）、`ip`（兜底 deviceId）、`_pairingSeconds`（组网时长秒），调用 `pairingCode()` 生成命令码 | 返回 `String`：组网命令 JSON 报文文本，交由 `startPairingViaLocalMqtt` 发布到 `command/down` topic | — |

<a id="commit-016"></a>

### 16. `75ad940` feat: 终端改为手动连接 + 新增网关重启命令按钮

**时间**：2026-12-11 16:45:28 +0800　**作者**：atlantz　**变更规模**：1 个文件，+39 / −5 行

#### 16.1 提交更改描述

本提交把网关详情页的终端连接方式从自动改为手动，并在终端页新增网关重启快捷命令。此前进入详情页会由 `LaunchedEffect` 自动调用 `connectTerminal()` 建立 SSH/Telnet 连接，现在该自动连接被移除，改为在终端页显示「连接」按钮：按钮文案随连接状态在「连接 / 连接中... / 已连接」间切换，连接中与已连接时均禁用，输入框占位提示也改为「未连接（点上方「连接」）」。「重启网关」按钮仅在已连接时可用，点击先弹确认对话框（提示将执行 `reboot`、SSH/Telnet 连接会断开、需等待约 1 分钟后重新连接），确认后经既有 `sendCommand` 通道下发 `reboot` 命令重启网关。

#### 16.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 39 | 5 |

#### 16.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:51` |
| 修改 | `TerminalTab` | `ui/gateway/GatewayDetailScreen.kt:110` |

#### 16.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 16.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewayDetailScreen`（修改） | 网关详情页骨架：按 `ip` 创建 ViewModel 并依据 `type` 组装 Tab 列表与状态栏文案；本提交移除进入页面时自动调用 `vm.connectTerminal()` 的 `LaunchedEffect`，终端改为由用户在终端页点击「连接」手动发起 SSH/Telnet 连接 | `ip`：网关 IP（作 ViewModel key 并用于状态栏显示）；`type`：网关类型 `GwType`（决定 Tab 集合）；收集 `terminalState`/`gwInfo` 状态 | 无返回；渲染顶部状态栏（连接状态 + 型号/OTA/HTTP/MQTT 端口）、`TabRow` 与各 Tab 页内容 | — |
| `TerminalTab`（修改） | 终端页：原「重连」按钮改为状态感知的「连接」按钮（未连接显示「连接」、连接中「连接中...」、已连接「已连接」，连接中/已连接时禁用）；新增「重启网关」按钮（仅已连接可用），点击弹确认对话框后经 `vm.sendCommand` 下发 `reboot` 重启网关；终端视图与命令输入逻辑不变 | `vm`：`GatewayDetailViewModel`，收集 `terminalLines`/`terminalState`（SSH 或 Telnet 连接状态） | 无返回；渲染连接/重启按钮行、`TerminalView` 回显区与命令输入框、重启确认 `AlertDialog` | — |

<a id="commit-017"></a>

### 17. `698d3a3` feat: PLC 网关日志/数据库路径支持（jinyun 目录）+ 独立 telnet 流式日志

**时间**：2026-12-11 17:19:43 +0800　**作者**：atlantz　**变更规模**：3 个文件，+268 / −17 行

#### 17.1 提交更改描述

本次提交为 PLC 网关补齐日志与数据库功能：经真机（109/87）探明其日志位于 `/customer/jinyun/log/logclass-debug*.log`、数据库为 `/customer/jinyun/data/lme_devices.db`（SQLite 3），据此新增 `logGlob`/`dbGlob`/`defaultLogSource`，把日志与数据库路径、默认实时日志命令按网关类型分派，日志列表改为活跃主文件（不带轮转后缀）排最前。由于 PLC 网关没有 SSH，新增 `TelnetSessionManager.oneShotExec` 一次性 telnet 连接执行命令，命令执行与文件下载统一收口到 `gwExec`/`gwFetchFile`，二进制文件（数据库）在网关侧 `base64` 编码后回传解码，避免 pty 损坏内容。PLC 实时日志不再依赖交互终端通道，改用新增的独立 `TelnetStream` 流式会话（登录后 `tail -f`、按行回调），输出到日志 Tab 专用缓冲（上限 1000 行），停止与页面销毁时自动断开；zigbee 网关行为基本不变，仅在交互命令前新增 `ensureTerminal` 连接等待。真机验证 109 的日志列表、实时流入与数据库打开均正常。

#### 17.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/telnet/TelnetSessionManager.kt` | 136 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 7 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 125 | 16 |

#### 17.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `oneShotExec` | `net/telnet/TelnetSessionManager.kt:165` |
| 新增 | `drain` | `net/telnet/TelnetSessionManager.kt:181` |
| 新增 | `drain` | `net/telnet/TelnetSessionManager.kt:242` |
| 新增 | `start` | `net/telnet/TelnetSessionManager.kt:228` |
| 新增 | `stop` | `net/telnet/TelnetSessionManager.kt:290` |
| 新增 | `logGlob` | `ui/gateway/GatewayDetailViewModel.kt:215` |
| 新增 | `dbGlob` | `ui/gateway/GatewayDetailViewModel.kt:219` |
| 新增 | `defaultLogSource` | `ui/gateway/GatewayDetailViewModel.kt:222` |
| 新增 | `gwExec` | `ui/gateway/GatewayDetailViewModel.kt:226` |
| 新增 | `gwFetchFile` | `ui/gateway/GatewayDetailViewModel.kt:236` |
| 新增 | `ensureTerminal` | `ui/gateway/GatewayDetailViewModel.kt:537` |
| 新增 | `startPlcLogStream` | `ui/gateway/GatewayDetailViewModel.kt:574` |
| 新增 | `stopPlcLogStream` | `ui/gateway/GatewayDetailViewModel.kt:591` |
| 修改 | `LogTab` | `ui/gateway/GatewayDetailScreen.kt:261` |
| 修改 | `startLog` | `ui/gateway/GatewayDetailViewModel.kt:434` |
| 修改 | `stopLog` | `ui/gateway/GatewayDetailViewModel.kt:441` |
| 修改 | `listRexLogs` | `ui/gateway/GatewayDetailViewModel.kt:495` |
| 修改 | `tailRexLog` | `ui/gateway/GatewayDetailViewModel.kt:552` |
| 修改 | `downloadRexLog` | `ui/gateway/GatewayDetailViewModel.kt:597` |
| 修改 | `listDbFiles` | `ui/gateway/GatewayDetailViewModel.kt:668` |
| 修改 | `openDb` | `ui/gateway/GatewayDetailViewModel.kt:699` |
| 修改 | `onCleared` | `ui/gateway/GatewayDetailViewModel.kt:1189` |

#### 17.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增类 `TelnetStream`（`TelnetSessionManager.kt`，独立 telnet 流式会话：登录后执行持续输出命令并按行回调，与交互终端互不影响），含成员 `client`/`running`/`thread`。
- `GatewayDetailViewModel` 新增成员 `plcLogStream`（当前 PLC 流式日志会话）与 `_plcLogLines`/`plcLogLines`（日志 Tab 专用行缓冲 StateFlow，最多保留 1000 行）；`_selectedRex` 初始值由固定的 `/var/log/rex_gw_zbridge.log` 改为空串，改由日志列表结果自动选中。
- `TelnetSessionManager` 新增 companion object 内 one-shot 执行注释与 `TelnetStream` 类文档注释；`GatewayDetailViewModel` 补充按网关类型分派路径/通道、telnet base64 下载等说明注释，多个函数 doc 注释改为中文并反映新逻辑。

#### 17.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `oneShotExec`（新增） | 为无 SSH 的 PLC 网关提供一次性 telnet 执行：以 5 秒超时连接 host:port，按固定节奏登录——等 1.5 秒收 banner 后发用户名、等 1.2 秒发密码、再等 1.5 秒过 shell 提示符——随后发出命令，用 `drain` 收集 `outputWaitMs`（默认 8 秒）内的输出，finally 断开；整体 runCatching 包裹，异常返回 null | `host`/`port` 网关地址与 telnet 端口，`user`/`pass` 登录凭据，`command` 要执行的命令，`outputWaitMs` 输出收集时长（毫秒，默认 8000） | 命令输出 `String?`（已去 ANSI 转义），失败为 null；副作用：建立并断开一次性 telnet 连接 | — |
| `drain`（新增） | `oneShotExec` 内的局部读取函数：在 ms 毫秒时限内循环读取 telnet 输入流（无数据时休眠 30 毫秒），拼接后去除 ANSI 转义返回 | `ms` 等待时长（毫秒）；读取所在一次性会话的 telnet 输入流 `ins` | 该时段内收到的输出 `String`（已去 ANSI 转义） | — |
| `drain`（新增） | `TelnetStream.start` 内的局部读取函数：在 ms 毫秒时限内循环读取流式会话的 telnet 输入流并去除 ANSI 转义，用于登录各阶段等待与输出缓冲 | `ms` 等待时长（毫秒）；读取 `TelnetStream` 会话的 telnet 输入流 `ins` | 该时段内收到的输出 `String`（已去 ANSI 转义） | — |
| `start`（新增） | 启动名为 telnet-stream 的守护线程：连接 telnet 登录后发出 command（如 tail -f），循环按行读取输出（去回车与 ANSI、跳过空行）逐行回调 `onLine`，直到 running 被置 false | 无参；读取构造参数 `host`/`port`/`user`/`pass`/`command`/`onLine` | 返回 `Boolean`（已运行直接 true，否则启动线程后 true）；副作用：建立 telnet 连接、逐行回调 `onLine`、写 PLC_LOG 日志 | — |
| `stop`（新增） | 停止流式会话：置 running 为 false 使读取循环退出，并断开 telnet 连接、清空 client 引用 | 无参；读取成员 `running`/`client` | 无返回；副作用：结束流式线程并断开 telnet 连接 | — |
| `logGlob`（新增） | 按网关类型返回日志目录通配路径：PLC 为 `/customer/jinyun/log/*.log`，其余类型为 `/var/log/rex*` | 无参；读取成员 `type`（当前网关类型） | 日志 glob 路径 `String` | — |
| `dbGlob`（新增） | 按网关类型返回数据库文件通配路径：PLC 为 `/customer/jinyun/data/*.db`，其余类型为 `/root/*.db` 与 `/root/database*` | 无参；读取成员 `type`（当前网关类型） | 数据库 glob 路径 `String` | — |
| `defaultLogSource`（新增） | 按网关类型返回默认实时日志命令：PLC 为 `tail -f /customer/jinyun/log/logclass-debug.log`，其余为 `logread -f` | 无参；读取成员 `type`（当前网关类型） | 日志命令 `String` | — |
| `gwExec`（新增） | 按网关类型分派命令执行通道：非 PLC 走 `ssh.execCmd`；PLC 无 SSH，取设备凭据（无则用默认用户名密码）经 `oneShotExec` 一次性 telnet 执行 | `command` 要在网关执行的 shell 命令；读取成员 `type`/`ip`、SharedPreferences 设备凭据 | 命令输出 `String`；失败抛 `IllegalStateException`（Telnet 执行失败） | — |
| `gwFetchFile`（新增） | 下载网关文件：非 PLC 直接 `ssh.fetchFile`；PLC 经 telnet 执行 base64 命令（等待 15 秒），过滤输出中非 base64 字符并补齐后解码写入本地，避免 pty 损坏二进制 | `remotePath` 网关侧文件路径，`localFile` 本地目标文件；读取成员 `type`/`ip`、SharedPreferences 设备凭据 | 无返回；副作用：把解码后的文件内容写入 `localFile` | — |
| `ensureTerminal`（新增） | 确保交互终端通道就绪：发起 `connectTerminal` 后 15 秒内每 300 毫秒轮询，PLC 检查 telnet、其余检查 ssh 的状态是否已连接，超时判失败 | 无参；读取成员 `type` 及 telnet/ssh 的连接状态流 | `Boolean`，通道在时限内变为 CONNECTED 为 true，超时为 false | — |
| `startPlcLogStream`（新增） | 启动 PLC 独立 telnet 流式实时日志：先停止旧会话并清空缓冲，取设备凭据后创建 `TelnetStream` 执行 tail -f 选中日志，每行回调追加到 `_plcLogLines` 并限制最多 1000 行 | 无参；读取 `_selectedRex`（选中日志路径）、SharedPreferences 设备凭据 | 无返回；副作用：写配对日志、启动流式会话并更新 `_plcLogLines` | — |
| `stopPlcLogStream`（新增） | 停止 PLC 流式日志：调用当前 `TelnetStream` 的 stop 断开 telnet，并把成员引用置空 | 无参；读取成员 `plcLogStream` | 无返回；副作用：断开流式会话，`plcLogStream` 置 null | — |
| `LogTab`（修改） | 日志 Tab 的输出行来源按网关类型分派：PLC 取独立流式缓冲 `plcLogLines` 包装为 OUTPUT 终端行，其余类型仍用交互终端 `terminalLines`，界面其余部分不变 | `vm` 网关详情 ViewModel；读取其 `plcLogLines`/`terminalLines`/`type` 等状态 | 无返回；渲染日志 Tab（模式切换、日志文件选择、实时查看/停止/下载按钮、TerminalView 日志区） | — |
| `startLog`（修改） | 开始实时日志前先经 `ensureTerminal` 等待终端连接完成（未连上则放弃），再按网关类型向 telnet 或 ssh 发送 `_logSource` 中的日志命令 | 无参；读取 `_logSource`（日志命令）与成员 `type` | 无返回；副作用：向 telnet/ssh 会话发送日志命令 | — |
| `stopLog`（修改） | 停止日志：PLC 改为停止独立流式会话（`stopPlcLogStream`）后直接返回，不再向 telnet 发 Ctrl-C；其余类型仍向 ssh 发送 Ctrl-C（0x03）中断 tail | 无参；读取成员 `type` | 无返回；副作用：停止流式会话或向 ssh 发送 Ctrl-C | — |
| `listRexLogs`（修改） | 列日志文件改经 `gwExec` 按类型执行、路径用 `logGlob`（PLC 为 jinyun log 目录）；行去 ANSI 后按 ls -l 解析，活跃主文件（无轮转后缀）排最前，PLC 下默认命令换成 tail -f，诊断与失败信息写入 `_savedPath` 展示 | 无参；读取成员 `type`/`_selectedRex`/`_logSource` | 无返回；更新 `_rexFiles`/`_selectedRex`/`_logSource`/`_savedPath`/`_busy` | — |
| `tailRexLog`（修改） | 实时查看日志：PLC 改为调用 `startPlcLogStream` 走独立流式会话并返回；其余类型先 `ensureTerminal`（失败提示写入 `_savedPath`）再向 ssh 发送 tail -f 选中日志 | 无参；读取 `_selectedRex`（选中日志路径）与成员 `type` | 无返回；副作用：启动 PLC 流式会话或向 ssh 发送 tail -f 命令 | — |
| `downloadRexLog`（修改） | 下载选中日志到手机：文件获取改经 `gwFetchFile` 统一分派（PLC 走 telnet base64，其余走 SSH），仍按原文件名加时间戳写入 logs 目录并提示结果 | 无参；读取 `_selectedRex`（选中日志路径） | 无返回；副作用：写本地日志文件、更新 `_savedPath`/`_logSaving` | — |
| `listDbFiles`（修改） | 列出网关数据库文件：ls 命令改经 `gwExec` 执行、路径按 `dbGlob` 分派（PLC 为 `/customer/jinyun/data/*.db`），解析 ls -la 与过滤 -wal/-shm 的逻辑不变 | 无参；读取成员 `type` | 无返回；更新 `_dbFiles`，失败写 `_dbError` | — |
| `openDb`（修改） | 打开网关数据库：下载改经 `gwFetchFile`（PLC 走 telnet base64 中转），拉到本地缓存后以只读方式打开 SQLite，查询表清单与各表行数并更新状态 | `path` 网关侧数据库文件路径（如 `/customer/jinyun/data/lme_devices.db`） | 无返回；更新 `_dbTables`/`_dbOpenFile`/`_dbSelectedTable`/`_dbRows`/`_dbError`/`_dbBusy` | 网关数据库（网关侧，经 telnet base64 拉取后以 `SQLiteDatabase` 只读打开）· SELECT sqlite_master 表清单 + 各表 COUNT(*) 行数 |
| `onCleared`（修改） | ViewModel 销毁清理中新增调用 `stopPlcLogStream()` 断开 PLC 流式日志会话，其余清理（关闭数据库句柄、停止发现服务）不变 | 无参 | 无返回；副作用：停止流式会话、关闭 `dbHandle`、停止 discovery | 网关数据库（本地缓存副本）· close 关闭 `SQLiteDatabase` 只读连接 |

<a id="commit-018"></a>

### 18. `5425ce2` fix: telnet 会话使用后发送 exit 正常登出，防止设备端会话残留堆积

**时间**：2026-12-11 17:31:49 +0800　**作者**：atlantz　**变更规模**：3 个文件，+55 / −7 行

#### 18.1 提交更改描述

PLC 网关的 telnetd 会为每个连接 fork 一个 login/sh 进程，客户端此前用完直接断开 TCP，会在设备端留下残留会话进程，多次操作后可能耗尽或干扰设备。本次提交让 telnet 会话用完先发送 `exit` 正常登出再断开：`TelnetSessionManager.oneShotExec` 输出收集完成后写入 `exit` 并再 drain 半秒，`TelnetStream.stop()` 在断开前写入 `exit` 并等待 300 毫秒。同时 `oneShotExec` 与 `TelnetStream.start` 内部的 telnet 登录等待由固定延时 drain 改为响应式 `waitUntil`——读到密码提示（或 login 重新出现）、shell 提示符 `# ` 才继续下一步，各最多等 4 秒，避免慢设备上登录节奏错位。另外数据库 Tab 标题按网关类型显示对应目录，`listDbFiles` 去掉仅匹配 /root/ 路径的行过滤，使 PLC 的 `/customer/jinyun/data` 目录文件也能列出。

#### 18.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/telnet/TelnetSessionManager.kt` | 47 | 4 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 6 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 2 | 2 |

#### 18.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `waitUntil` | `net/telnet/TelnetSessionManager.kt:197` |
| 新增 | `waitUntil` | `net/telnet/TelnetSessionManager.kt:277` |
| 修改 | `oneShotExec` | `net/telnet/TelnetSessionManager.kt:165` |
| 修改 | `start` | `net/telnet/TelnetSessionManager.kt:249` |
| 修改 | `stop` | `net/telnet/TelnetSessionManager.kt:327` |
| 修改 | `DatabaseTab` | `ui/gateway/GatewayDetailScreen.kt:664` |
| 修改 | `listDbFiles` | `ui/gateway/GatewayDetailViewModel.kt:668` |

#### 18.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 18.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `waitUntil`（新增） | `oneShotExec` 内的响应式等待局部函数：逐字节读取 telnet 输出，累积内容（去 ANSI 后）包含任一标记串即提前返回，否则读到超时，用于慢设备上按提示符节奏完成登录 | `markers` 要等待的输出标记（如密码提示、shell 提示符），`ms` 最长等待毫秒数；读取一次性会话的 telnet 输入流 | 已累积的输出 `String`（去 ANSI），读到标记时提前返回 | — |
| `waitUntil`（新增） | `TelnetStream.start` 内的响应式等待局部函数：读到任一标记（密码提示或 shell 提示符）才继续后续登录步骤，超时返回已读内容，避免固定延时在慢设备上错位 | `markers` 输出标记串，`ms` 最长等待毫秒数；读取流式会话的 telnet 输入流 | 已累积的输出 `String`（去 ANSI） | — |
| `oneShotExec`（修改） | 一次性 telnet 执行改为响应式登录并在用完正常登出：发用户名后不再盲等 1.2 秒，改用新增局部 `waitUntil` 等到密码提示（或 login 重新出现）、再等到 shell 提示符 `# ` 才发命令（各最多 4 秒），避免慢设备登录错位；输出收集完成后写入 `exit` 并 drain 0.5 秒正常登出再断开，防止设备端会话进程残留堆积 | `host`/`port` 网关地址与 telnet 端口，`user`/`pass` 登录凭据，`command` 要执行的命令，`outputWaitMs` 输出收集时长（毫秒，默认 8000） | 命令输出 `String?`（已去 ANSI 转义），失败为 null；副作用：建立 telnet 连接，发送 `exit` 后断开 | — |
| `start`（修改） | 流式会话登录改为响应式：发用户名后等密码提示（或 login 重新出现）、发密码后等 shell 提示符再发命令，替代原固定延时以避免慢设备登录错位；连接、按行回调等其余逻辑不变 | 无参；读取构造参数 `host`/`port`/`user`/`pass`/`command`/`onLine` | 返回 `Boolean`（已运行或线程启动后为 true）；副作用：建立 telnet 连接、逐行回调 `onLine` | — |
| `stop`（修改） | 停止流式会话时先向设备写入 `exit` 正常登出并等待 300 毫秒，再断开 telnet 连接并清空引用，防止设备端会话进程残留堆积 | 无参；读取成员 `running`/`client` | 无返回；副作用：发送 exit、断开 telnet 连接、`client` 置 null | — |
| `DatabaseTab`（修改） | 数据库 Tab 顶部标题按网关类型显示对应目录：PLC 显示「网关 /customer/jinyun/data 下的 SQLite 数据库」，其余类型仍为 /root 目录文案；文件列表、表浏览与查询功能不变 | `vm` 网关详情 ViewModel；读取其 `type` 及 `dbFiles`/`dbTables`/`dbRows`/`dbError` 等状态 | 无返回；渲染数据库 Tab（标题、数据库文件卡片、表清单、自定义查询输入与结果表格） | — |
| `listDbFiles`（修改） | 列出网关数据库文件时去掉仅匹配 /root/ 路径的行过滤，使 PLC 在 /customer/jinyun/data 目录下的数据库文件也能入选，ls 解析与 -wal/-shm 过滤逻辑不变 | 无参；读取成员 `type`（经 `gwExec`/`dbGlob` 间接决定执行的 ls 命令） | 无返回；更新 `_dbFiles`，失败写 `_dbError` | — |

<a id="commit-019"></a>

### 19. `b52165d` fix: PLC 详情页等待 telnet 登录完成后再执行命令

**时间**：2026-12-11 17:55:48 +0800　**作者**：atlantz　**变更规模**：2 个文件，+70 / −15 行

#### 19.1 提交更改描述

PLC 详情页此前命令下发过早：`TelnetSessionManager` 的 CONNECTED 状态仅表示 TCP 已建立，PLC 的用户名/密码登录由 ViewModel 在连接后延迟补发，数据库/日志 Tab 的 `ensureTerminal` 一旦看到 CONNECTED 就放行，命令抢先发到 login 提示符导致认证失败、连接断开（PLC_DB 诊断日志确认出现 `(none) login: ls -la …`）。本次修复引入登录完成标志：`TelnetSessionManager` 新增 `_loggedIn`/`loggedIn` StateFlow 与 `markLoggedIn()`，由 ViewModel 登录序列结束后调用，连接与断开时自动复位；`ensureTerminal` 的 PLC 分支改为同时等待 CONNECTED 与 loggedIn 才放行，超时由 15 秒延长到 20 秒。同时 PLC 的 ls 类命令不再经 `oneShotExec` 新建会话，改由新增 `plcExecViaTerminal` 复用已登录的交互终端、从终端输出增量提取结果，避开与 PLC telnetd 的会话兼容问题；`oneShotExec` 与 `TelnetStream.start` 的登录节奏改回固定延时盲发（注释说明高频 recv 轮询会使 PLC 的 telnetd/shell 会话进入异常状态）。另外 `gwExec`/`gwFetchFile` 执行前先停掉实时日志流避免并发会话，数据库下载增加 SQLite 文件头校验。真机验证：PLC 数据库列表正确显示 `lme_devices.db`，状态栏显示已连接。

#### 19.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/telnet/TelnetSessionManager.kt` | 18 | 4 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 52 | 11 |

#### 19.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `markLoggedIn` | `net/telnet/TelnetSessionManager.kt:36` |
| 新增 | `plcExecViaTerminal` | `ui/gateway/GatewayDetailViewModel.kt:270` |
| 修改 | `connect` | `net/telnet/TelnetSessionManager.kt:67` |
| 修改 | `cleanup` | `net/telnet/TelnetSessionManager.kt:164` |
| 修改 | `oneShotExec` | `net/telnet/TelnetSessionManager.kt:176` |
| 修改 | `start` | `net/telnet/TelnetSessionManager.kt:262` |
| 修改 | `gwExec` | `ui/gateway/GatewayDetailViewModel.kt:226` |
| 修改 | `gwFetchFile` | `ui/gateway/GatewayDetailViewModel.kt:238` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:338` |
| 修改 | `listRexLogs` | `ui/gateway/GatewayDetailViewModel.kt:520` |
| 修改 | `ensureTerminal` | `ui/gateway/GatewayDetailViewModel.kt:568` |
| 修改 | `listDbFiles` | `ui/gateway/GatewayDetailViewModel.kt:702` |

#### 19.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `TelnetSessionManager` 新增属性 `_loggedIn`（私有 `MutableStateFlow<Boolean>`）与对外 `loggedIn` StateFlow，表示 TCP 已连且登录流程（用户名/密码）完成；由外部（ViewModel autoLogin）在登录序列完成后经 `markLoggedIn` 置位。
- `GatewayDetailViewModel` 新增类级 KDoc，说明 `plcExecViaTerminal` 的用途（PLC 经已连接交互终端执行命令并从输出增量提取结果，返回新增行、连接失败返回 null）。

#### 19.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `markLoggedIn`（新增） | 把 telnet 会话的登录完成标志置为 true，供 `ensureTerminal` 在 PLC 用户名/密码登录序列结束后再放行命令 | 无参；操作成员 `_loggedIn` 状态流 | 无返回；副作用：`_loggedIn` 置 true，对外 `loggedIn` StateFlow 更新 | — |
| `plcExecViaTerminal`（新增） | PLC 经已登录的交互 telnet 终端执行命令：确认终端就绪后发送命令、等 2.5 秒，从终端输出增量中提取结果行（剔除空行、命令回显与提示符行），避开 oneShotExec 与 telnetd 的会话兼容问题 | `command` 要在网关执行的 shell 命令；读取 telnet 会话的 `lines` 输出缓冲与连接状态 | 新增输出行 `List<String>?`；终端未连接返回 null | — |
| `connect`（修改） | 建立 telnet 交互连接：已在运行直接返回；清空行缓冲并把登录标志 `_loggedIn` 复位为 false（防止上次会话的登录状态残留到新连接），置 CONNECTING 后创建 TelnetClient 并注册 vt100 终端类型、回显、suppress-ga 选项（静默接受远端 WILL），连接成功保存 `client`、启动读线程并置 CONNECTED，失败置 ERROR 并 `cleanup` | `host`/`port` 目标网关的 telnet 地址与端口；读取 `running` 运行标志 | 无返回；副作用：清空行缓冲、复位 `_loggedIn`，`_state` 置 CONNECTING/CONNECTED/ERROR，保存 `client` 并启动读线程；失败时 `cleanup` | — |
| `cleanup`（修改） | 清理 telnet 会话时把登录标志复位为 false，与断开连接、置空 client、状态回到 DISCONNECTED 一同执行 | 无参 | 无返回；副作用：复位 `_loggedIn`、断开 telnet、更新连接状态 | — |
| `oneShotExec`（修改） | 一次性 telnet 执行的登录节奏由上一版的 `waitUntil` 标记轮询改回固定延时盲发：发用户名后 `drain(1500)`、发密码后 `drain(2000)` 等 shell 提示符（注释说明盲发节奏真机验证可靠，高频 recv 轮询会使 PLC 的 telnetd/shell 会话进入异常状态）；5 秒连接超时、收集 `outputWaitMs` 输出与发送 `exit` 正常登出等其余逻辑不变 | `host`/`port` 网关地址与 telnet 端口，`user`/`pass` 登录凭据，`command` 要执行的命令，`outputWaitMs` 输出收集时长（毫秒，默认 8000） | 命令输出 `String?`（已去 ANSI 转义），失败为 null；副作用：建立 telnet 连接，发送 `exit` 后断开 | — |
| `start`（修改） | 流式会话登录改回固定延时盲发（发用户名后 drain 1.5 秒、发密码后 drain 2 秒），替换上一版的 waitUntil 标记轮询——高频轮询会使 PLC 的 telnetd/shell 会话异常；连接与按行回调逻辑不变 | 无参；读取构造参数 `host`/`port`/`user`/`pass`/`command`/`onLine` | 返回 `Boolean`（已运行或线程启动后为 true）；副作用：建立 telnet 连接、逐行回调 `onLine` | — |
| `gwExec`（修改） | PLC 分支执行命令前先调用 `stopPlcLogStream` 停掉实时日志流，避免 telnetd 单会话限制下并发会话挂起；其余按类型分派（非 PLC 走 ssh，PLC 走 oneShotExec）不变 | `command` 要执行的 shell 命令；读取成员 `type`/`ip`、SharedPreferences 设备凭据 | 命令输出 `String`；失败抛 `IllegalStateException`（Telnet 执行失败） | — |
| `gwFetchFile`（修改） | PLC 下载文件前先停实时日志流；base64 解码后校验内容不少于 100 字节且以 SQLite format 3 文件头开头，异常（如误收到登录提示）抛错而不写本地文件 | `remotePath` 网关侧文件路径，`localFile` 本地目标文件；读取成员 `type`/`ip`、SharedPreferences 设备凭据 | 无返回；副作用：校验通过后把解码内容写入 `localFile`，校验失败抛 `IllegalStateException` | 网关数据库（网关侧，经 telnet base64 拉取）· 校验文件头为 SQLite format 3 |
| `connectTerminal`（修改） | PLC 分支连接 telnet 成功后按固定节奏补发用户名与密码，多等 1.2 秒让 shell 提示符出现，再调用 `markLoggedIn` 登记登录完成，供后续 `ensureTerminal` 判断 | 无参；读取成员 `ip`/`type`、UDP 心跳发现的端口、SharedPreferences 设备凭据 | 无返回；副作用：发起连接、发送登录凭据、保存设备凭据、置登录标志 | — |
| `listRexLogs`（修改） | 列日志文件：PLC 改经 `plcExecViaTerminal` 复用已登录交互终端执行 ls（不再 oneShotExec 新建会话），终端未连接时提示并中止；其余类型仍走 `ssh.execCmd`，解析与活跃主文件排序不变 | 无参；读取成员 `type`/`_selectedRex`/`_logSource` 及 telnet 终端状态 | 无返回；更新 `_rexFiles`/`_selectedRex`/`_logSource`/`_savedPath`/`_busy` | — |
| `ensureTerminal`（修改） | PLC 分支改为同时等待 telnet CONNECTED 与 `loggedIn`（TCP 连上且登录序列完成）才放行命令，超时由 15 秒延长到 20 秒；其余类型仍只等 ssh CONNECTED | 无参；读取成员 `type`、telnet 的 `state`/`loggedIn`、ssh 的 `state` | `Boolean`，条件满足返回 true，20 秒超时返回 false | — |
| `listDbFiles`（修改） | 列数据库文件：PLC 改经 `plcExecViaTerminal` 复用已登录交互终端执行 ls，终端未连接时写错误提示并中止；其余类型仍走 `ssh.execCmd`，解析与 -wal/-shm 过滤不变 | 无参；读取成员 `type` 及 telnet 终端状态 | 无返回；更新 `_dbFiles`，失败或未连接写 `_dbError` | — |

<a id="commit-020"></a>

### 20. `00e0cfd` feat: PLC 网关文件下载改用 TFTP 推送方案

**时间**：2026-12-11 18:03:37 +0800　**作者**：atlantz　**变更规模**：1 个文件，+36 / −17 行

#### 20.1 提交更改描述

此前 PLC 网关的文件下载走 telnet + base64 文本中转：受 telnetd 单会话限制，且整份文件要经文本输出清洗、补齐后再解码，链路脆弱。本次提交把 `gwFetchFile` 的 PLC 分支改为 TFTP 推送方案：App 在手机上起临时 TFTP 服务器（独立端口 1068，避开文件服务的 1069），经 telnet 发送一条 busybox `tftp -p -l <远端文件> <手机IP> 1068` 命令即返回（fire-and-forget，tftp 自行完成传输、不占 telnet 会话），随后轮询本地接收目录最多 20 秒，文件到达后复制到目标文件并在 finally 停掉服务器；执行前仍先停掉实时日志流。接收目录每次先清空旧文件，手机无局域网 IP、服务器启动失败或超时未收到文件都会明确抛错；上一版随 base64 方案加入的 SQLite 文件头校验一并移除。真机验证：`lme_devices.db` 完整推送到手机并正常打开，devices_info/link_info/scene_info/state_info/virtual_dev_infos 五表可正常浏览。

#### 20.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 36 | 17 |

#### 20.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `gwFetchFile` | `ui/gateway/GatewayDetailViewModel.kt:238` |

#### 20.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 20.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `gwFetchFile`（修改） | PLC 文件下载改用 TFTP 推送：停实时日志流后取手机局域网 IP，起临时 TFTP 服务器（端口 1068，避开文件服务 1069），经 telnet 一条 busybox tftp -p 命令触发网关推送（fire-and-forget），轮询最多 20 秒等文件到达再复制到目标文件并在 finally 停服务器；非 PLC 仍走 `ssh.fetchFile` | `remotePath` 网关侧文件路径，`localFile` 本地目标文件；读取成员 `type`/`ip`、手机本机 IPv4 地址、SharedPreferences 设备凭据 | 无返回；副作用：启停临时 TFTP 服务器、经 telnet 下发 tftp 命令、把收到的文件复制到 `localFile`；手机无 IP、服务器启动失败或超时未收到文件抛 `IllegalStateException` | — |

<a id="commit-021"></a>

### 21. `0e9114a` feat: 网关信息显示页面（zigbee + PLC）+ PLC 版本号/MQTT 信息读取

**时间**：2026-12-11 18:15:25 +0800　**作者**：atlantz　**变更规模**：2 个文件，+209 / −12 行

#### 21.1 提交更改描述

详情页新增「网关信息」Tab 并按网关类型区分内容：zigbee 网关沿用原「Web」Tab 的展示（版本/网络/组件/插件、MQTT 连接信息、子设备卡片），Tab 由「Web」改名为「网关信息」；PLC 网关则新增 `PlcInfoTab` 展示版本号、型号/厂商、MQTT 云端连接信息和子设备两列卡片。PLC 数据由新增的 `loadPlcGatewayInfo` 经交互终端通道（Telnet）采集：`grep plcp_run` 解析版本号 `LME_Vx.x.x`（跳过含 `grep` 的命令回显行，避免回显中的模式文本导致只显示「LME_V」），读取 `mqtt.info`、`product.info` 两个 JSON（新增局部函数 `extractJson` 截取首个 `{` 到最后一个 `}` 之间的内容），再经 TFTP 拉取 `/customer/jinyun/data/lme_devices.db` 本地查询子设备。同时把 PLC 文件列表读取改走交互终端通道（`oneShotExec` 对 PLC 输出易错位），并将 `plcExecViaTerminal` 的等待从 2.5 秒延长到 4 秒以适配 PLC shell 反应慢的特点。对使用者的可见效果是：PLC 网关详情页首位新增「网关信息」Tab，进入即自动加载并显示版本/型号/厂商、MQTT 服务器/端口/用户名/密码/ClientID 与子设备列表，且支持手动刷新。

#### 21.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 90 | 11 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 119 | 1 |

#### 21.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:865` |
| 新增 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:247` |
| 新增 | `extractJson` | `ui/gateway/GatewayDetailViewModel.kt:253` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:51` |
| 修改 | `plcExecViaTerminal` | `ui/gateway/GatewayDetailViewModel.kt:407` |

#### 21.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `PlcGatewayInfo` 与 `PlcDeviceCard`（均在 `GatewayDetailViewModel.kt`），分别承载 PLC 网关的版本/型号/厂商/MQTT 连接信息与子设备卡片的名称/MAC/型号/房间/状态。
- `GatewayDetailViewModel` 新增状态属性 `_plcInfo`/`plcInfo`（`PlcGatewayInfo?`）、`_plcDevices`/`plcDevices`（`List<PlcDeviceCard>`）、`_plcInfoLoading`/`plcInfoLoading`（`Boolean`）、`_plcInfoError`/`plcInfoError`（`String?`），供 `PlcInfoTab` 订阅渲染。
- `GatewayDetailScreen.kt` 增加文件级注释「网关信息（PLC，数据来自 telnet + lme_devices.db）」等非函数行改动；`GatewayDetailViewModel` 增加加载说明注释。

#### 21.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `PlcInfoTab`（新增） | 渲染 PLC 网关信息页：订阅 ViewModel 的 plcInfo/plcDevices/plcInfoLoading/plcInfoError 状态，进入时经 `LaunchedEffect` 自动触发加载；依次显示网关信息卡片（型号/厂商/版本号/子设备数）、MQTT 云端连接信息卡片（服务器/端口/用户名/密码/Client ID）以及子设备按两列一行的卡片列表（名称/MAC/型号/房间），顶部提供加载中禁用的「刷新」按钮 | 参数 `vm: GatewayDetailViewModel`（当前网关详情的 ViewModel，提供 PLC 信息状态流与加载入口） | 无返回；渲染 PLC 网关信息页 UI（两张信息卡片 + 子设备卡片网格 + 错误文本），进入时调用 `vm.loadPlcGatewayInfo()`、点击刷新按钮再次触发加载 | — |
| `loadPlcGatewayInfo`（新增） | 加载 PLC 网关信息：经 `plcExecViaTerminal` 依次执行 `grep -aom1 'LME_V[0-9.]*' /customer/jinyun/plcp_run` 取版本号（过滤含 `grep` 的回显行后用正则提取 `LME_V[0-9.]+`）、`cat /customer/jinyun/mqtt.info` 与 `cat /customer/jinyun/product.info` 并用局部 `extractJson` 截取 JSON，解析出 MQTT host/port/username/password/clientId 与 modelCode/vendorCode；再经 `gwFetchFile` TFTP 拉取 `/customer/jinyun/data/lme_devices.db` 到本地缓存后查询 `state_info` 与 `devices_info` 组装子设备卡片列表，更新状态流，异常时写错误文案 | 无参；读取成员变量（`telnet` 交互终端会话、`plcExecViaTerminal`/`gwFetchFile` 通道）、`DebugAssistApp.get()` 应用上下文的 cacheDir（存放拉取的 lme_devices.db 临时文件） | 无返回（Unit）；副作用：更新 `_plcInfo`（版本/型号/厂商/MQTT 连接信息）、`_plcDevices`（子设备列表）、`_plcInfoError`（失败时写「获取失败: …」）与 `_plcInfoLoading` 状态流；经 Telnet 执行 grep/cat 命令、经 TFTP 下载 lme_devices.db | `lme_devices.db（网关侧文件，经 TFTP 拉取到本地缓存后用 SQLiteDatabase 只读打开）· SELECT state_info 的 mac/data；SELECT devices_info 的 mac/pid/cloud_type/name/room · ORDER BY mac` |
| `extractJson`（新增） | 从终端输出行中提取 JSON 字符串：把行列表按换行拼接成文本，定位首个 `{` 与最后一个 `}` 的位置，两者有效且有序时返回该闭区间子串，否则返回 null（输入为 null 也返回 null） | 参数 `lines: List<String>?`（终端命令输出的文本行，可能为 null） | 返回 `String?`：截取出的 JSON 片段（首个 `{` 至最后一个 `}` 含两端），无效时为 null | — |
| `GatewayDetailScreen`（修改） | 调整详情页 Tab 布局与分发：zigbee 的「Web」Tab 改名为「网关信息」，PLC 网关的 Tab 列表首位新增「网关信息」；Tab 分发由 `when (tabs[tab])` 字符串比较改为先取 `tabName` 再按条件分发，「网关信息」在非 PLC 网关渲染原 `WebTab`、在 PLC 网关渲染新增的 `PlcInfoTab`，其余 Tab（终端/IPK 管理/日志/数据库/配网/MQTT）不变 | 参数 `ip: String`（网关 IP，作 ViewModel key）、`type: GwType`（网关类型，决定 Tab 列表） | 无返回；渲染网关详情页：状态栏、TabRow（按类型生成 Tab 列表）与当前 Tab 对应内容（终端/IPK 管理/日志/网关信息[PLC 为 PlcInfoTab，其余为 WebTab]/数据库/配网/MQTT） | — |
| `plcExecViaTerminal`（修改） | 经交互终端通道在 PLC 网关上执行命令：确认终端已连接后记录当前输出行数，发送命令并等待输出，再返回新增的非空、非命令回显、非提示符行；本次仅把发送后的固定等待从 2500 毫秒延长到 4000 毫秒，适配 PLC shell 反应慢的特点 | 参数 `command: String`（要在 PLC 网关终端执行的 shell 命令）；读取成员 `telnet`（已建立的 Telnet 会话及其输出行流） | 返回 `List<String>?`：命令新增输出行（去空白、去命令回显与 `~ #` 提示符行）的修剪文本，终端未连接时返回 null | — |

## 二、2026-12-12（61 个提交）

<a id="commit-022"></a>

### 22. `2f79b95` fix: 网关信息 Tab 加载前自动连接 SSH

**时间**：2026-12-12 09:01:25 +0800　**作者**：atlantz　**变更规模**：1 个文件，+2 / −0 行

#### 22.1 提交更改描述

修复网关信息 Tab 数据显示为「—」的问题：此前终端改为手动连接后，用户直接进入网关信息 Tab 时 SSH 尚未连接，`enrichDevicesFromDb` 经 SSH 拉取 `gateway.db` 失败被静默吞掉，导致插件的 MQTT 连接信息与子设备元数据（厂商/版本/模组/添加时间）全部显示为「—」。本次提交在 `fetchOverview` 拉取概览前先调用 `ensureTerminal` 自动连接 SSH（PLC 网关除外，其网关信息走 `PlcInfoTab` 的独立 Telnet/TFTP 通道），真机验证插件 MQTT 连接信息与子设备卡片元数据全部恢复显示。仅修改 `fetchOverview` 一个函数，新增 2 行。

#### 22.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 2 | 0 |

#### 22.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `fetchOverview` | `ui/gateway/GatewayDetailViewModel.kt:82` |

#### 22.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 22.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fetchOverview`（修改） | 拉取网关概览并补充设备元数据：本次在其开头新增判断——非 PLC 网关先调用 `ensureTerminal` 自动连接 SSH，保证后续 `enrichDevicesFromDb` 能经 SSH 拉取 `gateway.db`/`database_rexsdk` 合并插件 MQTT 连接信息与子设备元数据，避免终端未连接时拉库失败被吞、页面全部显示「—」 | 无参；读取成员变量 `type`（当前网关类型，PLC 例外不连 SSH）、`api`（网关 HTTP 接口，`/8080` 概览接口）、SSH 会话（经 `ensureTerminal` 建立） | 无返回（Unit）；副作用：更新 `_overview`/`_overviewLoading`/`_overviewError` 状态流，调用 `api.fetchOverview()` 取概览、`enrichDevicesFromDb()` 下载并解析网关侧数据库合并设备元数据，异常时写「获取失败: …（确认网关 Web 服务在 :8080）」 | — |

<a id="commit-023"></a>

### 23. `ff29c45` fix: PLC 网关信息 TFTP 下载加重试（手机 Wi-Fi UDP 入站偶发丢包）

**时间**：2026-12-12 09:18:07 +0800　**作者**：atlantz　**变更规模**：1 个文件，+37 / −23 行

#### 23.1 提交更改描述

修复 PLC 网关信息加载不可靠的问题：经诊断，网关 `tftp` 推送到开发机成功、到手机失败，原因是手机 Wi-Fi 对 UDP 入站存在间歇性丢包（此前 TCP 入站正常）。本次提交标题所述「加 3 次重试」在 diff 中并未以显式重试循环落地，实际改动为三方面：一是 `gwFetchFile` 的 PLC 分支改为先把远端文件 `cp` 成 `/tmp/gw_snap.db` 一致性快照再推送（运行中的库文件可能正被写入），TFTP 命令等待从 2 秒延长到 8 秒留足传输时间（会话提前断开会杀掉 `tftp` 进程），并按固定名 `gw_snap.db` 等待接收文件；二是 `loadPlcGatewayInfo` 对库快照逐表容错查询（运行中库的快照可能局部损坏），并在 `mqtt.info` 提取不到 JSON 时把原始输出写入错误信息便于诊断；三是 `plcExecViaTerminal` 的等待从 4 秒延长到 6 秒。真机验证 PLC 网关信息页完整显示版本号 `LME_V1.4.12`、云端 MQTT 连接信息（`mqtt.ikingcity.com:1883` 及凭据）与 4 台子设备卡片。

#### 23.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 37 | 23 |

#### 23.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:249` |
| 修改 | `gwFetchFile` | `ui/gateway/GatewayDetailViewModel.kt:370` |
| 修改 | `plcExecViaTerminal` | `ui/gateway/GatewayDetailViewModel.kt:423` |

#### 23.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 23.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadPlcGatewayInfo`（修改） | 加载 PLC 网关信息：本次为两处加固——`mqtt.info`/`product.info` 的原始输出先留存，`mqtt.info` 提取不到 JSON 时把原始输出写入 `_plcInfoError` 便于诊断并回退空对象；查询 TFTP 拉回的 lme_devices.db 时改为 `runCatching` 逐表容错（state_info 失败仅跳过，devices_info 失败且子设备列表为空才抛出），尽量展示可用数据 | 无参；读取成员变量 `telnet`（交互终端会话）、`gwFetchFile`/`plcExecViaTerminal` 通道、`DebugAssistApp.get()` 应用上下文 cacheDir（存放拉取的 lme_devices.db 快照） | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcDevices`/`_plcInfoError`/`_plcInfoLoading` 状态流；经 Telnet 执行 grep/cat 命令、经 TFTP 下载 lme_devices.db 快照 | `lme_devices.db（网关侧文件，经 TFTP 拉取快照到本地缓存后用 SQLiteDatabase 只读打开）· SELECT state_info 的 mac/data（runCatching 容错）；SELECT devices_info 的 mac/pid/cloud_type/name/room · ORDER BY mac（失败且无数据时才抛出）` |
| `gwFetchFile`（修改） | 从网关拉取文件到本地：非 PLC 仍走 `ssh.fetchFile`；PLC 分支本次改为先在网关执行 `cp '$remotePath' /tmp/gw_snap.db` 生成一致性快照（运行中的库可能正被写入）再用 busybox `tftp` 推送该快照，一次性等待输出从 2000 毫秒延长到 8000 毫秒（会话提前断开会杀掉 tftp 进程），并按固定名 `gw_snap.db` 在接收目录轮询等待（最多 20 秒）后复制到本地目标文件 | 参数 `remotePath: String`（网关侧文件路径）、`localFile: File`（本地保存目标）；读取成员 `type`/`ip`、`settings.deviceCred(ip)` 设备凭据、手机局域网 IP、端口 1068 的临时 TFTP 服务器（`SimpleTftpServer`） | 无返回（Unit，成功时 localFile 落地为下载内容）；副作用：清理并复用 cacheDir 下 `tftp_recv` 接收目录，起停临时 TFTP 服务器，经 `oneShotExec` 在网关执行 cp 与 tftp 命令，超时未收到文件抛出「网关未推送文件…」 | `lme_devices.db 等网关侧文件（PLC 分支经 cp 快照 + tftp 推送下载为 gw_snap.db 后复制到 localFile；非 PLC 分支经 ssh.fetchFile 下载）` |
| `plcExecViaTerminal`（修改） | 经交互终端通道在 PLC 网关执行命令：确认终端已连接后记录当前输出行数、发送命令并等待输出，返回新增的有效输出行；本次仅把发送后的固定等待从 4000 毫秒延长到 6000 毫秒，进一步适配 PLC shell 反应慢 | 参数 `command: String`（要在 PLC 网关终端执行的 shell 命令）；读取成员 `telnet`（已建立的 Telnet 会话及其输出行流） | 返回 `List<String>?`：命令新增输出行（去空白、去命令回显与 `~ #` 提示符行）的修剪文本，终端未连接时返回 null | — |

<a id="commit-024"></a>

### 24. `f81ce26` fix: PLC TFTP 下载改用系统分配临时端口，消除端口冲突

**时间**：2026-12-12 09:23:43 +0800　**作者**：atlantz　**变更规模**：2 个文件，+8 / −2 行

#### 24.1 提交更改描述

修复 PLC TFTP 下载偶发「临时 TFTP 服务器启动失败」的问题：根因是固定使用 1068 端口，连续操作时与未完全释放的上一个实例（或并发调用）冲突导致绑定失败。本次提交把 `gwFetchFile` 的 PLC 分支改为用 `SimpleTftpServer(recvDir, 0)` 让系统分配临时端口（端口 0 彻底避免与文件服务 1069 及其他实例的冲突），并在 `SimpleTftpServer.start` 绑定成功后把 `DatagramSocket` 的实际端口记入新增的 `localPort` 属性，`gwFetchFile` 再把这个实际端口拼进网关侧的 `tftp` 推送命令。真机验证 PLC 数据库 `lme_devices.db` 下载打开、5 表浏览正常。

#### 24.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/tftp/SimpleTftpServer.kt` | 5 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 2 |

#### 24.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `start` | `net/tftp/SimpleTftpServer.kt:51` |
| 修改 | `gwFetchFile` | `ui/gateway/GatewayDetailViewModel.kt:370` |

#### 24.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `SimpleTftpServer` 新增属性 `localPort`（`@Volatile var localPort: Int = 0`，`private set`，附注释「绑定后的实际端口（构造传 0 时由系统分配）」），在 `start` 绑定套接字后赋值为 `s.localPort`。
- `gwFetchFile` 中原「独立端口 1068，避开文件服务的 1069」的注释未随本次改动更新，仍描述旧固定端口，实际端口已改为系统分配。

#### 24.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `start`（修改） | 启动临时 TFTP 服务器：确保根目录存在后创建 `DatagramSocket` 绑定构造传入的端口并起守护接收线程，返回是否成功；本次新增在绑定成功后把套接字实际端口写入 `localPort` 属性，使端口传 0 由系统分配时调用方能得知真实端口 | 无参；读取构造传入的 `rootDir`（接收文件根目录）与 `port`（绑定端口，可为 0 表示系统分配）、运行状态 `running`/`isRunning` | 返回 `Boolean`：启动成功与否；副作用：创建绑定 `DatagramSocket`、启动名为 `tftp-listener` 的守护线程跑 `serveLoop` 接收循环、更新 `socket`/`localPort`/`running`/`isRunning`、写日志（失败时提示端口被占用） | — |
| `gwFetchFile`（修改） | 从网关拉取文件到本地：非 PLC 走 `ssh.fetchFile`；PLC 分支本次改用 `SimpleTftpServer(recvDir, 0)` 以系统分配的临时端口起服务器（取代固定 1068，消除与未释放实例或并发调用的端口冲突），读取 `server.localPort` 作为推送目标端口拼入网关命令（先 `cp` 出 `/tmp/gw_snap.db` 一致性快照再 `tftp` 推送），等待接收 20 秒后复制到本地文件 | 参数 `remotePath: String`（网关侧文件路径）、`localFile: File`（本地保存目标）；读取成员 `type`/`ip`、`settings.deviceCred(ip)` 设备凭据、手机局域网 IP、`server.localPort`（系统分配的 TFTP 端口） | 无返回（Unit，成功时 localFile 落地为下载内容）；副作用：起停临时 TFTP 服务器，清理复用 `tftp_recv` 接收目录，经 `oneShotExec` 在网关执行 cp 与 tftp 命令，服务器启动失败或 20 秒未收到文件时抛出异常 | `lme_devices.db 等网关侧文件（PLC 分支经 cp 快照 + tftp 推送下载为 gw_snap.db 后复制到 localFile；非 PLC 分支经 ssh.fetchFile 下载）` |

<a id="commit-025"></a>

### 25. `4c7ea90` fix: 批量会话收集与临时端口（PLC 网关信息单会话批量加载）

**时间**：2026-12-12 09:33:50 +0800　**作者**：atlantz　**变更规模**：2 个文件，+179 / −77 行

#### 25.1 提交更改描述

PLC 网关信息加载重构为「单会话批量拉取」：此前版本 grep、`mqtt.info`、`product.info` 各自在交互终端通道逐条执行（每条固定等待数秒），速度慢且对 PLC 输出错位敏感。本次在 `TelnetSessionManager` 新增 `oneShotBatch`（含内部收集函数 `drain`）：只登录一次（沿用真机验证可靠的盲发节奏），依次发送多条命令后统一收集全部输出再登出，命令自带 `__X__`/`__XE__` 起止标记供切分。`loadPlcGatewayInfo` 随之重写：先起系统临时端口的 TFTP 服务器，经一次 telnet 会话批量执行 5 组命令（版本 grep、`mqtt.info`、`product.info`、WiFi 的 `ssid` 与 `wlan0`/`eth0` ifconfig、`lme_devices.db` 快照经 `tftp` 推送），本地按标记切分并用正则解析出版本/型号/厂商/MQTT 连接信息，同时新增 WiFi 信息（SSID + 双网口 IP/MAC，经新增 `PlcWifiInfo` 数据类与 `_plcWifi`/`plcWifi` 状态流对外暴露）；数据库解析抽成新函数 `enrichPlcDevicesFromDb`，在 15 秒内轮询等待快照 `gw_snap.db` 到达后打开查询子设备；原 `extractJson` 局部函数因改用标记切分 + 正则解析而删除。原始批量输出落盘 `batch_raw.txt` 并打日志，便于现场排查。

#### 25.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/telnet/TelnetSessionManager.kt` | 54 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 125 | 77 |

#### 25.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `oneShotBatch` | `net/telnet/TelnetSessionManager.kt:247` |
| 新增 | `drain` | `net/telnet/TelnetSessionManager.kt:263` |
| 新增 | `section` | `ui/gateway/GatewayDetailViewModel.kt:299` |
| 新增 | `enrichPlcDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:355` |
| 删除 | `extractJson` | `ui/gateway/GatewayDetailViewModel.kt:255`（父提交行号） |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:260` |

#### 25.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增 `TelnetSessionManager.oneShotBatch` 及其内部 `drain`（KDoc 注明「单会话批量执行：登录一次，依次发送多条命令，收集全部输出后登出。命令应自带标记供调用方切分」）；盲发节奏登录（收 banner、发用户名/密码）、逐条发命令（间隔 150 毫秒）、收集输出与 `exit` 登出等主体均位于 `oneShotBatch` 函数体内。
- 新增数据类 `PlcWifiInfo`（`ssid`/`wifiIp`/`wifiMac`/`ethIp`/`ethMac`）与状态属性 `_plcWifi`（`MutableStateFlow<PlcWifiInfo?>`）、`plcWifi`（对外只读 `StateFlow`）。
- `loadPlcGatewayInfo` 的文档注释更新为「加载 PLC 网关信息：单次 telnet 会话批量拉取全部文件，本地再分析」。

#### 25.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `oneShotBatch`（新增） | 单次 telnet 会话批量执行多条命令：连接后按盲发节奏登录（先收 banner、发用户名、收提示、发密码、再等 shell 就绪），逐条发送命令（间隔 150 毫秒），读取 `collectMs` 毫秒内的输出后发 `exit` 登出并断开；命令需自带起止标记供调用方切分 | 参数 `host: String`/`port: Int`（网关 Telnet 地址端口）、`user: String`/`pass: String`（设备凭据，取自 `settings.deviceCred(ip)` 或默认）、`commands: List<String>`（待执行命令列表，输出需带 `__X__` 标记）、`collectMs: Long = 12000`（末尾统一收集时长，本提交调用传 15000） | 返回 `String?`：发送 `exit` 后末次收集（500 毫秒）得到的输出文本（已去 ANSI 转义）；此前各次读取（banner、登录应答、命令输出）仅用于盲发等待节奏，不进入返回值；任意环节异常时为 null；副作用：建立并断开一次性 `TelnetClient` 连接 | — |
| `drain`（新增） | `oneShotBatch` 内部的输出收集函数：在给定毫秒时限内持续读取 telnet 输入流字节拼入缓冲（无数据时休眠 30 毫秒轮询，读到流结束提前返回），到时后去除 ANSI 转义序列返回文本 | 参数 `ms: Long`（本次收集的时长，毫秒）；读取闭包捕获的 `TelnetClient` 输入流 `ins` | 返回 `String`：该时段收集到的、去除 ANSI 转义后的原始输出文本 | — |
| `section`（新增） | `loadPlcGatewayInfo` 内部的切分函数：从批量会话输出全文中截取起止标记之间的内容——先 `substringAfter(start)` 取起始标记之后、再 `substringBefore(end)` 截到结束标记前，并去除首尾空白 | 参数 `start: String`（起始标记，如 `__V__`）、`end: String`（结束标记，如 `__VE__`）；读取闭包捕获的 `text`（一次批量会话去 ANSI、去回车后的全部输出） | 返回 `String`：两个标记之间的输出片段（已修剪），标记缺失时为空串 | — |
| `enrichPlcDevicesFromDb`（新增） | 解析 TFTP 推送到达的 lme_devices.db 快照：只读打开后逐表容错查询——先读 `state_info` 建 mac 到状态数据的映射，再读 `devices_info`（按 mac 排序）组装子设备卡片（名称/MAC/型号/房间/状态），后者失败且尚未得到任何设备才抛出；整体包在 `runCatching` 中，成功才更新子设备列表 | 参数 `snapshot: File`（TFTP 接收目录中到达的 `gw_snap.db` 快照文件，即网关 `lme_devices.db` 的一致性快照） | 无返回（Unit）；副作用：解析成功时更新 `_plcDevices` 状态流；整个函数经 `runCatching` 包裹，失败静默不报错 | `lme_devices.db（网关侧快照文件 gw_snap.db，本地 SQLiteDatabase 只读打开）· SELECT state_info 的 mac/data（runCatching 容错）；SELECT devices_info 的 mac/pid/cloud_type/name/room · ORDER BY mac（失败且无数据时才抛出）` |
| `extractJson`（删除） | 原为 `loadPlcGatewayInfo` 内的局部工具函数：把终端输出行按换行拼接后，截取首个 `{` 到最后一个 `}` 之间的 JSON 子串（无效时返回 null），供 `org.json.JSONObject` 解析 `mqtt.info`/`product.info`；本提交改为标记切分 + 正则解析后删除 | 参数 `lines: List<String>?`（终端命令输出的文本行，可能为 null） | 返回 `String?`：截取出的 JSON 片段（首个 `{` 至最后一个 `}` 含两端），无效时为 null | — |
| `loadPlcGatewayInfo`（修改） | 重写为单会话批量加载：停 PLC 日志流、取手机局域网 IP 并起系统临时端口的 TFTP 服务器，经 `TelnetSessionManager.oneShotBatch` 一次 telnet 登录批量执行 5 组命令（版本 grep、`cat mqtt.info`、`cat product.info`、WiFi `ssid` 与 `wlan0`/`eth0` ifconfig、`cp` 快照后 `tftp` 推送 lme_devices.db），本地按 `__X__` 标记切分并正则解析出版本/型号/厂商/MQTT 五项与 WiFi 信息分别写入状态流，再 15 秒内轮询等待 `gw_snap.db` 到达后交给 `enrichPlcDevicesFromDb` 解析子设备；原始输出落盘 `batch_raw.txt` 便于排查 | 无参；读取成员变量 `ip`（当前网关）、`settings.deviceCred(ip)` 设备凭据（缺省回退默认账密）、`server.localPort`（系统分配的 TFTP 端口）、手机局域网 IP、`DebugAssistApp` 上下文 cacheDir（接收目录 `tftp_recv` 与调试文件） | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcInfoError`/`_plcInfoLoading`（并经 `enrichPlcDevicesFromDb` 更新 `_plcDevices`），起停临时 TFTP 服务器，经一次性 telnet 会话执行批量命令并触发网关 tftp 推送，写 `batch_raw.txt` 与 `PLC_DB` 日志，快照未到达时经 `pairLog` 提示「数据库快照未推送（设备列表暂缺）」，异常写「获取失败: …」 | 经 `enrichPlcDevicesFromDb` 间接执行：打开 TFTP 推送到达的 lme_devices.db 快照（gw_snap.db）查询 state_info/devices_info |

<a id="commit-026"></a>

### 26. `72c1c19` feat: PLC 网关信息 Tab 进入时自动连接终端并加载

**时间**：2026-12-12 09:54:19 +0800　**作者**：atlantz　**变更规模**：2 个文件，+37 / −44 行

#### 26.1 提交更改描述

PLC 网关信息 Tab 进入时改为自动连接终端后再加载，修复进页面时序竞争导致的空数据：此前 `PlcInfoTab` 一进入就直接调用 `loadPlcGatewayInfo()`，而终端改为手动连接后 telnet 可能尚未连接/登录完成，读取输出为空，页面版本号显示「未知」、MQTT 信息与子设备为空。本次在 `LaunchedEffect` 中先调用 `connectTerminal()`（按 UDP 心跳发现端口、连接 telnet、发送账密完成登录）再调用 `loadPlcGatewayInfo()`。同时把数据采集从上一提交的 `oneShotBatch` 单会话批量 + 标记切分，改回经已登录的交互终端逐条读取（注释说明 oneShot 新会话对该设备文本回传不可靠）：新增局部函数 `termOut`（发送命令并收集新增输出行）与 `jf`（正则提取 JSON 字段值），版本/`mqtt.info`/`product.info`/WiFi 的采集与解析逻辑等价迁移，删除不再需要的 `section` 标记切分函数；TFTP 临时端口起服务器、15 秒轮询 `gw_snap.db` 快照、`enrichPlcDevicesFromDb` 解析子设备的流程保持不变。

#### 26.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 4 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 33 | 43 |

#### 26.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `termOut` | `ui/gateway/GatewayDetailViewModel.kt:282` |
| 新增 | `jf` | `ui/gateway/GatewayDetailViewModel.kt:288` |
| 删除 | `section` | `ui/gateway/GatewayDetailViewModel.kt:299`（父提交行号） |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:865` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:260` |

#### 26.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 26.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `termOut`（新增） | `loadPlcGatewayInfo` 内部的终端读取函数：记录当前 telnet 输出行数后发送命令，等待指定毫秒数，再把期间新增的输出行按换行拼接为文本返回；因 oneShot 新会话对该设备文本回传不可靠，改用已登录的交互终端逐条读取 | 参数 `command: String`（在 PLC 终端执行的 shell 命令）、`waitMs: Long = 2500`（等待输出的毫秒数）；读取成员 `telnet`（已登录的交互终端会话）及其输出行流 | 返回 `String`：命令新增输出行原文（按换行拼接） | — |
| `jf`（新增） | `loadPlcGatewayInfo` 内部的 JSON 字段提取函数：用正则 `"字段名":"值"` 在原始输出文本中查找指定字符串字段的值并捕获返回 | 参数 `raw: String`（终端命令的原始输出文本）、`field: String`（要提取的 JSON 字段名，如 `host`/`modelCode`/`clientId`） | 返回 `String`：字段值，未匹配时为空串 | — |
| `section`（删除） | 原为上一提交 `loadPlcGatewayInfo` 内的标记切分函数：从批量会话输出全文中截取起止标记（如 `__V__`/`__VE__`）之间的内容并去除首尾空白；本提交改回逐条 `termOut` 读取、不再使用起止标记，该函数随之删除 | 参数 `start: String`/`end: String`（输出中的起止标记文本）；读取闭包捕获的 `text`（批量输出全文） | 返回 `String`：两个标记之间的输出片段（已修剪），标记缺失时为空串 | — |
| `PlcInfoTab`（修改） | 修复 PLC 网关信息页进入时序竞争：`LaunchedEffect` 由仅调用 `loadPlcGatewayInfo()` 改为先调用 `connectTerminal()`（自动连接 telnet 并完成账密登录）再调用 `loadPlcGatewayInfo()`（内部逐条读取时终端已就绪），避免终端未连接时读取为空导致页面显示空数据；其余 UI 不变 | 参数 `vm: GatewayDetailViewModel`（当前网关详情的 ViewModel，提供 PLC 信息状态流、`connectTerminal` 连接入口与加载入口） | 无返回；渲染 PLC 网关信息页 UI（网关信息卡片、MQTT 云端连接信息卡片、子设备两列卡片、刷新按钮与错误文本），进入时自动连接终端并触发加载 | — |
| `loadPlcGatewayInfo`（修改） | PLC 网关信息加载从「`oneShotBatch` 单会话批量 + 标记切分」改回经已登录交互终端逐条读取：内部新增 `termOut` 依次执行版本 grep、`cat mqtt.info`、`cat product.info`、WiFi `ssid` 与 `wlan0`/`eth0` ifconfig 组合命令，新增 `jf` 按正则提取字段组装 `PlcGatewayInfo` 与 `PlcWifiInfo`；起临时端口 TFTP 服务器、15 秒轮询等待 `gw_snap.db` 快照后交 `enrichPlcDevicesFromDb` 解析子设备、异常写错误文案等流程不变 | 无参；读取成员变量 `ip`（当前网关）、`telnet`（已登录终端会话）、`settings.deviceCred(ip)` 设备凭据（缺省回退默认账密）、`server.localPort`（系统分配的 TFTP 端口）、手机局域网 IP、`DebugAssistApp` 上下文 cacheDir | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcInfoError`/`_plcInfoLoading`（并经 `enrichPlcDevicesFromDb` 更新 `_plcDevices`），起停临时 TFTP 服务器，经 `telnet.send` 逐条执行命令，快照未到达时经 `pairLog` 提示「数据库快照未推送（设备列表暂缺）」，异常写「获取失败: …」 | 经 `enrichPlcDevicesFromDb` 间接执行：打开 TFTP 推送到达的 lme_devices.db 快照（gw_snap.db）查询 state_info/devices_info |

<a id="commit-027"></a>

### 27. `7081ad0` feat: PLC 网关信息单会话批量拉取（登录一次 + TFTP 推送全部文件）

**时间**：2026-12-12 10:05:46 +0800　**作者**：atlantz　**变更规模**：1 个文件，+66 / −47 行

#### 27.1 提交更改描述

PLC 网关信息加载再次重构为「登录一次 + TFTP 推送全部文件」：替代上一提交逐条 `cat` 经终端文本流读取的方案（该方案易受登录时序/输出错位影响）。本次经 `TelnetSessionManager.oneShotBatch` 一次 telnet 登录后发送单条组合命令，在网关侧一次性准备全部文件（版本 grep 结果、`mqtt.info`/`product.info` 拷贝、WiFi `ssid`、`wlan0`/`eth0` ifconfig、`lme_devices.db` cp 快照）并逐个 `tftp` 推送到手机；App 侧等待 25 秒轮询 5 个必备文件到齐（`gw_wifi.txt` 允许为空/缺失），随后全部改为本地解包解析——版本正则、`extractJsonText` + `jf` 提取 MQTT/产品字段、WiFi/网口正则、`gw_snap.db` 快照交 `enrichPlcDevicesFromDb` 解析子设备。上一提交新增的局部函数 `termOut` 随之删除，另补回类级 JSON 截取工具 `extractJsonText`（即早前被删除的 `extractJson` 的类级版本）；真机验证型号/厂商/版本号/MQTT 连接信息与 4 台子设备卡片全部正确显示。需说明的是：提交正文提到的「TelnetSessionManager 新增 oneShotBatch」实为上一批提交（`4c7ea90`）已引入、本提交直接复用，本次 diff 仅改 `GatewayDetailViewModel.kt` 一个文件。

#### 27.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 66 | 47 |

#### 27.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `read` | `ui/gateway/GatewayDetailViewModel.kt:314` |
| 新增 | `extractJsonText` | `ui/gateway/GatewayDetailViewModel.kt:359` |
| 删除 | `termOut` | `ui/gateway/GatewayDetailViewModel.kt:282`（父提交行号） |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:260` |
| 修改 | `jf` | `ui/gateway/GatewayDetailViewModel.kt:320` |

#### 27.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `loadPlcGatewayInfo` 的文档注释由「单次 telnet 会话批量拉取全部文件，本地再分析」更新为「登录一次，网关侧 TFTP 推送全部文件到手机，本地解包分析」。

#### 27.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `read`（新增） | `loadPlcGatewayInfo` 内部的落地文件读取函数：读取 TFTP 接收目录中指定名称文件的全文，文件缺失或读取异常时经 `runCatching` 回退为空串，供本地解包分析各推送文件 | 参数 `name: String`（接收目录中的文件名，如 `gw_ver.txt`/`gw_mqtt.info`/`gw_product.info`/`gw_wifi.txt`/`gw_if.txt`）；读取闭包捕获的 `recvDir`（TFTP 接收目录 `tftp_recv`） | 返回 `String`：文件文本内容，缺失或失败时为空串 | — |
| `extractJsonText`（新增） | 类级私有工具函数（补回早前删除的 `extractJson` 逻辑的类级版本）：在文本中定位首个 `{` 与最后一个 `}`，两者有效且有序时返回该闭区间子串作为 JSON，否则返回 null；供解析 TFTP 落地的 `gw_mqtt.info`/`gw_product.info` | 参数 `text: String`（落地文件的全文文本） | 返回 `String?`：截取出的 JSON 子串（首个 `{` 至最后一个 `}` 含两端），无效时为 null | — |
| `termOut`（删除） | 原为上一提交 `loadPlcGatewayInfo` 内的局部函数：记录 telnet 输出行数、发送命令、等待 2500 毫秒后把新增输出行按换行拼接返回；本提交改用 `oneShotBatch` 单条组合命令 + TFTP 落地文件方案，不再逐条经终端文本流读取，该函数删除 | 参数 `command: String`（要在 PLC 终端执行的 shell 命令）、`waitMs: Long = 2500`（等待输出的毫秒数）；读取成员 `telnet` 会话及其输出行流 | 返回 `String`：命令新增输出行原文（按换行拼接） | — |
| `loadPlcGatewayInfo`（修改） | 重构为「登录一次 + TFTP 推送全部文件」：起系统临时端口 TFTP 服务器后，经 `TelnetSessionManager.oneShotBatch` 一次 telnet 登录发送单条组合命令——网关侧准备版本 grep 结果、`mqtt.info`/`product.info` 拷贝、WiFi `ssid`、双网口 ifconfig、lme_devices.db cp 快照共 6 个文件并逐个 `tftp` 推送；App 侧 25 秒内轮询 5 个必备文件到齐（`gw_wifi.txt` 允许缺失），再本地解包：版本正则、`extractJsonText`+`jf` 提取 MQTT/产品字段、WiFi/网口正则组装 `PlcGatewayInfo` 与 `PlcWifiInfo`，`gw_snap.db` 存在且非空则交 `enrichPlcDevicesFromDb` 解析子设备；替代上一提交逐条 `cat` 经终端文本流读取的方案 | 无参；读取成员变量 `ip`（当前网关）、`settings.deviceCred(ip)` 设备凭据（缺省回退默认账密）、`server.localPort`（系统分配的 TFTP 端口）、手机局域网 IP、`DebugAssistApp` 上下文 cacheDir（接收目录 `tftp_recv`） | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcInfoError`/`_plcInfoLoading`（并经 `enrichPlcDevicesFromDb` 更新 `_plcDevices`），起停临时 TFTP 服务器，经一次性 telnet 会话执行组合命令并触发网关侧 6 次 tftp 推送，超时未到齐按缺失字段留空继续解析，异常写「获取失败: …」 | 经 `enrichPlcDevicesFromDb` 间接执行：打开 TFTP 推送到达的 gw_snap.db（lme_devices.db 快照）查询 state_info/devices_info |
| `jf`（修改） | JSON 字段提取函数，仅把首参改名 `raw`→`json`（语义从终端原始输出明确为已截取的 JSON 文本），逻辑不变：用正则 `"字段名":"值"` 查找指定字符串字段并捕获其值 | 参数 `json: String`（经 `extractJsonText` 截取的 JSON 文本，来自 TFTP 落地的 `gw_mqtt.info`/`gw_product.info`）、`field: String`（要提取的字段名，如 `host`/`modelCode`） | 返回 `String`：字段值，未匹配时为空串 | — |

<a id="commit-028"></a>

### 28. `ac76d1c` feat: TFTP 支持 RFC2348 blksize 协商，PLC 传输用 -b 4096 提速

**时间**：2026-12-12 10:12:56 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+52 / −16 行

#### 28.1 提交更改描述

App 内置 TFTP 服务器 `SimpleTftpServer` 此前固定按 512 字节块传输，本次提交为其实现 RFC2348 blksize 选项协商：`handleRequest` 在解析完 WRQ 的文件名与模式后，继续解析报文尾部的 option/value 段，识别 `blksize`（取值限 8–65464，否则回退默认 `BLOCK`=512）；`transferIn` 在协商块大小非默认时以 OACK 报文（新增操作码常量 `OP_OACK`=6）替代原先的 ACK block0 应答，后续按 `4+blksize` 的缓冲收 DATA 块、以「数据长度小于一个块」判定传输结束，未协商时行为与原逻辑完全一致。同时把网关侧 busybox `tftp` 推送命令统一加上 `-b 4096`：`loadPlcGatewayInfo` 拉取版本/MQTT/product/WiFi/网卡/数据库快照的 6 条命令，以及 `gwFetchFile` 拉取 PLC 库文件快照的命令。对使用者的可见效果是 PLC 信息拉取与数据库快照下载的传输速度明显提升（4096 字节块 vs 512 字节块）。

#### 28.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/tftp/SimpleTftpServer.kt` | 45 | 9 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 7 | 7 |

#### 28.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `handleRequest` | `net/tftp/SimpleTftpServer.kt:118` |
| 修改 | `transferIn` | `net/tftp/SimpleTftpServer.kt:222` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:260` |
| 修改 | `gwFetchFile` | `ui/gateway/GatewayDetailViewModel.kt:427` |

#### 28.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `OP_OACK`（`SimpleTftpServer.kt`，`const val OP_OACK = 6`）：TFTP OACK 报文的操作码，用于 RFC2348 选项协商应答。
- 类 `SimpleTftpServer` 两处注释同步更新：请求格式说明补充 `[option(0) value(0)]...`（RFC 2347/2348），接收函数注释中 WRQ 握手说明由 ACK 改为 ACK/OACK。

#### 28.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `handleRequest`（修改） | 解析 TFTP RRQ/WRQ 请求的文件名与模式并做路径安全校验，本次新增按 RFC2348 解析 mode 之后的 option/value 段识别 `blksize`（取 8–65464，否则默认 512），WRQ 时把协商块大小传给 `transferIn` 并在日志标注 blksize | `pkt`（收到的 UDP 请求报文 `DatagramPacket`）、`op`（操作码，区分 RRQ 读/WRQ 写） | 无返回（Unit）；副作用：非法路径或模式时经 `sendError` 回错误包并记日志，合法请求分发给 `transferOut`/`transferIn` | — |
| `transferIn`（修改） | 接收网关 PUT 上传的文件并写入本地：新增 `blksize` 参数（默认 `BLOCK`=512），协商块大小非默认时回含 blksize 选项的 OACK 报文替代 ACK block0，之后按 `4+blksize` 缓冲逐块收 DATA 并 ACK，收到不足一个块长的数据即判定完成 | `addr`/`clientPort`（客户端地址与端口）、`file`（本地目标文件）、`name`（日志用的文件名）、`blksize`（协商块大小，默认 512） | 无返回（Unit）；副作用：把收到的数据写入 `file` 并逐块回 ACK，完成/超时/异常时记日志，超时或异常时删除半成品文件 | — |
| `loadPlcGatewayInfo`（修改） | 经 telnet 下发组合命令在网关准备版本/MQTT/product/WiFi/网卡/数据库快照等文件并逐个 tftp 推回手机，本次给其中 6 条 `tftp -p -l` 命令统一加 `-b 4096` 增大传输块提速，等待文件到齐、本地正则解析与状态更新的逻辑不变 | 无参；读取成员 `ip` 与 `telnetPort()`（当前 PLC 网关）、`settings.deviceCred(ip)` 登录凭据、手机局域网 IP | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcInfoError`/`_plcInfoLoading` 状态，数据库快照交给 `enrichPlcDevicesFromDb` 补充子设备信息 | `gw_snap.db（网关侧 lme_devices.db 快照，经 TFTP 下载到缓存目录）· 下载快照 · 子设备解析经 enrichPlcDevicesFromDb 间接执行` |
| `gwFetchFile`（修改） | 从网关拉取文件到本地：非 PLC 类型走 SSH `fetchFile`；PLC 分支起临时 TFTP 服务器，telnet 下发 `cp` 快照加 `tftp -p -l` 推送命令并轮询等待文件到达，本次给 tftp 命令加 `-b 4096` 提速，其余逻辑不变 | `remotePath`（网关上待拉取的文件路径，如库文件 `lme_devices.db`/`gateway.db`）、`localFile`（本地目标文件） | 无返回（挂起函数）；副作用：telnet 下发命令、经 TFTP 接收文件并复制到 `localFile`，超过 20 秒未到达抛 `IllegalStateException` | `gateway.db / lme_devices.db（网关侧库文件，先 cp 成 /tmp/gw_snap.db 快照）· 经 TFTP 下载到本地 · 查询由调用方执行` |

<a id="commit-029"></a>

### 29. `1f60d92` refactor: PLC 信息拉取合并为 2 个文件，数据库 Tab 复用已拉快照

**时间**：2026-12-12 10:17:19 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+50 / −27 行

#### 29.1 提交更改描述

本次提交重构 PLC 网关信息拉取的传输方式：此前网关侧要为版本、MQTT、product、WiFi、网卡各生成一个临时文件并逐个 TFTP 推送（连同数据库快照共 6 次传输），现在改为在网关上用 `===VER===`/`===MQTT===`/`===PRODUCT===`/`===WIFI===`/`===IF===` 标记把五类内容合并写入一个 `/tmp/gw_info.txt`，连同 `lme_devices.db` 快照 `gw_snap.db` 共 2 次 TFTP 推送；本地解析相应改为按标记切分段落（新增局部函数 `section`），telnet 采集时长从 20 秒缩短到 15 秒。同时新增 `plcDbSnapshot` 成员登记信息页已拉到的数据库快照，数据库 Tab 的 `openDb` 在 PLC 网关上打开 `PLC_DEVICES_DB`（`/customer/jinyun/data/lme_devices.db`）时若快照有效则直接复用、不再重复下载。对使用者的可见效果：网关信息加载传输次数减半、速度更快，数据库 Tab 首次打开也免去一次重复下载。

#### 29.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 50 | 27 |

#### 29.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `section` | `ui/gateway/GatewayDetailViewModel.kt:318` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:263` |
| 修改 | `openDb` | `ui/gateway/GatewayDetailViewModel.kt:967` |

#### 29.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `plcDbSnapshot`（`@Volatile private var plcDbSnapshot: File? = null`）：登记网关信息页拉到的 `lme_devices.db` 本地快照，供数据库 Tab 复用。
- 新增属性 `PLC_DEVICES_DB`（新增 `private companion object` 中的常量，值为 `/customer/jinyun/data/lme_devices.db`）：PLC 子设备库的网关侧路径，供组合命令与快照复用判断使用。
- 类 `GatewayDetailViewModel` 非函数行改动：新增 `plcDbSnapshot` 的说明注释，新增空的 `private companion object` 块承载上述常量。

#### 29.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `section`（新增） | 在合并文件 `gw_info.txt` 的原文中定位 `===标记===`，截取该标记之后到下一个 `===XXX===` 标记（或文末）之间的内容，标记不存在时返回空串，用于从合并文本中切出版本/MQTT/product/WiFi/网卡各段 | `tag`（段标记名，如 `VER`/`MQTT`/`PRODUCT`/`WIFI`/`IF`）；读取闭包捕获的 `infoRaw`（`gw_info.txt` 全文） | 返回该标记段的文本 `String`，找不到标记时为空串 | — |
| `loadPlcGatewayInfo`（修改） | 经 telnet 下发组合命令：网关侧把版本/MQTT/product/WiFi/网卡五类信息带 `===XXX===` 标记合并写入 `gw_info.txt`、另 `cp` 出 `lme_devices.db` 快照，共 2 次 `tftp -b 4096` 推回手机；本地按标记切段解析并更新网关信息与 WiFi 状态，数据库快照除补充子设备外还登记为 `plcDbSnapshot` 供数据库 Tab 复用 | 无参；读取成员 `ip` 与 `telnetPort()`（当前 PLC 网关）、常量 `PLC_DEVICES_DB`、`settings.deviceCred(ip)` 登录凭据、手机局域网 IP | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcInfoError`/`_plcInfoLoading` 状态，调 `enrichPlcDevicesFromDb` 补充子设备，登记 `plcDbSnapshot` | `gw_snap.db（网关侧 lme_devices.db 快照，经 TFTP 下载到缓存目录）· 下载快照并登记复用 · 子设备解析经 enrichPlcDevicesFromDb 间接执行` |
| `openDb`（修改） | 打开网关侧 SQLite 数据库并列出表清单：新增判断当前为 PLC、目标路径等于 `PLC_DEVICES_DB` 且 `plcDbSnapshot` 快照有效时跳过 `gwFetchFile` 下载、直接以只读方式打开快照文件，否则照旧下载；随后 `rawQuery` 查 `sqlite_master` 表名与各表 `COUNT(*)` 更新表列表 | `path`（网关上数据库文件路径）；读取成员 `type`（网关类型）、`plcDbSnapshot`（已拉取的本地快照）、常量 `PLC_DEVICES_DB` | 无返回（Unit）；副作用：关闭旧 `dbHandle` 并打开新只读句柄，更新 `_dbTables`/`_dbOpenFile`/`_dbSelectedTable`/`_dbRows`/`_dbError`/`_dbBusy` 状态 | `lme_devices.db（网关侧库，本地快照或下载副本，SQLiteDatabase 只读打开）· SELECT sqlite_master 取表名 + SELECT COUNT(*) 取各行数` |

<a id="commit-030"></a>

### 30. `fc3346c` feat: PLC 配网重写为 MQTT 下发（重定向到 App broker + zhiju 前缀 topic）

**时间**：2026-12-12 10:42:21 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+299 / −68 行

#### 30.1 提交更改描述

PLC 配网此前复用通用的 MQTT 组网逻辑（`rexense` 前缀 topic、网关标识取 UDP 心跳），但真机验证发现：云端 broker 只接受网关原 clientId、App 无法直连下发，且 PLC 网关订阅前缀是 `zhiju` 而非 `rexense`。本次提交把 PLC 配网重写为「重定向 + 本地下发」两步流程：新增 `redirectPlcMqttToApp` 一键经 telnet 备份 `/customer/jinyun/mqtt.info` 为 `.bak`、用 `sed` 把 host 改为手机 IP 并 `kill plcp_run`（`/customer/jinyun/monitor` 会自动拉起），使网关连入 App 内嵌 broker（1883 端口）；`restorePlcMqtt` 用 `.bak` 恢复云端配置。组网下发按网关类型区分 topic base（PLC 用 `zhiju/` 前缀、clientId 取自网关信息页，缺失时拒绝下发；zigbee 仍用 `rexense/`），组网窗口的监听收集逻辑抽取为共享的 `runPairingWindow`。UI 新增独立的 `PlcPairingTab`（重定向/恢复卡片、组网时长输入、入网设备与网关上报展示），`PairingTab` 检测到 PLC 网关即切换到该页。真机验证 ack 与设备上报正常。

#### 30.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/mqtt/MqttClientWrapper.kt` | 6 | 2 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 136 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 157 | 66 |

#### 30.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `ensureConnected` | `net/mqtt/MqttClientWrapper.kt:193` |
| 新增 | `PlcPairingTab` | `ui/gateway/GatewayDetailScreen.kt:1104` |
| 新增 | `redirectPlcMqttToApp` | `ui/gateway/GatewayDetailViewModel.kt:1183` |
| 新增 | `restorePlcMqtt` | `ui/gateway/GatewayDetailViewModel.kt:1218` |
| 新增 | `runPairingWindow` | `ui/gateway/GatewayDetailViewModel.kt:1242` |
| 修改 | `ensureConnected` | `net/mqtt/MqttClientWrapper.kt:189` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:1022` |
| 修改 | `pairingCode` | `ui/gateway/GatewayDetailViewModel.kt:1097` |
| 修改 | `startPairingViaLocalMqtt` | `ui/gateway/GatewayDetailViewModel.kt:1125` |
| 修改 | `buildPairingJson` | `ui/gateway/GatewayDetailViewModel.kt:1292` |

#### 30.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `_plcRedirectBusy`/`plcRedirectBusy`（`MutableStateFlow(false)`/`StateFlow<Boolean>`）：重定向或恢复操作进行中的状态；新增 `_plcRedirectState`/`plcRedirectState`（`MutableStateFlow<String?>`/`StateFlow<String?>`）：重定向进度与结果文案。
- `MqttClientWrapper` 新增带 `user`/`password` 可选凭据的 `ensureConnected` 重载及其 KDoc 注释；原双参版本改为委托该重载。
- `GatewayDetailScreen.kt` 文件级：新增「配网（PLC：直连 MQTT 服务器下发组网命令）」分隔注释。
- `GatewayDetailViewModel.kt` 类级：新增/改写 `redirectPlcMqttToApp`、`restorePlcMqtt`、`runPairingWindow` 与 `startPairingViaLocalMqtt` 的 KDoc 注释，说明重定向机制（真机验证）、恢复方式与共享组网窗口的职责。

#### 30.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ensureConnected`（新增） | 未连接时用给定主机、端口与可选凭据发起 MQTT 连接，随后每 300ms 轮询连接状态最多 12 秒，连上返回 true，出错或超时返回 false | `host`/`port`（MQTT 服务器地址与端口）、`user`/`password`（可选登录凭据，可为 null） | 返回 `Boolean`，表示是否成功进入 CONNECTED 状态；副作用：发起连接 | — |
| `PlcPairingTab`（新增） | 渲染 PLC 专属配网页：第 1 步卡片提供「一键重定向/恢复云端」按钮、忙碌禁用与状态文案（调 `redirectPlcMqttToApp`/`restorePlcMqtt`），第 2 步输入组网时长并发送 MQTT 组网命令，下方展示组网成功设备卡片、最近 8 条网关上报与配网日志 | `vm`（`GatewayDetailViewModel`）；读取其 `pairingSeconds`/`pairingLogs`/`pairingWindowUntil`/`joinDevices`/`pairingUpLog`/`plcRedirectState`/`plcRedirectBusy` 状态流 | 无返回；渲染 PLC 配网 UI（说明文案、重定向卡片、组网时长输入与发送按钮、入网设备列表、上报与日志卡片） | — |
| `redirectPlcMqttToApp`（新增） | 一键把 PLC 网关的 MQTT 重定向到 App 内嵌 broker：确保本地 broker 已在 1883 运行（未运行则启动并拉起前台服务），取手机 IP，经 `gwExec` 在网关把 `mqtt.info` 备份为 `.bak`、`sed` 改写 host 为手机 IP、`kill plcp_run`（monitor 自动拉起重连），延时提示可下发组网命令并提醒调试完恢复云端 | 无参；读取 `ServerRegistry.broker` 运行状态、手机局域网 IP，经 `gwExec` 使用当前网关的 SSH/telnet 会话 | 无返回（Unit）；副作用：启动本地 broker 与前台服务、在网关执行 shell 命令、更新 `_plcRedirectState`/`_plcRedirectBusy`、写配网日志 | — |
| `restorePlcMqtt`（新增） | 恢复 PLC 网关的云端 MQTT 配置：经 `gwExec` 在网关用备份 `mqtt.info.bak` 覆盖 `mqtt.info`、回显文件内容并 `kill plcp_run` 使其重读配置重连云端（mqtt.ikingcity.com），延时 3 秒后提示恢复完成 | 无参；经 `gwExec` 使用当前网关的 SSH/telnet 会话执行命令 | 无返回（Unit）；副作用：在网关执行 shell 命令、更新 `_plcRedirectState`/`_plcRedirectBusy`、写配网日志 | — |
| `runPairingWindow`（新增） | 共享组网窗口：汇总总览子设备与 PLC 子设备构成已知集合，清空入网列表与上报日志，起协程监听 `pairingClient.messages`，解析上报 JSON `data` 数组中的新设备（deviceId 非空、非网关自身、不在已知集合）加入 `joinDevices`，随后执行调用方回调发布命令，倒计时结束写收尾日志 | `downTopic`（下发 topic，用于日志展示）、`gwId`（网关自身 ID，用于过滤其消息）、`publish`（发布组网命令的回调）；读取 `_overview`/`_plcDevices`/`_pairingSeconds` 及 `pairingClient.messages` | 无返回（挂起函数）；副作用：更新 `_pairingWindowUntil`/`_joinDevices`/`_pairingUpLog`，写配网日志，重启 `pairingCollector` 监听协程 | — |
| `ensureConnected`（修改） | 原双参版本改为单表达式委托：直接调用新增的四参重载（凭据传 null），连接与超时轮询逻辑移入重载，对外行为不变 | `host`/`port`（MQTT 服务器地址与端口） | 返回 `Boolean` 表示是否连接成功；副作用：无凭据发起连接 | — |
| `PairingTab`（修改） | 通用配网 Tab 顶部新增 PLC 分流：当前网关类型为 `GwType.PLC` 时直接渲染独立的 `PlcPairingTab` 并返回，不再展示 zigbee 的组网方式选择、HTTP 配网、MQTT 组网与重定向卡片，其余渲染逻辑不变 | `vm`（`GatewayDetailViewModel`）；读取 `vm.type`（网关类型） | 无返回；PLC 网关渲染 `PlcPairingTab`，其他类型按原样渲染通用配网 UI | — |
| `pairingCode`（修改） | 返回组网命令码：新增判定当前网关类型为 PLC 时也返回 `start_plc_join`（此前仅当配网方式选 plc 才返回），否则仍返回 `start_zigbee_join` | 无参；读取成员 `type`（网关类型）与 `_pairingMethod`（所选组网方式） | 返回命令码 `String`：PLC 网关或 plc 方式为 `start_plc_join`，其余为 `start_zigbee_join` | — |
| `startPairingViaLocalMqtt`（修改） | 经本地 broker 下发组网命令：PLC 分支改用网关信息页的 `mqttClientId` 作 gwId（缺失则记日志拒绝下发）、model 缺省 `zhiju.gateway.pp2`，topic 前缀按类型取 `zhiju`/`rexense`；连接本地 broker 前先断开旧连接；窗口收集与发布改由 `runPairingWindow` 承担，本函数只负责订阅上报并传入发布回调 | 无参；读取 `ServerRegistry.broker` 状态、成员 `type` 与 `ip`、`_plcInfo`（PLC 的 model/clientId）或 `_gwInfo`/UDP 发现结果（zigbee）、`_pairingSeconds` | 无返回（Unit）；副作用：启动本地 broker，连接并订阅 `…/message/up` 与 `…/command/ack`，经 `runPairingWindow` 发布 `…/command/down` 组网命令，写配网日志、更新入网设备与上报日志状态 | — |
| `buildPairingJson`（修改） | 构造组网命令 JSON 报文：model 与 deviceId 取值按网关类型分流——PLC 用网关信息页的 model（缺省 `zhiju.gateway.pp2`）与 `mqttClientId`（为空回退 IP），zigbee 沿用 UDP 心跳信息；其余报文结构（version 2.0、sequence 为时间戳乘 1000、`join_second` 用字符串）不变 | 无参；读取成员 `type`、`_plcInfo`（PLC model/clientId）、`_gwInfo`（zigbee 网关信息）、`ip`、`_pairingSeconds`（组网时长，写入 value.join_second） | 返回组网命令 JSON 字符串 `String`（`data` 数组含 model/deviceId/code/value），交由 `publishRaw` 发布 | — |

<a id="commit-031"></a>

### 31. `17473d7` feat: 侧边栏网关会话管理 + MQTT 服务端集中劫持管理

**时间**：2026-12-12 10:51:11 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：5 个文件，+523 / −193 行

#### 31.1 提交更改描述

本次提交把网关 SSH/Telnet 会话和 MQTT 劫持状态提升为全局集中管理：新增 `GatewaySessionRegistry` 按 IP 全局持有会话条目（网关详情页 ViewModel 不再自建连接，页面切换或销毁后连接保持），新增 `MqttHijackRegistry` 集中登记各网关的劫持状态及恢复闭包。相应地，`GatewayDetailViewModel` 中原内联在 `redirectPlcMqttToApp`/`restorePlcMqtt`/`redirectMqttToApp`/`restoreMqttConfig` 里的劫持/恢复流程抽成 `plcHijackNow`/`plcRestoreNow`/`zigbeeHijackNow`/`zigbeeRestoreNow` 四个核心挂起函数，并在 init 块把按网关类型分流的闭包注册到会话条目上，页面销毁后仍可调用。「MQTT 服务端」页（`BrokerScreen`）新增「网关 MQTT 劫持」卡片，展示已劫持网关（目标/时间/恢复按钮）与可劫持网关（一键劫持），配网页原有的重定向入口移除并提示改到该页操作；应用新增顶栏汉堡菜单与侧边栏 `GatewayDrawer`，可查看所有网关会话的连接状态、断开或跳回工具页。据提交说明，真机验证劫持后网关 4C5A001DEF70 连入 App broker，zhiju topic 心跳/设备消息可在服务端消息日志查看。

#### 31.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `net/gateway/GatewaySessionRegistry.kt` | 77 | 0 |
| 修改 | `ui/broker/BrokerScreen.kt` | 97 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 11 | 30 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 165 | 140 |
| 修改 | `ui/navigation/AppNavHost.kt` | 173 | 23 |

#### 31.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `getOrCreate` | `net/gateway/GatewaySessionRegistry.kt:32` |
| 新增 | `entry` | `net/gateway/GatewaySessionRegistry.kt:39` |
| 新增 | `disconnect` | `net/gateway/GatewaySessionRegistry.kt:42` |
| 新增 | `mark` | `net/gateway/GatewaySessionRegistry.kt:67` |
| 新增 | `unmark` | `net/gateway/GatewaySessionRegistry.kt:72` |
| 新增 | `isHijacked` | `net/gateway/GatewaySessionRegistry.kt:76` |
| 新增 | `GatewayHijackCard` | `ui/broker/BrokerScreen.kt:137` |
| 新增 | `plcHijackNow` | `ui/gateway/GatewayDetailViewModel.kt:1206` |
| 新增 | `plcRestoreNow` | `ui/gateway/GatewayDetailViewModel.kt:1243` |
| 新增 | `zigbeeHijackNow` | `ui/gateway/GatewayDetailViewModel.kt:1466` |
| 新增 | `zigbeeRestoreNow` | `ui/gateway/GatewayDetailViewModel.kt:1544` |
| 新增 | `GatewayDrawer` | `ui/navigation/AppNavHost.kt:197` |
| 修改 | `BrokerScreen` | `ui/broker/BrokerScreen.kt:33` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:1022` |
| 修改 | `PlcPairingTab` | `ui/gateway/GatewayDetailScreen.kt:1106` |
| 修改 | `redirectPlcMqttToApp` | `ui/gateway/GatewayDetailViewModel.kt:1197` |
| 修改 | `restorePlcMqtt` | `ui/gateway/GatewayDetailViewModel.kt:1235` |
| 修改 | `redirectMqttToApp` | `ui/gateway/GatewayDetailViewModel.kt:1457` |
| 修改 | `restoreMqttConfig` | `ui/gateway/GatewayDetailViewModel.kt:1535` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:69` |

#### 31.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增文件 `net/gateway/GatewaySessionRegistry.kt`：`object GatewaySessionRegistry`（全局网关会话注册表，`_sessions`/`sessions` StateFlow）及其内嵌类 `Entry`（ip/type/ssh/telnet/createdAt + `applyHijack`/`restoreHijack` 劫持闭包字段）。
- 同文件新增 `object MqttHijackRegistry`（劫持状态集中登记，`_hijacked`/`hijacked` StateFlow）及其内嵌类 `Record`（ip/type/target/time/restore）。
- `GatewayDetailViewModel` 新增成员 `sessionEntry`（取自 `GatewaySessionRegistry.getOrCreate(ip, type)`）；`ssh`/`telnet` 由各自 `SshSessionManager()`/`TelnetSessionManager()` 改为引用 `sessionEntry.ssh`/`sessionEntry.telnet`；`init` 块把劫持/恢复闭包注册到 `sessionEntry`（PLC 走 plc 系列、其余走 zigbee 系列）。
- `AppNavHost.kt`、`BrokerScreen.kt` 新增 Compose 相关 import 与文件级注释；`AppNavHost.kt` 另加 `@OptIn(ExperimentalMaterial3Api::class)`。

#### 31.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `getOrCreate`（新增） | 按 IP 在全局会话注册表中查找已有会话条目，没有则新建 `Entry`（同时创建 `SshSessionManager`/`TelnetSessionManager`）加入列表并返回，供网关详情页跨页面复用连接 | `ip`（网关 IP，查找键）、`type`（`GwType` 网关类型，新建条目时用）；读取注册表 `_sessions` 当前列表 | 返回该 IP 的 `Entry`（含 SSH/Telnet 会话管理器）；副作用：新条目追加进 `_sessions` StateFlow | — |
| `entry`（新增） | 在注册表会话列表中按 IP 查找并返回对应会话条目，找不到返回 null，供断开连接、劫持管理等处查询 | `ip`（网关 IP）；读取 `_sessions` 列表 | 返回 `Entry?`（该网关的会话条目或 null） | — |
| `disconnect`（新增） | 挂起函数：按 IP 找到会话条目后分别断开其 SSH 与 Telnet 连接（均用 runCatching 包裹避免单边失败中断），会话条目本身仍保留在注册表中 | `ip`（网关 IP）；读取注册表中该 IP 的 `Entry` | 无返回（Unit）；副作用：断开该网关的 SSH/Telnet 连接 | — |
| `mark`（新增） | 登记一条网关 MQTT 劫持记录：按当前时间生成「MM-dd HH:mm」时间戳，先移除同 IP 旧记录再追加新 `Record`（含恢复闭包），供「MQTT 服务端」页展示与一键恢复 | `ip`（网关 IP）、`type`（`GwType` 网关类型）、`target`（劫持目标文案，如「手机IP:1883」）、`restore`（恢复闭包 `suspend () -> String`） | 无返回；副作用：更新 `_hijacked` StateFlow，驱动已劫持列表 UI | — |
| `unmark`（新增） | 按 IP 从劫持登记表中移除该网关的记录，在恢复云端配置成功后调用，使「已劫持网关」列表不再显示它 | `ip`（网关 IP）；读取 `_hijacked` 列表 | 无返回；副作用：过滤后更新 `_hijacked` StateFlow | — |
| `isHijacked`（新增） | 判断指定 IP 的网关是否已登记为 MQTT 劫持状态，用于「可劫持网关」列表过滤掉已劫持项 | `ip`（网关 IP）；读取 `_hijacked` 列表 | 返回 `Boolean`（该 IP 是否已劫持） | — |
| `GatewayHijackCard`（新增） | 「MQTT 服务端」页的劫持管理卡片：上半部分列出已劫持网关（IP/类型/目标/时间，「恢复」按钮调用其恢复闭包），下半部分列出可劫持网关（已连接、非 GENERIC 且未劫持，「劫持」按钮调用 Entry 上注册的闭包），并显示最近一次操作结果文案 | 无参；订阅 `MqttHijackRegistry.hijacked`、`GatewaySessionRegistry.sessions`（含每项的 `applyHijack` 闭包） | 无返回；渲染劫持管理卡片 UI，点击按钮经协程调用恢复/劫持闭包并把返回文案显示在卡片底部 | — |
| `plcHijackNow`（新增） | PLC 网关 MQTT 劫持核心：确保 App broker 运行（未运行则 `broker.start(1883)` 并拉起前台服务），取手机局域网 IP，经 `gwExec` 在网关执行 shell——备份 `mqtt.info`、`sed` 把 host 改为手机 IP、`kill plcp_run` 使其重连，等待 10 秒后登记劫持并写配对日志 | 无参；读取成员 `ip`/`type`（当前网关）、`ServerRegistry.broker` 运行状态、手机本机 IPv4 地址 | 返回结果文案 `String`（成功提示或失败原因）；副作用：在网关执行 shell 命令、`MqttHijackRegistry.mark` 登记（恢复闭包为 `plcRestoreNow`）、写配对日志 | — |
| `plcRestoreNow`（新增） | PLC 网关 MQTT 恢复核心：经 `gwExec` 在网关用 `mqtt.info.bak` 覆盖回 `mqtt.info` 并 `kill plcp_run` 使其重连云端，等待 3 秒后从劫持登记表移除该网关并写配对日志 | 无参；读取成员 `ip`（当前网关）、`MqttHijackRegistry` 中该 IP 的登记 | 返回结果文案 `String`（已恢复云端 MQTT 或失败原因）；副作用：在网关执行 shell 命令、`MqttHijackRegistry.unmark` 移除登记、写配对日志 | — |
| `zigbeeHijackNow`（新增） | zigbee 网关 MQTT 劫持核心：确保 broker 运行后经 SSH 下载 `/root/gateway.db`，首次把 `PluginConfInfo` 中 MQTT 配置项备份到本地设置，UPDATE host 为手机 IP、port 为 1883，上传回网关，再做 DNS 劫持并重启 `zigbee_bridge` 促其重连，最后登记劫持状态 | 无参；读取成员 `ip`/`type`、`settings.gwMqttBackup(ip)` 已有备份、`mqttConfigKeys` 配置键列表、手机本机 IPv4 地址 | 返回结果文案 `String`；副作用：SSH 下载/上传 `gateway.db`、`hijackGatewayDns` DNS 劫持、重启 `zigbee_bridge`、更新 `_mqttCurrentHost`/`_mqttBackupExists`、`MqttHijackRegistry.mark` 登记、写配对日志 | `gateway.db`（网关侧，经 SSH 下载到本地后用 `SQLiteDatabase` 打开）· SELECT `PluginConfInfo`（`Key` IN mqtt 配置键）备份到本地；UPDATE `p_mqtt_host`/`p_mqtt_port` |
| `zigbeeRestoreNow`（新增） | zigbee 网关 MQTT 恢复核心：读取本地备份（为空则提示无法恢复），下载 `gateway.db` 后按备份逐项 UPDATE `PluginConfInfo` 还原，上传回网关，解除 DNS 劫持并重启 `zigbee_bridge`，检查重定向状态并移除劫持登记 | 无参；读取 `settings.gwMqttBackup(ip)` 备份、成员 `ip`、`mqttConfigKeys`、手机本机 IPv4 地址 | 返回结果文案 `String`；副作用：SSH 下载/上传 `gateway.db`、`unhijackGatewayDns` 解除 DNS 劫持、重启 `zigbee_bridge`、`checkMqttRedirectState` 刷新状态、`MqttHijackRegistry.unmark`、写配对日志 | `gateway.db`（网关侧，经 SSH 下载到本地后用 `SQLiteDatabase` 打开）· UPDATE `PluginConfInfo` · 按本地备份逐项还原 `Value` |
| `GatewayDrawer`（新增） | 侧边栏抽屉内容：先列出各主页面 `Dest` 入口（点击导航），再显示「已连接网关」列表（注册表会话倒序，每项展示 IP、类型与 SSH/Telnet 连接状态），点击网关卡项跳转其详情页，附「断开」按钮 | `onNavigateDest`（主页面导航回调 `(Dest) -> Unit`）、`onOpenGateway`（打开网关详情回调 `(String, GwType) -> Unit`）；订阅 `GatewaySessionRegistry.sessions` 及每项 `ssh`/`telnet` 状态流 | 无返回；渲染抽屉列表 UI；点击项触发导航回调，「断开」按钮经协程调用 `GatewaySessionRegistry.disconnect` | — |
| `BrokerScreen`（修改） | 「MQTT 服务端」页在 broker 状态与控制卡片之后新增调用 `GatewayHijackCard()`，把网关 MQTT 劫持的展示、发起与恢复入口集中到本页，其余客户端/消息日志/运行日志部分不变 | `vm`（`BrokerViewModel`，默认经 Factory 创建）；读取其 `state`/`clients`/`messages`/`logs`/`brokerPort` 状态流 | 无返回；渲染 MQTT 服务端整页 UI（新增劫持管理卡片） | — |
| `PairingTab`（修改） | zigbee 子设备配网 Tab 不再内嵌 `MqttRedirectCard` 重定向入口，改为显示提示「网关 MQTT 劫持（DNS 劫持到 App broker）已移至『MQTT 服务端』页集中管理」，组网方式选择、组网命令与日志部分不变 | `vm`（`GatewayDetailViewModel`，按 `vm.type` 分流 PLC/其他类型） | 无返回；渲染子设备配网 Tab UI（移除重定向卡片、新增提示文字） | — |
| `PlcPairingTab`（修改） | PLC 配网 Tab 移除「第 1 步」内嵌重定向卡片（一键重定向/恢复云端按钮及其状态展示），改为提示先到「MQTT 服务端」页对该网关执行劫持并附带显示 `plcRedirectState`；第 2 步经本地 broker 下发组网命令部分不变 | `vm`（`GatewayDetailViewModel`）；读取 `plcRedirectState`/`joinDevices`/`pairingUpLog` 等状态流 | 无返回；渲染 PLC 配网 Tab UI（重定向入口改为提示文案） | — |
| `redirectPlcMqttToApp`（修改） | 原「启动 broker→改 mqtt.info→重启 plcp_run」的内联劫持流程抽到 `plcHijackNow`，本函数瘦身为协程内先置忙标志、调用核心函数并把返回文案写入 `_plcRedirectState`、最后清忙标志，对外行为不变 | 无参；依赖成员 `sessionEntry`（注册表持有的会话）与 `plcHijackNow` | 无返回；副作用：更新 `_plcRedirectBusy`/`_plcRedirectState`，实际劫持经 `plcHijackNow` 执行 | — |
| `restorePlcMqtt`（修改） | 原内联的 PLC 恢复流程（还原 mqtt.info 备份并重启 plcp_run）抽到 `plcRestoreNow`，本函数瘦身为协程内先置忙标志、调用核心函数并把返回文案写入 `_plcRedirectState`、最后清忙标志 | 无参；依赖成员 `sessionEntry` 与 `plcRestoreNow` | 无返回；副作用：更新 `_plcRedirectBusy`/`_plcRedirectState`，恢复操作经 `plcRestoreNow` 执行 | — |
| `redirectMqttToApp`（修改） | 原「下载 gateway.db→备份/改写→上传→DNS 劫持→重启 zigbee_bridge」的内联劫持流程抽到 `zigbeeHijackNow`，本函数瘦身为协程内先置忙标志、调用核心函数并把返回文案写入 `_mqttRedirectState`、最后清忙标志 | 无参；依赖成员 `sessionEntry`（注册表持有的 SSH/Telnet）与 `zigbeeHijackNow` | 无返回；副作用：更新 `_mqttRedirectBusy`/`_mqttRedirectState`，劫持经 `zigbeeHijackNow` 执行 | 经 `zigbeeHijackNow` 间接执行：SELECT/UPDATE 网关侧 `gateway.db` 的 `PluginConfInfo`（备份并改写 `p_mqtt_host`/`p_mqtt_port`） |
| `restoreMqttConfig`（修改） | 原内联的 zigbee 恢复流程（按备份还原 gateway.db、解除 DNS 劫持、重启 zigbee_bridge）抽到 `zigbeeRestoreNow`，本函数瘦身为协程内先置忙标志、调用核心函数并把返回文案写入 `_mqttRedirectState`、最后清忙标志 | 无参；依赖成员 `sessionEntry` 与 `zigbeeRestoreNow` | 无返回；副作用：更新 `_mqttRedirectBusy`/`_mqttRedirectState`，恢复经 `zigbeeRestoreNow` 执行 | 经 `zigbeeRestoreNow` 间接执行：UPDATE 网关侧 `gateway.db` 的 `PluginConfInfo`（按备份还原 Value） |
| `AppScaffold`（修改） | 应用骨架外层包上 `ModalNavigationDrawer`（抽屉内容为新增的 `GatewayDrawer`，支持跳转主页面与网关详情），`Scaffold` 新增顶栏 `TopAppBar`（标题「调试助手」+ 汉堡菜单按钮打开抽屉），底部 `NavigationBar` 导航逻辑保留 | 无参 | 无返回；渲染应用整体骨架（抽屉 + 顶栏 + 底栏 + `NavHost` 各页面路由） | — |

<a id="commit-032"></a>

### 32. `a9bce6a` feat: 网关信息保持连接期间只拉取一次，后续复用缓存

**时间**：2026-12-12 10:56:30 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+27 / −17 行

#### 32.1 提交更改描述

此前每次进入或切换 PLC 网关信息 Tab 都会重新执行 telnet+TFTP 拉取网关信息，本次提交为其加入「连接期间只拉一次」的缓存策略：`loadPlcGatewayInfo` 新增 `force` 参数，当已成功加载过（`model`/`mqttHost` 非空或版本不等于「未知」）且非强制时直接返回复用缓存，页面刷新按钮改为传 `force = true` 才重新拉取；zigbee 侧 `fetchOverview` 同样新增 `force` 参数，`_overview` 已有值时不再重复请求网关 ：8080 接口。另外拉取失败时只有在真的拿到网关 TFTP 推送的合并文件（`infoRaw` 非空）或本来就没有数据时才覆盖 `_plcInfo`/`_plcWifi`，避免把已有的好数据洗成空。删除子设备成功后改为 `fetchOverview(force = true)` 强制刷新，保证概览与子设备列表即时反映删除结果。

#### 32.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 1 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 26 | 16 |

#### 32.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:865` |
| 修改 | `fetchOverview` | `ui/gateway/GatewayDetailViewModel.kt:96` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:285` |
| 修改 | `deleteDevice` | `ui/gateway/GatewayDetailViewModel.kt:538` |

#### 32.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `loadPlcGatewayInfo` 的 KDoc 注释补充说明「已成功加载过则直接复用缓存（仅刷新按钮 force=true 才重新拉取）」。

#### 32.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `PlcInfoTab`（修改） | PLC 网关信息 Tab 的「刷新」按钮由无条件调用 `loadPlcGatewayInfo()` 改为传 `force = true`，与新增缓存策略配合：`LaunchedEffect` 自动加载走缓存，手动刷新才强制重新 telnet+TFTP 拉取 | `vm`（`GatewayDetailViewModel`）；读取 `plcInfo`/`plcDevices`/`plcInfoLoading`/`plcInfoError` 状态流 | 无返回；渲染 PLC 网关信息 Tab（型号/厂商/版本、云端 MQTT 连接信息、子设备卡片列表） | — |
| `fetchOverview`（修改） | 概览拉取增加缓存判定：新增 `force` 参数，非强制且 `_overview` 已有值时直接返回保持缓存，否则按原流程经网关 8080 API 拉取并 `enrichDevicesFromDb` 补充设备元数据 | `force`（是否强制重新拉取，`Boolean`，默认 false，刷新/删除设备场景传 true）；读取成员 `_overview` 当前值 | 无返回；副作用：更新 `_overview`/`_overviewLoading`/`_overviewError`，失败时写错误文案 | — |
| `loadPlcGatewayInfo`（修改） | PLC 网关信息加载增加缓存与容错：新增 `force` 参数，已成功加载过（model/mqttHost 非空或版本非「未知」）且非强制时直接返回；仅在真的拿到 TFTP 合并文件（infoRaw 非空）或本来无数据时才覆盖 `_plcInfo`/`_plcWifi`，失败不再把好数据洗成空 | `force`（是否强制重新拉取，`Boolean`，默认 false）；读取成员 `_plcInfo` 现有值、`settings.deviceCred(ip)` 设备凭据、手机本机 IPv4 地址 | 无返回；副作用：经 `TelnetSessionManager.oneShotBatch` 让网关 TFTP 推送 `gw_info.txt`/`gw_snap.db`，解析后更新 `_plcInfo`/`_plcWifi`/`_plcDevices`（经 `enrichPlcDevicesFromDb`）及 loading/error 状态 | 经 `enrichPlcDevicesFromDb` 间接执行：解析网关侧子设备库快照 `gw_snap.db`（由 `$PLC_DEVICES_DB` 复制、经 TFTP 推送到手机） |
| `deleteDevice`（修改） | 删除子设备成功后由 `fetchOverview()` 改为 `fetchOverview(force = true)`，绕过新增的概览缓存强制刷新，确保删除结果立即反映到概览与设备列表 | `deviceName`（`String`，要删除的子设备名称，来自设备卡片操作） | 无返回；副作用：调用 `api.deleteDevice`，成功后强制刷新概览，更新 `_overviewLoading`/`_overviewError` | — |

<a id="commit-033"></a>

### 33. `480da0f` fix: 网关信息缓存提升到全局注册表，跨页面切换不再重新拉取

**时间**：2026-12-12 11:02:59 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+40 / −4 行

#### 33.1 提交更改描述

上一提交的网关信息缓存仍挂在 `GatewayDetailViewModel` 实例上，在 zigbee ↔ plc Tab 间来回切换会销毁并重建 ViewModel，缓存随之丢失、重新走 telnet/SSH 拉取。本次提交把缓存提升为全局单例：在 `GatewaySessionRegistry.kt` 新增 `GatewayInfoCache`，以 `Any?` 形式保存 `plcInfo`/`plcWifi`/`plcDevices`/`overview`（与 UI 层数据类型解耦）。`fetchOverview` 在本 VM 无数据时先尝试从全局缓存恢复概览，拉取成功后写回缓存；`loadPlcGatewayInfo` 改为两级判定——本 VM 已有好数据且非强制时直接返回，否则尝试从全局缓存恢复 PLC 信息/WiFi 信息/子设备列表，都没有才真正拉取并把结果写回全局缓存。此后详情页跨页面销毁重建时直接复用全局缓存，仅手动刷新（force = true）才重新拉取。

#### 33.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 11 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 29 | 4 |

#### 33.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `fetchOverview` | `ui/gateway/GatewayDetailViewModel.kt:96` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:291` |

#### 33.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增 `object GatewayInfoCache`（`net/gateway/GatewaySessionRegistry.kt`）：四个属性 `plcInfo`/`plcWifi`/`plcDevices`/`overview` 以 `Any?`/`List<Any>` 存放，注释说明为解耦 UI 层数据类型；附文件级 KDoc 说明「跨页面网关信息缓存」用途。
- `loadPlcGatewayInfo` 的 KDoc 由「本 VM 缓存」更新为「本 VM 或全局缓存」。

#### 33.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fetchOverview`（修改） | 概览缓存提升到全局：非强制时先看本 VM `_overview`，为空再查全局 `GatewayInfoCache.overview`，命中则恢复到 StateFlow 后返回；真正拉取成功后把结果写回 `GatewayInfoCache.overview` 供页面重建时复用 | `force`（是否强制重新拉取，`Boolean`，默认 false）；读取成员 `_overview` 当前值与全局 `GatewayInfoCache.overview` | 无返回；副作用：从全局缓存恢复或经网关 8080 API 重新拉取 `_overview`，更新 `_overviewLoading`/`_overviewError`，成功后回写全局缓存并 `enrichDevicesFromDb` | — |
| `loadPlcGatewayInfo`（修改） | PLC 信息改为两级缓存：本 VM 已有好数据（model/mqttHost 非空或版本非「未知」）且非强制直接返回；否则从全局 `GatewayInfoCache` 恢复 `plcInfo`/`plcWifi`/`plcDevices`；都没有才重新 telnet+TFTP 拉取，并把解析结果写回全局缓存 | `force`（是否强制重新拉取，`Boolean`，默认 false）；读取成员 `_plcInfo` 现有值、全局 `GatewayInfoCache` 各字段、`settings.deviceCred(ip)` 凭据、手机本机 IPv4 地址 | 无返回；副作用：命中缓存时恢复 `_plcInfo`/`_plcWifi`/`_plcDevices`；未命中时经 `TelnetSessionManager.oneShotBatch` 让网关 TFTP 推送 `gw_info.txt`/`gw_snap.db`，解析后更新三者并回写 `GatewayInfoCache`，另更新 loading/error 状态 | 经 `enrichPlcDevicesFromDb` 间接执行：解析网关侧子设备库快照 `gw_snap.db`（由 `$PLC_DEVICES_DB` 复制、经 TFTP 推送到手机） |

<a id="commit-034"></a>

### 34. `b8cf916` feat: 网关连接 Tab 改为设备扫描，点击设备自动连接进侧边栏

**时间**：2026-12-12 11:08:51 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+88 / −19 行

#### 34.1 提交更改描述

本次提交把底部 Tab「网关连接」改为「设备扫描」：扫描到的设备卡片不再直接跳转详情页，而是点击后向会话注册表注册并自动连接——PLC 类型走 telnet 并延时发送用户名/密码自动登录，zigbee 等其他类型走 SSH，连接成功后设备进入侧边栏「已连接网关」，工具页统一从侧边栏进入（会话跨页面保持）。同时修复设备卡片连接状态不刷新的问题：卡片改为响应式订阅注册表的 `sessions` 流，在 entry 被创建后能重新组合，实时显示「点击连接/连接中/已连接」。为此新增 `DeviceConnector` 单例承载自动连接逻辑，并移除 `GatewayScreen` 的 `onOpenDevice` 回调与 `AppNavHost` 中对应导航调用。

#### 34.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 51 | 0 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 35 | 13 |
| 修改 | `ui/navigation/AppNavHost.kt` | 2 | 6 |

#### 34.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `connect` | `net/gateway/GatewaySessionRegistry.kt:72` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:32` |
| 修改 | `DeviceCard` | `ui/gateway/GatewayScreen.kt:98` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:69` |

#### 34.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增 `object DeviceConnector`（`net/gateway/GatewaySessionRegistry.kt`）：扫描页点击设备后的自动连接器（PLC telnet 自动登录 / 其他走 SSH）。
- 新增其私有成员 `scope`（`CoroutineScope(SupervisorJob() + Dispatchers.IO)`），用于在 IO 线程执行连接流程。
- `Dest.GATEWAY` 底部 Tab 标签由「网关连接」改为「设备扫描」；`GatewaySessionRegistry.kt` 文件级新增 `firstOrNull`/`launch` import 与说明注释。

#### 34.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `connect`（新增） | 点击扫描到的设备时自动连接：若该设备 SSH/Telnet 已连接或连接中则直接返回；读取已存设备凭据（缺省 root + PLC「1234321」/其他「admin」），PLC 走 telnet 连 23 端口并延时发送账号密码后标记已登录，其余走 SSH 连 22 端口，成功后保存凭据 | 参数 `ip`（设备 IP 地址）、`type`（网关类型 `GwType`，决定走 telnet 还是 SSH 及默认密码）；读取 `GatewaySessionRegistry` 注册表的会话状态、`SettingsRepository` 已保存设备凭据（DataStore） | 无返回（Unit）；副作用：发起 telnet/SSH 连接并自动登录（发送账号密码、`markLoggedIn`）、连接成功后保存设备凭据，全程在自带 IO 协程作用域中执行 | — |
| `GatewayScreen`（修改） | 扫描页移除 `onOpenDevice` 导航回调参数，标题由「网关连接」改为「设备扫描」，设备卡片不再携带回调，列表底部新增提示「点击设备自动连接并加入侧边栏已连接网关，工具页从侧边栏进入」 | 参数 `vm`（`GatewayViewModel`，默认经 viewModel 工厂创建）；读取其扫描状态、设备列表、扫描进度、本机 IP 流 | 无返回；渲染设备扫描页（标题与本机 IP、扫描/停止按钮、进度条、设备卡片列表、底部操作提示） | — |
| `DeviceCard`（修改） | 设备卡片改为点击即调用 `DeviceConnector.connect` 自动连接，并响应式订阅注册表 `sessions` 流，按 SSH/Telnet 状态实时显示「点击连接 →/连接中.../已连接 · 从侧边栏进入工具页」及对应颜色 | 参数 `device`（`ScannedDevice`，含 IP、设备类型、开放端口）；移除原 `onOpen` 回调参数；读取 `GatewaySessionRegistry.sessions` 流中该 IP 会话的 SSH/Telnet 状态 | 无返回；渲染单张设备卡片（IP、设备类型、开放端口 Chip、连接状态文字与颜色），点击触发自动连接 | — |
| `AppScaffold`（修改） | 主脚手架中 `GatewayScreen` 的调用不再传入 `onOpenDevice` 导航回调（设备改由点击自动连接进侧边栏），抽屉、底部 Tab 与其余路由保持不变 | 无参；读取 `navController` 当前回栈目的地、抽屉状态与协程作用域 | 无返回；渲染抽屉侧边栏、顶栏、底部导航栏及 `NavHost` 各路由页面 | — |

<a id="commit-035"></a>

### 35. `bf48838` feat: 侧边栏网关卡片显示 clientId

**时间**：2026-12-12 11:23:01 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+22 / −5 行

#### 35.1 提交更改描述

本次提交让侧边栏「已连接网关」卡片显示设备 clientId 而非裸 IP：会话注册表新增 `clientIds` 状态流（IP 到 clientId 的映射）和 `setClientId` 登记方法；PLC 网关信息加载成功（从 `mqtt.info` 解析出 `clientId`，含缓存恢复与实拉两条路径）及 zigbee 网关收到 UDP 心跳（取 `deviceId`）时登记。卡片主行优先显示已登记的 clientId（等宽字体，未加载前回退显示 IP），副行改为「类型 · IP · 连接状态」。对使用者的可见效果是侧边栏能以设备的真实标识区分多台网关。

#### 35.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 8 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 0 |
| 修改 | `ui/navigation/AppNavHost.kt` | 11 | 5 |

#### 35.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `setClientId` | `net/gateway/GatewaySessionRegistry.kt:38` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:291` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:622` |
| 修改 | `GatewayDrawer` | `ui/navigation/AppNavHost.kt:194` |

#### 35.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewaySessionRegistry` 新增私有属性 `_clientIds`（`MutableStateFlow<Map<String, String>>`）与对外只读属性 `clientIds`（`StateFlow`），并附注释「各网关已知 clientId（deviceId），侧边栏展示用」。
- `AppNavHost.kt` 文件级新增 import `androidx.compose.ui.text.font.FontFamily`（clientId 等宽显示用）。

#### 35.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setClientId`（新增） | 把某网关已知的 clientId 登记进注册表供侧边栏展示：id 非空白才写入，以 IP 为键合并进 `_clientIds` 状态流 | 参数 `ip`（网关 IP，作映射键）、`id`（clientId/deviceId，可为 null 或空白） | 无返回（Unit）；副作用：更新 `GatewaySessionRegistry._clientIds` 状态流（`StateFlow<Map<String, String>>`），订阅方（侧边栏）随之重组 | — |
| `loadPlcGatewayInfo`（修改） | 加载 PLC 网关信息（版本/产品/MQTT/WIFI/子设备），本次在两条拿到 `mqttClientId` 的路径上追加登记：缓存恢复时和实拉解析成功后都调用 `setClientId` 写入注册表 | 参数 `force`（是否强制重拉，默认 false）；读取 `_plcInfo` 当前值、`GatewayInfoCache` 全局缓存、`SettingsRepository` 设备凭据（DataStore），经 telnet 一次性组合命令收集网关信息 | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcDevices` 与全局缓存、登记 clientId、启停临时 TFTP 服务器、失败时写 `_plcInfoError` | `lme_devices.db`（网关侧 `/customer/jinyun/data/`，telnet `cp` 成 `/tmp/gw_snap.db` 后经 TFTP 推送到 App）· 下载子设备库快照 · 交 `enrichPlcDevicesFromDb` 解析 |
| `connectTerminal`（修改） | 建立网关终端连接：先启动 UDP 发现等心跳拿到端口与 `deviceId`，本次追加把 `deviceId` 作为 clientId 登记进注册表，再按类型走 telnet 自动登录或 SSH 连接 | 无参；读取成员 `ip`/`type`（当前网关）、UDP 发现结果（端口、`deviceId`）、`SettingsRepository` 已存设备凭据 | 无返回（Unit）；副作用：写 `_gwInfo`、登记 clientId、保存设备凭据、发起 telnet/SSH 连接并自动登录 | — |
| `GatewayDrawer`（修改） | 侧边栏抽屉的网关卡片改版：新增订阅 `clientIds` 流，主行显示该 IP 已登记的 clientId（等宽字体，未登记回退显示 IP），副行由「类型 + 已连接/连接中/已断开」改为「类型 · IP · 连接状态」三段式 | 参数 `onNavigateDest`（点击功能项回调）、`onOpenGateway`（点击网关卡片回调）；读取 `GatewaySessionRegistry` 的 `sessions` 与 `clientIds` 流 | 无返回；渲染抽屉（功能项列表、「已连接网关」分组、每张卡片的 clientId/类型/IP/状态/断开按钮） | — |

<a id="commit-036"></a>

### 36. `587b562` fix: 详情页点底部/侧边栏「设备扫描」直接弹回扫描页

**时间**：2026-12-12 11:26:05 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+18 / −9 行

#### 36.1 提交更改描述

本次提交修复导航问题：在网关详情页点击底部 Tab 或侧边栏的「设备扫描」时，此前用 `navigate(start route)` 方式跳转在详情页上不生效，页面无反应；现改为当目标为 `Dest.GATEWAY` 时直接 `popBackStack` 弹回到 `gateway` 路由（起始目的地），非 inclusive，因此扫描列表的既有状态得以保留，能立即回到之前的扫描结果；其他 Tab 仍走原来的 `navigate` + `popUpTo` 保存/恢复状态逻辑。侧边栏 `onNavigateDest` 回调与底部 `NavigationBarItem` 点击两处同步修改。仅修改 `AppNavHost.kt` 的 `AppScaffold` 一个函数。

#### 36.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/navigation/AppNavHost.kt` | 18 | 9 |

#### 36.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:70` |

#### 36.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 36.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AppScaffold`（修改） | 主脚手架导航修复：目标为 `Dest.GATEWAY`（设备扫描）时改用 `popBackStack` 弹回 `gateway` 路由（修复详情页上 `navigate` 不生效、扫描状态保留），其余 Tab 与侧边栏跳转仍按原 `navigate` + `popUpTo` 保存/恢复状态方式处理 | 无参；读取 `navController` 当前回栈目的地、抽屉状态、协程作用域，回调参数 `onNavigateDest`/`onOpenGateway` 传入的 `Dest` 或 IP/类型 | 无返回；渲染抽屉侧边栏、顶栏、底部导航栏及 `NavHost` 各路由页面（扫描页、详情页、文件、MQTT、broker、SSH、Telnet） | — |

<a id="commit-037"></a>

### 37. `c687d5e` feat: 设备扫描页显示设备 MAC 地址

**时间**：2026-12-12 11:42:18 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：5 个文件，+120 / −2 行

#### 37.1 提交更改描述

本次提交为设备扫描页增加设备 MAC 地址显示。由于 Android 10+ 系统限制应用读取 ARP 表（`/proc/net/arp` 报 EACCES、`ip neigh` netlink 被拒），MAC 按多个来源尽力获取：注册表新增 `macs` 状态流与 `setMac` 登记；PLC 自动连接登录后经 telnet `cat /customer/jinyun/mqtt.info` 抓取 `clientId`（即设备 MAC，按两位切分插冒号转成标准格式）登记；zigbee SSH 连接后执行 `ifconfig` 查 `HWaddr/ether` 登记；扫描结束时先试 `ip neigh`、回退读 `/proc/net/arp` 补全；扫描页还常驻监听网关 UDP 心跳（zigbee 每秒广播）随到随补。设备卡片新增「MAC xx:xx:…」行，取值优先级为扫描结果自带 MAC > 注册表 `macs` > `clientId` 推导。另把 `targetSdk` 从 34 降到 28 尝试解锁 ARP 读取（后续提交验证不可行会恢复）。对使用者的可见效果是扫描列表能直接看到各设备 MAC。

#### 37.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 1 | 1 |
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 33 | 0 |
| 修改 | `net/scan/LanScanner.kt` | 62 | 1 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 15 | 0 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 9 | 0 |

#### 37.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `setMac` | `net/gateway/GatewaySessionRegistry.kt:46` |
| 新增 | `enrichMacs` | `net/scan/LanScanner.kt:126` |
| 新增 | `enrichWithGatewayInfo` | `net/scan/LanScanner.kt:135` |
| 新增 | `readIpNeigh` | `net/scan/LanScanner.kt:143` |
| 新增 | `readProcArp` | `net/scan/LanScanner.kt:163` |
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:88` |
| 修改 | `scan` | `net/scan/LanScanner.kt:84` |
| 修改 | `DeviceCard` | `ui/gateway/GatewayScreen.kt:98` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:30` |

#### 37.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `ScannedDevice` 数据类新增可空字段 `mac`（默认 null），扫描结果可携带 MAC。
- `GatewaySessionRegistry` 新增私有属性 `_macs`（`MutableStateFlow<Map<String, String>>`）与只读 `macs`，附注释「各网关已知 MAC 地址（连接后主动查询获得），扫描卡片展示用」。
- `GatewayViewModel` 新增成员 `discovery`（`GatewayDiscovery` 实例），用于接收网关 UDP 心跳。
- 非 Kotlin 文件：`app/build.gradle.kts` 的 `targetSdk` 由 34 改为 28（试验性质，之后恢复）；`LanScanner.kt` 类注释与 `ScannedDevice` 文档同步更新。

#### 37.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setMac`（新增） | 把某网关已知 MAC 登记进注册表供扫描卡片展示：MAC 非空白才以 IP 为键合并进 `_macs` 状态流，并统一转大写 | 参数 `ip`（网关 IP，作映射键）、`mac`（MAC 地址字符串，可为 null 或空白） | 无返回（Unit）；副作用：更新 `GatewaySessionRegistry._macs` 状态流，订阅方（扫描卡片）随之重组 | — |
| `enrichMacs`（新增） | 扫描结束后补全设备 MAC：先读 `ip neigh` 邻居表、为空回退读 `/proc/net/arp`，把得到的 IP 到 MAC 映射填进仍缺 MAC 的扫描设备 | 无参；读取 `LanScanner._devices` 当前设备列表及系统邻居表/ARP 文件内容 | 无返回（Unit）；副作用：更新 `_devices`，为 `mac == null` 的设备补上 MAC | — |
| `enrichWithGatewayInfo`（新增） | 用 UDP 心跳发现的网关信息补充 MAC（Android 10+ 读不到 ARP 表时的主要来源）：对映射中存在且 MAC 非空白的 IP，给缺 MAC 的扫描设备填入大写 MAC | 参数 `gateways`（IP 到 `GatewayInfo` 的映射，来自 UDP 心跳流） | 无返回（Unit）；副作用：更新 `LanScanner._devices`，随心跳到达逐步补全 MAC | — |
| `readIpNeigh`（新增） | 执行 `ip neigh show` 解析内核邻居表取 MAC：用正则匹配「IP dev 网卡 lladdr MAC」行，转大写后构建 IP 到 MAC 映射，失败记录日志并返回空映射 | 无参；依赖执行外部命令 `ip neigh show` 的输出 | 返回 `Map<String, String>`（IP 到大写 MAC）；副作用：启动子进程并写 `LanScanner` 调试日志 | — |
| `readProcArp`（新增） | 回退读取 `/proc/net/arp` 文件解析 ARP 表：跳过表头，仅取 Flags 为 0x2（已完成解析）且 MAC 非全零的行，构建 IP 到大写 MAC 映射，失败记录日志并返回空映射 | 无参；读取系统文件 `/proc/net/arp`（Android 10+ 应用通常无权限，故作回退） | 返回 `Map<String, String>`（IP 到大写 MAC） | — |
| `connect`（修改） | 自动连接流程追加 MAC/clientId 抓取：PLC telnet 登录后发 `cat /customer/jinyun/mqtt.info` 并以空行冲刷行缓冲，正则取 12 位 `clientId` 登记为 clientId 并推导成 MAC；zigbee SSH 连上后延时执行 `ifconfig \| grep -m1 -E 'HWaddr\|ether'` 提取 MAC 登记 | 参数 `ip`（设备 IP）、`type`（`GwType`，决定 telnet 或 SSH 路径与默认密码）；读取注册表会话状态、`SettingsRepository` 已存凭据、telnet 已收行缓冲 | 无返回（Unit）；副作用：发起 telnet/SSH 连接并自动登录、发送查询命令、登记 clientId 与 MAC、保存凭据 | — |
| `scan`（修改） | 局域网端口扫描主流程不变（并发探测 /24 网段、按 IP 排序写入设备列表），仅在扫描正常结束（状态 DONE）后追加调用 `enrichMacs` 从系统邻居/ARP 表补全 MAC | 参数 `localIp`（本机局域网 IP，用于推算 /24 网段）、`ports`（待探测端口列表，默认 `DEFAULT_PORTS`）；读取 `_state` 当前扫描状态 | 无返回（挂起函数）；副作用：更新 `_devices`/`_progress`/`_state`，结束时补全设备 MAC | — |
| `DeviceCard`（修改） | 设备卡片新增 MAC 展示行：按「扫描结果自带 MAC > 注册表 `macs` > `clientId`（12 位十六进制时按两位插冒号转大写）」取值，非空则显示等宽字体「MAC xx:xx:…」 | 参数 `device`（`ScannedDevice`，含 IP、类型、开放端口、可空 `mac`）；读取注册表 `sessions`/`clientIds`/`macs` 流 | 无返回；渲染单张设备卡片（IP、设备类型、端口 Chip、MAC 行、连接状态文字与颜色），点击触发自动连接 | — |
| `startScan`（修改） | 发起扫描时在扫描协程里追加常驻 UDP 心跳监听：启动 `discovery` 并收集 `gateways` 流，每收到一批网关信息就调 `enrichWithGatewayInfo` 随到随补 MAC | 无参；读取 `_localIp`（为空时先从 `NetUtil` 探测本机 IP） | 无返回（Unit）；副作用：启动扫描协程与 UDP 心跳监听、更新 `scanner` 设备/状态流 | — |

<a id="commit-038"></a>

### 38. `92769d0` chore: 验证权限方案不可行，恢复 targetSdk 34

**时间**：2026-12-12 11:45:09 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+4 / −6 行

#### 38.1 提交更改描述

本次提交是对上一提交 `targetSdk` 降级试验的收尾回退：实测（含卸载重装刷新 SELinux 域、并在 `AndroidManifest.xml` 补充 Wi-Fi/定位权限声明）证明 Android 13 MIUI 上所有应用域都被禁止读取 `/proc/net/arp` 和 netlink，属 SELinux 强制限制，运行时权限无法解开，因此把 `targetSdk` 从 28 恢复为 34，MAC 获取维持上一提交确定的业务来源方案（UDP 心跳 / `clientId` 推导 / 连接后主动查询）。代码层面仅清理 `readIpNeigh`/`readProcArp` 两个函数中的调试日志（移除 `ip neigh` 退出码输出与两处失败 `Log.e`）。权限声明保留在 Manifest 中。

#### 38.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 1 | 1 |
| 修改 | `app/src/main/AndroidManifest.xml` | 3 | 0 |
| 修改 | `net/scan/LanScanner.kt` | 0 | 5 |

#### 38.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `readIpNeigh` | `net/scan/LanScanner.kt:143` |
| 修改 | `readProcArp` | `net/scan/LanScanner.kt:160` |

#### 38.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：`app/build.gradle.kts` 的 `targetSdk` 由 28 恢复为 34（撤销上一提交的试验性降级）。
- 非 Kotlin 文件：`app/src/main/AndroidManifest.xml` 新增 `ACCESS_WIFI_STATE`、`CHANGE_WIFI_STATE`、`ACCESS_FINE_LOCATION` 三条权限声明（验证期间补充，予以保留）。

#### 38.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `readIpNeigh`（修改） | 执行 `ip neigh show` 解析内核邻居表构建 IP 到大写 MAC 映射，逻辑不变；本次仅移除退出码/输出前 200 字符的调试 `Log.i` 与失败时的 `Log.e`，静默回退为空映射 | 无参；依赖执行外部命令 `ip neigh show` 的输出 | 返回 `Map<String, String>`（IP 到大写 MAC，失败为空映射） | — |
| `readProcArp`（修改） | 回退读取 `/proc/net/arp` 解析 ARP 表（仅取 Flags 0x2 且 MAC 非全零的行）构建 IP 到大写 MAC 映射，逻辑不变；本次仅移除失败时的调试 `Log.e`，静默回退为空映射 | 无参；读取系统文件 `/proc/net/arp`（Android 10+ 应用通常无权限，故作回退） | 返回 `Map<String, String>`（IP 到大写 MAC，失败为空映射） | — |

<a id="commit-039"></a>

### 39. `3a59ba8` fix: PLC 已登录会话不再重复发送账号密码等命令

**时间**：2026-12-12 11:53:40 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+29 / −17 行

#### 39.1 提交更改描述

本次提交修复 PLC 已登录会话被重复发送登录命令的问题：扫描页点击设备时 `DeviceConnector.connect` 已完成 telnet 登录（发送 root/1234321 并 `markLoggedIn`），随后进入详情页触发 `connectTerminal` 时又会盲发一遍账号密码，这些内容被 shell 当作命令执行，产生一堆无用报错。修复方式是增加 `loggedIn` 检查：`connectTerminal` 发现已登录（telnet 已连接且 `loggedIn` 为真）直接返回；自动登录分支也加 `!loggedIn` 条件，只在未登录时才发送账号密码；`DeviceConnector.connect` 里 `cat /customer/jinyun/mqtt.info` 抓 `clientId`（即 MAC）的逻辑同样只在注册表中尚未登记该 IP 的 `clientId` 时才执行，避免重复发命令。对使用者的可见效果是从扫描页进入详情页时终端不再出现无谓的报错回显。

#### 39.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 19 | 16 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 10 | 1 |

#### 39.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:88` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:622` |

#### 39.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 39.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `connect`（修改） | 扫描页点击设备的自动连接，逻辑不变（PLC telnet 自动登录、其余 SSH），仅把 PLC 登录后「`cat /customer/jinyun/mqtt.info` 抓 `clientId` 并推导 MAC」一段包进「注册表尚无该 IP `clientId`」的条件，避免重复发命令 | 参数 `ip`（设备 IP）、`type`（`GwType`，决定 telnet 或 SSH 路径与默认密码）；读取注册表会话状态与 `clientIds`、`SettingsRepository` 已存凭据、telnet 已收行缓冲 | 无返回（Unit）；副作用：发起 telnet/SSH 连接并自动登录、（`clientId` 未取得时）发送 `cat mqtt.info` 并登记 `clientId`/MAC、保存凭据 | — |
| `connectTerminal`（修改） | 详情页建立终端连接：UDP 发现后新增已登录短路——telnet 已连接且 `loggedIn` 为真直接返回，不再重发账号密码；自动登录分支追加 `!loggedIn` 条件，仅未登录时才延时发送账号密码并 `markLoggedIn`，zigbee SSH 分支不变 | 无参；读取成员 `ip`/`type`（当前网关）、UDP 发现结果、telnet `state` 与 `loggedIn` 状态、`SettingsRepository` 已存凭据 | 无返回（Unit）；副作用：写 `_gwInfo`、登记 `clientId`、保存设备凭据、（未登录时）发起 telnet/SSH 连接并自动登录 | — |

<a id="commit-040"></a>

### 40. `1caf173` fix: zigbee 网关侧边栏显示 clientId（wifi MAC）

**时间**：2026-12-12 12:00:36 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+10 / −2 行

#### 40.1 提交更改描述

本次提交修复 zigbee 网关侧边栏常常显示不出 clientId 的问题：zigbee 的 `clientId` 本应来自 UDP 心跳的 `deviceId`（即 wifi MAC 去冒号），但手机对 `255.255.255.255` 广播的接收时好时坏，心跳收不到时侧边栏只能回退显示 IP。现改为 `DeviceConnector.connect` 的 SSH 分支查到 MAC（`ifconfig` 的 `HWaddr/ether`）后，在登记 `setMac` 的同时把去冒号大写 MAC 同步登记为 `clientId`（仅在该 IP 尚无 `clientId` 时，与心跳 `deviceId` 格式一致）；侧边栏 `GatewayDrawer` 卡片主行相应增加回退链：`clientId` > MAC > IP。对使用者的可见效果是即使 UDP 心跳丢失，zigbee 网关在侧边栏也能以 MAC 形式的标识显示。

#### 40.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 7 | 1 |
| 修改 | `ui/navigation/AppNavHost.kt` | 3 | 1 |

#### 40.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:88` |
| 修改 | `GatewayDrawer` | `ui/navigation/AppNavHost.kt:203` |

#### 40.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 40.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `connect`（修改） | 自动连接的 SSH（zigbee 等）分支查到 MAC 后改为：大写后登记 `setMac`，并在注册表尚无该 IP `clientId` 时把去冒号 MAC 登记为 `clientId`（zigbee `deviceId` 即 wifi MAC 去冒号），补上心跳收不到的场景；PLC telnet 分支不变 | 参数 `ip`（设备 IP）、`type`（`GwType`，决定 telnet 或 SSH 路径与默认密码）；读取注册表会话状态与 `clientIds`、`SettingsRepository` 已存凭据、SSH `ifconfig` 查询输出 | 无返回（Unit）；副作用：发起 telnet/SSH 连接并自动登录、发送 MAC 查询命令、登记 MAC 与（缺失时）`clientId`、保存凭据 | — |
| `GatewayDrawer`（修改） | 侧边栏网关卡片主行显示增加回退链：优先 `clientId`（zigbee/PLC 均等于 wifi MAC 去冒号），未登记回退已查到的 MAC，再回退 IP；其余布局（功能项、状态副行、断开按钮）不变 | 参数 `onNavigateDest`（点击功能项回调）、`onOpenGateway`（点击网关卡片回调）；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` 流 | 无返回；渲染抽屉（功能项列表、「已连接网关」分组、每张卡片的标识主行/类型/IP/状态副行/断开按钮） | — |

<a id="commit-041"></a>

### 41. `ba2522b` feat: MQTT 服务端页新增路由器级劫持方案

**时间**：2026-12-12 12:39:12 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+93 / −0 行

#### 41.1 提交更改描述

本次提交在 MQTT 服务端页（`BrokerScreen`）新增「路由器级劫持」方案卡片：思路是在路由器上把 `mqtt.ikingcity.com` 解析或 DNAT 到手机，任意网关只需重启服务即可连入 App 内嵌 broker，无需逐台修改网关配置（与既有逐网关改 `mqtt.info` 的劫持方式互补）。卡片按当前手机 IP 与实时解析的云端 IP 动态生成 OpenWrt 配置命令，分三层覆盖——dnsmasq `address` 域名劫持、iptables 53 端口 DNAT（拦截 PLC 直查 114.114.114.114 等外部 DNS）、以及拿到云端 IP 后按目的 1883 端口 DNAT 的更彻底方案；并附普通路由器（自定义 hosts/DNS）设置说明与恢复方式。卡片下方为已连接且支持重启的网关列表，提供「重启重连」按钮：PLC 执行 `kill $(pidof plcp_run)`、zigbee 执行 `/etc/init.d/zigbee_bridge restart`，只重启网关服务使其按路由器 DNS 重新连接，不改网关配置。为此会话 `Entry` 新增可空 `restartService` 闭包成员，由 `GatewayDetailViewModel` 的 `init` 块注册。

#### 41.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 2 | 0 |
| 修改 | `ui/broker/BrokerScreen.kt` | 79 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 12 | 0 |

#### 41.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `RouterHijackCard` | `ui/broker/BrokerScreen.kt:233` |
| 修改 | `BrokerScreen` | `ui/broker/BrokerScreen.kt:33` |

#### 41.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewaySessionRegistry.Entry` 新增成员 `restartService: (suspend () -> String)?`（默认 null）及注释「路由器劫持模式下：不改网关配置，仅重启网关服务使其重新解析/重连」，供 broker 页调用。
- `GatewayDetailViewModel` 的 `init` 块中为 `sessionEntry.restartService` 注册闭包：PLC 经 `gwExec` 执行 `kill $(pidof plcp_run)` 并延时 8 秒，zigbee 经 SSH 执行 `/etc/init.d/zigbee_bridge restart` 并延时 3 秒，返回结果提示文案。
- `BrokerScreen.kt` 文件级新增文件头注释「路由器级劫持：在路由器把 mqtt.ikingcity.com 解析/DNAT 到手机，网关重启即连 App broker」。

#### 41.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `RouterHijackCard`（新增） | 渲染「路由器级劫持」卡片：解析 `mqtt.ikingcity.com` 云端 IP，结合本机 IP 生成 OpenWrt 三层劫持命令（dnsmasq address、53 端口 DNAT、1883 端口 DNAT）与普通路由器/恢复说明，列出支持重启的已连网关并提供「重启重连」按钮（调用其 `restartService` 闭包） | 无参；读取 `GatewaySessionRegistry.sessions` 流（筛 `restartService != null` 的会话）、`NetUtil` 本机 IPv4、DNS 解析的云端 IP | 无返回；渲染方案说明、等宽字体 shell 命令、网关重启按钮列表与执行结果状态文字；点击按钮经会话闭包在网关执行服务重启命令 | — |
| `BrokerScreen`（修改） | MQTT 服务端页整体布局不变（broker 控制、网关劫持卡、客户端列表、消息/运行日志），仅在 `GatewayHijackCard` 之后追加渲染新增的 `RouterHijackCard`，把路由器级劫持方案纳入服务端集中管理 | 参数 `vm`（`BrokerViewModel`，默认经 viewModel 工厂创建）；读取其 broker 状态、客户端、消息、日志、端口流 | 无返回；渲染 MQTT 服务端页（broker 运行状态与端口控制、两张劫持卡片、已连接客户端、消息日志、运行日志） | — |

<a id="commit-042"></a>

### 42. `76cb598` feat: 设备扫描页识别路由器

**时间**：2026-12-12 12:49:18 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+44 / −9 行

#### 42.1 提交更改描述

设备扫描页此前只能把扫到的设备归为「zigbee中枢网关」「plc中枢网关」「SSH 设备」「Telnet 设备」「MQTT 服务」「网络设备」几类，无法区分普通网络设备和家用/办公路由器。本次提交在 `LanScanner` 中新增路由器识别逻辑：对不属于已知网关类型（`gwTypeOfPorts` 结果为 `GENERIC`）且开放 80 或 8080 HTTP 端口的设备，向其 UDP 53 端口发送一条构造好的 DNS A 查询报文——路由器普遍运行 dnsmasq 等 DNS 服务会响应，500 毫秒内收到任何响应即判为路由器。识别结果通过 `ScannedDevice` 新增的 `isRouter` 字段传递，设备类型显示为「路由器」。提交说明注明真机验证 192.168.31.1 正确显示「路由器」。仅修改 `LanScanner.kt` 一个文件，新增 `dnsProbe`、修改 `scan` 各一个函数。

#### 42.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/scan/LanScanner.kt` | 44 | 9 |

#### 42.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `dnsProbe` | `net/scan/LanScanner.kt:198` |
| 修改 | `scan` | `net/scan/LanScanner.kt:88` |

#### 42.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 修改属性 `deviceType`（`ScannedDevice` 计算属性）：新增顶层判断，`isRouter` 为真时返回「路由器」，否则按原有的 `gwType` 与开放端口逻辑返回「zigbee中枢网关」「plc中枢网关」「SSH 设备」「Telnet 设备」「MQTT 服务」或「网络设备」。
- 数据类 `ScannedDevice` 新增带默认值的属性 `isRouter: Boolean = false`（非函数行改动），不影响既有调用点。
- 类 `LanScanner` 内新增一段注释，说明 DNS 探测的判定依据（非函数行改动）。

#### 42.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `dnsProbe`（新增） | DNS 探测：向目标主机的 UDP 53 端口发送一条构造的标准 DNS 查询报文（qname 为 www.baidu.com 的 A 记录查询），500 毫秒超时内收到任何响应即判定该设备提供 DNS 服务（路由器特征）返回 true，超时或异常返回 false | 参数 `host`：待探测的主机 IP 字符串（来自扫描到的子网主机）；读取成员变量 `cancelled`，已取消则直接返回 false | 返回 `Boolean`，表示该主机是否响应 DNS 查询；副作用：经 `DatagramSocket` 向主机 53 端口发送一个 UDP 报文并尝试接收响应 | — |
| `scan`（修改） | 并发扫描子网内各主机的开放端口并更新设备列表与进度；本次在拿到开放端口后新增路由器判定：当端口组合经 `gwTypeOfPorts` 判为 `GENERIC` 且开放 80 或 8080 时，调用 `dnsProbe` 做 DNS 探测，有响应则 `isRouter` 为真，并把它传入新构造的 `ScannedDevice` 参与列表排序与展示 | 参数 `localIp`：本机 IP，用于推导子网主机列表；参数 `ports`：要探测的端口列表，默认 `DEFAULT_PORTS`；读取状态 `_state`、`_devices`、`_progress` 和成员 `cancelled` | 无返回（Unit）；副作用：更新 `_devices` 设备列表（新增项带 `isRouter` 标记并按 IP 排序）、`_progress` 扫描进度、`_state` 状态（完成/取消），扫描完成后触发 `enrichMacs()` 补充 MAC 信息 | — |

<a id="commit-043"></a>

### 43. `28c3918` feat: MQTT 客户端页显示可连接 broker 列表

**时间**：2026-12-12 13:09:49 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+78 / −0 行

#### 43.1 提交更改描述

MQTT 客户端页此前需要手动输入 broker 地址才能连接。本次提交新增可连接 broker 注册表 `MqttBrokerRegistry`：网关扫描完成后，把扫描结果中开放 1883 端口的设备登记为可连接 broker——zigbee 中枢网关标注「主要」并置顶，PLC 中枢网关标注其本地 mosquitto、其余开放 1883 的设备标为「MQTT 设备」，另外固定附加一个 App 本地 broker（127.0.0.1）；列表按 `preferred` 降序排序。MQTT 客户端页顶部新增「可连接 Broker」卡片展示该列表，每项提供「连接」按钮，点击后自动填充 host/port（并清空账号密码）并立即发起连接。提交涉及 3 个文件：`GatewaySessionRegistry.kt` 新增注册表与数据类，`GatewayViewModel.startScan` 在扫描后登记 broker，`MqttClientScreen` 新增列表卡片。

#### 43.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 30 | 0 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 2 | 0 |
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 46 | 0 |

#### 43.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `updateFromDevices` | `net/gateway/GatewaySessionRegistry.kt:181` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:30` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:36` |

#### 43.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增单例 `MqttBrokerRegistry`（`net/gateway/GatewaySessionRegistry.kt`）：可连接 broker 注册表，文件头新增说明注释（扫描发现的开放 1883 端口设备 + App 本地 broker，zigbee 中枢网关排最前）。
- 新增数据类 `Broker`（嵌套于 `MqttBrokerRegistry`）：字段 `host`、`port`（默认 1883）、`label`、`preferred`（默认 false，标记主要连接对象）。
- `MqttBrokerRegistry` 新增私有可写属性 `_brokers`（`MutableStateFlow<List<Broker>>`）与对外只读属性 `brokers`（`StateFlow<List<Broker>>`）。

#### 43.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `updateFromDevices`（新增） | 扫描完成后登记可连接 broker：筛选开放 1883 端口的设备并按网关类型生成条目（zigbee 中枢网关标 `preferred=true` 为主要对象、PLC 网关标注「本地 mosquitto」、其余标「MQTT 设备」），追加 App 本地 broker（127.0.0.1）后按 `preferred` 降序排序，整体替换注册表列表 | 参数 `devices`：设备扫描结果列表（`ScannedDevice`），据其 `openPorts` 判断 1883 端口、据 `ip` 与 `gwType` 生成标签 | 无返回（Unit）；副作用：更新 `_brokers`（对外为 `brokers` StateFlow），驱动 MQTT 客户端页「可连接 Broker」卡片刷新 | — |
| `startScan`（修改） | 启动网关扫描并在扫描协程中开启 UDP 心跳监听补 MAC、订阅网关发现流补充设备信息；本次在扫描完成后追加调用 `MqttBrokerRegistry.updateFromDevices`，把最新扫描结果登记为 MQTT 客户端页的可连接 broker 列表（zigbee 网关优先展示） | 无参；读取 `_localIp`（为空时先取本机 IPv4 地址）、`scanner.devices` 扫描结果；使用 `viewModelScope` 与 `scanJob` | 无返回（Unit）；副作用：发起 `scanner.scan` 扫描、启动 `discovery` 并随网关流调用 `enrichWithGatewayInfo`、更新 broker 注册表 | — |
| `MqttClientScreen`（修改） | MQTT 客户端页 Composable；本次在状态栏下方新增「可连接 Broker」卡片：从 `MqttBrokerRegistry.brokers` 收集列表逐项渲染标签（`preferred` 项追加「（主要）」并以主题色高亮）与 `host:port`，「连接」按钮点击时把该项 host/port 填入输入框、清空账号密码并调用 `vm.connect` 直接发起连接（连接中禁用） | 参数 `vm`：`MqttClientViewModel`，默认经 `MqttClientViewModel.Factory()` 创建；读取连接状态 `state`、连接历史 `history` 与 `MqttBrokerRegistry.brokers` | 无返回；渲染状态栏文本、「可连接 Broker」卡片（标签、地址、连接按钮）及原有表单/订阅/发布/日志区；点击连接按钮更新 `host`/`port`/`user`/`password` 输入状态并触发 `vm.connect` | — |

<a id="commit-044"></a>

### 44. `a93b548` feat: MQTT 客户端页订阅/发布 topic 改为下拉选择

**时间**：2026-12-12 13:47:13 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+103 / −6 行

#### 44.1 提交更改描述

MQTT 客户端页的订阅/发布 Topic 此前是纯手动输入框，用户需要自己拼网关 topic。本次提交把两处输入框换成可编辑下拉 `TopicDropdown`：订阅下拉候选包含 `#`（订阅所有）、网关具体 topic 与收到过消息的 topic，发布下拉只含具体 topic（不带 `#`）；输入框仍支持手动编辑，下拉只是候选辅助。配合此功能，连接 broker 成功后会延时 1.2 秒静默订阅 `#` 学习 topic——从收到的消息 topic 反推网关基路径（剥掉 `/message/up`、`/command`、`/ota` 等末段），生成同组的 `message/up`、`command/down`、`command/ack`、`ota/ack` 候选，发布下拉随之即时可用。同时在 `GatewaySessionRegistry` 新增「IP→型号」登记接口 `setModel`，并在 PLC 网关信息加载、网关终端连接两处登记型号，为后续按型号/clientId 生成网关标准 topic 提供数据。

#### 44.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 8 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 0 |
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 87 | 6 |
| 修改 | `ui/mqtt/MqttClientViewModel.kt` | 5 | 0 |

#### 44.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `setModel` | `net/gateway/GatewaySessionRegistry.kt:48` |
| 新增 | `TopicDropdown` | `ui/mqtt/MqttClientScreen.kt:284` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:303` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:636` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:39` |
| 修改 | `connect` | `ui/mqtt/MqttClientViewModel.kt:32` |

#### 44.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewaySessionRegistry` 新增私有属性 `_models`（`MutableStateFlow<Map<String, String>>`）与对外只读属性 `models`（`StateFlow<Map<String, String>>`），并新增注释说明其用途（各网关已知型号，拼 MQTT topic 用）。
- `MqttClientScreen.kt` 文件级新增 import `DropdownMenuItem`、`ExposedDropdownMenuBox`、`ExposedDropdownMenuDefaults`，以及 `TopicDropdown` 的 KDoc 注释与 `@OptIn(ExperimentalMaterial3Api::class)` 注解（非函数行改动）。

#### 44.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setModel`（新增） | 登记网关型号到全局注册表：型号非空时把「IP→型号」键值对并入 `_models` 映射，供 MQTT 客户端页按型号拼接网关 topic 用；型号为空或空白则不更新 | 参数 `ip`：网关 IP（映射键，来自当前连接的网关）；参数 `model`：网关型号字符串（如 zhiju.gateway.pp2，可空） | 无返回（Unit）；副作用：型号非空时更新 `_models`（对外为 `models` StateFlow） | — |
| `TopicDropdown`（新增） | 可编辑的 topic 下拉组件：用 `ExposedDropdownMenuBox` 包住可手动输入的 `OutlinedTextField`，展开时列出候选 topic（候选为空时显示占位项「（暂无候选，先订阅 # 收消息）」），点选候选项即回填输入框并收起菜单 | 参数 `label`：输入框标签（如「Topic（可选 # 订阅所有）」）；`value`：当前输入值；`onValueChange`：值变更回调；`options`：候选 topic 列表；`modifier`：布局修饰符（默认无） | 无返回；渲染带下拉菜单的可编辑输入框；选中候选项时触发 `onValueChange` 回填 | — |
| `loadPlcGatewayInfo`（修改） | 拉取并缓存 PLC 网关信息（版本、MQTT/产品/WIFI 配置、子设备库快照）；本次在两处数据落定后追加调用 `GatewaySessionRegistry.setModel` 登记网关型号——从全局缓存恢复时登记 `cached.model`，经 Telnet 组合命令加 TFTP 拉取解析成功后登记 `info.model` | 参数 `force`：是否强制重新拉取（默认 false，且已有有效数据时不重复拉取）；读取 `_plcInfo` 现状、`GatewayInfoCache` 缓存、`settings.deviceCred` 凭据、手机局域网 IP | 无返回（Unit）；副作用：更新 `_plcInfo`/`_plcWifi`/`_plcDevices` 与 `GatewayInfoCache`、经 `TelnetSessionManager.oneShotBatch` 执行组合命令并接收 TFTP 推送文件、登记 clientId 与 model 到注册表；失败时保留旧数据并更新 `_plcInfoError` | 网关子设备库（网关侧，`cp` 为 /tmp/gw_snap.db 后经 TFTP 拉取）· 下载快照文件 · 交 `enrichPlcDevicesFromDb` 解析子设备并登记复用 |
| `connectTerminal`（修改） | 连接网关终端（PLC 走 Telnet 并自动登录，其余走 SSH）；本次在拿到 UDP 心跳信息后追加调用 `GatewaySessionRegistry.setModel(ip, it.model)` 登记网关型号（连同原有的 clientId 登记与端口赋值），供 MQTT 客户端页 topic 候选使用 | 无参；读取成员 `ip`/`type`（当前网关）、`discovery` 心跳流（`waitFor` 4 秒超时）、`settings.deviceCred` 凭据、`telnet`/`ssh` 会话状态 | 无返回（Unit）；副作用：更新 `_gwInfo` 与 `mqttPort`/`httpPort`、登记 clientId/model、按网关类型建立 Telnet 或 SSH 连接并保存凭据 | — |
| `MqttClientScreen`（修改） | MQTT 客户端页 Composable；本次把订阅/发布 Topic 输入框替换为 `TopicDropdown`：从注册表收集 `clientIds`/`models`，对收到消息的 topic 反推网关基路径（去掉 `/message`、`/command`、`/ota` 末段）生成同组 message/up、command/down、command/ack、ota/ack 候选，并入收到过的 topic 去重；订阅下拉额外提供 `#`（订阅所有），发布下拉不含 `#` | 参数 `vm`：`MqttClientViewModel`（默认经 `MqttClientViewModel.Factory()` 创建）；读取 `state`/`messages`/`subscriptions`/`history`/`topics`、注册表 `clientIds`/`models`、`MqttBrokerRegistry.brokers` | 无返回；渲染状态栏、可连接 Broker 卡片、订阅/发布区的 Topic 下拉（标签分别为「Topic（可选 # 订阅所有）」「Topic（只能选具体 topic）」）及原有表单/日志区；候选项点击经 `onValueChange` 更新 `subTopic`/`pubTopic` | — |
| `connect`（修改） | 连接指定 broker 并记录连接历史；本次在连接后延时 1.2 秒，若状态已为 `CONNECTED` 则静默订阅 `#`（QoS 0）——既在页面上展示全部消息，也为 topic 下拉自动学习候选，订阅失败经 `runCatching` 吞掉不影响主流程 | 参数 `host`/`port`：broker 地址与端口（来自输入框或一键连接）；`user`/`password`：账号密码（空串转 null，匿名连接）；读取 `wrapper` 连接状态 | 无返回（Unit）；副作用：经 `wrapper.connect` 建立 MQTT 连接、`settings.addMqttHistory` 记录历史、连接成功后经 `wrapper.subscribe("#", 0)` 订阅全部主题 | — |

<a id="commit-045"></a>

### 45. `d1f4db8` feat: MQTT 客户端页发布区增加命令模板（配网命令）

**时间**：2026-12-12 14:05:54 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+84 / −0 行

#### 45.1 提交更改描述

MQTT 客户端页发布区此前只能手填 topic 和 payload，拼配网命令容易出错。本次提交在发布卡片新增命令模板区：一排命令 chips（「PLC 配网」「zigbee 配网」）、组网时长输入框（仅允许数字，默认 60 秒）和「生成命令」按钮；点击按钮自动拼接正确的 topic（`zhiju|rexense/{model}/{deviceId}/command/down`）与标准 rexense 协议 payload（`sequence` 取毫秒时间戳×1000、`join_second` 必须为字符串），填入发布区的 Topic/Payload 输入框，用户再点「发布」下发，并在下方提示生成结果或缺失 deviceId 的原因。模板定义为顶层常量 `COMMAND_PRESETS` 列表，后续新增命令往列表追加一项即可。基路径来源：优先用从收到的消息 topic 学习到的基路径（`discoveredBases`），没有则回退注册表 clientId 配上型号（注册表登记的型号或预设默认型号）。仅修改 `MqttClientScreen.kt` 一个文件，新增 `pairingPayload` 一个函数。

#### 45.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 84 | 0 |

#### 45.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `pairingPayload` | `ui/mqtt/MqttClientScreen.kt:438` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:39` |

#### 45.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增私有数据类 `CommandPreset`：字段 `name`（UI 显示名）、`prefix`（topic 前缀：zhiju / rexense）、`code`（协议命令码，如 start_plc_join）、`defaultModel`（默认型号）。
- 新增顶层常量 `COMMAND_PRESETS`：预置「PLC 配网」（前缀 zhiju、命令码 start_plc_join、默认型号 zhiju.gateway.pp2）与「zigbee 配网」（前缀 rexense、命令码 start_zigbee_join、默认型号 zhiju.gateway.rg002）两个模板。
- `MqttClientScreen.kt` 文件级新增模板区注释与 `pairingPayload` 的 KDoc（说明 sequence = timestamp * 1000、join_second 必须字符串）。

#### 45.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `pairingPayload`（新增） | 构造 rexense 组网命令的标准 JSON payload：置 version 2.0、vendor rexense、flowDirection/controlType 等固定字段，timestamp 取当前毫秒、sequence 为毫秒×1000 的字符串，data 数组携带 model、deviceId、协议 code 与 `join_second`（组网时长，须为字符串），返回序列化后的 JSON | 参数 `model`：网关型号（从基路径第 2 段还原，下划线换回点）；`deviceId`：网关设备 ID（基路径第 3 段）；`code`：协议命令码（来自所选模板）；`seconds`：组网时长（秒，来自输入框，缺省 60） | 返回 `String`：序列化后的 rexense 协议 JSON payload，填入发布区 Payload 输入框后经 MQTT 下发 | — |
| `MqttClientScreen`（修改） | MQTT 客户端页 Composable；本次在发布卡片新增命令模板区：渲染 `COMMAND_PRESETS` 的命令 chips、组网时长输入（仅数字、默认 60）与「生成命令」按钮——基路径优先取 `discoveredBases` 中匹配模板前缀者，回退注册表 clientId 配型号（`models` 登记值或 `defaultModel`）拼成 prefix/model/deviceId；取不到则提示先在扫描页连接网关，取到则把 `pubTopic` 填为「基路径/command/down」、`pubPayload` 填为 `pairingPayload` 生成结果并提示点「发布」下发 | 参数 `vm`：`MqttClientViewModel`（默认经 `MqttClientViewModel.Factory()` 创建）；读取 `state`/`messages` 等页面状态、`discoveredBases` 学习到的基路径、注册表 `clientIds`/`models`、顶层常量 `COMMAND_PRESETS` | 无返回；渲染命令模板 chips、组网时长输入、生成命令按钮与状态提示（`cmdStatus`）及页面其余部分；生成命令时更新 `pubTopic`/`pubPayload`/`cmdStatus`/`presetIdx`/`joinSeconds` 状态 | — |

<a id="commit-046"></a>

### 46. `553d2f7` fix: 设备扫描 popBackStack 补 saveState，修复 MQTT 页切走后内容清空

**时间**：2026-12-12 14:32:17 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −2 行

#### 46.1 提交更改描述

本次提交修复底部 Tab 导航的一个状态丢失缺陷：从网关详情页点底部「设备扫描」Tab 时走的是 `popBackStack(Dest.GATEWAY.route)` 直接弹回，而 `popBackStack` 默认不保存被弹出栈顶的状态，导致 MQTT 页（及其他 Tab）的 entry 被直接销毁——MQTT 连接断开、已收消息与订阅列表清空；且在保存-恢复状态混乱时底部 Tab 切换也会失效。修复方式是给 `AppScaffold` 中两处弹回调用（抽屉项与底部 Tab 各一处）补上 `saveState = true`，弹回时先保存当前 Tab 的状态，与既有 `navigate` 路径的 `saveState`/`restoreState` 保持一致。修复后 Tab 状态与 ViewModel 均得以保留，实测往返切换后 MQTT 连接、消息、订阅完整。仅修改 `AppNavHost.kt` 中 `AppScaffold` 一个函数，无新增或删除函数。

#### 46.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/navigation/AppNavHost.kt` | 2 | 2 |

#### 46.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:70` |

#### 46.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 46.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AppScaffold`（修改） | App 主框架 Composable，装配抽屉、顶栏、底部 NavigationBar 与 NavHost；本次给两处「弹回设备扫描页」的 `popBackStack(Dest.GATEWAY.route)`（抽屉项与底部 Tab 各一处）补上 `saveState = true`，弹回时保存当前 Tab 的 entry 状态，避免 MQTT 页等被直接销毁导致连接断开、消息/订阅清空及 Tab 切换失效 | 无参；读取 `navController` 的导航状态（当前 back stack entry、当前目标 route） | 无返回；渲染 ModalNavigationDrawer（含 GatewayDrawer）、TopAppBar、底部各 Tab 与 NavHost 内全部页面；点击 Tab/抽屉项触发导航（弹回扫描页或带 saveState/restoreState 的 navigate） | — |

<a id="commit-047"></a>

### 47. `670cdf7` fix: PLC 劫持备份改为仅首次执行，避免覆盖云端备份

**时间**：2026-12-12 14:44:08 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −1 行

#### 47.1 提交更改描述

PLC 网关的 MQTT 劫持功能（把网关的 MQTT 连接重定向到 App 内嵌 broker）此前每次执行都会用 `cp` 覆盖 `/customer/jinyun/mqtt.info.bak`：在已劫持状态下再次点击劫持，备份文件就会被已改写的 `mqtt.info` 覆盖，云端原始配置随之丢失、无法再恢复。本次提交把备份命令改为仅当 `.bak` 不存在时才执行（`[ -f … ] || cp …`），保证云端备份只在首次劫持时生成一次；后续步骤（`sed` 改写 host、结束 `plcp_run` 进程、登记劫持状态）不变。仅修改 `GatewayDetailViewModel.plcHijackNow` 一个函数，无新增或删除函数。

#### 47.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 2 | 1 |

#### 47.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `plcHijackNow` | `ui/gateway/GatewayDetailViewModel.kt:1268` |

#### 47.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 47.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `plcHijackNow`（修改） | 把 PLC 网关的 MQTT 连接重定向到 App 内嵌 broker：确认本地 broker 已运行（未运行则启动并拉起前台服务），取手机局域网 IP，拼接 shell 命令在网关上备份 `mqtt.info`（仅备份不存在时）、改写其 host 字段、结束 `plcp_run` 进程使其重连，并登记劫持状态供恢复 | 无参；读取成员变量 `ip`/`type`（当前网关）、`ServerRegistry.broker` 运行状态、手机本机 IPv4 地址 | 返回结果文案 `String`（成功提示或失败原因）；副作用：经 `gwExec` 在网关执行 shell 命令，`MqttHijackRegistry.mark` 登记劫持并绑定恢复回调，写配对日志 | — |

<a id="commit-048"></a>

### 48. `bbd89a2` feat: 底部 Tab 改为「命令下发」，网页版控制命令转本地 MQTT

**时间**：2026-12-12 14:52:29 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+435 / −2 行

#### 48.1 提交更改描述

本次提交把底部 Tab「MQTT 服务端」改为「命令下发」，将网页版的设备控制命令转成本地 MQTT 下发：原 `BrokerScreen` 不再挂载到该 Tab（提交说明称隐藏原 MQTT 服务端页面功能），改为新页面 `CommandScreen`。页面为两级 chips 选择——网关 chips 为已连接且已知 clientId 的网关（型号缺失时按 PLC/zigbee 类型回退默认值），命令 chips 覆盖网页版全部命令：查询网关设备列表、设备重命名、查询子设备版本、OTA 升级、场景添加、场景删除、删除双控、配网；topic 与 payload 按所选命令自动生成（协议对齐网页版：sequence=毫秒时间戳+000、vendor、controlType、data[0] 结构），无需手填；目标可选网关/子设备（重命名、版本查询、OTA 需子设备 MAC+model）。顶部保留本地 MQTT 服务端启停按钮与劫持状态摘要（本地下发的依赖），下发走本地 broker（127.0.0.1:1883）至网关 `command/down`，网关上报在页面底部展示。新增文件 `CommandScreen.kt`（新增 3 个函数），`AppNavHost.kt` 仅修改 `AppScaffold` 一个函数换挂载页并把 `Dest.BROKER` 标签改为「命令下发」。

#### 48.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `ui/command/CommandScreen.kt` | 433 | 0 |
| 修改 | `ui/navigation/AppNavHost.kt` | 2 | 2 |

#### 48.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `CommandScreen` | `ui/command/CommandScreen.kt:62` |
| 新增 | `genCommand` | `ui/command/CommandScreen.kt:114` |
| 新增 | `send` | `ui/command/CommandScreen.kt:205` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:70` |

#### 48.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增私有数据类 `CommandDef`：字段 `name`（UI 显示名）、`key`（内部标识）、`needsTarget`（需选择网关/子设备目标，默认 false）、`needsSubDevice`（需子设备参数，默认 false）。
- 新增顶层常量 `COMMANDS`：8 条命令定义——查询网关设备列表（child_list）、设备重命名（rename，需目标）、查询子设备版本（query.ota_version，需目标+子设备）、OTA 升级（ota，需目标+子设备）、场景添加（scene.add）、场景删除（scene.remove）、删除双控（double.remove）、PLC 配网（pairing）。
- 新增页内数据类 `GwOption`（`CommandScreen` 函数体内局部声明）：字段 `ip`/`label`/`mac`/`model`/`prefix`/`vendor`，承载可选网关的 topic 拼接信息。
- `CommandScreen.kt` 为全新文件：package 声明、全套 Compose 相关 import、命令定义区注释与 `@OptIn(ExperimentalMaterial3Api::class)` 注解。
- `AppNavHost.kt` 中枚举 `Dest` 的 `BROKER` 项标签由「MQTT 服务端」改为「命令下发」（路由与图标不变，非函数行改动）。

#### 48.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（新增） | 命令下发页 Composable：顶部卡片展示本地 MQTT 服务端状态与启停按钮、已劫持网关摘要（无劫持时提示需先在网关详情页或路由器劫持重定向）；中部「选择网关」chips（由已连接会话过滤出已知 clientId 者）与「选择命令」chips（`COMMANDS` 八条），按所选命令渲染目标（网关/子设备）、子设备 MAC/model、重命名、设备类型、固件地址/版本、场景参数、组网时长等输入，「生成命令」「下发」按钮分别调用页内 `genCommand`/`send`，下方展示生成的 Topic/Payload 与底部最近 5 条网关上报 | 无参；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`models`（构造 `GwOption` 网关选项）、`MqttHijackRegistry.hijacked` 劫持状态、`ServerRegistry.broker` 本地 broker 状态、页内自建 `MqttClientWrapper` 的连接状态与收到消息；各参数输入来自页内 `rememberSaveable` 状态 | 无返回；渲染本地服务端卡片（状态、启停、劫持摘要）、网关/命令/目标/设备类型/条件等 chips、各参数输入框、生成与下发按钮、Topic/Payload 预览、状态提示与「网关上报」列表；按钮点击触发 `genCommand`/`send`，启停按钮直接操作 `broker.start(1883)`/`broker.stop()` 并拉起前台服务 | — |
| `genCommand`（新增） | 按所选网关与命令生成下发内容：先确定目标（网关自身取其 mac/model，或子设备需手填 MAC+model，缺失则提示并中止），再按命令 key 分支组装 data——child_list 仅带 code；rename 校验名称/房间至少一项；query.ota_version 用 devType；ota 校验固件地址非空（https 转 http）且 rexense 网关附 version；scene.add 校验场景 ID/名称并解析 launch/action JSON（格式错则提示）；scene.remove/double.remove 以 identify 携带 ID；pairing 按 zhiju/rexense 前缀选 start_plc_join/start_zigbee_join——最后拼 rexense 协议 message（controlType 按命令、sequence=毫秒时间戳+000、vendor、version 2.0）与 topic「prefix/model(点换下划线)/mac/command/down」 | 无参（页内闭包）；读取所选网关 `gw`（`GwOption` 的 mac/model/prefix/vendor）、所选命令 `cmd`（`CommandDef` 的 key）、目标开关 `targetSub` 及各参数输入状态（subMac/subModel/renameName/renameRoom/devType/fwUrl/fwVersion/sceneId/sceneName/sceneCond/sceneEntries/removeId/joinSeconds） | 无返回（Unit）；副作用：把生成的 topic/payload 写入页面状态供预览与下发，校验不通过或缺少网关/参数时更新 `status` 提示文案并中止 | — |
| `send`（新增） | 下发已生成的命令：若本地 broker 未运行则尝试在 1883 端口启动（失败提示并中止）并拉起 `DebugServerService` 前台服务；经页内 `MqttClientWrapper` 连接本地 broker 127.0.0.1:1883（连接中每 200ms 轮询、最多等 8 秒），连接成功后以 QoS 1 调 `publishRaw` 把 topic/payload 发布到本地 broker（由被劫持网关消费 command/down），更新状态提示；topic/payload 为空则提示先生成命令 | 无参（页内闭包）；读取页内 `topic`/`payload` 状态、本地 broker 状态 `brokerState`、`wrapper` 的当前连接状态 | 无返回（Unit）；副作用：按需启动本地 broker 与前台服务、建立与本地 broker 的 MQTT 连接、经 `wrapper.publishRaw` 发布 QoS 1 消息、更新 `status`（已下发到 topic 或失败原因） | — |
| `AppScaffold`（修改） | App 主框架 Composable，装配抽屉、顶栏、底部 NavigationBar 与 NavHost；本次把 NavHost 中 `Dest.BROKER` 路由挂载的页面由 `BrokerScreen()` 换为新 `CommandScreen()`，配合 `Dest.BROKER` 标签改为「命令下发」，原 MQTT 服务端页面不再从底部 Tab 进入 | 无参；读取 `navController` 的导航状态（当前 back stack entry、目标 route） | 无返回；渲染 ModalNavigationDrawer（含 GatewayDrawer）、TopAppBar、底部各 Tab 与 NavHost 内页面；本次仅改 BROKER 目的地的页面映射，其余导航逻辑不变 | — |

<a id="commit-049"></a>

### 49. `2bdaf83` feat: MQTT 客户端页精简为连接+订阅；命令下发页增加云端通道

**时间**：2026-12-12 14:55:19 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+57 / −96 行

#### 49.1 提交更改描述

本次提交对「命令下发」和「MQTT 客户端」两个页面做了职责重划。命令下发页新增「下发通道」选择：本地 MQTT（App 内嵌 broker → 网关 `command/down`）、云端-正式、云端-测试；云端通道走网页版同款 HTTP API（`platform.ikingcity.com` / `platform-test.ikingcity.com` 的 `/api/v2/mqtt/cmd/send`，POST `{clientId, topic, message}`，clientId 取网关 MAC），因此配网等全部命令既可经本地 broker 下发，也可不经内嵌 broker 直接经云端下发。MQTT 客户端页则删除了原命令模板区（PLC 配网 / zigbee 配网模板、组网时长输入、「生成命令」按钮及其状态提示），连同支撑它的 `CommandPreset` 类型、`COMMAND_PRESETS` 列表和 `pairingPayload` 组网 payload 构造函数一并移除，页面精简为可连接 broker、连接、订阅（下拉含 `#`）与消息展示；命令生成能力由命令下发页承担。

#### 49.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 57 | 16 |
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 0 | 80 |

#### 49.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 删除 | `pairingPayload` | `ui/mqtt/MqttClientScreen.kt:438`（父提交行号） |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:62` |
| 修改 | `send` | `ui/command/CommandScreen.kt:206` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:39` |

#### 49.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 删除类型 `CommandPreset`（`MqttClientScreen.kt` 内的命令模板数据类：`name` 显示名 / `prefix` topic 前缀 / `code` 协议命令 / `defaultModel` 默认型号）。
- 删除属性 `COMMAND_PRESETS`（两个模板项：「PLC 配网」zhiju/`start_plc_join`、「zigbee 配网」rexense/`start_zigbee_join`）。
- `MqttClientScreen.kt` 文件级改动：随模板区删除文件级注释、顶层声明收尾行等 7 行。

#### 49.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `pairingPayload`（删除） | 构造 rexense 组网命令 payload JSON：填 `version` 2.0、`flowDirection`、`controlType` control.func、`vendor`、`timestamp` 与 `sequence`（=timestamp×1000），`data[0]` 含 model/parentDeviceId/deviceId/code 及 `value.join_second`（组网秒数字符串），供 MQTT 客户端页「生成命令」模板使用 | `model`（设备型号字符串）、`deviceId`（网关 deviceId）、`code`（协议命令如 `start_plc_join`）、`seconds`（组网时长，秒，整数） | 返回组网命令 payload 的 JSON 字符串 | — |
| `CommandScreen`（修改） | 命令下发页 Composable：新增 `channel` 状态（默认 `local`）并渲染「下发通道」FilterChip 组（本地 MQTT / 云端-正式 / 云端-测试）；下发按钮按通道显示「下发」或「云端下发」，且云端通道不要求本地 MQTT 已连接才可点击 | 无参；读取 `GatewaySessionRegistry` 的 sessions/clientIds/models（构建网关下拉）、`MqttHijackRegistry.hijacked`、内嵌 broker 运行状态与 `MqttClientWrapper` 状态 | 无返回；渲染命令下发页 UI（网关下拉、命令表单、通道选择、下发按钮、状态文本），通道选择写入 `channel` | — |
| `send`（修改） | 按所选通道执行下发：本地通道按需启动内嵌 broker（1883）与前台服务、连接 `127.0.0.1:1883`（8 秒内轮询等待）后以 QoS1 `publishRaw` 发布；云端通道向 `platform[.test].ikingcity.com/api/v2/mqtt/cmd/send` 发 HTTPS POST（JSON `{clientId=网关MAC, topic, message}`，连接超时 10 秒），回显 HTTP 状态码与响应前 200 字符 | 无参；读取 `topic`/`payload`（`genCommand` 生成的命令内容）、`channel`（下发通道）、`gw`（当前选中网关，取其 MAC 作 clientId）、broker 运行状态 | 无返回（Unit）；副作用：经 `MqttClientWrapper.publishRaw` 本地发布或发起 HTTPS POST，更新 `status` 状态文本（「已本地下发到 …」/「云端下发结果：…」/失败原因） | — |
| `MqttClientScreen`（修改） | MQTT 客户端页 Composable：删除命令模板区（模板 FilterChip 行、组网时长输入、「生成命令」按钮及 `cmdStatus` 提示），不再构造组网 payload，仅保留可连接 broker 卡片、连接表单、订阅（下拉含 `#`）与消息展示 | 无参（`vm` 由 `viewModel(factory = MqttClientViewModel.Factory())` 注入）；读取 `MqttClientViewModel` 的 state/messages/subscriptions/history/topics、`GatewaySessionRegistry` 的 clientIds/models、`MqttBrokerRegistry.brokers` | 无返回；渲染 MQTT 客户端页 UI（连接状态栏、可连接 broker 列表、订阅与发布输入、消息列表），删除模板后不再有生成命令入口 | — |

<a id="commit-050"></a>

### 50. `991951a` fix: 命令下发通道智能默认 + 本地通道未劫持时明确拒绝

**时间**：2026-12-12 15:01:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+12 / −1 行

#### 50.1 提交更改描述

本次提交修复命令下发页的通道选择问题：网关未劫持到 App（仍连云端 broker）时，本地 MQTT 通道的消息根本到不了网关，但此前页面仍会显示「已本地下发」，造成误导。现在 `send` 在选择本地通道时先检查 `MqttHijackRegistry` 中是否存在当前网关 IP 的劫持记录，没有就直接提示「该网关未劫持到 App（当前连云端），本地通道无法送达；请改用云端-正式/测试通道」并拒绝下发。同时 `CommandScreen` 的默认通道改为按劫持状态智能选择：注册表里没有任何已劫持网关时默认「云端-正式」，否则默认「本地」。提交正文记录云端通道已实测打通（API 返回 200，PLC 日志确认收到 child_list 命令）。仅修改 `CommandScreen.kt` 一个文件的两个函数，无新增/删除函数，对用户的可见效果是通道默认值更合理、本地通道误用会被明确拦截。

#### 50.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 12 | 1 |

#### 50.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:62` |
| 修改 | `send` | `ui/command/CommandScreen.kt:211` |

#### 50.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 50.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页 Composable：`channel` 默认值由固定 `local` 改为按 `MqttHijackRegistry.hijacked` 智能选择——注册表为空（无网关劫持）时默认「云端-正式」，否则默认「本地」；其余网关下拉、命令表单与通道选择 UI 不变 | 无参；读取 `GatewaySessionRegistry` 的 sessions/clientIds/models、`MqttHijackRegistry.hijacked` 列表（判定默认通道）、内嵌 broker 状态、`MqttClientWrapper` 状态 | 无返回；渲染命令下发页 UI（网关下拉、命令表单、下发通道选择、状态文本），初始通道状态按劫持情况确定 | — |
| `send`（修改） | 执行下发前增加本地通道守卫：选本地通道时若 `MqttHijackRegistry.hijacked` 中没有当前网关 IP 的劫持记录，提示改用云端通道并直接返回；通过校验后本地通道照旧启动内嵌 broker、连接并 QoS1 发布，云端通道照旧向 `platform[.test].ikingcity.com/api/v2/mqtt/cmd/send` POST `{clientId, topic, message}` | 无参；读取 `topic`/`payload`（已生成命令）、`channel`（下发通道）、`gw`（当前网关，取 IP 判劫持、取 MAC 作 clientId）、broker 运行状态、`MqttHijackRegistry.hijacked` | 无返回（Unit）；副作用：拦截时仅更新 `status` 提示；放行后经 `MqttClientWrapper.publishRaw` 本地发布或发 HTTPS POST，并更新 `status` 结果文本 | — |

<a id="commit-051"></a>

### 51. `f210f05` feat: 删除 MQTT 服务端依赖，命令下发改经 MQTT 客户端直连网关 broker 或云端

**时间**：2026-12-12 15:07:22 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+16 / −78 行

#### 51.1 提交更改描述

本次提交把命令下发对 App 内嵌 MQTT 服务端（broker）的依赖彻底移除：命令下发页删除了「本地 MQTT 服务端」启停卡片及劫持网关状态展示，`send` 不再启动内嵌 broker，本地通道改为用 MQTT 客户端直连网关 broker（`ip:1883`）发布，并移除了上一提交按劫持状态拦本地通道的守卫。依据实测结论（zigbee `KCPlugIn` 只订阅云端 `command/down`、PLC `plcp_run` 不消费本地 mosquitto），该直连通道重新标注为「直连网关(实验)」，仅供抓包/实验；云端-正式通道设为默认并标注「(推荐)」，云端下发逻辑不变（`clientId` 取值由 `g?.mac ?: ""` 收紧为 `g.mac`，且缺网关信息时直接提示并返回）。网关详情页配网 Tab 中的本地 broker 组网卡片（`MqttPairingCard`）一并移除，提示文字改为「配网等 MQTT 命令已移至命令下发页」。对用户的可见效果：命令下发页更简洁，云端为默认且实际可达路径，直连通道仅作实验用途。

#### 51.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 15 | 74 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 1 | 4 |

#### 51.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:62` |
| 修改 | `send` | `ui/command/CommandScreen.kt:204` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:1022` |

#### 51.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 51.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页 Composable：删除内嵌 broker 启停卡片与劫持网关列表展示、删除 broker 状态订阅，默认通道固定为 `formal`（云端-正式）；通道标签改为「直连网关(实验) / 云端-正式(推荐) / 云端-测试」，页面说明文字同步更新 | 无参；读取 `GatewaySessionRegistry` 的 sessions/clientIds/models（构建网关下拉）、`MqttHijackRegistry.hijacked`（不再用于 UI）、`MqttClientWrapper` 状态 | 无返回；渲染命令下发页 UI（网关下拉、命令表单、通道选择、下发按钮、状态文本），不再渲染本地 MQTT 服务端启停卡片 | — |
| `send`（修改） | 按通道下发命令：本地（直连）通道不再启动 App 内嵌 broker，改为经 MQTT 客户端直连网关 broker `g.ip:1883`（8 秒内轮询等待连接），成功后 QoS1 `publishRaw` 发布并提示该通道仅供抓包/实验；云端通道不变，向 `platform[.test].ikingcity.com/api/v2/mqtt/cmd/send` POST `{clientId, topic, message}`；缺网关信息时提示并返回 | 无参；读取 `topic`/`payload`（已生成命令）、`channel`（下发通道）、`gw`（当前网关，取 IP 直连、取 MAC 作 clientId） | 无返回（Unit）；副作用：发起与网关 broker 的 MQTT 连接并发布，或发 HTTPS POST；更新 `status` 状态文本（连接中/连接失败/发布成功提醒/云端结果） | — |
| `PairingTab`（修改） | 网关详情页配网 Tab Composable：删除「MQTT 组网（本地 broker 下发 + 上报监听）」的 `MqttPairingCard` 卡片，zigbee 类型下的提示文字改为「配网等 MQTT 命令已移至『命令下发』页（本地直连网关 broker 或云端下发）」；组网方式选择、组网时长输入、8080 HTTP 配网与日志区保留 | `vm`（`GatewayDetailViewModel`，提供 `type` 网关类型、`pairingMethod`/`pairingSeconds`/`pairingLogs` 状态流） | 无返回；渲染配网 Tab UI（组网方式 FilterChip、时长输入、HTTP 配网按钮、提示文字、配网日志），不再渲染本地 broker 组网卡片 | — |

<a id="commit-052"></a>

### 52. `a49cf6a` fix: child_list 命令补 data[0].value 字段

**时间**：2026-12-12 15:09:30 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −0 行

#### 52.1 提交更改描述

本次提交修复 `child_list`（查询子设备列表）命令被网关拒绝的问题。从网关日志捕获的厂商可用命令实测格式为 `data:[{model, parentDeviceId, deviceId, code:"child_list", value:{}}]`，而 App 此前生成的 `child_list` 报文 `data[0]` 缺少 `value` 字段，网关固件因此报参数错误。修复方式是在命令下发页 `genCommand` 的 `child_list` 分支中补上 `data["value"] = JSONObject()`（空对象，与厂商测试包实测一致），使生成的 payload 与厂商格式对齐；其余命令分支与报文其余字段（`controlType`/`flowDirection`/`sequence`/`timestamp`/`vendor`/`version`）不变。对用户的可见效果：生成的 `child_list` 命令下发后网关可正常接受并返回子设备列表。变更共 2 行，因 `genCommand` 是 `CommandScreen` Composable 内的局部函数，因此外层 `CommandScreen` 与局部函数 `genCommand` 均记为修改函数。

#### 52.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 2 | 0 |

#### 52.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:62` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:113` |

#### 52.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 52.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页 Composable：本次实际改动在其内部局部函数 `genCommand` 的 `child_list` 分支——为 `data` 补充 `value` 空对象字段，使生成的 `child_list` 报文符合网关固件要求；页面其余 UI 与状态不变 | 无参；读取 `GatewaySessionRegistry` 的 sessions/clientIds/models、`MqttHijackRegistry.hijacked`、内嵌 `MqttClientWrapper` 状态及各表单状态 | 无返回；渲染命令下发页 UI（网关下拉、命令表单、通道选择、状态文本），生成的命令经 `genCommand` 写入 `topic`/`payload` | — |
| `genCommand`（修改） | 按所选命令构造下发报文：`child_list` 分支在 `data.clear()` 后除 `code` 外补充 `data["value"] = JSONObject()`（空对象），修复因缺 `value` 导致网关报参数错误；其余分支（rename/ota/scene/pairing 等）不变，最后统一拼 `controlType`/`data`/`sequence`/`timestamp`/`vendor`/`version` 生成 JSON，并组装 `前缀/型号_下划线/MAC/command/down` topic | 无参（局部函数闭包）；读取 `gw`（当前网关的 mac/model/prefix/vendor）、`cmd`（所选命令）、`targetSub` 及子设备 MAC/model、组网时长等各输入框状态 | 无返回（Unit）；副作用：更新 `topic`/`payload` 状态供「下发」使用，`status` 提示「命令已生成」；校验失败时写 `status` 错误提示 | — |

<a id="commit-053"></a>

### 53. `67476c8` fix: child_list 按用户确认模板生成（deviceId/model/parentDeviceId 留空，无 value）

**时间**：2026-12-12 15:18:28 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+4 / −3 行

#### 53.1 提交更改描述

本次提交是对上一提交（052 补 `child_list` 的 `value` 字段）的再修正：按用户确认的模板重新定义 `child_list` 命令报文格式。`genCommand` 的 `child_list` 分支不再 `data.clear()` 后只放 `code` 并补 `value` 空对象，而是改为显式将 `deviceId`/`model`/`parentDeviceId` 三个字段置为空字符串（留空即查询全部子设备）并保留 `code = "child_list"`，同时移除上一提交加的 `value` 字段（确认模板中不含 `value`）。其余命令分支与报文的 `controlType`/`sequence`/`timestamp` 等字段不变。可见效果：`child_list` 生成的 `data[0]` 为 `{deviceId:"", model:"", parentDeviceId:"", code:"child_list"}`，与用户确认的厂商模板一致。与 052 相同，`genCommand` 是 `CommandScreen` Composable 内的局部函数，同一处改动被计入这两个函数。

#### 53.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 4 | 3 |

#### 53.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:62` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:113` |

#### 53.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 53.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页 Composable：实际改动在其内部局部函数 `genCommand` 的 `child_list` 分支——按用户确认模板把 `deviceId`/`model`/`parentDeviceId` 显式置空并去掉 `value` 字段；页面其余 UI 与状态不变 | 无参；读取 `GatewaySessionRegistry` 的 sessions/clientIds/models、`MqttHijackRegistry.hijacked`、内嵌 `MqttClientWrapper` 状态及各表单状态 | 无返回；渲染命令下发页 UI（网关下拉、命令表单、通道选择、状态文本），生成的命令经 `genCommand` 写入 `topic`/`payload` | — |
| `genCommand`（修改） | 按所选命令构造下发报文：`child_list` 分支改按用户确认模板生成——`deviceId`/`model`/`parentDeviceId` 留空字符串（查询全部子设备）、`code = "child_list"`、不再携带 `value`；其余分支（rename/ota/scene/pairing 等）不变，最后统一拼 `controlType`/`data`/`sequence`/`timestamp`/`vendor`/`version` 生成 JSON 并组装 `command/down` topic | 无参（局部函数闭包）；读取 `gw`（当前网关的 mac/model/prefix/vendor）、`cmd`（所选命令）、`targetSub` 及子设备 MAC/model、固件地址/版本、场景参数等输入框状态 | 无返回（Unit）；副作用：更新 `topic`/`payload` 状态供「下发」使用，`status` 提示「命令已生成」；校验失败时写 `status` 错误提示 | — |

<a id="commit-054"></a>

### 54. `5186a6c` feat: 命令下发页按网页版重构为四下拉选择

**时间**：2026-12-12 15:35:15 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+275 / −130 行

#### 54.1 提交更改描述

命令下发页按网页版交互重构：原「已连接网关 FilterChip + 网关/子设备目标切换 + 命令 FilterChip 列表」改为四个下拉选择——命令、环境（正式/测试）、网关类型（PLC 一代/二代、Zigbee rg4100/rg002、蓝牙、WiFi）与随网关类型联动的子设备类型（PLC 开关系列、Zigbee 拉斐开关/温控器/空调/灯驱/卷帘、WiFi/蓝牙设备，均含网关自身与自定义项）。选择网关类型后按型号自动从已连接网关带出 MAC（可手改），子设备 model 按所选类型自动填充、自定义类型可手输；child_list 仍按确认模板字段留空，下发通道保留云端（正式/测试，网页版同款 HTTP API）与直连网关 broker（实验性，改为按 MAC 反查已连接网关 IP 再连）。`COMMANDS` 重排并把「PLC 配网」改名为「配网」，`CommandDef` 去掉目标标记字段；另在 `DeviceConnector.connect` 的 ssh 分支查到 MAC 后登记 zigbee 网关型号 `zhiju.gateway.rg002`。对使用者而言，无需先连接网关也能按类型构造下发报文，界面与网页版一致。

#### 54.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 1 | 0 |
| 修改 | `ui/command/CommandScreen.kt` | 274 | 130 |

#### 54.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `devicesFor` | `ui/command/CommandScreen.kt:108` |
| 新增 | `SelectField` | `ui/command/CommandScreen.kt:134` |
| 新增 | `sessionsIpForMac` | `ui/command/CommandScreen.kt:569` |
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:98` |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:170` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:226` |
| 修改 | `send` | `ui/command/CommandScreen.kt:324` |

#### 54.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增类型 `GatewayTypeOpt`（网关类型选项：label/protocol/model/vendor）与 `DeviceTypeOpt`（子设备类型选项：label/model/isGateway/type）；删除函数内嵌数据类 `GwOption`（旧「已连接网关」下拉项）。
- 新增属性：网关类型清单 `GATEWAY_TYPES`（6 种）、子设备下拉公共项 `GATEWAY_SELF`/`DEVICE_CUSTOM`，以及按协议的子设备清单 `PLC_DEVICES`/`ZIGBEE_DEVICES`/`WIFI_DEVICES`/`BT_DEVICES`。
- `CommandDef` 精简为仅 `name`/`key` 两字段（删除 `needsTarget`/`needsSubDevice`）；`COMMANDS` 调整顺序并将「PLC 配网」改为「配网」。
- 文件级改动：新增 import `androidx.compose.runtime.LaunchedEffect`，移除 `Alignment`、`GwType` 的 import；顶部按「网关类型/子设备类型/命令/通用只读下拉」重排分区注释。

#### 54.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `devicesFor`（新增） | 按网关协议返回子设备类型下拉的选项清单：plc 给 PLC 开关系列、zigbee 给拉斐开关/温控器/空调/灯驱/卷帘、wifi 与 bluetooth 给各自设备清单，其余（未选或未知协议）只返回网关自身与自定义两项 | 参数 `protocol`（String，网关协议，取所选网关类型的 protocol 字段，值如 plc/zigbee/wifi/bluetooth） | 返回 `List<DeviceTypeOpt>`（子设备类型选项，首项网关自身、末项自定义） | — |
| `SelectField`（新增） | 通用只读下拉组件：用 `ExposedDropdownMenuBox` 包一个 readOnly 的 `OutlinedTextField`，展开后逐项列出 options，点选某项回调其下标并收起菜单 | 参数 `label`（下拉标题）、`selected`（当前选中显示文本）、`options`（选项文本列表）、`onSelect`（选中回调，参数为选项下标 Int）、`modifier`（布局修饰符，默认 Modifier） | 无返回；渲染带下拉菜单的只读输入框，点选项时触发 `onSelect(i)` | — |
| `sessionsIpForMac`（新增） | 直连下发用的 MAC→IP 反查：从 `GatewaySessionRegistry` 取已连接会话列表，找第一个 clientId（即网关 MAC）与给定 MAC 一致的会话，返回其 IP | 参数 `mac`（String，网关 MAC，来自网关 MAC 输入框）；读取 `GatewaySessionRegistry.sessions` 与 `clientIds`（各网关连接时登记的 clientId） | 返回 `String?`：匹配会话的 IP（用于连网关 broker），无匹配为 null | — |
| `connect`（修改） | 建立网关连接并登记标识：PLC 走 telnet 登录后抓 `mqtt.info` 解析 clientId/MAC，其余走 ssh 登录后用 ifconfig 查 MAC；本次在 ssh 分支查到 MAC 后新增调用 `GatewaySessionRegistry.setModel(ip, "zhiju.gateway.rg002")`，把 zigbee 网关型号一并登记供命令页自动匹配 | 参数 `ip`（String，网关 IP）、`type`（GwType，决定走 telnet 还是 ssh 及默认密码：PLC 为 1234321、其他为 admin）；读取 `SettingsRepository` 中该 IP 的已存凭据，无则用默认 | 无返回；副作用：发起 telnet/ssh 连接并自动登录、保存凭据，经 `GatewaySessionRegistry` 登记 clientId、MAC，并新增登记型号 `zhiju.gateway.rg002` | — |
| `CommandScreen`（修改） | 命令下发页主 Composable 重构：状态由 gwOptions/targetSub/subModel 等改为 cmdIdx/envIdx/gwIdx/devIdx 与 gwMac/subModelCustom/customType，UI 改为命令、环境、网关类型、子设备类型四个 `SelectField` 下拉；网关类型选中后按型号从 `clientIds`/`models` 自动匹配 MAC（`LaunchedEffect` 写入 gwMac，可改），各命令参数输入框与下发通道卡片按新状态渲染，直连下发按钮文案改为「直连下发」 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`（自动匹配 MAC）、`MqttClientWrapper` 的连接状态与消息流，以及本页各 `rememberSaveable` 输入状态 | 无返回；渲染四个下拉、网关/子设备 MAC 与命令参数输入框、下发通道 FilterChip 行、生成/下发按钮、topic 与 payload 预览、状态文本和最近 5 条网关上报 | — |
| `genCommand`（修改） | 按所选命令与参数构造下发报文：目标改为按下拉状态推导——网关自身时 deviceId=网关 MAC、model=所选网关型号，子设备时用子设备 MAC 与类型自带 model（自定义用手输）；`data` 改用 `linkedMapOf` 保持字段顺序，OTA 的 version 字段仅 zigbee 协议携带，配网按协议选 `start_plc_join`/`start_zigbee_join`，topic 改为按网关类型的 `vendor/model_去点/MAC/command/down` | 无参（闭包）；读取下拉与输入框状态：`cmd`/`gwType`/`gwMac`/`subMac`/`devType`/`subModelCustom`/`zigbeeProto` 及重命名、OTA、场景、删除、配网各参数 | 无返回；副作用：生成 `topic` 与 `payload`（`controlType`+`data` 数组的 JSON 报文，vendor 取所选网关类型）并更新 status 提示；校验失败时只写 status 并 return | — |
| `send`（修改） | 把已生成的 topic/payload 按通道发出：直连通道不再用所选网关对象的 IP，而是按输入的网关 MAC 经 `sessionsIpForMac` 反查已连接网关 IP（查不到提示先在扫描页连接），再连其 broker `ip:1883` 并以 QoS 1 `publishRaw` 发布；云端通道的环境改由 `envIdx`（环境下拉）决定正式/测试 URL，`clientId` 改填输入的网关 MAC | 无参（闭包）；读取 `topic`/`payload`（genCommand 生成）、`channel`（下发通道）、`envIdx`（环境：0 正式、其他测试）、`gwType`/`gwMac`，以及 `MqttClientWrapper` 连接状态 | 无返回；副作用：直连时连接网关 broker 并发布命令；云端时 POST `{clientId, topic, message}` 到 `platform(.test).ikingcity.com/api/v2/mqtt/cmd/send`，连接与发送进度、HTTP 结果均写入 status | — |

<a id="commit-055"></a>

### 55. `682324e` feat: 命令下发页去掉环境下拉；直连通道统一连 zigbee 中枢网关 broker

**时间**：2026-12-12 15:35:52 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+10 / −24 行

#### 55.1 提交更改描述

本次提交撤掉上一提交刚加入的「环境」下拉：云端下发的环境改由下发通道本身决定——选「云端-测试」通道即调用测试环境 API，其余通道（云端-正式、直连）一律走正式环境 API，页面的选择项回到命令、网关类型、子设备类型三个下拉加参数输入。同时直连通道不再按输入的网关 MAC 反查该网关自身的 IP，而是统一连接 zigbee 中枢网关的 broker（视其为局域网 MQTT 中心，从已连接会话取第一个 ZIGBEE 类型网关的 IP，取不到则回退默认 `192.168.31.201`），命令依靠 topic 路由到各网关/子设备。为此删除了按 MAC 反查 IP 的顶层函数 `sessionsIpForMac`，并补回 `GwType` 的 import。对使用者而言，直连下发不再要求「先连接目标网关」，只要局域网内有已连接的 zigbee 中枢网关即可发送。

#### 55.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 10 | 24 |

#### 55.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 删除 | `sessionsIpForMac` | `ui/command/CommandScreen.kt:569`（父提交行号） |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:171` |
| 修改 | `send` | `ui/command/CommandScreen.kt:324` |

#### 55.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 文件级改动：新增 import `com.atlantz.debugassist.net.scan.GwType`（直连通道筛选 ZIGBEE 类型会话用）；删除顶层注释「已知 MAC → IP（直连通道用）」及 `sessionsIpForMac` 函数（函数变更见下表删除行）。

#### 55.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `sessionsIpForMac`（删除） | 旧逻辑：在已连接网关会话列表中按 MAC 反查 IP——取 `GatewaySessionRegistry` 的会话列表，返回第一个 clientId（即网关 MAC）与给定 MAC 一致的会话的 IP，供直连通道连接该网关 broker；本提交直连改为统一连 zigbee 中枢网关 broker，该函数不再被调用而删除（按父提交旧代码概括） | 参数 `mac`（String，网关 MAC，来自网关 MAC 输入框）；读取 `GatewaySessionRegistry.sessions` 与 `clientIds` | 返回 `String?`：匹配会话的 IP，无匹配为 null | — |
| `CommandScreen`（修改） | 命令下发页主 Composable：删除 `envIdx` 状态和「环境」`SelectField`，页面由四个下拉减为命令、网关类型、子设备类型三个下拉；其余逻辑不变——网关类型选中后按型号自动带出 MAC、子设备类型随协议联动、各命令参数输入与下发通道卡片照旧渲染 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`（自动匹配 MAC）、`MqttClientWrapper` 连接状态与消息流及各 `rememberSaveable` 输入状态 | 无返回；渲染命令/网关类型/子设备类型下拉、网关与子设备 MAC 及命令参数输入框、下发通道 FilterChip 行、生成/下发按钮、topic 与 payload 预览、状态文本和最近上报（环境下拉不再渲染） | — |
| `send`（修改） | 按通道发送已生成命令：直连通道改为统一连 zigbee 中枢网关 broker——从注册表会话取第一个 `GwType.ZIGBEE` 网关的 IP（无则用默认 `192.168.31.201`）连其 1883 端口并以 QoS 1 发布，不再调用 `sessionsIpForMac`、也不再因目标网关未连接而拦截；云端通道环境改由通道决定：`channel == "test"` 用测试环境 API，其余（local/formal）用正式 API，不再读环境下拉 | 无参（嵌套于 `CommandScreen` 的闭包）；读取 `topic`/`payload`（genCommand 生成）、`channel`（下发通道）、`gwType`/`gwMac`、`GatewaySessionRegistry.sessions`（筛 ZIGBEE 网关 IP）、`MqttClientWrapper` 连接状态 | 无返回；副作用：直连时连接中枢网关 broker 并 `publishRaw` 发布命令；云端时 POST `{clientId, topic, message}` 到 `platform(.test).ikingcity.com/api/v2/mqtt/cmd/send`，连接进度、发布与 HTTP 结果写入 status | — |

<a id="commit-056"></a>

### 56. `1a974e7` feat: 命令下发页网关类型收敛为三种 + MAC 下拉选择

**时间**：2026-12-12 15:50:48 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+22 / −13 行

#### 56.1 提交更改描述

命令下发页的网关类型从 6 种收敛为 3 种：PLC 中枢网关（`zhiju.gateway.pp2`）、Zigbee 中枢网关（`zhiju.gateway.rg002`）、四寸屏本地版（`zhiju.switch.lr10`，protocol 标记为 `panel`）——后两者经 MQTT 接入 zigbee 中枢网关，直连通道统一发中枢网关 broker 由 topic 路由。网关 MAC 由手输文本框改为下拉选择，选项为已连接网关的「MAC（IP）」列表，无已知网关时提示先在扫描页连接；按网关类型自动匹配 MAC 的逻辑保留。另因四寸屏本地版面板经 MQTT 直连中枢网关、没有父设备，`genCommand` 在目标为网关自身或目标 model 为 `zhiju.switch.lr10` 时把 `parentDeviceId` 置空。对使用者而言，下发对象不再要求手工敲 MAC，选型后直接从下拉里挑已连接网关即可。

#### 56.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 22 | 13 |

#### 56.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:169` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:224` |

#### 56.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 属性 `GATEWAY_TYPES` 由 6 项收敛为 3 项：删除「PLC 网关（一代）pp1」「Zigbee 网关（rg4100）」「翼数蓝牙网关」「WiFi 直连设备」，原「二代 PLC 中枢/从网关」「二代 Zigbee 中枢网关」更名为「PLC 中枢网关」「Zigbee 中枢网关」，新增「四寸屏本地版」（protocol `panel`、model `zhiju.switch.lr10`、vendor `rexense`，注释说明其经 MQTT 接入 zigbee 中枢网关）。

#### 56.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页主 Composable：网关 MAC 输入由 `OutlinedTextField` 手输改为 `SelectField` 下拉——选项取 `clientIds` 生成「MAC（IP）」列表，点选后把对应 MAC 大写写入 `gwMac`，列表为空时显示「（无已知网关 MAC：先在扫描页连接网关）」提示；按网关类型自动匹配 MAC 的 `LaunchedEffect` 与其余下拉、参数输入不变 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`（MAC 下拉数据源与自动匹配）、`MqttClientWrapper` 连接状态与消息流及各输入状态 | 无返回；渲染命令/网关类型/子设备类型下拉、网关 MAC 下拉（无已知 MAC 时的错误提示）、子设备 MAC 与命令参数输入框、下发通道卡片、topic/payload 预览、状态文本和最近上报 | — |
| `genCommand`（修改） | 按所选命令与参数构造下发报文：目标 model 为 `zhiju.switch.lr10`（四寸屏本地版）时与网关自身目标同样把 `parentDeviceId` 置空（该面板经 MQTT 直连中枢网关、无父设备），其余子设备仍以网关 MAC 作父 ID；目标 MAC/model 推导、各命令分支、topic 与 JSON 报文组装逻辑不变 | 无参（嵌套于 `CommandScreen` 的闭包）；读取下拉与输入框状态：`cmd`/`gwType`/`gwMac`/`subMac`/`devType`/`subModelCustom`/`zigbeeProto` 及重命名、OTA、场景、删除、配网各参数 | 无返回；副作用：生成 `topic`（`vendor/model_去点/MAC/command/down`）与 `payload`（`controlType`+`data` 数组的 JSON 报文）并更新 status 提示；校验失败时只写 status 并 return | — |

<a id="commit-057"></a>

### 57. `350fa25` fix: 网关类型清单按下发通道分支——云端保持网页版全量，仅直连通道收敛为三种

**时间**：2026-12-12 15:54:07 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+52 / −21 行

#### 57.1 提交更改描述

此提交修正上一个提交的过度收敛：056 把网关类型清单全局砍成 3 种，导致云端通道（与网页版对齐、支持 6 种网关）也只剩 3 种。本次把清单按下发通道拆成两份——云端通道恢复网页版全量 6 项（pp1/pp2/rg4100/rg002/蓝牙/WiFi）并恢复网关 MAC 手动输入，直连通道才收敛为 PLC 中枢网关（pp2）、Zigbee 中枢网关（rg002）、四寸屏本地版（lr10）3 项并使用 MAC 下拉选择；切换下发通道时同步重置网关类型与子设备类型的选择。同时 `devicesFor` 补上 `panel` 协议分支返回四寸屏的子设备清单（仅网关自身与自定义），lr10 无父设备的 `parentDeviceId` 置空豁免按 model 判断、对两个通道通用。

#### 57.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 52 | 21 |

#### 57.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `devicesFor` | `ui/command/CommandScreen.kt:120` |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |

#### 57.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `CLOUD_GATEWAY_TYPES`（云端通道用，网页版完整网关清单 6 项）、`DIRECT_GATEWAY_TYPES`（MQTT 直连通道用，仅支持经 zigbee 中枢网关接入的三种）与 `PANEL_DEVICES`（`panel` 协议的子设备清单，仅含网关自身与自定义两项）；删除上一提交引入的单一清单属性 `GATEWAY_TYPES`。
- 文件级改动：新增两条顶层注释，分别说明「云端通道：网页版完整网关清单（保持不变）」与「MQTT 直连通道：仅支持经 zigbee 中枢网关接入的三种」。

#### 57.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `devicesFor`（修改） | 按网关协议返回子设备类型下拉的选项清单：在原 plc/zigbee/wifi/bluetooth 分支外新增 `panel` 分支返回 `PANEL_DEVICES`（四寸屏本地版仅网关自身与自定义两项），未知协议仍回落到网关自身+自定义 | 参数 `protocol`（String，网关协议，取所选网关类型的 protocol 字段，值如 plc/zigbee/wifi/bluetooth/panel） | 返回 `List<DeviceTypeOpt>`（子设备类型选项清单，供子设备类型下拉使用） | — |
| `CommandScreen`（修改） | 命令下发页主 Composable：网关类型清单改按下发通道切换——`channel == "local"` 用 `DIRECT_GATEWAY_TYPES`（3 种中枢/面板）、其余通道用 `CLOUD_GATEWAY_TYPES`（网页版全量 6 种），清单变化导致索引越界时把 `gwIdx` 重置为 0；网关 MAC 输入按通道分支渲染：直连通道用 MAC 下拉（列已连接网关「MAC（IP）」，空时提示先连接），云端通道恢复 `OutlinedTextField` 手输；下发通道 FilterChip 点击时除切换 `channel` 外还把 `gwIdx`/`devIdx` 归 0 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`（直连 MAC 下拉数据源与自动匹配）、`MqttClientWrapper` 连接状态与消息流、`channel` 及各输入状态 | 无返回；渲染命令/网关类型/子设备类型下拉（网关类型选项随通道变化）、按通道二选一的 MAC 下拉或手输框、子设备 MAC 与命令参数输入框、下发通道卡片、topic/payload 预览、状态文本和最近上报 | — |

<a id="commit-058"></a>

### 58. `1fa1148` fix: 配网/查询设备列表锁定为网关级命令

**时间**：2026-12-12 16:00:24 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+4 / −1 行

#### 58.1 提交更改描述

配网（`pairing`）与查询设备列表（`child_list`）是网关级命令、只针对网关自身，但此前页面仍允许在选中它们时选择子设备类型，进而要求填写子设备 MAC。本次提交在 `CommandScreen` 中加入 `gatewayOnlyCmd` 判定：命令为这两条之一时强制把子设备类型重置为「网关自身」（`devIdx = 0`），并且只有 `gwType != null && !gatewayOnlyCmd` 才渲染子设备类型下拉；目标锁定为网关自身后，子设备 MAC 输入框也随 `!devType.isGateway` 条件自然不再显示。属于 UI 约束修正，`genCommand` 的命令构造与下发逻辑不变。

#### 58.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 4 | 1 |

#### 58.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |

#### 58.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 58.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页主 Composable：新增 `gatewayOnlyCmd` 标记（命令 key 为 `pairing` 或 `child_list` 时为真），为真时强制 `devIdx = 0` 把目标锁定为网关自身，并把子设备类型下拉的显示条件收紧为 `gwType != null && !gatewayOnlyCmd`，子设备 MAC 输入框随目标为网关而隐藏；其余四下拉、MAC 匹配与下发通道逻辑不变 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`、`MqttClientWrapper` 连接状态与消息流、当前命令 `cmd` 及各输入状态 | 无返回；渲染命令/网关类型下拉（网关级命令时不渲染子设备类型下拉）、网关 MAC 输入（直连为下拉、云端为手输）、命令参数输入框、下发通道卡片、topic/payload 预览、状态文本和最近上报 | — |

<a id="commit-059"></a>

### 59. `94d6382` fix: 网关级命令仍显示 MAC 下拉（上一次改动误将其一并隐藏）

**时间**：2026-12-12 16:02:37 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+9 / −7 行

#### 59.1 提交更改描述

此提交修补上一提交的回归：058 把 `gatewayOnlyCmd` 条件加在了整个「子设备类型 + 网关 MAC 输入」外层代码块上，导致选中配网/查询设备列表这类网关级命令时，连同网关 MAC 下拉/输入框也一并被隐藏，命令反而无法构造。本次把结构拆开：外层恢复为 `if (gwType != null)`，内部仅子设备类型下拉用 `if (!gatewayOnlyCmd)` 控制，网关 MAC 输入（直连通道的 MAC 下拉或云端通道的手输框）与子设备 MAC 输入移出该条件、恢复常显；`devIdx = 0` 强制目标为网关自身的逻辑保持不变。对使用者而言，网关级命令现在只隐藏子设备类型选择，MAC 下拉照常可选。

#### 59.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 9 | 7 |

#### 59.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |

#### 59.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 59.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页主 Composable：修正 058 的条件位置——把「网关类型选中后」的外层块由 `gwType != null && !gatewayOnlyCmd` 改回 `gwType != null`，内部仅子设备类型 `SelectField` 用 `if (!gatewayOnlyCmd)` 决定是否渲染；网关 MAC 下拉/手输框与子设备 MAC 输入移出 gatewayOnlyCmd 条件，网关级命令（配网/查询设备列表）下仍正常显示；`gatewayOnlyCmd` 时强制 `devIdx = 0` 的锁定逻辑不变 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`（MAC 下拉数据源与自动匹配）、`MqttClientWrapper` 连接状态与消息流、当前命令 `cmd`、`channel` 及各输入状态 | 无返回；渲染命令/网关类型下拉、子设备类型下拉（网关级命令时隐藏）、网关 MAC 下拉或手输框（恢复常显）、子设备 MAC 输入（仅子设备目标时）、命令参数输入框、下发通道卡片、topic/payload 预览、状态文本和最近上报 | — |

<a id="commit-060"></a>

### 60. `7206e74` feat: 直连下发增加 Model 号字段（随网关类型自动填充只读）

**时间**：2026-12-12 16:05:13 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+10 / −1 行

#### 60.1 提交更改描述

直连下发通道增加一个 Model 号展示字段：在网关 MAC 下拉上方新增一个只读 `OutlinedTextField`，值为所选网关类型的 model（如 `zhiju.gateway.pp2`、`zhiju.gateway.rg002`、`zhiju.switch.lr10`），随网关类型下拉联动自动填充、不可编辑，让使用者在直连下发前能直观确认当前下发针对的网关型号。该字段仅在直连通道（`channel == "local"`）分支中渲染，云端通道界面与命令构造逻辑均不变，属于纯 UI 提示性增强。

#### 60.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 10 | 1 |

#### 60.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |

#### 60.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 60.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页主 Composable：在直连通道（`channel == "local"`）的 MAC 下拉上方新增只读 `OutlinedTextField`，显示所选网关类型的 `model`（`gwType?.model ?: ""`），label 为「Model 号（随网关类型自动填充）」，随网关类型下拉联动、不可编辑；其余下拉、MAC 匹配与命令构造逻辑不变 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`、`MqttClientWrapper` 连接状态与消息流、所选网关类型 `gwType`（只读 Model 字段的数据源）及各输入状态 | 无返回；渲染命令/网关类型/子设备类型下拉、直连通道的只读 Model 号字段与 MAC 下拉（云端通道为手输框）、子设备 MAC 与命令参数输入框、下发通道卡片、topic/payload 预览、状态文本和最近上报 | — |

<a id="commit-061"></a>

### 61. `a03c2c9` feat: MQTT 客户端页消息增加 MAC / Code 筛选

**时间**：2026-12-12 16:12:07 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+84 / −3 行

#### 61.1 提交更改描述

MQTT 客户端页的收到的消息列表增加两个筛选下拉：按 MAC 筛选取 topic 第三段（`prefix/model/MAC/...` 格式中的 MAC），按 Code 筛选取 payload JSON 中 `data[]` 数组各条目的 `code` 字段；两个下拉的选项都随收到的消息动态生成（去重），均为只读下拉，首项「全部」表示不过滤，两者可叠加（与条件组合）；消息区标题改为「消息（显示 当前数/总数）」，列表只渲染过滤后的最近 30 条。实现上新增了通用只读下拉组件 `FilterDropdown` 与 `macOf`/`codesOf` 两个辅助函数（均定义在 `MqttClientScreen` 内部），连接、订阅、发布等原有功能不变。对使用者而言，设备多、消息杂时可以快速按目标设备 MAC 或命令 code 聚焦关注的消息。

#### 61.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 84 | 3 |

#### 61.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `macOf` | `ui/mqtt/MqttClientScreen.kt:96` |
| 新增 | `codesOf` | `ui/mqtt/MqttClientScreen.kt:97` |
| 新增 | `FilterDropdown` | `ui/mqtt/MqttClientScreen.kt:376` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:39` |

#### 61.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 文件级改动：新增顶层注释「只读下拉（消息筛选用）：首项『全部』表示不过滤。」及 `@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)` 注解（`FilterDropdown` 使用 `ExposedDropdownMenuBox` 所需）。

#### 61.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `macOf`（新增） | 从消息 topic 中提取 MAC：按 `/` 切分取第三段（即 `prefix/model/MAC/xxx` 里的 MAC），用于生成 MAC 筛选选项与逐条消息匹配 | 参数 `t`（String，消息 topic，来自收到消息列表） | 返回 `String`：topic 第三段（MAC），不足三段或无则空串 | — |
| `codesOf`（新增） | 从消息 payload 中提取 code 集合：把 payload 解析为 JSON，遍历 `data` 数组各条目取非空的 `code` 字段；解析失败或无 `data` 时返回空列表，用于生成 Code 筛选选项与逐条消息匹配 | 参数 `p`（String，消息 payload，JSON 报文文本，来自收到消息列表） | 返回 `List<String>`：`data[]` 各条目的非空 `code` 值（保持出现顺序，解析失败为空列表） | — |
| `FilterDropdown`（新增） | 消息筛选用只读下拉组件：`ExposedDropdownMenuBox` 包 readOnly 的 `OutlinedTextField`，菜单首项固定为「全部」（回调空串表示不过滤），其后按 monospace 小字列出各选项，点选回调所选文本并收起 | 参数 `label`（下拉标题，如「按 MAC 筛选」「按 Code 筛选」）、`selected`（当前选中显示文本，空串显示「全部」）、`options`（选项文本列表，随消息动态生成）、`onSelect`（选中回调，参数为选项文本 String）、`modifier`（布局修饰符，默认 Modifier） | 无返回；渲染带「全部」项的只读下拉菜单，点选项时触发 `onSelect(opt)` | — |
| `MqttClientScreen`（修改） | MQTT 客户端页主 Composable：新增 `filterMac`/`filterCode` 筛选状态与 `macOf`/`codesOf` 辅助函数，按收到的消息动态生成 MAC、Code 去重选项及 `filteredMessages` 过滤结果（MAC 为空不过滤且 topic 第三段相等、Code 为空不过滤且 payload 的 code 列表包含所选值）；消息区改为两个 `FilterDropdown` 并排加「消息（显示 N/M）」标题，列表渲染 `filteredMessages` 最近 30 条倒序 | 参数 `vm`（`MqttClientViewModel`，默认经 `viewModel(factory = MqttClientViewModel.Factory())` 创建）；读取其 `state`/`messages`/`subscriptions`/`history`/`topics` 流及 `GatewaySessionRegistry` 的 `clientIds`/`models` | 无返回；渲染连接表单与状态、订阅/发布区、按 MAC 与按 Code 两个筛选下拉、消息计数标题（显示数/总数）、过滤后的消息列表（最近 30 条倒序）；筛选状态写入 `filterMac`/`filterCode` | — |

<a id="commit-062"></a>

### 62. `636d565` fix: child_list 生成带网关 model/deviceId（不再留空）

**时间**：2026-12-12 16:16:55 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+1 / −4 行

#### 62.1 提交更改描述

命令调试页此前生成 `child_list`（查询子设备列表）报文时，套用固定模板把 `data[0]` 里的 `deviceId`/`model`/`parentDeviceId` 三个字段全部清空，期望留空即查询全部子设备。本次提交改为不再清空：由于 `child_list` 属于网关级命令、目标已强制锁定网关自身，`data[0]` 直接保留初始化时填入的网关自身 deviceId/model/parentDeviceId，仅补上 `code=child_list` 字段，生成的报文因此携带网关的 model/deviceId。该改动位于 `CommandScreen` 内的局部函数 `genCommand` 的 `child_list` 分支；`genCommand` 是 `CommandScreen` 内的局部函数，外层 Composable 随之记为修改函数，实际逻辑变更只有这一处；对使用者的可见效果是命令调试页生成的子设备查询报文不再带空字段。

#### 62.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 1 | 4 |

#### 62.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:243` |

#### 62.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 62.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令调试页主 Composable：维护命令、网关类型、通道、目标设备下拉与各参数输入，按已连接网关自动匹配 MAC，经局部函数 `genCommand` 组装 MQTT 报文；本次其内嵌 `child_list` 分支不再清空 deviceId/model/parentDeviceId | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`（已连接网关 MAC 与型号）、`COMMANDS`/`GATEWAY_TYPES` 等常量 | 无返回；渲染命令选择、参数输入、topic/payload 预览与状态提示界面，维护供 `genCommand` 使用的各 `rememberSaveable` 状态 | — |
| `genCommand`（修改） | 组装控制报文：校验网关类型与 MAC，按目标（网关自身或子设备）确定 deviceId/model/parentDeviceId，按命令分支补 code/value 等字段并拼 JSON 与 topic；`child_list` 分支改为保留网关自身三字段仅补 code，不再清空 | 无参；读取界面状态 `gwType`、`gwMac`、`subMac`、`subModelCustom`、`devType`、`fwUrl`/`fwVersion`、场景与配网参数等 | 无返回；更新 `topic`/`payload`/`status` 状态，供界面预览并经 MQTT 发布；校验不通过时仅更新 `status` 提示 | — |

<a id="commit-063"></a>

### 63. `7c87663` feat: 详情页网关/子设备卡片增加固件升级入口（OTA 弹窗）

**时间**：2026-12-12 16:33:00 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+370 / −1 行

#### 63.1 提交更改描述

详情页此前只能查看网关与子设备信息，固件升级需要到命令调试页手工填参数。本次提交新增 `OtaUpgradeDialog` OTA 升级弹窗，并在 zigbee 网页版详情 Tab（`WebTab`）的网关信息卡、子设备卡片以及 PLC 信息 Tab（`PlcInfoTab`）的子设备卡片上加入「网关固件升级」/「升级」按钮入口：用 SAF 选择本地固件文件后自动复制到 App HTTP 服务根目录 `ota_firmware`（按需启动 8081 端口的 `FileServerHttpd`），固件地址自动填充为 `http://手机IP:8081/文件名`；版本号自动带出（zigbee 取心跳 `ota_version`、PLC 取网关信息版本号，均可手改），通道可选直连网关（连 zigbee 中枢网关 broker 1883 后发布）或云端（POST 云平台接口）。为此 `GatewaySessionRegistry` 新增 `versions` 版本注册表和 `setVersion` 方法，PLC 信息拉取与终端连接两处在取得版本后登记，供弹窗默认带出。按提交说明，开发过程中 `GatewayDetailViewModel.kt` 曾被误写坏，已从 git 恢复并重新应用 `setVersion` 的三处改动，最终净变更即为 `loadPlcGatewayInfo`、`connectTerminal` 中新增的登记调用。

#### 63.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 8 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 112 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 0 |
| 新增 | `ui/gateway/OtaUpgradeDialog.kt` | 247 | 0 |

#### 63.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `setVersion` | `net/gateway/GatewaySessionRegistry.kt:56` |
| 新增 | `ensure` | `ui/gateway/OtaUpgradeDialog.kt:43` |
| 新增 | `OtaUpgradeDialog` | `ui/gateway/OtaUpgradeDialog.kt:60` |
| 新增 | `send` | `ui/gateway/OtaUpgradeDialog.kt:117` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:374` |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:921` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:303` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:638` |

#### 63.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增私有数据类 `OtaTarget`（`GatewayDetailScreen.kt`）：OTA 弹窗入口参数载体，含目标/网关的 MAC、model、vendor、是否 zigbee 协议、默认版本号与设备类型 `type`。
- 新增私有单例 `OtaFileServerHolder`（`OtaUpgradeDialog.kt`）：OTA 固件专用 HTTP 服务持有者，含 `@Volatile` 属性 `server`（`FileServerHttpd` 实例）与 `started`（是否已启动），服务固定 8081 端口、根目录 `ota_firmware`。
- `GatewaySessionRegistry` 新增 `_versions`（`MutableStateFlow<Map<String, String>>`）与对外只读 `versions`（`StateFlow`）属性及注释，按网关 IP 记录已知固件版本。
- 非函数改动：新文件 `OtaUpgradeDialog.kt` 的 package/import 与文件级 KDoc 注释；`GatewayDetailScreen.kt` 顶层新增 `OtaTarget` 声明及其注释；`GatewaySessionRegistry.kt` 类内新增版本注释行。

#### 63.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setVersion`（新增） | 向版本注册表登记指定网关的固件版本：版本号非空时以 IP 为键写入 `_versions` 映射，供 OTA 弹窗默认带出版本号 | `ip`（网关 IP，作为映射键）、`version`（固件版本字符串；null 或空白则忽略不写入） | 无返回；更新 `_versions` StateFlow，订阅该流的界面即时刷新 | — |
| `ensure`（新增） | 确保 OTA 固件 HTTP 服务就绪：在 App 外部文件目录下创建 `ota_firmware` 子目录，首次调用时以 8081 端口启动 `FileServerHttpd` 并标记已启动，返回该目录供固件复制 | `ctx`（Context，用于定位 `getExternalFilesDir` 外部文件目录） | 返回固件根目录 `File`（`ota_firmware`）；副作用：首次调用启动 8081 端口 HTTP 文件服务并保存到 `server`/`started` | — |
| `OtaUpgradeDialog`（新增） | OTA 固件升级弹窗：SAF 选固件文件后复制到 HTTP 根目录并生成 `http://手机IP:8081/文件名` 地址，版本号/type 可编辑（仅 zigbee 显示版本输入），选直连或云端通道后由 `send` 下发 | `targetMac`/`targetModel`/`parentMac`（目标设备 MAC/model/父设备 MAC）、`gatewayMac`/`gatewayModel`/`vendor`（拼 topic 用）、`zigbeeProto`（是否 zigbee 协议）、`defaultVersion`/`defaultType`（默认版本号与 type）、`onDismiss`（关闭回调）；并读取注册表 `clientIds`/`sessions` | 无返回；渲染 AlertDialog（目标信息、选文件按钮、固件地址/版本/type 输入框、通道 FilterChip、状态文本、发送与关闭按钮）；选文件后复制固件、启动 8081 服务并更新 `fwUrl`/`status` | — |
| `send`（新增） | 下发 OTA 命令：组装 `controlType=ota` 报文（deviceId/model/parentDeviceId、value=固件地址、code=firmwareUrl、type，zigbee 附 version），直连通道连 zigbee 中枢网关 broker（1883，8 秒超时）后 `publishRaw` 发布，云端通道 POST 云平台接口转发 | 无参；读取弹窗状态 `fwUrl`/`fwVersion`/`devType`/`channel`、入参 targetMac/targetModel/parentMac/gatewayMac/gatewayModel/vendor/zigbeeProto、注册表 `sessions`（找 zigbee 中枢 IP，缺省 192.168.31.201） | 无返回；副作用：直连时经 `MqttClientWrapper.publishRaw` 向 `vendor/model/网关MAC/command/down` 发布 QoS 1 消息，云端时 POST `https://platform.ikingcity.com/api/v2/mqtt/cmd/send`；更新 `status` 提示连接与下发结果 | — |
| `WebTab`（修改） | 展示 zigbee 网关网页版概览（基本信息、设备列表）；本次读取注册表 `versions`，在网关信息卡新增「网关固件升级」按钮、子设备行新增「升级」按钮，点击构造 `OtaTarget` 弹出 OTA 弹窗 | `vm`（`GatewayDetailViewModel`，取 `ip` 与 overview 数据）；读取注册表 `clientIds`/`versions` | 无返回；渲染概览卡片、子设备列表、升级按钮；`otaTarget` 非空时渲染 `OtaUpgradeDialog`，关闭时清空该状态 | — |
| `PlcInfoTab`（修改） | 展示 PLC 网关信息、MQTT 连接信息与子设备卡片，进入时自动 telnet 连接并拉取信息；本次给每个子设备卡片加「升级」按钮，点击构造 `OtaTarget`（vendor=zhiju、type=plc）弹出 OTA 弹窗 | `vm`（`GatewayDetailViewModel`，取 `ip`、plcInfo/plcDevices 数据）；读取注册表 `clientIds`/`versions` | 无返回；渲染网关信息卡、MQTT 连接信息卡、子设备卡片及「升级」按钮；`otaTarget` 非空时渲染 `OtaUpgradeDialog` | — |
| `loadPlcGatewayInfo`（修改） | 经 telnet 一次性下发组合命令，把网关版本/MQTT/product/wifi/网卡信息与子设备库快照经 TFTP 推回手机解析展示；本次在缓存恢复与拉取成功两处新增 `GatewaySessionRegistry.setVersion` 登记版本号 | `force`（是否强制重新拉取，默认 false；false 且已有数据或命中全局缓存时直接复用） | 无返回；更新 `_plcInfo`/`_plcWifi`/`_plcDevices`/loading/error 状态，写全局缓存并向注册表登记 clientId/model/version | `lme_devices.db`（网关侧 `/customer/jinyun/data`，经 telnet `cp` 为 `/tmp/gw_snap.db` 后 TFTP 拉取快照，交 `enrichPlcDevicesFromDb` 解析子设备） |
| `connectTerminal`（修改） | 建立网关终端连接：UDP 心跳发现取端口并登记 clientId/model，PLC 走 telnet 登录（已登录不重复发账号密码），其余走 SSH；本次发现成功后新增 `GatewaySessionRegistry.setVersion(ip, it.otaVersion)` 登记心跳中的 OTA 版本 | 无参；读取成员 `ip`/`type`、UDP 发现结果 `otaVersion`/`deviceId`/`model`、`settings.deviceCred` 凭据 | 无返回；副作用：建立 SSH/Telnet 连接、登录 PLC 并保存凭据，更新 `_gwInfo` 及注册表 clientId/model/version | — |

<a id="commit-064"></a>

### 64. `3b6ac3d` fix: OTA 命令 topic 改为 {prefix}/{model}/{deviceId}/ota/ack（不走 command/down）

**时间**：2026-12-12 16:38:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+4 / −2 行

#### 64.1 提交更改描述

上一提交（063）新增的 OTA 升级功能最初沿用 `…/command/down` 主题下发 OTA 命令，本次提交按实测把 OTA 命令的 MQTT 主题改为 `{vendor}/{model(点换下划线)}/{deviceId}/ota/ack`（网关订阅列表确认的主题），不再走 `command/down`。改动同步落到两处下发入口：命令调试页 `genCommand` 生成 topic 时按命令分支区分（`cmd.key == "ota"` 用 `ota/ack`，其余命令仍用 `command/down`），OTA 升级弹窗 `send` 的 topic 直接固定为 `ota/ack` 结尾；payload 报文结构不变。`CommandScreen` 与 `OtaUpgradeDialog` 因内嵌局部函数被改动而一并记为修改函数。对使用者的可见效果是：命令调试页与详情页弹窗生成的 OTA 命令预览和实际下发 topic 均变为 `ota/ack` 结尾。

#### 64.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 3 | 1 |
| 修改 | `ui/gateway/OtaUpgradeDialog.kt` | 1 | 1 |

#### 64.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:243` |
| 修改 | `OtaUpgradeDialog` | `ui/gateway/OtaUpgradeDialog.kt:60` |
| 修改 | `send` | `ui/gateway/OtaUpgradeDialog.kt:117` |

#### 64.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 64.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令调试页主 Composable：维护命令、网关类型、通道、目标设备下拉与参数输入并组装 MQTT 报文；本次其内嵌 `genCommand` 的 topic 拼接改为 OTA 走 `ota/ack` | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`、`COMMANDS`/`GATEWAY_TYPES` 等常量 | 无返回；渲染命令选择、参数输入、topic/payload 预览与状态提示界面，维护 `genCommand` 所用的各状态 | — |
| `genCommand`（修改） | 组装控制报文：按命令分支补字段并拼 JSON 与 topic；本次 topic 拼接改为 OTA 命令用后缀 `ota/ack`、其余命令仍用 `command/down`（`topicSuffix` 三元分支） | 无参；读取界面状态 `gwType`、`gwMac`、`subMac`、`devType`、`fwUrl`/`fwVersion`、场景与配网参数等 | 无返回；更新 `topic`/`payload`/`status` 状态，供界面预览并经 MQTT 发布；校验不通过时仅更新 `status` 提示 | — |
| `OtaUpgradeDialog`（修改） | OTA 固件升级弹窗：SAF 选固件复制到 8081 HTTP 服务生成下载地址，版本/type 可编辑，选通道后由 `send` 下发；本次其内嵌 `send` 的 topic 固定为 `ota/ack` 结尾 | `targetMac`/`targetModel`/`parentMac`、`gatewayMac`/`gatewayModel`/`vendor`、`zigbeeProto`、`defaultVersion`/`defaultType`、`onDismiss`；读取注册表 `clientIds`/`sessions` | 无返回；渲染 AlertDialog（目标信息、选文件按钮、地址/版本/type 输入、通道选择、状态提示、发送与关闭按钮）；选文件后复制固件并更新 `fwUrl`/`status` | — |
| `send`（修改） | 下发 OTA 命令：组装 `controlType=ota` 报文后，直连通道连 zigbee 中枢网关 broker 发布，云端通道 POST 云平台接口；本次 topic 由 `…/command/down` 改为 `…/ota/ack`，payload 不变 | 无参；读取弹窗状态 `fwUrl`/`fwVersion`/`devType`/`channel`、入参 targetMac/gatewayMac/gatewayModel/vendor/zigbeeProto、注册表 `sessions`（zigbee 中枢 IP，缺省 192.168.31.201） | 无返回；副作用：直连时经 `MqttClientWrapper.publishRaw` 向 `vendor/model/网关MAC/ota/ack` 发布 QoS 1 消息，云端时 POST `https://platform.ikingcity.com/api/v2/mqtt/cmd/send`；更新 `status` 提示 | — |

<a id="commit-065"></a>

### 65. `a2313a7` revert: OTA 仍走 command/down（与前一条修正相反，以实测为准）

**时间**：2026-12-12 16:39:19 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+2 / −4 行

#### 65.1 提交更改描述

本提交是对上一提交（064）的回退：064 曾把 OTA 命令的 MQTT 主题从 `…/command/down` 改为 `…/ota/ack`，实测后确认网关实际仍在 `command/down` 主题上接收命令，因此本次把两处下发入口的 topic 全部改回 `{vendor}/{model(点换下划线)}/{deviceId}/command/down`。具体撤销了命令调试页 `genCommand` 里按命令分支选择 `ota/ack`/`command/down` 后缀的三元逻辑（恢复为统一拼 `command/down`），以及 OTA 升级弹窗 `send` 中固定的 `ota/ack` 结尾；payload 结构依旧不变。`CommandScreen` 与 `OtaUpgradeDialog` 因内嵌局部函数被改动而一并记为修改函数。对使用者的可见效果是：OTA 命令的预览与实际下发主题恢复为 `command/down` 结尾，与 063 版本行为一致。

#### 65.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 1 | 3 |
| 修改 | `ui/gateway/OtaUpgradeDialog.kt` | 1 | 1 |

#### 65.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:243` |
| 修改 | `OtaUpgradeDialog` | `ui/gateway/OtaUpgradeDialog.kt:60` |
| 修改 | `send` | `ui/gateway/OtaUpgradeDialog.kt:117` |

#### 65.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 65.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令调试页主 Composable：维护命令、网关类型、通道、目标设备下拉与参数输入并组装 MQTT 报文；本次其内嵌 `genCommand` 的 topic 拼接回退为统一 `command/down` | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`、`COMMANDS`/`GATEWAY_TYPES` 等常量 | 无返回；渲染命令选择、参数输入、topic/payload 预览与状态提示界面，维护 `genCommand` 所用的各状态 | — |
| `genCommand`（修改） | 组装控制报文：按命令分支补字段并拼 JSON 与 topic；本次撤销 OTA 走 `ota/ack` 的分支判断，恢复为所有命令统一拼 `…/command/down` | 无参；读取界面状态 `gwType`、`gwMac`、`subMac`、`devType`、`fwUrl`/`fwVersion`、场景与配网参数等 | 无返回；更新 `topic`/`payload`/`status` 状态，供界面预览并经 MQTT 发布；校验不通过时仅更新 `status` 提示 | — |
| `OtaUpgradeDialog`（修改） | OTA 固件升级弹窗：SAF 选固件复制到 8081 HTTP 服务生成下载地址，版本/type 可编辑，选通道后由 `send` 下发；本次其内嵌 `send` 的 topic 回退为 `command/down` 结尾 | `targetMac`/`targetModel`/`parentMac`、`gatewayMac`/`gatewayModel`/`vendor`、`zigbeeProto`、`defaultVersion`/`defaultType`、`onDismiss`；读取注册表 `clientIds`/`sessions` | 无返回；渲染 AlertDialog（目标信息、选文件按钮、地址/版本/type 输入、通道选择、状态提示、发送与关闭按钮）；选文件后复制固件并更新 `fwUrl`/`status` | — |
| `send`（修改） | 下发 OTA 命令：组装 `controlType=ota` 报文后，直连通道连 zigbee 中枢网关 broker 发布，云端通道 POST 云平台接口；本次 topic 由 `…/ota/ack` 回退为 `…/command/down`，payload 不变 | 无参；读取弹窗状态 `fwUrl`/`fwVersion`/`devType`/`channel`、入参 targetMac/gatewayMac/gatewayModel/vendor/zigbeeProto、注册表 `sessions`（zigbee 中枢 IP，缺省 192.168.31.201） | 无返回；副作用：直连时经 `MqttClientWrapper.publishRaw` 向 `vendor/model/网关MAC/command/down` 发布 QoS 1 消息，云端时 POST `https://platform.ikingcity.com/api/v2/mqtt/cmd/send`；更新 `status` 提示 | — |

<a id="commit-066"></a>

### 66. `be5199c` fix: 直连通道 MAC 下拉按网关类型过滤，保证 topic model 与 MAC 匹配

**时间**：2026-12-12 16:43:00 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+19 / −5 行

#### 66.1 提交更改描述

命令调试页直连通道的 MAC 下拉此前直接列出所有已连接网关会话的 MAC，不区分网关类型，用户可能选中与当前所选网关类型不匹配的 MAC，导致生成 topic 中的 model 段与实际设备不符（topic 形如 `vendor/model/MAC/…`，model 来自所选网关类型、MAC 来自下拉）。本次提交让 MAC 下拉按所选网关类型的协议过滤：PLC 类型只列出会话类型为 `GwType.PLC` 的 MAC，zigbee 类型只列 `GwType.ZIGBEE` 的，四寸屏（panel）则列出无已知会话类型或 `GwType.GENERIC` 的设备；从下拉选中项回填 MAC 的逻辑同步改为从过滤后的选项文本中截取。下拉为空时的提示也改为「无匹配的网关 MAC：确认网关类型选对、且已在扫描页连接该网关」。本提交仅修改 `CommandScreen` 一个函数。

#### 66.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 19 | 5 |

#### 66.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |

#### 66.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 66.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令调试页主 Composable：维护命令、网关类型、通道、目标设备下拉与参数输入并组装 MQTT 报文；本次 MAC 下拉按所选网关类型协议过滤（PLC 只列 PLC 会话、zigbee 只列 zigbee 会话、panel 列无类型或 GENERIC 会话），保证 topic model 与 MAC 匹配 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`/`sessions`（本次新增订阅会话列表）、`COMMANDS`/`GATEWAY_TYPES` 等常量 | 无返回；渲染命令选择、参数输入、MAC 下拉（按类型过滤）、topic/payload 预览与状态提示界面；下拉空时提示确认网关类型与连接 | — |

<a id="commit-067"></a>

### 67. `54e8341` fix: 直连通道对 zigbee 中枢网关自身命令强制提示走云端

**时间**：2026-12-12 16:47:26 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+7 / −2 行

#### 67.1 提交更改描述

命令调试页的直连通道此前对所有网关类型都统一连接 zigbee 中枢网关 broker（局域网 MQTT 中心）并按 topic 路由下发命令，但实测发现 zigbee 中枢网关自身的命令固件只从云端会话接收 `command/down`（`KCPlugIn` 只订阅云端主题），把命令发到它本地 broker 不会被消费执行。本次提交在发送函数 `send` 的直连分支开头加拦截：所选网关类型协议为 `zigbee` 时直接把状态提示置为「zigbee 中枢网关自身的命令只从云端接收，请切换『云端-正式/测试』通道下发」并返回，不再连接本地 broker；PLC 与四寸屏因本身经 MQTT 接在 zigbee 中枢网关上，发中枢 broker 按 topic 路由仍然有效，直连下发逻辑保持不变。该改动位于 `CommandScreen` 内的局部函数 `send`，外层 Composable `CommandScreen` 随之一并记为修改函数。对使用者的可见效果是：直连通道下对 zigbee 中枢网关自身下发命令会被阻止并明确提示改走云端通道。

#### 67.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 7 | 2 |

#### 67.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `send` | `ui/command/CommandScreen.kt:340` |

#### 67.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 67.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令调试页主 Composable：维护命令、网关类型、通道、目标设备下拉与参数输入并组装 MQTT 报文；本次其内嵌 `send` 的直连分支增加对 zigbee 中枢网关自身命令的云端强制提示 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`/`sessions`、`COMMANDS`/`GATEWAY_TYPES` 等常量 | 无返回；渲染命令选择、参数输入、topic/payload 预览与状态提示界面，维护 `send` 所用的各状态 | — |
| `send`（修改） | 下发已生成的命令：直连通道连 zigbee 中枢网关 broker（1883，8 秒超时）后 `publishRaw`，云端通道按正式/测试环境 POST 云平台接口；本次直连分支开头新增拦截——所选网关类型协议为 `zigbee` 时仅提示改走云端并返回，不再发布本地 broker | 无参；读取界面状态 `topic`/`payload`/`channel`、`gwType`（协议判断）、`gwMac`、注册表 `sessions`（zigbee 中枢 IP，缺省 192.168.31.201） | 无返回；副作用：直连时经 `MqttClientWrapper.publishRaw` 发布 QoS 1 消息，云端时 POST `https://platform.ikingcity.com` 或 `platform-test.ikingcity.com` 的 `/api/v2/mqtt/cmd/send`；拦截时仅更新 `status` 提示 | — |

<a id="commit-068"></a>

### 68. `534bc34` fix: zigbee 中枢网关直连 topic/payload model 用 R101Gateway

**时间**：2026-12-12 16:50:54 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+7 / −3 行

#### 68.1 提交更改描述

网关 MQTT handler 的日志确认 zigbee 中枢网关在 MQTT 层订阅/接收的 topic 为 `rexense/R101Gateway/{deviceId}/command/down`，即 model 应为 `R101Gateway`，而 UDP 心跳里的展示名 `zhiju.gateway.rg002` 并非 MQTT 层 model。此前直连 zigbee 网关时用心跳展示名拼 topic 和 payload，导致网关收不到下发命令。本次提交在三个地方同步修正：`DeviceConnector.connect` 在 SSH 连接后查询 MAC 时直接登记 model 为 `R101Gateway`；`GatewayDetailViewModel.connectTerminal` 在收到心跳信息时把 `zhiju.gateway.rg002` 映射为 `R101Gateway` 再登记；命令页的直连网关类型表 `DIRECT_GATEWAY_TYPES` 中 zigbee 项的 model 字段也改为 `R101Gateway`。对使用者的可见效果是直连 zigbee 中枢网关下发命令时 topic/payload 使用正确的 model，命令能被网关正常接收。

#### 68.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 1 | 1 |
| 修改 | `ui/command/CommandScreen.kt` | 2 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 4 | 1 |

#### 68.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:106` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:638` |

#### 68.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 修改属性 `DIRECT_GATEWAY_TYPES`（`ui/command/CommandScreen.kt`）：zigbee 中枢网关项的 model 由 `zhiju.gateway.rg002` 改为 `R101Gateway`，并加注释说明 MQTT 层 model 与心跳展示名的区别。

#### 68.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `connect`（修改） | 按网关类型建立连接：PLC 走 Telnet 并发送账号密码登录、顺手抓取 `mqtt.info` 中的 clientId/MAC，其余类型走 SSH 并用 `ifconfig` 主动查 MAC；本次仅改其中一行，把 zigbee 网关登记的 model 由心跳展示名 `zhiju.gateway.rg002` 改为 MQTT 层 model `R101Gateway` | `ip`（网关 IP 地址）、`type`（网关类型 `GwType`）；读取 `SettingsRepository` 中的设备凭据，未配置时按类型取默认密码（PLC 为 `1234321`，其余为 `admin`） | 无返回（Unit）；副作用：发起 Telnet/SSH 连接并登录、保存凭据、经 `GatewaySessionRegistry` 登记 clientId/MAC/model（本次修正为 `R101Gateway`） | — |
| `connectTerminal`（修改） | 详情页建立终端连接：先经 UDP 心跳发现服务取网关信息并登记 clientId/model/版本，再按类型走 Telnet（已登录则不重复发账号密码）或 SSH 连接；本次把登记 model 的逻辑改为当心跳 model 为 `zhiju.gateway.rg002` 时映射为 MQTT 层 model `R101Gateway` | 无参；读取成员变量 `ip`/`type`/`mqttPort`/`httpPort`、`discovery` 心跳发现结果（含 `deviceId`/`model`/`otaVersion`）、`SettingsRepository` 设备凭据 | 无返回（Unit）；副作用：启动心跳发现、更新 `_gwInfo` 状态、经 `GatewaySessionRegistry` 登记 clientId/model（rg002 映射为 `R101Gateway`）/版本、发起 Telnet/SSH 连接并保存凭据 | — |

<a id="commit-069"></a>

### 69. `9c8f560` Revert "fix: zigbee 中枢网关直连 topic/payload model 用 R101Gateway"

**时间**：2026-12-12 16:52:06 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+3 / −7 行

#### 69.1 提交更改描述

本提交是对上一提交 `534bc34`（zigbee 中枢网关直连 topic/payload model 改用 `R101Gateway`）的完整回滚，正文注明 "This reverts commit 534bc34"。三处改动全部还原：`DeviceConnector.connect` 在 SSH 查到 MAC 后登记的 model 改回心跳展示名 `zhiju.gateway.rg002`；`GatewayDetailViewModel.connectTerminal` 取消 rg002 到 `R101Gateway` 的映射，恢复为直接登记心跳上报的 `it.model`；命令页 `DIRECT_GATEWAY_TYPES` 中 zigbee 项的 model 也改回 `zhiju.gateway.rg002`（同时删去上一提交加的注释）。对使用者的可见效果是直连 zigbee 中枢网关的 topic/payload model 暂时回退为 `zhiju.gateway.rg002`（后续提交 070 又以另一种方式重新引入了 `R101Gateway` 映射）。

#### 69.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 1 | 1 |
| 修改 | `ui/command/CommandScreen.kt` | 1 | 2 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 1 | 4 |

#### 69.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:106` |
| 修改 | `connectTerminal` | `ui/gateway/GatewayDetailViewModel.kt:638` |

#### 69.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 修改属性 `DIRECT_GATEWAY_TYPES`（`ui/command/CommandScreen.kt`）：zigbee 中枢网关项的 model 由 `R101Gateway` 还原为 `zhiju.gateway.rg002`，删除上一提交添加的注释。

#### 69.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `connect`（修改） | 按网关类型建立连接：PLC 走 Telnet 并发送账号密码登录、顺手抓取 `mqtt.info` 中的 clientId/MAC，其余类型走 SSH 并用 `ifconfig` 主动查 MAC；本次仅改其中一行，把 zigbee 网关登记的 model 还原为心跳展示名 `zhiju.gateway.rg002`（回滚上一提交的 `R101Gateway`） | `ip`（网关 IP 地址）、`type`（网关类型 `GwType`）；读取 `SettingsRepository` 中的设备凭据，未配置时按类型取默认密码（PLC 为 `1234321`，其余为 `admin`） | 无返回（Unit）；副作用：发起 Telnet/SSH 连接并登录、保存凭据、经 `GatewaySessionRegistry` 登记 clientId/MAC/model（本次回滚为 `zhiju.gateway.rg002`） | — |
| `connectTerminal`（修改） | 详情页建立终端连接：先经 UDP 心跳发现服务取网关信息并登记 clientId/model/版本，再按类型走 Telnet（已登录则不重复发账号密码）或 SSH 连接；本次删除心跳 model 为 `zhiju.gateway.rg002` 时映射为 `R101Gateway` 的逻辑，恢复为直接登记心跳上报的 model | 无参；读取成员变量 `ip`/`type`/`mqttPort`/`httpPort`、`discovery` 心跳发现结果（含 `deviceId`/`model`/`otaVersion`）、`SettingsRepository` 设备凭据 | 无返回（Unit）；副作用：启动心跳发现、更新 `_gwInfo` 状态、经 `GatewaySessionRegistry` 直接登记心跳上报的 model/版本、发起 Telnet/SSH 连接并保存凭据 | — |

<a id="commit-070"></a>

### 70. `da83929` fix: 详情页升级弹窗 zigbee gatewayModel 改用 MQTT 层 model（rg002）

**时间**：2026-12-12 16:56:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+5 / −3 行

#### 70.1 提交更改描述

详情页 WebTab 的升级弹窗此前用 MQTT 概要里的 `o.productKey` 充当升级目标的 `targetModel`/`gatewayModel`，但 `productKey` 是平台产品键（该 zigbee 网关为 `R101Gateway`），不能直接用于 topic/data 拼接。本次提交改为使用 `GatewaySessionRegistry` 注册表登记的 MQTT 层 model（经心跳登记为 `zhiju.gateway.rg002`），取不到时兜底 `zhiju.gateway.rg002`：网关本体「检查升级」按钮先算出 `mqttModel` 再填入 `OtaTarget` 的 `targetModel` 与 `gatewayModel`；子设备卡片的「升级」按钮的 `gatewayModel` 也同样改用注册表值。可见效果是 zigbee 网关详情页发起 OTA 升级时弹窗使用的 model 与 MQTT 层一致，升级指令能正确下发。注意本提交在 `WebTab` 中引用了 `models[vm.ip]` 但遗漏了对应的 `registry.models` 状态收集，需由下一提交 071 补上才能编译通过。

#### 70.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 5 | 3 |

#### 70.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:374` |

#### 70.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 70.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | 详情页 Web 概览 Tab：拉取网关 MQTT 概要并渲染网关信息卡（型号/MAC/固件版本/设备总数）与子设备卡片列表，提供刷新、网关本体检查升级和子设备升级/删除入口；本次把升级弹窗 `OtaTarget` 的 model 来源由 `o.productKey`（平台产品键 `R101Gateway`）改为注册表登记的 MQTT 层 model `models[vm.ip]`（兜底 `zhiju.gateway.rg002`） | 参数 `vm`（`GatewayDetailViewModel`，提供 `ip`、`overview`、`overviewError`、`overviewLoading`、`deviceMeta`）；读取 `GatewaySessionRegistry` 的 `clientIds`/`versions`/`models` 状态 | 无返回；渲染 Web 概览界面与 `OtaUpgradeDialog` 升级弹窗（点击升级按钮时构造 `OtaTarget` 触发弹窗），点击刷新时调用 `vm.fetchOverview()` | — |

<a id="commit-071"></a>

### 71. `551e5ad` fix: 补 WebTab models 收集（上一提交遗漏导致编译失败）

**时间**：2026-12-12 16:57:01 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+1 / −0 行

#### 71.1 提交更改描述

本提交是对上一提交 `da83929` 的编译修补：上一提交在 `WebTab` 中引用了 `models[vm.ip]`（用于升级弹窗的 MQTT 层 model），但遗漏了订阅 `GatewaySessionRegistry.models` 状态的收集语句，导致无法编译。本次仅在 `WebTab` 开头补上一行 `val models by registry.models.collectAsState()`，与相邻的 `clientIds`/`versions` 收集保持一致；功能逻辑无其他变化。补上后，升级弹窗使用的 model 能随注册表登记值（心跳经 `setModel` 登记的 `zhiju.gateway.rg002`）实时刷新。

#### 71.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 1 | 0 |

#### 71.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:374` |

#### 71.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 71.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | 详情页 Web 概览 Tab：拉取网关 MQTT 概要并渲染网关信息卡与子设备卡片列表，提供刷新与 OTA 升级入口；本次仅在函数开头补上 `val models by registry.models.collectAsState()`，修复上一提交引用 `models` 却未收集状态导致的编译失败，逻辑不变 | 参数 `vm`（`GatewayDetailViewModel`，提供 `ip`、`overview`、`overviewError`、`overviewLoading`、`deviceMeta`）；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`/`versions` 状态流 | 无返回；渲染 Web 概览界面与 `OtaUpgradeDialog` 升级弹窗，点击刷新时调用 `vm.fetchOverview()`；补收集后 `models` 变化会触发重组 | — |

<a id="commit-072"></a>

### 72. `5417310` fix: 文件下载改固定长度响应（Content-Length），兼容嵌入式 curl

**时间**：2026-12-12 16:59:35 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −1 行

#### 72.1 提交更改描述

App 内置文件服务（NanoHTTPD）此前用 `newChunkedResponse` 以 chunked 分块编码返回下载文件，网关侧 OTA 下载固件时嵌入式 curl 报错误 8（GnuTLS：无法解析 chunked 响应），导致下载失败。本次提交把 `serveFile` 改为 `newFixedLengthResponse`，响应携带 `Content-Length`（取文件长度 `f.length()`），使不支持 chunked 编码的嵌入式设备 curl 能正常下载。读取文件失败时仍回退返回 500 的纯文本错误响应。可见效果是网关经 App 文件服务下载文件（如 OTA 固件）不再因传输编码问题报错。

#### 72.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/http/FileServerHttpd.kt` | 2 | 1 |

#### 72.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `serveFile` | `net/http/FileServerHttpd.kt:81` |

#### 72.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 72.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `serveFile`（修改） | 把请求的文件以 HTTP 200 响应返回给下载方：按扩展名猜测 MIME 类型后构造响应；本次把 chunked 分块响应 `newChunkedResponse` 改为固定长度响应 `newFixedLengthResponse`（携带 `Content-Length` 为文件长度），兼容不支持 chunked 编码的嵌入式 curl，读取异常时返回 500 纯文本错误 | 无参（作为 NanoHTTPD 路由的内部辅助，读取传入的 `f`——`File`，待下载的文件对象） | 返回 NanoHTTPD `Response`：成功时 200、正文为文件输入流、长度为 `f.length()`；文件读取异常时返回 500 错误文本 `Read error`；副作用：向 HTTP 客户端（网关 curl 等）输出文件内容 | — |

<a id="commit-073"></a>

### 73. `6ebd17a` feat: 文件服务 HTTP 自动恢复（记住上次开关状态，App 重启后自动拉起）

**时间**：2026-12-12 17:06:33 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+24 / −0 行

#### 73.1 提交更改描述

调试期间经 App 内置终端执行 `install -r` 等操作会杀掉 App 进程，重启后 8080 端口的 HTTP 文件服务需要手动重新启动，打断网关拉取固件等流程。本次提交为文件服务增加 HTTP 自动恢复：`SettingsRepository` 新增 `HTTP_ENABLED` 偏好键（DataStore `booleanPreferencesKey("http_enabled")`）及读写方法；`startHttp`/`stopHttp` 在启停服务的同时把开关状态持久化；新增 `autoRestoreHttp` 在文件页进入时若上次为开启状态则按保存的根目录与端口（缺省 8080）自动拉起服务；`FilesScreen` 通过 `LaunchedEffect(Unit)` 首次进入页面即触发自动恢复（延迟 300ms 等初始化完成）。可见效果是 App 进程被杀重启后，若文件服务上次处于开启状态会自动重新监听，无需再手动点启动。

#### 73.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `data/SettingsRepository.kt` | 4 | 0 |
| 修改 | `ui/files/FilesScreen.kt` | 3 | 0 |
| 修改 | `ui/files/FilesViewModel.kt` | 17 | 0 |

#### 73.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `httpEnabled` | `data/SettingsRepository.kt:163` |
| 新增 | `setHttpEnabled` | `data/SettingsRepository.kt:170` |
| 新增 | `autoRestoreHttp` | `ui/files/FilesViewModel.kt:114` |
| 修改 | `FilesScreen` | `ui/files/FilesScreen.kt:30` |
| 修改 | `startHttp` | `ui/files/FilesViewModel.kt:78` |
| 修改 | `stopHttp` | `ui/files/FilesViewModel.kt:105` |

#### 73.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `HTTP_ENABLED`（`data/SettingsRepository.kt`）：`booleanPreferencesKey("http_enabled")`，持久化 HTTP 文件服务的开关状态。
- `SettingsRepository` 新增 import `androidx.datastore.preferences.core.booleanPreferencesKey`，`FilesViewModel` 新增 import `kotlinx.coroutines.flow.firstOrNull`。
- `FilesViewModel` 类内新增注释「App 进程重启后自动恢复上次的 HTTP 服务状态」。

#### 73.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `httpEnabled`（新增） | 读取 DataStore 中持久化的 HTTP 文件服务开关状态（上次是否开启），供自动恢复逻辑判断是否需要拉起服务 | 无参；读取构造时持有的 `context` 对应 DataStore 的 `HTTP_ENABLED` 键 | 返回 `Flow<Boolean>`：HTTP 服务开关状态，键不存在时取 `false` | — |
| `setHttpEnabled`（新增） | 把 HTTP 文件服务开关状态写入 DataStore 持久化，由 `startHttp`/`stopHttp` 在启停服务时调用 | `enabled`（`Boolean`，服务是否开启；启动时传 `true`，停止时传 `false`） | 无返回（Unit）；副作用：经 `dataStore.edit` 把 `HTTP_ENABLED` 键写入偏好存储 | — |
| `autoRestoreHttp`（新增） | App 进程重启后自动恢复上次的 HTTP 文件服务：若服务未在运行，延迟 300ms 后读取持久化开关，为开启时再读保存的根目录与端口（缺省 8080）并调用 `startHttp` 自动拉起 | 无参；读取 `httpRunning` 当前状态、DataStore 中的 `httpEnabled`/`httpRoot`/`httpPort` 持久化配置 | 无返回（Unit）；副作用：上次开关为开时自动启动 `FileServerHttpd`（登记到 `ServerRegistry`、拉起 `DebugServerService` 前台服务、更新日志） | — |
| `FilesScreen`（修改） | 文件服务页：渲染本机 IP、TFTP 服务卡片与 HTTP 文件服务卡片（状态、根目录/端口输入、启动/停止按钮、日志框）；本次在函数开头新增 `LaunchedEffect(Unit)`，首次进入页面时调用 `vm.autoRestoreHttp()` 自动恢复上次的 HTTP 服务 | 参数 `vm`（`FilesViewModel`，默认经 `FilesViewModel.Factory()` 创建，提供 `tftpLogs`/`httpLogs`/`tftpRunning`/`httpRunning`/根目录与端口状态） | 无返回；渲染文件服务页面（TFTP 与 HTTP 两张卡片、输入框、启停按钮、`LogBox` 日志）；首次进入时触发 `autoRestoreHttp` 自动拉起 | — |
| `startHttp`（修改） | 启动 HTTP 文件服务：保存根目录与端口配置、确保根目录存在（创建失败则记日志退出），构造 `FileServerHttpd` 并以守护线程启动，登记到 `ServerRegistry`、订阅服务日志、拉起 `DebugServerService`；本次在保存配置处新增 `settings.setHttpEnabled(true)` 把开关状态持久化，供重启后自动恢复 | `root`（`String`，文件服务根目录路径，来自输入框）、`port`（`Int`，监听端口，来自输入框，缺省 8080） | 无返回（Unit）；副作用：持久化根目录/端口/开关状态、启动 NanoHTTPD 服务并更新 `httpRunning`、追加成功或失败日志 | — |
| `stopHttp`（修改） | 停止 HTTP 文件服务：停止并清空 `httpServer`（含 `ServerRegistry` 登记）、置 `httpRunning` 为假；本次新增协程调用 `settings.setHttpEnabled(false)` 把关闭状态持久化，避免重启后被误自动拉起 | 无参；读取成员变量 `httpServer`/`httpRunning` 当前服务状态 | 无返回（Unit）；副作用：停止 NanoHTTPD 服务、更新运行状态、向 DataStore 写入关闭标记 | — |

<a id="commit-074"></a>

### 74. `889c957` fix: GENERIC 设备详情页增加网关信息 Tab

**时间**：2026-12-12 17:25:40 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+1 / −1 行

#### 74.1 提交更改描述

扫描识别依赖 UDP 心跳与端口指纹，若扫描时网关刚重启、指纹不完整，设备会被误识别为 GENERIC 类型，而 GENERIC 详情页的 Tab 列表此前没有「网关信息」，无法查看网关概览。本次提交在 `GatewayDetailScreen` 的 `GwType.GENERIC` Tab 列表中插入「网关信息」（位于「终端」之后）；由于现有的 Tab 路由对非 PLC 类型的「网关信息」都会渲染 `WebTab`（经 HTTP API 拉取概要，失败会在页面显示错误），GENERIC 详情页由此获得与 ZIGBEE 相同的网关信息兜底能力。可见效果是被误识别为 GENERIC 的设备详情页也能尝试获取并展示网关信息，便于在识别不准时核对设备实际情况。

#### 74.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 1 | 1 |

#### 74.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:51` |

#### 74.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 74.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewayDetailScreen`（修改） | 网关详情页骨架：按设备类型 `GwType` 决定 Tab 列表（`remember(type)`），顶部状态栏显示连接状态与心跳信息，底部 `TabRow` 加内容区按 Tab 名分发到终端/网关信息/数据库等各页面；本次仅在 `GwType.GENERIC` 的 Tab 列表中插入「网关信息」，使误识别为 GENERIC 的设备也能经 `WebTab` 走 HTTP API 查看网关信息 | `ip`（`String`，设备 IP，用于创建 `GatewayDetailViewModel`）、`type`（`GwType`，设备类型，决定 Tab 列表） | 无返回；渲染详情页（`StatusBar` 头部、`TabRow` 与当前 Tab 内容），Tab 名映射到 `TerminalTab`/`WebTab`/`PlcInfoTab`/`DatabaseTab`/`PairingTab`/`MqttTab` 等子页面 | — |

<a id="commit-075"></a>

### 75. `cb47cb6` feat: GENERIC 设备识别不准时自动升级 Tab 集

**时间**：2026-12-12 17:27:26 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+8 / −2 行

#### 75.1 提交更改描述

承接上一提交给 GENERIC 详情页加「网关信息」Tab：GENERIC 设备一旦成功拉到网关 overview（8080 API 可用即说明实为 zigbee 网关、只是扫描时端口指纹不完整被误识别），本次提交让详情页自动把 Tab 集升级为完整的 zigbee 集合（补上「IPK 管理」「日志」）。实现上是订阅 `vm.overview` 状态并把其加入 `remember` 的 key，overview 从无到有时重组并重新计算 Tab 列表；同时在 Tab 列表可能收缩时加越界保护 `if (tab >= tabs.size) tab = 0`，避免当前选中索引超出新列表导致崩溃。可见效果是被误识别为 GENERIC 的 zigbee 网关在网关信息加载成功后自动露出 IPK 管理、日志等全部功能入口，无需重新扫描。

#### 75.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 8 | 2 |

#### 75.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:51` |

#### 75.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 75.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewayDetailScreen`（修改） | 网关详情页骨架：按设备类型与 overview 状态决定 Tab 列表并分发到各子页面；本次让 GENERIC 设备在成功拉到网关 overview 后自动升级为完整 zigbee Tab 集（补「IPK 管理」「日志」），`remember` 的 key 加入 `overviewState` 以触发重组，并加 `if (tab >= tabs.size) tab = 0` 越界保护 | `ip`（`String`，设备 IP，用于创建 `GatewayDetailViewModel`）、`type`（`GwType`，设备类型）；读取 `vm.overview` 状态（HTTP API 拉取的网关概要是否已成功） | 无返回；渲染详情页（`StatusBar` 头部、`TabRow` 与当前 Tab 内容）；overview 就绪时 GENERIC 页自动出现 IPK 管理/日志 Tab，Tab 索引越界时重置为 0 | — |

<a id="commit-076"></a>

### 76. `05521bd` fix: IPK 安装改为推送到 /root 目录再 opkg install

**时间**：2026-12-12 17:41:23 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+3 / −2 行

#### 76.1 提交更改描述

IPK 管理页安装软件包时，此前先把 ipk 文件推送到网关 `/tmp` 目录再执行 `opkg install`；本次提交把远程目标路径改为 `/root/${localFile.name}`，即推送到 `/root` 目录后再安装，并在日志文案中带上实际安装的远程路径（`opkg install /root/...`），方便现场排查。上传仍经 SSH `exec` 的 stdin 流式写入（网关 dropbear 不带 SFTP）。其余流程不变：置忙碌状态、记录上传大小与进度日志、执行 `opkg install` 并把输出写回日志，异常时记录「安装失败」，结束时恢复忙碌状态。可见效果是安装包落在 `/root` 而非 `/tmp`，路径更稳定可控。

#### 76.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 2 |

#### 76.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `installPackage` | `ui/gateway/GatewayDetailViewModel.kt:746` |

#### 76.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 76.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `installPackage`（修改） | 向网关安装本地 ipk 软件包：把远程路径由 `/tmp/<文件名>` 改为 `/root/<文件名>`，经 SSH `execWithStdin`（`cat > '路径'`）流式上传文件字节，再执行 `opkg install <远程路径>` 并把输出写入 IPK 日志，异常时记录失败原因，全程用 `_busy` 防并发 | `localFile`（`File`，本地待安装的 ipk 文件，取其 `name` 拼远程路径、`length()` 显示大小、`readBytes()` 作上传内容） | 无返回（Unit）；副作用：经已建立的 SSH 会话上传文件并在网关执行 `opkg install`，把各阶段进度与 opkg 输出追加到 `_ipkLogs`，更新 `_busy` 状态 | — |

<a id="commit-077"></a>

### 77. `32e7cfd` feat: 识别到 OpenWrt 的设备显示 IPK 管理相关功能

**时间**：2026-12-12 17:43:12 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+35 / −7 行

#### 77.1 提交更改描述

GENERIC 设备详情页此前只有在拉到网关 overview 时才显示完整 zigbee Tab 集，对真正运行 OpenWrt 的普通设备没有 IPK 管理入口。本次提交在 `GatewayDetailViewModel` 新增 OpenWrt 探测：详情页打开时（GENERIC 类型）经已连接的 SSH 执行 `cat /etc/openwrt_release` 与 `which opkg`，输出含 `OpenWrt` 或 opkg 路径即判定为 OpenWrt，结果存入新状态 `_openwrtDetected`/`openwrtDetected`；`GatewayDetailScreen` 订阅该状态，GENERIC 的 Tab 列表改为动态构建——在「终端」之后探测到 OpenWrt 才插入「IPK 管理」，其后依次为「网关信息」「数据库」「配网」「MQTT」（替换了上一提交按 overview 扩展完整 Tab 集的写法，`overviewState` 保留为 `remember` key 但 GENERIC 分支不再因此补「日志」Tab）。可见效果是识别为 OpenWrt 的设备详情页自动出现 IPK 管理功能，非 OpenWrt 设备不受影响。

#### 77.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 16 | 7 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 19 | 0 |

#### 77.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `detectOpenwrt` | `ui/gateway/GatewayDetailViewModel.kt:750` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:52` |

#### 77.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `_openwrtDetected`（`GatewayDetailViewModel`）：`MutableStateFlow(false)`，OpenWrt 探测结果内部状态。
- 新增属性 `openwrtDetected`（`GatewayDetailViewModel`）：暴露给 UI 的 `StateFlow<Boolean>`，供详情页决定是否显示「IPK 管理」Tab。
- `GatewayDetailScreen` 新增 import `androidx.compose.runtime.LaunchedEffect`（用于详情页打开时触发探测）。
- `GatewayDetailViewModel` 类内新增注释「OpenWrt 探测：SSH 已连接时检查 opkg，识别成功则详情页显示 IPK 管理。」

#### 77.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `detectOpenwrt`（新增） | 探测网关是否为 OpenWrt 系统：已判定过则直接返回，确认 SSH 已连接后执行探测命令（`cat /etc/openwrt_release` 经管道取首行，加 `which opkg`），输出含 `OpenWrt`、`/usr/bin/opkg` 或 `/bin/opkg` 即置探测结果为真，异常静默忽略 | 无参；读取 `_openwrtDetected` 当前值与已建立的 `ssh` 会话状态 | 无返回（Unit）；副作用：经 SSH 在网关执行探测命令，更新 `_openwrtDetected` 状态驱动详情页显示/隐藏「IPK 管理」Tab | — |
| `GatewayDetailScreen`（修改） | 网关详情页骨架：按设备类型决定 Tab 列表并分发到各子页面；本次订阅 `openwrtDetected` 并在 GENERIC 类型打开页面时触发 `detectOpenwrt`，GENERIC 的 Tab 列表改为动态构建（终端之后探测到 OpenWrt 才插入 IPK 管理，后接网关信息/数据库/配网/MQTT），`remember` key 加入 `openwrtDetected`，ZIGBEE 的 Tab 列表提取为公共变量 `zigbeeTabs` | `ip`（`String`，设备 IP，用于创建 `GatewayDetailViewModel`）、`type`（`GwType`，设备类型，GENERIC 时触发 OpenWrt 探测）；读取 `vm.overview`/`vm.openwrtDetected` 状态 | 无返回；渲染详情页（`StatusBar` 头部、`TabRow` 与当前 Tab 内容）；探测到 OpenWrt 后 GENERIC 页自动重组并出现「IPK 管理」Tab | — |

<a id="commit-078"></a>

### 78. `2ebe5fa` fix: IPK 安装改走 TFTP 传输（exec stdin 推大文件损坏导致 opkg 段错误）

**时间**：2026-12-12 17:52:49 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+30 / −5 行

#### 78.1 提交更改描述

IPK 安装此前经 SSH `exec` 的 stdin 把 ipk 文件流式写入网关 `/root`，实测推大文件时字节会损坏，导致 `opkg` 解析时段错误。本次提交把传输改走 TFTP（二进制安全，与现场手动 TFTP 安装成功的方式一致）：先把 ipk 复制到 App 缓存目录 `cacheDir/ipk_tftp`（清空旧文件），取手机局域网 IP，在随机端口启动 `SimpleTftpServer`，再经 SSH 让网关执行 `tftp -g -r '<文件名>' <手机IP> <端口>` 拉取到 `/root`；随后轮询（最多 10 轮、每轮 1.5 秒）用 `wc -c` 校验远端文件大小，与本地字节数一致才执行 `opkg install`，不一致则抛「传输不完整（远端 x / 本地 y 字节）」并记入日志。TFTP 服务器在安装结束或异常时于 `finally` 中停止。可见效果是大 ipk 包能完整无损地传到网关并成功安装。

#### 78.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 30 | 5 |

#### 78.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `installPackage` | `ui/gateway/GatewayDetailViewModel.kt:765` |

#### 78.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 78.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `installPackage`（修改） | 向网关安装本地 ipk 软件包：放弃 SSH exec stdin 传输（大文件损坏致 opkg 段错误），改为把文件复制到 App 缓存目录、以随机端口启动 `SimpleTftpServer`、经 SSH 让网关 `tftp -g` 从手机拉取到 `/root`，轮询校验远端与本地字节数一致后执行 `opkg install`，最后停止 TFTP 服务器并恢复忙碌状态 | `localFile`（`File`，本地待安装的 ipk 文件，取 `name` 作 TFTP 文件名、`length()` 显示大小并作校验基准、`readBytes` 改为 `copyTo` 复制到 `cacheDir/ipk_tftp`）；读取手机局域网 IP（`NetUtil.localIpv4Addresses()`）与已建立的 `ssh` 会话 | 无返回（Unit）；副作用：在 App 侧起临时 TFTP 服务器（finally 中停止）、经 SSH 执行 `tftp -g`/`wc -c`/`opkg install` 命令，把传输与安装各阶段进度、失败原因（含远端/本地字节数）追加到 `_ipkLogs`，更新 `_busy` | — |

<a id="commit-079"></a>

### 79. `64c49a5` feat: IPK 安装改用 SCP 传输（网关 dropbear 自带 scp，二进制安全）

**时间**：2026-12-12 17:56:33 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+55 / −26 行

#### 79.1 提交更改描述

IPK 安装传输此前两版分别用 exec stdin（大文件损坏致 opkg 段错误）和 TFTP（需 App 临时起 TFTP 服务器），本次按用户要求改用 SCP：网关 dropbear 自带 `scp` 程序，SCP 协议二进制安全。`SshSessionManager` 新增 `scpPut`，用 sshj 手写 SCP sink 协议——在远端执行 `scp -qt '<目标目录>'`，按协议依次读取 ACK、发送 `C0644 <大小> <文件名>` 指令头、分 32KB 块写入文件内容、写 0 字节结束标记并等最终 ACK，最后等待命令退出；内嵌局部函数 `readAck` 负责读取应答字节，非 0 时读取错误信息并抛异常。`installPackage` 删除整套 TFTP 逻辑，改为调用 `ssh.scpPut(localFile, remotePath)` 把 ipk 推到 `/root`，用 `wc -c` 校验远端大小，校验通过后先 `rm -f /var/lock/opkg.lock` 清理此前段错误残留的 opkg 锁，再执行 `opkg install`。可见效果是不依赖临时 TFTP 服务即可可靠传输大 ipk 并完成安装。

#### 79.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/ssh/SshSessionManager.kt` | 48 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 7 | 26 |

#### 79.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `scpPut` | `net/ssh/SshSessionManager.kt:245` |
| 新增 | `readAck` | `net/ssh/SshSessionManager.kt:254` |
| 修改 | `installPackage` | `ui/gateway/GatewayDetailViewModel.kt:765` |

#### 79.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `SshSessionManager` 类内新增 KDoc 注释，说明 SCP 推送为 sink 协议、依赖远端 dropbear 自带的 `scp`、二进制安全。

#### 79.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `scpPut`（新增） | 用 sshj 手写 SCP sink 协议把本地文件二进制安全推送到网关：远端执行 `scp -qt '<目标目录>'`，读初始 ACK，发送 `C0644 <大小> <文件名>` 指令头并读 ACK，用 32KB 缓冲把文件内容分块写出（每块 flush），写 0 字节结束标记并读最终 ACK，最后 `cmd.join()` 等命令退出；SSH 未连接时抛异常 | `localFile`（`java.io.File`，待推送的本地文件，取 `length()` 作远端大小声明、`inputStream()` 作内容来源）、`remotePath`（`String`，远端完整路径如 `/root/xxx.ipk`，拆出目标目录与文件名）；依赖已建立的 `client`（sshj `SSHClient`），在 `Dispatchers.IO` 线程上执行 | 无返回（Unit）；副作用：经 SSH 会话与网关 `scp` 进程完成二进制文件传输；内嵌局部函数 `readAck` 读到非 0 应答时抛 `IllegalStateException("scp 失败(码): 信息")` 中止传输，会话在 `finally` 中关闭 | — |
| `readAck`（新增） | SCP 协议应答读取（`scpPut` 内定义的局部函数）：从 scp 命令的标准输出读一个状态字节，为 0 表示成功返回；否则继续读到换行符拼出错误信息并抛 `IllegalStateException("scp 失败(码): 信息")` 中止传输 | 无参；读取 `scpPut` 中 `s.exec("scp -qt ...")` 会话的 `cmd.inputStream`（scp 远端应答流） | 无返回（Unit）；副作用：应答非 0 时抛异常使 `scpPut` 传输失败，错误文案含状态码与远端信息 | — |
| `installPackage`（修改） | 向网关安装本地 ipk 软件包：传输方式由 TFTP 改为调用 `ssh.scpPut`（dropbear 自带 scp，二进制安全）把文件推到 `/root`，随后 `wc -c` 校验远端与本地字节数一致（不一致抛「传输不完整」），清理段错误残留的 `/var/lock/opkg.lock` 后执行 `opkg install`，各阶段进度与输出写入 IPK 日志，异常记录失败原因并恢复忙碌状态 | `localFile`（`File`，本地待安装的 ipk 文件，取 `name` 拼远程路径 `/root/<文件名>`、`length()` 显示大小并作校验基准）；依赖已建立的 `ssh` 会话 | 无返回（Unit）；副作用：经 SCP 上传文件、经 SSH 执行 `wc -c`/`rm -f /var/lock/opkg.lock`/`opkg install`，把传输与安装进度、opkg 输出、失败原因追加到 `_ipkLogs`，更新 `_busy` 状态 | — |

<a id="commit-080"></a>

### 80. `bb2393c` feat: PLC 中枢网关本地升级功能（ota/gateway.img + update.md5 机制）

**时间**：2026-12-12 18:01:19 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+80 / −0 行

#### 80.1 提交更改描述

PLC 中枢网关此前没有本地固件升级通道，本次提交为 `GatewayDetailViewModel` 新增 PLC 专用的本地 OTA 流程：用户选择 `gateway.img` 固件文件（可附带可选的 `update.md5`，网关 `Start.sh` 校验需要）后，App 把文件复制到缓存目录并启动临时 TFTP 服务器，通过 telnet 在网关上执行 `tftp -g` 把固件拉取到 `/customer/jinyun/ota/`，随后轮询 `wc -c` 校验远端文件大小与本地一致（最多重试 10 次），最后提供单独的重启命令触发升级——网关 `Start.sh` 在启动时检测 ota 目录的 `gateway.img` 后自动校验、解压安装并清除 ota 目录与 `mqtt.info`。对使用者的可见效果是可以在 PlcInfoTab 直接完成固件本地升级，但升级会删除 `mqtt.info`，升级后需要重新配置或劫持云端参数。共新增 2 个函数及配套状态属性，无删除或修改函数。

#### 80.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 80 | 0 |

#### 80.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `plcOtaUpload` | `ui/gateway/GatewayDetailViewModel.kt:778` |
| 新增 | `plcRebootForOta` | `ui/gateway/GatewayDetailViewModel.kt:834` |

#### 80.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `_plcOtaStatus`/`plcOtaStatus`（`MutableStateFlow<String?>` 与其只读暴露），用于向 UI 展示 OTA 上传/重启各阶段的进度与结果文案。
- 新增属性 `_plcOtaUploaded`/`plcOtaUploaded`（`MutableStateFlow<Boolean>` 与其只读暴露），标记固件是否已成功上传到网关。
- 类 `GatewayDetailViewModel` 新增「PLC 本地升级（ota/gateway.img 机制）」分区注释，说明 `Start.sh` 升级流程（校验 update.md5 → 解压安装 → 清除 ota 目录与 mqtt.info）及重启触发升级、会删除 `mqtt.info` 的行为。

#### 80.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `plcOtaUpload`（新增） | 把 PLC 固件上传到网关 `/customer/jinyun/ota/`：清空缓存 `plc_ota` 目录并把所选文件统一改名为 `gateway.img`/`update.md5`（`Start.sh` 固定读取这两个文件名），取手机局域网 IP 启动临时 TFTP 服务器，经 telnet 盲发 `mkdir -p` 与 `tftp -g -r`（大固件等待 45 秒），再轮询 `wc -c` 校验远端大小与本地一致后才标记上传成功 | `imgFile: File`（所选固件文件）、`md5File: File?`（可选的 update.md5 校验文件）、`onDone: (Boolean) -> Unit`（完成回调）；读取成员 `ip`/`telnetPort()`（当前网关）、`settings.deviceCred(ip)` 设备凭据（缺失时回退 `defaultUser()`/`defaultPassword()`）、手机局域网 IPv4 | 无返回值（协程异步）；副作用：启动并最终停止 `SimpleTftpServer`，经 `TelnetSessionManager.oneShotExec` 在网关执行 tftp 下载与 `wc -c` 校验命令，更新 `_plcOtaStatus` 进度/结果文案与 `_plcOtaUploaded` 标记，调用 `onDone(true/false)` | — |
| `plcRebootForOta`（新增） | 重启网关以触发本地 OTA 升级：取当前网关的 telnet 凭据（缺失时回退默认账号密码），先把状态文案置为「重启网关，升级约 1-2 分钟」，再经 telnet 盲发 `reboot` 命令，由网关 `Start.sh` 检测 ota 目录的 `gateway.img` 自动安装（会删除 `mqtt.info`） | 无参；读取成员 `ip`/`telnetPort()`（当前网关）、`settings.deviceCred(ip)` 设备凭据（缺失时回退 `defaultUser()`/`defaultPassword()`） | 无返回值；副作用：更新 `_plcOtaStatus` 提示文案，经 `TelnetSessionManager.oneShotExec` 在网关执行 `reboot` 命令 | — |

<a id="commit-081"></a>

### 81. `ce55ff0` feat: PLC 网关信息卡增加固件升级按钮（MQTT 直连 OTA 弹窗）

**时间**：2026-12-12 18:04:05 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+20 / −0 行

#### 81.1 提交更改描述

上一个提交（bb2393c）实现了 PLC 网关本地升级的 ViewModel 逻辑，但提交说明自认「遗漏了 Screen 侧按钮」，本次在 `GatewayDetailScreen.kt` 的 `PlcInfoTab` 中补上入口：在网关信息卡片里新增「网关固件升级（MQTT 直连）」按钮，点击后以网关自身为目标（`targetMac`/`gatewayMac` 取自动加载的网关 MAC，`vendor` 固定为 `zhiju`、`defaultType` 为 `app`）构造 `OtaTarget`，弹出既有的 `OtaUpgradeDialog` MQTT 直连 OTA 升级弹窗；版本默认值优先取会话注册表里该 IP 的实时版本、缺失时回退网关信息中的版本号。当网关 MAC 尚未加载（为空）时在按钮下方显示提示，引导用户先点「刷新」加载网关信息。仅修改 `PlcInfoTab` 一个 Composable 函数，无新增或删除函数。

#### 81.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 20 | 0 |

#### 81.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:939` |

#### 81.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 81.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `PlcInfoTab`（修改） | PLC 网关信息页新增固件升级入口：在网关信息卡片内加「网关固件升级（MQTT 直连）」按钮，点击后以网关 MAC 为目标 MAC、`vendor=zhiju`、`defaultType=app`、版本取会话注册表实时版本（缺省回退信息卡版本）构造 `OtaTarget` 弹出 `OtaUpgradeDialog`；MAC 为空时显示「请先点刷新」提示 | `vm: GatewayDetailViewModel`（读取 `plcInfo`/`plcDevices`/`plcInfoLoading`/`plcInfoError` 状态流、`ip`，以及 `GatewaySessionRegistry` 的 `clientIds`/`versions`） | 无返回；渲染网关信息卡、升级按钮与 MAC 缺失提示、MQTT 连接信息卡、子设备卡片列表，点击时置 `otaTarget` 状态触发 OTA 弹窗 | — |

<a id="commit-082"></a>

### 82. `d17cc26` fix: zigbee MQTT 连接信息独立卡片 + 数据库空表状态提示

**时间**：2026-12-12 18:15:13 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+32 / −16 行

#### 82.1 提交更改描述

OTA 升级后网关的 `gateway.db` 会被重置（表还没重建），导致版本号、MQTT 连接信息全部为空，同时 `/plugin/list` 返回 404 使插件卡片不渲染，原来嵌在插件卡片里的「MQTT 连接信息」区块也随之被隐藏。本次修复把 zigbee 网关页（`WebTab`）的 MQTT 连接信息从插件卡片中移出，独立成一张卡片显示、不再依赖插件列表是否可读；同时为数据库元数据加载增加失败反馈：`enrichDevicesFromDb` 在拉取或查询失败（库无表、升级后重建中）时清空设备元数据并向 UI 发出「网关数据库暂无 MQTT/设备元数据（升级后重建中），稍后点刷新重试」的状态提示，`WebTab` 在子设备区域显示该文案。共修改 2 个函数，并新增 `dbMetaStatus` 状态属性对。

#### 82.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 25 | 16 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 7 | 0 |

#### 82.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:389` |
| 修改 | `enrichDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:154` |

#### 82.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `_dbMetaStatus`/`dbMetaStatus`（`MutableStateFlow<String?>` 与其只读暴露），承载网关数据库暂不可用时的提示文案。
- 类 `GatewayDetailViewModel` 有一行非函数范围的空行补充。

#### 82.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | zigbee 网关 Web 页重构信息展示：把「MQTT 连接信息」（`gateway.db` PluginConfInfo 的服务器/端口/Client ID/Device ID/Secure Key/授权 URL 六项）从插件卡片内移出、独立成卡片渲染，不再依赖插件列表成功加载；并在子设备区域下方显示 `dbMetaStatus` 文案，数据库升级重建中时给出重试提示 | `vm: GatewayDetailViewModel`（读取 `overview`/`overviewError`/`overviewLoading`/`pluginMqttInfo`/`dbMetaStatus` 状态流、`ip`，以及 `GatewaySessionRegistry` 的 `clientIds`/`models`/`versions`） | 无返回；渲染 HTTP 地址栏、网关信息卡、独立 MQTT 连接信息卡、OTA 按钮/弹窗、子设备列表与数据库暂无元数据提示 | gateway.db（网关侧，经 `enrichDevicesFromDb` 间接读取后由 `pluginMqttInfo` 状态流展示） |
| `enrichDevicesFromDb`（修改） | 经 SSH 拉取网关侧两个库解析设备元数据与插件 MQTT 配置，本次为其补上失败兜底：`runCatching` 整体失败（库无表、文件拉取失败等升级后重建场景）时清空 `_deviceMeta` 并把 `_dbMetaStatus` 置为「升级后重建中，稍后点刷新重试」提示 | 无参；读取成员 `ssh` 已建立会话、应用缓存目录（写入 `meta_gateway.db`/`meta_database_rexsdk` 临时文件） | 无返回值（挂起函数）；副作用：更新 `_deviceMeta`（MAC 到版本/创建时间/型号/厂商/DateCode 的映射）与 `_pluginMqttInfo`（键值对），失败时置 `_dbMetaStatus` 提示 | gateway.db（网关侧，经 ssh 拉取后本地只读打开）· SELECT BaseInfo 取 MACAddress/Version/CreateTime/ModelId、SELECT PluginConfInfo WHERE Key IN 六个 p_mqtt_* 键；database_rexsdk（网关侧，经 ssh 拉取后本地只读打开）· SELECT SDKBase 取 MACAddr/ManufacturerName、SELECT SDKExtend 取 MACAddr/SWBuildId/DateCode |

## 三、2026-12-13（11 个提交）

<a id="commit-083"></a>

### 83. `38e0b2d` fix: 切换 Wi-Fi/网络后自动刷新本机 IP

**时间**：2026-12-13 08:46:01 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+9 / −4 行

#### 83.1 提交更改描述

设备扫描页此前只在首次进入或本机 IP 为空时才取网卡地址，手机切换 Wi-Fi/网络后回到页面仍用旧 IP，会扫到错误网段。本次提交把取本机 IP 的逻辑抽取为新函数 `refreshLocalIp`：设备扫描页（`GatewayScreen`）每次重新进入时通过 `LaunchedEffect` 自动刷新，点「扫描」（`startScan`）时也先刷新一次，再基于当前网卡地址判断是否可扫描（无网络直接返回），避免用旧 IP 扫错网段。共新增 1 个函数、修改 2 个函数，无删除函数。

#### 83.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayScreen.kt` | 2 | 0 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 7 | 4 |

#### 83.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `refreshLocalIp` | `ui/gateway/GatewayViewModel.kt:31` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:32` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:35` |

#### 83.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 类 `GatewayViewModel` 新增注释「切换 Wi-Fi/网络后刷新本机 IP（页面重新进入时也会调用）」说明该函数用途。

#### 83.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `refreshLocalIp`（新增） | 刷新本机 IP：调用 `NetUtil.localIpv4Addresses()` 取当前网卡的首个 IPv4 地址写入 `_localIp` 状态流，取不到时置空字符串，供扫描页展示和网段扫描使用 | 无参；读取系统网络接口信息（`NetUtil.localIpv4Addresses()`） | 无返回值；副作用：更新 `_localIp` 状态流（页面显示「本机: …」并控制扫描按钮可用性） | — |
| `GatewayScreen`（修改） | 设备扫描页增加进入即刷新本机 IP：新增 `LaunchedEffect(Unit)` 在页面每次组合进入时调用 `vm.refreshLocalIp()`，使切换 Wi-Fi/网络后重新进入页面时显示并使用最新网卡地址 | `vm: GatewayViewModel`（默认经 `GatewayViewModel.Factory()` 创建；读取 `scanState`/`devices`/`progress`/`localIp` 状态流） | 无返回；渲染设备扫描页标题与本机 IP 行、扫描/停止按钮、进度条、扫描结果设备卡片列表 | — |
| `startScan`（修改） | 开始局域网扫描前先调用 `refreshLocalIp()` 重新取当前网卡 IP；本机 IP 为空（无网络）时直接返回，不再重复内联取地址逻辑，随后照旧启动 `/24` 网段扫描、网关 UDP 心跳监听补 MAC 并登记可连接 broker | 无参；读取 `_localIp` 当前值（经 `refreshLocalIp` 刚刷新）、`scanner`/`discovery` 成员 | 无返回值；副作用：启动 `scanner.scan` 与 `discovery.start()`，订阅网关心跳补充设备信息，`MqttBrokerRegistry.updateFromDevices` 登记可连接 broker | — |

<a id="commit-084"></a>

### 84. `adb070b` feat: 日志/数据库下载保存到 Download/DebugAssist 文件夹

**时间**：2026-12-13 08:54:31 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+39 / −4 行

#### 84.1 提交更改描述

此前下载的网关日志保存在 App 私有目录（`getExternalFilesDir("logs")`），用户在文件管理器里难以找到；打开网关数据库也只落在缓存目录、不留外部副本。本次提交为 `GatewayDetailViewModel` 新增统一的 `saveToDownloads` 保存函数：Android 10 及以上走 `MediaStore.Downloads` 写入公共 `Download/DebugAssist/` 文件夹（无需存储权限），旧版本回退为直接写公共 Download 下的 `DebugAssist` 子目录。下载日志（`downloadRexLog`）改为先拉到缓存临时文件再经该函数落盘，提示文案显示 `Download/DebugAssist/...` 的用户可见路径；打开网关数据库（`openDb`）在从网关拉取文件后顺带在 `Download/DebugAssist/` 留一份副本（失败不影响打开）。对使用者的可见效果是日志和数据库副本都能在系统 Download 目录的 `DebugAssist` 文件夹里直接查看。共新增 1 个函数、修改 2 个函数，无删除函数。

#### 84.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 39 | 4 |

#### 84.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `saveToDownloads` | `ui/gateway/GatewayDetailViewModel.kt:1061` |
| 修改 | `downloadRexLog` | `ui/gateway/GatewayDetailViewModel.kt:1088` |
| 修改 | `openDb` | `ui/gateway/GatewayDetailViewModel.kt:1197` |

#### 84.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 类 `GatewayDetailViewModel` 新增 `saveToDownloads` 的 KDoc 注释，说明其保存位置与版本分支（Android 10+ 走 MediaStore 无需存储权限、旧版本直接写文件、返回用户可见相对路径）。

#### 84.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `saveToDownloads`（新增） | 把本地文件保存到公共 `Download/DebugAssist/` 文件夹：Android 10+ 经 `MediaStore.Downloads` 插入记录并拷贝内容（无需存储权限），旧版本回退为在公共 Download 下建 `DebugAssist` 目录直接覆盖写文件，返回用户可见的保存路径 | `fileName: String`（保存使用的文件名）、`source: File`（待保存的本地源文件，如缓存中的临时下载文件）；读取应用上下文与系统版本号 | 返回保存位置字符串 `String`：Android 10+ 为 `Download/DebugAssist/$fileName`，旧版本为绝对路径；插入失败抛 `IllegalStateException` | — |
| `downloadRexLog`（修改） | 下载网关 rex 日志并保存到公共下载目录：改为先经 `gwFetchFile` 拉到缓存临时文件 `dl_<文件名>_<时间戳>`，再交给 `saveToDownloads` 以 `<文件名>_<时间戳>` 落到 `Download/DebugAssist/`，提示文案改为显示该公共路径 | 无参；读取 `_selectedRex.value`（所选网关日志的远端路径，经 `gwFetchFile` 拉取） | 无返回值；副作用：更新 `_savedPath` 为「已下载: Download/DebugAssist/… (KB)」或失败文案，`_logSaving` 控制按钮忙碌状态 | — |
| `openDb`（修改） | 打开网关数据库文件：在从网关拉取到缓存后新增一步 `runCatching { saveToDownloads(...) }`，把 `remote_<文件名>` 副本存到 `Download/DebugAssist/`（失败静默忽略、不影响打开），随后照旧只读打开并列出表名与行数 | `path: String`（网关侧数据库文件的远端路径，截取最后一段作为本地文件名） | 无返回值；副作用：关闭旧句柄并以只读方式打开数据库，更新 `_dbOpenFile`、`_dbTables`（表名与行数列表）、清空 `_dbSelectedTable`/`_dbRows`，失败置 `_dbError` | remote_<库名>（网关侧，经 `gwFetchFile` 拉取后本地只读打开）· SELECT sqlite_master 列出用户表并逐表 SELECT COUNT(*) 统计行数 |

<a id="commit-085"></a>

### 85. `49845ce` fix: 终端日志保存也落到 Download/DebugAssist

**时间**：2026-12-13 08:55:09 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+7 / −6 行

#### 85.1 提交更改描述

上一个提交已把网关日志下载和数据库副本改存到公共 `Download/DebugAssist/` 文件夹，但终端页手动保存日志仍写到 App 私有目录。本次提交把 `saveLogs` 统一到同一去处：按原命名规则 `gateway_<IP 下划线化>_<时间戳>.log` 生成文件名，先把终端回话内容（PLC 走 telnet、其他走 ssh）写入缓存临时文件，再调用上一提交新增的 `saveToDownloads` 落到 `Download/DebugAssist/`（Android 10+ 走 MediaStore、旧版本直接写文件），随后删除临时文件；保存路径提示与失败处理逻辑不变。仅修改 `saveLogs` 一个函数，无新增或删除函数，属于对上一提交保存位置的补齐。

#### 85.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 7 | 6 |

#### 85.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `saveLogs` | `ui/gateway/GatewayDetailViewModel.kt:903` |

#### 85.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 类 `GatewayDetailViewModel` 中 `saveLogs` 的注释由「保存到应用存储的时间戳文件」改为「保存到 Download/DebugAssist 文件夹」。

#### 85.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `saveLogs`（修改） | 保存当前终端日志到公共下载目录：把 telnet（PLC）或 ssh 会话行按 `[时间] 内容` 拼成文本写入缓存临时文件，经 `saveToDownloads` 以 `gateway_<IP>_<时间戳>.log` 落到 `Download/DebugAssist/` 并删除临时文件，保存路径显示在界面提示中 | 无参；读取成员 `ip`/`type`（当前网关）、`telnet.lines`/`ssh.lines`（终端回话内容） | 无返回值；副作用：写缓存临时文件并清理、经 `saveToDownloads` 写入 `Download/DebugAssist/`，更新 `_savedPath`（成功为保存路径、失败置 null），`_logSaving` 控制按钮忙碌状态 | — |

<a id="commit-086"></a>

### 86. `a297f98` feat: 数据库点击优先用本地缓存（不重复下载/不堆积副本）+ 每库「重新下载」按钮

**时间**：2026-12-13 09:02:25 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+52 / −15 行

#### 86.1 提交更改描述

此前每次点击数据库卡片都会重新从网关拉取文件，且 `Download/DebugAssist/` 里的副本每次都新建一条 MediaStore 记录、同名文件不断堆积。本次提交一方面让点击优先用本地缓存：`openDb` 增加 `force` 参数（默认 `false`），缓存文件已存在且非空时直接打开、不再重复下载；「重新下载」时强制拉取最新并覆盖本地副本。另一方面把打开数据库的公共步骤抽取为新函数 `openDbFile`（关闭旧句柄、只读打开、登记已打开路径），并在 `saveToDownloads` 的 MediaStore 分支中插入前先按 `DISPLAY_NAME` + `RELATIVE_PATH=Download/DebugAssist` 查询并删除同名旧条目，避免副本堆积。UI 上每个数据库卡片（`DatabaseTab`）新增路径、大小/修改时间信息和一个「重新下载」按钮（调 `openDb(force = true)`），点击文案由「点击下载打开」改为「点击打开」。共新增 1 个函数、修改 3 个函数，无删除函数。

#### 86.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 19 | 6 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 33 | 9 |

#### 86.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `openDbFile` | `ui/gateway/GatewayDetailViewModel.kt:1062` |
| 修改 | `DatabaseTab` | `ui/gateway/GatewayDetailScreen.kt:749` |
| 修改 | `saveToDownloads` | `ui/gateway/GatewayDetailViewModel.kt:1070` |
| 修改 | `openDb` | `ui/gateway/GatewayDetailViewModel.kt:1221` |

#### 86.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 类 `GatewayDetailViewModel` 有一行非函数范围的空行补充。

#### 86.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `openDbFile`（新增） | 打开本地数据库文件的公共步骤：关闭旧的 `dbHandle`，对传入文件以只读方式 `SQLiteDatabase.openDatabase` 打开并保存为新句柄，把远端路径登记到 `_dbOpenFile` 供 UI 显示「已打开」状态 | `local: File`（本地数据库文件，通常为缓存或快照副本）、`path: String`（对应的网关侧远端路径，仅用于状态展示） | 无返回值；副作用：更新成员 `dbHandle` 与 `_dbOpenFile` 状态流 | local（传入的数据库文件，多为网关侧拉取的缓存副本）· 只读打开 |
| `DatabaseTab`（修改） | 网关数据库页卡片信息增强：每个数据库卡片新增远端路径、`大小KB · 修改时间` 的展示行，右侧列增加「重新下载」按钮（`vm.openDb(f.path, force = true)`，忙时禁用），点击文案从「点击下载打开」改为「点击打开」以体现优先用本地缓存 | `vm: GatewayDetailViewModel`（读取 `dbFiles`/`dbOpenFile`/`dbTables`/`dbSelectedTable`/`dbRows`/`dbBusy`/`dbError` 状态流、`type`） | 无返回；渲染数据库卡片列表（路径/大小/时间/重新下载按钮）、表列表（点击浏览前 200 行）、自定义 SELECT/PRAGMA 查询输入框与结果表格 | remote_<库名>（网关侧，经 `openDb` 间接打开后展示表与行数） |
| `saveToDownloads`（修改） | 保存文件到公共下载目录的函数增加同名去重：Android 10+ 的 MediaStore 分支在插入新记录前，先按 `DISPLAY_NAME` 与 `RELATIVE_PATH=Download/DebugAssist` 查询旧条目并逐个删除，避免每次下载在 `Download/DebugAssist/` 堆积同名副本；其余逻辑（插入、拷贝、旧版本直接覆盖写文件）不变 | `fileName: String`（保存使用的文件名）、`source: File`（待保存的本地源文件）；读取应用上下文、系统版本号与 `MediaStore.Downloads` 媒体库 | 返回保存位置字符串 `String`（`Download/DebugAssist/$fileName` 或旧版本绝对路径）；副作用：删除 MediaStore 中同名旧条目、插入新条目并写入文件内容 | — |
| `openDb`（修改） | 打开网关数据库增加缓存优先与强制刷新：新增 `force` 参数，缓存文件存在且非空且非强制时直接经 `openDbFile` 打开返回、不再重复下载也不写新 Download 副本；否则按原逻辑取 PLC 快照或 `gwFetchFile` 拉取（强制时即使命中快照也重新拉取），Download 副本文件名去掉 `remote_` 前缀后照旧保存并打开、列出表与行数 | `path: String`（网关侧数据库文件远端路径）、`force: Boolean`（默认 false；true 表示跳过缓存强制重新下载） | 无返回值；副作用：更新 `dbHandle`、`_dbOpenFile`、`_dbTables`（表名与行数）、清空 `_dbSelectedTable`/`_dbRows`，失败置 `_dbError`，`_dbBusy` 控制忙碌状态 | remote_<库名>（网关侧，经 `gwFetchFile` 拉取或复用缓存后本地只读打开）· SELECT sqlite_master 列出用户表并逐表 SELECT COUNT(*) 统计行数 |

<a id="commit-087"></a>

### 87. `92b9abc` fix: Download 副本去重按文件名匹配删除（MIUI relative_path 带尾斜杠导致旧条目查不到）

**时间**：2026-12-13 09:15:14 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+7 / −6 行

#### 87.1 提交更改描述

上一个提交为 `saveToDownloads` 加的同名副本去重在 MIUI 等设备上失效：MIUI 的 MediaStore `relative_path` 带尾斜杠，与代码里写的 `Download/DebugAssist`（无尾斜杠）不相等，导致按 `DISPLAY_NAME` + `RELATIVE_PATH` 双条件查不到旧条目、去重形同虚设。本次提交把查询条件改为只按 `DISPLAY_NAME` 匹配（注释注明「MIUI 的 relative_path 带尾斜杠，按名称匹配最可靠」），并把待删除的 `_ID` 先全部收进列表、游标遍历完再逐个删除，其余保存逻辑不变。仅修改 `saveToDownloads` 一个函数，属于对上一提交去重逻辑的修补，对使用者的可见效果是各种机型上 `Download/DebugAssist/` 里的同名副本都能被正确替换、不再堆积。

#### 87.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 7 | 6 |

#### 87.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `saveToDownloads` | `ui/gateway/GatewayDetailViewModel.kt:1070` |

#### 87.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 87.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `saveToDownloads`（修改） | 保存文件到公共下载目录时做同名去重：MediaStore 分支改为只按 `DISPLAY_NAME=?` 查询旧条目（原先附加 `RELATIVE_PATH=?` 条件，因 MIUI 的 relative_path 带尾斜杠匹配不上），先收集全部 `_ID` 再逐个删除，然后照旧插入新条目、拷贝文件内容并返回路径；旧版本直接覆盖写文件分支不变 | `fileName: String`（保存使用的文件名，去重也按它匹配）、`source: File`（待保存的本地源文件）；读取应用上下文、系统版本号与 `MediaStore.Downloads` 媒体库 | 返回保存位置字符串 `String`（`Download/DebugAssist/$fileName` 或旧版本绝对路径）；副作用：按文件名删除 MediaStore 同名旧条目、插入新条目并写入文件内容 | — |

<a id="commit-088"></a>

### 88. `ec419b4` feat: PLC 网关信息加载失败自动重试一次

**时间**：2026-12-13 09:30:41 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+11 / −1 行

#### 88.1 提交更改描述

切换 Wi-Fi 后网络质量差（高延迟丢包）时，PLC 网关信息加载经 TFTP 拉取 `gw_info.txt` 容易失败，此前静默失败、页面只显示空数据，用户无从知晓。本次提交把原 `loadPlcGatewayInfo` 的全部逻辑搬进新增的私有函数 `loadPlcGatewayInternal(force, allowRetry)`，并加入自动重试：等文件到齐后发现合并信息文件为空且允许重试时，先在界面提示「网络质量差，传输丢包，自动重试」，2 秒后以 `allowRetry = false` 递归重拉一次，仍失败则显示错误（点刷新可手动重试）；`loadPlcGatewayInfo` 本身变成一行委托（`allowRetry = true`）。原有行为保持：有数据且非强制时直接返回、页面销毁重建后从 `GatewayInfoCache` 全局缓存恢复、成功后把设备库快照登记给数据库页复用。共新增 1 个函数、修改 1 个函数，无删除函数。

#### 88.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 11 | 1 |

#### 88.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `loadPlcGatewayInternal` | `ui/gateway/GatewayDetailViewModel.kt:312` |
| 修改 | `loadPlcGatewayInfo` | `ui/gateway/GatewayDetailViewModel.kt:310` |

#### 88.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 类 `GatewayDetailViewModel` 有一行非函数范围的空行补充。

#### 88.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadPlcGatewayInternal`（新增） | PLC 网关信息加载的实际实现：有数据且非强制时直接返回、否则从 `GatewayInfoCache` 恢复，经 telnet 下发组合 shell 命令把版本/MQTT/产品/Wi-Fi/网卡信息合成 `gw_info.txt` 并 TFTP 推送 `lme_devices.db` 快照到 App 侧临时 TFTP 服务器，等待文件到齐后按标记解析出网关信息与子设备；合并文件为空且允许重试时提示丢包、2 秒后以 `allowRetry=false` 自动重试一次 | `force: Boolean`（true 强制重新拉取、忽略缓存）、`allowRetry: Boolean`（失败时是否允许自动重试一次，重试调用时为 false）；读取成员 `ip`/`telnetPort()`、`_plcInfo` 当前值、`settings.deviceCred(ip)` 凭据、手机局域网 IP、`GatewayInfoCache`/`GatewaySessionRegistry` | 无返回值（协程异步）；副作用：启停 `SimpleTftpServer`、经 `TelnetSessionManager.oneShotBatch` 执行网关命令，更新 `_plcInfo`/`_plcWifi`/`_plcDevices`/`_plcInfoError`/`_plcInfoLoading`，写 `GatewayInfoCache` 与会话注册表 | gw_snap.db（`PLC_DEVICES_DB` 的快照，网关侧，经 telnet 触发 TFTP 推送到手机缓存）· 下载快照并登记 `plcDbSnapshot`，解析经 `enrichPlcDevicesFromDb` 间接执行 |
| `loadPlcGatewayInfo`（修改） | PLC 网关信息加载的对外入口，函数体整体搬入新函数后改为一行委托：以 `loadPlcGatewayInternal(force, allowRetry = true)` 调用，从而获得「失败自动重试一次」能力，调用方式与参数含义不变 | `force: Boolean`（默认 false；true 强制刷新忽略缓存） | 无显式返回（表达式委托给 `loadPlcGatewayInternal`）；副作用同 `loadPlcGatewayInternal`：拉取并解析网关信息、必要时自动重试、更新各状态流与缓存 | — |

<a id="commit-089"></a>

### 89. `ceb64eb` fix: 路由器查询移入 IO 线程修复主线程网络崩溃

**时间**：2026-12-13 10:00:34 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+144 / −7 行

#### 89.1 提交更改描述

本次提交接入小米路由器 Web API 客户端并修复其在主线程执行网络请求导致的 `NetworkOnMainThreadException` 崩溃：新增 `MiWifiClient`（针对 BE3600 等 newEncryptMode=1 机型，登录算法来自网页 JS——`SHA256(nonce + SHA256(密码 + 固定key))`，登录成功返回 stok token，后续接口走 `/cgi-bin/luci/;stok={token}/` 路径），设备扫描流程（`startScan`）在扫完网段后用 `withContext(Dispatchers.IO)` 把路由器查询（用本机 IP 推导网关地址 `x.x.x.1`，以内置密码登录并拉取设备列表）移入 IO 线程，再把列表交给 `LanScanner.enrichWithRouterInfo` 按 IP 补全扫描设备的 MAC 与连接方式（有线/2.4G/5G，弥补 Android 10+ 读不到 ARP 表的问题）；设备卡片（`DeviceCard`）在 MAC 旁渲染连接方式标签。路由器登录失败或列表为空时静默跳过，不影响原有扫描。共新增 8 个函数、修改 2 个函数，无删除函数。

#### 89.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `net/router/MiWifiClient.kt` | 97 | 0 |
| 修改 | `net/scan/LanScanner.kt` | 14 | 0 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 16 | 7 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 17 | 0 |

#### 89.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `sha256hex` | `net/router/MiWifiClient.kt:23` |
| 新增 | `httpGet` | `net/router/MiWifiClient.kt:28` |
| 新增 | `httpPost` | `net/router/MiWifiClient.kt:39` |
| 新增 | `login` | `net/router/MiWifiClient.kt:57` |
| 新增 | `deviceList` | `net/router/MiWifiClient.kt:71` |
| 新增 | `typeLabel` | `net/router/MiWifiClient.kt:88` |
| 新增 | `randomMac` | `net/router/MiWifiClient.kt:95` |
| 新增 | `enrichWithRouterInfo` | `net/scan/LanScanner.kt:155` |
| 修改 | `DeviceCard` | `ui/gateway/GatewayScreen.kt:100` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:37` |

#### 89.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增 `object MiWifiClient`（`net/router/MiWifiClient.kt`，小米路由器 Web API 客户端）及其私有常量 `KEY`（固件固定 key `a2ffa5c9be07488bbb04a3a47d3c5f6a`）与数据类 `RouterDevice`（`mac`/`ip`/`name`/`type`，type 0=有线 1=2.4G 2=5G 为小米 API 语义）。
- `ScannedDevice` 新增可空属性 `connType`（「有线 / 2.4G / 5G」，由路由器 API 补充），并在 `LanScanner` 中配套新增 `enrichWithRouterInfo` 的注释。
- `GatewayViewModel` 新增 `Dispatchers`/`withContext` 导入；新文件 `MiWifiClient.kt` 的包声明、`JSONObject`/`HttpURLConnection`/`URL` 导入及各函数 KDoc 注释。

#### 89.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `sha256hex`（新增） | 计算字符串的 SHA-256 摘要并转成小写十六进制文本，用于小米路由器登录密码哈希（`nonce + SHA256(密码 + KEY)` 两级哈希） | `s: String`（待摘要的文本，如拼接后的密码串） | 返回 64 位十六进制摘要字符串 `String` | — |
| `httpGet`（新增） | 发起简单 HTTP GET 请求：连接/读取超时 5 秒/8 秒，带 `User-Agent: Mozilla/5.0`，读取响应体后断开连接；阻塞式调用，需在 IO 线程使用 | `url: String`（完整请求 URL） | 返回响应体文本 `String` | — |
| `httpPost`（新增） | 发起简单 HTTP POST 表单请求：`Content-Type: application/x-www-form-urlencoded`，连接/读取超时 5 秒/8 秒，写出表单体、读取响应体后断开；阻塞式调用，需在 IO 线程使用 | `url: String`（请求 URL）、`form: String`（URL 编码后的表单体，如登录的 username/password/nonce） | 返回响应体文本 `String` | — |
| `login`（新增） | 登录小米路由器 Web API：生成 `0_<随机MAC>_<秒级时间戳>_<0-9999随机数>` 格式 nonce，按网页 JS 算法计算密码哈希后 POST `/cgi-bin/luci/api/xqsystem/login`，响应 `code` 为 0 时取 `token`；阻塞式网络调用，须在 IO 线程执行 | `routerIp: String`（路由器地址，通常为网段 `.1`）、`password: String`（路由器管理密码）；内部使用常量 `KEY` | 返回 stok token `String?`（失败、异常或 code 非 0 时为 null）；副作用：向路由器发起 HTTP 登录请求 | — |
| `deviceList`（新增） | 拉取路由器下的设备列表：GET `/cgi-bin/luci/;stok=$token/api/misystem/devicelist`，解析响应 `list` 数组为 `RouterDevice` 列表（MAC 大写、IP、名称、连接类型），解析失败返回空列表；阻塞式网络调用 | `routerIp: String`（路由器地址）、`token: String`（`login` 返回的 stok token，拼入 URL 路径） | 返回 `List<RouterDevice>`（每项含 mac/ip/name/type） | — |
| `typeLabel`（新增） | 把小米 API 的设备连接类型数字映射为中文标签：0→「有线」、1→「2.4G」、2→「5G」、其他→空字符串 | `type: Int`（小米 API 的连接类型编码，来自 `RouterDevice.type`） | 返回连接方式文本 `String` | — |
| `randomMac`（新增） | 生成随机 MAC 格式字符串：6 个 0-255 随机字节按 `%02x` 两位十六进制用冒号连接，用作登录 nonce 中可为任意 MAC 格式的 deviceId 段 | 无参 | 返回形如 `xx:xx:xx:xx:xx:xx` 的随机 MAC 字符串 `String` | — |
| `enrichWithRouterInfo`（新增） | 用路由器设备列表补全已扫描设备的 MAC 与连接方式：按 IP 匹配映射表，未匹配的设备保持不变，匹配到的设备以 `copy` 更新 `mac`（未有时取路由器 MAC 大写）与 `connType`（空则置 null）；映射表为空时直接返回 | `routerDevices: Map<String, Pair<String, String>>`（IP 到「MAC、连接方式文本」的映射，来自路由器 API 设备列表）；读取成员 `_devices` 当前设备列表 | 无返回值；副作用：更新 `_devices` 状态流中各设备的 `mac`/`connType`（驱动设备卡片显示） | — |
| `DeviceCard`（修改） | 扫描结果设备卡片增加连接方式展示：MAC 行改为 `Row` 布局，在 MAC 文本旁追加渲染 `device.connType`（有则显示「有线/2.4G/5G」标签，tertiary 颜色），其余连接状态、端口、点击连接逻辑不变 | `device: ScannedDevice`（含 `ip`/`openPorts`/`mac`/`connType` 等；另读取 `GatewaySessionRegistry` 的 `sessions`/`macs`/`clientIds`） | 无返回；渲染设备卡片：IP、设备类型、开放端口 Chip、MAC 与连接方式行、连接状态文案 | — |
| `startScan`（修改） | 局域网扫描流程末尾新增路由器 API 补全：在 `withContext(Dispatchers.IO)` 中以本机网段 `.1` 为路由器地址调 `MiWifiClient.login`（内置密码），成功则 `deviceList` 拉取设备列表（登录失败直接返回空列表避免崩溃），再把 IP→（MAC、连接方式标签）映射交给 `scanner.enrichWithRouterInfo`；网络请求全部移入 IO 线程修复主线程 `NetworkOnMainThreadException` | 无参；读取 `_localIp`（推导路由器地址）、`scanner`/`discovery` 成员；路由器管理密码为内置值 `wxjy8888` | 无返回值；副作用：启动网段扫描与 UDP 心跳监听、登记 MQTT broker、向路由器发起 HTTP 登录与设备列表查询，经 `enrichWithRouterInfo` 更新设备 MAC/连接方式 | — |

<a id="commit-090"></a>

### 90. `f4fbf20` feat: 小米路由器 API 客户端（实测协议）接入设备扫描

**时间**：2026-12-13 10:04:24 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+24 / −32 行

#### 90.1 提交更改描述

本次提交按真机实测结果修正小米路由器 Web API 客户端（登录协议来自网页 JS 逆向验证：`SHA256(nonce + SHA256(密码 + key))`，POST 必须用 urlencode 表单，JSON body 会被服务器判 `Invalid token`）：把原来分开的 `httpGet`/`httpPost` 合并为一个 `http` 函数（`form` 参数为空即 GET，统一带上 `Referer: http://<路由器IP>/cgi-bin/luci/web` 请求头），`login` 的表单字段改用 `URLEncoder` 逐段编码、nonce 中的设备段从随机 MAC 改为固定常量 `DEVICE_ID`（任意 MAC 格式即可），`login` 与 `deviceList` 在请求前先把路由器地址写入新增的 `@Volatile` 成员 `routerIpHost` 供 `http` 拼 Referer；删除不再使用的 `randomMac`。对使用者的可见效果是路由器登录和设备列表拉取在真机上稳定可用，扫描后仍按 IP 补全设备 MAC 与连接方式（有线/2.4G/5G）。共新增 1 个函数、删除 3 个函数、修改 2 个函数。

#### 90.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/router/MiWifiClient.kt` | 24 | 32 |

#### 90.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `http` | `net/router/MiWifiClient.kt:30` |
| 删除 | `httpGet` | `net/router/MiWifiClient.kt:28`（父提交行号） |
| 删除 | `httpPost` | `net/router/MiWifiClient.kt:39`（父提交行号） |
| 删除 | `randomMac` | `net/router/MiWifiClient.kt:95`（父提交行号） |
| 修改 | `login` | `net/router/MiWifiClient.kt:49` |
| 修改 | `deviceList` | `net/router/MiWifiClient.kt:65` |

#### 90.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增常量 `DEVICE_ID`（`"18:cc:18:2b:e7:29"`，登录 nonce 用的固定 MAC 格式设备标识，取代上版的随机生成）。
- 新增成员 `routerIpHost`（`@Volatile private var`，保存当前路由器地址，供 `http` 拼接 `Referer` 请求头）。
- 文件头 KDoc 更新（「BE3600 等机型实测可用」「POST 为 urlencode 表单（JSON body 会被服务器判 Invalid token）」）、新增 `URLEncoder` 导入；`RouterDevice.type` 与 `login`/`typeLabel` 的注释文字微调。

#### 90.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `http`（新增） | 统一的阻塞式 HTTP 请求函数：`form` 为 null 时发 GET，否则发 POST urlencode 表单（`Content-Type: application/x-www-form-urlencoded`），统一带 `Referer: http://$routerIpHost/cgi-bin/luci/web` 请求头，连接/读取超时 5 秒/8 秒，读取响应体后断开；须在 IO 线程调用 | `url: String`（请求 URL）、`form: String?`（默认 null；POST 时的 urlencode 表单体） | 返回响应体文本 `String` | — |
| `httpGet`（删除） | 原独立 GET 请求函数：设置 GET 方法、连接/读取超时 5 秒/8 秒、`User-Agent: Mozilla/5.0`，读取响应体后断开连接 | `url: String`（完整请求 URL） | 返回响应体文本 `String` | — |
| `httpPost`（删除） | 原独立 POST 表单请求函数：设置 POST、`doOutput`、`Content-Type: application/x-www-form-urlencoded`、`User-Agent: Mozilla/5.0`、超时 5 秒/8 秒，写出表单体后读取响应体并断开 | `url: String`（请求 URL）、`form: String`（表单体） | 返回响应体文本 `String` | — |
| `randomMac`（删除） | 原随机 MAC 生成函数：取 6 个 0-255 随机字节按 `%02x` 两位十六进制用冒号拼接，用于登录 nonce 的设备段 | 无参 | 返回形如 `xx:xx:xx:xx:xx:xx` 的随机 MAC 字符串 `String` | — |
| `login`（修改） | 登录小米路由器（实测协议）：先把 `routerIp` 存入 `routerIpHost`，用固定 `DEVICE_ID` 拼 nonce（`0_<DEVICE_ID>_<秒级时间戳>_<0-9999随机数>`），密码按 `SHA256(nonce + SHA256(密码 + KEY))` 哈希，表单各字段经 `URLEncoder` 编码后 POST `/cgi-bin/luci/api/xqsystem/login`，`code` 为 0 时返回 `token` | `routerIp: String`（路由器地址，通常为网段 `.1`）、`password: String`（路由器管理密码）；内部使用常量 `KEY`/`DEVICE_ID` | 返回 stok token `String?`（失败、异常或 code 非 0 时为 null）；副作用：向路由器发起 HTTP 登录请求并记录 `routerIpHost` | — |
| `deviceList`（修改） | 拉取路由器设备列表（实测协议）：先把 `routerIp` 存入 `routerIpHost`，改用合并后的 `http` GET `/cgi-bin/luci/;stok=$token/api/misystem/devicelist`（带实测必需的 Referer 头），解析 `list` 数组为 `RouterDevice` 列表（MAC 大写、IP、名称、连接类型），解析失败返回空列表 | `routerIp: String`（路由器地址）、`token: String`（`login` 返回的 stok token，拼入 URL 路径） | 返回 `List<RouterDevice>`（每项含 mac/ip/name/type） | — |

<a id="commit-091"></a>

### 91. `9645619` debug: MiWifiClient 加登录/设备列表日志定位 enrich 未触发问题

**时间**：2026-12-13 10:08:48 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −0 行

#### 91.1 提交更改描述

此前扫描页已能用 zigbee 网关的 UDP 心跳补全并显示设备 MAC，但小米路由器 API 的调用路径疑似没有执行（看不到任何日志），需要定位 `startScan` 到路由器信息补全（enrich）的调用链是否走通。本次提交仅在 `MiWifiClient` 的 `login` 与 `deviceList` 两个函数中各新增一行 `android.util.Log.i`，分别输出登录响应的前 150 个字符和设备列表响应的前 200 个字符，用于确认这两条 HTTP 请求是否真正发出、路由器返回了什么。属于纯调试性改动，不改变任何功能逻辑。

#### 91.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/router/MiWifiClient.kt` | 2 | 0 |

#### 91.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `login` | `net/router/MiWifiClient.kt:49` |
| 修改 | `deviceList` | `net/router/MiWifiClient.kt:66` |

#### 91.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 91.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `login`（修改） | 登录小米路由器换取 stok token：构造 nonce 并按 SHA256(nonce + SHA256(密码+固定key)) 算密码哈希，POST urlencode 表单到 `/cgi-bin/luci/api/xqsystem/login`；本次在收到响应后新增 Info 日志输出响应前 150 字符，便于确认登录请求是否真正执行及返回内容 | routerIp（路由器管理 IP，扫描页按本机网段推导的 .1 地址）；password（路由器管理密码） | 成功返回 token `String?`，code 非 0 或异常时返回 null；副作用：发起 HTTP 登录请求，并以 `MiWifiClient` 为 tag 写登录响应前 150 字符的日志 | — |
| `deviceList`（修改） | 调用小米路由器 `misystem/devicelist` 接口拉取在线设备并逐项解析（MAC 大写、过滤空白 MAC）为 `RouterDevice` 列表；本次新增 Info 日志输出响应前 200 字符，用于确认该 API 路径是否被执行（定位 enrich 未触发问题） | routerIp（路由器管理 IP）；token（`login` 返回的 stok） | 返回设备列表 `List<RouterDevice>`（解析失败返回空列表）；副作用：发起 HTTP GET 请求，并以 `MiWifiClient` 为 tag 写响应前 200 字符的日志 | — |

<a id="commit-092"></a>

### 92. `ba4320d` feat: 扫描页点击路由器卡片弹出设备列表（小米路由器 API + 密码提示输入）

**时间**：2026-12-13 10:15:07 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+134 / −5 行

#### 92.1 提交更改描述

扫描页此前点击任何设备卡片都会尝试连接网关；本次为小米路由器增加了查看其下挂设备的能力：`DeviceCard` 点击时若识别为路由器则触发回调，在扫描页弹出 `RouterDeviceListDialog` 弹窗。弹窗用路由器 IP（本机网段的 `.1` 地址）自动调用小米路由器 `misystem/devicelist?mlo=1` 接口拉取设备列表（先 `login` 登录取 stok），成功后逐行展示设备名称与 MAC · IP · 连接方式（有线/2.4G/5G）；登录失败时显示错误并提供管理密码输入框重试。配套在 `SettingsRepository` 增加 `router_password` 的持久化读写（默认密码 `wxjy8888`），为后续自动登录做准备。`GatewayScreen` 负责弹窗开关状态与提示文案更新，其余扫描/连接逻辑不变。

#### 92.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `data/SettingsRepository.kt` | 5 | 0 |
| 修改 | `net/router/MiWifiClient.kt` | 1 | 1 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 128 | 4 |

#### 92.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `routerPassword` | `data/SettingsRepository.kt:165` |
| 新增 | `setRouterPassword` | `data/SettingsRepository.kt:175` |
| 新增 | `RouterDeviceListDialog` | `ui/gateway/GatewayScreen.kt:116` |
| 新增 | `tryLogin` | `ui/gateway/GatewayScreen.kt:136` |
| 修改 | `deviceList` | `net/router/MiWifiClient.kt:66` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |
| 修改 | `DeviceCard` | `ui/gateway/GatewayScreen.kt:220` |

#### 92.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `ROUTER_PASSWORD`（`SettingsRepository.Keys` 内，`stringPreferencesKey("router_password")`），用于 DataStore 持久化路由器管理密码。
- 非函数范围改动：`GatewayScreen.kt` 文件级新增 `AlertDialog`/`OutlinedTextField`/`mutableStateOf`/`setValue`/`MiWifiClient`/`launch`/`withContext` 等 import，并为弹窗新增 KDoc 注释。

#### 92.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `routerPassword`（新增） | 读取 DataStore 中保存的路由器管理密码，为空时回退默认值 `wxjy8888`，以流形式供自动登录使用 | 无参；读取 DataStore `Keys.ROUTER_PASSWORD`（`router_password` 键） | 返回密码流 `Flow<String>`（未保存或为空时发默认值 wxjy8888） | — |
| `setRouterPassword`（新增） | 把传入的路由器管理密码写入 DataStore 的 `router_password` 键，供后续弹窗/自动登录免输密码 | pwd（路由器管理密码明文，来自用户输入） | 无常规返回值（返回 DataStore edit 任务）；副作用：持久化路由器管理密码 | — |
| `RouterDeviceListDialog`（新增） | 路由器设备列表弹窗：默认预填密码并自动登录小米路由器，成功后展示在线设备（名称 + MAC · IP · 连接方式），登录失败显示错误并提供密码输入框重试，「关闭」按钮退出 | routerIp（路由器 IP，本机网段的 .1 地址）；onDismiss（关闭弹窗回调） | 无返回；渲染 AlertDialog（密码输入、登录按钮、设备列表、错误文案）；副作用：IO 线程调用 `MiWifiClient.login`/`deviceList` 拉取数据，更新 devices/needLogin/busy/error 状态 | — |
| `tryLogin`（新增） | 弹窗内局部登录函数：置 busy 并清空 error，在 IO 线程用密码框当前密码登录路由器，成功则拉取设备列表写入 devices 并隐藏登录区，失败把异常信息写入 error | 无参；读取闭包内 password、routerIp 状态与协程 scope | 无返回值；副作用：发起路由器 HTTP 登录与设备列表请求，更新 devices/needLogin/error/busy 状态 | — |
| `deviceList`（修改） | 拉取小米路由器设备列表：请求 URL 由 `.../misystem/devicelist` 改为追加 `?mlo=1` 参数，解析逻辑（MAC 大写、过滤空白）不变 | routerIp（路由器管理 IP）；token（`login` 返回的 stok） | 返回 `List<RouterDevice>`（解析失败返回空列表）；副作用：发起 HTTP GET 请求并写响应日志 | — |
| `GatewayScreen`（修改） | 扫描页接入路由器弹窗：新增 `showRouterDialog` 状态与 routerIp（本机 IP 去末段 + ".1"），把 onRouterList 回调传给 DeviceCard，弹窗开关条件渲染，提示文案补充「小米路由器点击可查看其设备列表」 | vm（GatewayViewModel，默认经 Factory 创建） | 无返回；渲染扫描页（本机 IP、扫描按钮、进度条、设备卡片列表、提示文案）及条件渲染 `RouterDeviceListDialog` | — |
| `DeviceCard`（修改） | 设备卡片点击行为分流：签名新增 onRouterList 回调（默认空实现），点击时若 device.isRouter 则触发 onRouterList 打开设备列表弹窗，否则照旧 `DeviceConnector.connect` 连接网关；状态提示行新增路由器分支「点击查看设备列表 →」 | device（扫描到的 ScannedDevice）；onRouterList（点击路由器卡片时的回调） | 无返回；渲染设备卡片（IP、类型、端口 chip、MAC/连接方式、状态提示），订阅 `GatewaySessionRegistry` 的 sessions/clientIds/macs | — |

<a id="commit-093"></a>

### 93. `f1f271d` fix: 路由器请求 header 在写 body 前设置（修复请求提交后设头异常）；移除调试日志

**时间**：2026-12-13 10:22:05 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+10 / −5 行

#### 93.1 提交更改描述

修复小米路由器 HTTP 请求的一个时序 bug：`HttpURLConnection` 的 header 必须在写表单 body（即请求提交）之前设置，原 `http` 函数却把 `Referer` 等 header 的设置放在写 body 之后，请求提交后再设头会抛异常，导致路由器 API 调用失败。本次把连接/读取超时（5 秒/8 秒）与 `User-Agent`、`Referer` 的设置全部前移到写 body 之前并新增 `User-Agent`；`login` 还在登录前先 GET `/cgi-bin/luci/web` 页面种下会话 cookie（服务器校验需要）。同时移除上一提交（091）在 `login`/`deviceList` 中加入的调试日志。对使用者的可见效果是路由器登录与设备列表拉取恢复正常。

#### 93.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/router/MiWifiClient.kt` | 10 | 5 |

#### 93.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `http` | `net/router/MiWifiClient.kt:30` |
| 修改 | `login` | `net/router/MiWifiClient.kt:51` |
| 修改 | `deviceList` | `net/router/MiWifiClient.kt:72` |

#### 93.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 93.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `http`（修改） | `MiWifiClient` 发起路由器 HTTP 请求的基础函数：把 connectTimeout(5 秒)/readTimeout(8 秒) 与 `User-Agent: Mozilla/5.0`、`Referer` 等 header 设置移到写表单 body（请求提交）之前并新增 `User-Agent`，修复请求提交后才设头导致的异常；`form` 非空时以 POST 写 urlencode 表单，读响应文本后 `disconnect` 返回 | url（请求地址）；form（urlencode 表单字符串，null 表示 GET 请求） | 返回响应体文本 `String`；副作用：向路由器发起 HTTP 请求 | — |
| `login`（修改） | 登录小米路由器：在构造表单前先用 runCatching 包裹 GET `http://$routerIp/cgi-bin/luci/web` 页面种下会话 cookie（服务器校验需要），再按原 nonce/SHA256 算法 POST 登录取 stok；同时删除上一提交新增的响应日志 | routerIp（路由器管理 IP）；password（路由器管理密码） | 成功返回 stok token `String?`，code 非 0、token 为空或异常时返回 null；副作用：先 GET web 页再 POST 登录接口两次 HTTP 请求 | — |
| `deviceList`（修改） | 拉取小米路由器 `misystem/devicelist?mlo=1` 设备列表并解析为 `RouterDevice` 列表；本次仅删除上一提交新增的响应日志行，请求与解析逻辑不变 | routerIp（路由器管理 IP）；token（`login` 返回的 stok） | 返回 `List<RouterDevice>`（解析失败返回空列表）；副作用：发起 HTTP GET 请求 | — |

## 四、2026-12-14（46 个提交）

<a id="commit-094"></a>

### 94. `7fb5e6d` feat: v0.2.0 路由器设备列表页 + hub MQTT 常驻连接 + PLC 升级补 clientId

**时间**：2026-12-14 12:00:45 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：14 个文件，+560 / −185 行

#### 94.1 提交更改描述

v0.2.0 版本提交（`versionCode` 2、`versionName` 0.2.0），围绕路由器设备列表、hub MQTT 常驻连接和 PLC 升级做了三项主线改动。其一，路由器设备列表从扫描页弹窗改为独立页面：新增 `RouterDevicesScreen`（卡片式列表，含 MAC、连接方式徽章、本机标记）并注册 `router_devices?ip={ip}` 导航路由，`MiWifiClient` 随之重构——登录 token 缓存到内存（`devicesWithCache` 优先复用、失效再登录）、设备解析拆出 `parseDevices`（ip 字段按 JSON 数组解析为多 IP、type 数值在解析阶段转为连接方式文本）、新增按 MAC 前缀识别现场设备类型的 `deviceTypeOfMac`（3.5寸屏/PLC 有线/PLC 无线/zigbee 中枢），旧的 `deviceList`/`typeLabel` 与弹窗随之删除。其二，新增 `HubMqttConnection` 单例维护与 zigbee 中枢网关 broker(:1883) 的常驻 MQTT 连接：扫描发现 zigbee 网关后自动连 SSH + MQTT，命令直连下发（`CommandScreen.send`）与 OTA（`OtaUpgradeDialog.send`）都改为复用这条连接，不再每次发送重连，broker IP 兜底值也由固定 `192.168.31.201` 改为按手机当前网段推导 + `.201`。其三，PLC 升级补 clientId：`LanScanner.enrichWithRouterInfo` 把路由器拉到的 PLC 有线 MAC（4C5A00 开头，即 mqtt.info 的 clientId）登记为所有 PLC 中枢网关 IP 的 MQTT clientId，解决升级命令缺 clientId 的问题；PLC 详情页的固件升级入口也不再等待网关信息（TFTP）加载完成，MAC/model/version 直接取 UDP 心跳注册表并回退默认值。此外路由器默认管理密码由 `wxjy8888` 改为 `12345678`，并新增网关本地升级操作手册文档。

#### 94.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 2 | 2 |
| 修改 | `data/SettingsRepository.kt` | 1 | 1 |
| 新增 | `net/gateway/HubMqttConnection.kt` | 20 | 0 |
| 修改 | `net/router/MiWifiClient.kt` | 59 | 26 |
| 修改 | `net/scan/LanScanner.kt` | 16 | 0 |
| 修改 | `ui/command/CommandScreen.kt` | 7 | 9 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 30 | 20 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 2 | 112 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 19 | 5 |
| 修改 | `ui/gateway/OtaUpgradeDialog.kt` | 6 | 9 |
| 修改 | `ui/navigation/AppNavHost.kt` | 15 | 1 |
| 新增 | `ui/router/RouterDevicesScreen.kt` | 218 | 0 |
| 新增 | `docs/网关本地升级操作手册.docx` | 二进制 | 二进制 |
| 新增 | `docs/网关本地升级操作手册.md` | 165 | 0 |

#### 94.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `ensure` | `net/gateway/HubMqttConnection.kt:16` |
| 新增 | `cachedToken` | `net/router/MiWifiClient.kt:27` |
| 新增 | `deviceTypeOfMac` | `net/router/MiWifiClient.kt:30` |
| 新增 | `devicesWithCache` | `net/router/MiWifiClient.kt:93` |
| 新增 | `parseDevices` | `net/router/MiWifiClient.kt:101` |
| 新增 | `RouterDevicesScreen` | `ui/router/RouterDevicesScreen.kt:44` |
| 新增 | `load` | `ui/router/RouterDevicesScreen.kt:61` |
| 新增 | `RouterDeviceCard` | `ui/router/RouterDevicesScreen.kt:176` |
| 删除 | `deviceList` | `net/router/MiWifiClient.kt:72`（父提交行号） |
| 删除 | `typeLabel` | `net/router/MiWifiClient.kt:90`（父提交行号） |
| 删除 | `RouterDeviceListDialog` | `ui/gateway/GatewayScreen.kt:116`（父提交行号） |
| 删除 | `tryLogin` | `ui/gateway/GatewayScreen.kt:136`（父提交行号） |
| 修改 | `routerPassword` | `data/SettingsRepository.kt:165` |
| 修改 | `http` | `net/router/MiWifiClient.kt:46` |
| 修改 | `login` | `net/router/MiWifiClient.kt:66` |
| 修改 | `enrichWithRouterInfo` | `net/scan/LanScanner.kt:155` |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `send` | `ui/command/CommandScreen.kt:340` |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:961` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:38` |
| 修改 | `OtaUpgradeDialog` | `ui/gateway/OtaUpgradeDialog.kt:60` |
| 修改 | `send` | `ui/gateway/OtaUpgradeDialog.kt:118` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:70` |

#### 94.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增类型 `HubMqttConnection`（object，`net/gateway/HubMqttConnection.kt`）：App 与 zigbee 中枢网关 broker(:1883) 的全局常驻 MQTT 连接，命令直连下发与 OTA 共用，含成员 `wrapper`（共用 `MqttClientWrapper`）与 `hubIp`。
- `MiWifiClient.RouterDevice` 数据类字段调整：`ip: String` 改为 `ips: List<String>`（ip 字段为 JSON 数组，解析出全部真实 IP），`type: Int` 改为 `conn: String`（连接方式文本）；新增成员 `tokens`（routerIp → stok 缓存）与 `routerIpRef`（替换原 `routerIpHost`），`login` 成功后把 token 写入缓存。
- 非 Kotlin 文件：`app/build.gradle.kts` 版本号 versionCode 1→2、versionName "0.1.0"→"0.2.0"；新增 `docs/网关本地升级操作手册.docx`（二进制文档）与 `docs/网关本地升级操作手册.md`（165 行文本，zigbee/PLC 中枢网关免云端的本地固件升级操作步骤，含截图占位）两个独立文件。

#### 94.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ensure`（新增） | 确保与指定 IP 的 zigbee 中枢网关 broker(:1883) 建立常驻 MQTT 连接：记录 hubIp，若全局 wrapper 已连接直接复用，否则连接并等待结果，供命令下发与 OTA 共用 | ip（中枢网关 IP，来自扫描结果或按本机网段兜底推导） | 连接成功返回共用 `MqttClientWrapper?`，失败返回 null；副作用：建立/复用全局 MQTT 连接，更新 `hubIp` 成员 | — |
| `cachedToken`（新增） | 返回内存 `tokens` 缓存中该路由器 IP 对应的 stok token，未登录过返回 null，供拉取设备列表时优先免登录复用 | routerIp（路由器管理 IP） | 返回缓存 token `String?`（无缓存时 null） | — |
| `deviceTypeOfMac`（新增） | 按 MAC 前六位识别现场已知设备类型：2C572C=3.5寸屏、4C5A00=PLC中枢网关(有线)、1020BA=PLC中枢网关(无线)、C49894=zigbee中枢网关，其余返回空串 | mac（设备 MAC，可含冒号，内部去冒号大写后取前 6 位） | 返回设备类型文本 `String`（未识别为空串） | — |
| `devicesWithCache`（新增） | 用缓存 token 请求小米路由器 `misystem/devicelist?mlo=1` 并解析为设备列表；无缓存 token、请求失败或列表为空时返回 null 表示需重新登录 | routerIp（路由器管理 IP） | 返回 `List<RouterDevice>?`（成功为非空列表，未登录/失败/空为 null）；副作用：发起 HTTP GET 请求 | — |
| `parseDevices`（新增） | 解析 devicelist 响应 JSON：逐项取大写 MAC，把 ip 字段（JSON 数组，每项含真实 IP）解析为 IP 列表（兼容纯字符串），type 数值映射连接方式文本（0=有线、1=2.4G、2=5G），name 为空时以 MAC 代替，组装 `RouterDevice` 列表 | resp（devicelist 接口返回的 JSON 文本） | 返回 `List<RouterDevice>`（解析失败返回空列表） | — |
| `RouterDevicesScreen`（新增） | 路由器设备列表独立页面：进入时用保存的管理密码自动登录（缓存 token 优先），成功展示按「本机→已知类型→其他」排序的设备卡片并显示在线台数，登录失效弹出密码输入卡片重试，并提供刷新按钮重新加载 | routerIp（路由器 IP，导航路由参数） | 无返回；渲染页面（标题与在线台数、刷新按钮、进度条、登录卡片或设备列表、错误文案）；副作用：IO 线程登录/拉取路由器 API，登录成功把密码经 `setRouterPassword` 持久化 | — |
| `load`（新增） | 页面内加载函数：IO 线程先用缓存 token 拉设备列表，失败且传入密码非空则登录（成功后记住密码）再拉一次；拿到列表按「本机 IP→已知类型→其他」排序写入 devices，拿不到置 needLogin 弹密码输入，异常写入 error | withPassword（重试用的管理密码，null 或空串表示只依赖缓存 token） | 无返回值；副作用：路由器 HTTP 请求、`settings.setRouterPassword` 持久化密码，更新 devices/needLogin/busy/error/loaded 状态 | — |
| `RouterDeviceCard`（新增） | 渲染单台路由器设备的卡片：设备 IP 与手机本机 IP 相同则在名称后标注「（本机）」，按 MAC 前缀识别的设备类型与连接方式（有线/2.4G/5G）显示为徽章，下方等宽字体展示 MAC 与 IP 列表 | d（RouterDevice，含 mac/ips/name/conn） | 无返回；渲染卡片（名称与本机标记、类型/连接方式 AssistChip、MAC、IP 列表） | — |
| `deviceList`（删除） | 旧版设备列表函数：用传入 token 直接 GET `misystem/devicelist?mlo=1` 并解析为 `RouterDevice(mac, ip, name, type)` 列表（ip 为单字符串、type 为数值），被「token 缓存 + 多 IP 解析」的 `devicesWithCache` 与 `parseDevices` 组合取代 | routerIp（路由器管理 IP）；token（stok） | 返回 `List<RouterDevice>`（解析失败为空列表）；副作用：发起 HTTP GET 请求 | — |
| `typeLabel`（删除） | 旧的连接类型数值到文本的映射（0=有线、1=2.4G、2=5G、其他空串），该映射已移入 `parseDevices` 解析阶段，不再单独暴露 | type（小米 API 的连接类型数值） | 返回连接方式文本 `String` | — |
| `RouterDeviceListDialog`（删除） | 旧的扫描页路由器设备列表弹窗：预填默认密码自动登录，成功后在 AlertDialog 内列出设备（名称 + MAC · IP · 连接方式），失败提供密码输入重试；本次连同弹窗开关状态一起从 GatewayScreen 移除，由独立页面 `RouterDevicesScreen` 取代 | routerIp（路由器 IP）；onDismiss（关闭回调） | 无返回；渲染 AlertDialog；副作用：IO 线程登录并拉取设备列表，更新弹窗状态 | — |
| `tryLogin`（删除） | 上述弹窗内的登录重试局部函数：置 busy，IO 线程 login 后 deviceList 拉列表，成功写入 devices 并隐藏登录区，失败把异常写入 error；随弹窗删除，由 `RouterDevicesScreen` 的 `load` 取代 | 无参；读取闭包内 password、routerIp 状态 | 无返回值；副作用：HTTP 登录与拉取设备列表，更新 devices/needLogin/error/busy 状态 | — |
| `routerPassword`（修改） | 读取 DataStore 中保存的路由器管理密码的流程不变，仅默认密码回退值由 `wxjy8888` 改为 `12345678` | 无参；读取 DataStore `Keys.ROUTER_PASSWORD`（`router_password` 键） | 返回密码流 `Flow<String>`（未保存或为空时发默认值 12345678） | — |
| `http`（修改） | `MiWifiClient` 发起路由器 HTTP 请求的基础函数：超时与 `User-Agent`/`Referer` 等 header 在写表单 body（请求提交）之前设置，`form` 非空时以 POST 写 urlencode 表单，读响应文本后 `disconnect` 返回；本次 `Referer` 的主机地址改用更名后的成员 `routerIpRef`，并删除显式 `conn.doOutput = true`（写 `outputStream` 时隐式开启） | url（请求地址）；form（urlencode 表单字符串，null 表示 GET 请求） | 返回响应体文本 `String`；副作用：向路由器发起 HTTP 请求 | — |
| `login`（修改） | 登录成功拿到 stok 后写入 `tokens[routerIp]` 内存缓存再返回（记住登录状态）；成员 `routerIpHost` 更名 `routerIpRef`，表单拼接改用全限定 `java.net.URLEncoder`；种 cookie、nonce/SHA256 哈希算法不变 | routerIp（路由器管理 IP）；password（路由器管理密码） | 成功返回 stok token `String?`，code 非 0、token 为空或异常返回 null；副作用：先 GET web 页再 POST 登录接口，缓存 token | — |
| `enrichWithRouterInfo`（修改） | 在原有按 IP 补全扫描设备 MAC/连接方式的基础上，新增 PLC clientId 补齐：用 `deviceTypeOfMac` 找到 PLC中枢网关(有线) 的 MAC，把其去冒号大写形式（即 mqtt.info 的 clientId）登记为所有「PLC中枢网关」IP 的 MQTT clientId 并同时登记 MAC，使升级命令不再缺 clientId | routerDevices（IP → (MAC, 连接方式) 映射，来自路由器 devicelist） | 无返回值（Unit）；副作用：更新扫描设备列表状态，向 `GatewaySessionRegistry` 写入 clientId 与 MAC | — |
| `CommandScreen`（修改） | 命令下发页接入常驻连接：直连通道改用 `HubMqttConnection.ensure(ip)` 复用全局 MQTT 连接（不再每次新建 wrapper、connect 并轮询等待），broker IP 兜底由固定 192.168.31.201 改为按本机网段推导 + ".201"，成功文案带 broker 地址与 topic；命令生成与云端下发逻辑不变 | 无参；读取 `GatewaySessionRegistry` 的 clientIds/models/sessions 等状态 | 无返回；渲染命令下发页（命令/网关/设备下拉、参数输入、生成与发送按钮、MQTT 消息列表） | — |
| `send`（修改） | 命令直连下发：zigbee 中枢自身命令强制走云端（其固件只订阅云端 command/down）；其余经 `HubMqttConnection.ensure` 复用常驻连接发布到中枢 broker（兜底 IP 按本机网段 + ".201" 推导），成功提示带 broker 地址；云端通道 POST `{clientId, topic, message}` 逻辑不变 | 无参；读取页面 topic/payload/gwType/gwMac/channel 状态与 `GatewaySessionRegistry.sessions` | 无返回值；副作用：MQTT publish（qos 1）或 HTTPS POST 云端 `api/v2/mqtt/cmd/send`，更新 status 状态文案 | — |
| `PlcInfoTab`（修改） | PLC 详情信息页：固件升级入口改为独立卡片且不再等待网关信息（TFTP）加载——MAC 取 UDP 心跳注册表 clientIds，model 取 models 缺省 `zhiju.gateway.pp2`，版本取 versions 缺省已加载 info；MAC 未知时提示稍等心跳或刷新 | vm（GatewayDetailViewModel，当前 PLC 网关的详情 VM） | 无返回；渲染网关信息卡、固件升级入口卡、MQTT 连接信息卡、子设备卡片网格及升级弹窗 | — |
| `GatewayScreen`（修改） | 扫描页移除弹窗状态与 `RouterDeviceListDialog` 渲染，改为新增 `onOpenRouter: (String) -> Unit` 参数：点击路由器卡片时携带 routerIp（本机网段 .1）回调，由外部导航到路由器设备列表页 | onOpenRouter（打开路由器设备列表页的回调，参数为路由器 IP）；vm（GatewayViewModel，默认经 Factory 创建） | 无返回；渲染扫描页（本机 IP、扫描按钮、进度条、设备卡片列表、提示文案）；副作用：触发 onOpenRouter 页面导航 | — |
| `startScan`（修改） | 扫描流程增强：扫到 zigbee 中枢网关即自动 `DeviceConnector.connect`（SSH）并 `HubMqttConnection.ensure` 建立常驻 MQTT 连接；路由器补全改为先用缓存 token 的 `devicesWithCache`，失效再用 SettingsRepository 保存的密码自动登录（不再硬编码 wxjy8888），并把每台设备的全部 IP 逐一映射 (MAC, conn) 后交给 enrich 补全 | 无参；读取 `_localIp`（本机 IP）、scanner 扫描结果、discovery 心跳、SettingsRepository | 无返回值；副作用：启动扫描、建立 SSH/MQTT 连接、路由器 HTTP 请求、enrich 扫描设备列表、更新注册表 | — |
| `OtaUpgradeDialog`（修改） | OTA 升级弹窗：MQTT wrapper 改用全局常驻 `HubMqttConnection.wrapper`（扫描发现 zigbee 网关时已自动连上，发送直接复用），hub IP 兜底由固定 192.168.31.201 改为按本机网段推导 + ".201"；SAF 选文件复制到 OTA HTTP 根目录等逻辑不变 | targetMac/targetModel/parentMac/gatewayMac/gatewayModel/vendor/zigbeeProto/defaultVersion/defaultType（升级目标参数）；onDismiss（关闭回调） | 无返回；渲染升级弹窗（通道选择、固件文件选择与下载地址、版本/类型、发送按钮、状态文案），订阅常驻 wrapper 的连接状态 | — |
| `send`（修改） | OTA 命令发送：local 通道改用 `HubMqttConnection.ensure(hubIp)` 复用常驻连接发布（不再 wrapper.connect 后 8 秒轮询等待），hub IP 兜底按本机网段推导 + ".201"；云端通道 POST 到 `platform.ikingcity.com` 的 `api/v2/mqtt/cmd/send` 不变 | 无参；读取弹窗 fwUrl/targetMac/gatewayMac/gatewayModel/vendor/channel 等状态与 `GatewaySessionRegistry.sessions` | 无返回值；副作用：向 `command/down` topic MQTT publish OTA 命令（qos 1）或 HTTPS POST 云端 API，更新 status 文案 | — |
| `AppScaffold`（修改） | 导航骨架：给 `GatewayScreen` 传入 onOpenRouter 回调，点击路由器卡片导航到新路由 `router_devices?ip={ip}`，并注册该路由（StringType 参数）渲染 `RouterDevicesScreen`，把弹窗体验改为独立页面 | 无参 | 无返回；渲染抽屉、顶栏、底栏与 NavHost 各页面；副作用：点击路由器卡片时执行路由跳转 | — |

<a id="commit-095"></a>

### 95. `f5c771c` fix: zigbee 网关识别不依赖 8080 端口（SSH+MQTT 即判定）

**时间**：2026-12-14 12:49:26 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+2 / −1 行

#### 95.1 提交更改描述

网关类型此前按开放端口指纹判定，其中识别 zigbee 中枢网关要求同时开放 SSH(22)、网页(8080)、MQTT(1883) 三个端口；但部分 zigbee 网关的 8080 网页端口可能关闭，导致这类网关被误判为 `GENERIC`。本次提交把 zigbee 的判定条件放宽为「22 + 1883 即可」，不再依赖 8080 端口；PLC（23+1883）与 GENERIC 的判定分支保持不变。仅修改 `GatewayDiscovery.kt` 中 `gwTypeOfPorts` 一个函数，并在分支前补充了说明注释；对使用者的可见效果是端口扫描发现的 zigbee 网关在 8080 关闭时也能正确归类。另外本次提交还附带了打包产物 APK。

#### 95.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/scan/GatewayDiscovery.kt` | 2 | 1 |
| 新增 | `docs/调试助手_v0.2.0.apk` | 二进制 | 二进制 |

#### 95.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `gwTypeOfPorts` | `net/scan/GatewayDiscovery.kt:16` |

#### 95.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增二进制文件 `docs/调试助手_v0.2.0.apk`（应用打包产物，无文本 diff）。

#### 95.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `gwTypeOfPorts`（修改） | 按网关开放端口集合判定网关类型：zigbee 中枢网关不再要求 8080 网页端口开放，仅凭 SSH(22)+MQTT(1883) 即判定为 `ZIGBEE`；其余依次按 Telnet(23)+1883 判 `PLC`、仅 22 或仅 23 或都不满足判 `GENERIC` | `ports`：`Set<Int>`，扫描/心跳发现的网关开放端口号集合 | 返回 `GwType` 枚举（`ZIGBEE`/`PLC`/`GENERIC`），供发现流程给网关分类打标 | — |

<a id="commit-096"></a>

### 96. `1b4ddf5` feat: IPK 传输/安装拆分为两步 + SCP 看门狗超时 + 安装后删除远端 ipk

**时间**：2026-12-14 12:52:01 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+119 / −46 行

#### 96.1 提交更改描述

IPK 安装此前是 `installPackage` 一步完成：SCP 传输、大小校验、`opkg install` 连在一起，且 `scpPut` 没有超时保护，远端无应答时会无限挂起。本次提交把流程拆成两步：先点「传输 IPK」由新增的 `transferPackage` 经 SCP 上传到网关 `/root/` 并校验远端大小，校验通过后记录远端路径；再点「安装」由新增的 `installTransferredPackage` 执行 `opkg install`，安装成功后自动 `rm -f` 删除网关上的 ipk 文件（腾空间、避免残留）并清空已传输路径。同时 `scpPut` 增加 120 秒看门狗定时器，超时即关闭 SSH 会话强制中断阻塞读写并抛出「SCP 传输超时」错误，不再无限挂起；新增 `onProgress` 回调按已发送字节汇报进度（UI 日志按 25%/50%/75% 跨度显示），`readAck` 对读到 EOF（连接中断或设备无 scp 命令）给出明确报错。IPK 页按钮随之拆分为「传输 IPK」「安装」两个，「安装」仅在已传输成功后可点，并显示已传输路径提示。

#### 96.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/ssh/SshSessionManager.kt` | 61 | 38 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 17 | 3 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 41 | 5 |

#### 96.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `run` | `net/ssh/SshSessionManager.kt:258` |
| 新增 | `transferPackage` | `ui/gateway/GatewayDetailViewModel.kt:867` |
| 新增 | `installTransferredPackage` | `ui/gateway/GatewayDetailViewModel.kt:897` |
| 删除 | `installPackage` | `ui/gateway/GatewayDetailViewModel.kt:862`（父提交行号） |
| 修改 | `scpPut` | `net/ssh/SshSessionManager.kt:247` |
| 修改 | `readAck` | `net/ssh/SshSessionManager.kt:268` |
| 修改 | `IpkTab` | `ui/gateway/GatewayDetailScreen.kt:183` |

#### 96.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `_ipkRemotePath`（`GatewayDetailViewModel` 私有 `MutableStateFlow<String?>`，null 表示尚未传输）与对外只读 `ipkRemotePath`（`StateFlow<String?>`）：记录最近一次成功传输到网关的 IPK 远端路径，控制「安装」按钮可用状态。
- `scpPut` 的 KDoc 补充看门狗超时与 `onProgress` 进度回调说明（类内非函数行改动）；传输循环中累计 `sent` 并触发 `onProgress` 回调、`cmd.join()` 后或异常路径检查超时标志抛 `IllegalStateException`、`finally` 取消看门狗并关闭会话，均位于 `scpPut` 函数体内（见表中该行）。
- `GatewayDetailViewModel` 新增两条 KDoc 注释（两步流程说明）。

#### 96.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `run`（新增） | SCP 看门狗定时器到期时执行的中断逻辑：置位超时标志并关闭当前 SSH 会话，强制中断阻塞中的 scp 读写，使传输尽快以超时错误结束 | 无参；闭包捕获 `timedOut` 标志与 `scpPut` 已建立的 SSH 会话 `s` | 无返回；副作用：置位 `timedOut`，`runCatching { s.close() }` 关闭会话中断阻塞读写 | — |
| `transferPackage`（新增） | 两步流程第一步：把本地 IPK 经 `scpPut` SCP 上传到网关 `/root/<文件名>`，进度按 25% 跨度写日志；传完用 `wc -c` 校验远端大小与本地一致，不一致抛「传输不完整」，通过则记录远端路径并提示点「安装」 | `localFile`：`File`，手机本地选中的 IPK 文件（filePicker 先复制到 cacheDir）；读取 `_busy` 状态、已建立 SSH 会话 | 无返回（Unit）；副作用：经 `ssh.scpPut` 上传、`ssh.execCmd("wc -c …")` 校验远端大小，更新 `_ipkRemotePath`/`_busy`，写 ipkLog 日志（含传输进度与校验结果） | — |
| `installTransferredPackage`（新增） | 两步流程第二步：对已传输的 IPK 先清 `/var/lock/opkg.lock` 残留锁，再 `opkg install <远端路径>` 安装；成功后 `rm -f` 删除网关上的 ipk 文件（回显 DELETED 确认），删除成功则清空已传输路径 | 无参；读取 `_ipkRemotePath`（最近成功传输的远端路径，null 时提示先传输并直接返回）、已建立 SSH 会话 | 无返回；副作用：经 `ssh.execCmd` 执行清锁、`opkg install`、`rm -f '<路径>' && echo DELETED`，更新 `_ipkRemotePath`/`_busy`，写 ipkLog 日志（安装输出与删除结果） | — |
| `installPackage`（删除） | 旧的一步式 IPK 安装：SCP 把本地 ipk 推到网关 `/root/`，`wc -c` 校验远端大小，清 `/var/lock/opkg.lock` 后执行 `opkg install`，全程写 ipkLog；被两步流程（`transferPackage` + `installTransferredPackage`）取代 | `localFile`：`File`，手机本地选中的 IPK 文件 | 无返回；副作用：经 `ssh.scpPut` 上传、`ssh.execCmd` 校验大小/清锁/安装，写 ipkLog，更新 `_busy` | — |
| `scpPut`（修改） | 经 SSH `scp -t` 协议把本地文件写入网关远端路径：新增 `timeoutMs`（默认 120 秒）看门狗定时器，超时关闭会话强制中断阻塞读写并在结束/异常路径抛「SCP 传输超时」；新增可选 `onProgress` 回调按已发送/总字节汇报进度；`finally` 取消看门狗并关闭会话 | `localFile`：`File`，待上传的本地文件；`remotePath`：`String`，远端目标路径；`timeoutMs`：`Long`，看门狗超时毫秒数（默认 120000）；`onProgress`：`(sentBytes, totalBytes) -> Unit` 可选进度回调 | 无返回（Unit）；副作用：在网关启动 `scp -qt` 进程并按 scp 协议写文件流；失败或超时抛 `IllegalStateException`（SSH 未连接、scp 失败、SCP 传输超时等） | — |
| `readAck`（修改） | 读取 scp 远端应答状态码的内部辅助：0 表示成功直接返回；新增对读到 EOF（code<0）的处理，抛「远端 scp 无应答（连接中断或设备无 scp 命令）」；其余非 0 状态码读取一行错误消息后抛「scp 失败(code): 消息」 | 无参；读取 scp 进程 `cmd` 的标准输出（`scp -t` 协议应答字节流） | 无返回（应答为 0 时直接 return）；失败时抛 `IllegalStateException`（远端 scp 无应答，或 scp 失败(code) 及错误消息） | — |
| `IpkTab`（修改） | 渲染网关详情 IPK 页：把原「安装本地 IPK」单按钮拆为「传输 IPK」「安装」两步——选文件后调 `vm.transferPackage`，「安装」仅在 `ipkRemotePath` 非空时可点、调 `vm.installTransferredPackage`，并显示「已传输：<路径>」提示；保留刷新包列表、卸载、日志卡片与已安装包列表 | `vm`：`GatewayDetailViewModel`；读取其 `ipkPackages`/`ipkLogs`/`busy`/`ipkRemotePath` 状态流 | 无返回；渲染 IPK 页 UI（按钮行、已传输提示、日志卡片、包列表）；点击经 filePicker 与 `vm` 触发传输、安装、卸载 | — |

<a id="commit-097"></a>

### 97. `d318c80` fix: SCP 传完后关闭 stdin 发 EOF，远端 scp 退出不再卡死在传输中 100%

**时间**：2026-12-14 12:53:52 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+3 / −0 行

#### 97.1 提交更改描述

修复 `SshSessionManager.scpPut` 的 SCP 传输收尾卡死问题：数据写完、发送结束标记并 flush 后，远端 scp 写完文件会继续等待下一条 scp 协议命令，而 App 侧此前不关闭它的标准输入（stdin），远端 scp 永远收不到 EOF 而不退出，导致 `readAck()`/`cmd.join()` 一直阻塞，UI 卡在「传输中 100%」。本次在发送数据结束标记之后、`readAck()` 之前新增两行中文注释和 `runCatching { cmd.outputStream.close() }`（共 3 行），关闭 stdin 向远端 scp 发送 EOF，远端随即正常退出、传输流程得以完整结束。这是对上一个提交（SCP 看门狗/两步安装）的修补，改动全部位于 `scpPut` 函数体内，无新增或删除函数。

#### 97.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/ssh/SshSessionManager.kt` | 3 | 0 |

#### 97.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `scpPut` | `net/ssh/SshSessionManager.kt:247` |

#### 97.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 97.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `scpPut`（修改） | 经 SSH `scp -t` 协议把本地文件写入网关远端路径（带 120 秒看门狗超时与进度回调）；本次修补在其传输收尾处、最终 `readAck()` 之前新增 `runCatching { cmd.outputStream.close() }` 关闭 stdin 发送 EOF——远端 scp 写完文件后会继续等下一条命令，不关 stdin 它永不退出、`join()` 卡死在「传输中 100%」，关闭后远端正常退出、传输完整结束 | `localFile`：`File`，待上传的本地文件；`remotePath`：`String`，远端目标路径；`timeoutMs`：`Long`，看门狗超时毫秒数（默认 120000）；`onProgress`：`(sentBytes, totalBytes) -> Unit` 可选进度回调 | 无返回（Unit）；副作用：在网关启动 `scp -qt` 进程并按 scp 协议写文件流，数据结束标记后关闭 stdin 发送 EOF 使远端 scp 退出；失败或超时抛 `IllegalStateException`（SSH 未连接、scp 失败、远端 scp 无应答、SCP 传输超时等） | — |

<a id="commit-098"></a>

### 98. `39bb1e6` feat: IPK 包列表只显示 zigbee_bridge 业务包

**时间**：2026-12-14 13:02:55 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −0 行

#### 98.1 提交更改描述

IPK 页的「刷新包列表」此前把网关上 `opkg list-installed` 的全部输出（含大量系统包）都解析进列表，条目多且与调试业务无关。本次提交在解析链路中新增一步过滤：只保留以 `zigbee_bridge` 开头的业务包（系统包不展示），注释亦明确此意图；其余解析逻辑（按「 - 」拆分包名与版本、写入 `_ipkPackages`、写 ipkLog 统计条数）不变。对使用者的可见效果是包列表只显示 zigbee_bridge 系列业务包，便于快速确认业务包版本与卸载操作。仅修改 `GatewayDetailViewModel.listInstalledPackages` 一个函数。

#### 98.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 2 | 0 |

#### 98.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `listInstalledPackages` | `ui/gateway/GatewayDetailViewModel.kt:723` |

#### 98.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 98.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `listInstalledPackages`（修改） | 拉取网关已安装 opkg 包列表并在 UI 展示：经 SSH 执行 `opkg list-installed`，逐行 trim 后过滤空行/无空格行，新增只保留以 `zigbee_bridge` 开头的业务包（系统包不展示），按「 - 」拆成包名与版本写入 `_ipkPackages` 并统计条数 | 无参；读取已建立的 SSH 会话、`_busy` 状态，结果写入 `_ipkPackages` | 无返回；副作用：经 `ssh.execCmd` 执行 `opkg list-installed`，更新 `_ipkPackages`/`_busy`，写 ipkLog（「拉取已安装包列表…」「共 N 个包」或失败原因） | — |

<a id="commit-099"></a>

### 99. `64c14bf` fix: 概览页「刷新」强制重新拉取（原来命中缓存版本号不变）+ 版本同步注册表

**时间**：2026-12-14 13:09:53 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+5 / −1 行

#### 99.1 提交更改描述

概览页的「刷新」按钮此前调用 `fetchOverview()` 不带参数，而该函数在 `_overview` 已有值时直接走缓存返回，导致刚通过 IPK 升级固件后点「刷新」版本号仍显示旧值。本次提交给 `fetchOverview` 的刷新入口传入 `force = true` 强制跳过缓存重新经 HTTP 拉取概览；并在拉取成功后把新版本号同步写入 `GatewaySessionRegistry`（`setVersion(ip, version)`），使 OTA 弹窗等使用注册表版本的地方在 IPK 更新后保持最新。初次进入页面时的缓存策略不变（`LaunchedEffect` 首拉仍走默认 `force=false`）。修改 `WebTab` 与 `fetchOverview` 两个函数，无新增或删除函数。

#### 99.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 2 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 0 |

#### 99.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:403` |
| 修改 | `fetchOverview` | `ui/gateway/GatewayDetailViewModel.kt:108` |

#### 99.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 99.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | 渲染网关详情 Web 概览页（网关信息卡、设备列表、OTA 弹窗等）：「刷新」按钮改为调用 `fetchOverview(force = true)` 强制重新拉取，避免命中缓存导致 IPK 升级后版本号不变；首拉仍由 `LaunchedEffect` 走默认缓存策略 | `vm`：`GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading` 状态流、`GatewaySessionRegistry` 的 `clientIds`/`models`/`versions`、`vm.ip` | 无返回；渲染 Web 概览页 UI（http 地址与刷新按钮、错误提示、网关信息卡、OTA 升级弹窗）；点击刷新触发 `fetchOverview(force = true)`、其他按钮触发 OTA 等操作 | — |
| `fetchOverview`（修改） | 拉取网关 Web 概览：`force=true` 跳过内存/全局缓存强制重新拉取，否则命中缓存直接返回；非 PLC 网关先 `ensureTerminal()` 建 SSH，经 `api.fetchOverview()` HTTP 拉取后写入状态与全局缓存，新增把非空版本号经 `GatewaySessionRegistry.setVersion(ip, …)` 同步进注册表（供 OTA 弹窗默认版本，IPK 更新后保持最新），再调 `enrichDevicesFromDb()` 充实子设备 | `force`：`Boolean`（默认 false），true 时强制重新拉取、跳过缓存；读取 `_overview` 当前值、`GatewayInfoCache.overview`、成员 `type`（网关类型）与 `ip`（当前网关） | 无返回；副作用：HTTP 拉取概览，更新 `_overview`/`_overviewLoading`/`_overviewError`，写 `GatewayInfoCache.overview` 与注册表版本，失败写错误文案（提示确认网关 Web 服务在 :8080） | 经 `enrichDevicesFromDb` 间接执行：经 SSH 拉取网关侧 `gateway.db`、`database_rexsdk` 到本地后查询（SELECT `BaseInfo`、`SDKBase`、`SDKExtend`），充实子设备厂商/版本信息 |

<a id="commit-100"></a>

### 100. `befb19f` feat: PLC 网关信息延时分步拉取——文本先拉，数据库点击时才拉，子设备列表随数据库更新

**时间**：2026-12-14 13:39:58 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+23 / −15 行

#### 100.1 提交更改描述

PLC 网关信息页此前进入时就用单条组合命令同时经 TFTP 拉取两份文件：合并文本（`gw_info.txt`，含版本/MQTT/product/wifi/网卡信息）和数据库快照（`gw_snap.db`，即 `lme_devices.db`），要等两个文件都到齐才解析，慢且在网络差时容易丢包失败。本次提交把拉取拆成两步：`loadPlcGatewayInternal` 只拉文本信息并解析展示，数据库延后到用户在「数据库」Tab 点开 `lme_devices.db`（走 `openDb`/`gwFetchFile`）时才拉取；新增 `syncPlcDevicesFromDb` 在数据库就位后同步子设备列表（解析后写入 `_plcDevices`、登记 `plcDbSnapshot` 供数据库 Tab 复用避免重复下载、并写入全局缓存），`openDb` 在命中缓存和下载/复用快照两条路径后都会调用它；`PlcInfoTab` 在子设备列表为空时显示提示「子设备列表随『数据库』拉取更新」。对使用者的可见效果是网关信息更快显示，子设备列表随数据库拉取而出现。

#### 100.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 7 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 16 | 15 |

#### 100.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `syncPlcDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:1316` |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:976` |
| 修改 | `loadPlcGatewayInternal` | `ui/gateway/GatewayDetailViewModel.kt:315` |
| 修改 | `openDb` | `ui/gateway/GatewayDetailViewModel.kt:1263` |

#### 100.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailViewModel` 新增一条 KDoc 注释：「PLC：数据库拉到后同步更新子设备列表（文本信息阶段不拉库，点数据库时才拉）。」

#### 100.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `syncPlcDevicesFromDb`（新增） | PLC 数据库拉到后同步子设备列表：仅当当前网关为 PLC 且打开的正是 `PLC_DEVICES_DB`（`/customer/jinyun/data/lme_devices.db`）且本地文件有效时执行——登记快照供数据库 Tab 复用，经 `enrichPlcDevicesFromDb` 解析子设备写入 `_plcDevices`，并同步进 `GatewayInfoCache.plcDevices` | `path`：`String`，本次打开的远端数据库在网关上的路径；`local`：`File`，已下载到本地的数据库文件；读取成员 `type`（网关类型）与 `plcDbSnapshot` | 无返回（suspend）；副作用：更新 `plcDbSnapshot`、经 `enrichPlcDevicesFromDb` 更新 `_plcDevices`、写 `GatewayInfoCache.plcDevices` | 经 `enrichPlcDevicesFromDb` 间接执行：本地打开网关侧 `lme_devices.db` 快照，SELECT `state_info`（mac/data）、`devices_info`（mac/pid/cloud_type/name/room）解析子设备 |
| `PlcInfoTab`（修改） | 渲染 PLC 网关信息页（网关信息卡、云端 MQTT 连接信息卡、固件升级入口、子设备卡片网格）：新增子设备列表为空时的提示文案——到数据库 Tab 点 `lme_devices.db`（或重新下载）后列表才会显示；其余刷新、OTA 弹窗逻辑不变 | `vm`：`GatewayDetailViewModel`；读取其 `plcInfo`/`plcDevices`/`plcInfoLoading`/`plcInfoError` 状态流、`GatewaySessionRegistry` 的 `clientIds`/`models`/`versions`、`vm.ip` | 无返回；渲染 PLC 信息页 UI（信息卡、升级按钮、空列表提示、子设备卡片）；点击触发 `loadPlcGatewayInfo` 刷新与 OTA 升级弹窗 | — |
| `loadPlcGatewayInternal`（修改） | 经 Telnet+TFTP 拉取 PLC 网关文本信息：命中缓存直接恢复（含子设备缓存）；否则登录后执行单条组合命令生成 `/tmp/gw_info.txt` 并 TFTP 推到 App 侧临时服务器（不再同时拉 `gw_snap.db` 数据库，数据库延后到点「数据库」Tab 时拉），只等待文本到达后按 `===标记===` 切分解析出版本/MQTT/product/wifi/网卡信息，写入状态、全局缓存与注册表；丢包时自动重试一次 | `force`：`Boolean`，true 强制重新拉取；`allowRetry`：`Boolean`，文本未到达时是否自动重试一次；读取 `_plcInfo` 当前值、`GatewayInfoCache` 各缓存、成员 `ip`、设置中的设备登录凭据 | 无返回；副作用：经 `TelnetSessionManager.oneShotBatch` 在网关执行 shell 并启动/停止临时 TFTP 服务器，更新 `_plcInfo`/`_plcWifi`/`_plcInfoLoading`/`_plcInfoError`，写 `GatewayInfoCache.plcInfo`/`plcWifi` 与 `GatewaySessionRegistry`（clientId/model/version） | — |
| `openDb`（修改） | 打开网关侧数据库文件：本地缓存已有且非强制时直接打开，PLC 的 `lme_devices.db` 可复用信息页已拉的快照（强制时才重新下载），否则 `gwFetchFile` 拉取；打开后列出表名与各行数展示，并在缓存命中和下载/复用两条路径上都新增调用 `syncPlcDevicesFromDb`，使 PLC 子设备列表随数据库打开而更新 | `path`：`String`，远端数据库在网关上的路径；`force`：`Boolean`（默认 false），true 时忽略缓存/快照强制重新下载；读取成员 `type`、`plcDbSnapshot`、已建立 SSH/Telnet 会话 | 无返回；副作用：经 `gwFetchFile` 下载、`saveToDownloads` 存下载目录、更新 `_dbOpenFile`/`_dbTables`/`_dbSelectedTable`/`_dbRows`/`_dbError`/`_dbBusy`，并触发 PLC 子设备同步 | 本地 SQLite（网关侧拉取的 `lme_devices.db` 等，经 `openDbFile` 打开为 `dbHandle`）· SELECT `sqlite_master` 列出用户表并逐表 `COUNT(*)` 统计行数；子设备解析经 `syncPlcDevicesFromDb` 间接执行（SELECT `state_info`/`devices_info`） |

<a id="commit-101"></a>

### 101. `81c50ba` fix: 日志页按钮与日志文件卡片改 FlowRow 自动换行（小屏适配）

**时间**：2026-12-14 13:53:31 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+9 / −2 行

#### 101.1 提交更改描述

日志页此前把 rex 日志文件卡片（FilterChip）和「实时查看/停止/下载」操作按钮分别放在单个 `Row` 里横向排列，小屏手机上宽度不够时按钮会被挤出屏幕外。本次提交把这两处 `Row` 都换成 Compose 的 `FlowRow`（标注 `@OptIn(ExperimentalLayoutApi::class)`），空间不足时自动换行，并为换行后的行间距补上 `verticalArrangement = Arrangement.spacedBy(4.dp)`，按钮行另加注释说明小屏适配意图；各处间距、按钮与回调逻辑均不变。仅修改 `GatewayDetailScreen.LogTab` 一个 Composable，属纯 UI 小屏适配，无新增或删除函数。

#### 101.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 9 | 2 |

#### 101.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `LogTab` | `ui/gateway/GatewayDetailScreen.kt:292` |

#### 101.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 101.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `LogTab`（修改） | 渲染网关详情日志页：rex 日志文件卡片行与「实时查看/停止/下载」按钮行由 `Row` 改为 `FlowRow` 自动换行（小屏放不下时折行、行距 4dp，避免按钮被挤出屏幕）；保留 rex/启动日志模式切换、文件选择、重启 zigbee 服务捕获启动日志的确认弹窗与日志输出区 | `vm`：`GatewayDetailViewModel`；读取其 `logSaving`/`savedPath`/`logMode`/`rexFiles`/`selectedRex`/`plcLogLines`/`terminalLines` 状态流与 `vm.type`（PLC 用 telnet 日志流，zigbee 用终端行） | 无返回；渲染日志页 UI（模式 FilterChip、日志文件卡片 FlowRow、操作按钮 FlowRow、保存路径提示、`TerminalView` 日志输出区、重启确认弹窗）；点击触发 `setLogMode`/`selectRexFile`/`tailRexLog`/`stopLog`/`downloadRexLog`/`restartZigbeeAndCaptureLog` | — |

<a id="commit-102"></a>

### 102. `0571be6` fix: 全局小屏适配——易溢出的按钮/筛选行改 FlowRow 自动换行

**时间**：2026-12-14 14:02:56 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+55 / −11 行

#### 102.1 提交更改描述

本次提交是全局小屏（窄屏）适配的纯 UI 修复：把详情页、扫描页、命令下发页和 OTA 弹窗中容易横向溢出的按钮行/筛选行，由单行 `Row` 改为 `ExperimentalLayoutApi` 的 `FlowRow`（新增 4.dp 垂直间距），空间不足时自动换行到下一行。按提交说明覆盖：命令下发页的下发通道筛选与生成/下发按钮、详情页 IPK 的传输/安装按钮、日志模式筛选、网关概览刷新行、子设备日志来源筛选、PLC 网关信息刷新行、MQTT 重定向按钮、配网方式筛选、扫描页开放端口芯片和 OTA 弹窗通道选择。共修改 9 个 Composable 函数，仅调整布局容器，业务逻辑、命令构造与数据流不变，无新增或删除函数。

#### 102.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 10 | 2 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 35 | 7 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 5 | 1 |
| 修改 | `ui/gateway/OtaUpgradeDialog.kt` | 5 | 1 |

#### 102.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `IpkTab` | `ui/gateway/GatewayDetailScreen.kt:183` |
| 修改 | `LogTab` | `ui/gateway/GatewayDetailScreen.kt:296` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:418` |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:999` |
| 修改 | `MqttRedirectCard` | `ui/gateway/GatewayDetailScreen.kt:1161` |
| 修改 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:1242` |
| 修改 | `DeviceCard` | `ui/gateway/GatewayScreen.kt:110` |
| 修改 | `OtaUpgradeDialog` | `ui/gateway/OtaUpgradeDialog.kt:60` |

#### 102.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 102.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 渲染命令下发页：选择命令/网关类型/子设备类型并填参数，生成 topic/payload，按通道经网关 broker（MQTT）或云端 HTTP API 下发；本次把「下发通道」三个 FilterChip 行与「生成命令/直连下发/云端下发」按钮行由 `Row` 改为 `FlowRow` 自动换行 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`/`sessions`（已连接网关、MAC 匹配）、全局 `MqttClientWrapper` 的 MQTT 状态与上报消息 | 无返回；渲染命令下拉、参数输入、通道筛选、生成/下发按钮、Topic/Payload 预览与网关上报消息卡；副作用：点下发时经 `HubMqttConnection.ensure` 向网关 broker `publishRaw`，或 POST 云端 `api/v2/mqtt/cmd/send` | — |
| `IpkTab`（修改） | 渲染 IPK 包管理 Tab：刷新已安装包列表、经文件选择器选取 IPK 复制到缓存后 SCP 传输到网关、安装已传输的包、按包名卸载并显示操作日志；本次把「传输 IPK」「安装」两个按钮行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `vm: GatewayDetailViewModel`；读取其 `ipkPackages`/`ipkLogs`/`busy`/`ipkRemotePath` 状态与 `LocalContext`（缓存目录、内容选择器） | 无返回；渲染刷新/传输/安装/卸载按钮、已传输路径提示、包列表与日志卡片；副作用：调用 `vm.listInstalledPackages`/`transferPackage`/`installTransferredPackage`/`removePackage` | — |
| `LogTab`（修改） | 渲染日志 Tab：按日志模式切换 rex 运行日志/启动日志，rex 模式选日志文件并实时查看/停止/下载，启动日志模式确认后重启 zigbee 服务捕获日志；本次把「rex 运行日志/启动日志」模式筛选行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `vm: GatewayDetailViewModel`；读取其 `logSaving`/`savedPath`/`logMode`/`rexFiles`/`selectedRex`/`plcLogLines`/`terminalLines`（PLC 用 telnet 流，zigbee 用终端行） | 无返回；渲染模式筛选、日志文件选择、操作按钮与 `TerminalView` 输出区、重启确认弹窗；副作用：进入时 `vm.listRexLogs()`，点按钮调用 `vm.setLogMode`/`tailRexLog`/`stopLog`/`downloadRexLog`/`restartZigbeeAndCaptureLog` | — |
| `WebTab`（修改） | 渲染 zigbee 网关概览 Tab：展示网关信息、Zigbee 网络、组件/插件版本、MQTT 连接信息与子设备卡片（可升级/删除），并拉取子设备日志按来源过滤；本次把概览地址+刷新按钮行、子设备日志来源 FilterChip 行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `vm: GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading`/`pluginMqttInfo`/`deviceMeta`/`deviceLogs`/`logSourceFilter`，及注册表 `clientIds`/`models`/`versions`（取网关 MAC、MQTT model、固件版本） | 无返回；渲染概览各卡片、子设备两列列表与来源筛选、日志列表、删除确认弹窗；副作用：进入时 `vm.fetchOverview()`，点刷新/删除调用 `vm.fetchOverview(force=true)`/`fetchDeviceLogs`/`setLogSourceFilter`/`deleteDevice`，设置 `otaTarget` 打开 `OtaUpgradeDialog` | — |
| `PlcInfoTab`（修改） | 渲染 PLC 网关信息 Tab：进入时自动 telnet 登录并拉取网关信息，展示型号/版本、云端 MQTT 连接信息与子设备卡片（可逐个发起 OTA），固件升级入口从 UDP 心跳注册表取 MAC 不依赖信息加载；本次把「网关信息」标题+刷新按钮行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `vm: GatewayDetailViewModel`；读取其 `plcInfo`/`plcDevices`/`plcInfoLoading`/`plcInfoError`，及注册表 `clientIds`/`models`/`versions`（取 MAC/model/version） | 无返回；渲染网关信息与 MQTT 连接信息卡、固件升级卡、子设备两列卡片；副作用：`LaunchedEffect` 中调用 `vm.connectTerminal()`/`loadPlcGatewayInfo()`，点升级设置 `otaTarget` 打开 `OtaUpgradeDialog` | — |
| `MqttRedirectCard`（修改） | 渲染网关 MQTT 重定向卡片：进入时查询插件当前 MQTT host 判断是否已重定向，提供一键把网关 MQTT 改到 App 内嵌 broker（带确认弹窗）与从备份恢复连接信息的按钮；本次把「一键配置/恢复」按钮行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `vm: GatewayDetailViewModel`；读取其 `mqttRedirectBusy`/`mqttRedirectState`/`mqttBackupExists`/`mqttCurrentHost`（当前 host 是否为云端） | 无返回；渲染重定向状态文案、说明文字、一键配置/恢复按钮与确认弹窗；副作用：进入时 `vm.checkMqttRedirectState()`，确认后调用 `vm.redirectMqttToApp()`，点恢复调用 `vm.restoreMqttConfig()` | — |
| `PairingTab`（修改） | 渲染子设备配网 Tab（PLC 网关自动转独立配网页）：选择组网方式（ZigBee/蓝牙/Z-Wave/PLC）与组网时长，经 8080 HTTP 开启网关组网窗口并展示配网日志；本次把组网方式四个 FilterChip 行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `vm: GatewayDetailViewModel`；读取其 `pairingMethod`/`pairingSeconds`/`pairingLogs` 状态 | 无返回；渲染组网方式筛选、组网时长输入、HTTP 配网按钮与配网日志卡片；副作用：调用 `vm.setPairingMethod`/`setPairingSeconds`/`startPairingHttp` | — |
| `DeviceCard`（修改） | 渲染扫描结果设备卡片：显示 IP、设备类型、开放端口芯片、MAC（UDP 心跳/主动查询/clientId 推导）与连接状态提示，点击非路由设备经 `DeviceConnector.connect` 建立会话；本次把开放端口 `AssistChip` 行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `device: ScannedDevice`（IP/设备类型/开放端口/是否路由器）、`onRouterList: () -> Unit`（默认空实现）；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` 与对应 SSH/Telnet 连接状态 | 无返回；渲染设备卡片（IP、类型、端口芯片、MAC、连接提示文案）；副作用：点击卡片时对路由设备回调 `onRouterList`，其余调用 `DeviceConnector.connect(ip, gwType)` | — |
| `OtaUpgradeDialog`（修改） | 渲染固件升级弹窗：经 SAF 选固件文件复制到 OTA HTTP 根目录生成手机下载地址，组 `ota` MQTT 命令按所选通道直连网关 broker 或经云端 API 下发；本次把「通道：直连网关/云端」FilterChip 行由 `Row` 改为 `FlowRow` 自动换行 | 参数 `targetMac`/`targetModel`/`parentMac`/`gatewayMac`/`gatewayModel`/`vendor`/`zigbeeProto`/`defaultVersion`/`defaultType`/`onDismiss`（升级目标信息与关闭回调）；读取 `HubMqttConnection.wrapper` 的 MQTT 状态 | 无返回；渲染升级弹窗（目标信息、选文件按钮、固件地址/版本/类型输入、通道筛选、发送/关闭按钮）；副作用：选文件后复制并生成 `http://手机IP:8081/文件名` 地址，发送时经 `publishRaw` 或云端 `api/v2/mqtt/cmd/send` 下发 OTA 命令 | — |

<a id="commit-103"></a>

### 103. `e82afb0` feat: 扫描网段可手动输入（模拟器 NAT/多网卡场景）+ 模拟器启动脚本

**时间**：2026-12-14 14:31:47 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+40 / −8 行

#### 103.1 提交更改描述

本次提交为局域网扫描增加手动指定网段的能力，解决模拟器（NAT 网段如 10.0.2.x）或多网卡手机上「本机 IP 与目标设备网段不一致、按本机 IP 自动推导扫不到设备」的问题：`LanScanner` 把原先 `scan(localIp)` 中的完整扫描实现抽为新增的 `scanSubnet(prefix, ports, excludeIp)`（按前缀扫 1–254），`scan` 改为推导本机 IP 前三段后复用它并排除自身；扫描页新增「网段」输入框，`GatewayViewModel` 新增 `_scanPrefix`/`scanPrefix` 状态与 `setScanPrefix`，`refreshLocalIp` 在前缀为空时按本机 IP 自动填充，`startScan` 改按输入前缀扫描，小米路由器 IP 也随前缀取 `prefix.1`。提交正文称经模拟器 NAT 实测可扫到 192.168.31.x 设备；需说明的是，标题提到的「模拟器启动脚本」实际未包含在本提交中（变更仅为 3 个 Kotlin 文件）。

#### 103.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/scan/LanScanner.kt` | 12 | 2 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 15 | 2 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 13 | 4 |

#### 103.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `scanSubnet` | `net/scan/LanScanner.kt:95` |
| 新增 | `setScanPrefix` | `ui/gateway/GatewayViewModel.kt:43` |
| 修改 | `scan` | `net/scan/LanScanner.kt:89` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |
| 修改 | `refreshLocalIp` | `ui/gateway/GatewayViewModel.kt:38` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:47` |

#### 103.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayViewModel` 新增属性 `_scanPrefix`（`MutableStateFlow<String>`，初始取 `_localIp` 去掉最后一段的网段前缀）与对外只读 `scanPrefix: StateFlow<String>`，承载手动输入的扫描网段前缀（注释说明：默认按本机 IP 推导，可手动改，模拟器/多网卡场景）。
- `LanScanner` 类内为 `scanSubnet` 新增 KDoc 注释（说明用于模拟器 10.0.2.x 或多网卡场景手动指定网段）；`GatewayViewModel` 类内新增 `_scanPrefix` 的说明注释。

#### 103.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `scanSubnet`（新增） | 按传入的网段前缀并发扫描 1–254 全部主机：信号量限流逐个探测指定端口，开放端口的设备按端口推断网关类型，非网关类型且开 HTTP 端口的再经 DNS 探测判定为路由器，结果按 IP 数值排序入列表并推进进度，完成后补 MAC | 参数 `prefix: String`（网段前缀如 `192.168.31`，来自扫描页「网段」输入框）、`ports: List<PortInfo>`（待探测端口，默认 `DEFAULT_PORTS`）、`excludeIp: String?`（需排除的本机 IP，可空） | 无返回（Unit）；副作用：清空并更新 `_devices`/`_progress`/`_state` 状态流，扫完状态置 `DONE`/`CANCELLED` 后调用 `enrichMacs()` 补 MAC | — |
| `setScanPrefix`（新增） | 保存扫描页手动输入的网段前缀：去除首尾空格后写入 `_scanPrefix` 状态流，供 `startScan` 与路由器 IP 推导使用 | 参数 `prefix: String`（用户在「网段」输入框输入的网段前缀，如 `192.168.31`） | 无返回；副作用：更新 `_scanPrefix` StateFlow，扫描页输入框随之刷新 | — |
| `scan`（修改） | 原为按本机 IP 推导网段并完整扫描的实现（清状态、并发探测端口、识别路由器、补 MAC 全部内联）；本次改为薄封装：取本机 IP 前三段调用 `scanSubnet` 并以 `excludeIp` 排除自身，逻辑全部移入 `scanSubnet` | 参数 `localIp: String`（本机 IPv4 地址，用于推导网段前缀并排除自身）、`ports: List<PortInfo>`（默认 `DEFAULT_PORTS`） | 无返回（表达式体返回 `scanSubnet` 的 Unit 结果）；副作用同 `scanSubnet`：更新设备/进度/状态流并补 MAC | — |
| `GatewayScreen`（修改） | 渲染设备扫描页：显示本机 IP、扫描进度与设备卡片列表，点设备连接、点路由器查看其设备列表；本次新增「网段」输入框（占位符为本机 IP 推导前缀），路由器 IP 改为按输入网段（为空回退本机网段）加 `.1` | 参数 `onOpenRouter: (String) -> Unit`（点路由器回调，默认空实现）、`vm: GatewayViewModel`（默认经 Factory 创建）；读取 `scanState`/`devices`/`progress`/`localIp`/`scanPrefix` 状态 | 无返回；渲染扫描页标题、本机 IP、网段输入框、扫描/停止按钮、进度条、`DeviceCard` 列表；副作用：进入时 `vm.refreshLocalIp()`，输入网段时 `vm.setScanPrefix`，扫描中可 `vm.stopScan()` | — |
| `refreshLocalIp`（修改） | 刷新本机 IPv4 地址（取 `NetUtil.localIpv4Addresses()` 首个）；本次新增：当网段前缀仍为空时，用新本机 IP 去掉最后一段作为默认扫描网段前缀回填 | 无参；读取 `NetUtil.localIpv4Addresses()`（本机 IPv4 地址列表）与 `_scanPrefix` 当前值 | 无返回；副作用：更新 `_localIp`，并在 `_scanPrefix` 为空时按本机 IP 前缀填充 | — |
| `startScan`（修改） | 启动扫描协程：扫到 zigbee 中枢网关自动建 SSH 与 MQTT broker 连接、启动 UDP 心跳发现补 MAC、登记 MQTT broker 列表，并经小米路由器 API 补全设备 MAC/连接方式；本次改为按手动输入的网段前缀 `scanSubnet(prefix)` 扫描，路由器 IP 取 `$prefix.1` 而非本机网段推导 | 无参；读取 `_scanPrefix`（扫描网段前缀）、`DebugAssistApp.get().settings` 的路由器管理密码 | 无返回；副作用：启动扫描并自动连接 zigbee 网关（`DeviceConnector.connect` + `HubMqttConnection.ensure`），`discovery.start()` 监听心跳、`MqttBrokerRegistry.updateFromDevices` 登记 broker，调用 `MiWifiClient` 拉取路由器设备并 `enrichWithRouterInfo` 补 MAC | — |

<a id="commit-104"></a>

### 104. `9eff4e2` revert: 去掉扫描页手动网段输入框（恢复按本机 IP 自动推导）

**时间**：2026-12-14 14:37:19 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+6 / −28 行

#### 104.1 提交更改描述

本次提交是对上一个提交（`e82afb0`）的回退：撤除扫描页手动输入网段的功能，恢复按本机 IP 自动推导网段。具体包括：删除扫描页的「网段」输入框，本机 IP 副标题恢复显示「，网段 /24」，路由器 IP 恢复为按本机 IP 推导 `.1`；`GatewayViewModel` 删除 `_scanPrefix`/`scanPrefix` 属性与 `setScanPrefix` 方法，`refreshLocalIp` 恢复为仅刷新本机 IP，`startScan` 恢复为 `scanner.scan(ip)`（按本机 IP 推导网段并排除自身）。注意 `LanScanner.scanSubnet` 本身保留未删（`scan` 仍复用它），仅撤掉了 UI 与 ViewModel 侧的手动网段入口。

#### 104.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayScreen.kt` | 2 | 15 |
| 修改 | `ui/gateway/GatewayViewModel.kt` | 4 | 13 |

#### 104.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 删除 | `setScanPrefix` | `ui/gateway/GatewayViewModel.kt:43`（父提交行号） |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |
| 修改 | `refreshLocalIp` | `ui/gateway/GatewayViewModel.kt:34` |
| 修改 | `startScan` | `ui/gateway/GatewayViewModel.kt:38` |

#### 104.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 删除 `GatewayViewModel` 属性 `_scanPrefix`（`MutableStateFlow<String>`，初始取 `_localIp` 网段前缀）与对外只读 `scanPrefix: StateFlow<String>`，及其说明注释。

#### 104.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setScanPrefix`（删除） | 保存扫描页手动输入的网段前缀：去除首尾空格后写入 `_scanPrefix` 状态流，供 `startScan` 与路由器 IP 推导使用（本次回退中连同状态属性一并删除） | 参数 `prefix: String`（用户在「网段」输入框输入的网段前缀） | 无返回；副作用：更新 `_scanPrefix` StateFlow，扫描页输入框随之刷新 | — |
| `GatewayScreen`（修改） | 渲染设备扫描页：显示本机 IP、扫描进度与设备卡片列表，点设备连接、点路由器查看其设备列表；本次删除「网段」输入框与 `scanPrefix` 订阅，路由器 IP 恢复为按本机 IP 前三段加 `.1` 推导，副标题恢复「网段 /24」提示 | 参数 `onOpenRouter: (String) -> Unit`（点路由器回调，默认空实现）、`vm: GatewayViewModel`（默认经 Factory 创建）；读取 `scanState`/`devices`/`progress`/`localIp` 状态 | 无返回；渲染扫描页标题、本机 IP、扫描/停止按钮、进度条、`DeviceCard` 列表；副作用：进入时 `vm.refreshLocalIp()`，扫描中可 `vm.stopScan()` | — |
| `refreshLocalIp`（修改） | 刷新本机 IPv4 地址（取 `NetUtil.localIpv4Addresses()` 首个）；本次删除上一提交新增的「前缀为空时按本机 IP 回填 `_scanPrefix`」逻辑，恢复为仅更新 `_localIp` | 无参；读取 `NetUtil.localIpv4Addresses()`（本机 IPv4 地址列表） | 无返回；副作用：更新 `_localIp` StateFlow，扫描页「本机」文案随之刷新 | — |
| `startScan`（修改） | 启动扫描协程：扫到 zigbee 中枢网关自动建 SSH 与 MQTT broker 连接、启动 UDP 心跳发现补 MAC、登记 MQTT broker 列表，并经小米路由器 API 补全设备 MAC/连接方式；本次恢复为取本机 IP 调 `scanner.scan(ip)` 自动推导网段，路由器 IP 恢复按本机 IP 推导 `.1` | 无参；读取 `_localIp`（本机 IPv4 地址）、`DebugAssistApp.get().settings` 的路由器管理密码 | 无返回；副作用：启动扫描并自动连接 zigbee 网关（`DeviceConnector.connect` + `HubMqttConnection.ensure`），`discovery.start()` 监听心跳、`MqttBrokerRegistry.updateFromDevices` 登记 broker，调用 `MiWifiClient` 拉取路由器设备并 `enrichWithRouterInfo` 补 MAC | — |

<a id="commit-105"></a>

### 105. `5c125ef` refactor: zigbee 网关去掉独立「配网」「MQTT」Tab，配网与 MQTT 劫持移入网关信息页

**时间**：2026-12-14 14:40:30 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+66 / −1 行

#### 105.1 提交更改描述

本次提交对 zigbee 网关详情页做导航重构：去掉独立的「配网」「MQTT」两个 Tab（zigbee 的 Tab 列表由「终端/IPK 管理/日志/网关信息/数据库/配网/MQTT」7 个精简为前 5 个），把原「配网」Tab 的组网方式、组网时长、8080 HTTP 开启组网窗口功能抽为新增的 `ZigbeePairingCard` 卡片，并与原「MQTT」Tab 的 `MqttRedirectCard`（MQTT 重定向/劫持）卡片一起追加到「网关信息」页（`WebTab`）底部。PLC 网关与 GENERIC 设备的 Tab 结构保持不变，仍用独立的「配网」「MQTT」Tab。对用户的可见效果：zigbee 网关详情页更精简，配网与 MQTT 劫持操作改在「网关信息」页内完成。

#### 105.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 66 | 1 |

#### 105.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `ZigbeePairingCard` | `ui/gateway/GatewayDetailScreen.kt:775` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:52` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:419` |

#### 105.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 文件级新增 `ZigbeePairingCard` 的 KDoc 注释：「配网卡（zigbee 网关信息页内嵌）：组网方式 + 时长 + 8080 HTTP 开启组网窗口。」

#### 105.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ZigbeePairingCard`（新增） | 渲染内嵌于 zigbee 网关信息页的子设备配网卡：选择组网方式（ZigBee/蓝牙/Z-Wave/PLC）、输入组网时长（秒），点按钮经 8080 HTTP 开启网关组网窗口，并显示最近 12 条配网日志 | 参数 `vm: GatewayDetailViewModel`；读取其 `pairingMethod`/`pairingSeconds`/`pairingLogs` 状态 | 无返回；渲染配网卡（说明文案、组网方式 FilterChip 行、组网时长输入、「通过 8080 HTTP 配网」按钮、日志列表）；副作用：调用 `vm.setPairingMethod`/`setPairingSeconds`/`startPairingHttp` | — |
| `GatewayDetailScreen`（修改） | 网关详情页骨架：按网关类型构建 Tab 列表并按所选 Tab 渲染对应功能页；本次把 zigbee 网关的 Tab 列表去掉「配网」「MQTT」两项（配网与 MQTT 劫持移入网关信息页），PLC 与 GENERIC 设备的 Tab 布局不变 | 参数 `ip: String`（网关 IP，作 ViewModel key）、`type: GwType`（网关类型，决定 Tab 集合）；读取 `vm.overview`/`openwrtDetected`/`terminalState`/`gwInfo` 状态 | 无返回；渲染状态栏、Tab 行与按 Tab 名切换的功能页（`TerminalTab`/`IpkTab`/`LogTab`/`WebTab`/`PlcInfoTab`/`DatabaseTab`/`PairingTab`/`MqttTab`）；副作用：GENERIC 设备进入时调用 `vm.detectOpenwrt()` 探测 OpenWrt 以增减 Tab | — |
| `WebTab`（修改） | 渲染 zigbee 网关信息页：网关概览卡、Zigbee 网络/组件/插件/MQTT 连接信息卡、子设备卡片（可升级/删除）与子设备日志卡；本次在页面底部追加 `ZigbeePairingCard`（原「配网」Tab 内容）与 `MqttRedirectCard`（原「MQTT」Tab 内容）两张卡片 | 参数 `vm: GatewayDetailViewModel`；读取其 `overview`/`overviewError`/`overviewLoading`/`pluginMqttInfo`/`deviceMeta`/`deviceLogs`/`logSourceFilter`，及注册表 `clientIds`/`models`/`versions`（取网关 MAC、MQTT model、固件版本） | 无返回；渲染概览各卡片、子设备两列列表、来源筛选与日志列表，以及新增的配网卡与 MQTT 重定向卡；副作用：进入时 `vm.fetchOverview()`，点刷新/升级/删除调用 `vm` 相应方法并弹出 `OtaUpgradeDialog`/删除确认弹窗 | — |

<a id="commit-106"></a>

### 106. `d85c557` refactor: 彻底删除 MQTT 重定向/内嵌 broker 功能；8080 HTTP 配网移到网关固件升级旁

**时间**：2026-12-14 14:48:40 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：10 个文件，+35 / −1583 行

#### 106.1 提交更改描述

本次提交把「把网关 MQTT 重定向到 App 内嵌 broker」这条功能线彻底删除：整文件删掉基于 Moquette 的内嵌 MQTT broker（`BrokerManager`）及其管理页（`BrokerScreen`/`BrokerViewModel`）、集中登记劫持状态的 `MqttHijackRegistry`，以及 `GatewaySessionRegistry.Entry` 上的劫持/恢复/重启闭包；详情页删除「配网」「MQTT」两个 Tab（PLC 的 Tab 列表同步去掉这两项，zigbee/PLC 均不再显示独立 Tab），并删除 `GatewayDetailViewModel` 里本地 MQTT 组网、PLC/zigbee 劫持与恢复、DNS 劫持等一批函数及其状态流。作为替代，zigbee 网关信息页在「网关固件升级」旁新增「8080 HTTP 配网」按钮，直接经 8080 HTTP 的 `postPermitJoin` 开组网窗口；`pairingCode` 不再依据组网方式状态。构建配置同步移除 moquette 依赖及其 slf4j/log4j 排除项；前台服务通知不再显示「MQTT」，扫描出的 broker 列表也不再追加 127.0.0.1 本地 broker。对使用者的可见效果是「MQTT 服务端」页与网关 MQTT 重定向能力整体下线，PLC 配网如需下发组网命令改走「命令下发」页的直连通道。

#### 106.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 1 | 11 |
| 删除 | `net/broker/BrokerManager.kt` | 0 | 147 |
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 1 | 36 |
| 修改 | `service/DebugServerService.kt` | 1 | 4 |
| 删除 | `ui/broker/BrokerScreen.kt` | 0 | 306 |
| 删除 | `ui/broker/BrokerViewModel.kt` | 0 | 45 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 29 | 530 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 3 | 501 |
| 修改 | `ui/navigation/AppNavHost.kt` | 0 | 1 |
| 修改 | `gradle/libs.versions.toml` | 0 | 2 |

#### 106.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 删除 | `log` | `net/broker/BrokerManager.kt:55`（父提交行号） |
| 删除 | `msgLog` | `net/broker/BrokerManager.kt:61`（父提交行号） |
| 删除 | `syncClients` | `net/broker/BrokerManager.kt:67`（父提交行号） |
| 删除 | `start` | `net/broker/BrokerManager.kt:71`（父提交行号） |
| 删除 | `getID` | `net/broker/BrokerManager.kt:88`（父提交行号） |
| 删除 | `onConnect` | `net/broker/BrokerManager.kt:90`（父提交行号） |
| 删除 | `onDisconnect` | `net/broker/BrokerManager.kt:101`（父提交行号） |
| 删除 | `onSubscribe` | `net/broker/BrokerManager.kt:107`（父提交行号） |
| 删除 | `onUnsubscribe` | `net/broker/BrokerManager.kt:111`（父提交行号） |
| 删除 | `onPublish` | `net/broker/BrokerManager.kt:115`（父提交行号） |
| 删除 | `onMessageAcknowledged` | `net/broker/BrokerManager.kt:123`（父提交行号） |
| 删除 | `stop` | `net/broker/BrokerManager.kt:138`（父提交行号） |
| 删除 | `mark` | `net/gateway/GatewaySessionRegistry.kt:228`（父提交行号） |
| 删除 | `unmark` | `net/gateway/GatewaySessionRegistry.kt:233`（父提交行号） |
| 删除 | `isHijacked` | `net/gateway/GatewaySessionRegistry.kt:237`（父提交行号） |
| 删除 | `BrokerScreen` | `ui/broker/BrokerScreen.kt:33`（父提交行号） |
| 删除 | `GatewayHijackCard` | `ui/broker/BrokerScreen.kt:140`（父提交行号） |
| 删除 | `RouterHijackCard` | `ui/broker/BrokerScreen.kt:233`（父提交行号） |
| 删除 | `setPort` | `ui/broker/BrokerViewModel.kt:27`（父提交行号） |
| 删除 | `start` | `ui/broker/BrokerViewModel.kt:29`（父提交行号） |
| 删除 | `stop` | `ui/broker/BrokerViewModel.kt:38`（父提交行号） |
| 删除 | `create` | `ui/broker/BrokerViewModel.kt:42`（父提交行号） |
| 删除 | `ZigbeePairingCard` | `ui/gateway/GatewayDetailScreen.kt:775`（父提交行号） |
| 删除 | `MqttPairingCard` | `ui/gateway/GatewayDetailScreen.kt:993`（父提交行号） |
| 删除 | `MqttRedirectCard` | `ui/gateway/GatewayDetailScreen.kt:1226`（父提交行号） |
| 删除 | `PairingTab` | `ui/gateway/GatewayDetailScreen.kt:1307`（父提交行号） |
| 删除 | `PlcPairingTab` | `ui/gateway/GatewayDetailScreen.kt:1392`（父提交行号） |
| 删除 | `MqttTab` | `ui/gateway/GatewayDetailScreen.kt:1502`（父提交行号） |
| 删除 | `setPairingMethod` | `ui/gateway/GatewayDetailViewModel.kt:1384`（父提交行号） |
| 删除 | `setPairingSeconds` | `ui/gateway/GatewayDetailViewModel.kt:1388`（父提交行号） |
| 删除 | `setPairingMqttTopic` | `ui/gateway/GatewayDetailViewModel.kt:1392`（父提交行号） |
| 删除 | `startPairingViaLocalMqtt` | `ui/gateway/GatewayDetailViewModel.kt:1430`（父提交行号） |
| 删除 | `redirectPlcMqttToApp` | `ui/gateway/GatewayDetailViewModel.kt:1488`（父提交行号） |
| 删除 | `plcHijackNow` | `ui/gateway/GatewayDetailViewModel.kt:1497`（父提交行号） |
| 删除 | `restorePlcMqtt` | `ui/gateway/GatewayDetailViewModel.kt:1527`（父提交行号） |
| 删除 | `plcRestoreNow` | `ui/gateway/GatewayDetailViewModel.kt:1535`（父提交行号） |
| 删除 | `runPairingWindow` | `ui/gateway/GatewayDetailViewModel.kt:1555`（父提交行号） |
| 删除 | `buildPairingJson` | `ui/gateway/GatewayDetailViewModel.kt:1605`（父提交行号） |
| 删除 | `startPairingMqtt` | `ui/gateway/GatewayDetailViewModel.kt:1655`（父提交行号） |
| 删除 | `hijackGatewayDns` | `ui/gateway/GatewayDetailViewModel.kt:1699`（父提交行号） |
| 删除 | `unhijackGatewayDns` | `ui/gateway/GatewayDetailViewModel.kt:1712`（父提交行号） |
| 删除 | `checkMqttRedirectState` | `ui/gateway/GatewayDetailViewModel.kt:1721`（父提交行号） |
| 删除 | `redirectMqttToApp` | `ui/gateway/GatewayDetailViewModel.kt:1749`（父提交行号） |
| 删除 | `zigbeeHijackNow` | `ui/gateway/GatewayDetailViewModel.kt:1758`（父提交行号） |
| 删除 | `restoreMqttConfig` | `ui/gateway/GatewayDetailViewModel.kt:1827`（父提交行号） |
| 删除 | `zigbeeRestoreNow` | `ui/gateway/GatewayDetailViewModel.kt:1836`（父提交行号） |
| 修改 | `updateFromDevices` | `net/gateway/GatewaySessionRegistry.kt:193` |
| 修改 | `buildNotification` | `service/DebugServerService.kt:54` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:52` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:417` |
| 修改 | `pairingCode` | `ui/gateway/GatewayDetailViewModel.kt:1358` |
| 修改 | `startPairingHttp` | `ui/gateway/GatewayDetailViewModel.kt:1362` |

#### 106.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 整文件删除 `net/broker/BrokerManager.kt`：含 `BrokerManager`、`BrokerState`、`BrokerClientInfo` 三个类型及 `state`/`clients`/`messages`/`logs` 等 StateFlow 属性与 `server`/`connectedClients`/`maxEntries` 成员（内嵌 Moquette broker 本体）。
- 整文件删除 `ui/broker/BrokerScreen.kt` 与 `ui/broker/BrokerViewModel.kt`（「MQTT 服务端」页、其 ViewModel 及 `Factory`）；`AppNavHost.kt` 删除 `BrokerScreen` 的 import。
- `GatewaySessionRegistry.kt`：删除 `MqttHijackRegistry` object（含内部类 `Record` 与 `_hijacked`/`hijacked` 属性），`Entry` 移除 `applyHijack`/`restoreHijack`/`restartService` 三个劫持闭包属性；`DebugServerService.kt` 删除 `ServerRegistry.broker` 并把类注释改为仅 TFTP 与 HTTP 文件服务。
- `GatewayDetailViewModel.kt`：删除配网/MQTT 重定向相关状态与成员（`pairingMethod`、`pairingMqttTopic`、`pairingWindowUntil`、`joinDevices`、`pairingUpLog`、`pairingClient`、`pairingCollector`、`plcRedirectBusy`/`plcRedirectState`、`mqttRedirectBusy`/`mqttRedirectState`、`mqttBackupExists`、`mqttCurrentHost`、`mqttConfigKeys`、`cloudMqttDomain` 等）、`JoinedDevice` 数据类，以及 init 中注册劫持/恢复/重启闭包的整段代码；`GatewayDetailScreen.kt` 的 `OtaTarget` 由 private 改为公开。
- 非 Kotlin 文件：`app/build.gradle.kts` 移除 `libs.moquette.broker` 依赖及 slf4j/reload4j/log4j 排除配置；`gradle/libs.versions.toml` 删除 moquette 版本与库条目。

#### 106.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `log`（删除） | 内嵌 Moquette broker 的运行日志追加：加时间戳写入日志列表，超 500 条截断保留最新 | `msg: String` 日志内容；读取 `_logs` 当前列表与上限 `maxEntries` | 无返回；更新 `_logs` StateFlow 供页面展示运行日志 | — |
| `msgLog`（删除） | 内嵌 broker 的消息日志追加：加时间戳记录 MQTT 报文，超 500 条截断保留最新 | `msg: String` 报文内容；读取 `_messages` 当前列表 | 无返回；更新 `_messages` StateFlow 供页面展示消息日志 | — |
| `syncClients`（删除） | 内嵌 broker 的客户端列表同步：把在线客户端按接入时间排序后刷新到状态流 | 无参；读取 `connectedClients` 在线客户端登记表 | 无返回；更新 `_clients` StateFlow | — |
| `start`（删除） | 启动 Moquette 内存 MQTT broker：配置端口与匿名访问，挂拦截器记录连接、订阅与报文；已在运行/启动中直接返回成功 | `port: Int` 监听端口（页面传入，默认 1883）；读取当前 broker 状态 `_state` | 返回 `Boolean` 是否启动成功；副作用：启动 Moquette `Server`、登记拦截器、更新状态与日志 | — |
| `getID`（删除） | broker 拦截器的标识，固定返回 `DebugAssistInterceptor` | 无参 | 返回拦截器 ID `String` | — |
| `onConnect`（删除） | 拦截器回调：客户端接入时按 clientId 登记信息（用户名、接入时间）并记日志、刷新客户端列表 | `msg: InterceptConnectMessage` 连接事件（clientId、username） | 无返回；写入 `connectedClients` 并更新日志与客户端列表 | — |
| `onDisconnect`（删除） | 拦截器回调：客户端断开时移除其登记并记日志、刷新客户端列表 | `msg: InterceptDisconnectMessage` 断开事件（clientId） | 无返回；更新 `connectedClients`、日志与客户端列表 | — |
| `onSubscribe`（删除） | 拦截器回调：记录客户端订阅的 topic 与 QoS 到运行日志 | `msg: InterceptSubscribeMessage` 订阅事件（clientId、topicFilter、requestedQos） | 无返回；写运行日志 | — |
| `onUnsubscribe`（删除） | 拦截器回调：记录客户端取消订阅的 topic 到运行日志 | `msg: InterceptUnsubscribeMessage` 取消订阅事件（clientId、topicFilter） | 无返回；写运行日志 | — |
| `onPublish`（删除） | 拦截器回调：把发布报文的 topic、clientId 与 payload（UTF-8 解码）写入消息日志（不提前释放 buffer） | `msg: InterceptPublishMessage` 发布事件（topicName、clientId、payload） | 无返回；写消息日志 | — |
| `onMessageAcknowledged`（删除） | 拦截器回调：消息确认事件，空实现 | `msg: InterceptAcknowledgedMessage` 确认事件 | 无返回；无操作 | — |
| `stop`（删除） | 停止内嵌 broker：停掉 Moquette `Server`，清空客户端登记与列表，状态置为已停止并记日志 | 无参；读取成员 `server`（未启动则直接返回） | 无返回；副作用：停止服务、清空 `connectedClients` 与 `_clients`、状态置 `STOPPED`、写日志 | — |
| `mark`（删除） | 劫持登记：按 ip 去重后记录被劫持网关的类型、目标地址、时间与恢复闭包，供「MQTT 服务端」页集中展示与恢复 | `ip: String` 网关 IP、`type: GwType` 网关类型、`target: String` 劫持目标（如 `手机IP:1883`）、`restore: suspend () -> String` 恢复闭包 | 无返回；更新 `_hijacked` StateFlow | — |
| `unmark`（删除） | 解除劫持登记：从劫持列表中移除指定 ip 的记录 | `ip: String` 网关 IP | 无返回；更新 `_hijacked` StateFlow | — |
| `isHijacked`（删除） | 查询指定网关当前是否处于被劫持状态 | `ip: String` 网关 IP；读取 `_hijacked` 列表 | 返回 `Boolean` 该 ip 是否已登记劫持 | — |
| `BrokerScreen`（删除） | 「MQTT 服务端」整页：broker 端口输入与启停、连接地址提示、网关/路由器劫持卡片、客户端与消息、运行日志展示 | `vm: BrokerViewModel`（默认经 `Factory` 创建）；读取 broker 状态/客户端/消息/日志/端口 | 无返回；渲染 MQTT 服务端页（启停按钮、两张劫持卡片、客户端/消息/运行日志三块卡片） | — |
| `GatewayHijackCard`（删除） | 网关 MQTT 劫持集中管理卡片：列出已劫持网关可一键恢复，列出可劫持网关并执行其劫持闭包 | 无参；读取 `MqttHijackRegistry.hijacked`、`GatewaySessionRegistry.sessions`（含 `applyHijack` 闭包） | 无返回；渲染劫持列表与「劫持/恢复」按钮，点击后执行闭包并显示结果文案 | — |
| `RouterHijackCard`（删除） | 路由器级劫持卡片：解析云端 IP 并生成把 `mqtt.ikingcity.com` 指向手机的 OpenWrt 配置命令，可重启网关服务重连 | 无参；读取 `GatewaySessionRegistry.sessions`（`restartService` 闭包）与手机本机 IP；后台解析 `mqtt.ikingcity.com` 地址 | 无返回；渲染配置命令文本与「重启重连」按钮，显示执行结果 | — |
| `setPort`（删除） | 把 broker 端口保存到设置仓库 | `port: Int` 新端口 | 无实质返回（协程 `Job`）；副作用：经 `SettingsRepository.setBrokerPort` 持久化端口 | — |
| `start`（删除） | 启动内嵌 broker：保存端口设置，`BrokerManager.start` 成功后拉起调试前台服务 | `port: Int` broker 端口（页面传入） | 无返回；副作用：写端口设置、启动 Moquette broker、调 `DebugServerService.start` 拉起前台服务 | — |
| `stop`（删除） | 停止内嵌 broker（转调 `BrokerManager.stop`） | 无参 | 无返回；副作用：停止 Moquette 服务并清空客户端列表与状态 | — |
| `create`（删除） | broker 页 ViewModel 工厂方法：用应用全局 `SettingsRepository` 创建 `BrokerViewModel` | `modelClass: Class<T>` 目标 ViewModel 类型 | 返回强转后的 `BrokerViewModel` 实例 | — |
| `ZigbeePairingCard`（删除） | 网关信息页的子设备配网卡片：选组网方式、填组网时长，经 8080 HTTP 下发配网并展示配网日志 | `vm: GatewayDetailViewModel`；读取 `pairingMethod`/`pairingSeconds`/`pairingLogs` | 无返回；渲染组网方式 chips、时长输入、「通过 8080 HTTP 配网」按钮与日志列表 | — |
| `MqttPairingCard`（删除） | 本地 MQTT 组网卡片：经 App 内嵌 broker 下发组网命令，展示组网成功设备与网关上报（需网关已重定向） | `vm: GatewayDetailViewModel`；读取 `pairingWindowUntil`/`joinDevices`/`pairingUpLog` | 无返回；渲染「发送 MQTT 组网命令」按钮、入网设备卡片与上报日志 | — |
| `MqttRedirectCard`（删除） | 网关 MQTT 重定向卡片：显示当前 host（云端或已重定向），一键重定向到 App MQTT（带确认弹窗）或恢复备份 | `vm: GatewayDetailViewModel`；读取 `mqttRedirectBusy`/`mqttRedirectState`/`mqttBackupExists`/`mqttCurrentHost` | 无返回；渲染状态、操作按钮与确认弹窗，进入页面时触发状态检查 | — |
| `PairingTab`（删除） | 配网 Tab：PLC 转交 `PlcPairingTab`，其余网关展示组网方式/时长选择、8080 HTTP 配网入口与日志 | `vm: GatewayDetailViewModel`；读取 `vm.type`、`pairingMethod`/`pairingSeconds`/`pairingLogs` | 无返回；渲染配网页 UI（组网卡片、提示与日志卡片） | — |
| `PlcPairingTab`（删除） | PLC 配网 Tab：两步引导（先到「MQTT 服务端」页劫持，再经本地 broker 下发组网命令），展示入网设备与上报 | `vm: GatewayDetailViewModel`；读取 `pairingSeconds`/`pairingLogs`/`pairingWindowUntil`/`joinDevices`/`pairingUpLog`/`plcRedirectState`/`plcRedirectBusy` | 无返回；渲染引导文案、时长输入、发送按钮、入网设备卡片与上报/日志列表 | — |
| `MqttTab`（删除） | MQTT Tab：直连网关 MQTT broker，订阅/发布指定 topic，展示收发消息与连接日志 | `vm: GatewayDetailViewModel`；读取 `vm.mqtt`（客户端状态/消息/日志）、`vm.ip`/`mqttPort()` | 无返回；渲染连接按钮、订阅/发布表单与消息列表；经 `vm.mqtt` 收发 MQTT 报文 | — |
| `setPairingMethod`（删除） | 记录配网组网方式（zigbee/蓝牙/Z-Wave/PLC）到状态流 | `m: String` 组网方式代码 | 无返回；更新 `_pairingMethod` | — |
| `setPairingSeconds`（删除） | 设置组网窗口时长，限制在 10–600 秒 | `s: Int` 组网时长（秒） | 无返回；更新 `_pairingSeconds` | — |
| `setPairingMqttTopic`（删除） | 记录 MQTT 配网的自定义发布 topic（空则后续自动按网关信息拼接） | `topic: String?` 自定义 topic | 无返回；更新成员变量 `pairingMqttTopic` | — |
| `startPairingViaLocalMqtt`（删除） | 经 App 本地 broker 下发组网命令：确保 broker 运行，按网关类型拼 topic（PLC 前缀 `zhiju`、zigbee `rexense`）并订阅上报后开组网窗口 | 无参；读取 `ServerRegistry.broker` 状态、成员 `type`/`ip`、`_plcInfo`/`_gwInfo`（网关 clientId/model）、`_pairingSeconds`、`pairingClient` | 无返回；副作用：必要时启动 broker 与前台服务、连接 `127.0.0.1:1883` 并订阅 `message/up`/`command/ack`、发布组网命令、写配网日志 | — |
| `redirectPlcMqttToApp`（删除） | PLC 重定向入口：置忙标志后执行 `plcHijackNow` 并把结果写入状态流 | 无参 | 无返回；更新 `_plcRedirectBusy`/`_plcRedirectState` | — |
| `plcHijackNow`（删除） | PLC 劫持核心：确保本地 broker 运行，经网关 shell 备份 `mqtt.info`（仅无备份时）、改 host 为手机 IP、重启 `plcp_run` 并登记劫持 | 无参；读取 `ServerRegistry.broker` 状态、手机本机局域网 IP、成员 `ip`/`type`；经 `gwExec` 在网关执行 shell | 返回结果文案 `String`；副作用：改写 `/customer/jinyun/mqtt.info` 并 `kill plcp_run`、`MqttHijackRegistry.mark` 登记并绑定 `plcRestoreNow`、写配网日志 | — |
| `restorePlcMqtt`（删除） | PLC 恢复入口：置忙标志后执行 `plcRestoreNow` 并写状态 | 无参 | 无返回；更新 `_plcRedirectBusy`/`_plcRedirectState` | — |
| `plcRestoreNow`（删除） | PLC 恢复核心：用 `mqtt.info.bak` 还原网关 MQTT 配置、重启 `plcp_run` 并解除劫持登记 | 无参；读取成员 `ip`；经 `gwExec` 在网关执行 shell | 返回结果文案 `String`；副作用：还原 `/customer/jinyun/mqtt.info`、`kill plcp_run`、`MqttHijackRegistry.unmark`、写配网日志 | — |
| `runPairingWindow`（删除） | 共享组网窗口：清空列表并监听上报，解析报文识别新入网设备（排除已知设备与网关自身），发布命令后倒计时收尾 | `downTopic: String` 命令 topic、`gwId: String` 网关 ID（排除自身）、`publish: () -> Unit` 发布动作；读取 `_overview`/`_plcDevices` 已知设备、`_pairingSeconds` | 无返回；更新 `_pairingWindowUntil`/`_joinDevices`/`_pairingUpLog`，写配网日志 | — |
| `buildPairingJson`（删除） | 构造组网命令 JSON（control.func，`code` 为配网指令，`join_second` 按协议要求以字符串下发） | 无参；读取 `_plcInfo`/`_gwInfo`（model、deviceId/clientId）、成员 `type`/`ip`、`_pairingSeconds` | 返回组网命令 JSON 字符串 `String` | — |
| `startPairingMqtt`（删除） | 直连网关 MQTT 下发组网命令：按网关信息拼 topic（或用自定义 topic）发布组网 JSON | 无参；读取 `_gwInfo`、成员 `pairingMqttTopic`/`ip`、`mqtt` 客户端与 `mqttPort()`、`_pairingSeconds` | 无返回；副作用：经 `mqtt.publishRaw` 发布命令，写配网日志（成功或连接失败） | — |
| `hijackGatewayDns`（删除） | DNS 劫持：经 SSH 把 `mqtt.ikingcity.com` 写入 `/etc/hosts` 并加 dnsmasq address 指向手机，重启 `dnsmasq` | `phoneIp: String` 手机局域网 IP；读取成员 `cloudMqttDomain`（`mqtt.ikingcity.com`）与已建立的 SSH 会话 | 无返回；副作用：改网关 `/etc/hosts` 与 dnsmasq 配置并重启，写配网日志 | — |
| `unhijackGatewayDns`（删除） | 解除 DNS 劫持：删除 `/etc/hosts` 记录与 dnsmasq address 条目，重启 `dnsmasq` | `phoneIp: String` 手机 IP（删除对应 dnsmasq 条目）；读取 `cloudMqttDomain` 与 SSH 会话 | 无返回；副作用：还原网关 DNS 配置并重启 `dnsmasq`，写配网日志 | — |
| `checkMqttRedirectState`（删除） | 检查重定向状态：查本机有无该网关 MQTT 备份，拉取网关 `gateway.db` 读取 `p_mqtt_host` 当前值更新界面 | 无参；读取 `settings.gwMqttBackup(ip)`、成员 `ip` 与已建立的 SSH 会话 | 无返回；更新 `_mqttBackupExists`/`_mqttCurrentHost` | `gateway.db（网关侧，经 SSH 拉取到本地后查询）· SELECT PluginConfInfo · 取 Key='p_mqtt_host' 的 Value` |
| `redirectMqttToApp`（删除） | zigbee 重定向入口：置忙标志后执行 `zigbeeHijackNow` 并写状态 | 无参 | 无返回；更新 `_mqttRedirectBusy`/`_mqttRedirectState` | — |
| `zigbeeHijackNow`（删除） | zigbee 劫持核心：确保 broker 运行，改 `gateway.db` 插件 MQTT 配置（先备份）并上传，DNS 劫持后重启 `zigbee_bridge` | 无参；读取手机本机 IP、`ServerRegistry.broker` 状态、成员 `ip`/`type`、`mqttConfigKeys`、`settings.gwMqttBackup(ip)` 与 SSH 会话 | 返回结果文案 `String`；副作用：改写并回传 `gateway.db`、DNS 劫持、重启 `zigbee_bridge`、`MqttHijackRegistry.mark` 登记并绑定恢复闭包、写配网日志 | `gateway.db（网关侧，经 SSH 拉取后本地修改再回传）· SELECT+UPDATE PluginConfInfo · 首次备份 6 个键并改写 p_mqtt_host/p_mqtt_port` |
| `restoreMqttConfig`（删除） | zigbee 恢复入口：置忙标志后执行 `zigbeeRestoreNow` 并写状态 | 无参 | 无返回；更新 `_mqttRedirectBusy`/`_mqttRedirectState` | — |
| `zigbeeRestoreNow`（删除） | zigbee 恢复核心：把备份写回 `gateway.db` 并上传，解除 DNS 劫持、重启 `zigbee_bridge` 与劫持登记 | 无参；读取 `settings.gwMqttBackup(ip)`、`mqttConfigKeys`、手机本机 IP 与 SSH 会话 | 返回结果文案 `String`；副作用：还原并回传 `gateway.db`、解除 DNS 劫持、重启 `zigbee_bridge`、刷新重定向状态、`unmark` 解除登记、写配网日志 | `gateway.db（网关侧，经 SSH 拉取后本地修改再回传）· UPDATE PluginConfInfo · 按备份还原 p_mqtt_host 等 6 个键` |
| `updateFromDevices`（修改） | 从扫描结果提取开放 1883 端口的设备生成 broker 列表；不再把 App 内嵌 broker（127.0.0.1）追加进列表 | `devices: List<ScannedDevice>` UDP 扫描到的设备（含开放端口与网关类型） | 无返回；更新 `_brokers` StateFlow（按 `preferred` 降序） | — |
| `buildNotification`（修改） | 构建前台服务通知：按运行中的 TFTP/HTTP 服务拼接文案；不再在内嵌 broker 运行时附加「MQTT」字样 | 无参；读取 `ServerRegistry` 的 TFTP/HTTP 服务运行状态 | 返回前台 `Notification`（点击打开主界面） | — |
| `GatewayDetailScreen`（修改） | 详情页 Tab 调整：PLC 的 Tab 列表去掉「配网」「MQTT」，并删除这两个 Tab 的渲染分支；zigbee/PLC 均不再有独立配网与 MQTT 页 | `ip: String` 网关 IP、`type: GwType` 设备类型 | 无返回；渲染网关详情页（状态栏、Tab 行与所选 Tab 页面） | — |
| `WebTab`（修改） | zigbee 网关信息页布局调整：「网关固件升级」旁新增「8080 HTTP 配网」按钮，移除页尾的配网卡片与 MQTT 重定向卡片 | `vm: GatewayDetailViewModel`；读取 overview、`GatewaySessionRegistry` 的 clientId/model/versions | 无返回；渲染网关信息页（新按钮触发 `vm.startPairingHttp()`，OTA 弹窗逻辑不变） | — |
| `pairingCode`（修改） | 按网关类型返回配网指令码：PLC 用 `start_plc_join`，其余用 `start_zigbee_join`；不再依据组网方式状态判 PLC | 无参；读取成员 `type`（不再读取已删除的 `_pairingMethod`） | 返回配网指令码 `String` | — |
| `startPairingHttp`（修改） | 经 8080 HTTP 调 `postPermitJoin` 开组网窗口并写日志；本次仅改为直接使用 `api` 成员，逻辑不变 | 无参；读取 `_pairingSeconds`（组网时长，秒）、`api`（8080 HTTP 客户端）、`pairingCode()` | 无返回；副作用：发出 HTTP 请求并写配网日志（响应或失败原因） | — |

<a id="commit-107"></a>

### 107. `6129e45` feat: 日志页新增「全部下载」并去掉终端输出区；8080 HTTP 配网加确认弹窗与状态显示

**时间**：2026-12-14 14:52:20 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+69 / −8 行

#### 107.1 提交更改描述

网关详情页的日志 Tab 此前只能逐个下载 rex 日志，且页面底部保留了一个只读的终端输出区。本次提交在 REX 日志模式的按钮行新增「全部下载」按钮，点击后调用新函数 `downloadAllRexLogs`，把当前列表里的全部 rex 日志逐个拉取并保存到 Download/DebugAssist（带时间戳后缀，单个失败不中断，结束后显示成功数与最后保存路径）；同时移除了该页面的 `TerminalView` 终端输出区，日志页不再展示实时输出。Web Tab 的「8080 HTTP 配网」按钮从直接调用 `startPairingHttp` 改为先弹出确认对话框（说明将开启多少秒的子设备组网窗口），确认后才执行；并在配网按钮下方新增状态文本，显示 `pairingLogs` 最新一条配网结果（时间 + 消息）。另在 `GatewayDetailViewModel` 中为 `downloadAllRexLogs` 补充了一行文档注释。

#### 107.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 35 | 8 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 34 | 0 |

#### 107.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `downloadAllRexLogs` | `ui/gateway/GatewayDetailViewModel.kt:1145` |
| 修改 | `LogTab` | `ui/gateway/GatewayDetailScreen.kt:295` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:413` |

#### 107.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非函数范围改动：类 `GatewayDetailViewModel` 新增注释行 `/** 一次下载全部 rex 日志到 Download/DebugAssist。 */`。

#### 107.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `downloadAllRexLogs`（新增） | 一次下载全部 rex 日志到 Download/DebugAssist：取 `_rexFiles` 列表（为空则提示先刷新），生成时间戳后逐个经 `gwFetchFile` 拉到缓存临时文件、用 `saveToDownloads` 以「文件名_时间戳」保存并删除临时文件；单个失败记录提示并继续，结束显示成功数、总数与最后保存路径 | 无参；读取 `_rexFiles`（网关 rex 日志文件列表）、`DebugAssistApp.get()` 应用上下文 | 无返回；副作用：经 `gwFetchFile` 逐个从网关拉取日志文件并保存到 Download/DebugAssist，更新 `_logSaving`（下载中标记）与 `_savedPath`（结果文案） | — |
| `LogTab`（修改） | 网关详情页日志 Tab：按 REX/启动日志两种模式切换，REX 模式显示日志文件选择 chips 与「实时查看/停止/下载」按钮，并在按钮行新增「全部下载」按钮（下载中或无文件时禁用）调用 `downloadAllRexLogs`；移除底部只读的 `TerminalView` 终端输出区；启动日志模式保留重启 zigbee 服务的确认弹窗 | 参数 `vm`（`GatewayDetailViewModel`，提供 `logSaving`/`savedPath`/`logMode`/`rexFiles`/`selectedRex`/`plcLogLines`/`terminalLines` 等状态及当前网关类型） | 无返回；渲染日志 Tab 的模式切换 chips、文件选择 chips、操作按钮行与结果文案，按钮分别触发 `tailRexLog`/`stopLog`/`downloadRexLog`/`downloadAllRexLogs`/`restartZigbeeAndCaptureLog`，进入页面时经 `LaunchedEffect` 调用 `listRexLogs` | — |
| `WebTab`（修改） | 网关详情页 Web Tab：新增 `showPairingDialog` 状态，8080 HTTP 配网按钮点击改为弹出确认对话框（标题「8080 HTTP 配网」，正文说明经网关 Web API 开启子设备组网窗口及秒数），确认后才调用 `startPairingHttp`，取消则关闭；并在配网按钮下方新增状态文本，显示 `pairingLogs` 最新一条的时间与消息 | 参数 `vm`（`GatewayDetailViewModel`，提供 `overview`/`overviewError`/`overviewLoading`/`ip`/`httpPort`/`pairingSeconds`/`pairingLogs` 等状态） | 无返回；渲染 Web Tab 的概览信息、刷新按钮、8080 HTTP 配网确认弹窗与配网状态文本，确认开启组网时触发 `vm.startPairingHttp()`，进入页面时经 `LaunchedEffect` 调用 `fetchOverview` | — |

<a id="commit-108"></a>

### 108. `5ec6db1` feat: 移除「文件服务」Tab 改为内置自启（TFTP/HTTP 随 App 启动）；扫描页顶部显示已连接网关列表

**时间**：2026-12-14 14:54:29 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：5 个文件，+92 / −299 行

#### 108.1 提交更改描述

本次提交把「文件服务」从独立页面改为 App 内置自启能力：删除底部导航的「文件服务」Tab（`Dest.FILES` 枚举项与对应路由）、整个 `FilesScreen.kt`（页面）与 `FilesViewModel.kt`（TFTP/HTTP 服务的启停与配置逻辑），改为在 `DebugAssistApp.onCreate` 中调用新函数 `startBuiltInServers`，按用户已保存的端口在应用私有目录自动启动 TFTP 与 HTTP 文件服务器并拉起 `DebugServerService` 前台服务，用户不再需要手动进页面启动。同时设备扫描页（`GatewayScreen`）顶部新增「已连接网关」卡片列表（原侧边栏列表移入此处）：显示每个会话的名称、网关类型与 SSH/Telnet 连接状态，点击卡片跳转网关详情页，`AppScaffold` 为此给 `GatewayScreen` 接入 `onOpenGateway` 导航回调。对使用者的可见效果：文件服务无需手动开启、随 App 即开即用，已连接网关在扫描页顶部一目了然。

#### 108.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `DebugAssistApp.kt` | 28 | 0 |
| 删除 | `ui/files/FilesScreen.kt` | 0 | 163 |
| 删除 | `ui/files/FilesViewModel.kt` | 0 | 132 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 61 | 1 |
| 修改 | `ui/navigation/AppNavHost.kt` | 3 | 3 |

#### 108.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `startBuiltInServers` | `DebugAssistApp.kt:28` |
| 删除 | `FilesScreen` | `ui/files/FilesScreen.kt:30`（父提交行号） |
| 删除 | `LogBox` | `ui/files/FilesScreen.kt:144`（父提交行号） |
| 删除 | `defaultRoot` | `ui/files/FilesViewModel.kt:39`（父提交行号） |
| 删除 | `setTftpRoot` | `ui/files/FilesViewModel.kt:45`（父提交行号） |
| 删除 | `setTftpPort` | `ui/files/FilesViewModel.kt:46`（父提交行号） |
| 删除 | `setHttpRoot` | `ui/files/FilesViewModel.kt:47`（父提交行号） |
| 删除 | `setHttpPort` | `ui/files/FilesViewModel.kt:48`（父提交行号） |
| 删除 | `startTftp` | `ui/files/FilesViewModel.kt:50`（父提交行号） |
| 删除 | `stopTftp` | `ui/files/FilesViewModel.kt:70`（父提交行号） |
| 删除 | `startHttp` | `ui/files/FilesViewModel.kt:78`（父提交行号） |
| 删除 | `stopHttp` | `ui/files/FilesViewModel.kt:105`（父提交行号） |
| 删除 | `autoRestoreHttp` | `ui/files/FilesViewModel.kt:114`（父提交行号） |
| 删除 | `create` | `ui/files/FilesViewModel.kt:129`（父提交行号） |
| 修改 | `onCreate` | `DebugAssistApp.kt:19` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:67` |

#### 108.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `DebugAssistApp` 新增成员 `appScope`（`CoroutineScope(SupervisorJob() + Dispatchers.IO)`）与应用级注释，用于启动内置服务器；新增 `kotlinx.coroutines.flow.first`、`kotlinx.coroutines.launch` import。
- 整文件删除 `ui/files/FilesScreen.kt`（页面 `FilesScreen`、`LogBox`）与 `ui/files/FilesViewModel.kt`（类 `FilesViewModel` 及其 `_tftpLogs`/`tftpLogs`/`_httpLogs`/`httpLogs`/`tftpRunning`/`httpRunning`/`tftpRoot`/`tftpPort`/`httpRoot`/`httpPort`/`tftpServer`/`httpServer` 成员、内嵌 `Factory` 类）。
- `AppNavHost.kt`：删除 `Dest.FILES`（「文件服务」底部导航项）与 `FilesScreen` 的 import；`GatewayScreen` 调用处新增 `onOpenGateway` 导航到 `gateway_detail?ip=…&type=…`。

#### 108.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `startBuiltInServers`（新增） | App 启动时内置自启文件服务：取应用外部私有目录（无则内部 `filesDir`）为根目录，从设置读取 TFTP/HTTP 端口，若 `ServerRegistry` 中尚未注册则分别创建并启动 `SimpleTftpServer` 与 `FileServerHttpd`，成功后登记到注册表，最后拉起 `DebugServerService` 前台服务 | 无参；读取应用外部存储目录、`settings.tftpPort()`/`settings.httpPort()`（已保存端口）及 `ServerRegistry.tftpServer`/`httpServer` 当前状态 | 无返回；副作用：在 `appScope` 协程中启动 TFTP/HTTP 服务器并写入 `ServerRegistry`，调用 `DebugServerService.start` 拉起前台服务 | — |
| `FilesScreen`（删除） | 原「文件服务」页面：显示本机 IP 与 TFTP、HTTP 两张配置卡片（各含根目录/端口输入框、启动/停止按钮、运行状态与最近日志），进程重启后进入页面时调用 `autoRestoreHttp` 自动恢复上次的 HTTP 服务 | 参数 `vm`（`FilesViewModel`，默认经 `FilesViewModel.Factory()` 创建） | 无返回；渲染文件服务页 UI，按钮触发 `vm.startTftp`/`stopTftp`/`startHttp`/`stopHttp` | — |
| `LogBox`（删除） | 文件服务页的日志卡片：取日志列表最近 8 行用等宽字体逐行显示，无日志时显示「（暂无日志）」；故意用普通 Column 而非 LazyColumn，避免嵌套在可滚动 Column 内被无限高度测量导致崩溃 | 参数 `logs`（`List<String>`，TFTP 或 HTTP 服务的日志行） | 无返回；渲染最近日志行的卡片 | — |
| `defaultRoot`（删除） | 返回文件服务默认根目录：优先应用外部私有目录 `getExternalFilesDir(null)`，取不到时退回内部 `filesDir` | 无参；读取 `DebugAssistApp.get()` 应用上下文的存储目录 | 返回默认根目录绝对路径 `String` | — |
| `setTftpRoot`（删除） | 在 `viewModelScope` 协程中把 TFTP 根目录路径持久化到设置 | 参数 `path`（TFTP 根目录路径，来自页面输入框） | 无返回（返回 `launch` 的 `Job`）；副作用：调用 `settings.setTftpRoot(path)` 保存 | — |
| `setTftpPort`（删除） | 在 `viewModelScope` 协程中把 TFTP 端口持久化到设置 | 参数 `port`（TFTP UDP 端口号） | 无返回（返回 `Job`）；副作用：调用 `settings.setTftpPort(port)` 保存 | — |
| `setHttpRoot`（删除） | 在 `viewModelScope` 协程中把 HTTP 根目录路径持久化到设置 | 参数 `path`（HTTP 根目录路径，来自页面输入框） | 无返回（返回 `Job`）；副作用：调用 `settings.setHttpRoot(path)` 保存 | — |
| `setHttpPort`（删除） | 在 `viewModelScope` 协程中把 HTTP 端口持久化到设置 | 参数 `port`（HTTP TCP 端口号） | 无返回（返回 `Job`）；副作用：调用 `settings.setHttpPort(port)` 保存 | — |
| `startTftp`（删除） | 启动 TFTP 服务：已运行则直接返回；保存根目录与端口到设置，创建 `SimpleTftpServer` 并启动，成功则登记到成员与 `ServerRegistry`、置运行标记、在协程订阅服务日志并拉起 `DebugServerService` 前台服务，失败则把服务日志写入日志流 | 参数 `root`（根目录路径）、`port`（UDP 端口，输入框为空时页面默认传 1069） | 无返回；副作用：持久化设置、启动 TFTP 服务器并登记、更新 `tftpRunning`/`_tftpLogs`、拉起前台服务 | — |
| `stopTftp`（删除） | 停止 TFTP 服务：调用服务器实例的 `stop`，把其当前日志并入日志流，清空成员与 `ServerRegistry.tftpServer` 引用并置运行标记为 false | 无参；读取成员变量 `tftpServer`、`_tftpLogs` | 无返回；副作用：停止 TFTP 服务器、更新 `ServerRegistry.tftpServer` 与 `tftpRunning` | — |
| `startHttp`（删除） | 启动 HTTP 文件服务：已运行则返回；保存根目录、端口并置「启用」标记，根目录不存在时尝试创建（失败提示并中止），创建 `FileServerHttpd` 以守护线程启动（构造时已绑定 0.0.0.0），成功则登记、订阅日志并拉起前台服务，失败（如端口被占用）把错误写入日志流 | 参数 `root`（根目录路径）、`port`（TCP 端口，输入框为空时页面默认传 8080） | 无返回；副作用：持久化设置与启用标记、启动 HTTP 服务器并登记到 `ServerRegistry`、更新 `httpRunning`/`_httpLogs`、拉起 `DebugServerService` | — |
| `stopHttp`（删除） | 停止 HTTP 文件服务：停止服务器实例，清空成员与 `ServerRegistry.httpServer` 引用、置运行标记 false，并把设置中的「启用」标记存为 false 使 App 重启后不再自动恢复 | 无参；读取成员变量 `httpServer` | 无返回；副作用：停止 HTTP 服务器、更新 `ServerRegistry.httpServer`/`httpRunning`、调用 `settings.setHttpEnabled(false)` | — |
| `autoRestoreHttp`（删除） | App 进程重启后自动恢复上次的 HTTP 文件服务：已运行则返回；延迟 300 毫秒后读取设置中的启用标记，若启用则用保存的根目录与端口调用 `startHttp` | 无参；读取 `settings.httpEnabled()`/`httpRoot()`/`httpPort()` 及 `httpRunning` 当前状态 | 无返回；副作用：条件满足时调用 `startHttp` 启动 HTTP 服务 | — |
| `create`（删除） | `FilesViewModel.Factory` 的创建方法：用应用全局 `settings` 构造并返回 `FilesViewModel` 实例 | 参数 `modelClass`（请求创建的 ViewModel 类型） | 返回 `FilesViewModel(DebugAssistApp.get().settings)` 实例（强转为 `T`） | — |
| `onCreate`（修改） | 应用 `Application` 初始化：在初始化全局 `app`/`settings`、创建通知渠道之后新增调用 `startBuiltInServers()`，使 TFTP/HTTP 文件服务随 App 进程创建自动启动，替代原「文件服务」页的手动启停 | 无参；在应用进程创建时由系统调用 | 无返回；副作用：初始化全局单例与通知渠道，并调用 `startBuiltInServers` 自启文件服务 | — |
| `GatewayScreen`（修改） | 设备扫描页：新增 `onOpenGateway` 回调参数，并在扫描结果列表上方新增「已连接网关 (N)」区块——从 `GatewaySessionRegistry` 取会话列表倒序遍历，逐个显示名称（clientId 优先、其次 MAC、再次 IP）、类型标签（zigbee中枢网关/plc中枢网关/设备）与连接状态（按 SSH/Telnet 状态判为已连接/连接中/已断开并配色），点击卡片跳转网关详情页；扫描结果的 `LazyColumn` 改为以 `weight(1f)` 占剩余高度 | 参数 `onOpenRouter`（路由器设备列表跳转回调）、`onOpenGateway`（网关详情跳转回调，收到 `ip` 与 `GwType`）、`vm`（`GatewayViewModel`，默认经 `Factory()` 创建）；读取 `GatewaySessionRegistry.sessions`/`clientIds`/`macs` 及各会话 SSH/Telnet 连接状态 | 无返回；渲染扫描页标题、本机 IP、扫描按钮、已连接网关卡片列表与扫描结果列表，点击网关卡片触发 `onOpenGateway(s.ip, s.type)`，进入页面时经 `LaunchedEffect` 调用 `vm.refreshLocalIp()` | — |
| `AppScaffold`（修改） | 应用主框架（抽屉 + 底部导航 + NavHost）：为 `GatewayScreen` 接入 `onOpenGateway` 回调，点击扫描页顶部的已连接网关卡片时导航到 `gateway_detail?ip=…&type=…` 详情路由；删除「文件服务」路由 `composable(Dest.FILES.route) { FilesScreen() }`（连同 import 与 `Dest.FILES` 枚举项），文件服务页不再可达 | 无参；使用内部 `rememberNavController`/`DrawerState`/当前目的地等状态 | 无返回；渲染抽屉、顶栏、底部导航与 NavHost 各路由页面；点击已连接网关时导航到网关详情页 | — |

<a id="commit-109"></a>

### 109. `34eaf43` fix: 已连接网关栏移到底部常驻（所有页面可见），扫描页恢复原布局

**时间**：2026-12-14 14:56:35 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+80 / −64 行

#### 109.1 提交更改描述

上一提交把已连接网关列表放在设备扫描页顶部，但它只在扫描页可见，还挤占了扫描结果区域。本次提交把该列表抽成独立组件 `ConnectedGatewaysBar`，改为常驻在底部导航栏正上方（`AppScaffold` 的 `bottomBar` 中先渲染网关栏再渲染 `NavigationBar`），从而在所有页面（扫描、详情、MQTT 等）都可见；栏内用横向 `LazyRow` 排列紧凑卡片，每张卡片显示名称（clientId/MAC/IP）、彩色状态圆点与连接状态文字，点击直接导航到该网关的详情页。同时扫描页 `GatewayScreen` 恢复原布局：移除 `onOpenGateway` 回调参数与顶部的已连接网关区块，扫描结果 `LazyColumn` 恢复为 `fillMaxSize`。这是一次对上一提交（108）界面方案的修正。

#### 109.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayScreen.kt` | 1 | 61 |
| 修改 | `ui/navigation/AppNavHost.kt` | 79 | 3 |

#### 109.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `ConnectedGatewaysBar` | `ui/navigation/AppNavHost.kt:314` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:70` |

#### 109.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非函数范围改动：`AppNavHost.kt` 新增 `androidx.compose.foundation.background`、`androidx.compose.foundation.layout.Arrangement`、`androidx.compose.foundation.lazy.LazyRow` import，以及 `ConnectedGatewaysBar` 的文档注释「底部常驻「已连接网关」栏：所有页面可见，点击进详情页。」。

#### 109.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ConnectedGatewaysBar`（新增） | 底部常驻的「已连接网关」栏：从 `GatewaySessionRegistry` 取会话列表（为空则整个不渲染），标题显示数量，横向 `LazyRow` 倒序为每个会话渲染紧凑卡片——名称（clientId 优先、其次 MAC、再次 IP）、按 SSH/Telnet 状态判定的状态圆点与「已连接/连接中/已断开」文字，点击卡片导航到 `gateway_detail?ip=…&type=…` 详情页 | 参数 `navController`（`NavController`，用于点击跳转）；读取 `GatewaySessionRegistry.sessions`/`clientIds`/`macs` 及各会话 SSH/Telnet 连接状态 | 无返回；渲染已连接网关横向卡片栏，点击卡片触发 `navController.navigate("gateway_detail?ip=…&type=…")` | — |
| `GatewayScreen`（修改） | 设备扫描页恢复原布局：移除上一提交加入的 `onOpenGateway` 回调参数、顶部「已连接网关」卡片区块及 `GatewaySessionRegistry` 相关状态读取，扫描结果的 `LazyColumn` 从 `weight(1f)` 恢复为 `fillMaxSize`，页面重新只保留标题/扫描按钮与扫描结果列表 | 参数 `onOpenRouter`（路由器设备列表跳转回调）、`vm`（`GatewayViewModel`，默认经 `Factory()` 创建） | 无返回；渲染扫描页标题、本机 IP、扫描/停止按钮、扫描进度与扫描结果设备卡片列表，点击设备触发连接，点击小米路由器触发 `onOpenRouter(routerIp)` | — |
| `AppScaffold`（修改） | 应用主框架：`bottomBar` 改为 `Column`，先渲染新组件 `ConnectedGatewaysBar(navController)`（底部常驻已连接网关栏）再渲染底部导航 `NavigationBar`，使网关栏在所有页面可见；同时移除传给 `GatewayScreen` 的 `onOpenGateway` 回调（跳转逻辑移入 `ConnectedGatewaysBar`） | 无参；使用内部 `rememberNavController`/`DrawerState`/当前目的地等状态 | 无返回；渲染抽屉、顶栏、底部常驻网关栏、底部导航与 NavHost 各路由页面；点击网关卡片时导航到网关详情页 | — |

<a id="commit-110"></a>

### 110. `29e2d7e` feat: 已连接网关作为动态 Tab 显示在底部导航栏（点击进详情页）

**时间**：2026-12-14 14:57:43 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+21 / −76 行

#### 110.1 提交更改描述

本次提交把已连接网关的展示方式从「底部导航栏上方的常驻卡片栏」改为「底部导航栏里的动态 Tab」：删除上一提交新增的 `ConnectedGatewaysBar` 组件及其在 `bottomBar` 中的 `Column` 包裹调用，改为直接在 `NavigationBar` 内、固定目的地 Tab 之后按会话列表倒序追加最多 3 个 `NavigationBarItem`——图标为 `Icons.Filled.Router`，标签取 clientId（无则 IP）末 6 位，选中态按「当前路由是 `gateway_detail?ip={ip}&type={type}` 且参数 `ip` 与该会话一致」判断，点击以 `launchSingleTop` 导航到对应网关详情页。对使用者的可见效果：已连接网关直接出现在底部导航栏末尾，点击即可进出详情页，不再有单独的网关栏区域。

#### 110.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/navigation/AppNavHost.kt` | 21 | 76 |

#### 110.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 删除 | `ConnectedGatewaysBar` | `ui/navigation/AppNavHost.kt:314`（父提交行号） |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:70` |

#### 110.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非函数范围改动：`AppNavHost.kt` 文件级删除一行空行与 `ConnectedGatewaysBar` 的文档注释「底部常驻「已连接网关」栏：所有页面可见，点击进详情页。」。

#### 110.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ConnectedGatewaysBar`（删除） | 上一提交的底部常驻已连接网关栏：从 `GatewaySessionRegistry` 取会话列表（为空不渲染），标题「已连接网关 (N)」，横向 `LazyRow` 倒序渲染卡片（名称 clientId/MAC/IP、按 SSH/Telnet 状态着色的状态圆点与「已连接/连接中/已断开」文字），点击导航到网关详情页；本次提交整体删除，功能并入底部导航栏的动态 Tab | 参数 `navController`（`NavController`，用于点击跳转）；读取 `GatewaySessionRegistry.sessions`/`clientIds`/`macs` 及各会话 SSH/Telnet 连接状态 | 无返回；渲染已连接网关横向卡片栏，点击卡片触发 `navController.navigate("gateway_detail?ip=…&type=…")` | — |
| `AppScaffold`（修改） | 应用主框架：`bottomBar` 恢复为单个 `NavigationBar`，移除 `ConnectedGatewaysBar` 调用；在固定目的地 Tab 之后新增动态网关 Tab——取 `GatewaySessionRegistry.sessions` 倒序前 3 个，每个渲染为 `NavigationBarItem`（图标 `Icons.Filled.Router`、标签为 clientId 末 6 位，按 SSH/Telnet 状态计算连接标记），选中态为当前路由是网关详情且参数 `ip` 匹配，点击以 `launchSingleTop` 导航到 `gateway_detail?ip=…&type=…` | 无参；读取 `GatewaySessionRegistry.sessions`/`clientIds` 及各会话 SSH/Telnet 状态、内部 `rememberNavController`/`DrawerState`/当前目的地等状态 | 无返回；渲染抽屉、顶栏、底部导航（固定 Tab + 最多 3 个已连接网关动态 Tab）与 NavHost 各路由页面，点击网关 Tab 导航到对应详情页 | — |

<a id="commit-111"></a>

### 111. `332c601` feat: 新增「已连接网关」底部 Tab（设备扫描与 MQTT 客户端之间），页面展示已连接网关，点击进详情页；详情页内再点同网关刷新重进

**时间**：2026-12-14 15:04:20 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+107 / −21 行

#### 111.1 提交更改描述

本次提交再次调整已连接网关的入口：放弃上一提交「动态追加到底部导航栏末尾」的方案，改为新增一个固定的底部 Tab「已连接网关」——`Dest` 枚举新增 `GATEWAYS`（路由 `gateways`，图标 `Icons.Filled.Devices`，按提交标题位于「设备扫描」与「MQTT 客户端」之间）。新增 `GatewaysScreen` 页面：纵向列表展示 `GatewaySessionRegistry` 中全部已连接网关会话，每张卡片显示名称（clientId/MAC/IP）、网关类型、IP 与连接状态，点击进入该网关详情页，另提供「断开」按钮调用 `GatewaySessionRegistry.disconnect` 断开会话。`AppScaffold` 移除动态网关 Tab 的渲染逻辑，改为注册 `Dest.GATEWAYS` 路由并为其接入 `onOpenGateway` 回调；回调里若当前已处于同一网关的详情页，则先弹栈回「已连接网关」页再重新导航进入，实现「详情页内再点同网关即刷新重进」。

#### 111.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `ui/gateway/GatewaysScreen.kt` | 91 | 0 |
| 修改 | `ui/navigation/AppNavHost.kt` | 16 | 21 |

#### 111.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `GatewaysScreen` | `ui/gateway/GatewaysScreen.kt:32` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:73` |

#### 111.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增文件 `ui/gateway/GatewaysScreen.kt`：含 `GatewaysScreen` 及其 import 与文档注释（「已连接网关页（底部 Tab）：显示所有已连接的网关（无则不显示任何条目），点击进入详情页；已在详情页时点击对应网关会重新进入（刷新）。」）。
- `AppNavHost.kt`：新增 `androidx.compose.material.icons.filled.Devices` 与 `GatewaysScreen` 的 import；`Dest` 枚举新增 `GATEWAYS("gateways", "已连接网关", Icons.Filled.Devices)` 底部导航项。

#### 111.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewaysScreen`（新增） | 「已连接网关」底部 Tab 页：从 `GatewaySessionRegistry` 取会话列表倒序放入 `LazyColumn`，每张卡片显示名称（clientId 优先、其次 MAC、再次 IP）、类型标签（zigbee中枢网关/plc中枢网关/设备）、IP 与连接状态（按 SSH/Telnet 状态判为已连接/连接中/已断开并配色），点击卡片回调 `onOpenGateway` 进详情页，右侧「断开」按钮在协程中调用 `GatewaySessionRegistry.disconnect(s.ip)` 断开会话 | 参数 `onOpenGateway`（点击网关卡片的回调，收到 `ip` 与 `GwType`）；读取 `GatewaySessionRegistry.sessions`/`clientIds`/`macs` 及各会话 SSH/Telnet 连接状态 | 无返回；渲染已连接网关列表卡片（含「断开」按钮），点击卡片触发 `onOpenGateway(s.ip, s.type)`，点击断开触发 `GatewaySessionRegistry.disconnect` | — |
| `AppScaffold`（修改） | 应用主框架：移除上一提交在 `NavigationBar` 末尾动态追加网关 Tab 的逻辑（含 `sessions`/`clientIds` 读取与 `NavigationBarItem` 渲染），底部导航恢复为固定 `Dest.entries`；NavHost 新增 `Dest.GATEWAYS` 路由渲染 `GatewaysScreen`，其 `onOpenGateway` 回调判断当前已在同 `ip` 的 `gateway_detail` 详情页时先 `popBackStack` 回「已连接网关」页，再以 `launchSingleTop` 导航到 `gateway_detail?ip=…&type=…`，实现同网关点击刷新重进 | 无参；使用内部 `rememberNavController`/`DrawerState`/当前目的地与返回栈参数等状态 | 无返回；渲染抽屉、顶栏、底部导航（含新「已连接网关」Tab）与 NavHost 各路由页面；点击网关卡片导航（或刷新）到对应详情页 | — |

<a id="commit-112"></a>

### 112. `1add0a4` fix: 详情页点底部「已连接网关」Tab 直接弹栈返回该页（栈中无该页则正常导航）

**时间**：2026-12-14 15:06:26 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+11 / −0 行

#### 112.1 提交更改描述

详情页点击底部导航栏的「已连接网关」Tab 之前走的是普通 `navigate` 逻辑，会在返回栈上再压入一个网关列表页，返回时需要多次点击才能退出，且可能重复建页。本次提交为 `Dest.GATEWAYS` 增加了与「设备扫描」Tab 类似的专门处理：在详情页点击时先调用 `popBackStack` 弹栈直接回到已存在的该页（`saveState = true` 保留页面状态），弹栈后若当前目的地仍不是该页（说明栈里本来没有它，例如从扫描页直接进入详情），再按常规方式 `navigate` 过去。仅修改 `AppNavHost.kt` 中 `AppScaffold` 一个函数，无新增或删除函数。

#### 112.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/navigation/AppNavHost.kt` | 11 | 0 |

#### 112.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:73` |

#### 112.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 112.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AppScaffold`（修改） | 应用主脚手架与底部导航：点击底部「已连接网关」Tab 时改为先用 `popBackStack` 弹栈回到栈中已有的该页（保留状态），若栈中没有该页（如从扫描页直接进详情）则再按常规方式导航过去；「设备扫描」Tab 的弹栈处理、侧边栏抽屉与顶栏逻辑不变 | 无参；Composable，读取 `rememberNavController` 的当前返回栈目的地 `currentDestination` 及各 `Dest` 枚举项 | 无返回；渲染 `ModalNavigationDrawer` 侧边栏（`GatewayDrawer`）、顶栏 `TopAppBar` 和底部 `NavigationBar`，并在点击各 Tab 时驱动 `navController` 弹栈或导航 | — |

<a id="commit-113"></a>

### 113. `53427fa` feat: 「已连接网关」列表回归侧边栏（Tab 移除），侧边栏/顶栏去掉「调试助手」标题，新增「关于」Tab（版本号+检查更新下载 APK）

**时间**：2026-12-14 15:35:37 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：5 个文件，+211 / −122 行

#### 113.1 提交更改描述

本次提交重构导航结构并新增「关于」页：底部导航的「已连接网关」Tab 被移除，`Dest` 枚举中的 `GATEWAYS` 项替换为 `ABOUT`（图标由 `Icons.Filled.Devices` 换为 `Icons.Filled.Info`），已连接网关列表只保留在侧边栏抽屉中；顶栏 `TopAppBar` 标题与侧边栏顶部的「调试助手」文字均被去掉（顶栏标题改为空）。新增 `AboutScreen`（新文件 `ui/about/AboutScreen.kt`）：展示应用版本名、版本号和用途，并可检查更新——用户填写返回 `versionName/apkUrl/notes` JSON 的更新服务器地址，App 经 `HttpURLConnection` 拉取清单并与当前版本比较，发现新版本时弹出对话框，确认后用系统 `DownloadManager` 下载 APK 到公共下载目录，完成后在通知栏点击安装。`SettingsRepository` 相应新增 `update_url` 偏好的读写；原「已连接网关」Tab 页 `GatewaysScreen.kt` 整个删除，导航图中 `gateways` 路由（及其详情页刷新逻辑）被移除并新增 `about` 路由；`AndroidManifest.xml` 补充 `WRITE_EXTERNAL_STORAGE` 权限（`maxSdkVersion="28"`）以支持写入公共下载目录。

#### 113.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/src/main/AndroidManifest.xml` | 1 | 0 |
| 修改 | `data/SettingsRepository.kt` | 8 | 0 |
| 新增 | `ui/about/AboutScreen.kt` | 198 | 0 |
| 删除 | `ui/gateway/GatewaysScreen.kt` | 0 | 91 |
| 修改 | `ui/navigation/AppNavHost.kt` | 4 | 31 |

#### 113.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `updateUrl` | `data/SettingsRepository.kt:179` |
| 新增 | `setUpdateUrl` | `data/SettingsRepository.kt:183` |
| 新增 | `AboutScreen` | `ui/about/AboutScreen.kt:45` |
| 新增 | `checkUpdate` | `ui/about/AboutScreen.kt:68` |
| 新增 | `downloadApk` | `ui/about/AboutScreen.kt:110` |
| 新增 | `InfoLine` | `ui/about/AboutScreen.kt:189` |
| 删除 | `GatewaysScreen` | `ui/gateway/GatewaysScreen.kt:32`（父提交行号） |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:72` |
| 修改 | `GatewayDrawer` | `ui/navigation/AppNavHost.kt:219` |

#### 113.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `UPDATE_URL`（`SettingsRepository` 的 `Keys` 中，`stringPreferencesKey("update_url")`）及注释「检查更新的版本清单地址」；新增 `updateUrl()`/`setUpdateUrl()` 对应读写。
- 新增私有数据类 `UpdateInfo`（`ui/about/AboutScreen.kt`），承载更新清单的 `versionName`/`apkUrl`/`notes` 三个字段；新文件还包含约 40 行 import 与文件级注释。
- `Dest` 枚举项 `GATEWAYS("gateways", "已连接网关", Icons.Filled.Devices)` 删除，替换为 `ABOUT("about", "关于", Icons.Filled.Info)`；`AppNavHost.kt` 的 import 由 `GatewaysScreen`/`Devices` 改为 `Info`。
- 删除文件 `ui/gateway/GatewaysScreen.kt`（整文件 91 行，含 import 与文件级 KDoc）。
- 非 Kotlin 文件：`AndroidManifest.xml` 新增一行 `<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />`。

#### 113.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `updateUrl`（新增） | 从 DataStore 读取检查更新用的版本清单地址：取 `Keys.UPDATE_URL` 键，空白时回退为空字符串 | 无参；读取 `context.dataStore` 中 `update_url` 偏好（由关于页填写保存） | 返回 `Flow<String>`，为已保存的更新服务器地址（未设置时为空串） | — |
| `setUpdateUrl`（新增） | 把检查更新的版本清单地址写入 DataStore 的 `update_url` 键，供下次打开关于页时回显 | `url: String`，更新服务器地址（来自关于页输入框，调用前已 trim） | 返回 `Unit`（`edit` 结果）；副作用：写入 DataStore 偏好 `update_url` | — |
| `AboutScreen`（新增） | 关于页：卡片展示「调试助手」版本名、版本号（API 28+ 用 `longVersionCode`）与用途，下方卡片提供更新服务器地址输入框和「检查更新」按钮，检查到新版本时弹出 `AlertDialog`（含更新说明），确认后调用 `downloadApk` 下载安装包 | 无参；读取 `LocalContext` 的 `packageManager` 包信息（versionName/versionCode）、`DebugAssistApp.get().settings` 的 `updateUrl()` 流、页面状态 `updateUrl`/`checking`/`status`/`updateInfo` | 无返回；渲染版本信息卡片、更新地址输入框与状态文字，弹出「发现新版本」对话框（「下载安装包」/「稍后再说」） | — |
| `checkUpdate`（新增） | 检查更新：地址为空则提示；否则在 IO 线程用 `HttpURLConnection`（8 秒超时、`User-Agent: Mozilla/5.0`）拉取 JSON 清单并解析为 `UpdateInfo`，顺带把当前地址保存回设置；清单缺 `versionName`/`apkUrl` 报格式错误，与当前版本相同提示已是最新，否则置 `updateInfo` 触发新版本对话框；异常写入 `status` | 无参；读取输入框状态 `updateUrl`、当前版本名 `versionName`、`settings`（用于持久化地址） | 返回 `Unit`；副作用：发起 HTTP GET 请求、调用 `settings.setUpdateUrl` 保存地址、更新 `status`/`updateInfo`/`checking` 状态驱动 UI | — |
| `downloadApk`（新增） | 用系统 `DownloadManager` 下载新版本 APK：构造 `DownloadManager.Request`（文件名 `debug_assist_<版本名>.apk`，存到公共下载目录 `DIRECTORY_DOWNLOADS`，MIME 为 APK 包，下载完成显示通知）并入队，更新状态提示到通知栏安装；异常写 `status` | `info: UpdateInfo`，新版本信息（取其 `apkUrl` 作为下载地址、`versionName` 拼文件名） | 返回 `Unit`；副作用：向系统 `DownloadManager` 提交下载任务、更新 `status` 文案 | — |
| `InfoLine`（新增） | 关于页信息行的私有 Composable：一行内左右两端分别显示标签与取值，取值用等宽字体 | `label: String` 标签（如「版本」「用途」）；`value: String` 取值（版本名、版本号等） | 无返回；渲染一个两端对齐的 `Row`（左侧 `Text` 标签、右侧等宽 `Text` 值） | — |
| `GatewaysScreen`（删除） | 原「已连接网关」底部 Tab 页：用 `LazyColumn` 按会话倒序渲染已连接网关卡片，主行显示 `clientId`（未知回退 MAC、IP），副行显示「类型 · IP · 已连接/连接中/已断开」状态文案并着色，卡片可点击进入详情、附「断开」按钮（经 `GatewaySessionRegistry.disconnect` 断开）；本提交随 Tab 移除而整页删除 | `onOpenGateway: (String, GwType) -> Unit`，点击网关卡片时的回调（IP 与网关类型）；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` 状态流 | 无返回；渲染全屏网关列表（卡片含状态色与断开按钮），点击回调 `onOpenGateway` | — |
| `AppScaffold`（修改） | 应用主脚手架：顶栏标题由「调试助手」改为空；底部 Tab 因 `Dest` 枚举把 `GATEWAYS` 换成 `ABOUT` 而变为「关于」，原「已连接网关」Tab 的专门弹栈逻辑随之删除；导航图移除 `gateways` 路由及其 `GatewaysScreen` 调用（含已在详情页时先弹栈刷新的逻辑），新增 `about` 路由挂载 `AboutScreen`；其余路由与抽屉逻辑不变 | 无参；Composable，读取 `navController` 当前返回栈目的地与 `Dest` 枚举 | 无返回；渲染侧边栏抽屉、顶栏（无标题仅菜单按钮）、底部 `NavigationBar` 与 `NavHost` 各页面，点击 Tab 驱动导航 | — |
| `GatewayDrawer`（修改） | 侧边栏抽屉：删除顶部「调试助手」标题文字项，其余不变——先列各 `Dest` 导航入口（含新「关于」），再显示「已连接网关 (数量)」分组与网关卡片（clientId/MAC/IP、类型·连接状态着色、断开按钮），点击卡片回调打开详情页 | `onNavigateDest: (Dest) -> Unit` 点击导航项回调；`onOpenGateway: (String, GwType) -> Unit` 点击网关卡片回调；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` | 无返回；渲染 `ModalDrawerSheet` 内的 `LazyColumn`（导航项 + 已连接网关列表），点击时分别调用两个回调 | — |

<a id="commit-114"></a>

### 114. `954cd8a` fix: 恢复底部「已连接网关」Tab（设备扫描与 MQTT 客户端之间），保留关于 Tab

**时间**：2026-12-14 15:37:36 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+117 / −0 行

#### 114.1 提交更改描述

上一次提交（`53427fa`）把「已连接网关」从底部 Tab 移除后，本提交将其恢复：`Dest` 枚举重新加入 `GATEWAYS("gateways", "已连接网关", Icons.Filled.Devices)` 项，位置排在「设备扫描」与「MQTT 客户端」之间，关于 Tab 保留。同时重建了被删除的 `GatewaysScreen.kt`（列表内容与删除前一致：按会话倒序显示网关卡片、状态着色、断开按钮），并在导航图中恢复 `gateways` 路由——点击卡片打开详情页，若已在同一详情页则先弹栈再重新进入以刷新页面；底部 Tab 点击也恢复了提交 112 引入的专门处理（从详情页点击时直接弹栈回该页，栈中无该页则正常导航）。这是一次对 113 部分改动的回退修补：侧边栏不再重复展示入口的调整被保留，但底部 Tab 与列表页回归。

#### 114.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `ui/gateway/GatewaysScreen.kt` | 91 | 0 |
| 修改 | `ui/navigation/AppNavHost.kt` | 26 | 0 |

#### 114.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `GatewaysScreen` | `ui/gateway/GatewaysScreen.kt:32` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:75` |

#### 114.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增文件 `ui/gateway/GatewaysScreen.kt`：除 `GatewaysScreen` 函数外还包含 31 行 import 与文件级 KDoc（说明该页为底部 Tab 的已连接网关列表）。
- `AppNavHost.kt` 文件级：新增 import `androidx.compose.material.icons.filled.Devices` 与 `com.atlantz.debugassist.ui.gateway.GatewaysScreen`。
- `Dest` 枚举新增条目 `GATEWAYS("gateways", "已连接网关", Icons.Filled.Devices)`（插在 `GATEWAY` 与 `MQTT` 之间）。

#### 114.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewaysScreen`（新增） | 重新加入的「已连接网关」底部 Tab 页：用 `LazyColumn` 按 `GatewaySessionRegistry` 会话倒序渲染网关卡片，主行显示 `clientId`（未知时回退 MAC、IP），副行按 SSH/Telnet 会话状态显示「类型 · IP · 已连接/连接中/已断开」并着色，卡片点击回调打开详情，卡片内「断开」按钮经 `GatewaySessionRegistry.disconnect` 断开该网关 | `onOpenGateway: (String, GwType) -> Unit`，点击网关卡片时的回调（IP 与网关类型）；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` 状态流 | 无返回；渲染全屏已连接网关列表（状态着色、断开按钮），点击卡片回调 `onOpenGateway` | — |
| `AppScaffold`（修改） | 应用主脚手架：底部导航恢复「已连接网关」Tab——为 `Dest.GATEWAYS` 增加点击处理（从详情页点击先 `popBackStack` 弹栈回该页并保留状态，栈中无该页则再常规导航），并在导航图中恢复 `gateways` 路由挂载 `GatewaysScreen`：点击卡片导航到 `gateway_detail?ip=…&type=…`，若已在同一 IP 的详情页则先弹栈再重进以刷新；「关于」Tab 及其余逻辑不变 | 无参；Composable，读取 `navController` 当前返回栈目的地（含详情页路由参数 `ip`）与 `Dest` 枚举 | 无返回；渲染侧边栏抽屉、顶栏（无标题）、底部 `NavigationBar`（含恢复的「已连接网关」Tab）与 `NavHost` 各页面，点击 Tab/卡片驱动导航 | — |

<a id="commit-115"></a>

### 115. `a91d0a1` feat: 底部「已连接网关」Tab 直接渲染当前网关详情页（不显示列表）；侧边栏只保留已连接网关列表，点击切换 Tab 详情

**时间**：2026-12-14 15:41:57 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+25 / −114 行

#### 115.1 提交更改描述

本次提交调整「已连接网关」的信息架构：底部 Tab 不再显示网关列表，而是直接渲染「当前网关」的详情页。`GatewaySessionRegistry` 新增 `_currentIp`/`currentIp` 状态（`StateFlow<String?>`）和 `setCurrent(ip, type)` 方法用于登记当前网关；`DeviceConnector.connect` 在建立会话前也会把该网关设为当前网关（扫描页连接进入即生效）。`GatewaysScreen` 被重写为无参 Composable：按 `currentIp` 从会话中找到当前网关（找不到则回退最近一个会话），直接内嵌 `GatewayDetailScreen`，没有任何已连接网关时不渲染内容。侧边栏抽屉随之精简——移除各页面导航入口（`onNavigateDest` 及 `Dest` 列表被删），只保留「已连接网关」列表；点击卡片改为调用 `setCurrent` 后弹栈/导航到底部「已连接网关」Tab，由该 Tab 显示详情，原先从抽屉直接 `navigate` 到 `gateway_detail` 路由的方式不再使用（该路由本身仍保留）。

#### 115.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewaySessionRegistry.kt` | 10 | 0 |
| 修改 | `ui/gateway/GatewaysScreen.kt` | 8 | 79 |
| 修改 | `ui/navigation/AppNavHost.kt` | 7 | 35 |

#### 115.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `setCurrent` | `net/gateway/GatewaySessionRegistry.kt:35` |
| 修改 | `connect` | `net/gateway/GatewaySessionRegistry.kt:110` |
| 修改 | `GatewaysScreen` | `ui/gateway/GatewaysScreen.kt:12` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:75` |
| 修改 | `GatewayDrawer` | `ui/navigation/AppNavHost.kt:232` |

#### 115.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `_currentIp`（`GatewaySessionRegistry` 内，`MutableStateFlow<String?>`）与对外只读的 `currentIp: StateFlow<String?>`，附注释「当前网关（底部『已连接网关』Tab 直接显示其详情页；侧边栏点击时切换）」。
- `GatewaysScreen.kt` 文件级：删除列表页所需的大量 import（`LazyColumn`/`Card`/`TextButton` 等），文件 KDoc 改写为「不显示设备列表，直接渲染当前网关的详情页；当前网关由侧边栏点击 / 扫描连接时设定；没有已连接网关时什么都不显示」。

#### 115.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setCurrent`（新增） | 登记当前网关：把 `_currentIp` 置为指定 IP 并调用 `getOrCreate(ip, type)` 确保该网关的会话条目存在，供底部「已连接网关」Tab 直接渲染其详情页 | `ip: String`，网关 IP；`type: GwType`，网关类型（来自侧边栏点击或扫描连接） | 返回 `Unit`；副作用：更新 `_currentIp` 状态流（UI 响应切换详情），必要时在注册表中创建会话条目 | — |
| `connect`（修改） | 建立网关会话并自动登录：在 `getOrCreate` 之后新增调用 `setCurrent(ip, type)` 把该网关登记为当前网关；后续逻辑不变——已连接/连接中则直接返回，PLC 走 Telnet（默认密码 `1234321`，登录后从 `/customer/jinyun/mqtt.info` 抓 `clientId`/MAC），其余走 SSH（默认密码 `admin`，连接后用 `ifconfig` 查 MAC 并推导 `clientId`/型号） | `ip: String`，网关 IP；`type: GwType`，网关类型（决定走 Telnet 还是 SSH 及默认凭据）；读取 `SettingsRepository.deviceCred(ip)` 已存凭据、注册表会话状态 | 返回 `Unit`；副作用：新增登记当前网关 `currentIp`，并经 SSH/Telnet 连接、自动登录、保存凭据、登记 `clientId`/MAC/型号 | — |
| `GatewaysScreen`（修改） | 由网关列表页改为直接渲染当前网关详情页：签名去掉 `onOpenGateway` 参数；从注册表取 `currentIp` 匹配会话条目（无匹配时回退最近一个会话），找到则内嵌 `GatewayDetailScreen(ip, type)`，没有任何会话时不渲染任何内容；原 `LazyColumn` 卡片列表、状态着色与断开按钮逻辑全部删除 | 无参；读取 `GatewaySessionRegistry` 的 `sessions` 与 `currentIp` 状态流 | 无返回；渲染当前网关的 `GatewayDetailScreen` 详情页（无当前网关时为空白） | — |
| `AppScaffold`（修改） | 应用主脚手架：抽屉回调只剩 `onOpenGateway`——点击侧边栏网关卡片改为先 `GatewaySessionRegistry.setCurrent(ip, type)` 设定当前网关，再弹栈/导航到底部「已连接网关」Tab（该 Tab 内部直接渲染详情页），不再 `navigate` 到 `gateway_detail` 路由；删除 `onNavigateDest` 及其导航分支，`gateways` 路由改挂无参 `GatewaysScreen()`（原列表回调与「已在详情页先弹栈刷新」逻辑删除）；其余 Tab 处理不变 | 无参；Composable，读取 `navController` 当前返回栈目的地与 `Dest` 枚举、注册表 `setCurrent` | 无返回；渲染抽屉（仅网关列表）、顶栏、底部 `NavigationBar` 与 `NavHost` 各页面，侧边栏点击切换当前网关并跳转 Tab | — |
| `GatewayDrawer`（修改） | 侧边栏抽屉精简为纯网关列表：签名移除 `onNavigateDest: (Dest) -> Unit` 参数，删除 `Dest.entries` 导航入口区块（图标+文字行），只保留「已连接网关 (数量)」标题、空态提示与网关卡片（clientId/MAC、类型·IP·连接状态着色、断开按钮），点击卡片回调 `onOpenGateway` | `onOpenGateway: (String, GwType) -> Unit`，点击网关卡片回调；读取 `GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` | 无返回；渲染 `ModalDrawerSheet` 内的 `LazyColumn`（已连接网关卡片列表），点击卡片调用 `onOpenGateway` | — |

<a id="commit-116"></a>

### 116. `df409a5` feat: 扫描页只显示路由器/zigbee/PLC 网关（MAC 前缀 C49894/4C5A00/1020BA 为主，端口指纹兜底），其余设备隐藏

**时间**：2026-12-14 16:18:46 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+18 / −1 行

#### 116.1 提交更改描述

扫描页此前会列出局域网内所有发现的设备（含 3.5 寸屏、SSH/MQTT 杂项设备），本提交将其过滤为只显示路由器、zigbee 中枢网关和 PLC 中枢网关。`LanScanner` 新增伴生属性 `GATEWAY_MAC_PREFIXES`（`C49894`/`4C5A00`/`1020BA`，按注释分别对应 zigbee、PLC 有线、PLC 无线）作为主要识别依据，并新增 `visible(ScannedDevice)` 判定函数：路由器直接显示；已被端口指纹（zigbee=22+1883、PLC=23+1883）识别为非 `GENERIC` 类型的设备直接显示；其余设备只有 MAC（去冒号大写）命中前缀表才显示，无 MAC 则隐藏。`GatewayScreen` 采集到全量设备列表 `devicesAll` 后先经 `LanScanner.visible` 过滤再渲染，空态提示、扫描进度等其余逻辑不变。对使用者可见的效果是扫描结果列表不再出现无关设备。

#### 116.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/scan/LanScanner.kt` | 15 | 0 |
| 修改 | `ui/gateway/GatewayScreen.kt` | 3 | 1 |

#### 116.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `visible` | `net/scan/LanScanner.kt:77` |
| 修改 | `GatewayScreen` | `ui/gateway/GatewayScreen.kt:39` |

#### 116.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性 `GATEWAY_MAC_PREFIXES`（`LanScanner` 内，`private val`，`listOf("C49894", "4C5A00", "1020BA")`），注释「现场网关 MAC 前缀（主识别依据）：zigbee / PLC有线 / PLC无线」。
- `LanScanner.kt` 类内新增两段非函数 KDoc 注释，说明可见性规则：网关识别以 MAC 前缀为主、端口指纹（zigbee=22+1883、PLC=23+1883）兜底，其余设备（含 3.5 寸屏、SSH/MQTT 杂项）隐藏。

#### 116.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `visible`（新增） | 判定扫描到的设备是否在扫描页显示：路由器直接可见；端口指纹已识别为 zigbee/PLC（`gwType` 非 `GENERIC`）的设备直接可见；其余设备取 MAC 去冒号大写后逐一比对 `GATEWAY_MAC_PREFIXES`（C49894/4C5A00/1020BA）前缀命中才可见，无 MAC 的设备一律隐藏 | `d: ScannedDevice`，扫描发现的设备（取其 `isRouter`、`gwType`、`mac` 字段） | 返回 `Boolean`，`true` 表示该设备应显示在扫描结果列表中 | — |
| `GatewayScreen`（修改） | 设备扫描页：把原来直接渲染的 `vm.devices` 改为先收为 `devicesAll`，再经 `LanScanner.visible` 过滤成 `devices` 用于渲染，使列表只显示路由器/zigbee/PLC 网关；本机 IP 展示、扫描/停止按钮、进度条、空态提示卡片与设备卡片点击逻辑不变 | 无参（带默认值 `onOpenRouter: (String) -> Unit` 与 `vm: GatewayViewModel`）；读取 ViewModel 的 `scanState`/`devices`/`progress`/`localIp` 状态流、本机 IP 推导 `routerIp` | 无返回；渲染扫描页顶部信息与按钮、扫描进度、过滤后的设备卡片列表（点击连接并加入侧边栏）及底部说明文字 | — |

<a id="commit-117"></a>

### 117. `2d24322` feat: 详情页顶部显示网关类型标识（zigbee中枢网关/plc中枢网关）+ IP

**时间**：2026-12-14 16:19:51 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+25 / −0 行

#### 117.1 提交更改描述

网关详情页此前没有明显的网关身份标识，用户难以一眼分辨当前调试的是哪类设备。本提交在详情页内容区顶部新增一行标识：左侧按 ViewModel 的网关类型显示「zigbee中枢网关」/「plc中枢网关」（`GENERIC` 设备显示「设备」），用主题主色、`titleMedium` 字体突出；右侧以等宽字体、次要色显示网关 IP。该行渲染在连接状态栏和 Tab 栏之前，其余内容（Tab 组成、状态栏、各 Tab 页切换逻辑）不变。仅修改 `GatewayDetailScreen` 一个函数，无新增或删除函数。

#### 117.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 25 | 0 |

#### 117.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:52` |

#### 117.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 117.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewayDetailScreen`（修改） | 网关详情页：在页面顶部（状态栏与 Tab 栏之上）新增一行网关标识——左侧按 `vm.type` 映射类型文案（`ZIGBEE`→「zigbee中枢网关」、`PLC`→「plc中枢网关」、`GENERIC`→「设备」）以主色显示，右侧等宽字体显示 IP；其余不变（按类型构建 Tab 列表、GENERIC 自动探测 OpenWrt、渲染终端/IPK/日志/网关信息/数据库等 Tab） | `ip: String`，网关 IP（用于显示及构造 ViewModel key/工厂）；`type: GwType`，网关类型（构建 Tab 列表与 ViewModel）；读取 `vm.type`、`vm.overview`/`openwrtDetected`/`terminalState`/`gwInfo` 等状态 | 无返回；渲染顶部类型标识行（类型文案 + IP）、连接状态栏、`TabRow` 及当前 Tab 内容页 | — |

<a id="commit-118"></a>

### 118. `d6bfba9` feat: 设备列表独立 Tab（第二位）；网关信息移到第一位；Tab 标签缩短 + ScrollableTabRow 修复小屏两行折叠

**时间**：2026-12-14 16:27:22 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+215 / −151 行

#### 118.1 提交更改描述

网关详情页的 Tab 结构本次重组：原先嵌在「网关信息」页（zigbee 的 `WebTab`、PLC 的 `PlcInfoTab`）里的子设备卡片和子设备日志卡被整体抽出，成为独立的「设备列表」Tab，排在第二位，「网关信息」移到第一位；标签「IPK 管理」缩短为「IPK」，避免小屏上标签换行折叠。Tab 行由 `TabRow` 换成 `ScrollableTabRow`（edgePadding 8.dp）以支持横向滚动，修复小屏两行折叠问题。PLC 类型网关的 Tab 列表也相应插入「设备列表」。对使用者的可见效果：子设备卡片（含升级/删除）与子设备日志在单独的 Tab 中查看和操作，网关信息页更精简。

#### 118.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 215 | 151 |

#### 118.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:645` |
| 新增 | `DeviceLogsCard` | `ui/gateway/GatewayDetailScreen.kt:778` |
| 新增 | `PlcDeviceListContent` | `ui/gateway/GatewayDetailScreen.kt:858` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:52` |
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:442` |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:1098` |

#### 118.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 文件级注释调整：新增「设备列表 Tab（zigbee/PLC 子设备 + 子设备日志）」分区注释及 `DeviceLogsCard` 的 KDoc（注明 POST /log/list），删除原「配网卡」注释行。

#### 118.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceListTab`（新增） | 新的「设备列表」Tab：PLC 网关转调 `PlcDeviceListContent`；zigbee 网关读取 overview 与会话注册表，两列渲染子设备卡片（在线状态、厂商/版本/模组/添加时间），每卡带「升级」（弹出 `OtaUpgradeDialog`）和「删除」（确认弹窗后调 `vm.deleteDevice`）按钮，底部附子设备日志卡 | 参数 `vm`（`GatewayDetailViewModel`）；读取 `vm.type`、`vm.overview`、`vm.deviceMeta`，`GatewaySessionRegistry` 的 `clientIds`/`models`/`versions`（取网关 MAC 与型号版本） | 无返回；渲染设备列表 Tab UI；进入时 `LaunchedEffect` 自动调 `vm.fetchDeviceLogs()`；点升级设置 `otaTarget` 弹出 OTA 升级弹窗；确认删除调 `vm.deleteDevice(name)` 经网关移除子设备 | — |
| `DeviceLogsCard`（新增） | 子设备日志卡：收集 `deviceLogs` 及来源过滤状态，动态生成「全部」加前 3 个来源的 `FilterChip`（标签取来源末 6 位）按来源过滤，倒序展示最近 100 条（时间、来源、内容截断 200 字），提供「刷新」按钮重新拉取日志 | 参数 `vm`（`GatewayDetailViewModel`）；读取 `vm.deviceLogs`、`vm.deviceLogsLoading`、`vm.logSourceFilter` | 无返回；渲染日志卡片 UI；点「刷新」调 `vm.fetchDeviceLogs()`（POST /log/list，经 ViewModel 间接执行）；点过滤片调 `vm.setLogSourceFilter(...)` | — |
| `PlcDeviceListContent`（新增） | PLC 网关的子设备列表内容：读取 `plcDevices`（随数据库 Tab 下载 `lme_devices.db` 更新）与 `plcInfo`，两列渲染卡片（名称、MAC、型号、房间），每卡「升级」按钮按 zhiju 厂商、`zigbeeProto=false`、defaultType=plc 组装 `OtaTarget` 弹出升级弹窗，列表为空时提示去数据库 Tab 拉取 | 参数 `vm`（`GatewayDetailViewModel`）；读取 `vm.plcDevices`、`vm.plcInfo`，`GatewaySessionRegistry.clientIds`（取网关 MAC 作为 parentMac/gatewayMac） | 无返回；渲染 PLC 子设备卡片列表 UI；点「升级」设置 `otaTarget` 弹出 `OtaUpgradeDialog` | — |
| `GatewayDetailScreen`（修改） | 调整网关详情页 Tab 结构：zigbee Tab 改为「网关信息、设备列表、终端、IPK、日志、数据库」（网关信息第一、设备列表第二、标签缩短），PLC 在「网关信息」后插入「设备列表」；`TabRow` 换成 `ScrollableTabRow`（edgePadding 8.dp）支持横向滚动，路由中「设备列表」指向新 `DeviceListTab`、「IPK」仍指 `IpkTab` | 参数 `ip`（网关 IP，作 ViewModel key）、`type`（`GwType` 网关类型）；读取 `vm.overview`、`vm.openwrtDetected`（GENERIC 时探测 OpenWrt 决定是否加 IPK Tab）、`vm.terminalState`、`vm.gwInfo` | 无返回；渲染网关详情页框架（类型标识行、状态栏、`ScrollableTabRow`、Tab 内容路由）；GENERIC 类型进入时 `LaunchedEffect` 调 `vm.detectOpenwrt()` | — |
| `WebTab`（修改） | zigbee 网关信息页瘦身：删除内嵌的子设备卡片网格（含升级/删除弹窗）与子设备日志卡（已迁往新 `DeviceListTab`），保留 HTTP 地址展示、刷新按钮、8080 配网确认弹窗及 overview 信息卡片 | 参数 `vm`（`GatewayDetailViewModel`）；读取 `vm.overview`、`vm.overviewError`、`vm.overviewLoading`、`vm.pairingSeconds`，`GatewaySessionRegistry` 的 `clientIds`/`models`/`versions` | 无返回；渲染网关信息 Tab UI；进入时自动 `vm.fetchOverview()`，点「刷新」调 `vm.fetchOverview(force = true)`，确认配网调 `vm.startPairingHttp()` | — |
| `PlcInfoTab`（修改） | PLC 网关信息页瘦身：删除内嵌的子设备卡片网格（已迁往新 `PlcDeviceListContent`），保留自动 telnet 连接、网关信息刷新按钮、网关固件升级入口（MQTT 直连，MAC 从 UDP 心跳注册表取）及网关信息、云端 MQTT 连接信息卡片 | 参数 `vm`（`GatewayDetailViewModel`）；读取 `vm.plcInfo`（含型号/版本/MQTT 连接信息）、`vm.plcDevices`、`vm.plcInfoLoading`/`plcInfoError`，注册表 `clientIds`/`models`/`versions` | 无返回；渲染 PLC 网关信息 Tab UI；进入时 `LaunchedEffect` 依次调 `vm.connectTerminal()` 和 `vm.loadPlcGatewayInfo()`；点「刷新」调 `loadPlcGatewayInfo(force = true)`；点「升级网关固件」设置 `otaTarget` 弹出升级弹窗 | — |

<a id="commit-119"></a>

### 119. `44c7594` feat: 设备卡片新增「控制」——扒自网关 8080 管理页：物模型读取(tsl/get)+属性读取(attribute/get)+属性下发(attribute/set 扁平格式实测)

**时间**：2026-12-14 16:35:12 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+249 / −0 行

#### 119.1 提交更改描述

本次提交为设备列表 Tab 的子设备卡片新增「控制」能力：协议扒自网关 8080 端口管理页的前端 JS 并实测确认，通过网关 HTTP API 三步实现——`POST /thing/tsl/get` 按 productKey 读取物模型（data.tslJson 中 properties[] 含 identifier/name/accessMode/dataType），`POST /thing/attribute/get` 按 deviceName 读取属性当前值（data 数组 [{attribute, value}]），`POST /thing/attribute/set` 以扁平载荷 `{deviceName, 属性:值,...}` 下发属性（值统一按字符串）。新增 `TslProperty` 数据类与 API 客户端三个方法，ViewModel 增加薄封装（`controlSet` 附带配对日志），UI 侧新增控制弹窗 `DeviceControlDialog`：按物模型属性逐项渲染控件，bool/enum 显示可选值 FilterChip，其余类型显示文本框（标注当前值与单位），点「下发」即写单个属性并回显结果。在线子设备卡片上出现「控制」按钮，点开即可查看并控制该设备。

#### 119.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 69 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 169 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 11 | 0 |

#### 119.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `getDeviceTsl` | `net/gateway/GatewayApiClient.kt:228` |
| 新增 | `getDeviceAttributes` | `net/gateway/GatewayApiClient.kt:253` |
| 新增 | `setDeviceAttributes` | `net/gateway/GatewayApiClient.kt:271` |
| 新增 | `DeviceControlDialog` | `ui/gateway/GatewayDetailScreen.kt:959` |
| 新增 | `reload` | `ui/gateway/GatewayDetailScreen.kt:974` |
| 新增 | `controlTsl` | `ui/gateway/GatewayDetailViewModel.kt:77` |
| 新增 | `controlGet` | `ui/gateway/GatewayDetailViewModel.kt:78` |
| 新增 | `controlSet` | `ui/gateway/GatewayDetailViewModel.kt:81` |
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:647` |

#### 119.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `TslProperty`（嵌套在 `GatewayApiClient` 内）：identifier/name/writable/type/specs 五个字段，type 为 int/float/double/enum/bool/string 等，specs 承载 enum 的「值→描述」映射或 int 的 min/max/step/unit。
- `GatewayApiClient` 类内新增注释段，记录 8080 物模型三个接口的路径、载荷与响应结构。
- `GatewayDetailScreen.kt` 新增 import `rememberCoroutineScope`、`kotlinx.coroutines.launch` 及 `DeviceControlDialog` 的 KDoc 注释；`GatewayDetailViewModel` 新增「设备控制」注释段。

#### 119.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `getDeviceTsl`（新增） | 读取设备物模型属性定义：先确保已登录，POST /thing/tsl/get 获取 data.tslJson 字符串并解析，把 properties[] 每项转成 `TslProperty`（accessMode 为 rw 判定可写，取 dataType.type 与 dataType.specs） | 参数 `productKey`（产品 Key，来自子设备的 productKey 字段）；依赖成员 `token`（为空时先 `login()`）与 `http`/`ok`（8080 HTTP 请求与响应校验） | 返回 `List<TslProperty>`（物模型属性列表，解析失败返回空列表）；副作用：向网关发起 `POST /thing/tsl/get`，载荷 `{"productKey":"..."}` | — |
| `getDeviceAttributes`（新增） | 读取设备属性当前值：先确保已登录，POST /thing/attribute/get 获取 data 数组，把每项 `{attribute, value}` 展平为 Map，null 值转空字符串 | 参数 `deviceName`（子设备名）；依赖成员 `token`（为空时先 `login()`）、`http`/`ok` | 返回 `Map<String, String>`（属性名到当前值的映射，失败返回空 Map）；副作用：向网关发起 `POST /thing/attribute/get`，载荷 `{"deviceName":"..."}` | — |
| `setDeviceAttributes`（新增） | 下发设备属性（扁平格式实测自管理页 OTA 推 url 的真实调用）：构造 JSONObject 放入 deviceName 后逐个放入属性键值（值统一按字符串），POST /thing/attribute/set，按响应 code 是否为 200 判定成败 | 参数 `deviceName`（子设备名）、`props`（属性名到字符串值的映射，来自控制弹窗选定/输入的值）；依赖成员 `token`（为空时先 `login()`）、`http` | 返回 `String?`：null 表示成功（code=200），否则返回 `code=... message` 或「响应解析失败」错误描述；副作用：向网关发起 `POST /thing/attribute/set`，扁平载荷 `{deviceName, 属性:值,...}` | — |
| `DeviceControlDialog`（新增） | 设备控制弹窗：打开及点「刷新」时经 `reload` 拉取物模型与属性当前值并回填输入态；逐属性渲染控件（bool/enum 按 specs 键生成 FilterChip 选项，其余类型为文本框，label 显示当前值与单位），点「下发」调用 `vm.controlSet` 单属性下发并显示结果、本地回读新值 | 参数 `device`（`GatewayOverview.Device`，取其 deviceName/productKey/displayName）、`vm`、`onDismiss` 回调；读取弹窗内部 `props`/`values`/`inputs`/`status`/`busy` 状态 | 无返回；渲染控制弹窗 UI（标题、deviceName、属性行、状态文案、刷新/关闭按钮）；下发时在 IO 线程调 `vm.controlSet(deviceName, mapOf(identifier to 值))`，成功显示「已下发」、失败显示错误 | — |
| `reload`（新增） | 控制弹窗内的局部刷新函数：置 busy 后在 IO 线程依次调 `vm.controlTsl(productKey)` 拉物模型、`vm.controlGet(deviceName)` 拉属性当前值，按 identifier 把当前值回填输入框，异常时写入「读取失败」状态，结束解除 busy | 无参；读取外层 `device.productKey`/`device.deviceName`，更新外层 `props`/`values`/`inputs`/`status`/`busy` 状态 | 无返回（Unit）；副作用：发起物模型与属性读取两个 8080 HTTP 请求（经 `vm.controlTsl`/`vm.controlGet` 间接执行），更新弹窗属性列表、当前值、输入值与状态文案 | — |
| `controlTsl`（新增） | ViewModel 对 `api.getDeviceTsl` 的单行透传封装，供控制弹窗读取指定产品的物模型属性列表 | 参数 `productKey`（产品 Key）；读取成员 `api`（`GatewayApiClient`，已绑定当前网关 IP） | 返回 `List<TslProperty>`（物模型属性列表，同 `getDeviceTsl`）；副作用：经 `api.getDeviceTsl` 间接执行 `POST /thing/tsl/get`（载荷 `{"productKey":...}`） | — |
| `controlGet`（新增） | ViewModel 对 `api.getDeviceAttributes` 的单行透传封装，供控制弹窗读取设备属性当前值 | 参数 `deviceName`（子设备名）；读取成员 `api`（`GatewayApiClient`） | 返回 `Map<String, String>`（属性名到当前值，同 `getDeviceAttributes`）；副作用：经 `api.getDeviceAttributes` 间接执行 `POST /thing/attribute/get`（载荷 `{"deviceName":...}`） | — |
| `controlSet`（新增） | 属性下发入口：调用 `api.setDeviceAttributes` 下发属性，无论成败均写配对日志（成功记「控制下发成功」、失败记「控制下发失败」及原因），把错误描述返回给调用方 | 参数 `deviceName`（子设备名）、`props`（属性名到字符串值的映射）；读取成员 `api`（`GatewayApiClient`） | 返回 `String?`：null 成功，否则错误描述；副作用：经 `api.setDeviceAttributes` 间接执行 `POST /thing/attribute/set`（扁平载荷 `{deviceName, 属性:值}`），并追加配对日志 | — |
| `DeviceListTab`（修改） | 子设备卡片接入控制功能：新增 `controlDevice` 状态与 `DeviceControlDialog` 挂载，在线设备的卡片行内（在线状态右侧）多出「控制」按钮，点击记下该设备并弹出控制弹窗；升级/删除按钮与日志卡逻辑不变 | 参数 `vm`（`GatewayDetailViewModel`）；读取 `vm.type`、`vm.overview`、`vm.deviceMeta`、注册表 `clientIds`/`models`/`versions`，及新增状态 `controlDevice`（当前要控制的设备） | 无返回；渲染设备列表 Tab UI；点在线设备的「控制」设置 `controlDevice` 打开 `DeviceControlDialog`；保留原有升级（OtaUpgradeDialog）、删除确认（`vm.deleteDevice`）与自动拉日志（`vm.fetchDeviceLogs`）行为 | — |

<a id="commit-120"></a>

### 120. `bad8ad4` feat: 控制弹窗只显示网页端可操作属性（开/关、暂停、亮度、色温、上电勿扰），点击选项即下发

**时间**：2026-12-14 16:40:14 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+36 / −50 行

#### 120.1 提交更改描述

本次提交改进控制弹窗 `DeviceControlDialog` 的交互：不再把物模型全部属性按原始类型（bool/enum 用选项、其余用文本框加「下发」按钮）逐一展示，而是先按白名单过滤，只保留网页端可操作的五个属性——`power`（开/关）、`pause`（暂停）、`brightness`（亮度）、`color_temperature`（色温）、`poweroff_no_disturb`（上电勿扰），白名单之外不显示，全部不命中时提示「该设备无网页端可控属性」。每个属性直接渲染成「点击即下发」的 `FilterChip` 选项：enum 类用 specs 的值→描述映射（按数值排序），亮度给出 10%/30%/50%/75%/100% 预设，色温给出 2700K/4000K/5000K/6500K 预设；标题行右侧显示当前值（经 specs 翻译成描述）。点选项立即在 IO 线程调 `vm.controlSet` 下发，成功才本地更新当前值并提示「已下发」，失败显示错误；删除了原文本输入和独立「下发」按钮（弹窗内的 `inputs` 状态仍在 reload 中维护，但 UI 已不再使用）。

#### 120.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 36 | 50 |

#### 120.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `DeviceControlDialog` | `ui/gateway/GatewayDetailScreen.kt:959` |

#### 120.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 120.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceControlDialog`（修改） | 控制弹窗改为白名单模式：仅显示 power/pause/brightness/color_temperature/poweroff_no_disturb 五个网页端可控属性，每属性按预设或 specs 生成「点击即下发」的 FilterChip 选项，标题行显示 specs 翻译后的当前值，点选项即调 `vm.controlSet` 下发并回显成败 | 参数 `device`（`GatewayOverview.Device`，取 deviceName/productKey/displayName）、`vm`、`onDismiss` 回调；读取内部 `props`/`values`/`status`/`busy` 状态（`reload` 仍维护 `inputs` 但 UI 不再用） | 无返回；渲染白名单属性选项 UI；点选项在 IO 线程调 `vm.controlSet(deviceName, mapOf(identifier to 值))` 下发，成功更新本地当前值并显示「…已下发」、失败显示「下发失败: …」；打开及「刷新」按钮仍触发 `reload`（经 `vm.controlTsl`/`vm.controlGet` 拉物模型与当前值） | — |

<a id="commit-121"></a>

### 121. `a437b60` fix: 属性下发载荷改为 {deviceName, items:{属性:值}}（反汇编 zigbee_bridge 确认），真机实测开关控制 0↔1 成功

**时间**：2026-12-14 16:49:13 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+11 / −3 行

#### 121.1 提交更改描述

修正属性下发的请求载荷格式：上一提交采用的扁平格式 `{deviceName, 属性:值,...}`（扒自网关管理页 JS）经反汇编 `zigbee_bridge` 确认并非网关后端真正接受的格式，本次改为 `{deviceName, items:{属性:值,...}}`，属性统一收进 `items` 对象、每项 key 为属性名；同时值不再一律按字符串下发，而是尽量转成数字类型（能解析成 Int 用 Int，否则能解析成 Double 用 Double，再退回字符串），以便后端按 TSL 类型解析。真机实测开关控制 0↔1 成功。同步更新了 `setDeviceAttributes` 上方的 KDoc 注释，函数签名、登录检查与响应 code=200 判定逻辑不变，对使用者的可见效果是属性下发（开关、亮度、色温等）真正生效。

#### 121.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 11 | 3 |

#### 121.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `setDeviceAttributes` | `net/gateway/GatewayApiClient.kt:273` |

#### 121.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- KDoc 注释更正：`GatewayApiClient` 内「属性下发」注释由扁平载荷说明改为 `{deviceName, items:{...}}` 格式说明（注明反汇编 zigbee_bridge 实测确认、数值尽量转数字类型）。

#### 121.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setDeviceAttributes`（修改） | 下发设备属性：载荷改为 `{deviceName, items:{属性:值}}`（反汇编 zigbee_bridge 确认的格式），items 内每个值先尝试转 Int、再转 Double、否则按字符串下发，POST /thing/attribute/set 后按响应 code 是否为 200 判定成败 | 参数 `deviceName`（子设备名）、`props`（属性名到字符串值的映射，来自控制弹窗点选的选项）；依赖成员 `token`（为空时先 `login()`）、`http` | 返回 `String?`：null 表示成功（code=200），否则返回 `code=... message` 或「响应解析失败」错误描述；副作用：向网关发起 `POST /thing/attribute/set`，载荷 `{"deviceName":"...","items":{"属性":数值或字符串}}` | — |

<a id="commit-122"></a>

### 122. `f0c2714` feat: 设备列表卡片升级——品类标签(productName/型号)+在线徽章+圆角卡片+元信息行，PLC 卡片同风格

**时间**：2026-12-14 16:53:34 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+200 / −113 行

#### 122.1 提交更改描述

本次提交对网关详情页的设备列表进行全面改版：原来每行两张的紧凑小卡片改为单列圆角大卡片，卡片左上角新增品类标签（zigbee 设备显示 `productName`，为空回退显示「子设备」；PLC 卡片以型号作为品类）、右上角新增在线/离线胶囊徽章（带彩色圆点），卡片中部依次显示设备名、MAC/`deviceName` 等宽字体，以及厂商/版本/模组/添加时间等元信息行（仅显示有值项，不再每个字段都占一行「—」）。离线卡片用半透明 `surfaceVariant` 底色弱化，控制按钮仍仅在线设备可见。为承载新样式，抽出 `DeviceCategoryChip`、`DeviceOnlineBadge`、`ZigbeeDeviceCard`、`PlcDeviceCard` 四个 Composable，`DeviceListTab` 与 `PlcDeviceListContent` 改为直接调用这些卡片，并补充列表为空时的提示文案；`fetchOverview` 与 `Device` 数据类同步新增 `productName` 字段，供品类标签取值。

#### 122.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 2 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 198 | 113 |

#### 122.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `DeviceCategoryChip` | `ui/gateway/GatewayDetailScreen.kt:753` |
| 新增 | `DeviceOnlineBadge` | `ui/gateway/GatewayDetailScreen.kt:769` |
| 新增 | `ZigbeeDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:801` |
| 新增 | `PlcDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:871` |
| 修改 | `fetchOverview` | `net/gateway/GatewayApiClient.kt:95` |
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:649` |
| 修改 | `PlcDeviceListContent` | `ui/gateway/GatewayDetailScreen.kt:987` |

#### 122.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayApiClient` 的数据类 `Device` 新增属性 `productName: String`（设备品类名，来自 `/device/list` 的 `productName` 字段）。
- `GatewayDetailScreen.kt` 文件级新增 `background`/`size` 两个 import，以及四个新卡片的 KDoc 注释。

#### 122.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceCategoryChip`（新增） | 渲染设备卡片左上角的品类小标签：6dp 圆角 `Surface`，`secondaryContainer` 底色配 `labelSmall` 文字，内边距 8x3dp | `text: String`（标签文字，如 `productName` 品类名或「子设备」） | 无返回；渲染品类标签 `Surface`+`Text` | — |
| `DeviceOnlineBadge`（新增） | 渲染设备在线状态胶囊：全圆角 `Surface`，在线用 `primaryContainer` 底、`primary` 圆点，离线用 `surfaceVariant` 底、`outline` 圆点，文字分别为「在线」/「离线」 | `online: Boolean`（设备是否在线，取自概览 `Device.online`） | 无返回；渲染带圆点和文字的在线徽章 | — |
| `ZigbeeDeviceCard`（新增） | 渲染单个 zigbee 子设备卡片：14dp 圆角 `Card`（在线 `surface` 底 2dp 阴影、离线半透明 `surfaceVariant` 无阴影），内含品类标签+在线徽章行、设备名、等宽 `deviceName`、过滤空值后的厂商/版本/模组/添加时间元信息行，以及控制（仅在线）/升级/删除三个文字按钮回调 | `d: GatewayOverview.Device`（设备数据）、`meta: DeviceDbMeta?`（本地数据库元信息，含 vendor/version/modelId/createTime）、`onControl`/`onUpgrade`/`onDelete: () -> Unit`（操作回调） | 无返回；渲染子设备卡片，点击按钮时触发控制弹窗、OTA 升级弹窗或删除确认回调 | — |
| `PlcDeviceCard`（新增） | 渲染单个 PLC 子设备卡片，与 zigbee 卡片同风格：14dp 圆角 `Card` 2dp 阴影，品类标签显示型号（为空回退「子设备」），下方为设备名、等宽 MAC、「房间」信息行和「升级」按钮 | `d: GatewayDetailViewModel.PlcDeviceCard`（PLC 设备数据，含 name/mac/model/room）、`onUpgrade: () -> Unit`（升级回调） | 无返回；渲染 PLC 设备卡片，点击「升级」触发 OTA 回调 | — |
| `fetchOverview`（修改） | 登录后依次请求 `/gateway/basic-info`、`/gateway/version`、`/gateway/network`、`/device/list`、`/gateway/plugin/list` 汇总网关概览；设备列表按 status 0 在线/1 离线过滤后，本次在构造 `Device` 时额外带出 `productName` 品类字段供卡片标签显示 | 无参；读取成员 `token`（会话令牌，为空先 `login()`），经已建立的网关 HTTP 会话请求各接口 | 返回 `GatewayOverview`（含网关状态/型号/MAC/版本、网络信息、组件与插件列表、设备数组）；副作用：发起多个网关 HTTP GET 请求 | — |
| `DeviceListTab`（修改） | zigbee 子设备列表页：PLC 网关时转交 `PlcDeviceListContent`，否则显示总数与在线/离线统计；本次把原每行两张的自绘小卡片改为逐台调用 `ZigbeeDeviceCard`（传入设备数据与本地元信息，控制/升级/删除回调逻辑不变），并在列表为空时提示「无子设备，试试点刷新或检查网关」 | `vm: GatewayDetailViewModel`（详情页 ViewModel，读取 `overview`/`deviceMeta` 流及 `GatewaySessionRegistry` 的 clientIds/models/versions） | 无返回；渲染子设备列表、OTA 弹窗、控制弹窗与删除确认框，点击触发 `vm.deleteDevice` 等操作 | — |
| `PlcDeviceListContent`（修改） | PLC 网关子设备列表页：从 `vm.plcDevices`/`plcInfo` 取数据，显示数量与空列表提示（提示需到数据库 Tab 拉取 `lme_devices.db`）；本次把原两列自绘小卡片改为逐台调用 `PlcDeviceCard`，升级回调仍组装 `OtaTarget`（zigbeeProto=false、vendor=zhiju）弹出 OTA 对话框 | `vm: GatewayDetailViewModel`（读取 `plcDevices`/`plcInfo` 流及注册表中当前网关的 clientId） | 无返回；渲染 PLC 子设备列表与 OTA 升级弹窗 | — |

<a id="commit-123"></a>

### 123. `a3f496a` feat: 16路空调网关专用控制界面——通道选择(1-16)+开关/模式/风速/室内温度/目标温度步进，点击即下发

**时间**：2026-12-14 16:57:50 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+188 / −0 行

#### 123.1 提交更改描述

本次提交为 16 路空调网关新增专用控制界面。`DeviceControlDialog` 开头增加判断：当设备 `productKey == "TZE200_EMR1ZHJY"`（16 路空调网关）时转交新组件 `AcGatewayControlDialog`，不再走通用物模型属性流程。新界面弹窗标题为「空调控制 · 通道 N」，提供 1–16 号通道的 `FilterChip` 选择；每通道显示只读室内温度，以及开关（0 关/1 开）、工作模式（制冷/制热/送风/除湿）、风速（自动/一至三级）的选项芯片和目标温度「−/+」步进按钮（限 16–32°C，默认基准 26°C），所有选项点击即按 `属性_通道号`（如 `power_01`）键名经 `vm.controlSet` 下发并即时更新状态文案，读取则按通道后缀从 `vm.controlGet` 返回值中取当前值。

#### 123.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 188 | 0 |

#### 123.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1190` |
| 新增 | `load` | `ui/gateway/GatewayDetailScreen.kt:1202` |
| 新增 | `send` | `ui/gateway/GatewayDetailScreen.kt:1219` |
| 新增 | `cur` | `ui/gateway/GatewayDetailScreen.kt:1232` |
| 修改 | `DeviceControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1044` |

#### 123.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailScreen.kt` 文件级新增 KDoc 注释「16路空调网关控制：通道选择 + 开关/模式/风速/温度（点击即下发）」。

#### 123.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AcGatewayControlDialog`（新增） | 16 路空调网关专用控制弹窗：首帧在 IO 线程调 `vm.controlGet` 读取全部通道属性值，随后渲染 1–16 通道选择芯片、只读室内温度、电源/模式/风速选项芯片和目标温度加减步进（16–32°C）；点击任一选项即按 `键_通道号` 格式下发并更新当前值与状态文案，busy 时禁用输入并显示加载圈，底部提供「刷新」重新读取 | `device: GatewayOverview.Device`（设备，用其 `deviceName` 读写属性）、`vm: GatewayDetailViewModel`（提供 `controlGet`/`controlSet`）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染空调控制弹窗，经 `vm.controlGet`/`vm.controlSet` 读写网关属性，更新 `values`/`status`/`busy`/`channel` 状态 | — |
| `load`（新增） | `AcGatewayControlDialog` 内的读取协程：置 `busy=true` 后在 IO 线程调 `vm.controlGet(device.deviceName)` 取全部通道属性值写入 `values`，成功清空状态文案、失败写入「读取失败: 原因」，`finally` 中解除 busy；由弹窗首帧 `LaunchedEffect` 和「刷新」按钮调用 | 无参；读取闭包捕获的 `device.deviceName`（当前设备名），经 `vm.controlGet` 发起网关 HTTP 请求 | 无返回（局部函数）；副作用：更新 `values`/`status`/`busy` 状态 | — |
| `send`（新增） | `AcGatewayControlDialog` 内的单键下发协程：置 `busy=true` 后在 IO 线程调 `vm.controlSet(device.deviceName, mapOf(key to v))` 下发单个属性，成功时状态文案显示「标签(值) 已下发」并把新值并入 `values`，失败显示「下发失败: 原因」，最后解除 busy | `key: String`（属性键，含通道后缀如 `power_01`）、`v: String`（属性值）、`label: String`（状态文案用的中文标签） | 无返回（局部函数）；副作用：经 `vm.controlSet` 向网关下发控制命令，更新 `status`/`values`/`busy` | — |
| `cur`（新增） | 取当前通道某属性的显示值：用弹窗内已格式化的两位通道号 `ch` 拼 `"$prefix_$ch"`（如 `power_01`），从 `values` 映射取值并过滤空白，空则返回 null 由界面显示「—」 | `prefix: String`（属性前缀，如 `power`/`mode`/`fan_level`/`indoor_temperature`/`target_temperature`）；读取 `values`（`controlGet` 返回的属性值映射）和 `ch`（当前两位通道号） | 返回 `String?`：当前通道该属性的值，无值/空白时为 null | — |
| `DeviceControlDialog`（修改） | 通用设备控制弹窗（拉物模型属性、白名单过滤、点击芯片即下发）；本次在函数开头新增分支：`productKey == "TZE200_EMR1ZHJY"` 的 16 路空调网关直接转交 `AcGatewayControlDialog` 渲染并 return，其余设备逻辑不变 | `device: GatewayOverview.Device`（设备数据，用 `productKey` 判断类型）、`vm: GatewayDetailViewModel`（提供 controlTsl/controlGet/controlSet）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染控制弹窗；空调网关设备转由 `AcGatewayControlDialog` 渲染，其余设备经 `vm.controlTsl`/`controlGet`/`controlSet` 读写属性 | — |

<a id="commit-124"></a>

### 124. `0784008` feat: 空调控制读取通道图（channel_map 上报写日志，SSH 取最新 09010 记录解析），只显示有空调的通道并显示台数

**时间**：2026-12-14 17:01:16 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+32 / −2 行

#### 124.1 提交更改描述

本次提交为 16 路空调控制界面增加「通道图」能力：网关上报的 `channel_map` 属性（Attribute Id=0x9010）只转发不落属性缓存、但会写入 `/var/log/rex_gw_zbridge.log`，因此新增 `GatewayDetailViewModel.acChannelMap`，经 `gwExec` 在网关上 grep 该日志取最新一条 0/1 串（每一位对应一个通道，"1"=接了空调）。空调控制弹窗的 `load` 在读取属性后追加调用通道图，解析出有空调的通道列表写入 `activeChannels`；通道选择区由固定 1–16 改为只渲染 `activeChannels` 中的通道，标题显示「选择通道（N 台）」，当前选中通道不在列表时自动切到第一个有效通道；未取到通道图时回退为全部 16 通道可用。

#### 124.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 17 | 2 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 15 | 0 |

#### 124.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `acChannelMap` | `ui/gateway/GatewayDetailViewModel.kt:92` |
| 修改 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1190` |
| 修改 | `load` | `ui/gateway/GatewayDetailScreen.kt:1204` |

#### 124.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailViewModel` 类内新增 `acChannelMap` 的 KDoc 注释，说明 0x9010 上报只写日志、从日志取最新一条、null 表示未找到（调用方回退全通道）。

#### 124.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `acChannelMap`（新增） | 从网关日志解析 16 路空调通道图：经 `gwExec` 执行 `grep 'Attribute Id=0x9010' /var/log/rex_gw_zbridge.log*` 提取 `Attribute Value=` 后的 0/1 串并取最后一条，校验长度不小于 10 且全为 0/1 后返回（"1" 位=该通道接了空调），异常或校验不过返回 null 由调用方回退全通道 | `deviceName: String`（设备名，本实现未用到，保持与 `controlGet` 等一致的调用形态） | 返回 `String?`：最新 0x9010 上报的 0/1 通道位图，未找到/非法时为 null；副作用：经 `gwExec` 在网关执行 shell 命令（非 PLC 走 SSH，PLC 走 telnet 一次性执行） | — |
| `AcGatewayControlDialog`（修改） | 16 路空调专用控制弹窗；本次新增 `activeChannels` 状态（默认全 16 通道），`load` 读取属性后再调 `vm.acChannelMap` 解析通道图：把 "1" 位换算为通道号列表写入 `activeChannels`（非空时生效，当前通道不在列表则切到第一个有效通道），通道选择区改为只渲染 `activeChannels` 并把标题改为「选择通道（N 台）」 | `device: GatewayOverview.Device`（设备，用其 `deviceName` 读写属性与通道图）、`vm: GatewayDetailViewModel`（提供 `controlGet`/`controlSet`/`acChannelMap`）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染空调控制弹窗（通道芯片、开关/模式/风速/温度控件），经 `vm.controlGet`/`vm.acChannelMap`/`vm.controlSet` 与网关交互，更新 `activeChannels`/`channel` 等状态 | — |
| `load`（修改） | 弹窗读取协程：先在 IO 线程 `vm.controlGet` 取全部通道属性值，本次追加在 IO 线程调 `vm.acChannelMap(device.deviceName)` 取通道图，解析出有空调的通道号列表更新 `activeChannels`（非空才生效，当前通道不在列表时切到第一个有效通道；map 为 null 时保持全通道），随后清空状态文案、异常写「读取失败」并解除 busy | 无参；读取闭包捕获的 `device.deviceName`（当前设备名），经 `vm.controlGet`/`vm.acChannelMap` 发起网关请求 | 无返回（局部函数）；副作用：更新 `values`/`activeChannels`/`channel`/`status`/`busy` 状态 | — |

<a id="commit-125"></a>

### 125. `e150661` fix: 空调活跃通道以属性值推导（与网页端一致：通道 6-16 无值显示无），通道图日志仅兜底

**时间**：2026-12-14 17:03:49 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+20 / −7 行

#### 125.1 提交更改描述

本次提交修正空调控制弹窗判断「活跃通道」的方式。上一提交直接以网关日志里的 0x9010 通道图为准，但实践中通道 6–16 即使没接空调也可能有上报记录，导致空通道被显示出来。本次改为与网页端一致的判定：先从 `controlGet` 返回的属性值里推导——某个通道后缀（如 `_01`）下存在任一非空属性值，或存在 `channel_map` 值，才认为该通道有空调；只有当 16 个通道属性值全空时，才回退用 `acChannelMap` 解析日志通道图兜底。活跃通道列表与选中通道的切换逻辑（不在列表时切到第一个有效通道）保持不变，对使用者的可见效果是通道选择区不再出现无空调的空通道。

#### 125.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 20 | 7 |

#### 125.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1190` |
| 修改 | `load` | `ui/gateway/GatewayDetailScreen.kt:1204` |

#### 125.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 125.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AcGatewayControlDialog`（修改） | 16 路空调专用控制弹窗；本次调整活跃通道推导：`load` 读取属性后先按「通道后缀存在非空属性值或 `channel_map` 有值」筛出 1–16 中的有效通道写入 `activeChannels`（当前通道不在则切到第一个），仅当属性全空时才调 `vm.acChannelMap` 用日志通道图兜底，修复空通道（如通道 6–16）被误显示的问题 | `device: GatewayOverview.Device`（设备，用其 `deviceName` 读写属性）、`vm: GatewayDetailViewModel`（提供 `controlGet`/`controlSet`/`acChannelMap`）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染空调控制弹窗（通道芯片、开关/模式/风速/温度控件），经 `vm.controlGet`/`vm.controlSet`（兜底时 `vm.acChannelMap`）与网关交互，更新 `activeChannels`/`channel` 等状态 | — |
| `load`（修改） | 弹窗读取协程：在 IO 线程 `vm.controlGet` 取全部通道属性值后，本次改为遍历 1–16 号通道、按「存在以 `_NN` 结尾且非空的属性键，或键 `channel_map` 非空」筛选有效通道：列表非空时直接作为 `activeChannels` 并校正当前选中通道；全空时才在 IO 线程调 `vm.acChannelMap` 解析日志通道图兜底，最后清空状态文案、异常写「读取失败」并解除 busy | 无参；读取闭包捕获的 `device.deviceName`（当前设备名），经 `vm.controlGet`（兜底时 `vm.acChannelMap`）发起网关请求 | 无返回（局部函数）；副作用：更新 `values`/`activeChannels`/`channel`/`status`/`busy` 状态 | — |

<a id="commit-126"></a>

### 126. `7dc4d16` fix: 空调控制下发时弹窗内容不再收起成加载圈（保持不动+顶部细进度条），仅首次加载显示加载圈

**时间**：2026-12-14 17:06:55 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+12 / −5 行

#### 126.1 提交更改描述

本次提交修复空调控制弹窗在下发命令时的闪烁问题：原先 `busy=true` 时整个内容区会被圆形加载圈替换，点一个选项整个弹窗内容先收起再展开。修改后仅首次加载（`values` 为空）才显示圆形加载圈；已有数据时下发期间内容保持原位不动，只在内容顶部插入一条全宽 `LinearProgressIndicator` 细进度条提示进行中（各选项此时已通过 `enabled = !busy` 禁用），「刷新」重读时同样保留内容只显示进度条。对使用者的可见效果是下发操作不再引起弹窗内容收起与重排。

#### 126.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 12 | 5 |

#### 126.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1190` |

#### 126.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 126.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AcGatewayControlDialog`（修改） | 16 路空调专用控制弹窗；本次调整加载态渲染：圆形加载圈仅在首次加载（`busy` 且 `values` 为空）时显示，已有数据后下发/刷新期间内容保持不动，只在顶部加一条全宽 `LinearProgressIndicator` 细进度条（选项仍经 `enabled=!busy` 禁用），避免弹窗内容收起重播；通道推导与下发逻辑不变 | `device: GatewayOverview.Device`（设备，用其 `deviceName` 读写属性）、`vm: GatewayDetailViewModel`（提供 `controlGet`/`controlSet`/`acChannelMap`）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染空调控制弹窗（加载圈/进度条、通道芯片、开关/模式/风速/温度控件），经 `vm.controlGet`/`vm.controlSet`（兜底 `vm.acChannelMap`）与网关交互 | — |

<a id="commit-127"></a>

### 127. `da5e870` fix: 控制弹窗进度条与状态行改为固定高度占位，消除内容高度变化引起的弹窗重播动画

**时间**：2026-12-14 17:08:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+14 / −6 行

#### 127.1 提交更改描述

本次提交继续修复控制弹窗的动画闪烁：进度条与状态行的出现/消失会改变内容区高度，触发 AlertDialog 重新播放开合动画。空调弹窗（`AcGatewayControlDialog`）中，上一提交按需插入的 `LinearProgressIndicator` 改为始终渲染在一个固定 4dp 高的 `Box` 占位里（`busy` 时才显示进度条本体）；状态行改为固定 18dp 高的 `Box` 承载（文字 `maxLines=1`），有无状态文案都不改变高度。通用设备控制弹窗（`DeviceControlDialog`）的状态行做同样的固定高度处理。两个弹窗内容高度由此保持稳定，下发或刷新时不再重播弹窗动画。

#### 127.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 14 | 6 |

#### 127.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `DeviceControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1045` |
| 修改 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1193` |

#### 127.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailScreen.kt` 文件级新增 `androidx.compose.foundation.layout.height` 的 import。

#### 127.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceControlDialog`（修改） | 通用设备控制弹窗（物模型属性白名单过滤、点击芯片即下发）；本次把底部状态文案从「有值才渲染」改为始终渲染在固定 18dp 高的 `Box` 内（`labelSmall`、`maxLines=1`），状态出现/消失不再改变内容高度，避免弹窗重播动画；属性加载与下发逻辑不变 | `device: GatewayOverview.Device`（设备数据，`productKey` 判断是否转交空调弹窗、`deviceName`/`productKey` 读写属性）、`vm: GatewayDetailViewModel`（提供 controlTsl/controlGet/controlSet）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染控制弹窗（属性选项芯片、固定高度状态行），经 `vm.controlTsl`/`vm.controlGet`/`vm.controlSet` 读写属性 | — |
| `AcGatewayControlDialog`（修改） | 16 路空调专用控制弹窗；本次把下发时顶部插入的 `LinearProgressIndicator` 改为常驻 4dp 高 `Box` 占位（仅 `busy` 时显示进度条本体），状态文案同样改为固定 18dp 高 `Box`（`maxLines=1`），使内容高度恒定、弹窗不再因高度变化重播窗口动画；通道推导与下发逻辑不变 | `device: GatewayOverview.Device`（设备，用其 `deviceName` 读写属性）、`vm: GatewayDetailViewModel`（提供 `controlGet`/`controlSet`/`acChannelMap`）、`onDismiss: () -> Unit`（关闭回调） | 无返回；渲染空调控制弹窗（固定高度进度条/状态行、通道芯片、开关/模式/风速/温度控件），经 `vm.controlGet`/`vm.controlSet`（兜底 `vm.acChannelMap`）与网关交互 | — |

<a id="commit-128"></a>

### 128. `9a0f03b` fix: 设备列表卡片与背景拉开对比——在线卡片用完整 surfaceVariant 深色，离线淡化+描边；PLC 卡片同色

**时间**：2026-12-14 17:11:31 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+15 / −2 行

#### 128.1 提交更改描述

本次提交微调设备列表卡片的配色，解决卡片与页面背景对比不足、层次不清的问题：zigbee 设备卡片（`ZigbeeDeviceCard`）在线状态底色从 `surface` 改为完整的 `surfaceVariant`（比页面背景深一档），离线卡片维持 45% 透明度的淡化底色并新增 1dp、50% 透明 `outline` 描边（14dp 圆角与卡片一致）以便区分；PLC 设备卡片（`PlcDeviceCard`)显式指定底色为 `surfaceVariant`，与在线 zigbee 卡片保持同色。卡片结构、元信息行和操作按钮均不变，使用者看到的是在线卡片更深更突出、离线卡片更淡且有描边。

#### 128.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 15 | 2 |

#### 128.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `ZigbeeDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:803` |
| 修改 | `PlcDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:882` |

#### 128.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailScreen.kt` 文件级新增 `androidx.compose.foundation.border` 的 import（离线卡片描边所用）。

#### 128.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ZigbeeDeviceCard`（修改） | 渲染单个 zigbee 子设备卡片（品类标签+在线徽章+设备名/MAC+元信息行+控制/升级/删除按钮）；本次调整配色对比：在线卡片底色由 `surface` 改为完整 `surfaceVariant`，离线卡片在 45% 透明淡化底色基础上新增 1dp 半透明 `outline` 描边（14dp 圆角），结构与回调不变 | `d: GatewayOverview.Device`（设备数据，用 `online` 决定配色/描边）、`meta: DeviceDbMeta?`（本地数据库元信息，含 vendor/version/modelId/createTime）、`onControl`/`onUpgrade`/`onDelete: () -> Unit`（操作回调） | 无返回；渲染子设备卡片，点击按钮时触发控制弹窗、OTA 升级弹窗或删除确认回调 | — |
| `PlcDeviceCard`（修改） | 渲染单个 PLC 子设备卡片（型号品类标签+设备名/MAC+房间信息+升级按钮）；本次为 `Card` 显式指定底色 `surfaceVariant`，与在线 zigbee 卡片同色、拉开与页面背景的对比，其余样式与回调不变 | `d: GatewayDetailViewModel.PlcDeviceCard`（PLC 设备数据，含 name/mac/model/room）、`onUpgrade: () -> Unit`（升级回调） | 无返回；渲染 PLC 设备卡片，点击「升级」触发 OTA 回调 | — |

<a id="commit-129"></a>

### 129. `a8b2813` feat: zigbee 网关 MQTT 自动订阅 #；MQTT 客户端页改为「MQTT 日志」页——订阅消息流，按 topic MAC / payload code 筛选

**时间**：2026-12-14 17:21:31 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+189 / −403 行

#### 129.1 提交更改描述

MQTT 客户端页此前是一个完整的手动调试客户端（自行填写主机/端口/账号连接 broker、订阅、发布、选 QoS），由 `MqttClientViewModel` 驱动。本次提交把该页整体改为「MQTT 日志」页：不再手动连接，进入页面时自动连 zigbee 中枢网关的 broker（优先取扫描会话注册表中的 ZIGBEE 网关 IP，否则用本机网段 `.201` 兜底），连接成功后自动订阅 `#` 接收全部消息。页面重构为连接状态头（彩色圆点 + 「已订阅 # · IP:1883 · 条数」）、MAC 与 code 两组 `FilterChip` 筛选，以及最新在前（倒序）的 `LazyColumn` 消息卡片列表（每条显示 topic、时间与 payload 前 400 字符）。筛选逻辑改为：MAC 用正则 `MAC_IN_TOPIC`（12 位十六进制）从 topic 提取后做包含匹配，code 取 payload 根级或 `data` 数组中首个非空 `code` 做忽略大小写的精确匹配。配套地，`HubMqttConnection.ensure` 在连接成功且当前无订阅时自动 `subscribe("#", 1)`，导航条目名称由「MQTT 客户端」改为「MQTT 日志」。

#### 129.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/HubMqttConnection.kt` | 5 | 2 |
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 183 | 400 |
| 修改 | `ui/navigation/AppNavHost.kt` | 1 | 1 |

#### 129.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `codeOf` | `ui/mqtt/MqttClientScreen.kt:50` |
| 新增 | `remember2` | `ui/mqtt/MqttClientScreen.kt:237` |
| 删除 | `macOf` | `ui/mqtt/MqttClientScreen.kt:96`（父提交行号） |
| 删除 | `codesOf` | `ui/mqtt/MqttClientScreen.kt:97`（父提交行号） |
| 删除 | `TopicDropdown` | `ui/mqtt/MqttClientScreen.kt:327`（父提交行号） |
| 删除 | `FilterDropdown` | `ui/mqtt/MqttClientScreen.kt:376`（父提交行号） |
| 删除 | `StatusBarText` | `ui/mqtt/MqttClientScreen.kt:416`（父提交行号） |
| 删除 | `QosSelector` | `ui/mqtt/MqttClientScreen.kt:421`（父提交行号） |
| 删除 | `MessageRow` | `ui/mqtt/MqttClientScreen.kt:435`（父提交行号） |
| 修改 | `ensure` | `net/gateway/HubMqttConnection.kt:16` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:66` |

#### 129.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增顶层属性 `MAC_IN_TOPIC`（`MqttClientScreen.kt`，正则 `[0-9A-Fa-f]{12}`，用于从 topic 中提取 12 位十六进制 MAC）。
- `AppNavHost` 中导航项 `Dest.MQTT` 的显示名从「MQTT 客户端」改为「MQTT 日志」。
- `MqttClientScreen.kt` 文件级改动：移除 `viewModel`、`AssistChip`、`ExposedDropdownMenuBox` 等旧 import，新增 `LaunchedEffect`、`HubMqttConnection`、`GatewaySessionRegistry`、`NetUtil`、`FlowRow` 等 import，并更新文件/函数注释；`HubMqttConnection` 的 `ensure` KDoc 注释同步改为「连上后自动订阅 #」。

#### 129.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `codeOf`（新增） | 从 MQTT 消息 payload 提取 code 字段：解析 JSON，先取根级 `code`，为空则遍历 `data` 数组取第一个非空 `code`；解析失败或找不到返回空串 | `payload`——收到的 MQTT 消息 JSON 文本 | 返回 `String`，code 值或空串 | — |
| `remember2`（新增） | 私有 Composable 泛型包装，等价于 `remember(key) { calc() }`：key 变化才重新执行计算并缓存结果，供统计 MAC/code 候选列表使用 | `key`——触发重算的键（如消息列表）；`calc`——无参计算 lambda | 返回计算结果 `R`（缓存值）；无直接渲染 | — |
| `macOf`（删除） | 旧筛选辅助函数：把 topic 按斜杠分段取第 3 段（索引 2）作为 MAC，供生成 MAC 筛选候选与消息过滤 | `t`——MQTT topic 字符串 | 返回 `String` MAC 段，取不到时返回空串 | — |
| `codesOf`（删除） | 旧筛选辅助函数：解析 payload JSON 的 `data` 数组，收集其中全部非空 `code` 字段；解析失败返回空列表 | `p`——payload JSON 文本 | 返回 `List<String>`，该消息包含的全部 code | — |
| `TopicDropdown`（删除） | 旧 Composable：可编辑的 topic 下拉框（输入框 + ExposedDropdownMenu），展示候选 topic 同时允许手动输入，候选为空时提示先订阅 #；供订阅/发布卡片选择 topic | `label` 标签、`value` 当前值、`onValueChange` 输入回调、`options` 候选列表、`modifier` 布局修饰符 | 无返回；渲染下拉输入框，选择候选时回调 `onValueChange(opt)` | — |
| `FilterDropdown`（删除） | 旧 Composable：只读下拉筛选框，首项「全部」表示不过滤，其余为候选值；用于按 MAC / code 过滤消息 | `label` 标签、`selected` 当前选中值、`options` 候选列表、`onSelect` 选中回调、`modifier` 布局修饰符 | 无返回；渲染只读下拉，选中项时回调 `onSelect(opt)` | — |
| `StatusBarText`（删除） | 旧 Composable：以 `labelMedium` 样式显示一行 MQTT 连接状态文本（如「MQTT: 已连接」） | `text`——状态文案 | 无返回；渲染一行 `Text` | — |
| `QosSelector`（删除） | 旧 Composable：渲染 Q0/Q1/Q2 三个 FilterChip 供点选 MQTT QoS 等级，选中态随 `qos` 高亮 | `qos`——当前 QoS 等级；`enabled`——是否可点；`onPick`——点选回调 | 无返回；渲染一排 chips，点选时回调 `onPick(q)` | — |
| `MessageRow`（删除） | 旧 Composable：单条 MQTT 消息卡片，显示方向箭头（收 ↓ / 发 ↑）与 topic、时间/QoS/retain 标记，以及 payload 前 300 字符 | `m`——`MqttMessageEvent` 消息事件对象 | 无返回；渲染一张消息卡片 | — |
| `ensure`（修改） | 确保已连上中枢网关 broker（1883 端口）并返回 wrapper；本次新增：连接成功后若当前订阅列表为空则自动订阅 `#`（QoS 1），使日志页无需手动订阅即可收到全部消息 | `ip`——中枢网关 IP 地址 | 返回 `MqttClientWrapper?`，连接成功返回 wrapper、失败返回 null；副作用：建立 MQTT 连接、按需发起 `#` 订阅，更新成员 `hubIp` | — |
| `MqttClientScreen`（修改） | 整页重写为「MQTT 日志」页：移除 ViewModel 与手动连接/订阅/发布 UI；进入页面时自动确定中枢网关 IP（会话注册表中 ZIGBEE 网关优先，否则本机网段 `.201` 兜底）并调用 `ensure` 连接订阅；渲染连接状态头、MAC/code 的 FilterChip 筛选区与倒序消息卡片列表（空态提示） | 无参；读取 `HubMqttConnection.wrapper` 的 `state`/`messages`、`GatewaySessionRegistry.sessions` 扫描会话及手机本机 IPv4 网段 | 无返回；渲染 MQTT 日志页 UI；副作用：`LaunchedEffect` 触发 `HubMqttConnection.ensure(hubIp)` 兜底连接与自动订阅 | — |

<a id="commit-130"></a>

### 130. `8faaa8a` chore: PLC 网关信息不再采集/展示 Wi-Fi(ssid) 与网卡(ifconfig) 信息，TFTP 载荷精简

**时间**：2026-12-14 17:43:45 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+0 / −11 行

#### 130.1 提交更改描述

PLC 网关信息加载此前会在 Telnet 组合命令里额外抓取 Wi-Fi 配置（`grep` `wpa_supplicant.conf` 的 `ssid`）与网卡信息（`ifconfig wlan0`/`ifconfig eth0`），并在本地用正则解析出 ssid、各网卡 IP/MAC 后写入 `_plcWifi` 状态供页面展示。本次提交（chore）删除了这两段采集命令及对应的正则解析与 `_plcWifi` 赋值，组合命令只保留版本（`===VER===`）、MQTT 配置（`===MQTT===`）、产品信息（`===PRODUCT===`）三段，经 TFTP 回传的 `/tmp/gw_info.txt` 载荷随之精简。对使用者的可见效果：PLC 网关信息页不再采集/展示 Wi-Fi(ssid) 与网卡(ifconfig) 信息，加载更快、传输数据更少；已有的 Wi-Fi 数据仅会从全局缓存 `GatewayInfoCache.plcWifi` 恢复，不再刷新。仅修改 `loadPlcGatewayInternal` 一个函数，无新增或删除函数。

#### 130.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 0 | 11 |

#### 130.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `loadPlcGatewayInternal` | `ui/gateway/GatewayDetailViewModel.kt:312` |

#### 130.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 130.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadPlcGatewayInternal`（修改） | 经 Telnet 在 PLC 网关执行组合 shell 命令抓取版本/MQTT 配置/产品信息并写入 `/tmp/gw_info.txt`，由手机侧临时 TFTP 服务器接收后按标记分段解析，写入状态、全局缓存与会话注册表，文件未到达时自动重试；本次删除 Wi-Fi(ssid) 与 ifconfig 网卡信息的采集、解析及 `_plcWifi` 更新，TFTP 载荷精简 | `force`——是否强制重新拉取（否则优先用本 VM/全局缓存）；`allowRetry`——文件未到达时是否允许自动重试一次；读取成员 `ip`、设备凭据 `settings.deviceCred`、本机局域网 IP | 无返回（Unit）；副作用：启动/停止临时 TFTP 服务器、执行 `TelnetSessionManager.oneShotBatch`、更新 `_plcInfo`/`_plcInfoLoading`/`_plcInfoError`、写 `GatewayInfoCache` 与 `GatewaySessionRegistry`（clientId/model/version） | — |

<a id="commit-131"></a>

### 131. `154aab2` fix: PLC 端口解析兼容数字（mqtt.info port 不带引号）；PLC 加载中显示 TFTP 接收进度（阶段+已接收KB）

**时间**：2026-12-14 17:46:46 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+14 / −1 行

#### 131.1 提交更改描述

PLC 网关信息解析此前用正则 `"field":"([^"]+)"` 提取 `mqtt.info`/`product.info` 的字段值，只匹配带引号的字符串；实际设备上 `mqtt.info` 的 `port` 常是不带引号的数字，导致端口解析为空。本次提交（fix）把提取正则改为 `"field":\s*"?([^",}]+)"?`，同时兼容带引号与不带引号（数字）的值，并允许冒号后空白、结果去首尾空白。另外为改善弱网下的加载体验，加载流程现在通过新增的 `_plcLoadStatus`/`plcLoadStatus` 状态流报告进度：`1/3 连接网关（telnet）...`、`2/3 等待网关 TFTP 推送...` 或 `2/3 接收中 文件名 已接收KB`（等待循环中每 500ms 按已到文件大小刷新）、`3/3 解析网关信息...`，加载结束（含异常）时清空；该提交只改了 ViewModel，状态流尚未接入界面展示。仅修改 `loadPlcGatewayInternal` 与其内部辅助函数 `jf`，无新增或删除函数。

#### 131.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 14 | 1 |

#### 131.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `loadPlcGatewayInternal` | `ui/gateway/GatewayDetailViewModel.kt:314` |
| 修改 | `jf` | `ui/gateway/GatewayDetailViewModel.kt:409` |

#### 131.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增成员 `_plcLoadStatus`（`MutableStateFlow<String>`，私有）与对外只读流 `plcLoadStatus: StateFlow<String>`，用于向 UI 报告 PLC 网关信息加载的阶段与 TFTP 接收进度文本。

#### 131.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadPlcGatewayInternal`（修改） | 经 Telnet 让 PLC 网关组合抓取版本/MQTT 配置/产品信息并经手机侧 TFTP 接收、分段解析后写入状态与缓存；本次在各阶段更新 `_plcLoadStatus` 进度文本（连接/等待/接收中附已到文件 KB/解析，结束清空），等待循环实时刷新接收进度 | `force`——是否强制重新拉取（否则优先用缓存）；`allowRetry`——文件未到达时是否允许自动重试一次；读取成员 `ip`、设备凭据、本机局域网 IP | 无返回（Unit）；副作用：启停临时 TFTP 服务器、执行 `TelnetSessionManager.oneShotBatch`、更新 `_plcInfo`/`_plcInfoLoading`/`_plcInfoError`/`_plcLoadStatus`、写 `GatewayInfoCache` 与 `GatewaySessionRegistry` | — |
| `jf`（修改） | 从 JSON 文本按字段名提取字符串值：正则 `"字段":\s*"?([^",}]+)"?` 同时兼容带引号与不带引号（如 `port` 为数字）的值，允许冒号后空白并对结果去首尾空白；未命中返回空串 | `json`——JSON 文本（`mqtt.info`/`product.info` 内容）；`field`——要提取的字段名 | 返回 `String` 字段值或空串 | — |

<a id="commit-132"></a>

### 132. `7a4741e` ui: PLC 加载进度显示在网关信息页（进度条+阶段文字）

**时间**：2026-12-14 17:47:02 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+9 / −0 行

#### 132.1 提交更改描述

PLC 网关信息加载此前在界面上只有「刷新」按钮变为「加载中...」的提示，用户看不到具体进展。本次提交（ui）在网关信息页的 `PlcInfoTab` 中接入上一提交新增的 `plcLoadStatus` 状态流：加载期间（`plcInfoLoading` 为真）在「网关信息」标题行下方显示一条 `LinearProgressIndicator` 线性进度条，并用小字展示当前阶段文字（如「1/3 连接网关（telnet）...」「2/3 接收中 gw_info.txt xxKB」「3/3 解析网关信息...」），状态文本为空时回退显示「加载中...」。对使用者的可见效果：PLC 网关信息加载时能看到进度条与「连接/接收 TFTP/解析」各阶段及已接收字节数。仅修改 `PlcInfoTab` 一个函数，无新增或删除函数，也不涉及类型/属性变更。

#### 132.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 9 | 0 |

#### 132.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:1582` |

#### 132.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 132.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `PlcInfoTab`（修改） | 渲染 PLC 网关信息 Tab：进入时自动连接 Telnet 并拉取网关信息，展示固件升级入口、网关信息卡与 MQTT 连接信息卡；本次新增加载中（`plcInfoLoading`）时渲染线性进度条与 `plcLoadStatus` 阶段文字（为空回退「加载中...」） | `vm`——`GatewayDetailViewModel`，读取其 `plcInfo`/`plcDevices`/`plcInfoLoading`/`plcLoadStatus`/`plcInfoError` 及 `GatewaySessionRegistry` 的 clientIds/models/versions | 无返回；渲染 PLC 信息 Tab UI（进度条、阶段文字、升级入口、信息卡片），进入时 `LaunchedEffect` 触发 `connectTerminal` 与 `loadPlcGatewayInfo`，可打开 OTA 升级弹窗 | — |

<a id="commit-133"></a>

### 133. `2ab3667` fix: PLC 网关信息加载复用详情页已登录的 telnet 会话（不再 oneShotBatch 二次连接互踢），会话未就绪才回退一次性连接

**时间**：2026-12-14 17:50:20 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+31 / −5 行

#### 133.1 提交更改描述

PLC 网关的 telnetd 是单会话服务：详情页 `PlcInfoTab` 进入时已通过 `connectTerminal` 建立并登录了一条 telnet 会话，而加载网关信息的 `loadPlcGatewayInternal` 此前总是再调 `TelnetSessionManager.oneShotBatch` 另开一条连接，两条会话互相挤掉（互踢），导致加载失败或终端掉线。本次提交（fix）改为优先复用详情页已登录的会话：若 `telnet` 处于 `CONNECTED` 且已登录，直接 `telnet.send(combined)` 下发采集命令；会话未就绪时每 300ms 轮询、最多等 10 秒让详情页的自动连接完成登录后再下发；只有始终无法就绪才回退原来的 `oneShotBatch` 一次性连接。同时阶段文字从「1/3 连接网关（telnet）...」改为「1/3 下发采集命令...」（此时不再新建连接）。其余流程（TFTP 接收、分段解析、进度上报、缓存写入）不变。仅修改 `loadPlcGatewayInternal` 一个函数，无新增或删除函数。

#### 133.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 31 | 5 |

#### 133.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `loadPlcGatewayInternal` | `ui/gateway/GatewayDetailViewModel.kt:314` |

#### 133.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 133.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadPlcGatewayInternal`（修改） | 经 Telnet 下发组合命令采集 PLC 网关版本/MQTT/产品信息并经 TFTP 接收、解析后写入状态与缓存；本次优先复用详情页已登录的 telnet 会话下发命令（单会话设备避免 oneShotBatch 二次连接互踢），会话未就绪最多等 10 秒，仍不可用才回退一次性连接 | `force`——是否强制重新拉取（否则优先用缓存）；`allowRetry`——文件未到达时是否允许自动重试一次；读取成员 `ip`、会话注册表中 `telnet` 的 `state`/`loggedIn`、设备凭据、本机局域网 IP | 无返回（Unit）；副作用：优先 `telnet.send(combined)` 复用会话下发命令（必要时 `oneShotBatch` 一次性连接）、启停临时 TFTP 服务器、更新 `_plcInfo`/`_plcInfoLoading`/`_plcInfoError`/`_plcLoadStatus`、写 `GatewayInfoCache` 与 `GatewaySessionRegistry` | — |

<a id="commit-134"></a>

### 134. `ff9b6ef` feat: 关于页显示构建 Commit（GIT_HASH 注入 BuildConfig）；检查更新支持按 commit 比对

**时间**：2026-12-14 17:52:03 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+21 / −2 行

#### 134.1 提交更改描述

此前应用的「关于」页只显示版本名与版本号，检查更新也只按 `versionName` 是否相同判断是否最新版本，同一版本号的不同构建无法区分。本次提交（feat）在构建脚本中执行 `git rev-parse --short HEAD` 取当前提交短哈希，注入 `BuildConfig.GIT_HASH` 字段（获取失败时写 `unknown`），并在关于页信息卡新增「Commit」一行展示；检查更新改为「版本号 + commit」双重比对：更新清单 JSON 新增可选 `commit` 字段（由 `UpdateInfo` 承载），仅当远端 `versionName` 与本机相同、且（清单未提供 commit，或提供的 commit 与 `BuildConfig.GIT_HASH` 相同）时才判为「已是最新版本」，否则提示发现新版本；更新弹窗中同时显示当前版本（含 commit）与新版本 Commit，便于确认拉到的是哪次构建。

#### 134.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 13 | 0 |
| 修改 | `ui/about/AboutScreen.kt` | 8 | 2 |

#### 134.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AboutScreen` | `ui/about/AboutScreen.kt:46` |
| 修改 | `checkUpdate` | `ui/about/AboutScreen.kt:69` |

#### 134.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `UpdateInfo` 数据类新增 `commit: String` 字段，承载更新清单 JSON 中的 `commit`。
- 非 Kotlin 文件 `app/build.gradle.kts`：新增 `import java.io.ByteArrayOutputStream`；构建时执行 `git rev-parse --short HEAD` 捕获短哈希并 `buildConfigField("String", "GIT_HASH", …)` 注入 BuildConfig，同时开启 `buildConfig = true`；命令执行异常时写入 `unknown`。

#### 134.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AboutScreen`（修改） | 渲染关于页：信息卡显示版本/版本号/Commit/用途，检查更新卡提供更新服务器地址输入与检查按钮，发现新版本时弹出下载确认框；本次新增展示 `BuildConfig.GIT_HASH`（信息卡「Commit」行、弹窗中当前版本括号内及「新版本 Commit」行） | 无参；读取包管理器的 versionName/versionCode、`settings.updateUrl` 持久化配置、`BuildConfig.GIT_HASH` | 无返回；渲染关于页 UI 与更新弹窗，内部定义并触发 `checkUpdate`/`downloadApk`，更新 `updateUrl`/`checking`/`status`/`updateInfo` 状态 | — |
| `checkUpdate`（修改） | 从填写的更新服务器地址 HTTP GET JSON 清单并解析为 `UpdateInfo`（versionName/apkUrl/notes/commit）；最新判定改为版本名相同且（清单 commit 为空或等于 `BuildConfig.GIT_HASH`）才判最新，否则提示发现新版本并弹窗 | 无参；读取界面状态 `updateUrl`（更新服务器地址） | 无返回；副作用：在 IO 线程发起 HTTP 请求、`settings.setUpdateUrl` 保存地址、更新 `checking`/`status`/`updateInfo` 状态驱动弹窗 | — |

<a id="commit-135"></a>

### 135. `c67ddef` feat: 直连通道下发 zigbee 网关自身命令时自动改走云端（不再拦截提示）

**时间**：2026-12-14 17:59:05 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+7 / −7 行

#### 135.1 提交更改描述

命令下发页此前在「直连」通道下选择 zigbee 中枢网关自身作为目标时会直接拦截：提示「只从云端接收，请切换云端-正式/测试通道下发」并终止发送——原因是 zigbee 网关的命令固件（`KCPlugIn`）只订阅云端的 `command/down`，发到它的本地 broker 不会被执行。本次提交（feat）把拦截改为自动改道：新增 `forceCloud` 判定（`channel == "local"` 且网关协议为 zigbee），命中时状态栏提示「zigbee 网关自身命令只从云端接收，已自动改走云端下发...」，并继续执行云端 HTTP API 下发分支；只有「直连通道且非 zigbee 网关自身命令」（PLC/四寸屏等）才走中枢网关本地 broker 的 MQTT 发布。对使用者的可见效果：在直连通道下发 zigbee 网关自身命令不再被拦截报错，无需手动切换通道，页面会提示自动改走云端并完成下发。仅改动 `CommandScreen` 及其内嵌 `send` 函数（同一处逻辑），无新增或删除函数。

#### 135.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 7 | 7 |

#### 135.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `send` | `ui/command/CommandScreen.kt:340` |

#### 135.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 135.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页 Composable：提供命令/网关类型/目标设备/通道四个下拉与参数输入，自动匹配已连接网关 MAC，生成 MQTT topic 与 payload 并经内嵌 `send` 下发；本次其直连逻辑改为 zigbee 网关自身命令不再拦截提示，而是置 `forceCloud` 自动改走云端通道下发 | 无参；读取 `GatewaySessionRegistry` 的 clientIds/models/sessions（匹配网关 MAC） | 无返回；渲染命令下发页 UI（下拉、参数输入、topic/payload/状态文本），内嵌 `genCommand`/`send` 等收发逻辑 | — |
| `send`（修改） | 按通道下发已生成的命令：直连且非 forceCloud 时经 `HubMqttConnection.ensure` 连中枢网关 broker 并 `publishRaw`；本次新增 `forceCloud` 判定——直连通道选 zigbee 网关自身时不再拦截返回，而是提示已自动改走云端，落入云端 HTTP API（POST `{clientId, topic, message}`）分支 | 无参；读取界面状态 `topic`/`payload`/`channel`/`gwType`/`gwMac` 及 `GatewaySessionRegistry.sessions`、手机本机 IP | 无返回；副作用：MQTT `publishRaw`（QoS 1）或 POST 云端 `…/api/v2/mqtt/cmd/send`，持续更新 `status` 文案 | — |

<a id="commit-136"></a>

### 136. `6fd68f6` fix: 直连通道一律走中枢网关本地 broker MQTT（含 zigbee 网关自身命令），不转云端

**时间**：2026-12-14 18:00:52 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −7 行

#### 136.1 提交更改描述

上一提交 `c67ddef` 曾把「直连通道 + zigbee 网关自身命令」改为自动改走云端下发（不再拦截）；本次提交（fix）撤回了这一改道逻辑，直连通道恢复为一律走中枢网关本地 broker MQTT，不再有任何例外：删除 `forceCloud` 判定、`forceCloud` 时「已自动改走云端下发...」的提示以及 `channel == "local" && !forceCloud` 的条件，恢复为简单的 `if (channel == "local")` 即进入本地 broker 分支——经 `HubMqttConnection.ensure` 连接 zigbee 中枢网关（会话注册表 ZIGBEE 网关 IP 优先，本机网段 `.201` 兜底）并 `publishRaw` 发布；云端 HTTP API 分支只在「云端-正式/测试」通道下执行。即：含 zigbee 网关自身命令在内的所有直连下发都不再转云端。对使用者的可见效果：直连通道选择 zigbee 网关自身下发时，命令会直接发布到中枢网关本地 broker，状态栏不再出现自动改道云端的提示。仅改动 `CommandScreen` 及其内嵌 `send` 函数（同一处逻辑），无新增或删除函数。

#### 136.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 2 | 7 |

#### 136.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:183` |
| 修改 | `send` | `ui/command/CommandScreen.kt:340` |

#### 136.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 136.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页 Composable：提供命令/网关类型/目标设备/通道四个下拉与参数输入，自动匹配已连接网关 MAC，生成 MQTT topic 与 payload 并经内嵌 `send` 下发；本次撤销上一提交的 `forceCloud` 自动转云端逻辑，直连通道一律走中枢网关本地 broker | 无参；读取 `GatewaySessionRegistry` 的 clientIds/models/sessions（匹配网关 MAC） | 无返回；渲染命令下发页 UI（下拉、参数输入、topic/payload/状态文本），内嵌 `genCommand`/`send` 等收发逻辑 | — |
| `send`（修改） | 按通道下发已生成的命令：本次删除 `forceCloud` 判定与转云端分支，直连通道一律经 `HubMqttConnection.ensure` 连中枢网关 broker 后 `publishRaw`（QoS 1）发布（含 zigbee 网关自身命令）；云端 HTTP API 仅在云端通道使用 | 无参；读取界面状态 `topic`/`payload`/`channel`/`gwType`/`gwMac` 及 `GatewaySessionRegistry.sessions`、手机本机 IP | 无返回；副作用：直连时 MQTT `publishRaw` 到中枢 broker，云端通道 POST `…/api/v2/mqtt/cmd/send`，持续更新 `status` 文案 | — |

<a id="commit-137"></a>

### 137. `f246620` fix: MQTT 日志 payload 不再截断 400 字符——默认 4 行折叠，点击卡片展开全文

**时间**：2026-12-14 18:05:35 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+17 / −1 行

#### 137.1 提交更改描述

MQTT 日志页消息卡片里的 payload 此前被固定截断为前 400 字符（`e.payload.take(400)`），长报文（如完整设备列表响应）看不全。本次提交（fix）改为不截断、按需展开：每条消息卡片内新增独立的 `expanded` 状态（`remember { mutableStateOf(false) }`），payload 文本完整渲染但默认 `maxLines = 4` 折叠、超出部分省略号（`TextOverflow.Ellipsis`）；点击 payload 文本即可在折叠/展开之间切换（展开后 `Int.MAX_VALUE` 行显示全文）；当处于折叠状态且 payload 超过 160 字符时，在文本下方追加「点击展开全文」提示。其余部分（自动连接订阅、MAC/code 筛选、状态头等）不变。仅修改 `MqttClientScreen` 一个函数，无新增或删除函数。

#### 137.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 17 | 1 |

#### 137.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:66` |

#### 137.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 137.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `MqttClientScreen`（修改） | 渲染「MQTT 日志」页：自动连 zigbee 中枢网关 broker 并订阅 `#`，按 MAC/code 的 FilterChip 筛选并倒序展示消息卡片；本次消息 payload 不再截断 400 字符——每卡独立 `expanded` 状态默认 4 行折叠省略号，点击文本切换展开全文，折叠且超 160 字符时提示「点击展开全文」 | 无参；读取 `HubMqttConnection.wrapper` 的 `state`/`messages`、`GatewaySessionRegistry.sessions` 扫描会话及手机本机 IPv4 网段 | 无返回；渲染 MQTT 日志页 UI（状态头、筛选 chips、可展开的消息卡片）；副作用：`LaunchedEffect` 触发 `HubMqttConnection.ensure(hubIp)` 兜底连接与自动订阅 | — |

<a id="commit-138"></a>

### 138. `34b9287` feat: MQTT 日志新增按 messageType 筛选（与 MAC/code 筛选并列，可组合）

**时间**：2026-12-14 18:08:26 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+31 / −1 行

#### 138.1 提交更改描述

MQTT 日志页此前只支持按 MAC（topic 包含匹配）和按 code（payload 字段）两种筛选，本次提交新增第三种按 `messageType` 的筛选，三种条件以逻辑与组合、可同时生效。新增顶层私有函数 `messageTypeOf`，用 `JSONObject` 容错解析 payload 并提取 `messageType` 字段（解析失败返回空串）；`MqttClientScreen` 组合函数新增 `msgTypeFilter` 状态（`rememberSaveable`），从消息列表统计去重后的可选类型集合 `msgTypes`，把 messageType 判断追加进过滤表达式，并在 MAC/code 筛选区之后渲染「按 messageType 筛选」的 `FlowRow`，提供「全部」以及最多前 8 个类型的 `FilterChip`，点击选中、再次点击取消。对使用者的可见效果是 MQTT 日志页可按消息类型快速过滤日志条目。

#### 138.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 31 | 1 |

#### 138.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `messageTypeOf` | `ui/mqtt/MqttClientScreen.kt:63` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:72` |

#### 138.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 文件级新增一行 KDoc 注释「从 payload 提取 messageType 字段。」（`MqttClientScreen.kt` 顶层）。

#### 138.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `messageTypeOf`（新增） | 从 MQTT 消息 payload 提取 `messageType` 字段用于筛选：用 `runCatching` 包裹 `JSONObject(payload)` 容错解析，解析失败返回空串，成功则 `optString` 取 `messageType` | `payload: String`——MQTT 消息的 JSON 载荷文本 | `String`：payload 中的 `messageType` 值，解析失败或字段缺失时为空串 | — |
| `MqttClientScreen`（修改） | MQTT 日志页新增按 messageType 筛选：新增 `msgTypeFilter` 状态并用 `remember2(messages)` 统计去重后的可选类型集合 `msgTypes`，在原 MAC/code 过滤条件后追加 messageType 判断（忽略大小写），渲染「按 messageType 筛选」的 `FlowRow`（「全部」Chip 加最多 8 个类型 Chip，点击切换、再点取消） | 无参；读取 `HubMqttConnection.wrapper` 的 `state`/`messages`、`GatewaySessionRegistry.sessions`，以及既有 `macFilter`/`codeFilter` 状态 | 无返回；渲染 MQTT 日志页（连接状态头、MAC/code/messageType 三组筛选 Chip、日志列表），筛选结果随 Chip 点击实时更新 | — |

<a id="commit-139"></a>

### 139. `972988e` fix: PLC 信息加载加诊断（手机IP/TFTP端口/会话通道/收到文件）+12秒无文件自动补发+30秒超时

**时间**：2026-12-14 18:14:11 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+15 / −6 行

#### 139.1 提交更改描述

PLC 信息加载此前偶发失败且没有任何可排查信息：网关通过 telnet 会话收到的采集命令可能被 shell 吞掉，TFTP 推送文件不到时只提示「网络质量差，传输丢包」。本次提交对 `loadPlcGatewayInternal` 做三处修复：把「是否经已登录 telnet 会话发送」的局部变量 `sent` 更名为 `viaSession`；等待文件的总超时从 25 秒延长到 30 秒，并新增补发逻辑——若走会话路径且 12 秒后（`deadline - 18_000`）文件仍未到达，自动把组合命令经 `telnet.send` 补发一次；失败重试的错误提示改为附带诊断信息（手机 IP、TFTP 端口、是否走会话通道、`tftp_recv` 目录里已收到文件的名字与字节数）。对使用者的可见效果是弱网下 PLC 信息加载成功率提高、失败时能直接看到卡在哪一环。

#### 139.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 15 | 6 |

#### 139.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `loadPlcGatewayInternal` | `ui/gateway/GatewayDetailViewModel.kt:314` |

#### 139.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 139.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadPlcGatewayInternal`（修改） | 加载 PLC 网关信息：优先从缓存恢复，否则取手机 IP、起临时 TFTP 服务器、拼组合命令（grep 版本/读 `mqtt.info`/`product.info` 写 `/tmp/gw_info.txt` 后 TFTP 推回）；本次新增 12 秒无文件时经 `telnet.send` 补发一次命令、超时从 25 秒延至 30 秒，失败提示附带手机 IP/TFTP 端口/会话通道/已收文件诊断 | `force: Boolean`——是否强制重新拉取（否则优先用本 VM/全局缓存）；`allowRetry: Boolean`——文件未到达时是否允许自动重试一次 | 无返回；副作用：更新 `_plcInfo`/`_plcInfoError`/`_plcLoadStatus` 状态，经 telnet 会话或 `oneShotBatch` 下发采集命令，TFTP 接收文件并解析出版本/MQTT/产品信息写入 `GatewayInfoCache` 与 `GatewaySessionRegistry` | — |

## 五、2026-12-15（3 个提交）

<a id="commit-140"></a>

### 140. `8d376f0` feat: MQTT 消息本地 SQLite 落库 + 历史查询页（topic/payload 模糊过滤、分页加载、清空库）；接收节流 1s 批量刷入内存防消息风暴闪退

**时间**：2026-12-15 09:05:37 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+293 / −5 行

#### 140.1 提交更改描述

MQTT 日志页此前把订阅 `#` 收到的所有消息堆进内存列表，消息风暴下每条消息都触发列表更新与 UI 重组，容易把应用压垮闪退。本次提交新增单例 `MqttLogStore`（`SQLiteOpenHelper`，库名 `mqtt_log.db`、表 `mqtt_log`，上限 10 万行自动裁剪最旧），所有消息经单线程执行器异步落库持久保存；`MqttClientWrapper.addMessage` 改为「先落库、再进 `pendingMessages` 待刷队列，距上次刷入满 1 秒才批量 `flushPending` 进内存列表」的节流策略。UI 上新增「实时 / 历史查询（本地库）」模式切换，历史查询区 `HistoryQuerySection` 支持 topic/payload 模糊过滤、每页 100 条以 `ts` 为游标分页加载、显示命中总数、一键清空日志库；实时模式的反转加过滤计算也改用 `remember2` 缓存，仅在消息列表或筛选条件变化时重算。对使用者的可见效果是消息风暴下页面不再卡死闪退，且断开后的历史消息可在本地库中检索。

#### 140.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/mqtt/MqttClientWrapper.kt` | 20 | 1 |
| 新增 | `net/mqtt/MqttLogStore.kt` | 125 | 0 |
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 148 | 4 |

#### 140.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `flushPending` | `net/mqtt/MqttClientWrapper.kt:72` |
| 新增 | `onCreate` | `net/mqtt/MqttLogStore.kt:20` |
| 新增 | `onUpgrade` | `net/mqtt/MqttLogStore.kt:29` |
| 新增 | `insertAsync` | `net/mqtt/MqttLogStore.kt:36` |
| 新增 | `insert` | `net/mqtt/MqttLogStore.kt:40` |
| 新增 | `query` | `net/mqtt/MqttLogStore.kt:63` |
| 新增 | `count` | `net/mqtt/MqttLogStore.kt:101` |
| 新增 | `clear` | `net/mqtt/MqttLogStore.kt:116` |
| 新增 | `oldestId` | `net/mqtt/MqttLogStore.kt:121` |
| 新增 | `HistoryQuerySection` | `ui/mqtt/MqttClientScreen.kt:316` |
| 新增 | `query` | `ui/mqtt/MqttClientScreen.kt:327` |
| 修改 | `addMessage` | `net/mqtt/MqttClientWrapper.kt:60` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:76` |

#### 140.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增 object `MqttLogStore`（`net/mqtt/MqttLogStore.kt`）：MQTT 消息本地 SQLite 存储封装——常量 `DB_NAME`（`"mqtt_log.db"`）、`TABLE`（`"mqtt_log"`）、`MAX_ROWS`（100000）；懒加载 `helper`（`SQLiteOpenHelper`，版本 1，`onCreate` 建表并建 `id DESC` 索引）与单线程串行写执行器 `writer`。
- `MqttClientWrapper` 新增成员 `pendingMessages`（待批量刷入内存列表的消息队列）与 `lastFlushMs`（上次刷入时间戳），配合 1 秒节流。
- 非函数改动：新文件 `MqttLogStore.kt` 的 package 声明、`ContentValues`/`SQLiteDatabase`/`SQLiteOpenHelper` 等 import 与类注释；`MqttClientScreen.kt` 新增 `Button`/`OutlinedButton`/`OutlinedTextField`/`launch` import、历史查询区 KDoc，以及 `MqttClientWrapper.kt` 类内两行空行。

#### 140.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `flushPending`（新增） | 把 `pendingMessages` 待刷队列在锁内整体取出并清空、记录刷入时间 `lastFlushMs`，追加进 `_messages` 内存列表并按 `maxMessages` 截断，实现 1 秒节流的批量刷入 | 无参；读取成员 `pendingMessages`（synchronized 列表）、`maxMessages`，写 `lastFlushMs` | 无返回；副作用：清空待刷队列、更新 `_messages` StateFlow 触发 UI 刷新 | — |
| `onCreate`（新增） | `mqtt_log.db` 首次创建时建 `mqtt_log` 表（id 自增主键、ts/topic/payload/qos/retained/direction），并建 `id DESC` 降序索引 `idx_mqtt_log_id` 加速按新到旧查询 | `db: SQLiteDatabase`——系统回调传入的可写数据库句柄 | 无返回；副作用：执行建表与建索引 SQL | `mqtt_log（App 本地 SQLite）· CREATE TABLE id/ts/topic/payload/qos/retained/direction + CREATE INDEX idx_mqtt_log_id ON mqtt_log(id DESC)` |
| `onUpgrade`（新增） | 数据库升级回调的空实现：当前库版本为 1，不做任何表结构迁移，保留旧数据 | `db: SQLiteDatabase`、`oldVersion: Int`/`newVersion: Int`——系统回调传入的旧新版本号 | 无返回；函数体为空，无任何操作 | — |
| `insertAsync`（新增） | 把单条 MQTT 消息的落库任务投递给单线程 `writer` 执行器异步执行 `insert`，`runCatching` 吞掉异常，保证写库不阻塞收消息路径 | `e: MqttMessageEvent`——一条收/发的 MQTT 消息事件（topic/payload/qos/retained/direction/timestamp） | 无返回；副作用：任务入队 `writer`，由 `insert` 在后台线程完成实际写入 | 经 `insert` 间接执行：`mqtt_log`（App 本地 SQLite）· INSERT 与容量裁剪 |
| `insert`（新增） | 向 `mqtt_log` 表写入一条消息记录；随后查 `MAX(id)`，当自增 id 恰为 500 的倍数时执行 `DELETE WHERE id <= maxId-100000`，把库容量守在 `MAX_ROWS`（10 万行）以内 | `e: MqttMessageEvent`——要落库的 MQTT 消息事件 | 无返回；副作用：INSERT 一行；每满 500 条触发一次按 id 裁剪旧数据 | `mqtt_log（App 本地 SQLite）· INSERT ts/topic/payload/qos/retained/direction；SELECT MAX(id)，id 为 500 倍数时 DELETE WHERE id <= maxId-100000` |
| `query`（新增） | 分页查询历史消息（新→旧）：拼 WHERE——topic/payload 非空则加 `LIKE %..%` 模糊条件、`beforeTs` 非空则加 `ts <` 游标条件，`ORDER BY id DESC LIMIT limit`，逐行还原 `MqttMessageEvent` 返回 | `topicLike: String?`/`payloadLike: String?`——模糊过滤关键词（空则不过滤）；`limit: Int`——每页条数；`beforeTs: Long?`——上一页最旧一条的时间戳（null 表示第一页） | `List<MqttMessageEvent>`：按 id 从新到旧排列的命中消息列表 | `mqtt_log（App 本地 SQLite）· SELECT id/ts/topic/payload/qos/retained/direction · WHERE topic LIKE 与 payload LIKE 可选 AND ts < 游标 · ORDER BY id DESC LIMIT` |
| `count`（新增） | 统计满足 topic/payload 模糊条件的历史消息总行数，供历史查询页显示「共 N 条」及判断能否加载更多 | `topicLike: String?`/`payloadLike: String?`——模糊过滤关键词（默认 null 不过滤） | `Long`：满足条件的行数，空结果为 0 | `mqtt_log（App 本地 SQLite）· SELECT COUNT(*) · WHERE topic LIKE 与 payload LIKE 可选条件` |
| `clear`（新增） | 清空整个 `mqtt_log` 表：无条件的 delete 投递到 `writer` 单线程异步执行，`runCatching` 吞掉异常 | 无参；读取 `helper.writableDatabase` | 无返回；副作用：异步删除表中全部行 | `mqtt_log（App 本地 SQLite）· DELETE 全表（writer 单线程异步）` |
| `oldestId`（新增） | 查 `mqtt_log` 表当前最小的自增 id（注释标注供分页游标使用），空表返回 0 | 无参；读取 `helper.readableDatabase` | `Long`：表中最小 id，无数据时为 0 | `mqtt_log（App 本地 SQLite）· SELECT MIN(id)` |
| `HistoryQuerySection`（新增） | 历史查询区组合函数：渲染 topic/payload 两个模糊过滤输入框、「查询」「清空日志库」按钮、总数与已加载条数提示、结果 `LazyColumn`（每条卡片显示 topic、时间、payload 前 600 字符）及「加载更多」分页按钮与空结果提示 | 无参；读取本地状态 `topicLike`/`payloadLike`/`results`/`total`/`busy` 及 `MqttLogStore` 单例 | 无返回；渲染历史查询 UI；查询/加载更多在 IO 线程调 `MqttLogStore.query`+`count` 刷新结果，「清空日志库」调 `MqttLogStore.clear` 并清空列表 | 经 `MqttLogStore.query`/`count`/`clear` 间接执行：`mqtt_log`（App 本地 SQLite）· SELECT 分页查询、SELECT COUNT(*) 与 DELETE 全表 |
| `query`（新增） | `HistoryQuerySection` 内部的查询执行函数：`loadMore` 时取已加载结果最后一条的 `timestamp` 作 `beforeTs` 游标，在 IO 线程调 `MqttLogStore.query`（每页 100 条）与 `MqttLogStore.count`，首查替换、加载更多则追加结果并更新总数 | `loadMore: Boolean`——false 首次查询（重置列表），true 追加下一页；关键词取自外层 `topicLike`/`payloadLike` 状态 | 无返回；副作用：更新 `results`/`total`/`busy` 状态驱动结果列表与按钮刷新 | 经 `MqttLogStore.query`/`count` 间接执行：`mqtt_log`（App 本地 SQLite）· SELECT 分页查询（LIMIT 100、ts 游标）与 SELECT COUNT(*) |
| `addMessage`（修改） | 收到 MQTT 消息时的处理从「直接追加内存列表」改为：先 `MqttLogStore.insertAsync` 异步落库，再把消息加进 `pendingMessages` 队列，仅当距上次刷入满 1000 毫秒才调 `flushPending` 批量刷入，避免消息风暴下每条都触发 UI 重组 | `event: MqttMessageEvent`——一条收/发的 MQTT 消息事件 | 无返回；副作用：消息异步落库、入待刷队列、按 1 秒节流条件批量更新 `_messages` | 经 `MqttLogStore.insertAsync` 间接执行：`mqtt_log`（App 本地 SQLite）· INSERT 单条（异步） |
| `MqttClientScreen`（修改） | MQTT 日志页新增「实时 / 历史查询（本地库）」模式切换（`historyMode` 状态加两个 `FilterChip`），历史模式渲染 `HistoryQuerySection` 后提前返回；实时模式的反转+三重筛选计算包进 `remember2(messages to Triple(macFilter, codeFilter, msgTypeFilter))` 缓存，避免消息风暴下每帧全表重算 | 无参；读取 `HubMqttConnection.wrapper` 的 `state`/`messages`、`GatewaySessionRegistry.sessions` 及 MAC/code/messageType 筛选状态 | 无返回；渲染模式切换 Chip、连接状态头，以及实时日志列表或历史查询区 | — |

<a id="commit-141"></a>

### 141. `8b91455` feat: zigbee 详情页新增「场景」Tab——本地场景(8080 API)+云端徽章(按 /usr/scene 与 cloud 目录判定)+双控绑定(gateway.db BindInfo)

**时间**：2026-12-15 11:53:18 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+244 / −1 行

#### 141.1 提交更改描述

zigbee 中枢网关的详情页此前只能看网关信息、设备列表、日志、数据库等，看不到网关上配置了哪些场景和双控绑定。本次提交为其新增「场景」Tab：网络层 `GatewayApiClient.fetchScenes` 经网关 8080 插件 API 拉取本地场景（`GET /scene/list` 取 sceneId 列表，逐个 `POST /scene/get` 解析 `sceneJson` 得到名称、启用状态、动作数、触发数）；`loadScenes` 在 IO 线程再经 SSH 执行 `ls /usr/scene` 与 `ls /usr/scene/cloud`，按是否存在同名 `.sce` 文件判定每个场景的「本地」「云端」徽章，API 列表没有但 cloud 目录有的纯云端场景用 `head -c 300` 读文件头提取 name 兜底展示；双控绑定则把网关 `/root/gateway.db` 经 `gwFetchFile`（zigbee 走 SSH `fetchFile`）拉到本地缓存 `remote_gateway.db`，用 `SQLiteDatabase` 只读打开后查询 `BindInfo` 表。UI 层 `SceneTab` 渲染场景卡片（名称、已启用/已停用、本地/云端徽章、自动化或一键执行类型）与双控绑定列表（源/目的 MAC 后 6 位、属性、BindMode），支持手动刷新。对使用者的可见效果是无需登录后台即可在详情页核对网关的场景配置与开关属性级双控关系。

#### 141.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 39 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 97 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 108 | 0 |

#### 141.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `fetchScenes` | `net/gateway/GatewayApiClient.kt:108` |
| 新增 | `SceneTab` | `ui/gateway/GatewayDetailScreen.kt:1442` |
| 新增 | `loadScenes` | `ui/gateway/GatewayDetailViewModel.kt:776` |
| 新增 | `idsOf` | `ui/gateway/GatewayDetailViewModel.kt:789` |
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:59` |

#### 141.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增数据类 `GwScene`（`GatewayApiClient.kt`）：场景 API 结果（`sceneId`/`name`/`enable`/`actionCount`/`triggerCount`）。
- 新增嵌套数据类 `SceneCard`（在 `GwScene` 基础上增加 `hasLocal`/`hasCloud` 徽章字段）与 `BindCard`（`srcMac`/`dstMac`/`srcProp`/`dstProp`/`bindMode`），均在 `GatewayDetailViewModel` 内。
- `GatewayDetailViewModel` 新增状态属性对：`_sceneCards`/`sceneCards`、`_bindCards`/`bindCards`、`_sceneLoading`/`sceneLoading`、`_sceneError`/`sceneError`（`MutableStateFlow`/`StateFlow`）。
- 非函数改动：`GatewayApiClient.kt` 新增 `GwScene` 数据类、`fetchScenes` 的 KDoc（`GET /scene/list` 无需 token、`/scene/get` 为 POST JSON）及文件级注释；`GatewayDetailScreen.kt` 新增 `AssistChip` import 与「场景与双控」分隔注释；`GatewayDetailViewModel.kt` 新增场景/双控区块注释。

#### 141.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fetchScenes`（新增） | 经网关 8080 插件 API 拉取本地场景列表：token 为空先 `login()`，`GET /scene/list` 取 sceneId 数组，逐个 `POST /scene/get` 解析 `sceneJson` 提取名称/启用/动作数/触发数组装 `GwScene`，单项失败跳过 | 无参；读取 `token` 成员（必要时自动登录），经 `http()` 调网关 8080 API | `List<GwScene>`：场景列表（sceneId/名称/是否启用/动作数/触发数），列表接口失败返回空列表 | — |
| `SceneTab`（新增） | 「场景」Tab 组合函数：进入时 `LaunchedEffect` 触发 `loadScenes`，渲染标题与刷新按钮、错误提示、场景卡片列表（名称、已启用/已停用、「本地」「云端」AssistChip 徽章、自动化「动作N/触发N」或一键执行「动作N」标签）及双控绑定卡片列表（源→目的 MAC 后 6 位与属性、BindMode 说明），空态显示占位文案 | `vm: GatewayDetailViewModel`——详情页 ViewModel，订阅其 `sceneCards`/`bindCards`/`sceneLoading`/`sceneError` | 无返回；渲染场景与双控绑定列表；点击刷新按钮或进入页面时调 `vm.loadScenes()` | — |
| `loadScenes`（新增） | 加载场景与双控数据（仅 zigbee）：IO 线程先 `api.fetchScenes()` 拿本地场景；经 SSH `ls /usr/scene` 与 `ls /usr/scene/cloud` 收集 `.sce` 文件名得到本地/云端 sceneId 集合生成带徽章的 `SceneCard`，纯云端场景用 `head -c 300` 读文件头正则提取名称兜底；再把 `/root/gateway.db` 经 `gwFetchFile` 拉到本地缓存 `remote_gateway.db`，`SQLiteDatabase` 只读打开后 `rawQuery` 查 `BindInfo` 全表装成 `BindCard` | 无参；读取成员 `type`（当前网关类型）、`api`（8080 API 客户端）、`ssh`（已建立的 SSH 会话），经 `gwFetchFile` 下载网关数据库 | 无返回；副作用：更新 `_sceneCards`/`_bindCards`/`_sceneLoading`/`_sceneError`；经 SSH 执行 `ls`/`head` 命令、下载 `gateway.db` 并查询后关闭连接 | `gateway.db（网关侧，经 gwFetchFile→ssh.fetchFile 拉取到本地缓存 remote_gateway.db 后 SQLiteDatabase 只读打开）· SELECT BindInfo · 取 SrcMac/DstMac/SrcProperty/DstProperty/BindMode 全表` |
| `idsOf`（新增） | `loadScenes` 内的局部辅助函数：把 `ls` 命令输出逐行 trim，筛选以 `.sce` 结尾的行并去掉后缀，得到场景 id 集合，用于判定场景的本地/云端徽章 | `out: String`——`ls /usr/scene` 或 `ls /usr/scene/cloud` 的命令输出文本 | `Set<String>`：去重后的场景 id 集合（不含 `.sce` 后缀） | — |
| `GatewayDetailScreen`（修改） | 网关详情页为 zigbee 新增「场景」Tab：`zigbeeTabs` 列表末尾追加「场景」，并在 Tab 内容 `when` 分发中增加 `tabName == "场景" -> SceneTab(vm)` 分支，其余 Tab 与头部结构不变 | `ip: String`——网关 IP；`type: GwType`——网关类型（决定 Tab 集合） | 无返回；渲染详情页头部（类型标识/IP/状态栏）、可滚动 Tab 行与当前 Tab 内容，zigbee 下多出「场景」页 | — |

<a id="commit-142"></a>

### 142. `1ada101` feat: 场景卡片点击展开触发条件/执行条件/执行动作明细，去掉本地/云端/类型徽章

**时间**：2026-12-15 12:02:06 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+55 / −18 行

#### 142.1 提交更改描述

上一版「场景」Tab 的场景卡片只有名称、启用状态和本地/云端徽章、自动化/一键执行类型标签，看不出场景具体做什么。本次提交给 `GwScene` 和 `SceneCard` 各增加 `detail` 明细字段：`fetchScenes` 解析 `sceneJson` 时调用新增的 `buildSceneDetail`，把 `triggers`/`conditions`/`actions` 三个数组渲染成「触发条件/执行条件/执行动作」三段多行文本（条件行显示 `type: 参数`，动作行显示 `设备别名 [serviceName]: 参数`，参数由 `fmtParams` 拍平成 `key=value` 逗号串），`loadScenes` 把该明细透传进 `SceneCard`。UI 上 `SceneTab` 去掉本地/云端徽章与自动化/一键执行标签，场景卡片改为点击展开/收起：收起时提示「点击查看触发条件与执行动作」，展开时以等宽字体显示明细文本（为空则显示「无明细」占位）。双控绑定列表与数据加载、刷新逻辑不变。

#### 142.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 32 | 1 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 21 | 17 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 2 | 0 |

#### 142.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `fmtParams` | `net/gateway/GatewayApiClient.kt:52` |
| 新增 | `buildSceneDetail` | `net/gateway/GatewayApiClient.kt:58` |
| 新增 | `section` | `net/gateway/GatewayApiClient.kt:60` |
| 修改 | `fetchScenes` | `net/gateway/GatewayApiClient.kt:138` |
| 修改 | `SceneTab` | `ui/gateway/GatewayDetailScreen.kt:1442` |
| 修改 | `loadScenes` | `ui/gateway/GatewayDetailViewModel.kt:777` |

#### 142.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GwScene`（`GatewayApiClient.kt`）与 `SceneCard`（`GatewayDetailViewModel.kt`）各新增属性 `detail: String = ""`——触发/条件/动作的可读明细文本。
- 非函数改动：`GatewayApiClient.kt` 文件级注释更新（`GwScene` KDoc 补充 detail 说明）并新增「场景明细文本」注释；新增顶层函数 `fmtParams`/`buildSceneDetail`。

#### 142.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fmtParams`（新增） | 把条件/动作对象里的 `params` JSON 节点拍平成可读参数串：遍历键值对拼成 `key=value`、以「, 」连接，`params` 为 null 返回空串 | `params: JSONObject?`——trigger/condition/action 条目中的 `params` 对象 | `String`：`key=value` 逗号分隔的参数文本，无参数时为空串 | — |
| `buildSceneDetail`（新增） | 把场景 `sceneJson` 渲染成多行明细文本：依次处理 `triggers`（触发条件）、`conditions`（执行条件）、`actions`（执行动作）三个数组，空数组分区跳过；条件行输出 `type: 参数`，动作行输出 `设备别名 [serviceName]: 参数` | `sj: JSONObject`——`/scene/get` 返回解析出的场景 JSON 对象 | `String`：「触发条件:/执行条件:/执行动作:」三段、每条以「· 」开头的明细文本，尾部去掉多余空白 | — |
| `section`（新增） | `buildSceneDetail` 内的局部辅助函数：数组非空时先追加分区标题行，再对每个元素调 `render` lambda 生成一行、以「· 」前缀逐条追加 | `title: String`——分区标题（如「触发条件:」）；`arr: JSONArray?`——条目数组；`render: (JSONObject) -> String`——单条渲染函数 | 无返回；副作用：把标题与逐条明细追加进外层 `StringBuilder sb` | — |
| `fetchScenes`（修改） | 经网关 8080 插件 API 拉取本地场景：`GET /scene/list` 取 sceneId 列表、逐个 `POST /scene/get` 解析 `sceneJson`；本次在组装 `GwScene` 时新增调用 `buildSceneDetail(sj)` 生成触发/条件/动作明细填充 `detail` 字段，其余逻辑不变 | 无参；读取 `token` 成员（为空先 `login()`），经 `http()` 调网关 8080 API | `List<GwScene>`：场景列表（sceneId/名称/启用/动作数/触发数/明细文本），失败项跳过、列表接口失败返回空列表 | — |
| `SceneTab`（修改） | 「场景」Tab 的场景卡片改为点击展开/收起：每个卡片用 `remember(sc.sceneId)` 维护 `expanded` 状态、`Card` 加 `clickable` 切换；去掉「本地」「云端」徽章和自动化/一键执行类型标签，展开时以等宽字体显示 `sc.detail`（空则显示「无明细」），收起时显示「点击查看触发条件与执行动作」提示；双控绑定列表、刷新按钮与错误提示不变 | `vm: GatewayDetailViewModel`——详情页 ViewModel，订阅 `sceneCards`/`bindCards`/`sceneLoading`/`sceneError` | 无返回；渲染场景卡片列表（可展开明细）与双控绑定卡片列表；点击卡片切换展开态，点击刷新调 `vm.loadScenes()` | — |
| `loadScenes`（修改） | 加载场景与双控数据（仅 zigbee）：IO 线程 `api.fetchScenes()` 拿场景、SSH `ls /usr/scene` 与 `/usr/scene/cloud` 判定本地/云端徽章、纯云端场景 `head -c 300` 兜底、拉取 `gateway.db` 查 `BindInfo`；本次仅在构造 `SceneCard` 时透传新增的 `detail = sc.detail` 字段，其余不变 | 无参；读取成员 `type`、`api`、`ssh`，经 `gwFetchFile` 下载网关数据库 | 无返回；副作用：更新 `_sceneCards`/`_bindCards`/`_sceneLoading`/`_sceneError`；经 SSH 执行 `ls`/`head` 命令、下载 `gateway.db` 并查询后关闭 | `gateway.db（网关侧，经 gwFetchFile→ssh.fetchFile 拉取到本地缓存 remote_gateway.db 后 SQLiteDatabase 只读打开）· SELECT BindInfo · 取 SrcMac/DstMac/SrcProperty/DstProperty/BindMode 全表` |

## 六、2026-12-16（13 个提交）

<a id="commit-143"></a>

### 143. `3ed7d8c` feat: 命令下发页空调网关子设备支持多选（从中枢设备列表拉取，直连/云端均逐台下发）

**时间**：2026-12-16 10:05:11 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+241 / −64 行

#### 143.1 提交更改描述

命令下发页此前对空调网关子设备只能在「子设备 MAC」框里手填单个 MAC。本次提交为空调网关类子设备新增多选能力：进入页面时自动（或点「重新加载」手动）从已连接的 zigbee 中枢网关拉取设备列表（经中枢 8080 端口 HTTP API `fetchOverview`），优先筛出名称含「空调」的子设备、无匹配则展示全部；`AcSelectDialog` 弹窗复选多台，选中的 MAC 以 chip 展示、可单个移除。下发时若选中多于 1 台：直连通道经中枢网关 broker 逐台替换子设备 MAC 重新生成命令并 `publishRaw`；云端通道同样逐台替换后 POST 云端 MQTT 下发接口，两条路径都统计成功台数并更新状态文案；单选或不选时行为与原来单发一致。另外把 MQTT 日志页原来按 MAC/code/messageType 的三排筛选 chip（各取前 8 个）合并为一行三个下拉框（各取前 12 个），解决筛选区太占纵向空间、日志被挤出屏幕的问题。

#### 143.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 178 | 3 |
| 修改 | `ui/mqtt/MqttClientScreen.kt` | 63 | 61 |

#### 143.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `loadAcDevices` | `ui/command/CommandScreen.kt:256` |
| 新增 | `AcSelectDialog` | `ui/command/CommandScreen.kt:756` |
| 新增 | `FilterDropdown` | `ui/mqtt/MqttClientScreen.kt:378` |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:187` |
| 修改 | `send` | `ui/command/CommandScreen.kt:383` |
| 修改 | `MqttClientScreen` | `ui/mqtt/MqttClientScreen.kt:76` |

#### 143.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `CommandScreen.kt` 文件级新增 `clickable`、`height`、`lazy.items`、`Alignment` 等 import，并为 `AcSelectDialog` 补充文档注释。
- `MqttClientScreen.kt` 文件级为 `FilterDropdown` 补充文档注释并添加 `@OptIn(ExperimentalMaterial3Api::class)` 注解。

#### 143.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadAcDevices`（新增） | 从已连接的 zigbee 中枢网关拉取子设备供空调多选：未连中枢则提示并返回，否则在 IO 线程经 `GatewayApiClient(hubIp, 8080).fetchOverview()` 取设备列表，优先筛名称含「空调」的子设备（无匹配则取全部），映射为「显示名 to MAC」写入 `acDevices` 并更新提示 | 无参；读取 `GatewaySessionRegistry.sessions` 中类型为 `GwType.ZIGBEE` 的会话 IP（中枢网关地址） | 无返回（Unit）；副作用：发起 HTTP 请求，更新 `acDevices`、`acLoading`、`acHint` 状态与界面提示文案 | — |
| `AcSelectDialog`（新增） | 空调设备多选弹窗：`AlertDialog` 内用 `FlowRow` 加 `Checkbox` 列出设备（显示名 + 等宽字体 MAC），勾选实时更新本地 picked 集合，标题显示已选台数；「确定」回调交回勾选结果并关闭，「取消」仅关闭 | devices（待选设备「显示名 to MAC」对列表）、selected（初始已选 MAC 集合）、onConfirm（确定回调）、onDismiss（关闭回调） | 无返回；渲染多选弹窗，确定时回调 `onConfirm(picked)`，关闭时回调 `onDismiss` | — |
| `FilterDropdown`（新增） | MQTT 日志页的紧凑下拉筛选框：`ExposedDropdownMenuBox` 包只读文本框（未选中时显示「全部」），展开菜单列出「全部」与候选选项，点击某项即回调 `onSelect` 并收起菜单 | label（文本框标签）、options（候选值列表）、selected（当前选中值，空白表示全部）、modifier（布局修饰符，如下拉间均分宽度）、onSelect（选择回调） | 无返回；渲染下拉筛选框，选择时回调 `onSelect(所选值)` | — |
| `CommandScreen`（修改） | 命令下发页主界面：新增空调网关判定（子设备类型名含「空调网关」）及多选状态（`acDevices`/`acLoading`/`acHint`/`selectedAcMacs`/`showAcDialog`），内嵌 `loadAcDevices` 并在进入页面时自动加载；子设备参数区对空调网关改为渲染「选择空调设备/重新加载」按钮、加载提示与已选 MAC chip（点击移除），不再显示单个 MAC 输入框，并挂载 `AcSelectDialog` | 无参；读取 `GatewaySessionRegistry` 的 clientIds/models/sessions、命令清单 `COMMANDS`、通道与各表单状态 | 无返回；渲染命令下发页（通道/网关/命令下拉、参数表单、生成/下发按钮、空调多选控件与弹窗、生成的 topic/payload 展示） | — |
| `send`（修改） | 下发已生成的命令：直连通道确保中枢 broker 连接后，若空调网关且选中多于 1 台则逐台替换 `subMac` 重新 `genCommand` 并 `publishRaw`（qos 1）、统计成功台数；云端通道同样逐台替换后向平台接口 POST `{clientId, topic, message}` 并按返回是否 `ERR` 计数；否则保持原有单次 MQTT 发布/单次云端 HTTP 下发，并更新状态文案 | 无参；读取已生成的 topic/payload、`gwMac`/`channel`/`gwType`、`isAcGateway` 与 `selectedAcMacs` 等界面状态 | 无返回（Unit）；副作用：经中枢 broker MQTT `publishRaw` 或云端 HTTP API 下发命令，更新 `status` 文案 | — |
| `MqttClientScreen`（修改） | MQTT 日志页：把原来按 MAC/code/messageType 的三排 `FilterChip` 筛选（各取前 8 个）替换为一行三个 `FilterDropdown` 下拉框（各取前 12 个），选择即生效；进入页面的兜底连接、MAC/code/type 统计与消息过滤逻辑不变，为日志列表腾出纵向空间 | 无参；读取 `HubMqttConnection.wrapper` 的连接状态与消息列表、`GatewaySessionRegistry.sessions` | 无返回；渲染 MQTT 日志页（连接状态头、三个筛选下拉框、实时/历史消息列表） | — |

<a id="commit-144"></a>

### 144. `4ddfd1c` feat: 空调控制通道多选——选中多台空调一次性批量下发（电源/模式/风速/温度均生效）

**时间**：2026-12-16 10:07:25 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+33 / −17 行

#### 144.1 提交更改描述

网关详情页的 16 路空调网关控制弹窗此前一次只能选中一个通道（一台空调）下发。本次提交把通道改为多选集合 `selectedChannels`（默认含通道 1）：加载通道信息时会剔除已失效的选中项（全被剔除则回退到第一个可用通道）；电源/模式/风速/温度各控制按钮改为调用新的 `send(prefix, v, label)`，一次把同一控制值按 `前缀_通道号` 组装成多条属性，经 `vm.controlSet` 批量下发给所有选中空调，成功后同步更新本地属性缓存并在状态栏显示「已下发到 N 台空调（通道 …）」。通道选择区标题提示可多选，点击通道 chip 即切换选中/取消（至少保留一个）。电源/模式/风速/温度控制均生效，对使用者的可见效果是多台空调可一次性一起动作。

#### 144.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 33 | 17 |

#### 144.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1208` |
| 修改 | `load` | `ui/gateway/GatewayDetailScreen.kt:1223` |
| 修改 | `send` | `ui/gateway/GatewayDetailScreen.kt:1266` |

#### 144.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 144.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AcGatewayControlDialog`（修改） | 16 路空调网关控制弹窗：把单选通道 `channel` 改为多选集合 `selectedChannels`（默认通道 1），通道 chip 点击即加入/移除（至少保留一个），加载后剔除失效选中项；控制按钮改传属性前缀给 `send`，弹窗标题显示全部选中通道号，当前值展示取第一个选中通道 | device（网关设备信息，含 deviceName）、vm（`GatewayDetailViewModel`，提供 controlGet/controlSet/acChannelMap）、onDismiss（关闭回调） | 无返回；渲染空调控制弹窗（标题、通道多选区、电源/模式/风速/温度控件、状态文案），点击控件经 `send` 批量下发 | — |
| `load`（修改） | 打开弹窗时加载空调当前属性并确定可用通道：先经 `vm.controlGet` 读属性，把有非空属性值（或存在 channel_map）的通道视为有空调；再把 `selectedChannels` 收敛到可用通道内（全失效则回退第一个可用通道）；属性全空时兜底经 `vm.acChannelMap` 从通道图日志解析有空调的通道并同样收敛 | 无参；读取 device.deviceName（目标空调网关），经 vm 的网关 HTTP API 与网关日志获取数据 | 无返回（Unit）；副作用：更新 `values`（属性表）、`activeChannels`、`selectedChannels`、`busy` 与 `status`（读取失败时提示） | — |
| `send`（修改） | 批量下发一条空调控制：把参数 key 改为属性前缀 prefix，对每个选中通道生成 `前缀_两位通道号` 到控制值的映射，一次经 `vm.controlSet` 下发；成功则把新值并入本地属性缓存并提示「已下发到 N 台空调（通道 …）」，失败显示错误 | prefix（属性名前缀，如 power/mode/fan_level/target_temperature）、v（控制值）、label（控件中文标签，用于状态提示） | 无返回（Unit）；副作用：经 `vm.controlSet` 向网关下发属性集，更新 `busy`、`status` 与本地属性缓存 `values` | — |

<a id="commit-145"></a>

### 145. `b9182f0` feat: 空调控制加「多选」模式按钮——默认单选，开启多选后可勾选多台批量下发

**时间**：2026-12-16 10:13:31 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+34 / −11 行

#### 145.1 提交更改描述

上一提交让空调控制弹窗的通道变成固定多选（任何点击都可叠加选中多台）。本次提交按交互反馈加回明确的模式开关：弹窗新增「多选」FilterChip 按钮，默认单选模式——点通道 chip 直接切换为仅选中该通道；开启多选模式后才可勾选多台、批量下发，退出多选时自动收敛为第一个选中通道。通道区标题按模式显示不同提示（单选显示台数、多选显示已选台数），下发成功文案也区分：「已下发到 N 台空调（通道 …）」与单选的「已下发（通道 …）」。对使用者的可见效果是默认行为回到逐台点控，需要同时控制多台时再手动开启多选。

#### 145.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 34 | 11 |

#### 145.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AcGatewayControlDialog` | `ui/gateway/GatewayDetailScreen.kt:1208` |
| 修改 | `send` | `ui/gateway/GatewayDetailScreen.kt:1267` |

#### 145.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 145.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AcGatewayControlDialog`（修改） | 16 路空调网关控制弹窗：新增 `multiMode` 开关（默认 false）并在通道区渲染「多选」FilterChip；点通道 chip 时单选模式直接 `setOf(n)`、多选模式才增删集合（至少保留一个），退出多选收敛为第一个选中通道；标题文案按模式显示「多选模式：已选 N 台」 | device（网关设备信息，含 deviceName）、vm（`GatewayDetailViewModel`，提供 controlGet/controlSet/acChannelMap）、onDismiss（关闭回调） | 无返回；渲染空调控制弹窗（标题、模式切换 chip、通道选择区、电源/模式/风速/温度控件、状态文案），控制经 `send` 下发 | — |
| `send`（修改） | 批量下发一条空调控制：按选中通道生成 `前缀_两位通道号` 到控制值的映射，一次经 `vm.controlSet` 下发；成功文案按模式区分——多选提示「已下发到 N 台空调（通道 …）」、单选提示「已下发（通道 …）」，失败显示错误并回写状态 | prefix（属性名前缀，如 power/mode/fan_level/target_temperature）、v（控制值）、label（控件中文标签，用于状态提示） | 无返回（Unit）；副作用：经 `vm.controlSet` 向网关下发属性集，更新 `busy`、`status` 与本地属性缓存 `values` | — |

<a id="commit-146"></a>

### 146. `4f1ab28` feat: zigbee 设备卡片新增「点名」按钮（POST /api/v1/device/identify，设备闪烁定位）

**时间**：2026-12-16 11:29:07 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：3 个文件，+34 / −0 行

#### 146.1 提交更改描述

网关详情页的 zigbee 子设备卡片此前只有「控制/升级/删除」操作，现场想确认某个设备对应哪张卡片时缺少手段。本次提交给在线子设备卡片新增「点名」按钮：点击后经 ViewModel 调用网关 API 的 `POST /api/v1/device/identify`（带 deviceId），设备收到点名指令后会闪烁/鸣响，从而可现场定位；请求期间按钮显示「点名中」并禁用，完成后恢复。链路分三层：`GatewayApiClient.identify` 负责 HTTP 调用（未登录时先自动 login），`GatewayDetailViewModel.identifyDevice` 在 IO 线程调用并把结果（null=成功）经回调交回 UI，`DeviceListTab` 把回调接到每张 `ZigbeeDeviceCard` 上。

#### 146.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 7 | 0 |
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 17 | 0 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 10 | 0 |

#### 146.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `identify` | `net/gateway/GatewayApiClient.kt:135` |
| 新增 | `identifyDevice` | `ui/gateway/GatewayDetailViewModel.kt:626` |
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:653` |
| 修改 | `ZigbeeDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:806` |

#### 146.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayApiClient` 类内为 `identify` 补充文档注释（点名：设备闪烁/鸣响以便现场定位）。
- `GatewayDetailViewModel` 类内为 `identifyDevice` 补充文档注释（POST /api/v1/device/identify）。

#### 146.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `identify`（新增） | 调网关 HTTP API 点名设备使设备闪烁/鸣响以便现场定位：无 token 时先自动 `login()`，然后 POST `/device/identify`（即 `/api/v1/device/identify`）携带 `{"deviceId":…}`，按返回判定成败 | deviceId（要点名的子设备标识，即 deviceName/MAC） | 返回 `String?`：成功为 null，失败为「点名失败」；副作用：向网关发起 HTTP POST 请求，必要时先执行登录 | — |
| `identifyDevice`（新增） | ViewModel 层的点名入口：在 IO 线程调用 `api.identify(deviceName)` 并捕获异常（异常信息作为错误文案），完成后把结果经回调交回界面刷新按钮状态 | deviceName（要点名的子设备标识）、onResult（结果回调，参数 null=成功、否则错误信息） | 无返回（Unit）；副作用：在 IO 线程发起网关 HTTP 请求，完成后回调 `onResult(err)` | — |
| `DeviceListTab`（修改） | 网关详情页子设备列表：给每张 `ZigbeeDeviceCard` 接入 `onIdentify` 回调，指向 `vm.identifyDevice(mac, cb)`，使卡片上的「点名」按钮能触发网关点名请求 | vm（`GatewayDetailViewModel`，提供 overview/deviceMeta/identifyDevice 等数据与方法） | 无返回；渲染子设备列表（在线/离线统计、设备卡片、删除确认弹窗、OTA 弹窗、设备日志卡片），点名结果经回调更新卡片按钮状态 | — |
| `ZigbeeDeviceCard`（修改） | 子设备卡片新增「点名」按钮：新增 `onIdentify` 参数（默认空实现），仅在线设备显示；点击时置 `idying` 为 true 并回调 `onIdentify(d.deviceName)`，请求期间按钮文案变「点名中」且禁用，回调返回后恢复 | d（子设备信息：productName/displayName/deviceName/online 等）、meta（设备库元信息：厂商/版本/模组/添加时间）、onControl/onUpgrade/onDelete 回调、onIdentify（点名回调，入参 MAC 与结果回调） | 无返回；渲染子设备卡片（品类徽标、在线徽标、名称/MAC、元信息行、控制/点名/升级/删除按钮），点名期间更新按钮「点名中」状态 | — |

<a id="commit-147"></a>

### 147. `b6044df` fix: 点名改为 toggle 切换设备开关状态（读 power 取反下发），设备真实动作可定位

**时间**：2026-12-16 11:31:39 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+19 / −3 行

#### 147.1 提交更改描述

上一提交的点名走 `POST /api/v1/device/identify`，实测部分设备对 identify 指令无可见反应，现场难以定位。本次提交把点名改为 toggle 切换设备开关状态：`identifyDevice` 不再调 identify 接口，而是先用 `controlGet` 读设备属性，找第一个名称含「power」且值为 0/1 的开关属性（power/k1_power/k2_power…），把其值取反（1→0、0→1）后经 `controlSet` 下发，设备真实开关动作肉眼可见即可完成定位；找不到开关属性时报「该设备无开关属性，无法 toggle」。卡片侧则新增 `toggleErr` 状态，点名回调返回错误时记录（本版本按钮文案仍只按进行中状态变化）。

#### 147.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 6 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 13 | 2 |

#### 147.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `ZigbeeDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:806` |
| 修改 | `identifyDevice` | `ui/gateway/GatewayDetailViewModel.kt:629` |

#### 147.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailViewModel` 类内的 `identifyDevice` 文档注释由「identify 接口」改为 toggle 语义说明（读开关属性取反下发，返回 null=成功）。

#### 147.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `ZigbeeDeviceCard`（修改） | 子设备卡片：新增 `toggleErr` 状态，点名回调返回错误（非 null）时把错误信息记入 `toggleErr` 供界面提示，其余点名按钮逻辑（点名中禁用、文案切换）不变 | d（子设备信息：productName/displayName/deviceName/productKey/online 等）、meta（设备库元信息）、onControl/onUpgrade/onDelete 回调、onIdentify（点名回调，入参 MAC 与结果回调） | 无返回；渲染子设备卡片（品类/在线徽标、名称/MAC、元信息行、控制/点名/升级/删除按钮），点名结束与出错时更新按钮状态 | — |
| `identifyDevice`（修改） | 点名改为 toggle 开关状态：在 IO 线程经 `controlGet` 读设备属性，取第一个名称含 power 且值为 0/1 的开关属性（power/k1_power/k2_power…），值取反（1→0、0→1）后经 `controlSet` 下发使设备动作以便定位；无开关属性则返回错误文案 | deviceName（要点名/toggle 的子设备标识）、onResult（结果回调，参数 null=成功、否则错误信息） | 无返回（Unit）；副作用：向网关先后发起读属性与写属性的 HTTP 请求，完成后回调 `onResult(err)` | — |

<a id="commit-148"></a>

### 148. `222ed28` fix: 点名先拉物模型预热 + 兼容布尔开关值（true/false），修复需先手动控制一次才生效的问题

**时间**：2026-12-16 11:35:11 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+24 / −9 行

#### 148.1 提交更改描述

上一提交把点名改成 toggle 开关状态后，实测发现首次点名常常不生效，需要先在控制页手动控制一次才有效——原因是网关侧需要先拉取过一次物模型，属性下发才会被接受；另外部分设备的开关属性值是布尔 true/false 而非 0/1，旧逻辑会因匹配不到开关属性而报错。本次修复：`identifyDevice` 增加 `productKey` 参数，下发前先调 `api.getDeviceTsl(productKey)` 预热物模型（结果与异常均忽略）；开关属性匹配兼容 "0"/"1"/"true"/"false"，以 {"1","true"} 视为开、取反下发 "0"/"1"；仍找不到开关属性时直接盲发 power 的取反猜测值（多数开关属性名为 power），并按注释再做一次下发校验。UI 链路上 `DeviceListTab` 与 `ZigbeeDeviceCard` 的 `onIdentify` 回调同步增加 productKey 实参，卡片点击时把 `d.productKey` 传入。

#### 148.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 3 | 3 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 21 | 6 |

#### 148.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:653` |
| 修改 | `ZigbeeDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:806` |
| 修改 | `identifyDevice` | `ui/gateway/GatewayDetailViewModel.kt:631` |

#### 148.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- `GatewayDetailViewModel` 类内 `identifyDevice` 的文档注释补充两点：先拉一次物模型预热（实测不预热时 attribute/set 首次会失败）、值兼容 "0"/"1"/"true"/"false"。

#### 148.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceListTab`（修改） | 网关详情页子设备列表：`onIdentify` 回调签名扩展为同时传设备 MAC 与 productKey（指向三参的 `vm.identifyDevice(mac, pk, cb)`），其余列表渲染与操作逻辑不变 | vm（`GatewayDetailViewModel`，提供 overview/deviceMeta/identifyDevice 等数据与方法） | 无返回；渲染子设备列表（在线/离线统计、设备卡片、删除确认弹窗、OTA 弹窗、设备日志卡片），点名经回调触发 ViewModel 的 toggle 下发 | — |
| `ZigbeeDeviceCard`（修改） | 子设备卡片：`onIdentify` 参数签名由 (String, 回调) 扩展为 (MAC, productKey, 回调)，点击点名时传入 `d.productKey`，供 ViewModel 预热物模型；按钮「点名中」禁用与错误记录逻辑不变 | d（子设备信息：productName/displayName/deviceName/productKey/online 等）、meta（设备库元信息）、onControl/onUpgrade/onDelete 回调、onIdentify（点名回调） | 无返回；渲染子设备卡片（品类/在线徽标、名称/MAC、元信息行、控制/点名/升级/删除按钮），点名期间更新按钮状态 | — |
| `identifyDevice`（修改） | 修复点名需先手动控制一次才生效的问题：先用 `api.getDeviceTsl(productKey)` 预热物模型（忽略结果），再 `controlGet` 读属性并找 power 类开关属性（值兼容 "0"/"1"/"true"/"false"，{"1","true"} 为开）取反下发；无匹配时盲发 power 猜测值并再校验一次 | deviceName（要点名的子设备标识）、productKey（设备所属产品的 productKey，用于拉物模型预热）、onResult（结果回调，null=成功、否则错误信息） | 无返回（Unit）；副作用：向网关先后发起物模型查询、读属性与写属性请求，完成后回调 `onResult(err)` | — |

<a id="commit-149"></a>

### 149. `a1c1a1e` feat: 传感器类设备（水浸/门窗/烟雾/红外等）不显示点名按钮

**时间**：2026-12-16 11:38:04 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+21 / −19 行

#### 149.1 提交更改描述

点名功能改为 toggle 开关状态后，对水浸、门窗磁、烟雾、红外等传感器类设备并不适用——它们没有可取反的开关属性，点按钮只会得到「该设备无开关属性，无法 toggle」的错误。本次提交按设备名称过滤：`DeviceListTab` 在渲染每张卡片时，用关键词清单（传感器/磁/烟/水浸/探测/门磁）匹配 `productName + displayName`，命中任一关键词即判定为传感器类设备，`canIdentify` 置 false；`ZigbeeDeviceCard` 新增 `canIdentify` 参数（默认 true），为 false 时不渲染「点名」按钮（同时移除了上一提交引入、未被界面消费的 `toggleErr` 状态）。控制/升级/删除按钮不受影响，使用者不会再对传感器设备看到无意义的点名入口。

#### 149.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 21 | 19 |

#### 149.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:653` |
| 修改 | `ZigbeeDeviceCard` | `ui/gateway/GatewayDetailScreen.kt:810` |

#### 149.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 149.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceListTab`（修改） | 网关详情页子设备列表：渲染每张卡片前按名称判定设备类型——`productName + displayName` 含「传感器/磁/烟/水浸/探测/门磁」任一关键词即视为传感器类，`canIdentify=false` 传给卡片以隐藏点名按钮，其余列表逻辑不变 | vm（`GatewayDetailViewModel`，提供 overview/deviceMeta/identifyDevice 等数据与方法） | 无返回；渲染子设备列表（在线/离线统计、设备卡片、删除确认弹窗、OTA 弹窗、设备日志卡片），传感器类卡片不再提供点名入口 | — |
| `ZigbeeDeviceCard`（修改） | 子设备卡片：新增 `canIdentify` 参数（默认 true），仅当其为 true 且设备在线时才渲染「点名」按钮（含「点名中」禁用态）；顺带移除上一提交引入但未在界面展示的 `toggleErr` 状态，回调仅恢复按钮可用 | d（子设备信息：productName/displayName/deviceName/productKey/online 等）、meta（设备库元信息）、onControl/onUpgrade/onDelete/onIdentify 回调、canIdentify（是否显示点名按钮，传感器类为 false） | 无返回；渲染子设备卡片（品类/在线徽标、名称/MAC、元信息行、控制/点名/升级/删除按钮），点名期间更新按钮状态 | — |

<a id="commit-150"></a>

### 150. `76f54b4` feat: 命令下发·场景删除——直连通道选中枢后场景 ID 改为下拉从网关获取，显示场景名称

**时间**：2026-12-16 14:20:09 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+56 / −2 行

#### 150.1 提交更改描述

命令下发页的「场景删除」命令此前需要手工输入场景 ID，使用者无法得知网关上已有哪些场景、ID 是什么。本次提交在直连（local）通道选中中枢网关后，把场景 ID 输入框改为从网关拉取的下拉选择：新增 `loadGatewayScenes` 函数，通过 `GatewayApiClient(hubIp, 8080).fetchScenes()` 从已连接的 zigbee 中枢网关（`GwType.ZIGBEE` 会话）获取场景列表；`CommandScreen` 为此新增场景列表 `gwScenes`、场景名 `gwSceneName`、加载中 `gwSceneLoading`、提示 `gwSceneHint` 四个状态，并在选中 `scene.remove` 命令且通道为 local 且列表为空时用 `LaunchedEffect` 自动加载。参数区对 `scene.remove` 渲染 `SelectField` 下拉（选项显示「场景名（…ID 后 6 位）」，选中后回填 `removeId` 与 `gwSceneName`）和「加载场景」按钮及提示文案；其他命令仍沿用原来的手动输入框（标签改为「双控 ID identify」）。使用者的可见效果是删除场景时直接按名称选场景，不必再查 ID。

#### 150.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 56 | 2 |

#### 150.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `loadGatewayScenes` | `ui/command/CommandScreen.kt:236` |
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:187` |

#### 150.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 150.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `loadGatewayScenes`（新增） | 为场景删除命令拉取中枢网关场景列表：从会话注册表找 `GwType.ZIGBEE` 类型的已连接网关 IP（找不到则提示先在扫描页连接），在 IO 线程用 `GatewayApiClient.fetchScenes` 拉取场景，成功后填充 `gwScenes` 并提示总数，失败则显示错误，全程维护加载中标志 | 无参；读取 `GatewaySessionRegistry.sessions` 中 `type == GwType.ZIGBEE` 会话的 `ip`，使用 `CommandScreen` 的协程作用域 `scope` | 无返回；副作用：向中枢网关 `hubIp:8080` 发 HTTP 请求 `fetchScenes`，更新状态 `gwScenes`、`gwSceneLoading`、`gwSceneHint`（「共 N 个场景」「加载失败」等） | — |
| `CommandScreen`（修改） | 命令下发页主 Composable；本次为 `scene.remove` 命令在直连通道下把场景 ID 手动输入改为下拉选择：新增 `gwScenes`/`gwSceneName`/`gwSceneLoading`/`gwSceneHint` 状态与 `loadGatewayScenes` 局部函数，`LaunchedEffect` 在选中场景删除且 local 通道且列表为空时自动加载，参数区渲染场景下拉（显示「名称（…ID 后 6 位）」）、「加载场景」按钮和提示行，其余命令仍渲染手动输入框 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`/`sessions`、`COMMANDS` 命令清单及 `rememberSaveable` 表单状态（`removeId`、`gwSceneName` 等） | 无返回；渲染命令下发页（命令/网关类型/设备/通道下拉、参数区、执行结果等），下拉选中时把 `sc.sceneId`/`sc.name` 写入 `removeId`/`gwSceneName`，点击「加载场景」触发 `loadGatewayScenes` 发起 HTTP 拉取 | — |

<a id="commit-151"></a>

### 151. `f8131c1` feat: 命令下发所有命令统一携带 deviceId/model/parentDeviceId 身份字段（分支清空后自动补齐）

**时间**：2026-12-16 14:27:40 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+5 / −0 行

#### 151.1 提交更改描述

命令下发页生成的 MQTT 报文中，`scene.add`、`scene.remove`、`double.remove`、`pairing` 等命令分支会先 `data.clear()` 清空初始 map，导致这些报文的 data 里缺少 `deviceId`/`model`/`parentDeviceId` 设备身份字段。本次提交在 `genCommand` 的 `when` 分支结束后统一补齐：只要 data 中没有 `deviceId` 就写入网关 MAC、没有 `model` 就写入所选网关类型的 model（如 `zhiju.gateway.rg002`）、没有 `parentDeviceId` 就写入空串；已有这些字段的分支（如查询子设备保留网关自身身份）不受影响。使用者的可见效果是所有命令的 JSON 报文都统一携带完整的设备身份三元组，无需逐分支手工维护。本次仅改 `CommandScreen` 内嵌的 `genCommand` 局部函数（变更落在 `CommandScreen` 行范围内，故两处均登记为修改）。

#### 151.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/command/CommandScreen.kt` | 5 | 0 |

#### 151.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `CommandScreen` | `ui/command/CommandScreen.kt:187` |
| 修改 | `genCommand` | `ui/command/CommandScreen.kt:318` |

#### 151.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 151.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `CommandScreen`（修改） | 命令下发页主 Composable，本次变更在其内嵌 `genCommand` 局部函数末尾：when 分支结束后按缺失统一补齐 `deviceId`（网关 MAC）/`model`（网关 model）/`parentDeviceId`（空串）三个身份字段，使经 `data.clear()` 的场景增删、双控删除、配网等命令报文也携带完整身份 | 无参；读取 `GatewaySessionRegistry` 的 `clientIds`/`models`/`sessions`、`COMMANDS` 命令清单及 `rememberSaveable` 表单状态 | 无返回；渲染命令下发页并组装下发报文，`genCommand` 生成的 payload data 中统一补入三个身份字段 | — |
| `genCommand`（修改） | 按所选命令构造下发报文的局部函数：校验网关类型与 MAC，按命令分支填充 data（改名、OTA、场景增删、双控删除、配网、查子设备等，部分分支 `data.clear()` 后重建），分支结束后新增统一补齐缺失的 `deviceId`/`model`/`parentDeviceId` 身份字段，再组装 JSON 报文生成 topic 与 payload | 无参；读取下拉所选 `cmd`/`gwType`/`devType`、`gwMac`/`subMac`/`subModelCustom`、场景/OTA/配网等表单状态 | 无返回；副作用：生成 `topic`（`vendor/model_网关MAC/command/down`）与 `payload`（含 controlType/data/sequence 等的 JSON），更新 `status` 提示生成结果或校验失败原因 | — |

<a id="commit-152"></a>

### 152. `2c14991` feat: 网关详情页头部优化——左侧类型标签，右侧连接状态+IP 两行，状态栏只留 model/OTA/端口

**时间**：2026-12-16 14:33:37 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+21 / −10 行

#### 152.1 提交更改描述

网关详情页此前头部一行左侧是网关类型标签、右侧只有一个 IP 文本，连接状态则混在下方状态栏字符串开头（如「已连接 192.168.x.x」再拼上 model/OTA/端口）。本次提交优化头部布局：右侧改为上下两行——上行是连接状态文案（已连接显示主题色、连接中显示第三色、其余灰色），下行是等宽字体小号 IP；连接状态文案本身去掉 IP 后缀（「已连接 $ip」改为「已连接」）；状态栏字符串 `header` 不再拼接状态文本，只保留 model/OTA 版本与 HTTP/MQTT 端口（与标题「状态栏只留 model/OTA/端口」一致），同时 `StatusBar(text = header)` 这一行被整体移除，状态栏不再单独占一行显示（`header` 变量仍被拼接但本提交后暂未渲染）。使用者的可见效果是详情页头部更紧凑，连接状态与 IP 在右上角分两行展示、状态带颜色区分。

#### 152.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 21 | 10 |

#### 152.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:59` |

#### 152.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 152.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewayDetailScreen`（修改） | 网关详情页主 Composable，按网关类型装配 Tab 并切换终端/设备列表/IPK/日志/网关信息/数据库/场景等子页；本次把头部右侧改为两行（连接状态按连接态着色 + 等宽字体 IP），连接文案不再拼 IP，`header` 只拼 model/OTA/端口并移除 `StatusBar` 状态栏行 | 参数 `ip`（当前网关 IP）、`type`（`GwType` 网关类型，用于构造 ViewModel 与 Tab 清单）；读取 `GatewayDetailViewModel` 的 `terminalState`/`gwInfo`/`overview`/`openwrtDetected` | 无返回；渲染网关详情页头部（左网关类型标签、右状态+IP 两行）、Tab 行与所选 Tab 内容，GENERIC 类型进入时经 `LaunchedEffect` 触发 `vm.detectOpenwrt()` 探测 OpenWrt | — |

<a id="commit-153"></a>

### 153. `d8520a7` feat: 网关详情页头部移入顶栏（与三条杠同行）：左侧类型，右侧状态/IP/MAC

**时间**：2026-12-16 14:35:33 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+63 / −1 行

#### 153.1 提交更改描述

此前网关详情页的类型/连接状态头部渲染在详情页内部（`GatewayDetailScreen` 的内容区第一行），顶栏标题区则一直留空。本次提交把详情头部上移到应用顶栏、与左侧三条杠（菜单按钮）同一行：`AppScaffold` 的 `TopAppBar` 标题区在当前路由为 `gateway_detail?ip={ip}&type={type}` 时，从返回栈参数取网关 IP，在 `GatewaySessionRegistry` 的 `sessions` 中找到对应会话并订阅其 SSH/Telnet 连接状态，左侧显示网关类型标签（zigbee中枢网关/plc中枢网关/设备），右侧两行显示「连接状态 · IP」（已连接为主题色、连接中为第三色、未连接为灰色，等宽字体）和「MAC xx:xx:…」——MAC 取 `clientIds[ip]`（回退 `macs[ip]`），不含冒号时按两位一组加冒号并转大写，取不到则不显示。详情页自身头部本提交暂未删除（下一提交处理），使用者可见效果是打开网关详情后顶栏直接显示类型与连接信息。

#### 153.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/navigation/AppNavHost.kt` | 63 | 1 |

#### 153.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:75` |

#### 153.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 153.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AppScaffold`（修改） | 应用主脚手架 Composable（抽屉+顶栏+导航内容）；本次在其 `TopAppBar` 标题区针对网关详情路由新增头部渲染：按返回栈参数 IP 匹配会话并订阅 SSH/Telnet 状态，左侧显示网关类型标签，右侧两行显示「已连接/连接中/未连接 · IP」（按状态着色）与 MAC（clientId 优先、两位一组冒号分隔大写），与三条杠同行 | 无参；读取 `navController` 当前路由与返回栈参数 `ip`、`GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` 及匹配会话的 `ssh.state`/`telnet.state` 流 | 无返回；渲染抽屉（`GatewayDrawer`，打开网关时调 `GatewaySessionRegistry.setCurrent` 并导航到网关 Tab）、顶栏（详情路由下标题区为类型+状态/IP/MAC）及各目的地内容 | — |

<a id="commit-154"></a>

### 154. `75eefc7` fix: 详情头部真正移入顶栏——覆盖「已连接网关」Tab 入口，删除详情页残留头部行

**时间**：2026-12-16 14:36:51 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+7 / −34 行

#### 154.1 提交更改描述

这是对上一提交（153，详情头部移入顶栏）的修补。上一提交只在顶栏标题区对 `gateway_detail` 路由渲染头部，但从侧边抽屉打开网关时实际是跳到底部「已连接网关」Tab（`gateways` 路由，其内部直接渲染详情页），该入口下头部不会显示；且详情页内部上一版头部行还在，造成重复。本次提交：`AppScaffold` 的顶栏头部命中条件扩展为「`gateway_detail` 路由或 `gateways` 路由」两个入口都覆盖，网关 IP 在路由参数缺失或为空时回退读取 `GatewaySessionRegistry.currentIp`（注册表当前网关）；`GatewayDetailScreen` 删除页内残留的头部 Row（左侧类型标签、右侧连接状态/IP 两行），页面从 Tab 行直接开始，类型/状态/IP/MAC 信息只在顶栏展示一次。使用者的可见效果是从抽屉打开网关后顶栏也正确显示类型与连接信息，详情页不再有重复头部。

#### 154.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 0 | 32 |
| 修改 | `ui/navigation/AppNavHost.kt` | 7 | 2 |

#### 154.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `GatewayDetailScreen` | `ui/gateway/GatewayDetailScreen.kt:59` |
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:75` |

#### 154.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 154.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `GatewayDetailScreen`（修改） | 网关详情页主 Composable，按网关类型装配 Tab 并切换终端/设备列表/IPK/日志/网关信息/数据库/场景等子页；本次删除页内顶部的「类型标签+连接状态/IP 两行」头部 Row（信息已上移应用顶栏），页面直接从 Tab 行开始，避免与顶栏重复 | 参数 `ip`（当前网关 IP）、`type`（`GwType` 网关类型）；读取 `GatewayDetailViewModel` 的 `terminalState`/`gwInfo`/`overview`/`openwrtDetected` | 无返回；渲染详情页 Tab 行与所选 Tab 内容，GENERIC 类型进入时经 `LaunchedEffect` 触发 `vm.detectOpenwrt()` 探测 OpenWrt | — |
| `AppScaffold`（修改） | 应用主脚手架 Composable；本次修补顶栏详情头部的显示条件：除 `gateway_detail` 路由外同时覆盖「已连接网关」Tab（`gateways` 路由，抽屉打开网关实际落在该 Tab），网关 IP 在返回栈参数缺失或为空时回退取 `GatewaySessionRegistry.currentIp`，其余头部内容（左类型标签、右状态/IP/MAC 两行）不变 | 无参；读取当前路由与返回栈参数 `ip`、`GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs`/`currentIp` 及匹配会话的 `ssh.state`/`telnet.state` 流 | 无返回；渲染抽屉、顶栏（两个详情入口下显示类型+连接状态/IP/MAC）及各目的地内容 | — |

<a id="commit-155"></a>

### 155. `b92e145` fix: 详情顶栏 MAC 显示为 clientId 形式（无冒号大写），去掉 MAC 前缀

**时间**：2026-12-16 14:38:20 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+4 / −5 行

#### 155.1 提交更改描述

这是对详情顶栏（153/154 两个提交引入）显示格式的修补。此前顶栏右侧第二行把网关标识格式化成冒号分隔的 MAC 形式（`chunked(2)` 加冒号转大写），并带「MAC 」文字前缀显示为「MAC XX:XX:…」。本次提交改为直接按 clientId 形式显示：取 `clientIds[ip]`（回退 `macs[ip]`）后去掉所有冒号并转大写，例如 `4C5A001DEF70`，显示时不再加「MAC 」前缀；取不到标识时仍不显示该行。其余内容（左侧类型标签、右侧第一行「连接状态 · IP」、覆盖 `gateway_detail` 与 `gateways` 两个入口、IP 参数回退注册表当前网关）均不变。使用者的可见效果是顶栏标识与 MQTT clientId 一致、更紧凑。

#### 155.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/navigation/AppNavHost.kt` | 4 | 5 |

#### 155.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `AppScaffold` | `ui/navigation/AppNavHost.kt:75` |

#### 155.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

无。

#### 155.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `AppScaffold`（修改） | 应用主脚手架 Composable，顶栏详情头部本次调整第二行网关标识的格式：从 `clientIds`（回退 `macs`）取值后去冒号转大写，以 clientId 形式（如 `4C5A001DEF70`）直接显示、去掉「MAC 」前缀，为空仍不显示该行；左侧类型标签、状态·IP 行及两个入口覆盖逻辑不变 | 无参；读取当前路由与返回栈参数 `ip`（缺失时回退 `GatewaySessionRegistry.currentIp`）、`GatewaySessionRegistry` 的 `sessions`/`clientIds`/`macs` 及匹配会话的 `ssh.state`/`telnet.state` 流 | 无返回；渲染抽屉、顶栏（详情入口下标题区为类型+状态/IP/clientId）及各目的地内容 | — |

## 七、2026-12-18（16 个提交）

<a id="commit-156"></a>

### 156. `e8881d2` chore: 发布 v0.2.1——版本升至 0.2.1（versionCode 3），release 包改用独立签名（密钥在仓库外），debug 包移至 debug 分支

**时间**：2026-12-18 11:58:26 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+43 / −3 行

#### 156.1 提交更改描述

提交标题：chore: 发布 v0.2.1——版本升至 0.2.1（versionCode 3），release 包改用独立签名（密钥在仓库外），debug 包移至 debug 分支。提交正文：修复：App 启动时系统不允许拉起前台服务（如锁屏状态下被拉起）会导致崩溃， 现改为失败只记日志；TFTP/HTTP 在此之前已在进程内启动，不受影响。
本次提交变更 4 个文件（+43 / −3 行）：修改函数 1 个（`startBuiltInServers`）；另有类型 / 属性变更 1 处、非函数行改动 0 处、非 Kotlin 文件 3 个。

#### 156.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `README.md` | 11 | 0 |
| 修改 | `app/build.gradle.kts` | 23 | 2 |
| 修改 | `DebugAssistApp.kt` | 9 | 1 |
| 删除 | `docs/调试助手_v0.2.0.apk` | 二进制 | 二进制 |

#### 156.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `startBuiltInServers` | `DebugAssistApp.kt:28` |

#### 156.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增属性：`TAG`（`DebugAssistApp.kt`）
- 非 Kotlin 文件：修改 `README.md`（+11/−0）、修改 `app/build.gradle.kts`（+23/−2）、删除 `docs/调试助手_v0.2.0.apk`（+0/−0）

#### 156.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `startBuiltInServers`（修改） | 内置文件服务：TFTP + HTTP 随 App 自动启动（原「文件服务」页已移除）。 | 无参 | 无返回值（`Unit`） | — |

<a id="commit-157"></a>

### 157. `65ee353` fix: HTTP 文件服务的根目录判断改为按路径段比较——此前同级目录（root 与 root2）会被误判为根目录之内，可被越权读取

**时间**：2026-12-18 14:28:07 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+143 / −3 行

#### 157.1 提交更改描述

提交标题：fix: HTTP 文件服务的根目录判断改为按路径段比较——此前同级目录（root 与 root2）会被误判为根目录之内，可被越权读取。提交正文：同时引入 JVM 单元测试基础设施（junit + org.json 真实实现），并为文件服务补上回环测试：下载、目录列表、越权访问。
本次提交变更 4 个文件（+143 / −3 行）：新增函数 11 个（`setUp`、`tearDown`、`get`、`rawStatusLine`、`serves a file with a fixed content length`、`serves nested files with a guessed mime type`、`directory listing puts folders first then files case-insensitively`、`missing path is 404`等 11 个），修改函数 1 个（`resolveSafely`）；另有类型 / 属性变更 6 处、非函数行改动 3 处、非 Kotlin 文件 2 个。

#### 157.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 4 | 0 |
| 修改 | `net/http/FileServerHttpd.kt` | 4 | 3 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt` | 131 | 0 |
| 修改 | `gradle/libs.versions.toml` | 4 | 0 |

#### 157.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `setUp` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:28` |
| 新增 | `tearDown` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:36` |
| 新增 | `get` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:43` |
| 新增 | `rawStatusLine` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:54` |
| 新增 | `serves a file with a fixed content length` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:64` |
| 新增 | `serves nested files with a guessed mime type` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:74` |
| 新增 | `directory listing puts folders first then files case-insensitively` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:84` |
| 新增 | `missing path is 404` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:103` |
| 新增 | `a sibling directory sharing the root prefix is forbidden` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:108` |
| 新增 | `parent directory is forbidden` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:116` |
| 新增 | `percent-encoded dot segments never escape the root` | `app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt:123` |
| 修改 | `resolveSafely` | `net/http/FileServerHttpd.kt:50` |

#### 157.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增类型：`FileServerHttpdTest`（`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`）、`Response`（`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`）
- 新增属性：`tmp`（`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`）、`root`（`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`）、`server`（`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`）、`port`（`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`）
- 非函数行改动：`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`（文件级（import/顶层声明等），18 行）；`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`（类 `FileServerHttpdTest`（非函数行），18 行）；`app/src/test/java/com/atlantz/debugassist/net/http/FileServerHttpdTest.kt`（类 `Response`（非函数行），1 行）
- 非 Kotlin 文件：修改 `app/build.gradle.kts`（+4/−0）、修改 `gradle/libs.versions.toml`（+4/−0）

#### 157.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `setUp`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `tearDown`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `get`（新增） | （源码无 KDoc 说明） | `path`: `String` | 返回 `Response` | — |
| `rawStatusLine`（新增） | 原样发出请求行：URL 连接会规范化路径里的 `..` 段，测不到越权访问。 | `path`: `String` | 返回 `String` | — |
| `serves a file with a fixed content length`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `serves nested files with a guessed mime type`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `directory listing puts folders first then files case-insensitively`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `missing path is 404`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `a sibling directory sharing the root prefix is forbidden`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `parent directory is forbidden`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `percent-encoded dot segments never escape the root`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `resolveSafely`（修改） | Resolve uri within rootDir; null if it escapes the root. | `uri`: `String` | 返回 `File?` | — |

<a id="commit-158"></a>

### 158. `f427d10` test: 新增 JVM 单元测试 43 例——TFTP 回环收发（RRQ/WRQ/多块/blksize 协商/非法请求）、网关心跳解析、局域网扫描、路由器设备列表、ANSI 剥离、场景明细

**时间**：2026-12-18 14:28:07 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：9 个文件，+561 / −3 行

#### 158.1 提交更改描述

提交标题：test: 新增 JVM 单元测试 43 例——TFTP 回环收发（RRQ/WRQ/多块/blksize 协商/非法请求）、网关心跳解析、局域网扫描、路由器设备列表、ANSI 剥离、场景明细。提交正文：为便于测试，GatewayDiscovery.handlePacket 与 GatewayApiClient 的 buildSceneDetail/fmtParams 由 private 改为 internal（无行为变化）。
本次提交变更 9 个文件（+561 / −3 行）：新增函数 56 个（`fmt params renders every key and value`、`scene detail lists trigger condition and action sections`、`empty sections are omitted`、`scene without any detail is blank`、`array entries that are not objects are skipped`、`device type by mac prefix`、`device list is parsed with every ip and the connection type`、`entries without a mac are dropped`等 56 个），修改函数 3 个（`fmtParams`、`buildSceneDetail`、`handlePacket`）；另有类型 / 属性变更 18 处、非函数行改动 14 处、非 Kotlin 文件 0 个。

#### 158.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `net/gateway/GatewayApiClient.kt` | 2 | 2 |
| 修改 | `net/scan/GatewayDiscovery.kt` | 1 | 1 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt` | 53 | 0 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt` | 49 | 0 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt` | 97 | 0 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt` | 63 | 0 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt` | 231 | 0 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt` | 41 | 0 |
| 新增 | `app/src/test/java/com/atlantz/debugassist/util/NetUtilTest.kt` | 24 | 0 |

#### 158.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 新增 | `fmt params renders every key and value` | `app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt:10` |
| 新增 | `scene detail lists trigger condition and action sections` | `app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt:17` |
| 新增 | `empty sections are omitted` | `app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt:35` |
| 新增 | `scene without any detail is blank` | `app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt:41` |
| 新增 | `array entries that are not objects are skipped` | `app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt:47` |
| 新增 | `device type by mac prefix` | `app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt:9` |
| 新增 | `device list is parsed with every ip and the connection type` | `app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt:18` |
| 新增 | `entries without a mac are dropped` | `app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt:38` |
| 新增 | `malformed or empty response yields no devices` | `app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt:44` |
| 新增 | `zigbee gateway is ssh plus mqtt` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:9` |
| 新增 | `plc gateway is telnet plus mqtt` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:15` |
| 新增 | `anything else is generic` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:20` |
| 新增 | `heartbeat packet fills in gateway info` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:34` |
| 新增 | `missing address and ports fall back to the sender` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:48` |
| 新增 | `non heartbeat and non broadcast packets are ignored` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:62` |
| 新增 | `every broadcast item of a packet is registered` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:70` |
| 新增 | `malformed packet does not throw` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:81` |
| 新增 | `raw packets are trimmed and capped` | `app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt:89` |
| 新增 | `device` | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt:12` |
| 新增 | `subnet hosts skip self, network and broadcast addresses` | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt:19` |
| 新增 | `malformed ip yields no hosts` | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt:30` |
| 新增 | `device type follows the port fingerprint` | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt:36` |
| 新增 | `label is the first port label or the ip` | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt:47` |
| 新增 | `scan page shows routers, gateways and known mac prefixes only` | `app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt:53` |
| 新增 | `setUp` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:28` |
| 新增 | `tearDown` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:37` |
| 新增 | `request` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:50` |
| 新增 | `data` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:62` |
| 新增 | `ack` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:65` |
| 新增 | `sendToServer` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:68` |
| 新增 | `reply` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:73` |
| 新增 | `receive` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:77` |
| 新增 | `op` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:84` |
| 新增 | `block` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:87` |
| 新增 | `body` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:90` |
| 新增 | `assertError` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:92` |
| 新增 | `rrq serves a small file as one data block` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:97` |
| 新增 | `rrq serves an empty file as a zero-length data block` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:108` |
| 新增 | `rrq streams a multi-block file byte for byte` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:118` |
| 新增 | `rrq retransmits the block while the ack is missing` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:140` |
| 新增 | `wrq receives a file and acks every block` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:152` |
| 新增 | `wrq negotiates blksize with an oack` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:167` |
| 新增 | `out-of-range blksize is ignored` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:182` |
| 新增 | `rrq for a missing file is file-not-found` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:190` |
| 新增 | `dot-dot and dotfile names are access violations` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:196` |
| 新增 | `a path pointing outside the root is resolved inside the root` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:204` |
| 新增 | `only octet and netascii modes are accepted` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:213` |
| 新增 | `unexpected opcode on the listener gets an illegal-operation error` | `app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt:224` |
| 新增 | `strips csi color and cursor sequences` | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt:8` |
| 新增 | `strips osc terminated by bel and by escape backslash` | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt:14` |
| 新增 | `strips charset selection and a lone escape` | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt:20` |
| 新增 | `keeps ordinary brackets and text untouched` | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt:26` |
| 新增 | `normalizes crlf and lone cr` | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt:31` |
| 新增 | `handles a realistic device prompt` | `app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt:36` |
| 新增 | `port must be in 1 to 65535` | `app/src/test/java/com/atlantz/debugassist/util/NetUtilTest.kt:9` |
| 新增 | `local addresses never include loopback` | `app/src/test/java/com/atlantz/debugassist/util/NetUtilTest.kt:19` |
| 修改 | `fmtParams` | `net/gateway/GatewayApiClient.kt:52` |
| 修改 | `buildSceneDetail` | `net/gateway/GatewayApiClient.kt:58` |
| 修改 | `handlePacket` | `net/scan/GatewayDiscovery.kt:92` |

#### 158.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 新增类型：`GatewayApiClientTest`（`app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt`）、`MiWifiClientTest`（`app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt`）、`GatewayDiscoveryTest`（`app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt`）、`LanScannerTest`（`app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt`）、`SimpleTftpServerTest`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`AnsiStripperTest`（`app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt`）、`NetUtilTest`（`app/src/test/java/com/atlantz/debugassist/util/NetUtilTest.kt`）
- 新增属性：`heartbeat`（`app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt`）、`scanner`（`app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt`）、`tmp`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`root`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`server`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`client`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`loopback`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`OP_RRQ`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`OP_WRQ`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`OP_DATA`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）、`OP_ACK`（`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`）
- 非函数行改动：`app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt`（文件级（import/顶层声明等），7 行）；`app/src/test/java/com/atlantz/debugassist/net/gateway/GatewayApiClientTest.kt`（类 `GatewayApiClientTest`（非函数行），7 行）；`app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt`（文件级（import/顶层声明等），6 行）；`app/src/test/java/com/atlantz/debugassist/net/router/MiWifiClientTest.kt`（类 `MiWifiClientTest`（非函数行），6 行）；`app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt`（文件级（import/顶层声明等），6 行）；`app/src/test/java/com/atlantz/debugassist/net/scan/GatewayDiscoveryTest.kt`（类 `GatewayDiscoveryTest`（非函数行），13 行）；`app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt`（文件级（import/顶层声明等），7 行）；`app/src/test/java/com/atlantz/debugassist/net/scan/LanScannerTest.kt`（类 `LanScannerTest`（非函数行），9 行）；`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`（文件级（import/顶层声明等），17 行）；`app/src/test/java/com/atlantz/debugassist/net/tftp/SimpleTftpServerTest.kt`（类 `SimpleTftpServerTest`（非函数行），33 行）；`app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt`（文件级（import/顶层声明等），5 行）；`app/src/test/java/com/atlantz/debugassist/util/AnsiStripperTest.kt`（类 `AnsiStripperTest`（非函数行），8 行）；`app/src/test/java/com/atlantz/debugassist/util/NetUtilTest.kt`（文件级（import/顶层声明等），6 行）；`app/src/test/java/com/atlantz/debugassist/util/NetUtilTest.kt`（类 `NetUtilTest`（非函数行），4 行）

#### 158.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `fmt params renders every key and value`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `scene detail lists trigger condition and action sections`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `empty sections are omitted`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `scene without any detail is blank`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `array entries that are not objects are skipped`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `device type by mac prefix`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `device list is parsed with every ip and the connection type`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `entries without a mac are dropped`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `malformed or empty response yields no devices`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `zigbee gateway is ssh plus mqtt`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `plc gateway is telnet plus mqtt`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `anything else is generic`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `heartbeat packet fills in gateway info`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `missing address and ports fall back to the sender`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `non heartbeat and non broadcast packets are ignored`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `every broadcast item of a packet is registered`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `malformed packet does not throw`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `raw packets are trimmed and capped`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `device`（新增） | （源码无 KDoc 说明） | `vararg ports`: `Int`，`mac`: `String?`（默认 `null`），`router`: `Boolean`（默认 `false`） | 无返回值（`Unit`） | — |
| `subnet hosts skip self, network and broadcast addresses`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `malformed ip yields no hosts`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `device type follows the port fingerprint`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `label is the first port label or the ip`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `scan page shows routers, gateways and known mac prefixes only`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `setUp`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `tearDown`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `request`（新增） | （源码无 KDoc 说明） | `op`: `Int`，`name`: `String`，`mode`: `String`（默认 `"octet"`），`vararg options`: `Pair<String, String>` | 返回 `ByteArray` | — |
| `data`（新增） | （源码无 KDoc 说明） | `block`: `Int`，`payload`: `ByteArray` | 返回 `ByteArray` | — |
| `ack`（新增） | （源码无 KDoc 说明） | `block`: `Int` | 返回 `ByteArray` | — |
| `sendToServer`（新增） | （源码无 KDoc 说明） | `pkt`: `ByteArray` | 无返回值（`Unit`） | — |
| `reply`（新增） | 发到服务器刚才应答用的地址（传输用的临时端口）。 | `to`: `DatagramPacket`，`pkt`: `ByteArray` | 无返回值（`Unit`） | — |
| `receive`（新增） | （源码无 KDoc 说明） | 无参 | 返回 `DatagramPacket` | — |
| `op`（新增） | （源码无 KDoc 说明） | `pkt`: `DatagramPacket` | 返回 `Int` | — |
| `block`（新增） | （源码无 KDoc 说明） | `pkt`: `DatagramPacket` | 返回 `Int` | — |
| `body`（新增） | （源码无 KDoc 说明） | `pkt`: `DatagramPacket` | 返回 `ByteArray` | — |
| `assertError`（新增） | （源码无 KDoc 说明） | `pkt`: `DatagramPacket`，`code`: `Int` | 无返回值（`Unit`） | — |
| `rrq serves a small file as one data block`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `rrq serves an empty file as a zero-length data block`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `rrq streams a multi-block file byte for byte`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `rrq retransmits the block while the ack is missing`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `wrq receives a file and acks every block`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `wrq negotiates blksize with an oack`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `out-of-range blksize is ignored`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `rrq for a missing file is file-not-found`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `dot-dot and dotfile names are access violations`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `a path pointing outside the root is resolved inside the root`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `only octet and netascii modes are accepted`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `unexpected opcode on the listener gets an illegal-operation error`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `strips csi color and cursor sequences`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `strips osc terminated by bel and by escape backslash`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `strips charset selection and a lone escape`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `keeps ordinary brackets and text untouched`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `normalizes crlf and lone cr`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `handles a realistic device prompt`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `port must be in 1 to 65535`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `local addresses never include loopback`（新增） | （源码无 KDoc 说明） | 无参 | 无返回值（`Unit`） | — |
| `fmtParams`（修改） | （源码无 KDoc 说明） | `params`: `JSONObject?` | 返回 `String` | — |
| `buildSceneDetail`（修改） | 场景明细文本：触发条件 / 执行条件 / 执行动作。 | `sj`: `JSONObject` | 返回 `String` | — |
| `handlePacket`（修改） | Parse one heartbeat packet; returns GatewayInfo if it matches the protocol. | `text`: `String`，`srcIp`: `String` | 无返回值（`Unit`） | — |


<a id="commit-159"></a>

### 159. `781906d` chore: 忽略 Python 字节码缓存与 Kotlin 会话目录（__pycache__/、*.pyc、.kotlin/）

**时间**：2026-12-18 14:47:34 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+3 / −0 行

#### 159.1 提交更改描述

提交标题：chore: 忽略 Python 字节码缓存与 Kotlin 会话目录（__pycache__/、*.pyc、.kotlin/）。
本次提交变更 1 个文件（+3 / −0 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 159.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `.gitignore` | 3 | 0 |

#### 159.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 159.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `.gitignore`（+3/−0）

<a id="commit-160"></a>

### 160. `a9b59c9` feat: 提交记录文档生成器 tools/commitdoc——按规则增量更新《Git 提交记录文档》，不依赖大模型

**时间**：2026-12-18 14:47:34 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：7 个文件，+1438 / −0 行

#### 160.1 提交更改描述

提交标题：feat: 提交记录文档生成器 tools/commitdoc——按规则增量更新《Git 提交记录文档》，不依赖大模型。提交正文：kotlin_diff：Kotlin 轻量词法 + -U0 diff 逐行归属，提取新增 / 删除 / 修改的函数（支持反引号命名的测试函数） summarize：概括取 KDoc 首句，输入 / 输出取自签名，数据库操作按函数体内的 SQLite / SQL 调用识别 docfile：只追加新小节并重算元信息、统计、目录、数据库索引，已有小节原样保留 update：命令行入口（默认更新 / --check 检查是否落后 / --dry-run 预览），跳过合并提交和只改该文档的提交。
本次提交变更 7 个文件（+1438 / −0 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 7 个。

#### 160.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `tools/commitdoc/__init__.py` | 9 | 0 |
| 新增 | `tools/commitdoc/docfile.py` | 263 | 0 |
| 新增 | `tools/commitdoc/kotlin_diff.py` | 486 | 0 |
| 新增 | `tools/commitdoc/summarize.py` | 327 | 0 |
| 新增 | `tools/commitdoc/tests/__init__.py` | 0 | 0 |
| 新增 | `tools/commitdoc/tests/test_commitdoc.py` | 299 | 0 |
| 新增 | `tools/commitdoc/update.py` | 54 | 0 |

#### 160.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 160.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：新增 `tools/commitdoc/__init__.py`（+9/−0）、新增 `tools/commitdoc/docfile.py`（+263/−0）、新增 `tools/commitdoc/kotlin_diff.py`（+486/−0）、新增 `tools/commitdoc/summarize.py`（+327/−0）、新增 `tools/commitdoc/tests/__init__.py`（+0/−0）、新增 `tools/commitdoc/tests/test_commitdoc.py`（+299/−0）、新增 `tools/commitdoc/update.py`（+54/−0）

<a id="commit-161"></a>

### 161. `0b0edee` ci: 新增 GitHub Actions 流水线——推送后单元测试 + 构建 → 模拟器冒烟 → 自动发版（快进 master、打标签、建 Release、更新提交记录文档）

**时间**：2026-12-18 14:52:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：5 个文件，+858 / −6 行

#### 161.1 提交更改描述

提交标题：ci: 新增 GitHub Actions 流水线——推送后单元测试 + 构建 → 模拟器冒烟 → 自动发版（快进 master、打标签、建 Release、更新提交记录文档）。提交正文：pipeline.yml：detect 判断是否发版（debug 上 versionName 没有对应 v<版本> 标签，或手动选择 release）； build-test 跑 JVM 单元测试并出 debug 包；smoke 在 API 34 模拟器上启动、切 Tab、锁屏下启动；release 用 Secrets 构建签名包并校验证书指纹，然后发版。手动运行可选 build-only（只校验签名包） scripts/ci/release.py：detect / verify / notes / manifest / publish，可安全重跑（标签、Release、master、 文档只在落后时推进） scripts/ci/smoke.py：只依赖 adb 的冒烟测试，本机与 CI 共用，默认只操作模拟器 scripts/ci/test_summary.py：把 JUnit 结果写进作业摘要 settings.gradle.kts：阿里云镜像仅在非 GitHub Actions 环境生效。
本次提交变更 5 个文件（+858 / −6 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 5 个。

#### 161.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `.github/workflows/pipeline.yml` | 209 | 0 |
| 新增 | `scripts/ci/release.py` | 371 | 0 |
| 新增 | `scripts/ci/smoke.py` | 227 | 0 |
| 新增 | `scripts/ci/test_summary.py` | 36 | 0 |
| 修改 | `settings.gradle.kts` | 15 | 6 |

#### 161.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 161.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：新增 `.github/workflows/pipeline.yml`（+209/−0）、新增 `scripts/ci/release.py`（+371/−0）、新增 `scripts/ci/smoke.py`（+227/−0）、新增 `scripts/ci/test_summary.py`（+36/−0）、修改 `settings.gradle.kts`（+15/−6）

<a id="commit-162"></a>

### 162. `95802cc` feat: 新增 scripts/bump_version.py——patch|minor|major 抬版本号并推送 debug，一步触发发版流程

**时间**：2026-12-18 14:52:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+105 / −0 行

#### 162.1 提交更改描述

提交标题：feat: 新增 scripts/bump_version.py——patch|minor|major 抬版本号并推送 debug，一步触发发版流程。
本次提交变更 1 个文件（+105 / −0 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 162.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 新增 | `scripts/bump_version.py` | 105 | 0 |

#### 162.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 162.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：新增 `scripts/bump_version.py`（+105/−0）

<a id="commit-163"></a>

### 163. `87c26ae` docs: README 改写分支与自动化流程说明（debug / master、发版时机、Secrets、检查更新、提交记录文档），修正过时的功能表（已删除的内嵌 broker、手动文件服务页）

**时间**：2026-12-18 14:52:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+68 / −26 行

#### 163.1 提交更改描述

提交标题：docs: README 改写分支与自动化流程说明（debug / master、发版时机、Secrets、检查更新、提交记录文档），修正过时的功能表（已删除的内嵌 broker、手动文件服务页）。
本次提交变更 1 个文件（+68 / −26 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 163.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `README.md` | 68 | 26 |

#### 163.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 163.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `README.md`（+68/−26）

<a id="commit-164"></a>

### 164. `4d93095` feat: 新增 scripts/ci/set_secrets.py——把本机的发布密钥库和口令直接写入 GitHub 仓库 Secrets（免去手工粘贴），README 补充用法

**时间**：2026-12-18 14:54:08 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+92 / −0 行

#### 164.1 提交更改描述

提交标题：feat: 新增 scripts/ci/set_secrets.py——把本机的发布密钥库和口令直接写入 GitHub 仓库 Secrets（免去手工粘贴），README 补充用法。
本次提交变更 2 个文件（+92 / −0 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 2 个。

#### 164.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `README.md` | 2 | 0 |
| 新增 | `scripts/ci/set_secrets.py` | 90 | 0 |

#### 164.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 164.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `README.md`（+2/−0）、新增 `scripts/ci/set_secrets.py`（+90/−0）

<a id="commit-165"></a>

### 165. `cf54096` fix(ci): 模拟器 Action 改为 reactivecircus/android-emulator-runner@v2——该 Action 没有大版本 v3，冒烟作业在 Set up job 即失败

**时间**：2026-12-18 14:58:43 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+1 / −1 行

#### 165.1 提交更改描述

提交标题：fix(ci): 模拟器 Action 改为 reactivecircus/android-emulator-runner@v2——该 Action 没有大版本 v3，冒烟作业在 Set up job 即失败。
本次提交变更 1 个文件（+1 / −1 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 165.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `.github/workflows/pipeline.yml` | 1 | 1 |

#### 165.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 165.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `.github/workflows/pipeline.yml`（+1/−1）

<a id="commit-166"></a>

### 166. `fb97881` feat: 网关信息页改为下拉刷新，去掉「刷新」按钮——zigbee（WebTab）与 PLC（PlcInfoTab）两处；PLC 页同时去掉顶部线性进度条，相关提示文案改为「下拉刷新」

**时间**：2026-12-18 15:34:40 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+202 / −204 行

#### 166.1 提交更改描述

提交标题：feat: 网关信息页改为下拉刷新，去掉「刷新」按钮——zigbee（WebTab）与 PLC（PlcInfoTab）两处；PLC 页同时去掉顶部线性进度条，相关提示文案改为「下拉刷新」。
本次提交变更 1 个文件（+202 / −204 行）：修改函数 3 个（`WebTab`、`DeviceListTab`、`PlcInfoTab`）；另有类型 / 属性变更 0 处、非函数行改动 1 处、非 Kotlin 文件 0 个。

#### 166.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 202 | 204 |

#### 166.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `WebTab` | `ui/gateway/GatewayDetailScreen.kt:432` |
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:632` |
| 修改 | `PlcInfoTab` | `ui/gateway/GatewayDetailScreen.kt:1725` |

#### 166.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非函数行改动：`ui/gateway/GatewayDetailScreen.kt`（文件级（import/顶层声明等），4 行）

#### 166.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `WebTab`（修改） | （源码无 KDoc 说明） | `vm`: `GatewayDetailViewModel` | 无返回值（`Unit`） | — |
| `DeviceListTab`（修改） | （源码无 KDoc 说明） | `vm`: `GatewayDetailViewModel` | 无返回值（`Unit`） | — |
| `PlcInfoTab`（修改） | （源码无 KDoc 说明） | `vm`: `GatewayDetailViewModel` | 无返回值（`Unit`） | — |

<a id="commit-167"></a>

### 167. `7967837` fix: 提示文案与升级手册同步下拉刷新——不再指向已删除的「刷新」按钮；手册里的 Tab 名由「网关概览」更正为「网关信息」（.md 与 .docx 同步）

**时间**：2026-12-18 15:38:34 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：4 个文件，+8 / −8 行

#### 167.1 提交更改描述

提交标题：fix: 提示文案与升级手册同步下拉刷新——不再指向已删除的「刷新」按钮；手册里的 Tab 名由「网关概览」更正为「网关信息」（.md 与 .docx 同步）。
本次提交变更 4 个文件（+8 / −8 行）：修改函数 2 个（`DeviceListTab`、`enrichDevicesFromDb`）；另有类型 / 属性变更 0 处、非函数行改动 1 处、非 Kotlin 文件 2 个。

#### 167.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `ui/gateway/GatewayDetailScreen.kt` | 1 | 1 |
| 修改 | `ui/gateway/GatewayDetailViewModel.kt` | 2 | 2 |
| 修改 | `docs/网关本地升级操作手册.docx` | 二进制 | 二进制 |
| 修改 | `docs/网关本地升级操作手册.md` | 5 | 5 |

#### 167.3 更改函数（新增 / 删除 / 修改）

| 变更类型 | 函数 | 位置 |
|---|---|---|
| 修改 | `DeviceListTab` | `ui/gateway/GatewayDetailScreen.kt:632` |
| 修改 | `enrichDevicesFromDb` | `ui/gateway/GatewayDetailViewModel.kt:160` |

#### 167.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非函数行改动：`ui/gateway/GatewayDetailViewModel.kt`（类 `GatewayDetailViewModel`（非函数行），2 行）
- 非 Kotlin 文件：修改 `docs/网关本地升级操作手册.docx`（+0/−0）、修改 `docs/网关本地升级操作手册.md`（+5/−5）

#### 167.5 函数概括（输入 / 输出 / 数据库操作）

| 函数 | 概括 | 输入 | 输出 | 数据库操作 |
|---|---|---|---|---|
| `DeviceListTab`（修改） | （源码无 KDoc 说明） | `vm`: `GatewayDetailViewModel` | 无返回值（`Unit`） | — |
| `enrichDevicesFromDb`（修改） | Download gateway.db + database_rexsdk and merge per-device metadata the HTTP API doesn't provide: - gateway.db.BaseInfo: add time (CreateTime), ModelId - datab… | 无参 | 无返回值（`Unit`） | 网关侧数据库文件（拉取到本地后打开）；`openDatabase`；`rawQuery`；`SELECT MACAddress, Version, CreateTime, ModelId FROM BaseInfo`；`SELECT MACAddr, ManufacturerName FROM SDKBase`；`SELECT MACAddr, SWBuildId, DateCode FROM SDKExtend`；`SELECT Key, Value FROM Plugin |

<a id="commit-168"></a>

### 168. `66ef71a` chore: 发布 v0.2.2——版本升至 0.2.2（versionCode 4）

**时间**：2026-12-18 16:35:56 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+2 / −2 行

#### 168.1 提交更改描述

提交标题：chore: 发布 v0.2.2——版本升至 0.2.2（versionCode 4）。
本次提交变更 1 个文件（+2 / −2 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 168.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `app/build.gradle.kts` | 2 | 2 |

#### 168.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 168.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `app/build.gradle.kts`（+2/−2）

<a id="commit-169"></a>

### 169. `6a95ec5` fix(ci): set_secrets.py 写入 Secret 报 422（公钥不是最新版本）时重新取公钥并退避重试

**时间**：2026-12-18 17:16:36 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+20 / −7 行

#### 169.1 提交更改描述

提交标题：fix(ci): set_secrets.py 写入 Secret 报 422（公钥不是最新版本）时重新取公钥并退避重试。
本次提交变更 1 个文件（+20 / −7 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 169.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `scripts/ci/set_secrets.py` | 20 | 7 |

#### 169.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 169.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `scripts/ci/set_secrets.py`（+20/−7）

<a id="commit-170"></a>

### 170. `d3609de` ci: 发版增加 check-keystore（Secrets 解出的密钥库先核对证书指纹）；verify 失败时打印实际签名者

**时间**：2026-12-18 17:36:27 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：2 个文件，+30 / −2 行

#### 170.1 提交更改描述

提交标题：ci: 发版增加 check-keystore（Secrets 解出的密钥库先核对证书指纹）；verify 失败时打印实际签名者。
本次提交变更 2 个文件（+30 / −2 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 2 个。

#### 170.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `.github/workflows/pipeline.yml` | 2 | 0 |
| 修改 | `scripts/ci/release.py` | 28 | 2 |

#### 170.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 170.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `.github/workflows/pipeline.yml`（+2/−0）、修改 `scripts/ci/release.py`（+28/−2）

<a id="commit-171"></a>

### 171. `99abb74` fix(ci): release.py verify 兼容新版 apksigner 的输出格式（runner 上按签名方案分列「V2 Signer: …」，旧脚本只认「Signer #1 …」而误报非发布证书）；--build-tools 指定后只用该目录

**时间**：2026-12-18 17:49:44 +0800　**作者**：AtlanTZ-Debian13　**变更规模**：1 个文件，+16 / −11 行

#### 171.1 提交更改描述

提交标题：fix(ci): release.py verify 兼容新版 apksigner 的输出格式（runner 上按签名方案分列「V2 Signer: …」，旧脚本只认「Signer #1 …」而误报非发布证书）；--build-tools 指定后只用该目录。
本次提交变更 1 个文件（+16 / −11 行）：未新增 / 删除 / 修改 Kotlin 函数；另有类型 / 属性变更 0 处、非函数行改动 0 处、非 Kotlin 文件 1 个。

#### 171.2 更改文件

| 状态 | 文件 | +新增行 | −删除行 |
|---|---|---|---|
| 修改 | `scripts/ci/release.py` | 16 | 11 |

#### 171.3 更改函数（新增 / 删除 / 修改）

本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。

#### 171.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）

- 非 Kotlin 文件：修改 `scripts/ci/release.py`（+16/−11）

## 附录：涉及数据库操作的函数索引

从各提交的「函数概括」表中筛出「数据库操作」列非空的函数，按提交顺序排列（同一函数可能在多个提交中多次出现）。

| 提交 | 函数 | 数据库操作 |
|---|---|---|
| [6 `0ca96a9`](#commit-006) | `listDbFiles`（新增） | gateway.db / database_rexsdk 等（网关侧 /root，经 SSH `ls -la` 列出）· 列举文件路径/大小/修改时间 · 过滤 `-wal`/`-shm` |
| [6 `0ca96a9`](#commit-006) | `openDb`（新增） | gateway.db / database_rexsdk 等（网关侧文件，经 `ssh.fetchFile` 下载到 App 缓存后以 `SQLiteDatabase.openDatabase` OPEN_READONLY 打开）· SELECT name FROM sqlite_master（type='table' 且排除 sqlite_%）· 逐表 SELECT COUNT(*) 取行数 |
| [6 `0ca96a9`](#commit-006) | `browseTable`（新增） | 经 `runDbQuery` 间接执行：`SELECT * FROM "<表名>" LIMIT 200`（App 本地打开的已下载网关库） |
| [6 `0ca96a9`](#commit-006) | `runUserQuery`（新增） | 经 `runDbQuery` 间接执行：用户输入的 SELECT/PRAGMA 查询（仅做前缀校验） |
| [6 `0ca96a9`](#commit-006) | `runDbQuery`（新增） | gateway.db 等（App 本地 SQLite，已下载的网关库）· `rawQuery` 执行传入 SQL · 结果截取前 200 行，NULL 列以字符串填充 |
| [6 `0ca96a9`](#commit-006) | `onCleared`（修改） | dbHandle（App 本地 SQLiteDatabase，已下载的网关库）· `close` 关闭连接 |
| [8 `6a9cb87`](#commit-008) | `enrichDevicesFromDb`（新增） | gateway.db（网关侧 /root，经 `ssh.fetchFile` 下载到 App 缓存后以 SQLiteDatabase OPEN_READONLY 打开）· SELECT MACAddress/Version/CreateTime/ModelId FROM BaseInfo · 全表扫描，MACAddress 作映射键 |
| [8 `6a9cb87`](#commit-008) | `fetchOverview`（修改） | 经 `enrichDevicesFromDb` 间接执行：下载 /root/gateway.db 后 SELECT BaseInfo（MACAddress/Version/CreateTime/ModelId） |
| [10 `f1f0bf9`](#commit-010) | `enrichDevicesFromDb`（修改） | gateway.db（网关侧 /root，经 `ssh.fetchFile` 下载后 SQLiteDatabase 只读打开）· SELECT MACAddress/Version/CreateTime/ModelId FROM BaseInfo；database_rexsdk（网关侧 /root，同法下载打开）· SELECT MACAddr/ManufacturerName FROM SDKBase、SELECT MACAddr/SWBuildId/DateCode FROM SDKExtend · 均全表扫描，按 MACAddr 关联合并 |
| [11 `6e668e5`](#commit-011) | `enrichDevicesFromDb`（修改） | gateway.db（网关侧 /root，经 `ssh.fetchFile` 下载后 SQLiteDatabase 只读打开）· SELECT Key/Value FROM PluginConfInfo WHERE Key IN (p_mqtt_host/p_mqtt_port/p_client_id/p_device_id/p_secure_key/p_http_url) ORDER BY SN · Value 兼容 BLOB，按 UTF-8 解码 |
| [12 `706bbcc`](#commit-012) | `checkMqttRedirectState`（新增） | `gateway.db（网关侧，经 SSH 拉取后本机只读查询）· SELECT PluginConfInfo · Key='p_mqtt_host' 取 Value` |
| [12 `706bbcc`](#commit-012) | `redirectMqttToApp`（新增） | `gateway.db（网关侧，经 SSH 拉取后本机修改再上传）· SELECT+UPDATE PluginConfInfo · 首次备份 6 键原值，置 p_mqtt_host=手机IP、p_mqtt_port=1883` |
| [12 `706bbcc`](#commit-012) | `restoreMqttConfig`（新增） | `gateway.db（网关侧，经 SSH 拉取后本机修改再上传）· UPDATE PluginConfInfo · 按备份逐键写回 p_mqtt_host/p_mqtt_port 等 6 键原值` |
| [17 `698d3a3`](#commit-017) | `openDb`（修改） | 网关数据库（网关侧，经 telnet base64 拉取后以 `SQLiteDatabase` 只读打开）· SELECT sqlite_master 表清单 + 各表 COUNT(*) 行数 |
| [17 `698d3a3`](#commit-017) | `onCleared`（修改） | 网关数据库（本地缓存副本）· close 关闭 `SQLiteDatabase` 只读连接 |
| [19 `b52165d`](#commit-019) | `gwFetchFile`（修改） | 网关数据库（网关侧，经 telnet base64 拉取）· 校验文件头为 SQLite format 3 |
| [21 `0e9114a`](#commit-021) | `loadPlcGatewayInfo`（新增） | `lme_devices.db（网关侧文件，经 TFTP 拉取到本地缓存后用 SQLiteDatabase 只读打开）· SELECT state_info 的 mac/data；SELECT devices_info 的 mac/pid/cloud_type/name/room · ORDER BY mac` |
| [23 `ff29c45`](#commit-023) | `loadPlcGatewayInfo`（修改） | `lme_devices.db（网关侧文件，经 TFTP 拉取快照到本地缓存后用 SQLiteDatabase 只读打开）· SELECT state_info 的 mac/data（runCatching 容错）；SELECT devices_info 的 mac/pid/cloud_type/name/room · ORDER BY mac（失败且无数据时才抛出）` |
| [23 `ff29c45`](#commit-023) | `gwFetchFile`（修改） | `lme_devices.db 等网关侧文件（PLC 分支经 cp 快照 + tftp 推送下载为 gw_snap.db 后复制到 localFile；非 PLC 分支经 ssh.fetchFile 下载）` |
| [24 `f81ce26`](#commit-024) | `gwFetchFile`（修改） | `lme_devices.db 等网关侧文件（PLC 分支经 cp 快照 + tftp 推送下载为 gw_snap.db 后复制到 localFile；非 PLC 分支经 ssh.fetchFile 下载）` |
| [25 `4c7ea90`](#commit-025) | `enrichPlcDevicesFromDb`（新增） | `lme_devices.db（网关侧快照文件 gw_snap.db，本地 SQLiteDatabase 只读打开）· SELECT state_info 的 mac/data（runCatching 容错）；SELECT devices_info 的 mac/pid/cloud_type/name/room · ORDER BY mac（失败且无数据时才抛出）` |
| [25 `4c7ea90`](#commit-025) | `loadPlcGatewayInfo`（修改） | 经 `enrichPlcDevicesFromDb` 间接执行：打开 TFTP 推送到达的 lme_devices.db 快照（gw_snap.db）查询 state_info/devices_info |
| [26 `72c1c19`](#commit-026) | `loadPlcGatewayInfo`（修改） | 经 `enrichPlcDevicesFromDb` 间接执行：打开 TFTP 推送到达的 lme_devices.db 快照（gw_snap.db）查询 state_info/devices_info |
| [27 `7081ad0`](#commit-027) | `loadPlcGatewayInfo`（修改） | 经 `enrichPlcDevicesFromDb` 间接执行：打开 TFTP 推送到达的 gw_snap.db（lme_devices.db 快照）查询 state_info/devices_info |
| [28 `ac76d1c`](#commit-028) | `loadPlcGatewayInfo`（修改） | `gw_snap.db（网关侧 lme_devices.db 快照，经 TFTP 下载到缓存目录）· 下载快照 · 子设备解析经 enrichPlcDevicesFromDb 间接执行` |
| [28 `ac76d1c`](#commit-028) | `gwFetchFile`（修改） | `gateway.db / lme_devices.db（网关侧库文件，先 cp 成 /tmp/gw_snap.db 快照）· 经 TFTP 下载到本地 · 查询由调用方执行` |
| [29 `1f60d92`](#commit-029) | `loadPlcGatewayInfo`（修改） | `gw_snap.db（网关侧 lme_devices.db 快照，经 TFTP 下载到缓存目录）· 下载快照并登记复用 · 子设备解析经 enrichPlcDevicesFromDb 间接执行` |
| [29 `1f60d92`](#commit-029) | `openDb`（修改） | `lme_devices.db（网关侧库，本地快照或下载副本，SQLiteDatabase 只读打开）· SELECT sqlite_master 取表名 + SELECT COUNT(*) 取各行数` |
| [31 `17473d7`](#commit-031) | `zigbeeHijackNow`（新增） | `gateway.db`（网关侧，经 SSH 下载到本地后用 `SQLiteDatabase` 打开）· SELECT `PluginConfInfo`（`Key` IN mqtt 配置键）备份到本地；UPDATE `p_mqtt_host`/`p_mqtt_port` |
| [31 `17473d7`](#commit-031) | `zigbeeRestoreNow`（新增） | `gateway.db`（网关侧，经 SSH 下载到本地后用 `SQLiteDatabase` 打开）· UPDATE `PluginConfInfo` · 按本地备份逐项还原 `Value` |
| [31 `17473d7`](#commit-031) | `redirectMqttToApp`（修改） | 经 `zigbeeHijackNow` 间接执行：SELECT/UPDATE 网关侧 `gateway.db` 的 `PluginConfInfo`（备份并改写 `p_mqtt_host`/`p_mqtt_port`） |
| [31 `17473d7`](#commit-031) | `restoreMqttConfig`（修改） | 经 `zigbeeRestoreNow` 间接执行：UPDATE 网关侧 `gateway.db` 的 `PluginConfInfo`（按备份还原 Value） |
| [32 `a9bce6a`](#commit-032) | `loadPlcGatewayInfo`（修改） | 经 `enrichPlcDevicesFromDb` 间接执行：解析网关侧子设备库快照 `gw_snap.db`（由 `$PLC_DEVICES_DB` 复制、经 TFTP 推送到手机） |
| [33 `480da0f`](#commit-033) | `loadPlcGatewayInfo`（修改） | 经 `enrichPlcDevicesFromDb` 间接执行：解析网关侧子设备库快照 `gw_snap.db`（由 `$PLC_DEVICES_DB` 复制、经 TFTP 推送到手机） |
| [35 `bf48838`](#commit-035) | `loadPlcGatewayInfo`（修改） | `lme_devices.db`（网关侧 `/customer/jinyun/data/`，telnet `cp` 成 `/tmp/gw_snap.db` 后经 TFTP 推送到 App）· 下载子设备库快照 · 交 `enrichPlcDevicesFromDb` 解析 |
| [44 `a93b548`](#commit-044) | `loadPlcGatewayInfo`（修改） | 网关子设备库（网关侧，`cp` 为 /tmp/gw_snap.db 后经 TFTP 拉取）· 下载快照文件 · 交 `enrichPlcDevicesFromDb` 解析子设备并登记复用 |
| [63 `7c87663`](#commit-063) | `loadPlcGatewayInfo`（修改） | `lme_devices.db`（网关侧 `/customer/jinyun/data`，经 telnet `cp` 为 `/tmp/gw_snap.db` 后 TFTP 拉取快照，交 `enrichPlcDevicesFromDb` 解析子设备） |
| [82 `d17cc26`](#commit-082) | `WebTab`（修改） | gateway.db（网关侧，经 `enrichDevicesFromDb` 间接读取后由 `pluginMqttInfo` 状态流展示） |
| [82 `d17cc26`](#commit-082) | `enrichDevicesFromDb`（修改） | gateway.db（网关侧，经 ssh 拉取后本地只读打开）· SELECT BaseInfo 取 MACAddress/Version/CreateTime/ModelId、SELECT PluginConfInfo WHERE Key IN 六个 p_mqtt_* 键；database_rexsdk（网关侧，经 ssh 拉取后本地只读打开）· SELECT SDKBase 取 MACAddr/ManufacturerName、SELECT SDKExtend 取 MACAddr/SWBuildId/DateCode |
| [84 `adb070b`](#commit-084) | `openDb`（修改） | remote_<库名>（网关侧，经 `gwFetchFile` 拉取后本地只读打开）· SELECT sqlite_master 列出用户表并逐表 SELECT COUNT(*) 统计行数 |
| [86 `a297f98`](#commit-086) | `openDbFile`（新增） | local（传入的数据库文件，多为网关侧拉取的缓存副本）· 只读打开 |
| [86 `a297f98`](#commit-086) | `DatabaseTab`（修改） | remote_<库名>（网关侧，经 `openDb` 间接打开后展示表与行数） |
| [86 `a297f98`](#commit-086) | `openDb`（修改） | remote_<库名>（网关侧，经 `gwFetchFile` 拉取或复用缓存后本地只读打开）· SELECT sqlite_master 列出用户表并逐表 SELECT COUNT(*) 统计行数 |
| [88 `ec419b4`](#commit-088) | `loadPlcGatewayInternal`（新增） | gw_snap.db（`PLC_DEVICES_DB` 的快照，网关侧，经 telnet 触发 TFTP 推送到手机缓存）· 下载快照并登记 `plcDbSnapshot`，解析经 `enrichPlcDevicesFromDb` 间接执行 |
| [99 `64c14bf`](#commit-099) | `fetchOverview`（修改） | 经 `enrichDevicesFromDb` 间接执行：经 SSH 拉取网关侧 `gateway.db`、`database_rexsdk` 到本地后查询（SELECT `BaseInfo`、`SDKBase`、`SDKExtend`），充实子设备厂商/版本信息 |
| [100 `befb19f`](#commit-100) | `syncPlcDevicesFromDb`（新增） | 经 `enrichPlcDevicesFromDb` 间接执行：本地打开网关侧 `lme_devices.db` 快照，SELECT `state_info`（mac/data）、`devices_info`（mac/pid/cloud_type/name/room）解析子设备 |
| [100 `befb19f`](#commit-100) | `openDb`（修改） | 本地 SQLite（网关侧拉取的 `lme_devices.db` 等，经 `openDbFile` 打开为 `dbHandle`）· SELECT `sqlite_master` 列出用户表并逐表 `COUNT(*)` 统计行数；子设备解析经 `syncPlcDevicesFromDb` 间接执行（SELECT `state_info`/`devices_info`） |
| [106 `d85c557`](#commit-106) | `checkMqttRedirectState`（删除） | `gateway.db（网关侧，经 SSH 拉取到本地后查询）· SELECT PluginConfInfo · 取 Key='p_mqtt_host' 的 Value` |
| [106 `d85c557`](#commit-106) | `zigbeeHijackNow`（删除） | `gateway.db（网关侧，经 SSH 拉取后本地修改再回传）· SELECT+UPDATE PluginConfInfo · 首次备份 6 个键并改写 p_mqtt_host/p_mqtt_port` |
| [106 `d85c557`](#commit-106) | `zigbeeRestoreNow`（删除） | `gateway.db（网关侧，经 SSH 拉取后本地修改再回传）· UPDATE PluginConfInfo · 按备份还原 p_mqtt_host 等 6 个键` |
| [140 `8d376f0`](#commit-140) | `onCreate`（新增） | `mqtt_log（App 本地 SQLite）· CREATE TABLE id/ts/topic/payload/qos/retained/direction + CREATE INDEX idx_mqtt_log_id ON mqtt_log(id DESC)` |
| [140 `8d376f0`](#commit-140) | `insertAsync`（新增） | 经 `insert` 间接执行：`mqtt_log`（App 本地 SQLite）· INSERT 与容量裁剪 |
| [140 `8d376f0`](#commit-140) | `insert`（新增） | `mqtt_log（App 本地 SQLite）· INSERT ts/topic/payload/qos/retained/direction；SELECT MAX(id)，id 为 500 倍数时 DELETE WHERE id <= maxId-100000` |
| [140 `8d376f0`](#commit-140) | `query`（新增） | `mqtt_log（App 本地 SQLite）· SELECT id/ts/topic/payload/qos/retained/direction · WHERE topic LIKE 与 payload LIKE 可选 AND ts < 游标 · ORDER BY id DESC LIMIT` |
| [140 `8d376f0`](#commit-140) | `count`（新增） | `mqtt_log（App 本地 SQLite）· SELECT COUNT(*) · WHERE topic LIKE 与 payload LIKE 可选条件` |
| [140 `8d376f0`](#commit-140) | `clear`（新增） | `mqtt_log（App 本地 SQLite）· DELETE 全表（writer 单线程异步）` |
| [140 `8d376f0`](#commit-140) | `oldestId`（新增） | `mqtt_log（App 本地 SQLite）· SELECT MIN(id)` |
| [140 `8d376f0`](#commit-140) | `HistoryQuerySection`（新增） | 经 `MqttLogStore.query`/`count`/`clear` 间接执行：`mqtt_log`（App 本地 SQLite）· SELECT 分页查询、SELECT COUNT(*) 与 DELETE 全表 |
| [140 `8d376f0`](#commit-140) | `query`（新增） | 经 `MqttLogStore.query`/`count` 间接执行：`mqtt_log`（App 本地 SQLite）· SELECT 分页查询（LIMIT 100、ts 游标）与 SELECT COUNT(*) |
| [140 `8d376f0`](#commit-140) | `addMessage`（修改） | 经 `MqttLogStore.insertAsync` 间接执行：`mqtt_log`（App 本地 SQLite）· INSERT 单条（异步） |
| [141 `8b91455`](#commit-141) | `loadScenes`（新增） | `gateway.db（网关侧，经 gwFetchFile→ssh.fetchFile 拉取到本地缓存 remote_gateway.db 后 SQLiteDatabase 只读打开）· SELECT BindInfo · 取 SrcMac/DstMac/SrcProperty/DstProperty/BindMode 全表` |
| [142 `1ada101`](#commit-142) | `loadScenes`（修改） | `gateway.db（网关侧，经 gwFetchFile→ssh.fetchFile 拉取到本地缓存 remote_gateway.db 后 SQLiteDatabase 只读打开）· SELECT BindInfo · 取 SrcMac/DstMac/SrcProperty/DstProperty/BindMode 全表` |
| [167 `7967837`](#commit-167) | `enrichDevicesFromDb`（修改） | 网关侧数据库文件（拉取到本地后打开）；`openDatabase`；`rawQuery`；`SELECT MACAddress, Version, CreateTime, ModelId FROM BaseInfo`；`SELECT MACAddr, ManufacturerName FROM SDKBase`；`SELECT MACAddr, SWBuildId, DateCode FROM SDKExtend`；`SELECT Key, Value FROM Plugin |
