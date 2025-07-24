# TinShu Project README

## Project Introduction
TinShu is an audio content platform that supports functions such as album and audio management, user account system, order payment, search service, user authentication, and membership service. This project is based on a microservices architecture and uses Spring Cloud Alibaba, MyBatis Plus, Kafka, Redis, MongoDB, Elasticsearch and other technologies.

TinShu utilizes modern development tools and frameworks. The main technology stack includes:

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

## Project Modules
- **common**: Public utility classes and basic configurations, including `Result`, `ExceptionUtil`, `AuthContextHolder`, `KafkaService`, `RedisConfig`, `ThreadPoolConfig`
- **model**: Data model definitions, including `User`, `Album`, `Track`, `Order`, `Payment`
- **service-xxx**: Various microservice modules, for example:
  - `service-account`: Account and recharge management
  - `service-album`: Album and audio management
  - `service-order`: Order management
  - `service-payment`: Payment system (e.g., WeChat Pay)
  - `service-search`: Search service (Elasticsearch)
  - `service-user`: User management, login, playback progress, subscriptions, favorites, membership service, etc.
  - `service-cdc`: Database change monitoring service (Canal)
  - `service-dispatch`: Task scheduling service (XXL-JOB)

## Main Features
- **Album Management**: Upload, edit, delete albums and audios; supports MinIO and VOD video uploads
- **User System**: WeChat authorized login, user authentication, playback progress, favorites, subscriptions, membership service
- **Payment System**: Supports WeChat Pay, updates order status
- **Search Service**: Implements album search and auto-complete using Elasticsearch
- **Task Scheduling**: Manages scheduled tasks using XXL-JOB
- **Message Queue**: Uses Kafka for inter-service communication and asynchronous processing
- **Caching System**: Redis caches user information, album information, playlists, etc.

## Environment Dependencies
- Java 17+
- Spring Boot 2.7.x
- Nacos as the registry
- Redis / Redisson
- Kafka
- MinIO / VOD
- Elasticsearch
- MongoDB
- MySQL

## Startup Methods
Each service module has its own startup class, for example:
  - `ServerGatewayApplication`: Gateway service
  - `ServiceAccountApplication`: Account service
  - `ServiceAlbumApplication`: Album service
  - `ServiceOrderApplication`: Order service
  - `ServicePaymentApplication`: Payment service
  - `ServiceSearchApplication`: Search service
  - `ServiceUserApplication`: User service
  - `CDCApplication`: Database change monitoring service
  - `ServiceDispatchApplication`: Task scheduling service

## Inter-service Communication
- Feign is used for inter-service communication
- Kafka is used for asynchronous message processing, such as payment success, order cancellation, etc.

## Architectural Features
- Microservices architecture based on Spring Cloud Alibaba
- Redis is used for distributed locks and caching
- Elasticsearch is used to implement album search functionality
- Canal is used to monitor database changes
- XXL-JOB is used to implement scheduled tasks
- MinIO/VOD is used for storing and processing audio files

## Featured Components
- **CacheLock & GuiGuCache**: Custom cache and lock annotations to simplify cache usage
- **GuiguException**: Custom exception handling
- **GlobalExceptionHandler**: Global exception handling
- **GuiguLoginAspect**: Aspect-oriented handling of login status
- **RedisDelayHandle**: Redis delay handling
- **SensitiveWordFilterUtil**: Sensitive word filtering utility
- **PinYinUtils**: Pinyin conversion utility

## Project Structure
```
tinshu/
├── common/                # Common components
│   ├── common-util/         # Utility classes
│   ├── kafka-util/          # Kafka utilities
│   └── service-util/        # Service utility classes
├── model/                 # Data models
├── server-gateway/        # API Gateway
├── service-client/        # Feign client definitions
│   ├── service-account-client
│   ├── service-album-client
│   ├── service-order-client
│   ├── service-search-client
│   └── service-user-client
├── service/               # Microservice modules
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

## Development Notes
- Use the `@GuiguLogin` annotation for login status verification
- Use `@GuiGuCache` and `@CacheLock` annotations for cache and distributed lock management
- Use `GlobalExceptionHandler` to handle exceptions uniformly
- Use `XXL-JOB` to implement scheduled tasks
- Use `Canal` to monitor database changes
- Use `Elasticsearch` to implement search functionality
- Use `MongoDB` to store unstructured data such as playback progress

## Version Requirements
- Java 17+
- Spring Boot 2.7.x
- Spring Cloud 2021.x
- Spring Cloud Alibaba 2021.x
- Nacos 2.x
- Kafka 3.x
- Redis 6.x
- Elasticsearch 7.x
- MongoDB 5.x

## Project Status
The project is under continuous development and optimization, primarily used as an audio content management platform. The architectural design emphasizes high concurrency, caching, asynchronous processing, and distributed transaction management.

## Contribution Guide
- Fork the repository
- Create a feature branch
- Commit your code
- Create a Pull Request

## License
This project is licensed under the Apache License 2.0. Please refer to the LICENSE file in the project for details.