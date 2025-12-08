# MyNewDouyin - 抖音风格社交应用

## 项目概述

MyNewDouyin是一个基于Android平台开发的抖音风格社交应用，采用现代Android开发技术栈，实现了消息通信、内容浏览、AI聊天等核心功能。


## 项目解读

| 首页消息列表 | 聊天对话页面1 | 聊天对话页面2 |
|![image](images/message.jpg)|![image](images/chat.jpg)|![image](images/chat2.jpg)|



| 顶部通知弹窗 | 对话置顶与删除 | 备注设置页 |
|--------------|----------------|------------|
| （界面未完全展示） | （界面未完全展示） | （界面未完全展示） |

| 首页消息列表 | 聊天对话页面 | 搜索与高亮 |
| :---: | :---: | :---: |
| ![alt text](images/message.jpg) | ![alt text](images/chat.jpg) | ![alt text](images/chat2.jpg) |

| 顶部通知弹窗 | 对话置顶与删除 | 备注设置页 |
| :---: | :---: | :---: |
| ![alt text](./screenshot/c564e7f3f3373088f0635e63713adc38_720.jpg) | ![alt text](./screenshot/d6b5022bebf5a2594953e2f080750bbc.jpg) | ![alt text](./screenshot/dc080fc4c6a12d556d6b3a4f415bd779.jpg) |


## 功能特点

### 核心功能
- 📱 **消息通信**：支持单聊会话，实时消息收发
- 👥 **用户互动**：查看用户动态，支持点赞、评论
- 🔍 **智能搜索**：快速查找用户和内容
- 🤖 **AI聊天**：集成AI模型，支持智能对话
- 📊 **数据统计**：会话数据可视化展示
- 🎨 **现代化UI**：基于Jetpack Compose的流畅界面

### 技术亮点
- 🏗️ **MVVM架构**：清晰的分层设计，便于维护和扩展
- 🗄️ **本地数据库**：Room数据库持久化存储
- 🌐 **网络请求**：Retrofit + OkHttp高效网络通信
- 💉 **依赖注入**：Hilt实现模块化依赖管理
- 🎯 **组件化设计**：可复用的UI组件和业务模块
- 📱 **响应式UI**：适配不同屏幕尺寸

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

```

```

### 核心模块

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 消息模块 | 会话管理、消息收发 | `data/respository/ConversationRepository.kt` |
| 用户模块 | 用户信息管理 | `data/respository/OtherUserRepository.kt` |
| AI聊天模块 | 智能对话功能 | `data/respository/CuteDoubaoRepository.kt` |
| 数据持久化 | 本地数据存储 | `data/local/database/` |
| 网络通信 | API请求处理 | `config/RetrofitConfig.kt` |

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
│   │   │   │   ├── screen/               # 屏幕组件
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
- `OtherUserRepository.kt` - 用户数据仓库

### UI层
- `MessageScreen.kt` - 消息主界面
- `ConversationList.kt` - 会话列表
- `ConversationDetailScreen.kt` - 会话详情
- `NoteScreen.kt` - 用户动态界面
- `CuteDoubaoScreen.kt` - AI聊天界面

## 导航结构

| 路由 | 组件 | 功能 |
|------|------|------|
| MESSAGE_SCREEN | MessageScreen | 消息主界面 |
| NOTE_SCREEN/{userId} | NoteScreen | 用户动态 |
| CONSERVATION_DETAIL_SCREEN/{userId} | ConversationDetailScreen | 会话详情 |
| SEARCH_SCREEN | SearchView | 搜索界面 |
| PROFILE_SCREEN | ProfileScreen | 个人资料 |
| CUTE_DOUBAO_SCREEN | CuteDoubaoScreen | AI聊天 |
| DATA_DASHBOARD_SCREEN | DataDashboardScreen | 数据统计 |

## 开发规范

### 代码风格
- 遵循Kotlin官方代码风格
- 使用Jetpack Compose最佳实践
- 采用函数式编程思想

### 命名规范
- 类名：大驼峰命名法（PascalCase）
- 方法名：小驼峰命名法（camelCase）
- 变量名：小驼峰命名法（camelCase）
- 常量名：全大写，下划线分隔（UPPER_SNAKE_CASE）





## 联系方式

- 项目维护者：[Yang Tenglin]
- 邮箱：[2867834391@qq.com]
- GitHub：[github.com/yangtenglin]

## 更新日志

### v1.0.0 (2025-12-08)
- 初始版本发布
- 实现核心消息功能
- 完成用户界面开发


