# Baby Food Guide - 婴儿辅食指南

一款专为中国宝宝设计的辅食指南 Android 应用，提供科学的月龄喂养建议、丰富的食谱参考、过敏原提醒和喂养记录功能。

## 功能特性

### 🏠 首页 - 月龄喂养指南
- 根据宝宝月龄智能推荐适吃饭菜
- 按月龄划分的喂养要点和注意事项
- 质地分级指引（T1-T5）

### 🍳 食谱库
- 30+ 道精选辅食食谱（持续更新中）
- 覆盖 6-36 月龄全阶段
- 详细的食材清单和制作步骤
- 质地等级、餐类、场景标签分类

### 🥬 食材查询
- 75+ 种常见食材信息
- 15 大食材分类（谷物、蔬菜、水果、肉类、鱼类等）
- 适宜月龄、营养价值、食用建议
- 过敏原警示标识

### 📝 喂养记录
- 记录宝宝每日进食情况
- 记录食材引入时间和反应
- 喂养历史追踪

### 👶 宝宝档案
- 多宝宝档案管理
- 基本信息（姓名、生日、过敏史等）
- 生长发育记录

### 🔔 过敏原提醒
- 常见过敏原标识
- 新增食材提醒观察
- 过敏记录管理

## 技术栈

- **语言**: Kotlin
- **UI 框架**: Jetpack Compose (Material 3)
- **架构**: MVVM + Clean Architecture
- **依赖注入**: Hilt
- **本地数据库**: Room
- **导航**: Navigation Compose
- **图片加载**: Coil
- **JSON 解析**: Gson
- **异步处理**: Kotlin Coroutines + Flow
- **构建工具**: Gradle (KTS)

## 项目结构

```
app/src/main/java/com/babyfood/
├── data/
│   ├── database/          # Room 数据库
│   │   ├── dao/           # 数据访问对象
│   │   └── entity/        # 数据库实体
│   ├── model/             # 数据模型
│   └── repository/        # 数据仓库
├── di/                    # 依赖注入模块
├── navigation/            # 导航定义
├── ui/
│   ├── components/        # 通用 UI 组件
│   ├── screens/           # 各功能页面
│   │   ├── home/          # 首页
│   │   ├── recipe/        # 食谱
│   │   ├── query/         # 食材查询
│   │   ├── record/        # 喂养记录
│   │   └── profile/       # 宝宝档案
│   └── theme/             # 主题配置
├── util/                  # 工具类
├── BabyFoodApp.kt         # Application 类
└── MainActivity.kt        # 主 Activity
```

## 快速开始

### 环境要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 11+
- Android SDK 34
- Gradle 8.x

### 构建步骤

1. 克隆仓库
```bash
git clone https://github.com/yourusername/baby-food-guide.git
```

2. 使用 Android Studio 打开项目

3. 等待 Gradle 同步完成

4. 连接 Android 设备或启动模拟器

5. 点击 Run 按钮运行应用

### Release 构建

如需构建 Release 版本，请设置以下环境变量：

```bash
export BABYFOOD_KEYSTORE_PATH="/path/to/your/keystore.jks"
export BABYFOOD_KEYSTORE_PASSWORD="your_keystore_password"
export BABYFOOD_KEY_ALIAS="your_key_alias"
export BABYFOOD_KEY_PASSWORD="your_key_password"
```

然后执行：

```bash
./gradlew assembleRelease
```

## 数据说明

### 数据来源
- 国家卫健委、WHO、CDC、中国营养学会官方指南（S级）
- 三甲医院、专业期刊文献（A级）
- 专业平台审核内容（B级）

### 免责声明
本应用提供的辅食信息仅供参考，不能替代专业医疗建议。每个宝宝的发育情况和过敏史不同，具体喂养方案请咨询儿科医生或营养师。

## 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建你的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交你的更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启一个 Pull Request

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 联系方式

如有问题或建议，欢迎通过以下方式联系：

- 提交 Issue
- 发送邮件

---

⭐ 如果这个项目对你有帮助，欢迎给个 Star 支持一下！
