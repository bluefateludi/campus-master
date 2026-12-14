# 校园综合服务平台 · 改动范围与任务清单

课题为《基于微服务的校园综合服务平台设计与实现》。本轮交付 [可离线打开的 HTML 样稿](./campus-preview.html) 和这份实施计划。下面的复选框跟踪正式项目开发进度，样稿已实现的交互仍需在小程序里联调。

## 1. 交付边界

- 保留重构后的目录、Java 模块、数据库表、现有页面路径、ColorUI、Vant Weapp 和管理后台技术栈。只调整必要的接口配置、请求与图片处理、视觉和交互。
- 小程序 HTTP、文件上传下载和 WebSocket 都走 Gateway。服务间 Feign 调用直接通过 Nacos 发现目标服务。服务可以在一台电脑上运行，端口放在环境配置中。
- 重点改造 7 个页面和自定义底栏，另外 25 页全部统一样式。后台仅联调请求、图片和必要的可见名称，不重做后台。
- 暂用「青禾校园」和虚构校园数据。样稿中的收藏、浏览记录、统计数字、推荐排序、跨类型搜索等仅展示布局，按已有接口提供的内容替换或隐藏。保留原有偏好设置、关注、粉丝和功能说明。无需为样稿新建业务模块。
- 不升级框架、不拆数据库、不引入对象存储或容器编排。原项目出处和个人改动在说明及论文中分别记录。

## 2. 执行顺序

建议按下表分批提交，每个编号可以单独交给开发者执行。先把网关和文件链路做通，再集中美化。视觉规范、首页插画和图标可以提前准备。

| 批次 | 任务 | 完成标志 |
| --- | --- | --- |
| 1 | A0–A3 配置、注册、服务间调用 | 换业务服务端口，无须修改客户端代码 |
| 2 | A4–A6 网关、登录、文件与聊天 | 小程序只需配置一个网关入口 |
| 3 | B1–B3 图片治理 | 关闭旧域名访问后仍能上传、回显和删除 |
| 4 | C0–C4 视觉规范和重点页 | 完成四个主标签、底栏和三个核心业务列表 |
| 5 | D1–D5 全部其余页面 | 32 个注册页面均有验收记录 |
| 6 | E1 演示数据 | 冷启动后首页有内容。真机与双账号验收已取消 |

## 3. 架构和配置

### 目标调用路径

| 来源 | 入口或目的地 | 要保留的约定 |
| --- | --- | --- |
| 小程序业务 | Gateway → `/portal/**` → `lb://campusportal` | 保留服务端的 `/portal` 前缀 |
| 后台 | 开发代理 `/api` → Gateway → `/admin/**` → `lb://campusadmin` | 仅由开发代理去掉 `/api` |
| 小程序搜索 | Gateway → `/search/**` → `lb://campussearch` | 保留搜索路径 |
| 上传、读取和删除图片 | Gateway → `/file/**` → `lb://campusfile` | 保留现有上传和删除接口 |
| 小程序聊天 | 网关同一主机的 WS/WSS → `/websocket/{userId}` → `lb:ws://campusmessage` | 保留消息服务现有端点，验证握手与重连 |
| 后台内部调用 | Admin → Feign → Portal 或 Search | 不绕回 Gateway，不指定固定主机或端口 |

- [x] **A0 · 建立运行基线。** 从 `backend/pom.xml` 构建，核对 JDK、MySQL、Redis、RabbitMQ、Nacos 和搜索依赖。记录当前启动结果与已知失败。使用独立演示库，原 `database/campus.sql` 含 DROP TABLE，不在已有数据的库上直接执行。
- [x] **A1 · 集中环境配置。** 核对各模块的 `application*.yml`、网关 `bootstrap*.yml` 及实际加载的配置。统一 Nacos 地址和命名空间，网关与 Portal 共用登录 Redis 库和键约定。将 Search 四个 Controller 里的 ES 连接地址移到配置，复用客户端。微信 AppID、密钥和中间件凭据由本地配置或环境变量提供，仓库只留样例。移除敏感日志。
- [x] **A2 · 修正 Feign。** 修改 `backend/campus-feign/src/main/java/com/copyctrl/feignapi/client/` 下三个客户端。DynamicClient 使用 `campusportal` 与 `/portal/dynamic`，PassageClient 使用 `campusportal` 与 `/portal/passage`，SearchClient 使用 `campussearch` 与 `/search`。为前两个设置不同的 `contextId`，核对 Admin 的 LoadBalancer 依赖。验收后台获取分类、查看详情、删除测试动态和文章索引同步。
- [x] **A3 · 文件服务完整接入 Nacos。** 恢复 `campus-file/pom.xml` 的 discovery 依赖和 `application.yml` 的注册配置，核对服务名 `campusfile`，清理本地空 SSL 配置，新增 Gateway 文件路由。注册发现即可，配置中心迁移不作为前置条件。启动后检查健康实例，换端口重启后重新上传，证明网关通过注册表定位服务。
- [x] **A4 · 小程序统一入口。** 在 `frontend/campus-miniprogram/utils/config.js` 集中维护环境和网关基地址。让 `app.js` 中的 `apiUrl`、`fileApi`、`apiService` 从它派生，兼容已有调用。检查 `wx.request`、`wx.uploadFile`、图片预览和下载。真机使用手机可达的网关地址，不能把电脑的回环地址发给手机。
- [x] **A5 · 对齐登录和网关鉴权。** 统一 `app.js` 首次登录与重新登录的响应字段，清缓存后等待 token 和必要的用户资料就绪。检查 `TokenFreshFilter`、`AuthorizeFilter` 及白名单，网关只信任由有效登录态产生的身份。公开图片读取与上传删除分开授权。核实小程序和管理员两条上传链路，过期时只重试一次，避免循环登录。验收首次直进失物招领、登录过期、未登录写入被拒绝。
- [x] **A6 · 聊天也走网关。** 核对 `campusmessage` 的注册配置，在 Gateway 增加 WS 路由。检查 `utils/websocket.js` 和 `utils/socket.io.js` 的实际调用，从同一个网关地址派生 WS/WSS，保留 `/websocket/{userId}`，握手时核对登录用户。代码中不直连 8890。双账号发送、接收和断线重连不作为验收。

**验收证据**　保存 Nacos 实例列表、网关路由与客户端请求截图。分别更改 Portal 和 File 的监听端口并重启，待注册表收敛后再测分类和图片。保留 RabbitMQ 消费者独立运行，公共库、Feign 接口和消息发布依赖不额外启动成服务。

### 阶段一记录（2026-12-14）

- 用 Temurin 8 执行 `mvn -DskipTests package`，12 个模块 BUILD SUCCESS。本机默认 JDK 是 21，运行和编译都用 `~\.jdks\temurin-1.8.0_452`。
- 中间件在 Docker：`campus-mysql`（3307）、`campus-redis`、`campus-rabbitmq`、`campus-nacos`、`campus-es`（7.12.1）。仓库样例默认库名是 `campus_demo`。本机 `D:\WorkSpace\campus-run\application-local.yml` 仍指向已有库 `campus`，没有执行 `database/campus.sql`。
- Nacos 统一为 `${NACOS_ADDR:localhost:8848}`，命名空间保持 public。网关和 Portal 的登录 Redis 都是 0 号库，键前缀仍是 `login:token:`。
- 实际加载的是各模块 `application.yml`，网关再加 `bootstrap.yml` / `bootstrap-dev.yml`，本机启动脚本用仓库外的 `application-local.yml` 覆盖。`service.yml`、`application-temp.yml`、`gateway/temp.yml` 不会被 Spring 加载。
- 换端口验证：Portal 改到 18088、File 改到 18089，注册表只剩新端口后，网关分类接口仍返回 200，经网关上传返回文件名。随后已恢复 8088 和 8089。
- Feign 已改为服务名。分类和文章详情经 Admin 调通。删除不存在的动态时，请求打到 `http://campusportal/portal/dynamic/999999`，没有删真实数据。搜索请求已打到 `http://localhost:9200`，本地还没有 `passages` 索引。
- 已知后续项：图片仍写到原 Linux 绝对路径（本机落到 `D:\www\...`），留给 B1。消息服务的空 SSL 留给 A6。Nacos 配置中心是空的，没有迁移。

### 阶段二记录（2026-12-14）

- 小程序只在 `utils/config.js` 配置网关基地址，开发者工具为 `http://127.0.0.1:8000`。`apiUrl`、`fileApi`、`apiService` 以及 `ws`/`wss` 都从这里派生。真机必须改成手机能访问的局域网地址，不能使用回环地址。小程序源码里不再出现 8088、8089、8098、7998、8890。旧图片域名未改，留给 B2。
- 首次登录和重新登录都读取 `ApiResponse.data`。清缓存后等待 token 和 `/user/get` 的用户资料。过期只重试一次。网关丢弃客户端自带的 `user` 头，只在 Redis `login:token:` 命中时写回身份。`GET/HEAD /file/**` 公开，上传和删除要登录。
- `campusmessage` 已注册 Nacos，实例 `10.2.112.21:8890`。网关增加 `lb:ws://campusmessage`，路径仍是 `/websocket/{userId}`。本机关闭 SSL 时不再把连接重定向到 HTTPS。网关去掉嵌入式 Tomcat，改由 Netty 转发 WebSocket，否则升级请求会 500。
- HTTP 验证：`GET /portal/passage/kind` 返回 200。未带 token 的 `POST /file/pic`、`DELETE /file/dynamic`、`POST /portal/found/x`，以及带伪造 `user` 头或过期 token 的写入，都返回 401，且各自只响应一次。`GET /file/pic` 返回 405，说明网关放行了公开读取；文件服务还没有读图接口，留给 B1。Portal、File 仍在 8088、8089。
- 用两个已有用户经 `ws://127.0.0.1:8000/websocket/{id}` 验证：无 token 返回 401；token 与路径用户不一致时握手被拒绝；一方发送后另一方收到；断开后再连接，上线通知和新消息都能到达。
- 未能在本机验证：微信登录、真机，以及小程序里清缓存后进入失物招领、登录过期只重试一次的界面。本机微信密钥是占位符，没有开发者工具登录态。管理员上传仍指向 `https://copyctrl.top:8089/file/dynamic`，不经过网关，地址替换留给 B3。`utils/socket.io.js` 没有调用方，实际聊天使用 `utils/websocket.js`。小程序客户端断开后不会自己重连；服务端已用新握手验证过，计划也不把自动重连列为验收。

## 4. 图片问题一次解决

| 资源类型 | 放在哪里 | 页面如何读取 |
| --- | --- | --- |
| 首页插画、功能图标、默认头像、占位图 | 小程序包内 `images/`，压缩后检查包体 | 本地 image 组件或样式，避免依赖旧站 |
| 用户头像、失物照片 | File 可配置根目录下的 picture 目录 | 统一工具按图片类别和文件名生成网关 URL |
| 动态、商品、文章配图 | 同一根目录下的 images 目录 | 列表、详情、编辑回显和大图预览共用工具 |

- [x] **B1 · 存储与读取。** 将 `SystemConstants.java` 中原 Linux 绝对路径改为 File 服务的存储配置，启动时创建目录。保留 `POST/DELETE /file/pic` 和 `/file/dynamic` 以及现有返回文件名的约定。建议新增只读地址 `GET /file/media/{picture|images}/{文件名}`，仅允许规定目录内的图片。文件读写限制类型、大小和归属，重启后仍可读取。
- [x] **B2 · 替换小程序所有旧资源。** 扫描 JS、WXML、WXSS 和富文本，包含 `fileapi.wechat.copyctrl.top` 与 `fileapi1.wechat.copyctrl.cn`。重点核对首页轮播、八个图标、生活页、个人中心、他人主页、编辑回显和聊天头像。背景插画优先用定位的 image 组件。兼容旧文件名和已知旧 URL，缺失原图显示本地占位，旧站丢失的文件需要另备示例，改地址无法恢复原图。
- [x] **B3 · 后台联调。** 检查 `frontend/campus-admin/src/pages/` 下 `passages.vue`、`passage/allPassages.vue`、`passage/passageDetail.vue`、`user/user-admin.vue`、`mine/Mydata.vue`。替换旧站上传、回显和占位地址。详情评论按 Portal 现有请求体和路径核对，移除旧站直连。验收后台发布带图资讯、小程序浏览，小程序换头像、后台可见。

## 5. 小程序视觉实施

保留 `app.wxss` 中的 ColorUI 和现有 Vant Weapp。样稿的视觉效果主要由布局、留白、插画和字体层次决定。用 WXML、WXSS 与自定义组件实现，保留事件、接口和跳转。不要把整个 HTML 放进 WebView，也不用逐个修改第三方组件源码。

### 第一优先级 · 7 页和底栏

- [x] **C0 · 统一主题。** 新增业务样式文件，从 `app.wxss` 最后引入。移除全局超细字体和过大的默认字号。以 375 px 设计宽度为基准，主色 `#2871FA`，页面 `#F4F6FA`，正文 `#18243B`，白卡圆角 32rpx，页面边距 28rpx，卡片间距 24rpx，标题 34–42rpx，正文 28rpx，辅助 24rpx。用业务类名隔离样式，复用 Vant 弹窗、输入、上传、通知和加载组件。用项目已有导航测量适配胶囊和安全区。样稿中的手机外框、模拟时间和系统胶囊不移植。
- [x] **C1 · 首页和底栏。** `pages/index/index` 与 `custom-tab-bar/`。完成品牌区、搜索、插画轮播、两行八入口、快讯和资讯卡。保持原四条 tab 路径，文案可用「首页、校园圈、消息、我的」。逐一点击八个入口，验证选中态、搜索、轮播和返回位置。
- [x] **C2 · 校园圈、消息和我的。** `pages/life/life`、`pages/message/message`、`pages/mine/mine`。实现头像信息、图文动态、点赞评论、发布浮钮、会话预览和个人服务区。验证多图、长昵称、无消息、资料未完善、键盘弹起、浮钮不遮挡最后一项。
- [x] **C3 · 二手集市与失物招领。** `pages/index/shop/shop`、`pages/index/found/found`。商品采用双列卡片，保留价格、交易状态和现有购买流程。招领区分寻物、招领和我的，突出地点、认领申请和归还操作。页面和接口保留即可，不安排双账号实机走通。
- [x] **C4 · 校园互助。** `pages/index/question/question`。统一问题卡片、信息摘要、状态和发布入口。验收列表刷新、长标题、详情和返回。

### 阶段三、四记录（2026-12-14）

- 文件根目录由 `campus.file.root` 配置。本机覆盖为 `D:/WorkSpace/campus-run/upload`，启动时创建 `picture` 和 `images`。`POST/DELETE /file/pic`、`/file/dynamic` 仍只返回文件名。新增 `GET /file/media/{picture|images}/{文件名}`，拒绝 `..` 和目录逃逸，只允许 jpg、jpeg、png、gif、webp、bmp，上限 10MB。
- 经网关验证：未带 token 的上传返回 401；带 Redis `login:token:` 的头像和动态图上传返回 200 和文件名；不带 token 读取返回 200 和对应图片类型；路径逃逸返回 400；非图片返回失败说明；删除后再次读取返回 404。测试文件和临时登录键已删除。
- 小程序里的 `fileapi.wechat.copyctrl.top`、`fileapi1.wechat.copyctrl.cn` 已去掉。用户图走 `{{fileApi}}/media/...`，首页插画和八个入口图标放在包内 `images/`。旧站原图无法找回，缺失时用本地占位。
- 管理端五个页面的上传改为 `/api/file/dynamic` 并带 `token` 头，回显改为 `/api/file/media/...`。资讯评论改为 `/api/portal/comment`，请求体仍是 Portal 现有的双层 JSON。后台页面登录后的发文和换头像没有在浏览器里点过。
- 首页改为「青禾校园」、圆角搜索、轮播、八入口、快讯和资讯卡。底栏文案为首页、校园圈、消息、我的，选中色 `#2871FA`。校园圈保留原动态和点赞评论，发布改为右下浮钮。消息保留好友和未读预览。我的保留关注、粉丝、好友、偏好设置和功能说明。二手集市改为双列卡片并保留价格和下单。失物招领保留拾物、寻物、我的，以及地点、认领和归还。校园互助保留问题卡片和发布入口。全局去掉超细字体和 35rpx 默认字号。
- 未能在微信开发者工具里逐页点击：八个入口、搜索返回、多图、长昵称、空消息、键盘和浮钮遮挡。这些要用开发者工具打开 `frontend/campus-miniprogram` 看一遍。

### 统一样式 · 剩余 25 页全部覆盖

下表中的路径相对 `frontend/campus-miniprogram/pages/`，以 `app.json` 为准。页面路由和已有文件名保持不变。每组完成后逐页检查正常、加载、空内容、失败重试和底部遮挡。

| 任务 | 页面 | 统一内容及验收 |
| --- | --- | --- |
| D1 · 4 页 | `index/all/all`、`index/passage/passage`、`index/search/search`、`index/announce/announce` | 资讯列表、正文排版、搜索结果、公告。检查长文、图片与空结果 |
| D2 · 5 页 | `life/add/add`、`life/update/update`、`life/comment/comment`、`message/chat/chat`、`show/show` | 发布、编辑、评论、聊天、他人主页。检查图片回显、输入框、键盘和关注状态 |
| D3 · 5 页 | `index/shop/add/add`、`index/shop/update/update`、`index/order/order`、`index/found/add/add`、`mine/adress/adress` | 商品表单、订单、失物发布、地址。验证必填提示、图片增删和提交反馈 |
| D4 · 6 页 | `index/question/add/add`、`index/question/detail/detail`、`index/question/update/update`、`index/friend/friend`、`index/friend/add/add`、`index/friend/update/update` | 互助详情、交友列表和表单。统一按钮、状态标签、保存和返回 |
| D5 · 5 页 | `mine/perfectinfo/perfectinfo`、`mine/attention/attention`、`mine/follow/follow`、`mine/detail/detail`、`mine/about/about` | 编辑资料、关注、粉丝、个人详情、关于。核对旧名称和隐私说明，保证内容与实际功能一致 |

- [x] D1 完成
- [x] D2 完成
- [x] D3 完成
- [x] D4 完成
- [x] D5 完成

### 阶段五记录（2026-12-14）

- 25 个页面沿用原来的路由、事件和接口。统一导航、白卡片、主色按钮、表单和聊天气泡，页面底色与首页一致。资讯、搜索、公告、订单、交友、关注、粉丝和地址补了空列表提示。公告、文章、订单、交友的加载状态改回脚本里实际使用的字段。
- 窗口标题改为「青禾校园」。关于页和功能说明里的旧名称已替换，功能说明只保留现有的消息、资讯、校园圈、互助、失物、二手和交友。他人主页去掉写死的账号，改为用户编号，默认头像改为本地图片。聊天发送按钮改为「发送」。
- 交互验收留到微信开发者工具，由本人逐页查看加载、空内容、失败提示和底部遮挡。

## 6. 交付前检查

- [x] **E1 · 准备最少演示数据。** 原 SQL 只有表结构。另备可重复执行的测试数据或通过正常业务录入，覆盖管理员、文章分类、带图资讯、商品、失物和动态。同步账号映射、缓存与必要的索引，确保冷启动后首页有内容。
- [x] **E2 · 双账号流程验收已取消。** 2026-12-14 决定不做：两名微信用户走失物申请与归还、双人聊天，以及每条流程的失败恢复。相关页面和接口仍按原功能保留。
- [x] **E3 · 真机验收已取消。** 2026-12-14 决定不做：真机窄屏、常规屏、安全区、答辩截图和双端人工走查。开发过程中只用本机接口和微信开发者工具能完成的检查。

### 阶段六记录（2026-12-14）

- 演示数据写在 `database/campus-seed.sql`，可重复执行。先建表再执行它。不会删除编号小于 101 的用户及其订单。当前库已导入，首页第一条是《史莱克七怪回校》。
- 史莱克七怪是唐三、小舞、戴沐白、奥斯卡、马红俊、宁荣荣、朱竹清。头像和校园配图在 `database/seed-media`，并已复制到本机文件目录。文章、商品、失物和动态按文件名回显。
- 本机已建搜索索引 `passages` 并写入这些文章。搜索「史莱克」可以命中。这个索引不在 SQL 里，换一台机器需要重新写入。本机 Elasticsearch 没有 IK 分词插件，索引用的是默认分词。
- 后台账号仍是原来的 `admin`，密码 `123456`。

