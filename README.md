# Hotpot Auth API

基于 Spring Boot 3.x + MyBatis-Plus + Spring Security + JWT 的可复用认证模块。

## 技术栈

- **Java**: 17+
- **Spring Boot**: 3.2.0
- **MyBatis-Plus**: 3.5.5
- **Spring Security**: 6.x
- **JWT**: 0.12.3 (jjwt)
- **MySQL**: 8.0+
- **Knife4j**: 4.4.0 (OpenAPI 3.0)
- **Hutool**: 5.8.24

## 项目结构

```
hotpot-auth-api/
├── src/main/java/com/hotpot/frank/auth/
│   ├── common/              # 公共模块
│   │   ├── BaseEntity.java  # 基础实体类
│   │   ├── exception/       # 异常处理
│   │   └── result/         # 统一返回结果
│   ├── config/             # 配置类
│   │   ├── SecurityConfig.java
│   │   ├── SwaggerConfig.java
│   │   └── MybatisPlusConfig.java
│   ├── controller/         # 控制器层
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── RoleController.java
│   │   └── PermissionController.java
│   ├── dto/                # 数据传输对象
│   ├── entity/             # 实体类
│   ├── mapper/             # MyBatis Mapper
│   ├── security/           # 安全相关
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── LoginUser.java
│   │   └── UserDetailsServiceImpl.java
│   ├── service/            # 服务层
│   │   └── impl/
│   ├── utils/              # 工具类
│   │   └── JwtUtil.java
│   ├── vo/                 # 视图对象
│   └── HotpotAuthApplication.java
└── src/main/resources/
    └── application.yml
```

## 快速开始

### 1. 数据库初始化

执行 `sql` 目录下的SQL文件：

```bash
# 创建数据库和表结构
mysql -u root -p < sql/hotpot_auth_schema.sql

# 导入初始数据
mysql -u root -p < sql/hotpot_auth_data.sql
```

### 2. 修改配置

修改 `src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hotpot_auth?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

或直接运行 `HotpotAuthApplication` 主类。

### 4. 访问API文档

启动成功后，访问 Knife4j 文档：

```
http://localhost:8080/api/doc.html
```

## 默认账号

- **超级管理员**: admin / 123456
- **普通用户**: user / 123456

## API接口

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/logout` - 用户登出
- `POST /api/auth/refresh-token` - 刷新Token
- `GET /api/auth/user-info` - 获取用户信息
- `GET /api/auth/permissions` - 获取用户权限

### 用户管理接口

- `GET /api/users` - 获取用户列表
- `GET /api/users/{id}` - 获取用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户

### 角色管理接口

- `GET /api/roles` - 获取角色列表
- `GET /api/roles/{id}` - 获取角色详情
- `POST /api/roles` - 创建角色
- `PUT /api/roles/{id}` - 更新角色
- `DELETE /api/roles/{id}` - 删除角色
- `POST /api/roles/{id}/permissions` - 分配角色权限

### 权限管理接口

- `GET /api/permissions` - 获取权限列表
- `GET /api/permissions/tree` - 获取权限树
- `GET /api/permissions/{id}` - 获取权限详情
- `POST /api/permissions` - 创建权限
- `PUT /api/permissions/{id}` - 更新权限
- `DELETE /api/permissions/{id}` - 删除权限

## 核心功能

### 1. JWT认证

- 支持Access Token和Refresh Token双Token机制
- Token过期自动刷新
- Token黑名单支持

### 2. RBAC权限模型

- 用户-角色-权限三级关联
- 支持数据权限配置
- 支持权限继承

### 3. 资源管理

- 支持API接口、页面路由、按钮、数据字段四种资源类型
- 资源访问日志记录
- 资源版本管理

### 4. 安全特性

- BCrypt密码加密
- Spring Security认证授权
- CORS跨域支持
- 接口权限注解控制

## 配置说明

### JWT配置

```yaml
jwt:
  secret: your-secret-key
  access-token-expiration: 7200      # 访问令牌过期时间（秒）
  refresh-token-expiration: 604800    # 刷新令牌过期时间（秒）
  header: Authorization
  prefix: Bearer
```

### MyBatis-Plus配置

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

## 开发指南

### 添加新的Controller

```java
@RestController
@RequestMapping("/your-module")
@RequiredArgsConstructor
@Tag(name = "模块名称", description = "模块描述")
public class YourController {

    private final YourService yourService;

    @GetMapping
    @Operation(summary = "接口描述")
    @PreAuthorize("hasAuthority('your:permission')")
    public Result<YourVO> list() {
        return Result.success(yourService.list());
    }
}
```

### 添加新的Service

```java
public interface YourService extends IService<YourEntity> {
    // 自定义方法
}

@Service
@RequiredArgsConstructor
public class YourServiceImpl extends ServiceImpl<YourMapper, YourEntity> implements YourService {
    // 实现方法
}
```

## 注意事项

1. 生产环境请修改JWT密钥
2. 生产环境请关闭SQL日志
3. 生产环境请配置HTTPS
4. 建议使用Redis存储Token黑名单
5. 建议添加接口限流

## 许可证

Apache License 2.0
