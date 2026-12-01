# 体检预约前端 · tijian1

面向体检 / 就医场景的移动端页面应用，Vue 3 + Vite 构建，UI 使用 Element Plus。

## 功能概览

| 模块 | 页面 |
| --- | --- |
| 账号 | 登录 `Login.vue`、注册 `Reg.vue` |
| 首页 | 首页 `His.vue`：金刚区入口、推荐医生、健康报告入口 |
| 就医 | 医院列表 `Hospital.vue`、体检套餐 `SetMeal.vue` |
| 预约 | 选择日期 `SelectDate.vue` → 确认订单 `ConfirmOrder.vue` → 结果页 `Result.vue` |
| 记录 | 预约记录 `AppointmentList.vue`、报告列表 `ReportList.vue`、报告详情 `Report.vue` |
| 个人 | 个人中心 `Center.vue` |

## 技术要点

- **路由**：`vue-router` 嵌套路由，`/home` 作为父路由挂载业务子页面，`/login`、`/reg` 为独立页面；页面组件全部懒加载
- **布局复用**：`Header.vue` / `Footer.vue` / `Menu.vue` 抽成公共组件，切换页面只替换内容区
- **别名**：`@` → `src`（见 `vite.config.js`）
- **资源**：图片按业务命名放在 `src/img`，由 Vite 构建时处理

## 目录结构

```
tijian1/
├── public/            # 静态资源（favicon）
├── src/
│   ├── component/     # Header / Footer / Menu 公共组件
│   ├── img/           # 页面图片资源
│   ├── page/          # 各业务页面
│   ├── App.vue
│   ├── main.js        # 应用入口，注册 Element Plus 与路由
│   └── router.js      # 路由表
├── index.html
├── package.json
└── vite.config.js
```

## 运行

```bash
npm install
npm run dev       # 本地开发
npm run build     # 生产构建
npm run preview   # 预览构建结果
```

> 环境要求：Node.js `^22.18.0 || >=24.12.0`（见 `package.json` 的 `engines` 字段）。

## 说明

当前为纯前端实现，页面数据以本地静态数据为主。接入后端时，把各页面内的数据来源替换为接口请求即可，路由与组件结构无需改动。

---

## Recommended IDE Setup

[VS Code](https://code.visualstudio.com/) + [Vue (Official)](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur).

## Recommended Browser Setup

- Chromium-based browsers (Chrome, Edge, Brave, etc.):
  - [Vue.js devtools](https://chromewebstore.google.com/detail/vuejs-devtools/nhdogjmejiglipccpnnnanhbledajbpd)
  - [Turn on Custom Object Formatter in Chrome DevTools](http://bit.ly/object-formatters)
- Firefox:
  - [Vue.js devtools](https://addons.mozilla.org/en-US/firefox/addon/vue-js-devtools/)
  - [Turn on Custom Object Formatter in Firefox DevTools](https://fxdx.dev/firefox-devtools-custom-object-formatters/)

## Customize configuration

See [Vite Configuration Reference](https://vite.dev/config/).
