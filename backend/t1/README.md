## 环境要求

- JDK 17
- Maven 3.6+
- MySQL 8.0+

## 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE experiment_manager;
```

2. 创建用户表：
```sql
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('LEADER','ADMIN','TEACHER','STUDENT','EXTERNAL') NOT NULL DEFAULT 'STUDENT'
);
```

3. 修改 `src/main/resources/application.properties` 中的数据库连接信息

后端服务将在 http://localhost:8081 启动



