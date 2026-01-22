# 和谐宿舍 - 微信小程序 (uni-app + Vue 3)

基于 uni-app + Vue 3 + TypeScript 重构的微信小程序版本。

## 技术栈

- **框架**: uni-app 3.x + Vue 3 Composition API
- **语言**: TypeScript
- **状态管理**: Pinia
- **构建工具**: Vite 4.x
- **样式**: SCSS

## 项目结构

```
miniprogram-uni/
├── src/
│   ├── pages/              # 页面
│   │   ├── index/          # 首页
│   │   ├── statistics/     # 统计页
│   │   ├── profile/        # 个人页
│   │   └── class/          # 班级统计页
│   ├── components/         # 公共组件
│   │   ├── stat-card/      # 统计卡片组件
│   │   └── record-list/    # 记录列表组件
│   ├── api/               # API 封装
│   ├── stores/            # Pinia 状态管理
│   ├── utils/             # 工具函数
│   ├── types/             # TypeScript 类型
│   ├── styles/            # 全局样式
│   ├── static/            # 静态资源
│   ├── App.vue            # 根组件
│   ├── main.ts            # 入口文件
│   ├── manifest.json      # 应用配置
│   └── pages.json         # 页面路由配置
├── .env.development       # 开发环境变量
├── .env.production        # 生产环境变量
├── package.json
├── vite.config.ts
└── tsconfig.json
```

## 开发指南

### 安装依赖

```bash
npm install
```

### 开发模式 (微信小程序)

```bash
npm run dev:mp-weixin
```

使用微信开发者工具打开 `dist/dev/mp-weixin` 目录。

### 生产构建

```bash
npm run build:mp-weixin
```

### 类型检查

```bash
npm run type-check
```

### 代码格式化

```bash
npm run format
```

## 功能特性

### 页面功能

#### 首页 (pages/index/index)
- 用户信息展示
- 统计数据展示 (总扣分、记录数)
- 最近 5 条扣分记录
- 支持下拉刷新

#### 统计页 (pages/statistics/statistics)
- 时间范围选择 (本周/本月/本学期)
- 分类统计展示 (内务卫生/纪律/安全)
- 进度条可视化
- 支持下拉刷新

#### 个人页 (pages/profile/profile)
- 个人信息卡片
- 扣分记录时间轴列表
- 退出登录功能

#### 班级统计页 (pages/class/class)
- 班级统计卡片
- 学生排名列表
- 权限控制 (仅班主任和管理员)

### 组件

#### stat-card (统计卡片)
可复用的统计卡片组件。

**Props:**
- `label`: 标签文本
- `value`: 数值
- `unit`: 单位 (可选)
- `color`: 数值颜色 (可选)
- `bgColor`: 背景颜色 (可选)

#### record-list (记录列表)
扣分记录列表组件。

**Props:**
- `records`: 记录数组
- `showEmpty`: 是否显示空状态 (默认 true)

**Events:**
- `tap`: 点击记录事件

## API 接口

### statisticsApi
- `getOverall()` - 获取总体统计
- `getToday()` - 获取今日统计
- `getStudent(studentId)` - 获取学生统计
- `getClassStatistics(orderBy)` - 获取班级统计列表
- `getClassStatisticsByClass(class_)` - 获取指定班级统计
- `getDormitoryStatistics()` - 获取宿舍统计列表
- `getTrend(startDate, endDate)` - 获取趋势数据

### recordsApi
- `getStudentRecords(studentId, page, size)` - 获取学生扣分记录
- `getTodayRecords()` - 获取今日记录
- `getRecordDetail(recordId)` - 获取记录详情

## 状态管理

### userStore
- `token` - 登录凭证
- `userInfo` - 用户信息
- `isLoggedIn` - 是否已登录
- `isAdmin` - 是否是管理员
- `isTeacher` - 是否是班主任
- `isStudent` - 是否是学生
- `canViewClassStats` - 是否可查看班级统计

### appStore
- `loading` - 加载状态
- `baseUrl` - API 基础 URL

## 设计规范

本项目遵循以下设计规范:

- **主色调**: 青瓷绿 (#88C9A1)
- **辅助色**: 暖米白 (#F9F6F0)、浅灰蓝 (#E6F2F8)、柔和橙 (#FFB347)
- **字体**: 系统默认字体
- **圆角**: 卡片 24rpx、按钮 48rpx
- **间距**: 基于 8rpx 网格系统

详见: `CLAUDE.md` 前端界面设计规范

## 环境变量

### 开发环境 (.env.development)
```
VITE_API_BASE_URL=https://api.harmonydorm.com/api/v1
```

### 生产环境 (.env.production)
```
VITE_API_BASE_URL=https://api.harmonydorm.com/api/v1
```

## 部署

1. 运行生产构建:
```bash
npm run build:mp-weixin
```

2. 使用微信开发者工具打开 `dist/build/mp-weixin` 目录

3. 上传代码到微信小程序后台

4. 提交审核

## 注意事项

1. **图标资源**: TabBar 图标需要放在 `src/static/images/` 目录
2. **登录功能**: 当前需要配合 PC 端登录，返回时携带 token
3. **权限控制**: 班级统计页仅对班主任和管理员开放
4. **网络请求**: 所有请求已统一封装，自动处理 token 和错误

## 与原生小程序对比

### 优势
- ✅ TypeScript 类型安全
- ✅ Vue 3 Composition API
- ✅ Pinia 状态管理
- ✅ 更好的开发体验
- ✅ 代码可维护性提升
- ✅ 潜在跨平台能力 (H5、App)

### 功能保持
- ✅ 所有原有功能保持不变
- ✅ UI/UX 设计保持一致
- ✅ API 接口完全兼容

## 相关文档

- [uni-app 官方文档](https://uniapp.dcloud.net.cn/)
- [Vue 3 官方文档](https://cn.vuejs.org/)
- [Pinia 官方文档](https://pinia.vuejs.org/zh/)
- [TypeScript 官方文档](https://www.typescriptlang.org/)

## License

Copyright © 2024 HarmonyDorm
