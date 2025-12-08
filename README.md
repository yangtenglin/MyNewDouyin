# MyNewDouyin - 仿抖音聊天

## 项目概述

MyNewDouyin是一个基于Android平台开发的仿抖音应用。

## 演示视频
【字节客户端训练营抖音增长结项作业-哔哩哔哩】 https://b23.tv/7d8FnhP


## 项目解读


| 首页消息列表 | 聊天对话页面1 | 聊天对话页面2 |
| :---: | :---: | :---: |
| ![alt text](images/message.jpg) | ![alt text](images/chat.jpg) | ![alt text](images/chat2.jpg) |


|             备注页              |               数据面板                |                聊天对话页面2                |
|:----------------------------:|:---------------------------------:|:-------------------------------------:|
| ![alt text](images/note.jpg) | ![alt text](images/dashboard.jpg) | ![alt text](images/network_error.jpg) |

## 功能特点

### 核心功能
- 📱 **消息通信**：支持单聊会话，实时消息收发
- 🔍 **智能搜索**：快速查找用户和内容
- 📊 **数据统计**：会话数据可视化展示
- 🎨 **现代化UI**：基于Jetpack Compose的流畅界面

### 技术亮点
- 🏗️ **MVVM架构**：清晰的分层设计，便于维护和扩展
- 🗄️ **本地数据库**：Room数据库持久化存储
- 🌐 **网络请求**：Retrofit + OkHttp高效网络通信
- 💉 **依赖注入**：Hilt实现模块化依赖管理
- 🎯 **组件化设计**：可复用的UI组件和业务模块

## 技术栈

| 类别 | 技术/库 | 版本 |
|------|---------|------|
| 开发语言 | Kotlin | 1.9+ |
| UI框架 | Jetpack Compose | 2025.01.01 |
| 架构组件 | Android Jetpack | - |
| 依赖注入 | Dagger Hilt | 2.57.1 |
| 本地数据库 | Room | 2.8.4 |
| 网络请求 | Retrofit | 2.11.0 |
| HTTP客户端 | OkHttp | 4.12.0 |
| 图片加载 | Coil | 3.3.0 |
| 云存储 | 阿里云OSS | 2.9.21 |
| 导航组件 | Jetpack Navigation | - |

## 架构设计

### 分层架构


![alt text](images/架构.png)

### 核心模块

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 消息模块 | 会话管理、消息收发 | `data/respository/ConversationRepository.kt` |
| 用户模块 | 用户信息管理 | `data/respository/OtherUserRepository.kt` |
| 数据持久化 | 本地数据存储 | `data/local/database/` |

## 功能列表


## 快速开始

### 环境要求
- Android SDK 34+ (minSdk)
- Android SDK 36+ (targetSdk)
- Kotlin 1.9+
- Gradle 8.5+

### 配置说明

**OSS配置**
   - 在 `config/OssConfig.kt` 中配置阿里云OSS参数
   - 用于图片和文件存储

### 构建与运行

1. 克隆仓库
   ```bash
   git clone https://github.com/yourusername/MyNewDouyin.git
   ```

2. 打开Android Studio
   - 选择 "Open an existing project"
   - 导航到项目根目录并选择

3. 等待Gradle同步完成

4. 运行应用
   - 连接Android设备或启动模拟器
   - 点击 "Run" 按钮

## 目录结构

```
├── app/                                  # 应用模块
│   ├── src/main/
│   │   ├── java/com/bytedance/mynewdouyin/
│   │   │   ├── config/                   # 配置类
│   │   │   ├── constants/                # 常量定义
│   │   │   ├── data/                     # 数据层
│   │   │   │   ├── converters/           # 类型转换器
│   │   │   │   ├── dispatcher/           # 消息分发
│   │   │   │   ├── enums/                # 枚举类
│   │   │   │   ├── local/                # 本地数据
│   │   │   │   │   ├── database/         # Room数据库
│   │   │   │   │   └── datasource/       # 本地数据源
│   │   │   │   ├── model/                # 数据模型
│   │   │   │   ├── remote/               # 远程数据
│   │   │   │   ├── respository/          # 仓库层
│   │   │   │   └── service/              # 服务层
│   │   │   ├── di/                       # 依赖注入
│   │   │   ├── service/                  # 业务服务
│   │   │   ├── ui/                       # UI层
│   │   │   │   ├── components/           # 自定义组件
│   │   │   │   ├── screen/               # 页面组件
│   │   │   │   ├── statelayout/          # 状态布局
│   │   │   │   └── theme/                # 主题定义
│   │   │   ├── utils/                    # 工具类
│   │   │   ├── viewmodel/                # 视图模型
│   │   │   ├── MainActivity.kt           # 主活动
│   │   │   └── MyApplication.kt          # 应用类
│   │   └── res/                          # 资源文件
│   └── build.gradle.kts                  # 模块配置
├── gradle/                               # Gradle配置
├── build.gradle.kts                      # 项目配置
├── gradle.properties                     # Gradle属性
└── settings.gradle.kts                   # 项目设置
```

## 关键文件说明

### 主入口
- `MainActivity.kt` - 应用主活动，负责导航和初始化
- `MyApplication.kt` - 应用类，全局配置

### 数据层
- `AppDatabase.kt` - Room数据库定义
- `ConversationRepository.kt` - 会话数据仓库
- `MessageRepository.kt` - 消息数据仓库
- `OtherUserRepository.kt` - 聊天用户数据仓库

### UI层
- `MessageScreen.kt` - 消息主界面
- `ConversationList.kt` - 会话列表
- `ConversationDetailScreen.kt` - 会话详情
- `NoteScreen.kt` - 用户动态界面

## 导航结构

| 路由 | 组件 | 功能 |
|------|------|------|
| MESSAGE_SCREEN | MessageScreen | 消息主界面 |
| NOTE_SCREEN/{userId} | NoteScreen | 用户动态 |
| CONSERVATION_DETAIL_SCREEN/{userId} | ConversationDetailScreen | 会话详情 |
| SEARCH_SCREEN | SearchScreen | 搜索界面 |
| PROFILE_SCREEN | ProfileScreen | 个人资料 |
| DATA_DASHBOARD_SCREEN | DataDashboardScreen | 数据统计 |

## 项目难点与解决方案

### 难点 1. TextButton间距不能修改
Compose Button设置有问题，无法调节内边距和weight
```kotlin
private val TextButtonHorizontalPadding = 12.dp

/**
 * The default content padding used by [TextButton].
 * - See [TextButtonWithIconContentPadding] for content padding used by [TextButton] that
 *   contains [Icon].
 */
val TextButtonContentPadding =
    PaddingValues(
        start = TextButtonHorizontalPadding,
        top = ContentPadding.calculateTopPadding(),
        end = TextButtonHorizontalPadding,
        bottom = ContentPadding.calculateBottomPadding(),
    )
```

**解决方案：详细阅读源码**

通过查看源码可以看到，TextButton设置了默认的边距。并且TextButton实际上实现为一个默认边框为透明的文字按钮。我们给TextButton加上边框就可以看到具体情况。

TextButton是有一个默认的最小点击区域的，该区域的存在就使得TextButton的默认设置达不到理想的效果。

可以通过如下的方式消除默认点击区域：
即设置一个固定的高度和宽度在对Text文本使用Modifier.fillMaxWidth()

```kotlin
TextButton(
    onClick = { onCancel(context, navController) },
    contentPadding = PaddingValues(0.dp),
    modifier = Modifier
        .width(60.dp) // 固定宽度
        .height(36.dp) // 固定高度

) {
    Text(
        text = "退出",
        fontSize = 16.sp,
        textAlign = TextAlign.Start,
        modifier = Modifier.fillMaxWidth()
    )
}
```

### 难点 2. 图片缩放等查看功能

在聊天页面中，对于发送的图片消息要支持点击进行查看大图和对图片进行缩放等操作，并且如果整个对话中存在多张图片要能够支持左右滑动切换图片。但是使用Compose没有官方支持的实用的图片预览库。

**解决方案：**

通过网上搜索发现了基于Kotlin实现的开源库Scale：一款基于Jetpack Compose Multiplatform开发的图片浏览库，支持过渡变换和超大图片的显示

1. 引入

```kotlin
repositories {
    mavenCentral()
}

val version = "1.1.1-beta.3"
implementation("com.jvziyaoyao.scale:image-viewer:$version")
implementation("com.jvziyaoyao.scale:sampling-decoder:$version")
```

2. 项目集成

在项目中按照其文档给出的示例将Scale集成用于显示，但是在这一过程中遇到了示例不清晰和实现方式有所不同的问题。这时候主要是通过查看Scale的源码进行解决。介于IDEA的跳转查看源码定义功能，逐层查看实现方式，按照其定义的内容和方法完成对应集成。

### 难点 3. 有时在页面中系统级返回无效

在开发搜索页面时发现如果输入框中存在内容，那么系统级的滑动返回逻辑就失效了，只有清空输入框的内容时才能完成系统级返回。

**解决方案：**

借助AI大模型进行检查和分析。发现实际上是没有给页面注册返回时间，在该页面中输入框内存在内容即会显示搜索结果列表和没有内容即无搜索结列表是两种不同的状态。要实现在两种状态下都能直接系统级返回需要分别给两种状态添加返回响应逻辑，这样就可以使得即使输入框内存在内容也可以完成返回。

#### 返回按钮设计思考

由于大多数页面都存在返回逻辑，需要添加一个返回按钮，因此需要实现一个通用的返回按钮，方便在不同的页面直接调用。在实现返回按钮的时候一开始想的是直接在按钮内部定义navController.popBackStack()，即通过出栈实现返回上一级页面，但是在实际过程中发现应该设计为将点击事件作为参数传递给BackButton组件，而不是在组件内部硬编码返回逻辑。这样实现的返回按钮会更灵活、更可扩展。

1. 不同的返回需求 ：在不同页面中，点击返回按钮可能需要执行不同的逻辑，而不仅仅是简单的返回上一页。例如，在某些页面可能需要先保存数据、显示确认对话框或执行其他清理操作。

2. 解耦设计 ：将具体的导航逻辑与UI组件分离，符合单一职责原则。BackButton只负责UI展示，而调用方决定点击后执行什么操作。

3. 导航方式多样性 ：在不同的导航架构中，返回操作可能有不同的实现方式，比如使用 navController.popBackStack() 、 finish() 方法或其他自定义导航逻辑。


## 联系方式

- 项目维护者：[Yang Tenglin]
- 邮箱：[2867834391@qq.com]
- GitHub：[github.com/yangtenglin]


