# MiniShop 个人待办清单

前端使用 Vue 3、Vue Router、Element Plus、Axios 和 Vite，连接项目中的 Spring Boot 服务。

## 本地启动

1. 按[项目说明](../readme.md)配置并启动 Spring Boot。默认地址为 `http://localhost:8080`。
2. 使用符合 [package.json](./package.json) 中 `engines` 要求的 Node.js。已用 Node.js 24.22 验证。
3. 在项目根目录运行以下命令。已有依赖时可直接在 `front` 目录运行 `npm run dev`。

```sh
cd front
npm ci
npm run dev
```

打开终端显示的本地地址，通常是 `http://localhost:5173`。本地开发时，[vite.config.js](./vite.config.js) 把 `/api/user/info` 转发到 `http://localhost:8080/user/info`。后端端口变化时，调整代理的 `target`。

## 使用方式

- 在登录页选择「立即注册」。注册成功后会自动填回用户名。
- 登录后点击「新增待办」。勾选左侧圆圈切换完成状态，点击标题查看详情，点击右侧图标编辑或删除。
- 标题和内容都支持模糊查询。同时填写两个条件时，结果需要同时匹配。每页默认 10 条，可以切换到 5、20 或 50 条。
- 在「个人中心」查看账号信息，修改姓名、手机号和性别，或修改密码。修改密码成功后当前标签页会回到登录页。
- 点击「退出登录」清除当前标签页的登录状态。

## 接口与登录状态

[路由守卫](./src/router/index.js) 在进入待办或个人中心前通过 `GET /user/info` 校验登录状态。[请求拦截器](./src/utils/request.js) 从 `sessionStorage` 读取 JWT，并将它放入 `token` 请求头。受保护请求收到 401 时，页面清除登录信息并要求重新登录。其余接口封装在 [api.js](./src/api.js)。

前端不传用户 ID 来选择账号。新增待办时提交标题和内容，ID 由数据库生成。详情接口直接返回单条待办，分页接口返回 `total` 和 `records`。

当前后端的退出接口不会撤销旧 JWT。退出和改密仅清除当前标签页保存的登录凭据，已复制的令牌在到期前仍可能有效。该项目用于本地练习，页面脚本可以读取 `sessionStorage` 中的令牌。

## 构建

在 `front` 目录运行 `npm run build`，生成的静态文件位于 `dist/`。单独部署时，Web 服务器需要把 `/api` 请求去掉前缀后转发到后端，并将前端路由回退到 `index.html`。
