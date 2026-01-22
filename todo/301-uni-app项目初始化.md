# 任务 301: uni-app 项目初始化与基础配置

## 任务目标
将现有的原生微信小程序重构为基于 uni-app + Vue 3 的跨平台小程序，完成项目初始化和基础配置。

## 当前状态
- 现有原生小程序位于: `/data/harmonydorm/frontend/miniprogram/`
- PC 端 web-admin 已有完整的 TypeScript 类型定义和 API 封装

## 步骤

### 1. 创建 uni-app 项目

使用官方推荐的 Vue 3 + Vite 方式创建项目:

```bash
# 在 frontend 目录下创建新的 uni-app 项目
cd /data/harmonydorm/frontend
npx degit dcloudio/uni-preset-vue#vite-ts miniprogram-uni
cd miniprogram-uni
npm install
```

### 2. 安装依赖

```bash
cd /data/harmonydorm/frontend/miniprogram-uni
npm install pinia
```

### 3. 配置文件结构

创建以下目录结构:
```
frontend/miniprogram-uni/
├── src/
│   ├── pages/              # 页面
│   ├── components/         # 公共组件
│   ├── api/               # API 封装
│   ├── stores/            # Pinia 状态管理
│   ├── utils/             # 工具函数
│   ├── types/             # TypeScript 类型
│   ├── styles/            # 全局样式
│   ├── static/            # 静态资源
│   ├── App.vue            # 根组件
│   ├── main.ts            # 入口文件
│   └── manifest.json      # 应用配置
├── package.json
├── vite.config.ts
├── tsconfig.json
└── pages.json             # 页面路由配置
```

### 4. 配置 pages.json (页面路由)

参考现有 `miniprogram/app.json`:
- 首页: pages/index/index
- 统计页: pages/statistics/statistics
- 个人页: pages/profile/profile
- 班级统计页: pages/class/class (不在 TabBar)

### 5. 配置 TabBar

保持与原生小程序相同的 TabBar 结构:
- 首页
- 统计
- 我的

### 6. 配置全局样式和 CSS 变量

根据设计规范创建:
- `src/styles/variables.scss` - CSS 变量定义
- `src/styles/global.scss` - 全局样式

### 7. 配置环境变量

创建环境变量文件:
- `.env.development` - 开发环境
- `.env.production` - 生产环境

## 验证清单

- [ ] 项目创建成功
- [ ] 依赖安装完成 (npm install 成功)
- [ ] pages.json 配置正确
- [ ] TabBar 显示正常
- [ ] 全局样式生效
- [ ] 可以运行到微信小程序开发者工具 (`npm run dev:mp-weixin`)

## 注意事项

1. **类型复用**: 从 `web-admin/src/types/index.ts` 复制类型定义到新项目
2. **API 配置**: 确保请求的基础 URL 配置正确
3. **图标资源**: 复制原生小程序的 TabBar 图标到新项目
4. **样式一致性**: 保持与设计规范一致的 CSS 变量

## 下一步

完成本任务后，进入任务 302: 页面与组件重构
