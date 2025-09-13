
# SK530 后端系统

一个基于 Spring Boot 的现代化 Web 后端系统，提供用户管理、通知管理、文件存储等核心功能。

## 功能特性

### 🔐 用户认证与授权
- JWT Token 认证
- 基于角色的权限控制 (RBAC)
- 密码加密存储 (BCrypt)
- 用户注册/登录
- 密码修改功能

### 📢 通知管理
- 通知的增删改查
- 多种通知类型 (普通、紧急、重要)
- 通知状态管理 (已发布、草稿)
- 置顶通知功能
- 通知过期时间设置
- 富文本内容支持

### 📁 文件管理
- 文件上传/下载
- 附件管理
- 下载计数统计
- 安全的文件存储
- 支持多种文件类型
### 其实还有发帖和评论，自己看吧

### 🛡️ 安全特性
- Spring Security 集成
- JWT 认证过滤器
- 跨域请求处理
- 输入验证
- 异常统一处理

## 技术栈

- **框架**: Spring Boot 3.x
- **安全**: Spring Security 6.x
- **数据库**: JPA/Hibernate + MySQL
- **构建工具**: Gradle
- **认证**: JWT (JSON Web Token)
- **文档**: Spring Boot Actuator
- **验证**: Bean Validation

## 项目结构

```
src/main/java/com/sdkjdx/sk530_backend/
├── annotation/          # 自定义注解
├── config/             # 配置类
│   ├── SecurityConfig.java          # 安全配置
│   └── JwtAuthenticationFilter.java # JWT 过滤器
├── controller/         # 控制器层
│   ├── AuthController.java         # 认证控制器
│   ├── UserController.java         # 用户控制器
│   └── AnnouncementController.java  # 通知控制器
├── dto/               # 数据传输对象
├── entity/            # 实体类
│   ├── User.java                   # 用户实体
│   ├── Announcement.java           # 通知实体
│   └── AnnouncementAttachment.java # 附件实体
├── exception/         # 异常处理
├── repository/        # 数据访问层
├── service/           # 业务逻辑层
│   ├── UserService.java            # 用户服务
│   ├── AnnouncementService.java    # 通知服务
│   └── FileStorageService.java     # 文件服务
└── utils/             # 工具类
└── JwtUtil.java               # JWT 工具类
```

## 快速开始

### 环境要求

- Java 17 或更高版本
- MySQL 8.0+
- Gradle 7.0+

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/your-username/sk530_backend.git
cd sk530_backend
```

2. **配置数据库**
```properties
# application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/sk530?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. **配置 JWT 密钥**
```properties
jwt.secret=your-secret-key-here
jwt.expiration=3600000
```

4. **配置文件上传路径**
```properties
file.upload-dir=./uploads
```

5. **运行应用**
```bash
./gradlew bootRun
```

应用将在 `http://localhost:8080` 启动。

## API 文档

### 认证接口

#### 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
    "username": "admin",
    "password": "password"
}
```

**响应:**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin", 
    "role": "ROLE_ADMIN",
    "expiresIn": 3600
}
```

### 用户接口

#### 获取当前用户信息
```http
GET /api/users/me
Authorization: Bearer <token>
```

#### 修改密码
```http
PUT /api/users/change-password
Authorization: Bearer <token>
Content-Type: application/json

{
    "currentPassword": "oldPassword",
    "newPassword": "newPassword123",
    "confirmPassword": "newPassword123"
}
```

### 通知接口

#### 获取通知列表
```http
GET /api/announcements?page=0&size=10
```

#### 创建通知 (管理员)
```http
POST /api/announcements
Authorization: Bearer <admin-token>
Content-Type: multipart/form-data

request: {
    "title": "通知标题",
    "content": "通知内容", 
    "type": "NORMAL",
    "sticky": false
}
files: [附件文件]
```

#### 下载附件
```http
GET /api/announcements/attachments/{attachmentId}/download
```

## 数据库设计

### 用户表 (user)
```sql
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    avatar VARCHAR(500),
    role VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 通知表 (announcement)
```sql
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    content MEDIUMTEXT NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    publish_time TIMESTAMP,
    expire_time TIMESTAMP,
    sticky BOOLEAN DEFAULT FALSE,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES user(id)
);
```

## 部署指南

### 使用 Docker

1. **构建镜像**
```bash
./gradlew bootBuildImage
```

2. **运行容器**
```bash
docker run -p 8080:8080 \
    -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/sk530 \
    -e SPRING_DATASOURCE_USERNAME=root \
    -e SPRING_DATASOURCE_PASSWORD=password \
    sk530-backend:latest
```

### 生产环境配置

```properties
# application-prod.properties
spring.profiles.active=prod
spring.jpa.hibernate.ddl-auto=validate
logging.level.root=WARN
logging.level.com.sdkjdx.sk530_backend=INFO
```

## 开发指南

### 添加新功能

1. 创建实体类 (`entity/`)
2. 创建数据访问层 (`repository/`)
3. 创建 DTO 类 (`dto/`)
4. 实现业务逻辑 (`service/`)
5. 创建控制器 (`controller/`)
6. 添加单元测试

### 代码规范

- 使用 Lombok 减少样板代码
- 统一异常处理
- 输入验证使用 Bean Validation
- 遵循 RESTful API 设计原则

