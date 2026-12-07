# payment-demo 重构说明（payment-backend）

> 重构日期：2023-10-08
>
> 原工程：`d:\pro\payment-test`（包名 `com.zzg.paymentdemo`，Spring Boot 2.3.7 / JDK 8）
>
> 新工程：`d:\pro\payment-backend`（包名 `com.zzg.payment`，Spring Boot 3.3.5 / JDK 17）
>
> 验证结果：`mvn -DskipTests package` 通过；应用启动成功（Tomcat 8090，`Started PaymentBackendApplication`）。

---

## 0. 阅读约定

| 标记 | 含义 |
|---|---|
| ✅ 新增 | 原工程没有，新工程新增的类或文件 |
| 🔄 重构 | 原文件职责保留，但实现、包名或依赖被重写 |
| ❌ 删除 | 新工程不再保留 |
| ➕ 保留 | 基本保持原逻辑，仅做包名/JDK 适配 |
| ⚠️ 行为变化 | 接口、数据或运行行为发生变化，需要重点关注 |

---

## 1. 重构目标与边界

### 1.1 目标

1. 从 JDK 8 升级到 JDK 17。
2. 从 Spring Boot 2.3.7 升级到 Spring Boot 3.3.5。
3. 保留微信支付 APIv2 和 APIv3 两套接口。
4. 尽可能保持原有数据库表结构、接口路径和业务语义不变。
5. 修正支付/退款状态流转、事务一致性和幂等性问题。
6. 不引入登录鉴权（本项目定位是支付接口实践）。

### 1.2 明确不做

- 不修改数据库表结构（不新增字段、不改字段类型）。
- 不引入 Spring Security / JWT。
- 不引入消息队列、分布式锁、配置中心。
- 不重写前端。

### 1.3 工程坐标变化

| 项 | 原工程 | 新工程 |
|---|---|---|
| 目录 | `d:\pro\payment-demo` | `d:\pro\payment-backend` |
| groupId | `com.atguigu` | `com.zzg` |
| artifactId | `payment-demo` | `payment-backend` |
| version | `0.0.1-SNAPSHOT` | `1.0.0` |
| 根包名 | `com.atguigu.paymentdemo` | `com.zzg.payment` |
| 启动类 | `PaymentDemoApplication` | `PaymentBackendApplication` |

---

## 2. 技术栈升级对照

| 项 | 原工程 | 新工程 | 说明 |
|---|---|---|---|
| Java | 1.8 | 17 | `javax.*` → `jakarta.*` |
| Spring Boot | 2.3.7.RELEASE | 3.3.5 | 使用 `spring-boot-starter-parent` |
| 接口文档 | springfox 2.7.0 | springdoc-openapi 2.6.0 | springfox 与 Boot 3 不兼容 |
| MyBatis-Plus | 3.3.1 | 3.5.7 | 改用 `mybatis-plus-spring-boot3-starter` |
| MySQL 驱动 | `mysql:mysql-connector-java` | `com.mysql:mysql-connector-j` | Boot 3 推荐坐标 |
| 微信 APIv3 | `wechatpay-apache-httpclient` 0.3.0 | `wechatpay-java` 0.2.17 | 官方 SDK 负责签名、验签、证书更新、通知解密 |
| 微信 APIv2 | `wxpay-sdk` 0.0.3 | `wxpay-sdk` 0.0.3 | 保留 |
| v2 HTTP 客户端 | Apache HttpClient（由 SDK 带入） | Apache HttpClient 4.5.14 | 显式声明，供 `HttpClientUtils` 使用 |
| 支付宝 | `alipay-sdk-java` 4.22.57.ALL | `alipay-sdk-java` 4.40.272.ALL | API 基本兼容 |
| JSON | Gson | Jackson | 统一使用 Boot 自带 Jackson |
| 参数绑定 | `@ConfigurationProperties` + `Environment` | `@ConfigurationProperties` record | 类型安全 |
| 依赖注入 | `@Resource` 字段注入 | 构造器注入（`@RequiredArgsConstructor`） | 便于测试 |

---

## 3. 工程结构变化

### 3.1 原工程结构

```text
com.atguigu.paymentdemo
├── PaymentDemoApplication
├── config
│   ├── WxPayConfig
│   ├── AlipayClientConfig
│   ├── MyBatisPlusConfig
│   └── Swagger2Config
├── controller
│   ├── AliPayController
│   ├── OrderInfoController
│   ├── ProductController
│   ├── TestController
│   ├── WxPayController
│   └── WxPayV2Controller
├── entity
│   ├── BaseEntity / OrderInfo / PaymentInfo / Product / RefundInfo
├── enums
│   ├── OrderStatus / PayType
│   └── wxpay
│       ├── AliPayTradeState
│       ├── WxApiType
│       ├── WxNotifyType
│       ├── WxRefundStatus
│       └── WxTradeState
├── mapper
│   ├── OrderInfoMapper / PaymentInfoMapper / ProductMapper / RefundInfoMapper
├── service
│   ├── WxPayService / AliPayService / OrderInfoService / PaymentInfoService
│   ├── ProductService / RefundInfoService
│   └── impl（对应实现类）
├── task
│   ├── WxPayTask / AliPayTask
├── util
│   ├── HttpClientUtils / HttpUtils / OrderNoUtils
│   └── WechatPay2ValidatorForRequest
└── vo
    └── R
```

### 3.2 新工程结构

```text
com.zzg.payment
├── PaymentBackendApplication
├── common
│   ├── api
│   │   └── ApiResponse
│   ├── enums
│   │   ├── AliPayTradeState / OrderStatus / PayType
│   ├── exception
│   │   ├── BizException / GlobalExceptionHandler
│   └── util
│       ├── HttpClientUtils / HttpUtils / OrderNoGenerator
├── config
│   ├── WxPayConfiguration / WxPayProperties
│   ├── AlipayConfiguration / AlipayProperties
│   ├── MybatisPlusConfiguration
│   ├── OpenApiConfiguration
│   └── WebConfig
├── controller
│   ├── AliPayController / OrderInfoController / ProductController
│   ├── WxPayController / WxPayV2Controller
├── domain
│   ├── dto
│   │   └── PayOrderResult
│   └── entity
│       ├── BaseEntity / OrderInfo / PaymentInfo / Product / RefundInfo
├── mapper
│   ├── OrderInfoMapper / PaymentInfoMapper / ProductMapper / RefundInfoMapper
├── service
│   ├── WxPayService / AliPayService / OrderInfoService
│   ├── PaymentInfoService / ProductService / RefundInfoService
└── task
    ├── WxPayTask / AliPayTask
```

主要变化：

1. 包名整体从 `com.atguigu.paymentdemo` 改为 `com.zzg.payment`。
2. 新增 `common` 包，统一放响应、异常、枚举、工具。
3. `entity` 移入 `domain.entity`，新增 `domain.dto`。
4. 删除 Service 接口 + `impl` 实现的分层，直接使用具体 Service 类。
5. 删除 `vo.R`，改用 `ApiResponse<T>`。
6. 删除只服务于旧 SDK 的枚举和工具类。

---

## 4. 文件级改动清单

### 4.1 启动类与配置

| 类型 | 原文件 | 新文件 | 说明 |
|---|---|---|---|
| 🔄 | `PaymentDemoApplication.java` | `PaymentBackendApplication.java` | 包名变更；保留 `@EnableScheduling`，新增 `@ConfigurationPropertiesScan` |
| 🔄 | `config/WxPayConfig.java` | `config/WxPayConfiguration.java` + `config/WxPayProperties.java` | 拆成配置类 + record 属性类；改用官方 `RSAAutoCertificateConfig`；新增 `HttpClient` Bean |
| 🔄 | `config/AlipayClientConfig.java` | `config/AlipayConfiguration.java` + `config/AlipayProperties.java` | 拆成配置类 + record 属性类；去掉 `Environment.getProperty` 散落读取 |
| 🔄 | `config/MyBatisPlusConfig.java` | `config/MybatisPlusConfiguration.java` | `@MapperScan` 包名变更；新增 `MetaObjectHandler` 自动填充时间；去掉手写 `@EnableTransactionManagement` |
| 🔄 | `config/Swagger2Config.java` | `config/OpenApiConfiguration.java` | springfox `Docket` 改为 springdoc `OpenAPI` |
| ✅ | — | `config/WebConfig.java` | 全局 CORS，替代各 Controller 上的 `@CrossOrigin` |

### 4.2 Controller

| 类型 | 原文件 | 新文件 | 说明 |
|---|---|---|---|
| 🔄 | `controller/WxPayController.java` | `controller/WxPayController.java` | 保留 v3 全部接口；注解改为 `@Tag/@Operation`；返回 `ApiResponse`；通知方法签名保持 5 参数 |
| 🔄 | `controller/WxPayV2Controller.java` | `controller/WxPayV2Controller.java` | 保留 v2 下单与 XML 回调；去掉 `ReentrantLock`；回调改走事务方法 `completeWxV2Payment` |
| 🔄 | `controller/AliPayController.java` | `controller/AliPayController.java` | 保留支付宝接口；注解改为 `@Tag/@Operation`；返回 `ApiResponse` |
| 🔄 | `controller/OrderInfoController.java` | `controller/OrderInfoController.java` | 返回 `ApiResponse`；状态查询逻辑不变 |
| 🔄 | `controller/ProductController.java` | `controller/ProductController.java` | 删除 `/api/product/test` 测试接口，只保留商品列表 |
| ❌ | `controller/TestController.java` | — | 该接口会返回商户号 `mchId`，属于信息泄露，已删除 |

### 4.3 Service

| 类型 | 原接口 | 原实现 | 新类 | 说明 |
|---|---|---|---|---|
| 🔄 | `WxPayService` | `WxPayServiceImpl` | `service/WxPayService` | 改为具体类；v3 改官方 SDK；保留 v2 下单；状态更新走状态机；支付/退款写入走事务方法 |
| 🔄 | `AliPayService` | `AliPayServiceImpl` | `service/AliPayService` | 改为具体类；关单失败不再误改状态；非成功通知按支付宝约定应答；退款走 `startRefund` |
| 🔄 | `OrderInfoService` | `OrderInfoServiceImpl` | `service/OrderInfoService` | 新增状态机 `transit`；二维码复用加 2 小时有效期；定时任务查询加 `limit` |
| 🔄 | `PaymentInfoService` | `PaymentInfoServiceImpl` | `service/PaymentInfoService` | 新增 `completeWxPayment` / `completeWxV2Payment` / `completeAliPayment`，状态与日志同事务 |
| 🔄 | `RefundInfoService` | `RefundInfoServiceImpl` | `service/RefundInfoService` | 新增 `startRefund`、`hasActiveRefund`、`applyWxRefund*`、`applyAliRefundResult`；退款单创建即写初始状态 |
| 🔄 | `ProductService` | `ProductServiceImpl` | `service/ProductService` | 改为具体类，逻辑不变 |
| ❌ | `service/*Service.java`（6 个接口） | — | — | 删除只有单一实现的接口层 |
| ❌ | `service/impl/*ServiceImpl.java`（6 个实现） | — | — | 合并到新的具体 Service 类 |

### 4.4 Entity / DTO / Mapper

| 类型 | 原文件 | 新文件 | 说明 |
|---|---|---|---|
| 🔄 | `entity/BaseEntity.java` | `domain/entity/BaseEntity.java` | `id` 仍为 `String`；`Date` 改为 `LocalDateTime`；新增 `@JsonFormat`、`@TableField(fill=...)` |
| 🔄 | `entity/OrderInfo.java` | `domain/entity/OrderInfo.java` | 字段不变，包名变更 |
| 🔄 | `entity/PaymentInfo.java` | `domain/entity/PaymentInfo.java` | 字段不变；`payerTotal` 仍为 `Integer`（分） |
| 🔄 | `entity/Product.java` | `domain/entity/Product.java` | 字段不变，包名变更 |
| 🔄 | `entity/RefundInfo.java` | `domain/entity/RefundInfo.java` | 字段不变，包名变更 |
| ✅ | — | `domain/dto/PayOrderResult.java` | 替代原来直接用 `Map` 返回 `codeUrl/orderNo` |
| ➕ | `mapper/*.java` | `mapper/*.java` | 仅包名变更，仍为 MyBatis-Plus `BaseMapper` |

### 4.5 Enum / Util / Task

| 类型 | 原文件 | 新文件 | 说明 |
|---|---|---|---|
| 🔄 | `enums/OrderStatus.java` | `common/enums/OrderStatus.java` | 状态值仍为中文，保持数据库兼容 |
| 🔄 | `enums/PayType.java` | `common/enums/PayType.java` | 逻辑不变 |
| 🔄 | `enums/wxpay/AliPayTradeState.java` | `common/enums/AliPayTradeState.java` | 新增 `REFUND_PROCESSING`，用于支付宝退款初始状态 |
| ❌ | `enums/wxpay/WxApiType.java` | — | 官方 SDK 已封装接口地址 |
| ❌ | `enums/wxpay/WxNotifyType.java` | — | 官方 SDK 已封装通知地址 |
| ❌ | `enums/wxpay/WxRefundStatus.java` | — | 改用官方 SDK `com.wechat.pay.java.service.refund.model.Status` |
| ❌ | `enums/wxpay/WxTradeState.java` | — | 改用官方 SDK `Transaction.TradeStateEnum` |
| 🔄 | `util/OrderNoUtils.java` | `common/util/OrderNoGenerator.java` | 随机位从 3 位改为 6 位，降低碰撞概率 |
| 🔄 | `util/HttpClientUtils.java` | `common/util/HttpClientUtils.java` | 去掉 trust-all；增加连接/读取超时；异常向上抛，不再吞掉 |
| ➕ | `util/HttpUtils.java` | `common/util/HttpUtils.java` | 仅 `javax.servlet` → `jakarta.servlet` |
| ❌ | `util/WechatPay2ValidatorForRequest.java` | — | 改用官方 `NotificationParser` 验签/解密 |
| 🔄 | `vo/R.java` | `common/api/ApiResponse.java` | 改为 record；JSON 结构仍为 `code/message/data` |
| ✅ | — | `common/exception/BizException.java` | 业务异常，携带业务码 |
| ✅ | — | `common/exception/GlobalExceptionHandler.java` | 统一异常响应：业务异常 400，系统异常 500 |
| 🔄 | `task/WxPayTask.java` | `task/WxPayTask.java` | 包名变更；cron 改为配置项；每批最多 100 条 |
| 🔄 | `task/AliPayTask.java` | `task/AliPayTask.java` | 包名变更；cron 改为配置项；每批最多 100 条 |

### 4.6 资源文件

| 类型 | 原文件 | 新文件 | 说明 |
|---|---|---|---|
| 🔄 | `src/main/resources/application.yml` | `src/main/resources/application.yml` | 应用名、数据库默认值、MyBatis 日志、springdoc、任务 cron 均有调整 |
| ➕ | `src/main/resources/wxpay.properties` | `src/main/resources/wxpay.properties` | 物理迁移到新工程，已 gitignore |
| ➕ | `src/main/resources/alipay-sandbox.properties` | `src/main/resources/alipay-sandbox.properties` | 物理迁移到新工程，已 gitignore |
| ➕ | `apiclient_key.pem` | `apiclient_key.pem` | 物理迁移到新工程根目录，已 gitignore |
| ❌ | `mapper-locations: classpath:.../mapper/xml/*.xml` | — | 新工程没有 XML Mapper，使用 MyBatis-Plus `BaseMapper` |
| ✅ | — | `.gitignore` | 屏蔽 `*.pem`、两个 properties 文件和构建产物 |

---

## 5. 状态机重构（核心改动）

### 5.1 旧实现的问题

原 `OrderInfoServiceImpl` 只有一个通用的：

```java
public void updateStatusByOrderNo(String orderNo, OrderStatus orderStatus) {
    // 直接按 order_no 更新，不判断当前状态
}
```

它被以下场景直接调用：

- 支付成功
- 超时关单
- 用户取消
- 申请退款
- 退款成功/退款异常

因此旧实现实际上没有状态机，只有一个状态字段。只有 `markPaidIfUnpaid` 做了 `WHERE order_status='未支付'` 的条件更新。

典型问题：

1. 已支付订单调用取消，可能被改成“用户已取消”。
2. 未支付订单可以发起退款。
3. 乱序退款通知可以把“已退款”改回“退款中”或“退款异常”。
4. 取消与支付并发时，后执行的更新会覆盖先执行的结果。
5. 旧 `WxPayServiceImpl` 用 `ReentrantLock + sleep(5)` 处理支付通知，只在单实例内有效，而且人为阻塞线程。

### 5.2 新状态机

新 `OrderInfoService` 定义允许的流转：

```java
private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
        Map.<OrderStatus, Set<OrderStatus>>of(
                OrderStatus.NOTPAY, EnumSet.of(
                        OrderStatus.SUCCESS, OrderStatus.CLOSED, OrderStatus.CANCEL),
                OrderStatus.SUCCESS, EnumSet.of(
                        OrderStatus.REFUND_PROCESSING, OrderStatus.REFUND_SUCCESS),
                OrderStatus.REFUND_PROCESSING, EnumSet.of(
                        OrderStatus.REFUND_SUCCESS, OrderStatus.REFUND_ABNORMAL),
                OrderStatus.REFUND_ABNORMAL, EnumSet.of(
                        OrderStatus.REFUND_PROCESSING)
        );
```

所有状态变更统一走：

```java
public boolean transit(String orderNo, PayType payType,
                       OrderStatus from, OrderStatus to) {
    if (!ALLOWED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to)) {
        throw new BizException("非法订单状态流转: "
                + from.getType() + " -> " + to.getType());
    }
    return lambdaUpdate()
            .eq(OrderInfo::getOrderNo, orderNo)
            .eq(OrderInfo::getPaymentType, payType.getType())
            .eq(OrderInfo::getOrderStatus, from.getType())
            .set(OrderInfo::getOrderStatus, to.getType())
            .set(OrderInfo::getUpdateTime, LocalDateTime.now())
            .update();
}
```

关键点：

1. 先校验 `from -> to` 是否在允许集合内，非法流转直接抛 `BizException`。
2. 再用 `WHERE order_status = from AND payment_type = ?` 做条件更新。
3. 返回 `false` 表示当前状态已经不是 `from`，调用方按“重复通知/状态已变化”处理。
4. 条件更新天然防并发覆盖，不再需要进程内锁。

### 5.3 允许的状态流转

```text
未支付 NOTPAY
  ├── 支付成功 ──> 支付成功 SUCCESS
  ├── 超时关单 ──> 超时已关闭 CLOSED
  └── 用户取消 ──> 用户已取消 CANCEL

支付成功 SUCCESS
  ├── 申请退款 ──> 退款中 REFUND_PROCESSING
  └── 直接退款成功 ──> 已退款 REFUND_SUCCESS

退款中 REFUND_PROCESSING
  ├── 退款成功 ──> 已退款 REFUND_SUCCESS
  └── 退款异常/关闭 ──> 退款异常 REFUND_ABNORMAL

退款异常 REFUND_ABNORMAL
  └── 重新退款 ──> 退款中 REFUND_PROCESSING
```

终态：`CLOSED`、`CANCEL`、`REFUND_SUCCESS` 不再对外流转。

### 5.4 新增的语义化方法

| 方法 | 流转 | 使用场景 |
|---|---|---|
| `markPaid` | `NOTPAY -> SUCCESS` | 微信 v2/v3 支付通知、支付宝通知、主动查单 |
| `closeIfUnpaid` | `NOTPAY -> CLOSED` | 超时关单、主动查单未支付 |
| `cancelIfUnpaid` | `NOTPAY -> CANCEL` | 用户取消 |
| `markRefundProcessing` | `SUCCESS/REFUND_ABNORMAL -> REFUND_PROCESSING` | 发起退款 |
| `markRefundSuccess` | `REFUND_PROCESSING/SUCCESS -> REFUND_SUCCESS` | 退款成功 |
| `markRefundAbnormal` | `REFUND_PROCESSING -> REFUND_ABNORMAL` | 退款异常/关闭 |

### 5.5 调用点变化

| 场景 | 旧实现 | 新实现 |
|---|---|---|
| 微信 v3 支付通知 | `ReentrantLock` + `updateStatusByOrderNo(SUCCESS)` | `PaymentInfoService.completeWxPayment` -> `markPaid` |
| 微信 v2 支付通知 | `ReentrantLock` + 先查状态再 `updateStatusByOrderNo(SUCCESS)` | `PaymentInfoService.completeWxV2Payment` -> `markPaid` |
| 支付宝支付通知 | `markPaidIfUnpaid` + 单独写日志 | `PaymentInfoService.completeAliPayment` -> `markPaid` |
| 微信取消 | `closeOrder` + `updateStatusByOrderNo(CANCEL)` | 先校验 `NOTPAY`，再 `cancelIfUnpaid` |
| 支付宝取消 | `closeOrder`（失败只 warn）+ 无条件 `CANCEL` | `closeOrder` 返回失败则抛异常，成功才 `cancelIfUnpaid` |
| 微信超时关单 | 无条件 `updateStatusByOrderNo(CLOSED)` | `closeIfUnpaid`，不会覆盖已支付/退款状态 |
| 支付宝查单未创建 | 无条件 `updateStatusByOrderNo(CLOSED)` | `closeIfUnpaid`，只处理未支付 |
| 发起退款 | 先建退款单，再无条件 `REFUND_PROCESSING` | `startRefund` 事务内 `SUCCESS -> REFUND_PROCESSING` |
| 退款成功/异常 | 无条件 `updateStatusByOrderNo(...)` | `markRefundSuccess` / `markRefundAbnormal`，带条件 |

---

## 6. 事务与幂等改造

### 6.1 旧实现

| 场景 | 旧实现 | 问题 |
|---|---|---|
| 微信 v3 支付通知 | 先 `updateStatusByOrderNo(SUCCESS)`，再 `createPaymentInfo` | 两条独立语句；日志写入失败会出现“订单已支付但无支付记录” |
| 微信 v2 支付通知 | 先 `updateStatusByOrderNo(SUCCESS)`，再 `createPaymentInfo(body)` | 同上；且 `body` 是 XML，旧 `createPaymentInfo` 用 Gson 按 JSON 解析，直接抛异常 |
| 支付宝支付通知 | 先 `markPaidIfUnpaid`，再 `createPaymentInfoForAliPay` | 两条独立语句，可能不一致 |
| 发起退款 | `createRefundByOrderNo`、`updateStatusByOrderNo(REFUND_PROCESSING)` 分开 | 外部退款成功但回写失败时，状态不一致 |
| 退款结果 | `updateStatusByOrderNo`、`updateRefund` 分开 | 订单状态与退款单状态可能不一致 |

### 6.2 新实现

新增三个事务方法，把“状态更新 + 支付日志写入”放在同一个事务：

```java
@Transactional(rollbackFor = Exception.class)
public boolean completeWxPayment(String orderNo, Transaction transaction) {
    if (!orderInfoService.markPaid(orderNo, PayType.WXPAY)) {
        return false;
    }
    saveWxPaymentInfo(transaction);
    return true;
}
```

- `completeWxV2Payment(String orderNo, Map<String,String> notifyMap, String content)`
- `completeAliPayment(String orderNo, Map<String,String> params)`

退款侧：

- `RefundInfoService.startRefund(...)`：在同一事务内完成“订单进入退款中 + 创建退款单”。
- `applyWxRefundResult(...)` / `applyWxRefundQuery(...)` / `applyWxRefundNotify(...)`：在同一事务内完成“订单退款状态 + 退款单状态/报文”。
- `applyAliRefundResult(...)`：同一事务内完成支付宝退款回写。

外部支付/退款 HTTP 调用不放在事务内，避免长事务占用数据库连接。

### 6.3 幂等方式

| 场景 | 幂等手段 |
|---|---|
| 支付通知重复 | `markPaid` 只允许 `NOTPAY -> SUCCESS`，第二次返回 false，不重复写日志 |
| 支付通知并发 | `UPDATE ... WHERE order_status='未支付'`，只有一个请求能成功 |
| 退款重复申请 | `hasActiveRefund` 检查 `PROCESSING/SUCCESS/REFUND_PROCESSING/REFUND_SUCCESS` |
| 退款通知乱序 | 退款单状态只在 `PROCESSING` 时更新；订单状态只在 `REFUND_PROCESSING` 时更新 |
| 取消与支付并发 | `cancelIfUnpaid` 只允许 `NOTPAY -> CANCEL`，不会覆盖 `SUCCESS` |

---

## 7. 退款流程改造

### 7.1 微信退款

新流程：

```text
1. startRefund（事务）
   - 校验订单存在
   - 校验没有处理中/已成功的退款
   - 订单 SUCCESS/REFUND_ABNORMAL -> REFUND_PROCESSING
   - 创建退款单，初始状态 PROCESSING
2. 调用微信退款接口（事务外）
3. applyWxRefundResult（事务）
   - SUCCESS：订单 REFUND_PROCESSING -> REFUND_SUCCESS
   - ABNORMAL/CLOSED：订单 REFUND_PROCESSING -> REFUND_ABNORMAL
   - 退款单状态只在 PROCESSING 时更新
4. 退款通知/定时查单
   - applyWxRefundNotify / applyWxRefundQuery（事务）
```

### 7.2 支付宝退款

```text
1. startRefund（事务）
   - 订单 SUCCESS/REFUND_ABNORMAL -> REFUND_PROCESSING
   - 创建退款单，初始状态 REFUND_PROCESSING
2. 调用支付宝退款接口（事务外）
3. applyAliRefundResult（事务）
   - 成功：订单 -> REFUND_SUCCESS，退款单 -> REFUND_SUCCESS
   - 失败/异常：订单 -> REFUND_ABNORMAL，退款单 -> REFUND_ERROR
```

### 7.3 退款单状态

| 渠道 | 初始状态 | 成功 | 异常/关闭 |
|---|---|---|---|
| 微信 | `PROCESSING` | `SUCCESS` | `ABNORMAL` / `CLOSED` |
| 支付宝 | `REFUND_PROCESSING` | `REFUND_SUCCESS` | `REFUND_ERROR` |

> 说明：`t_refund_info` 没有 `payment_type` 字段。为了让微信定时任务只扫微信退款单，微信使用 `PROCESSING`，支付宝使用 `REFUND_PROCESSING`，两者值不同。

### 7.4 已知限制

- 支付宝退款是同步接口，如果接口成功但本地回写失败，目前没有支付宝退款定时补偿任务，需要人工处理。
- 微信退款如果接口调用成功但本地回写失败，退款单保持 `PROCESSING`，由 `WxPayTask.refundConfirm` 定时查单补偿。
- 没有数据库唯一索引兜底，重复退款主要靠 `hasActiveRefund` + 状态条件更新拦截。建议补 `refund_no` 唯一索引。

---

## 8. 微信 v2 与 v3 保留情况

### 8.1 v3 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/wx-pay/native/{productId}` | Native 下单，返回二维码 |
| POST | `/api/wx-pay/native/notify` | v3 支付通知 |
| POST | `/api/wx-pay/cancel/{orderNo}` | 取消订单 |
| GET | `/api/wx-pay/query/{orderNo}` | 查询订单 |
| POST | `/api/wx-pay/refunds/{orderNo}/{reason}` | 申请退款 |
| GET | `/api/wx-pay/query-refund/{refundNo}` | 查询退款 |
| POST | `/api/wx-pay/refunds/notify` | 退款结果通知 |
| GET | `/api/wx-pay/querybill/{billDate}/{type}` | 获取账单下载地址 |
| GET | `/api/wx-pay/downloadbill/{billDate}/{type}` | 下载账单 |

### 8.2 v2 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/wx-pay-v2/native/{productId}` | v2 统一下单 |
| POST | `/api/wx-pay-v2/native/notify` | v2 XML 支付通知 |

v2 的具体变化：

1. 保留 `wxpay-sdk` 和 `HttpClientUtils`。
2. `nativePayV2` 保留 1 参数和 2 参数两个重载，2 参数版本使用请求方 IP 作为 `spbill_create_ip`。
3. v2 回调仍然使用 XML 验签、`return_code/result_code` 校验、金额校验。
4. 回调处理改为 `PaymentInfoService.completeWxV2Payment`，状态更新与支付日志写入同事务。
5. v2 支付日志改为按 XML 字段落库，不再把 XML 交给 Gson 按 JSON 解析。

### 8.3 v2 注意事项

- v2 签名依赖 `wxpay.partner-key`（APIv2 密钥）。
- 当前原工程和新工程的 `wxpay.properties` 都 **没有** `wxpay.partner-key` 这一项，只有 `mch-id / mch-serial-no / private-key-path / api-v3-key / appid / domain / notify-domain`。
- 因此 v2 下单签名和回调验签会拿不到 partner key，需要在 `wxpay.properties` 或环境变量中补上 `WXPAY_PARTNER_KEY` 后才能正常使用。
- 这是原工程就存在的配置缺口，不是本次重构引入的。

---

## 9. 配置迁移说明

### 9.1 `application.yml` 对比

| 配置项 | 原工程 | 新工程 |
|---|---|---|
| 应用名 | `payment-demo` | `payment-backend` |
| 端口 | 8090 | 8090 |
| 配置导入 | 无 | `spring.config.import` 导入 `wxpay.properties`、`alipay-sandbox.properties` |
| profile | 无 | `spring.profiles.active: local`（当前没有 `application-local.yml`，仅为兼容保留） |
| Jackson | `date-format: yyyy-MM-dd HH:mm:ss` | `time-zone: GMT+8` + `write-dates-as-timestamps: false`；实体上用 `@JsonFormat` |
| 数据源 | `jdbc:mysql://192.168.136.128:3306/payment_demo` | 默认值相同；支持 `DB_URL/DB_USERNAME/DB_PASSWORD` 覆盖 |
| MyBatis 日志 | `StdOutImpl` | `Slf4jImpl` |
| Mapper XML | `mapper-locations: classpath:.../mapper/xml/*.xml` | 删除，使用 MyBatis-Plus `BaseMapper` |
| 接口文档 | springfox 默认 | springdoc：`/v3/api-docs`、`/swagger-ui.html` |
| 日志包名 | `com.atguigu.paymentdemo` | `com.zzg.payment` |
| 定时任务 | 硬编码 cron | `payment.task.order-check-cron`、`payment.task.refund-check-cron` |

### 9.2 配置文件迁移

以下文件已从 `payment-demo` 复制到 `payment-backend`：

- `src/main/resources/wxpay.properties`
- `src/main/resources/alipay-sandbox.properties`
- `apiclient_key.pem`（工程根目录）

`.gitignore` 已屏蔽：

```text
*.pem
src/main/resources/wxpay.properties
src/main/resources/alipay-sandbox.properties
```

### 9.3 配置优先级

- `application.yml` 里的 `wxpay.domain`、`wxpay.private-key-path`、`alipay.gateway-url`、`alipay.return-url` 优先级高于 `wxpay.properties` / `alipay-sandbox.properties`。
- 如果修改 properties 中的这几项但不生效，需要同步修改 `application.yml`，或者删除 YAML 中的重复项。
- 其他支付参数（商户号、序列号、APIv3 密钥、AppID、支付宝私钥/公钥等）由 properties 提供。

### 9.4 安全说明

- 两个 properties 和 `apiclient_key.pem` 包含沙箱商户凭据，已加入 `.gitignore`，不要提交到仓库。
- 生产环境建议改为环境变量、配置中心或 KMS，不要把密钥文件打进镜像。
- 原 `WxPayConfig` 中的 `wxPayNoSignClient`（`withValidator((response) -> true)`）相当于跳过应答验签，新实现已删除，统一由官方 `NotificationParser` 验签。

---

## 10. Bug 修复与行为变化清单

| # | 类型 | 位置 | 旧行为 | 新行为 |
|---|---|---|---|---|
| 1 | 🐞 修复 | 微信 v2 回调 | `createPaymentInfo(body)` 把 XML 当 JSON 用 Gson 解析，抛异常，支付日志丢失 | `completeWxV2Payment` 按 XML Map 落库，状态与日志同事务 |
| 2 | 🐞 修复 | 支付宝取消 | `closeOrder` 失败只 warn，随后仍把订单改成“已取消” | `closeOrder` 返回 false 时抛异常，不改状态 |
| 3 | 🐞 修复 | 微信/支付宝退款 | 未支付订单也能发起退款；同一订单可重复退款 | 只允许支付成功/退款异常重试；`hasActiveRefund` 拦截重复退款 |
| 4 | 🐞 修复 | 退款单创建 | `refundStatus` 为空，回写失败后定时任务永远扫不到 | 微信 `PROCESSING`，支付宝 `REFUND_PROCESSING` |
| 5 | 🐞 修复 | 微信退款通知 | 只处理 `SUCCESS/ABNORMAL`，`CLOSED` 会让订单停在“退款中” | `CLOSED` 映射为 `REFUND_ABNORMAL` |
| 6 | 🐞 修复 | 退款通知/查单 | 退款单状态无条件更新，乱序通知可回退 | 退款单只在 `PROCESSING` 时更新；订单只在 `REFUND_PROCESSING` 时更新 |
| 7 | 🐞 修复 | 支付通知 | 状态更新与支付日志分开提交 | `completeWxPayment/completeWxV2Payment/completeAliPayment` 同事务 |
| 8 | 🐞 修复 | 支付通知并发 | `ReentrantLock + sleep(5)`，单机有效且阻塞线程 | 数据库条件更新 `WHERE order_status='未支付'` |
| 9 | 🐞 修复 | 二维码复用 | 未支付订单永久复用 `codeUrl`，但微信二维码约 2 小时过期 | 只复用 2 小时内创建的未支付订单 |
| 10 | 🐞 修复 | 订单号 | 时间戳 + 3 位随机数，每秒仅 1000 种组合 | 时间戳 + 6 位随机数 |
| 11 | 🐞 修复 | v2 HTTP 客户端 | trust-all 跳过 HTTPS 证书校验，且无超时 | 使用 JDK 默认信任链；连接 5s、读取 10s 超时 |
| 12 | 🐞 修复 | 支付宝通知 | `trade_status` 非成功时返回 `failure`，支付宝会持续重试 | 已验签的非成功状态返回 `success`，只记录日志 |
| 13 | 🐞 修复 | 迟到支付 | 订单已关闭/取消后收到成功通知，只打“已处理” | 明确记录“迟到支付，需人工处理”错误日志 |
| 14 | 🐞 修复 | 定时任务 | 每次全表扫描未支付/处理中记录 | 查询增加 `limit 100` |
| 15 | 🐞 修复 | 更新时间 | `updateTime` 依赖数据库默认值，部分更新不生效 | `MetaObjectHandler` + 关键更新显式 `set(updateTime)` |
| 16 | 🔒 安全 | 测试接口 | `TestController` 暴露商户号；`/api/product/test` 为测试接口 | 删除 `TestController` 和 `/api/product/test` |
| 17 | 🔒 安全 | 微信 v3 验签 | 手写 `WechatPay2ValidatorForRequest`；另有跳过验签的 `wxPayNoSignClient` | 统一使用官方 `NotificationParser` |
| 18 | ⚠️ 变化 | 统一响应 | `R` 类，异常没有统一处理 | `ApiResponse<T>` record；`GlobalExceptionHandler` 统一 400/500 |
| 19 | ⚠️ 变化 | 实体时间字段 | `java.util.Date` | `LocalDateTime` + `@JsonFormat`，JSON 格式保持 `yyyy-MM-dd HH:mm:ss` |
| 20 | ⚠️ 变化 | 微信 v3 支付日志 `content` | 保存解密后的微信原始 JSON | 保存 SDK `Transaction` 对象序列化结果；字段结构可能不同 |
| 21 | ⚠️ 变化 | 支付宝支付日志 `trade_type` | `"电脑网站支付"` | 保持 `"电脑网站支付"`（未改变） |
| 22 | ⚠️ 变化 | Swagger | springfox `/swagger-ui.html` | springdoc `/swagger-ui.html`（内部跳转 `/swagger-ui/index.html`） |
| 23 | ⚠️ 变化 | 错误响应 | 异常可能直接 500，或返回 `R.error()` | 业务异常 HTTP 400 + `ApiResponse.fail(code, message)`；系统异常 HTTP 500 |

---

## 11. 接口清单

### 11.1 微信 v3

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/wx-pay/native/{productId}` | Native 下单 |
| POST | `/api/wx-pay/native/notify` | 支付通知 |
| POST | `/api/wx-pay/cancel/{orderNo}` | 取消订单 |
| GET | `/api/wx-pay/query/{orderNo}` | 查询订单 |
| POST | `/api/wx-pay/refunds/{orderNo}/{reason}` | 申请退款 |
| GET | `/api/wx-pay/query-refund/{refundNo}` | 查询退款 |
| POST | `/api/wx-pay/refunds/notify` | 退款通知 |
| GET | `/api/wx-pay/querybill/{billDate}/{type}` | 账单下载地址 |
| GET | `/api/wx-pay/downloadbill/{billDate}/{type}` | 下载账单 |

### 11.2 微信 v2

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/wx-pay-v2/native/{productId}` | v2 统一下单 |
| POST | `/api/wx-pay-v2/native/notify` | v2 XML 通知 |

### 11.3 支付宝

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/ali-pay/trade/page/pay/{productId}` | 电脑网站支付下单 |
| POST | `/api/ali-pay/trade/notify` | 支付通知 |
| POST | `/api/ali-pay/trade/close/{orderNo}` | 关闭交易 |
| GET | `/api/ali-pay/trade/query/{orderNo}` | 查询交易 |
| POST | `/api/ali-pay/trade/refund/{orderNo}/{reason}` | 申请退款 |
| GET | `/api/ali-pay/trade/fastpay/refund/{orderNo}` | 查询退款 |
| GET | `/api/ali-pay/bill/downloadurl/query/{billDate}/{type}` | 账单下载地址 |

### 11.4 订单与商品

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/order-info/list` | 订单列表 |
| GET | `/api/order-info/query-order-status/{orderNo}` | 查询订单状态 |
| GET | `/api/product/list` | 商品列表 |

接口文档：`http://localhost:8090/swagger-ui.html`

---

## 12. 运行与验证

### 12.1 启动

```bash
cd d:\pro\payment-backend
mvn spring-boot:run
```

启动成功日志：

```text
Tomcat started on port 8090 (http) with context path '/'
Started PaymentBackendApplication in 3.272 seconds
```

### 12.2 数据库

默认连接与原工程一致：

```yaml
jdbc:mysql://192.168.136.128:3306/payment_demo
username: root
```

如果使用本机 MySQL，启动前覆盖环境变量：

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/payment_demo?serverTimezone=Asia/Shanghai&characterEncoding=utf-8&useSSL=false"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的密码"
mvn spring-boot:run
```

### 12.3 注意事项

- 微信官方 SDK 启动时会下载平台证书，需要网络和有效的商户凭据。
- 当前环境测试 `192.168.136.128:3306` 为不可达，接口和定时任务会报 `Communications link failure`，启动 MySQL 虚拟机后即可。
- 启动日志里的 `please remove commons-logging.jar` 来自 Apache HttpClient，不影响运行。

---

## 13. 未完成项与后续建议

1. **数据库唯一索引**：建议补 `t_order_info.order_no`、`t_refund_info.refund_no` 唯一索引。
2. **退款渠道字段**：建议 `t_refund_info` 增加 `payment_type`，替代当前用不同状态值区分渠道的写法。
3. **支付宝退款补偿**：建议增加支付宝退款查单任务，处理“接口成功但本地回写失败”的情况。
4. **订单列表分页**：`listOrderByCreateTimeDesc` 仍返回全表，建议改为 `Page`。
5. **v3 支付日志原文**：建议把通知原始 `body` 传入 `completeWxPayment`，让 `content` 保存原始 JSON，便于审计。
6. **测试**：建议补状态机非法流转、重复通知幂等、退款重复申请、金额校验的单元测试。
7. **v2 partner key**：使用 v2 前必须在 `wxpay.properties` 或环境变量中补 `wxpay.partner-key`。
8. **profile**：`spring.profiles.active: local` 目前没有对应的 `application-local.yml`，可删除或补齐。

---

## 14. 关键文件索引

| 内容 | 路径 |
|---|---|
| 启动类 | `src/main/java/com/zzg/payment/PaymentBackendApplication.java` |
| 状态机 | `src/main/java/com/zzg/payment/service/OrderInfoService.java` |
| 微信支付 | `src/main/java/com/zzg/payment/service/WxPayService.java` |
| 支付宝 | `src/main/java/com/zzg/payment/service/AliPayService.java` |
| 支付日志 | `src/main/java/com/zzg/payment/service/PaymentInfoService.java` |
| 退款 | `src/main/java/com/zzg/payment/service/RefundInfoService.java` |
| 微信配置 | `src/main/java/com/zzg/payment/config/WxPayConfiguration.java` |
| 微信属性 | `src/main/java/com/zzg/payment/config/WxPayProperties.java` |
| 支付宝配置 | `src/main/java/com/zzg/payment/config/AlipayConfiguration.java` |
| 统一响应 | `src/main/java/com/zzg/payment/common/api/ApiResponse.java` |
| 全局异常 | `src/main/java/com/zzg/payment/common/exception/GlobalExceptionHandler.java` |
| 主配置 | `src/main/resources/application.yml` |
| v2 回调 | `src/main/java/com/zzg/payment/controller/WxPayV2Controller.java` |
| 定时任务 | `src/main/java/com/zzg/payment/task/WxPayTask.java`、`AliPayTask.java` |
