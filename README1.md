# 校医院挂号管理系统

## 项目简介

校医院挂号管理系统是一个面向学校医院的综合性医疗服务管理平台，提供预约挂号、就诊管理、药品管理、健康咨询等功能。系统采用前后端分离架构，支持多角色权限管理，为患者、医生和管理员提供便捷的医疗服务。

## 技术栈

### 后端技术
- **框架**: Spring Boot 2.7.18
- **数据库**: MySQL 8.0
- **ORM**: MyBatis-Plus 3.5.5
- **缓存**: Redis
- **安全**: JWT + BCrypt
- **支付**: 支付宝SDK
- **AI**: 阿里云通义千问
- **工具库**: Hutool、Lombok
- **其他**: WebSocket、Apache POI、Spring Mail

### 前端技术
- **框架**: Vue 3.4.21
- **构建工具**: Vite 5.2.0
- **UI组件**: Element Plus 2.6.3
- **状态管理**: Pinia 2.1.7
- **路由**: Vue Router 4.3.0
- **图表**: ECharts 5.6.0
- **HTTP客户端**: Axios 1.6.8
- **样式**: Sass、CSS变量
- **其他**: Day.js、Marked、Highlight.js

## 核心功能

### 1. 用户管理
- 用户注册、登录、认证
- 多角色权限管理（患者、医生、管理员）
- 个人信息管理
- 密码修改

### 2. 预约挂号
- 科室浏览
- 医生信息查询
- 医生排班管理
- 在线预约挂号
- 预约队列管理
- 预约记录查询

### 3. 就诊管理
- 医生工作台
- 病历管理
- 处方开具
- 检查申请
- 就诊记录

### 4. 药品管理
- 药品信息管理
- 药品库存管理
- 处方药品管理

### 5. 支付系统
- 支付宝在线支付
- 支付订单管理
- 支付记录查询

### 6. 健康服务
- 健康文章发布与浏览
- 健康讲座管理
- AI智能健康咨询
- 服务评价

### 7. 隔离管理
- 隔离病房管理
- 隔离记录管理

### 8. 消息通知
- 系统消息推送
- WebSocket实时通知
- 邮件通知

### 9. 系统管理
- 角色权限管理
- 系统配置管理
- 操作日志记录
- 数据统计分析
- 文件上传管理

## 项目结构

```
schoolHospital/
├── backend/                 # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/hospital/
│   │   │   │       ├── annotation/      # 自定义注解
│   │   │   │       │   └── RequirePermission.java
│   │   │   │       ├── aspect/          # 切面
│   │   │   │       │   └── PermissionAspect.java
│   │   │   │       ├── common/          # 公共类
│   │   │   │       │   └── Result.java
│   │   │   │       ├── config/          # 配置类
│   │   │   │       │   ├── MyBatisPlusConfig.java
│   │   │   │       │   └── RedisConfig.java
│   │   │   │       ├── controller/      # 控制器（30+个）
│   │   │   │       │   ├── AuthController.java
│   │   │   │       │   ├── AppointmentController.java
│   │   │   │       │   ├── DoctorWorkbenchController.java
│   │   │   │       │   ├── PaymentController.java
│   │   │   │       │   ├── AiChatController.java
│   │   │   │       │   └── ...
│   │   │   │       ├── dto/             # 数据传输对象
│   │   │   │       ├── entity/          # 实体类
│   │   │   │       │   ├── SysUser.java
│   │   │   │       │   ├── Department.java
│   │   │   │       │   ├── DoctorInfo.java
│   │   │   │       │   └── ...
│   │   │   │       ├── exception/       # 异常类
│   │   │   │       │   ├── BusinessException.java
│   │   │   │       │   ├── AuthException.java
│   │   │   │       │   └── GlobalExceptionHandler.java
│   │   │   │       ├── handler/         # 处理器
│   │   │   │       ├── interceptor/     # 拦截器
│   │   │   │       ├── mapper/          # Mapper接口
│   │   │   │       ├── service/         # 服务接口及实现
│   │   │   │       ├── utils/           # 工具类
│   │   │   │       │   ├── JwtUtil.java
│   │   │   │       │   └── RedisUtil.java
│   │   │   │       └── vo/              # 视图对象
│   │   │   └── resources/
│   │   │       ├── mapper/              # MyBatis XML
│   │   │       ├── db/                  # 数据库脚本
│   │   │       ├── application.yml      # 主配置
│   │   │       ├── application-dev.yml  # 开发环境配置
│   │   │       └── application-prod.yml # 生产环境配置
│   │   └── test/
│   └── pom.xml
├── frontend/                # 前端项目
│   ├── src/
│   │   ├── api/             # API接口
│   │   ├── assets/          # 静态资源
│   │   ├── components/      # 公共组件
│   │   ├── layouts/         # 布局组件
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # Pinia状态管理
│   │   ├── styles/          # 全局样式
│   │   │   ├── variables.scss
│   │   │   ├── common.scss
│   │   │   ├── design-system.css
│   │   │   └── components.css
│   │   ├── utils/           # 工具函数
│   │   ├── views/           # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── .env.development     # 开发环境变量
│   ├── .env.production      # 生产环境变量
│   ├── package.json
│   ├── vite.config.js
│   └── DESIGN_SYSTEM.md     # 设计系统文档
├── database/                # 数据库脚本
│   └── school_hospital.sql
└── README1.md

```

## 环境要求

- **JDK**: 1.8+
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **Redis**: 5.0+
- **Node.js**: 16+
- **npm/yarn**: 最新版本

## 快速开始

### 1. 数据库配置

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE school_hospital DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入数据库脚本
mysql -u root -p school_hospital < database/school_hospital.sql
```

### 2. 后端启动

```bash
# 进入后端目录
cd backend

# 修改配置文件
# 编辑 src/main/resources/application-dev.yml
# 配置数据库连接、Redis连接等

# 安装依赖并启动
mvn clean install
mvn spring-boot:run

# 或使用IDE直接运行 HospitalApplication.java
```

后端服务默认运行在 `http://localhost:8080`

### 3. 前端启动

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务默认运行在 `http://localhost:5173`

## 配置说明

### 后端配置

主要配置文件：`backend/src/main/resources/application-dev.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/school_hospital
    username: root
    password: your_password
  
  redis:
    host: localhost
    port: 6379
    password: your_redis_password

# JWT配置
jwt:
  secret: your_jwt_secret
  expiration: 86400000

# 支付宝配置
alipay:
  appId: your_app_id
  privateKey: your_private_key
  publicKey: alipay_public_key

# 通义千问配置
dashscope:
  apiKey: your_api_key
```

### 前端配置

环境变量文件：`frontend/.env.development`

```env
VITE_API_BASE_URL=http://localhost:8080
VITE_APP_TITLE=校医院挂号系统
```

## API文档

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/logout` - 用户登出

### 预约接口
- `GET /api/appointments` - 获取预约列表
- `POST /api/appointments` - 创建预约
- `PUT /api/appointments/{id}` - 更新预约
- `DELETE /api/appointments/{id}` - 取消预约

### 医生接口
- `GET /api/doctors` - 获取医生列表
- `GET /api/doctors/{id}` - 获取医生详情
- `GET /api/doctors/{id}/schedules` - 获取医生排班

### 支付接口
- `POST /api/payment/create` - 创建支付订单
- `POST /api/payment/callback` - 支付回调
- `GET /api/payment/orders` - 查询支付订单

更多API详情请参考各Controller文件的注释。

## 权限说明

系统支持基于角色的权限控制（RBAC）：

### 角色类型
- **患者（PATIENT）**: 预约挂号、查看病历、在线咨询
- **医生（DOCTOR）**: 查看预约、开具处方、管理病历
- **管理员（ADMIN）**: 系统管理、数据统计、权限配置

### 权限注解
使用 `@RequirePermission` 注解进行权限控制：

```java
@RequirePermission("system:user:add")
public Result addUser(@RequestBody UserDTO userDTO) {
    // ...
}
```

## 部署说明

### 后端部署服务器

```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar target/school-hospital-1.0.0.jar --spring.profiles.active=prod
```

### 前端部署服务器

```bash
# 构建
npm run build

# 部署dist目录到Nginx或其他Web服务器
```

### Nginx配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

## 开发规范

### 代码规范
- 遵循阿里巴巴Java开发手册
- 使用Lombok简化代码
- 统一异常处理
- RESTful API设计

### 提交规范
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具链相关

## 常见问题

### 1. 数据库连接失败
检查MySQL服务是否启动，配置文件中的数据库地址、用户名、密码是否正确。

### 2. Redis连接失败
确保Redis服务已启动，检查配置文件中的Redis地址和端口。

### 3. 前端跨域问题
开发环境已配置代理，生产环境需要在Nginx中配置CORS或使用反向代理。

### 4. JWT Token过期
默认过期时间为24小时，可在配置文件中调整 `jwt.expiration` 参数。

待实现： 
1、选择科室之后可以选择时间，然后会筛选出有排班的医生，如果直接选择医生那只展示这个医生当前日期之后的排班
2、协同过滤推荐
3、住院完善一下

