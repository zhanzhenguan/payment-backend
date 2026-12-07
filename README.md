# payment-backend

基于 JDK 17 + Spring Boot 3 的聚合支付后端服务，集成微信支付（APIv3 / APIv2）与支付宝（沙箱），提供下单、支付回调、查单、退款、账单下载以及订单状态定时补偿能力。

## 技术栈

| 组件 | 版本 / 说明 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.3.5 |
| MyBatis-Plus | 3.5.7（`mybatis-plus-spring-boot3-starter`） |
| MySQL | `mysql-connector-j` |
| 微信支付 | `wechatpay-java` 0.2.17（APIv3）、`wxpay-sdk` 0.0.3（APIv2） |
| 支付宝 | `alipay-sdk-java` 4.40.272.ALL |
| 接口文档 | springdoc-openapi 2.6.0（OpenAPI 3） |
| 其他 | Lombok、Apache HttpClient 4.5.14 |

## 目录结构

```
src/main/java/com/zzg/payment
├── PaymentBackendApplication.java     # 启动类（开启定时任务、配置属性扫描）
├── common
│   ├── api/ApiResponse.java           # 统一响应体
│   ├── enums/                         # 订单状态、支付类型、支付宝交易状态
│   ├── exception/                     # 业务异常与全局异常处理
│   └── util/                          # HTTP、订单号生成等工具
├── config                             # 微信支付 / 支付宝 / MyBatis-Plus / OpenAPI 配置
├── controller                         # 商品、订单、微信支付 v2/v3、支付宝接口
├── domain
│   ├── dto/                           # 下单结果等传输对象
│   └── entity/                        # t_product / t_order_info / t_payment_info / t_refund_info
├── mapper                             # MyBatis-Plus Mapper
├── service                            # 业务服务
└── task                               # 订单 / 退款状态定时补偿任务
```

## 数据表

| 表名 | 说明 |
| --- | --- |
| `t_order_info` | 订单信息 |
| `t_payment_info` | 支付记录 |
| `t_refund_info` | 退款记录 |
| `t_product` | 商品信息 |

建库语句示例：

```sql
CREATE DATABASE payment_backend DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

## 快速开始

### 1. 配置敏感信息

`src/main/resources/wxpay.properties` 与 `src/main/resources/alipay-sandbox.properties` 属于本地私有配置，已在 `.gitignore` 中排除，**不要提交到仓库**。可按下面字段自行创建：

```properties
# wxpay.properties
wxpay.mch-id=
wxpay.mch-serial-no=
wxpay.private-key-path=apiclient_key.pem
wxpay.api-v3-key=
wxpay.appid=
wxpay.notify-domain=

# alipay-sandbox.properties
alipay.app-id=
alipay.merchant-private-key=
alipay.alipay-public-key=
```

商户私钥文件 `apiclient_key.pem` 同样已被忽略，需自行放入工程根目录。

### 2. 配置数据库

默认连接 `jdbc:mysql://192.168.136.128:3306/payment_backend`，可通过环境变量覆盖：

```bash
DB_URL=jdbc:mysql://127.0.0.1:3306/payment_backend?serverTimezone=Asia/Shanghai&characterEncoding=utf-8&useSSL=false
DB_USERNAME=root
DB_PASSWORD=123456
```

### 3. 构建与启动

```bash
mvn clean package
java -jar target/payment-backend-1.0.0.jar
```

或直接运行 [PaymentBackendApplication.java](src/main/java/com/zzg/payment/PaymentBackendApplication.java)。

服务默认端口 `8090`，接口文档地址：

- Swagger UI：http://localhost:8090/swagger-ui.html
- OpenAPI JSON：http://localhost:8090/v3/api-docs

## 主要接口

| 模块 | 方法与路径 | 说明 |
| --- | --- | --- |
| 商品 | `GET /api/product/list` | 商品列表 |
| 订单 | `GET /api/order-info/list` | 订单列表 |
| 订单 | `GET /api/order-info/query-order-status/{orderNo}` | 查询本地订单状态 |
| 微信支付 v3 | `POST /api/wx-pay/native/{productId}` | Native 下单，返回支付二维码 |
| 微信支付 v3 | `POST /api/wx-pay/native/notify` | 支付通知 |
| 微信支付 v3 | `POST /api/wx-pay/cancel/{orderNo}` | 取消订单 |
| 微信支付 v3 | `GET /api/wx-pay/query/{orderNo}` | 查询订单 |
| 微信支付 v3 | `POST /api/wx-pay/refunds/{orderNo}/{reason}` | 申请退款 |
| 微信支付 v3 | `GET /api/wx-pay/query-refund/{refundNo}` | 查询退款 |
| 微信支付 v3 | `POST /api/wx-pay/refunds/notify` | 退款结果通知 |
| 微信支付 v3 | `GET /api/wx-pay/querybill/{billDate}/{type}` | 获取账单下载地址 |
| 微信支付 v3 | `GET /api/wx-pay/downloadbill/{billDate}/{type}` | 下载账单 |
| 微信支付 v2 | `POST /api/wx-pay-v2/native/{productId}` | APIv2 Native 下单 |
| 微信支付 v2 | `POST /api/wx-pay-v2/native/notify` | APIv2 支付通知 |
| 支付宝 | `POST /api/ali-pay/trade/page/pay/{productId}` | 统一下单，返回支付表单 |
| 支付宝 | `POST /api/ali-pay/trade/notify` | 支付通知 |
| 支付宝 | `POST /api/ali-pay/trade/close/{orderNo}` | 关闭订单 |
| 支付宝 | `GET /api/ali-pay/trade/query/{orderNo}` | 查询订单 |
| 支付宝 | `POST /api/ali-pay/trade/refund/{orderNo}/{reason}` | 申请退款 |
| 支付宝 | `GET /api/ali-pay/trade/fastpay/refund/{orderNo}` | 查询退款 |
| 支付宝 | `GET /api/ali-pay/bill/downloadurl/query/{billDate}/{type}` | 获取账单下载地址 |

## 定时任务

| 任务 | 默认 Cron | 说明 |
| --- | --- | --- |
| 订单状态检查 | `0/30 * * * * ?` | 补偿查询未支付订单的真实状态 |
| 退款状态检查 | `0/30 * * * * ?` | 补偿查询处理中退款的状态 |

可通过 `ORDER_CHECK_CRON`、`REFUND_CHECK_CRON` 环境变量调整。

## 关联远程仓库

当前目录尚未初始化 Git，关联仓库时执行：

```bash
git init
git add .
git commit -m "chore: init payment-backend"
git branch -M main
git remote add origin <你的仓库地址>
git push -u origin main
```

> 推送前请确认 `wxpay.properties`、`alipay-sandbox.properties`、`*.pem`、`target/`、`.idea/` 均未被纳入版本库。