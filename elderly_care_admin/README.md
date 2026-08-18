# 智慧养老后台管理系统（Vue3）

基于 Vue3 + Vite + Element Plus + Pinia + Vue Router + ECharts 开发的后台管理系统。

## 项目结构

```
elderly_care_admin/
├── src/
│   ├── api/              # 接口封装
│   ├── components/       # 公共组件
│   ├── router/           # 路由配置
│   ├── store/            # Pinia 状态管理
│   ├── utils/            # 工具函数
│   ├── views/            # 页面视图
│   │   ├── login/        # 登录页
│   │   ├── layout/       # 布局组件
│   │   ├── institution/  # 机构端页面
│   │   ├── operation/    # 运营端页面
│   │   └── center/       # 机构中心端页面
│   ├── App.vue
│   ├── main.js
│   └── style.css
├── scripts/              # 页面生成脚本
├── index.html
├── package.json
└── vite.config.js
```

## 技术栈

- Vue 3.5
- Vite 8
- Element Plus 2.9
- Vue Router 4
- Pinia 3
- Axios
- ECharts 5

## 后端接口

对接 `elderly_care_backend` Spring Boot 项目，基础地址：`http://localhost:8080/api`

Vite 开发服务器已配置代理：
```js
proxy: {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}
```

## 运行

```bash
npm install
npm run dev
```

默认访问：`http://localhost:5173`

## 登录角色

- 机构端
- 运营端
- 机构中心端

演示账号可任意输入。

## 功能模块

### 机构端
老人档案、入住/退住、床位与房间、护理管理、用药管理、外出管理、健康监测、膳食管理、费用管理、员工与排班、巡检/查房、事件/审批。

### 运营端
租户管理、机构管理、平台运营数据、财务管理、套餐管理、系统配置、公告与帮助、数据监控。

### 机构中心端
集团标准库、人员资质、统一排班、集中采购、集团报表、质量督导。
