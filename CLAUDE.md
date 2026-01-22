# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

高中宿舍评分管理系统 - 双端协同的宿舍管理数字化解决方案。

**双端架构**：
1. **PC 端网页管理后台** - 管理员和班主任使用，用于数据录入、系统管理、统计分析
2. **微信小程序** - 学生、班主任、管理员使用，用于随时查看记分情况和个人统计

核心功能：
- 宿舍评分录入（扣分记录管理）
- 扣分规则可配置管理（内务卫生、纪律、安全三大类）
- 个人/班级/宿舍统计分析
- 数据导出功能
- 多角色权限管理（管理员、班主任、学生）

## 技术栈

### PC 端网页管理后台
- **框架**: Vue 3 + TypeScript + Vite
- **UI 组件库**: Element Plus / Ant Design Vue
- **状态管理**: Pinia
- **路由**: Vue Router
- **图表**: ECharts
- **HTTP 客户端**: Axios

### 微信小程序
- **框架**: 微信小程序原生框架
- **语言**: WXML/WXSS/JavaScript
- **图表**: ECharts for 微信小程序

### 后端
- **框架**: Java + Spring Boot + Spring Cloud
- **安全**: Spring Security + JWT
- **ORM**: Spring Data JPA
- **数据库**: PostgreSQL
- **云服务**: 阿里云

## 项目结构

```
harmonydorm/
├── frontend/
│   ├── web-admin/           # PC 端网页管理后台（Vue 3 + TypeScript）
│   │   ├── src/
│   │   │   ├── views/       # 页面视图
│   │   │   │   ├── dashboard/        # 仪表盘
│   │   │   │   ├── students/         # 学生管理
│   │   │   │   ├── dormitories/      # 宿舍管理
│   │   │   │   ├── rules/            # 扣分规则管理
│   │   │   │   ├── records/          # 扣分记录录入
│   │   │   │   └── statistics/       # 统计分析
│   │   │   ├── components/  # 可复用组件
│   │   │   ├── api/         # API 请求封装
│   │   │   ├── router/      # 路由配置
│   │   │   ├── stores/      # Pinia 状态管理
│   │   │   ├── utils/       # 工具函数
│   │   │   └── assets/      # 静态资源
│   │   └── public/          # 公共静态资源
│   └── miniprogram/         # 微信小程序（查看端）
│       ├── pages/           # 小程序页面
│       │   ├── index/       # 首页（今日扣分统计）
│       │   ├── statistics/  # 统计页面
│       │   ├── profile/     # 个人扣分记录
│       │   └── class/       # 班级统计（班主任）
│       ├── components/      # 可复用组件
│       ├── utils/           # 工具函数
│       ├── styles/          # 全局样式
│       └── assets/          # 静态资源
├── backend/                 # 后端服务代码（Spring Boot）
│   └── src/main/
│       ├── java/com/harmonydorm/
│       │   ├── controller/  # REST API 控制器
│       │   ├── service/     # 业务逻辑层
│       │   ├── repository/  # 数据访问层
│       │   ├── entity/      # 数据库实体
│       │   ├── config/      # 配置类（安全、数据库等）
│       │   ├── dto/         # 数据传输对象
│       │   └── exception/   # 异常处理
│       └── resources/       # 配置文件
│   └── test/                # 测试代码
├── database/                # 数据库相关
│   ├── migrations/          # 数据库迁移脚本
│   └── docs/                # 数据库设计文档
└── docs/                    # 项目文档
    ├── api/                 # API 接口文档
    ├── design/              # 设计文档
    └── deployment/          # 部署文档
```

## 核心数据实体

### 宿舍表 (Dormitory)
- dorm_id: 宿舍ID
- dorm_number: 宿舍号
- floor: 楼层
- capacity: 床位数

### 学生表 (Student)
- student_id: 学号
- name: 姓名
- class: 班级
- dorm_id: 宿舍ID

### 扣分记录表 (Deduction)
- deduction_id: 记录ID
- student_id: 学号
- date: 日期
- deduction_item: 扣分项
- points: 扣分数
- remarks: 备注

### 扣分规则表 (DeductionRule) - 可扩展
- rule_id: 规则ID
- category: 类别（内务卫生/纪律/安全）
- item_name: 扣分项名称
- points: 默认分值
- is_active: 是否启用

## 用户角色与权限

### 1. 宿舍管理员（管理员）

**PC 端网页管理后台**：
- 录入扣分记录
- 管理扣分规则（增删改查）
- 管理学生信息
- 管理宿舍信息
- 查看所有统计结果
- 导出数据报表
- 系统设置

**微信小程序**：
- 查看所有统计结果
- 查看学生/班级/宿舍扣分情况

### 2. 学生

**微信小程序**（仅查看）：
- 查看个人扣分记录
- 查看个人统计数据
- 查看个人排名

### 3. 班主任

**PC 端网页管理后台**：
- 录入本班学生扣分记录
- 查看班级扣分情况
- 查看班级统计数据
- 管理本班学生信息
- 导出班级报表

**微信小程序**：
- 查看班级扣分情况
- 查看班级统计数据
- 查看班级学生个人扣分记录

## 扣分规则分类

### 内务卫生（1-2分/项）
被子叠放不合格、铺面床单不平整、床面摆放杂物、值日卫生不合格、物品摆放不整齐、地面不干净、未清理垃圾、座椅未归位、就餐位置不对等

### 纪律（2-5分/项）
未按时就寝/回宿舍、未经批准进宿舍、洗漱超时、聚众起哄、串宿、熄灯后聊天、宿舍吃零食、不服从管理、打架斗殴、携带违禁品（烟酒、扑克牌、哑铃、相机、手机）、损坏公物等

### 安全（1-5分/项）
未按时熄灯/关空调、未按时拔电蚊香、携带管制刀具、携带打火机/小剪刀等

## 开发规范

### 命名规范
- Java 类名使用 PascalCase：`DormitoryController`
- Java 方法名使用 camelCase：`getStudentById`
- 数据库表名使用 snake_case：`deduction_record`
- 数据库字段名使用 snake_case：`student_id`

### API 设计
- RESTful 风格
- 统一返回格式：`{ code, message, data }`
- 使用 HTTP 状态码表示请求状态
- 接口路径命名：`/api/v1/{资源}`

### 安全要求
- 敏感数据加密存储
- 防止 SQL 注入（使用参数化查询）
- 基于 RBAC 的权限控制
- 记录操作日志
- 输入数据校验

### 数据库操作
- 使用数据库迁移脚本管理 schema 变更
- 所有变更必须记录在 `database/migrations/` 目录
- 外键关联使用软删除而非物理删除
- 重要操作使用事务保证数据一致性

### 前端开发

#### PC 端（Vue 3 + TypeScript）
- 页面视图放在 `src/views/` 目录，按功能模块分组
- 可复用组件放在 `src/components/` 目录
- API 请求封装在 `src/api/` 目录，按模块划分
- 路由配置放在 `src/router/` 目录
- 状态管理使用 Pinia，stores 放在 `src/stores/` 目录
- 使用 TypeScript 类型定义，接口类型放在 `src/types/` 目录
- 使用 Element Plus / Ant Design Vue 组件库
- ECharts 图表封装为独立组件

#### 微信小程序（查看端）
- 页面路径与功能对应：pages/ 用于查看统计
- 组件复用：通用 UI 元素放在 components/
- 网络请求封装在 utils/request.js
- 全局样式放在 styles/，页面特定样式放在对应页面目录
- 小程序仅用于查看，不包含数据录入功能

---

## 前端界面设计规范

### 设计理念
为高中宿舍评分管理系统设计一套**小清新风格**的用户界面，体现青春、整洁、温馨、有序的校园宿舍文化氛围，确保功能清晰、操作直观。

**核心目标**：让用户感受到这是一个**有温度、有引导、无压迫感**的成长型管理系统，而非冷冰冰的"扣分工具"。

### 1. 色彩体系

#### 主色调
- **青瓷绿（#88C9A1）** - 象征青春活力与秩序感
  - 用于：主按钮、链接、重要信息强调、选中状态

#### 辅助色
- **暖米白（#F9F6F0）** - 背景底色，营造温馨感
  - 用于：页面背景、卡片背景
- **浅灰蓝（#E6F2F8）** - 信息卡片底色
  - 用于：次要信息区域、次级卡片
- **柔和橙（#FFB347）** - 强调操作按钮
  - 用于："提交扣分"等操作按钮、警告提示

#### 禁用色（避免使用）
- ❌ 红色（易联想到"扣分惩罚"）- 改用中性灰色 + 文字说明
- ❌ 深黑（过于沉重）
- ❌ 荧光色（不协调）

#### 文本颜色
- 主要文本：#333333
- 次要文本：#666666
- 辅助说明：#888888
- 占位符文本：#AAAAAA

### 2. 字体规范

#### 字体族
- **中文**：系统默认字体
  - iOS: PingFang SC
  - Android: HarmonyOS Sans
- **英文/数字**：SF Pro Display 或 Roboto

#### 字号层级
- **大标题**：20px（加粗，font-weight: 600）
- **页面标题**：18px（加粗，font-weight: 600）
- **正文**：15px（常规，font-weight: 400）
- **辅助说明**：13px（常规，font-weight: 400）
- **次要信息**：12px（浅灰色 #888888）

#### 行高
- 标题：1.3
- 正文：1.5
- 辅助说明：1.4

### 3. 图形语言

#### 图标风格
- **线性图标（Line Icons）**
  - 描边宽度：2px
  - 端点样式：圆角（round cap）
  - 转角样式：圆角（round join）
  - 颜色：与文本颜色一致，或使用青瓷绿

#### 插图风格
- **扁平化手绘风**（Flat Illustration with subtle sketch texture）
- **主题元素**：
  - 书本、床铺、绿植
  - 星星、徽章、房屋轮廓
- **禁用风格**：
  - ❌ 拟物化设计
  - ❌ 3D 渲染
  - ❌ 卡通人物

#### 圆角规范
- **卡片容器**：12px
- **按钮**：24px（胶囊形，pill shape）
- **输入框**：8px
- **头像/图标**：50%（圆形）
- **标签/徽章**：6px

### 4. 布局与留白

#### 栅格系统
- 采用 **8px 基准网格**
- 标准间距：8 / 16 / 24 / 32 / 48px

#### 内边距
- **页面左右内边距**：≥ 16px（推荐 20px）
- **卡片内边距**：16px
- **按钮内边距**：水平 24px，垂直 12px

#### 外边距
- **卡片间距**：16px
- **区块间距**：24px
- **页面底部留白**：≥ 32px

#### 阴影规范
- **极轻微阴影**：`box-shadow: 0 2px 8px rgba(0,0,0,0.06)`
- **优先使用边框分隔**，而非阴影
- 边框：`1px solid rgba(0,0,0,0.08)`

### 5. 关键页面组件设计

#### 首页（Dashboard）

**布局结构**：
```
┌─────────────────────────────┐
│     今日宿舍评分概览          │  ← 页面标题
├─────────────────────────────┤
│  ┌───────────────────────┐  │
│  │  本宿舍今日得分        │  │  ← 柔和渐变卡片
│  │  95  🏆               │  │  ← 大号字体 + 徽章图标
│  │  继续保持！            │  │
│  └───────────────────────┘  │
│  ┌───────────────────────┐  │
│  │  班级排名              │  │
│  │  ████████░░  8/30     │  │  ← 进度条式（非竞争性）
│  └───────────────────────┘  │
│  ┌───────────────────────┐  │
│  │  温馨提示              │  │
│  │  今日无扣分记录        │  │
│  └───────────────────────┘  │
└─────────────────────────────┘
```

**样式细节**：
- 背景：浅米白（#F9F6F0）
- 可叠加极淡的几何纹理（透明度 ≤ 5%）
- 卡片背景：白色或浅灰蓝（#E6F2F8）
- 卡片圆角：12px

#### 扣分录入页

**学生选择**：
- 卡片式列表
- 布局：头像（左）+ 姓名 + 床号（右）
- 选中状态：青瓷绿边框（2px）+ 浅色背景
- 头像尺寸：48x48px，圆形

**扣分项分类标签**：
```
┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│ 内务卫生     │ │   纪律       │ │   安全       │
│ #88C9A1     │ │ #FFB347     │ │ #E6F2F8     │
└─────────────┘ └─────────────┘ └─────────────┘
```

- 内务卫生 → 青瓷绿标签（#88C9A1）
- 纪律 → 柔和橙标签（#FFB347）
- 安全 → 浅灰蓝标签（#E6F2F8）
- 标签圆角：6px
- 内边距：8px 16px

**备注输入框**：
- 圆角矩形（8px）
- placeholder："请简要说明情况..."
- 边框：1px solid rgba(0,0,0,0.12)
- 聚焦时边框变为青瓷绿

#### 个人扣分明细页

**时间轴布局**：
```
┌─────────────────────────────────┐
│  2024-01-15                      │  ← 日期分组标题
│  ●─────────────────────────     │
│  │  ┌──────────────────────┐    │
│  │  │ 被子叠放不合格       │    │  ← 扣分项（带颜色点）
│  │  │ -2分                 │    │
│  │  │ 备注：未按要求折叠    │    │
│  │  │              [申诉]   │    │  ← 文字按钮
│  └──┴──────────────────────┘    │
│                                  │
│  2024-01-14                      │
│  ●─────────────────────────     │
│  │  ┌──────────────────────┐    │
│  │  │ 地面不干净           │    │
│  │  │ -1分                 │    │
│  └──┴──────────────────────┘    │
└─────────────────────────────────┘
```

**样式细节**：
- 时间轴线：浅灰色（#CCCCCC），1px
- 记录卡片：浅色背景，圆角 8px
- 扣分项前缀：对应类别的颜色小圆点
  - 内务卫生：青瓷绿
  - 纪律：柔和橙
  - 安全：浅灰蓝
- 申诉按钮：文字按钮（非填充），青瓷绿色

#### 统计图表页

**图表类型**：
- 使用**简约折线图/柱状图**（ECharts 小程序版）
- 配色：主色青瓷绿（#88C9A1）+ 辅助浅灰蓝（#E6F2F8）
- 禁用复杂动画，仅允许淡入效果（duration: 300ms）

**图表配置**：
```javascript
{
  animation: true,
  animationDuration: 300,
  animationEasing: 'cubicOut',
  color: ['#88C9A1', '#E6F2F8', '#FFB347']
}
```

### 6. 交互细节

#### 加载状态
- **样式**：青瓷绿脉冲圆点动画
- **实现**：3 个圆点，依次放大缩小
- **禁用**：旋转圈（Spinner）

**CSS 动画示例**：
```css
@keyframes pulse {
  0%, 100% { opacity: 0.4; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

.loading-dot {
  animation: pulse 1.4s ease-in-out infinite;
}
```

#### 成功反馈
- **轻弹 Toast** 提示
- 文案示例："评分已提交 ✅"、"保存成功 ✅"
- 背景：半透明白色（rgba(255,255,255,0.95)）
- 持续时间：2秒
- 位置：页面中上部

#### 空状态
- **手绘风格"空宿舍"插图**
- **温馨文案**：
  - "暂无记录，继续保持好习惯！"
  - "今日表现优秀，继续保持！"
  - "还没有数据哦~"
- 插图颜色：浅灰色调

#### 按钮反馈
- **点击效果**：
  - 轻微缩放：`transform: scale(0.98)`
  - 青瓷绿波纹扩散（可选）
- **过渡动画**：
  - duration: 150ms
  - easing: ease-out

#### 列表项交互
- **点击效果**：背景色变浅（opacity: 0.8）
- **滑动操作**：左滑显示删除/申诉按钮（如需要）

### 7. 响应式设计

#### PC 端断点
- **桌面**：≥ 1024px
- **平板**：768px - 1023px
- **小屏**：< 768px

#### 微信小程序适配
- 基于 rpx 单位（750rpx = 屏幕宽度）
- 安全区域适配：底部留出 home indicator 区域
- 横屏模式：不强制支持，可禁用

### 8. CSS 变量定义

#### 全局样式变量
```css
:root {
  /* 主色调 */
  --color-primary: #88C9A1;
  --color-primary-light: #A8DDBB;
  --color-primary-dark: #6FB087;

  /* 辅助色 */
  --color-bg: #F9F6F0;
  --color-card-bg: #E6F2F8;
  --color-accent: #FFB347;

  /* 文本颜色 */
  --color-text-primary: #333333;
  --color-text-secondary: #666666;
  --color-text-tertiary: #888888;
  --color-text-placeholder: #AAAAAA;

  /* 间距 */
  --spacing-xs: 8px;
  --spacing-sm: 16px;
  --spacing-md: 24px;
  --spacing-lg: 32px;
  --spacing-xl: 48px;

  /* 圆角 */
  --radius-sm: 6px;
  --radius-md: 8px;
  --radius-lg: 12px;
  --radius-pill: 24px;

  /* 阴影 */
  --shadow-sm: 0 2px 8px rgba(0,0,0,0.06);
  --shadow-md: 0 4px 12px rgba(0,0,0,0.08);

  /* 过渡 */
  --transition-fast: 150ms ease-out;
  --transition-normal: 300ms cubic-out;
}
```

### 9. 禁忌事项（Must Avoid）

- ❌ 使用红色表示扣分（改用中性灰色 + 文字说明）
- ❌ 过度游戏化设计（如积分、等级、排行榜）
- ❌ 密集信息堆砌（每屏核心信息 ≤ 3 项）
- ❌ 深色模式（本系统仅支持浅色主题）
- ❌ 商业广告感（避免"VIP""限时"等词汇）
- ❌ 复杂动画（仅允许淡入、轻微缩放）
- ❌ 过于鲜艳刺眼的颜色
- ❌ 生硬的直角设计（使用圆角柔和化）

### 10. 设计交付要求

#### 设计稿
- 提供完整设计稿（推荐 Figma / Sketch）
- 包含所有状态：正常、悬停、禁用、加载、错误

#### 资源导出
- 图标：1x / 2x / 3x PNG（或 SVG）
- 插图：2x / 3x PNG（支持 WebP 更佳）
- 照片/头像：@2x，JPEG 格式

#### 文档输出
- CSS 变量定义文件
- 组件使用说明文档
- 交互动效参数（duration, easing, delay）
- 字体文件（如使用自定义字体）

### 11. 可访问性（Accessibility）

#### 色彩对比度
- 文本与背景对比度 ≥ 4.5:1（WCAG AA 标准）
- 大文本（≥ 18px）对比度 ≥ 3:1

#### 交互元素
- 按钮最小点击区域：44x44px（移动端）
- 链接下划线：仅在悬停时显示（可选）
- 焦点状态：明显的焦点环（2px 青瓷绿边框）

#### 语义化
- 使用语义化 HTML 标签
- 图片提供 alt 文本
- 表单元素关联 label

### 12. 性能优化

#### 图片优化
- 使用 WebP 格式（降级到 JPEG/PNG）
- 响应式图片（srcset）
- 懒加载（长列表中的图片）

#### 代码优化
- 按需引入组件库
- Tree-shaking 去除未使用代码
- CSS 提取和压缩
- 首屏渲染优化（关键 CSS 内联）

#### 加载优化
- 骨架屏（Skeleton Screen）
- 渐进式加载
- 预加载关键资源

## 开发验证规范

### 重要：每次修改后必须验证

**这是一个新项目，不需要考虑兼容性和历史数据问题。**

每次修改代码后，必须运行相应的验证命令确保项目可运行：

#### 后端代码修改后
```bash
# 每次修改 Java 代码后，必须执行（在 backend 目录下）
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
mvn clean package -DskipTests

# 验证应用能否成功启动（超时 20 秒）
timeout 20 java -jar target/harmony-dorm-backend-1.0.0.jar

# 检查启动日志中是否有以下成功标识：
# - "Started HarmonyDormApplication"
# - "Tomcat started on port 8080"
# 如果编译或启动失败，自动修复错误并重新执行，直到成功
```

**启动验证要点**：
- ✅ 必须看到 `Started HarmonyDormApplication in X.XXX seconds`
- ✅ 必须看到 `Tomcat started on port 8080 (http) with context path '/api/v1'`
- ❌ 不应该有 `Exception` 或 `Error` 输出

**常见错误及修复方法**：

1. **JAVA_HOME 版本不匹配**
   ```bash
   # 错误示例：无效的标记: --release
   # 解决方案：设置正确的 JAVA_HOME
   export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
   ```

2. **Spring Data JPA 查询方法错误**
   ```bash
   # 错误示例：Unable to locate Attribute with the given name [class]
   # 原因：使用 Java 保留字作为属性名（如 class_）
   # 解决方案：在 Repository 中使用 @Query 注解显式指定 JPQL 查询
   @Query("SELECT s FROM Student s WHERE s.class_ = :class_")
   List<Student> findByClass_(@Param("class_") String class_);
   ```

3. **依赖缺失**
   ```bash
   # 解决方案：添加缺失的依赖到 pom.xml，然后重新编译
   mvn clean package -DskipTests
   ```

4. **编译错误**
   ```bash
   # 查看详细错误信息
   mvn clean compile -X

   # 根据错误提示修复：
   # - 类型不匹配：检查实体类和 DTO 的类型定义
   # - 导入缺失：添加缺失的 import 语句
   # - 语法错误：修复代码语法问题
   ```

**自动修复流程**：
1. 运行验证命令（编译 + 启动测试）
2. 如果有错误，分析错误日志并修复代码
3. 重新编译：`mvn clean package -DskipTests`
4. 重新验证启动：`timeout 20 java -jar target/harmony-dorm-backend-1.0.0.jar`
5. 重复步骤 2-4 直到验证通过
6. 验证通过后才能提交代码或继续下一步开发

#### PC 端前端代码修改后
```bash
# 每次修改 Vue/TypeScript 代码后，必须执行
cd frontend/web-admin
npm run build

# 如果构建失败，自动修复错误：
# - TypeScript 类型错误：修复类型定义
# - ESLint 错误：运行 npm run lint 自动修复
# - 依赖缺失：npm install 安装依赖
```

#### 微信小程序代码修改后
```bash
# 每次修改小程序代码后
# 在微信开发者工具中点击"编译"按钮
# 确保没有编译错误
```

### 自动修复流程
1. 运行验证命令
2. 如果有错误，根据错误提示修复代码
3. 重新运行验证命令
4. 重复直到验证通过
5. 验证通过后才能提交代码或继续下一步开发

### 验证检查清单
- [ ] **后端**：
  - [ ] `export JAVA_HOME=/usr/lib/jvm/java-17-openjdk` 环境变量设置
  - [ ] `mvn clean package -DskipTests` 编译成功
  - [ ] `timeout 20 java -jar target/harmony-dorm-backend-1.0.0.jar` 启动成功
  - [ ] 启动日志包含 `Started HarmonyDormApplication`
  - [ ] 启动日志包含 `Tomcat started on port 8080`
  - [ ] 无 `Exception` 或 `Error` 输出
- [ ] **PC 端**：`npm run build` 成功
- [ ] **小程序**：微信开发者工具编译成功
- [ ] **功能测试**：核心功能正常工作
- [ ] **日志检查**：无控制台错误或警告

## 常用命令

### 后端开发
```bash
# 编译项目
mvn clean compile

# 运行测试
mvn test

# 运行单个测试
mvn test -Dtest=StudentServiceTest

# 打包项目
mvn clean package

# 运行应用
java -jar target/harmonydorm-backend.jar
```

### 数据库
```bash
# 执行迁移脚本
psql -U username -d harmonydorm -f database/migrations/001_init_schema.sql
```

### PC 端开发（Vue 3 + Vite）
```bash
# 进入 PC 端目录
cd frontend/web-admin

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产构建
npm run preview

# 类型检查
npm run type-check

# 代码检查
npm run lint
```

### 微信小程序开发
```bash
# 使用微信开发者工具打开 frontend/miniprogram 目录
# 点击"编译"按钮即可预览
```

## 关键技术点

1. **数据实时同步**: 使用 WebSocket 实现扣分记录实时更新
2. **数据可视化**: 使用 ECharts 展示扣分统计图表
3. **权限控制**: 基于 Spring Security 实现 RBAC
4. **数据导出**: 支持导出 Excel 格式的统计数据

## 注意事项

### 新项目说明
**这是一个全新的项目，不需要考虑以下问题：**
- ❌ 不需要考虑向后兼容性
- ❌ 不需要考虑历史数据迁移
- ❌ 不需要维护旧版本 API
- ❌ 不需要支持旧版浏览器/设备

**可以直接使用：**
- ✅ 最新的技术栈和语法
- ✅ 最佳实践和设计模式
- ✅ 简洁清晰的代码结构
- ✅ 统一的代码风格

### 业务规则
- 扣分规则必须可配置，支持管理员动态增删改
- 扣分累计计算，多次违规按次数累加
- 备注字段用于记录具体违规情况
- 数据库字段设计需考虑扣分规则的可扩展性

### 开发规范
- 每次修改代码后必须运行验证命令（见"开发验证规范"）
- 遵循 RESTful API 设计原则
- 使用 TypeScript 类型定义，避免 any 类型
- 组件和函数保持单一职责
- 代码审查前确保所有测试通过
