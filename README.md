# Spring Boot 多前端登录练习

用 Java 17、Spring Boot 3.2.5、Spring Security、JPA 和 MySQL 8 实现同站点共享登录。两个前端都请求同一个认证服务，浏览器自动携带该服务的 HttpOnly Cookie。也可以用 Authorization 请求头传 Bearer JWT，显式请求头优先。

## 运行

1. 在 MySQL 执行 `CREATE DATABASE IF NOT EXISTS springboot_login;`。默认连接 localhost:3306，用户 root，密码从 DB_PASSWORD 读取，默认空。Hibernate 的 ddl-auto=update 会创建表或补充 is_admin 列，已有账号默认按普通用户处理。
2. 使用 JDK 17 和 Maven 运行 `mvn test`。AuthApiTest 用模拟仓库，不依赖 MySQL。
3. 运行 `mvn spring-boot:run`。未配置 JWT_SECRET 时，重启会生成新密钥，旧令牌失效。需要持久密钥时请设置至少 32 字节的随机密钥。

## 动手验证

在[登录页](http://localhost:8080/login)点击“立即注册”，填写用户名、邮箱和至少 8 个字符的密码。注册成功后会返回登录页，可以用新账号登录。

注册沿用 `schema.sql` 中的 `users` 表及用户名、邮箱唯一约束，本次无需数据库迁移。

也可以通过 PowerShell 注册练习账号。

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/register -ContentType application/json -Body '{"username":"alice","email":"alice@example.com","password":"practice123"}'
```

打开 [统一登录页](http://localhost:8080/login) 登录。在同一浏览器的两个前端页面（localhost:5173 和 localhost:3000）分别运行下面的代码。没有前端时也可以在登录后的首页控制台运行。所有地址统一使用 localhost。

```js
async function read(path) {
  const res = await fetch('http://localhost:8080' + path, { credentials: 'include' });
  console.log(res.status, await res.json());
}
await read('/api/auth/me');
await read('/api/admin/users/stats');
```

第一次应看到 USER、profile:read 和管理接口的 403。未登录时返回 401。接着在本地练习库执行以下 SQL，再运行上述两次请求。

```sql
UPDATE springboot_login.users SET is_admin = true WHERE username = 'alice';
```

这次应看到 ADMIN、profile:read、users:read，以及用户统计。把 is_active 改为 false 后，同一令牌应返回 401。练习结束后恢复账号。

```sql
UPDATE springboot_login.users SET is_admin = false, is_active = true WHERE username = 'alice';
```

## 读代码的顺序

1. AuthController.login 调用 AuthenticationManager，BCrypt 校验密码，JwtTokenProvider 签发有效期 24 小时的 JWT。
2. JwtAuthenticationFilter 解析令牌，CustomUserDetailsService 每次从数据库读取账号状态并分配权限。
3. SecurityConfig 要求 /users 和 /api/admin/** 具备 users:read。前端可以按权限隐藏按钮，后端独立执行权限检查。
4. 在 AuthApiTest 中增加一个权限测试，再尝试给新接口添加权限。

## 适用范围

- 用 SSO_ORIGINS 配置逗号分隔的可信前端来源。浏览器使用 Cookie 时必须带 credentials。localhost 不同端口共享 Cookie，仅在可信本地服务上练习。
- 首页退出表单通过 POST /logout 清除浏览器 Cookie，已复制的 Bearer JWT 在到期前仍可使用。浏览器端无需把 token 存入 localStorage。
- 前端应用可带 Cookie 请求 `GET /api/auth/csrf`，按返回的 `headerName` 和 `token` 设置请求头，再带 Cookie 提交 `POST /api/auth/logout`。成功返回 HTTP 204。完整调用示例见[本地 API 文档](http://localhost:8080/api-docs.html#admin)。
- 本例面向同站点应用。独立域名或第三方客户端可进一步练习 OpenID Connect 授权码流程和 PKCE。

## API端点

### 1. 用户注册

**请求**
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123",
  "email": "john@example.com",
  "fullName": "John Doe"
}
```

**响应 (201 Created)**
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com"
}
```

### 2. 用户登录

**请求**
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

**响应 (200 OK)**
```json
{
  "message": "Login successful",
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe"
}
```

### 3. 验证Token

**请求**
```
GET /api/auth/validate
Authorization: Bearer <token>
```

**响应 (200 OK)**
```json
{
  "valid": true,
  "username": "john_doe"
}
```

## License

MIT
