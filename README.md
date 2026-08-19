# 智慧养老管理系统（smart_elderly_care）

一套面向养老机构的一体化管理系统，覆盖**机构运营、护工作业、家属探视**三条业务线，包含 1 个后端服务、1 个管理后台、3 个移动端（机构端 / 护工端 / 家属端）。

> 本仓库为**完整版**，五个子项目统一放在 `elderly-care-system/` 目录下。

---

## 一、系统能做什么

| 角色 | 端 | 核心功能 |
|------|----|---------|
| 机构管理员 | 管理后台（Web） | 老人档案、床位、评估、护理级别、收费、投诉、运营报表、审批流 |
| 机构人员 | 机构端（H5） | 日常记录、体征、用药、医疗、洗衣、外出、床位变更、投诉、潜在客户 |
| 护工 | 护工端（H5） | 任务接单、工作台、消息、个人中心 |
| 家属 | 家属端（H5） | 查看关联老人健康档案、服务、消息 |

---

## 二、技术栈

- **后端**：Spring Boot 2.7 / Java 1.8，使用 `jdbcTemplate` 原生 SQL，端口 `8080`，context-path `/api`
- **管理后台**：Vue3 + Vite + Element Plus，端口 `8081`
- **移动端**：uni-app（H5），三个独立项目，原生 tabBar，统一绿系 `#2BB673`
- **数据库**：MySQL（`smart_elderly_care`，root / 123456），全库零外键约束，关联靠字段值

---

## 三、目录结构

```
elderly-care-system/
├── elderly_care_backend/   后端服务（Spring Boot）
├── elderly_care_admin/     管理后台（Vue3 + Vite）
├── elderly_care_app/       机构端（uni-app H5）
├── caregiver_app/          护工端（uni-app H5）
└── family_app/             家属端（uni-app H5）
```

更详细的文件清单与备注见 [`elderly-care-system/项目文件清单.md`](elderly-care-system/项目文件清单.md)。

---

## 四、本地运行

| 服务 | 启动方式 | 地址 |
|------|---------|------|
| 后端 | `elderly_care_backend/launch_backend.py` | http://localhost:8080/api |
| 管理后台 | `npm run dev`（在 `elderly_care_admin`） | http://localhost:8081 |
| 三个移动端 | uni-app H5 构建部署 | H5 访问 |

> 管理后台 `vite.config.js` 已配代理 `server.proxy['/api'].target = http://localhost:8080`，改完需重启前端。

---

## 五、测试账号（密码统一 123456，登录使用**手机号**）

| 角色 | 手机号 | 姓名 |
|------|--------|------|
| 机构端（院长） | `13800000002` | 李明华 |
| 护工端 | `13910001104` | 张大勇 |
| 家属端 | `13810001101` | 王大伟（关联老人 王福田） |
| 家属端 | `13810001102` / `13810001103` | 李小梅 / 张建军 |

---

## 六、说明

- 头像占位图约定：文件名 `m*`=男性老人、`f*`=女性老人、`e*`=员工/护工，见 `elderly-care-system/项目文件清单.md`。
- 接口返回结构不统一（纯数组 / `{records,total}` / 嵌套对象），前端已做兼容。
- 上传文件接口 `POST /api/web/operation/upload`，真实 URL 需带 `/api` 前缀。
