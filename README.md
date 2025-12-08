# MyNewDouyin - 抖音风格社交应用

## 项目概述

MyNewDouyin是一个基于Android平台开发的抖音风格社交应用，采用现代Android开发技术栈，实现了消息通信、内容浏览、AI聊天等核心功能。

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
| AI模型 | DeepSeek-R1 | - |

## 架构设计

### 分层架构

```
┌─────────────────────────────────────────────┐
│                 UI Layer                     │
│  - Jetpack Compose Screens                   │
│  - Custom Components                         │
└─────────────────────────────────────────────┘
                        │
┌─────────────────────────────────────────────┐
│               ViewModel Layer                │
│  - State Management                          │
│  - Business Logic Coordination               │
└─────────────────────────────────────────────┘
                        │
┌─────────────────────────────────────────────┐
│               Repository Layer               │
│  - Data Source Coordination                  │
│  - Business Logic Implementation             │
└─────────────────────────────────────────────┘
                        │
┌─────────────────────────────────────────────┐
│               Data Source Layer              │
│  - Local Database (Room)                     │
│  - Remote API (Retrofit)                     │
│  - Local JSON Files                          │
└─────────────────────────────────────────────┘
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
- Android Studio Hedgehog | 2023.1.1 or later
- Android SDK 34+ (minSdk)
- Android SDK 36+ (targetSdk)
- Kotlin 1.9+
- Gradle 8.5+

### 配置说明

1. **AI模型配置**
   - 在 `app/build.gradle.kts` 中配置AI API密钥
   - 默认使用DeepSeek-R1模型，可根据需要修改

2. **OSS配置**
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

### 注释规范
- 关键业务逻辑添加注释
- 公共API添加文档注释
- 复杂算法添加说明

## 测试

### 单元测试
- 使用JUnit 5进行单元测试
- 测试覆盖核心业务逻辑
- 测试文件位于 `src/test/` 目录

### 集成测试
- 使用Espresso进行UI测试
- 测试文件位于 `src/androidTest/` 目录

## 部署

### 构建变体
- **debug**：调试版本，包含调试信息
- **release**：发布版本，优化构建

### 构建命令
```bash
# 构建debug版本
./gradlew assembleDebug

# 构建release版本
./gradlew assembleRelease

# 运行测试
./gradlew test
```

## 贡献指南

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开Pull Request

## 许可证

本项目采用MIT许可证，详见 [LICENSE](LICENSE) 文件。

## 联系方式

- 项目维护者：[Your Name]
- 邮箱：[your.email@example.com]
- GitHub：[github.com/yourusername]

## 更新日志

### v1.0.0 (2025-12-08)
- 初始版本发布
- 实现核心消息功能
- 集成AI聊天功能
- 完成用户界面开发

## 致谢

- 感谢Jetpack Compose团队提供现代化UI框架
- 感谢Dagger Hilt团队提供优秀的依赖注入方案
- 感谢所有开源库的贡献者

---

**MyNewDouyin** - 打造更有趣的社交体验！ 🚀
