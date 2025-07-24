

# TinShu 项目 README

## 项目介绍
TinShu 是一个音频内容平台，支持专辑和声音的管理、用户账户系统、订单支付、搜索服务、用户认证和会员服务等功能。该项目基于微服务架构，使用 Spring Cloud Alibaba、MyBatis Plus、Kafka、Redis、MongoDB、Elasticsearch �://
TinShu 项目使用了现代化的开发工具和框架，主要技术栈包括：

- Spring Boot
- Spring Cloud Alibaba
- MyBatis Plus
- Redis / Redisson
- Kafka
- Elasticsearch
- Feign
- Nacos
- XXL-JOB
- MinIO / VOD
- MongoDB

## 项目模块
- **common**: 公共工具类和基础配置，包括 `Result`、`ExceptionUtil`、`AuthContextHolder`、`KafkaService`、`RedisConfig`、`ThreadPoolConfig` �://
- **model**: 数据模型定义，包括 `User`、`Album`、`Track`、`Order`、`Payment` �://
- **service-xxx**: 各个微服务模块，例如：
  - `service-account`: 账户和充值管理
  - `service-album`: 专辑和声音管理
  - `service-order`: 订单管理
  - `service-payment`: 支付系统（微信支付等）
  - `service-search`: 搜索服务（Elasticsearch）
  - `service-user`: 用户管理、登录、播放进度、订阅、收藏、会员服务等
  - `service-cdc`: 数据库变更监听服务（Canal）
  - `service-dispatch`: 任务调度服务（XXL-JOB）

## 主要功能
- **专辑管理**: 上传、编辑、删除专辑和声音，支持 MinIO 和 VOD 视频上传
- **用户系统**: 微信授权登录、用户认证、播放进度、收藏、订阅、会员服务
- **支付系统**: 微信支付支持，订单状态更新
- **搜索服务**: 使用 Elasticsearch 实现专辑搜索和自动补全
- **任务调度**: 使用 XXL-JOB 进行定时任务管理
- **消息队列**: 使用 Kafka 进行服务间通信和异步处理
- **缓存系统**: Redis 缓存用户信息、专辑信息、播放列表等

## 环境依赖
- Java 17+
- Spring Boot 2.7.x
- Nacos 作为注册中心
- Redis / Redisson
- Kafka
- MinIO / VOD
- Elasticsearch
- MongoDB
- MySQL

## 启动方式
- 各个服务模块有各自的启动类，例如：
  - `ServerGatewayApplication`: 网关服务
  - `ServiceAccountApplication`: 账户服务
  - `ServiceAlbumApplication`: 专辑服务
  - `ServiceOrderApplication`: 订单服务
  - `ServicePaymentApplication`: 支付服务
  - `ServiceSearchApplication`: 搜索服务
  - `ServiceUserApplication`: 用户服务
  - `CDCApplication`: 数据库变更监听服务
  - `ServiceDispatchApplication`: 任务调度服务

## 服务间通信
- 使用 Feign 进行服务间通信
- Kafka 用于异步消息处理，如支付成功、订单取消等

## 架构特点
- 微服务架构，基于 Spring Cloud Alibaba
- 使用 Redis 实现分布式锁和缓存
- 使用 Elasticsearch 实现专辑搜索功能
- 使用 Canal 监听数据库变更
- 使用 XXL-JOB 实现定时任务
- 使用 MinIO/VOD 存储和处理音频文件

## 特色组件
- **CacheLock & GuiGuCache**: 自定义缓存和锁注解，简化缓存使用
- **GuiguException**: 自定义异常处理
- **GlobalExceptionHandler**: 全局异常处理
- **GuiguLoginAspect**: 登录状态切面处理
- **RedisDelayHandle**: Redis 廁
- **SensitiveWordFilterUtil**: 敏感词过滤工具
- **PinYinUtils**: 拼音转换工具

## 项目结构
```
tinshu/
├── common/                # 公共组件
│   ├── common-util/         # 工具类
│   ├── kafka-util/          # Kafka 工具
│   └── service-util/        # 服务工具类
├── model/                 # 数据模型
├── server-gateway/        # API 网关
├── service-client/        # Feign 客户端定义
│   ├── service-account-client
│   ├── service-album-client
│   ├── service-order-client
│   ├── service-search-client
│   └── service-user-client
├── service/               # 微服务模块
│   ├── service-account
│   ├── service-album
│   ├── service-cdc
│   ├── service-dispatch
│   ├── service-order
│   ├── service-payment
│   ├── service-search
│   └── service-user
└── README.md
```

## 开发注意事项
- 使用 `@GuiguLogin` 注解进行登录状态校验
- 使用 `@GuiGuCache` 和 `@CacheLock` 注解进行缓存和分布式锁管理
- 使用 `GlobalExceptionHandler` 统一处理异常
- 使用 `XXL-JOB` 实现定时任务
- 使用 `Canal` 监听数据库变化
- 使用 `Elasticsearch` 实现搜索功能
- 使用 `MongoDB` 存储播放进度等非结构化数据

## 版本要求
- Java 17+
- Spring Boot 2.7.x
- Spring Cloud 2021.x
- Spring Cloud Alibaba 2021.x
- Nacos 2.x
- Kafka 3.x
- Redis 6.x
- Elasticsearch 7.x
- MongoDB 5.x

## 项目状态
该项目正在持续开发和优化中，主要用于音频内容管理平台。架构设计上注重高并发、缓存、异步处理和分布式事务管理。

## 贡献指南
- Fork 仓库
- 创建 feature 分支
- 提交代码
- 创建 Pull Request

## 许可证
本项目采用 Apache License 2.0 协议。详情请查看项目中的 LICENSE 文件。