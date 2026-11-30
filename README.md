<p align="center">
  <img width="128" height="128" alt="logo" src="https://github.com/user-attachments/assets/91f7ee6a-df06-4578-a163-04a83d5245e7" />

</p>

<h1 align="center">🌐 个人网站 · Personal Website</h1>


  基于 Spring Boot + Vue2 搭建的在线个人网站，用于展示个人信息、作品集、博客文章与联系方式。
</p>

<p align="center">
  <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen" alt="Spring Boot"></a>
  <a href="https://v2.vuejs.org/"><img src="https://img.shields.io/badge/Vue-2.x-42b883" alt="Vue"></a>
  <a href="https://github.com/videoqwg?tab=repositories" alt="License"></a>
</p>

<p align="center">
  <a href="http://huangw.top">🌐 在线访问</a> ·
  <a href="https://github.com/videoqwg/web_vue/issues">🐛 问题反馈</a> ·
  <a href="#-快速开始">🚀 快速开始</a>
</p>

---

## 📸 项目截图

<p align="center">
  <img width="1865" height="929" alt="捕获" width="800" src="https://github.com/user-attachments/assets/3398a951-0a43-400b-88a1-0dbddd158639" />

</p>


---

## ✨ 功能特性

- [x] 账号登录、注册
- [x] 个人主页：头像、简介、社交链接
- [x] 项目展示：项目列表、项目跳转
- [x] 简历展示：简历详情、简历下载
- [x] 聊天室：个人聊天、群组聊天、好友/群组添加、删除、好友/群组展示
- [x] 后台管理：用户增删改查、图片上传
- [x] 响应式布局：适配桌面端与移动端

---

## 🧱 技术栈

### 前端

| 技术 | 说明 |
| --- | --- |
| Vue 2 | 前端框架 |
| Ruoyi Vue | 模板框架 |
| Vue Router | 路由管理 |
| Vuex | 状态管理 |
| Axios | HTTP 请求 |
| Element UI / Vuetify | UI 组件库 |
| Webpack / Vue CLI | 构建工具 |

> 注意：Vue 2 已停止官方维护，本项目基于既有技术栈运行。新项目建议评估 Vue 3。

### 后端

| 技术 | 说明 |
| --- | --- |
| Spring Boot | 后端框架 |
| Ruoyi Spring | 模板框架 |
| Spring Web | RESTful API |
| Spring Security / JWT | 登录鉴权 |
| MyBatis / MyBatis-Plus / JPA | 数据访问 |
| MySQL | 数据库 |
| Redis | 缓存/会话 |
| Rabbitmq | 信息管理及传递 |

---

## 📁 目录结构

```text
personal-website/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── mapper/
│   ├── pom.xml
│   └── README.md
├── frontend/                # Vue2 前端
│   ├── src/
│   │   ├── api/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── router/
│   │   ├── store/
│   │   └── views/
│   ├── public/
│   ├── package.json
│   └── vue.config.js
├── docs/
│   └── images/              # README 截图等图片
├── LICENSE
└── README.md
```

---

## ✅ 环境要求

- JDK 8 / 11
- Maven 3.6+
- Node.js 14+ / 16+
- npm 6+ 或 yarn
- MySQL 5.7+ / 8.0+

---

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/<你的用户名>/<仓库名>.git
cd <仓库名>
```

### 2. 初始化数据库

创建数据库并导入 SQL：

```sql
CREATE DATABASE personal_website DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

```bash
mysql -u root -p personal_website < docs/sql/init.sql
```

### 3. 启动后端

修改 `backend/src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_website?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: <数据库用户名>
    password: <数据库密码>
```

启动：

```bash
cd backend
mvn spring-boot:run
```

默认后端地址：`http://localhost:8080`

### 4. 启动前端

```bash
cd frontend
npm install
npm run serve
```

默认前端地址：`http://localhost:8081` 或终端提示地址。

如需修改后端接口地址，请调整 `frontend/.env.development` 或 `frontend/src/api/request.js` 中的 `baseURL`。

---

## ⚙️ 配置说明

| 配置项 | 位置 | 说明 |
| --- | --- | --- |
| 数据库连接 | `backend/src/main/resources/application.yml` | MySQL 地址、用户名、密码 |
| 服务端口 | `application.yml` 中 `server.port` | 后端端口，默认 8080 |
| 文件上传目录 | `application.yml` 中自定义配置 | 头像/文章图片存储路径 |
| 前端 API 地址 | `frontend/.env.*` 或 `src/api/request.js` | 后端接口基础地址 |
| 路由模式 | `frontend/src/router/index.js` | hash / history 模式 |

> 请勿将真实数据库密码、密钥、Token 提交到公开仓库。生产环境建议使用环境变量或配置中心。

---

## 📦 构建与部署

### 前端构建

```bash
cd frontend
npm run build
```

构建产物位于 `frontend/dist/`。

### 后端打包

```bash
cd backend
mvn clean package -DskipTests
```

产物位于 `backend/target/*.jar`。

### 运行后端

```bash
java -jar backend/target/<项目名>.jar --spring.profiles.active=prod
```

### Nginx 部署示例

```nginx
server {
    listen 80;
    server_name <你的域名>;

    root /var/www/personal-website/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

---

## 🔌 API 说明

后端接口统一以 `/api` 开头，示例：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/profile` | 获取个人信息 |
| GET | `/api/projects` | 获取作品集列表 |
| GET | `/api/articles` | 获取文章列表 |
| GET | `/api/articles/{id}` | 获取文章详情 |
| POST | `/api/admin/login` | 后台登录 |

> 更完整的接口文档可放在 `docs/api.md`，或使用 Swagger/OpenAPI 生成。

---

## 🧪 测试

```bash
# 后端测试
cd backend
mvn test

# 前端测试（如已配置）
cd frontend
npm run test:unit
```

---

## ❓ 常见问题

### 1. 前端请求后端出现跨域错误？

开发环境可在后端配置 CORS，或在前端 `vue.config.js` 中配置代理：

```js
devServer: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### 2. 刷新页面 404？

使用 Vue Router history 模式时，Nginx 需配置：

```nginx
location / {
    try_files $uri $uri/ /index.html;
}
```

### 3. 图片上传后无法访问？

请检查后端静态资源映射、上传目录权限以及 Nginx 静态资源代理配置。

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request。

1. Fork 本仓库
2. 创建分支：`git checkout -b feature/your-feature`
3. 提交修改：`git commit -m "feat: add your feature"`
4. 推送分支：`git push origin feature/your-feature`
5. 提交 Pull Request

---

## 📄 License

本项目基于 [MIT License](LICENSE) 开源。

```text
Copyright (c) 2024-2026 <你的名字或组织名>
```

> 如使用其他许可证，请替换为对应许可证文本，并同步修改上方徽章。

---

## ©️ Copyright

Copyright (c) 2024-2026 <你的名字或组织名>. All rights reserved.

本项目中的代码、文字、图片等素材，除特别注明外，版权归作者所有。  
README 中使用的第三方图片、图标或截图，其版权归原作者所有；如有引用，请注明来源与许可协议。

---

<p align="center">
  如果这个项目对你有帮助，欢迎点一个 ⭐ Star 支持一下！
</p>

<p align="center">
  <a href="https://github.com/<你的用户名>">GitHub</a> ·
  <a href="mailto:<your-email@example.com>">邮箱</a> ·
  <a href="https://<你的域名>">网站</a>
</p>
