# 智能刷题系统（Smart Practice）

一个 AI 驱动的智能刷题系统：支持导入 Word 文档自动解析题目、随机组卷练习、AI 批改主观题、错题本、学习数据统计等功能。

- 后端：Spring Boot 3 + MyBatis-Plus + MySQL + Redis + JWT + Spring Security
- 前端：Vue 3 + Vite + Element Plus + Pinia + ECharts
- AI：接入 DeepSeek（用于主观题批改 / 答案解析生成）

---

## 目录结构

```
smart-practice/
├── backend/          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/review/   # Java 源码
│       └── resources/         # 配置 + 建表 SQL
├── frontend/         # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
└── README.md
```

---

## 一、环境要求

在另一台电脑上运行，需要先安装以下软件：

| 软件 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | 17 或更高 | Spring Boot 3.1 需要 Java 17+ |
| Maven | 3.6.3 或更高 | 构建/运行后端（项目没有自带 mvnw wrapper） |
| Node.js | 18 或更高（推荐 20 LTS） | Vite 5 需要 Node 18+ |
| npm | 随 Node 安装 | 安装前端依赖 |
| MySQL | 8.0 或更高 | 数据库 |
| Redis | 6.x / 7.x | 缓存/会话相关（后端已引入，需要可用实例） |

> 建议提前配置好 `java`、`mvn`、`node`、`npm`、`mysql`、`redis-server` 等命令的环境变量（PATH）。

---

## 二、环境变量

后端启动前需要设置以下环境变量：

### 必须设置

| 变量 | 说明 | 示例 |
| --- | --- | --- |
| `JWT_SECRET` | JWT 签名密钥。**长度至少 32 个字符**（HS256 要求密钥 ≥ 256 bit） | `JWT_SECRET=your-secret-key-at-least-32-characters-long-123456` |

> `application-dev.yml` 中 `jwt.secret: ${JWT_SECRET}` 没有默认值，**未设置会导致后端启动失败**。

### 可选设置

| 变量 | 说明 | 示例 |
| --- | --- | --- |
| `DEEPSEEK_API_KEY` | DeepSeek API Key。用于主观题 AI 批改、AI 生成解析。不设置时后端仍可启动，但 AI 批改功能会返回「AI 批改失败」 | `DEEPSEEK_API_KEY=sk-xxxx` |

### Windows 设置环境变量示例（PowerShell）

```powershell
$env:JWT_SECRET = "your-secret-key-at-least-32-characters-long-123456"
$env:DEEPSEEK_API_KEY = "sk-xxxx"
```

### Linux / macOS 设置示例

```bash
export JWT_SECRET="your-secret-key-at-least-32-characters-long-123456"
export DEEPSEEK_API_KEY="sk-xxxx"
```

---

## 三、数据库与 Redis

### 1. 启动 MySQL 与 Redis

确保本机 `localhost:3306` 可访问 MySQL，`localhost:6379` 可访问 Redis。

### 2. 初始化数据库

后端默认连接信息（见 `backend/src/main/resources/application-dev.yml`）：

- 地址：`localhost:3306`
- 数据库：`review_db`
- 用户名：`root`
- 密码：`123456`

如果你的 MySQL 用户名/密码不同，请先修改 `backend/src/main/resources/application-dev.yml` 中的 `spring.datasource.username` / `spring.datasource.password`。

执行建表脚本（会自动创建数据库 `review_db`、建表并插入默认管理员）：

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

> 脚本中已包含默认管理员账号：`admin` / `123456`。

---

## 四、启动后端

```bash
cd backend
mvn spring-boot:run
```

或打包成 jar 运行：

```bash
cd backend
mvn clean package -DskipTests
java -jar target/smart-practice-1.0.0.jar
```

后端默认端口：`http://localhost:8080`

看到类似 `Started ReviewApplication ...` 即表示启动成功。

---

## 五、启动前端

```bash
cd frontend
npm install
npm run dev
```

开发服务器默认地址：`http://localhost:5173`

Vite 已配置代理：`/api` → `http://localhost:8080`，无需额外配置。

---

## 六、访问与登录

1. 打开浏览器访问 <http://localhost:5173>
2. 使用默认管理员登录：
   - 用户名：`admin`
   - 密码：`123456`
3. 也可以在登录页注册新账号（普通用户角色）。

---

## 七、导入题目（Word 文档格式）

系统支持上传 `.docx` 格式的 Word 文档并自动解析成题目。文档格式要求如下：

- 仅支持 `.docx`（`.doc` 老格式需要先另存为 `.docx`）
- 每道题需包含：题号、题干、选项（A-D）、答案、解析
- 答案格式：`答案：X` 或 `**答案：X**`
- 解析格式：`解析：xxxx` 或 `**解析：xxxx**`
- 可选：`知识点：xxxx`（或 `**知识点：xxxx**`）
- 大题标题：以 `#` 开头，如 `# 第一部分 选择题`

示例：

```
# 第一部分 选择题

1. 下列哪个是 Java 的基本数据类型？
A. String
B. int
C. List
D. Map
答案：B
解析：int 是 Java 的 8 种基本数据类型之一。
知识点：Java 基础

2. Spring Boot 默认内嵌的服务器是？
A. Jetty
B. Undertow
C. Tomcat
D. Netty
答案：C
解析：Spring Boot 默认使用 Tomcat。
```

---

## 八、生产构建 / 部署

### 前端构建

```bash
cd frontend
npm run build
```

构建产物在 `frontend/dist/`，可部署到 Nginx 等静态服务器。

> 生产环境前端通过 `/api` 访问后端（见 `frontend/.env.production`），需要反向代理将 `/api` 转发到后端 8080 端口。

### 后端生产配置

生产配置见 `backend/src/main/resources/application-prod.yml`，需要提供以下环境变量：

```bash
DB_USERNAME=xxx
DB_PASSWORD=xxx
REDIS_HOST=xxx
REDIS_PORT=6379
REDIS_PASSWORD=xxx
DEEPSEEK_API_KEY=sk-xxx
JWT_SECRET=xxx
PORT=8080
```

使用生产 profile 启动：

```bash
java -jar target/smart-practice-1.0.0.jar --spring.profiles.active=prod
```

---

## 九、常见问题

### 1. 后端启动报 `Could not resolve placeholder 'JWT_SECRET'`

没有设置环境变量 `JWT_SECRET`。按上文「二、环境变量」设置即可。

### 2. 后端启动报 JWT 密钥长度错误（WeakKeyException）

`JWT_SECRET` 太短，HS256 要求密钥至少 32 个字符（256 bit）。

### 3. 前端 `npm install` 很慢或失败

可切换 npm 镜像：

```bash
npm config set registry https://registry.npmmirror.com
npm install
```

### 4. 后端连不上 MySQL

- 确认 MySQL 已启动，端口是 3306
- 确认 `application-dev.yml` 中的用户名/密码正确
- 确认已执行 `schema.sql` 创建 `review_db`

### 5. 连不上 Redis

确认本机 `localhost:6379` 已启动 Redis 服务（Windows 可用 Redis for Windows 或 WSL，Mac 用 `brew install redis`）。

### 6. AI 批改返回「AI 批改失败」

未配置 `DEEPSEEK_API_KEY` 或 Key 无效/无额度。配置有效的 DeepSeek API Key 即可。

### 7. 端口被占用

- 后端默认 8080：修改 `application-dev.yml` 中的 `server.port`，并同步修改 `frontend/vite.config.js` 中的代理 `target`
- 前端默认 5173：Vite 会自动提示换端口，或修改 `vite.config.js` 中 `server.port`
