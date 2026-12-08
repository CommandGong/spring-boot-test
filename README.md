# Spring Boot Login Authentication Project

这是一个基于Spring Boot + JPA + MySQL的登录认证项目。

## 功能特性

- ✅ 用户注册 (Register)
- ✅ 用户登录 (Login)
- ✅ JWT Token生成和验证
- ✅ 密码加密 (BCrypt)
- ✅ 用户数据验证

## 技术栈

- Spring Boot 3.1.5
- Spring Security
- Spring Data JPA
- MySQL 8.0
- JWT (JSON Web Token)
- Lombok
- Maven

## 项目结构

```
src/
├── main/
│   ├── java/com/example/springbootlogin/
│   │   ├── entity/           # 数据实体类
│   │   ├── repository/       # 数据访问层
│   │   ├── service/          # 业务逻辑层
│   │   ├── controller/       # 控制层
│   │   ├── dto/              # 数据传输对象
│   │   ├── config/           # 配置类
│   │   └── SpringbootLoginApplication.java
│   └── resources/
│       ├── application.yml   # 应用配置
│       └── schema.sql        # 数据库初始化SQL
└── test/
```

## 数据库配置

默认配置：
- Host: localhost
- Port: 3306
- Database: springboot_login
- Username: root
- Password: root

可在 `application.yml` 中修改数据库连接信息。

## 快速开始

### 1. 创建数据库

在MySQL中执行以下命令创建数据库和表：

```sql
CREATE DATABASE IF NOT EXISTS springboot_login;
USE springboot_login;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  full_name VARCHAR(100),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username (username),
  INDEX idx_email (email)
);
```

### 2. 编译项目

```bash
mvn clean compile
```

### 3. 构建项目

```bash
mvn clean package
```

### 4. 运行项目

```bash
mvn spring-boot:run
```

或

```bash
java -jar target/springboot-login-1.0.0.jar
```

项目默认运行在 `http://localhost:8080`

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

## 示例用户

数据库初始化时会创建一个示例用户：
- Username: `admin`
- Password: `admin123`
- Email: `admin@example.com`

## 常见问题

### MySQL连接失败

确保MySQL服务正在运行，并且连接参数在 `application.yml` 中正确配置。

### JWT Secret不安全

在生产环境中，应该将JWT secret存储在环境变量或密钥管理系统中，而不是在配置文件中。

### CORS问题

如需跨域访问，可在适当的位置添加CORS配置。

## 后续改进建议

1. 添加用户刷新Token功能
2. 实现用户登出功能
3. 添加权限管理和角色控制
4. 实现用户信息更新接口
5. 添加邮箱验证功能
6. 实现单点登录（SSO）功能

## License

MIT 