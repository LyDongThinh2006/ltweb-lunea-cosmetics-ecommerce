# LUNEA – Đặc tả kỹ thuật website thương mại điện tử mỹ phẩm

> Java Servlet + JSP · JPA/Hibernate · PostgreSQL · Một cửa hàng, một kho
> Nguồn thiết kế: `LUNEA_ClassDiagram_WithCoupon.drawio` (29 class nghiệp vụ, 8 enum)
> Hướng dữ liệu: **Entity-Code-First** (Hibernate tạo bảng từ Entity)
> Nhóm thực hiện: 4 sinh viên · Bản đã giản lược, chuẩn bị lập trình
> Class Diagram là mô hình nghiệp vụ; Entity triển khai có thể bổ sung khóa, mapping, `version`, `archived` mà không cần đưa các chi tiết kỹ thuật vào sơ đồ.
> Quy ước: **BẮT BUỘC** là yêu cầu phải đạt; **NÊN CÓ** / **CÓ THỂ BỎ QUA** chỉ làm khi luồng chính ổn định. Mức độ 1–2 xem mục 1.3.
> Tham chiếu *Murach's Java Servlets and JSP, 3rd ed.* và slide trong `docs/bai-giang/`. Ví dụ trong sách dùng Java EE, EclipseLink và MySQL. LUNEA áp dụng các mẫu tương ứng với Jakarta, Hibernate và PostgreSQL.


> **Mốc nền tảng hiện tại:** Maven WAR/Tomcat, Docker PostgreSQL, DataSource JNDI, Hibernate và trang chủ tĩnh. `BrandDAO` là mẫu CRUD bằng JPA cho `BrandEntity`. Các mục sau mô tả đích thiết kế đầy đủ.

## Mục lục

1. Phạm vi và vai trò
2. Công nghệ
3. Kiến trúc và cấu trúc thư mục
4. Mô hình Entity
5. Cơ sở dữ liệu (Entity-Code-First)
6. DTO
7. DAO và Transaction
8. Service và quy tắc nghiệp vụ
9. Controller (Servlet) và URL
10. Validation
11. JSP / DTO
12. Xử lý Exception
13. Session
14. Bảo mật
15. Đồng bộ dữ liệu và tương tranh
16. Cấu hình, logging, hiệu năng
17. Kiểm thử
18. Quy trình làm việc nhóm
19. Quyết định đã chốt
20. Quy chuẩn code

---

## 1. Phạm vi và vai trò

### 1.1. Chức năng

| Module | Chức năng |
|---|---|
| Tài khoản | Đăng ký, đăng nhập, đăng xuất, hồ sơ, đổi mật khẩu, khóa tài khoản |
| Địa chỉ | CRUD địa chỉ, chọn mặc định, chọn RegionEntity theo cấp |
| Danh mục hàng | Sản phẩm, biến thể, thuộc tính, ảnh, thương hiệu, danh mục, loại da |
| Mua sắm | Tìm kiếm, lọc, giỏ hàng, wishlist, đánh giá |
| Đơn hàng | Đặt hàng, coupon, phí ship, thanh toán, theo dõi trạng thái, hủy |
| Kho | Tồn kho, cảnh báo dưới ngưỡng, nhà cung cấp, phiếu nhập |
| Quản trị | Nhân viên, vai trò, coupon, phương thức vận chuyển, ẩn đánh giá |

**Ngoài phạm vi:** trả hàng sau khi nhận, lịch sử từng lần đổi trạng thái đơn, giao hàng thất bại/giao lại, thanh toán online tự động, ví điện tử, quản lý lô/hạn sử dụng, nhiều chi nhánh (Store), class Refund, khuyến mãi nâng cao, điểm thưởng, hạng thành viên, theo dõi vận đơn, quên mật khẩu qua email, "ghi nhớ đăng nhập".

### 1.2. Vai trò và quyền

Khách vãng lai chưa đăng nhập. `CustomerEntity` và `EmployeeEntity` kế thừa `UserEntity`. Vai trò nhân viên lấy từ bảng `roles`.

| Chức năng | Vãng lai | CustomerEntity | SALES | WAREHOUSE | ADMIN |
|---|:-:|:-:|:-:|:-:|:-:|
| Xem, tìm sản phẩm | ✔ | ✔ | ✔ | ✔ | ✔ |
| Giỏ hàng tạm (session) | ✔ | | | | |
| Giỏ hàng, đặt hàng, hủy đơn, wishlist, đánh giá | | ✔ | | | |
| Quản lý đơn, thanh toán | | | ✔ | | ✔ |
| Quản lý sản phẩm, đánh giá | | | ✔ | | ✔ |
| Tồn kho, nhà cung cấp, nhập hàng | | | | ✔ | ✔ |
| CouponEntity, ShippingMethodEntity | | | | | ✔ |
| Nhân viên, vai trò, khóa tài khoản | | | | | ✔ |

Ba vai trò cố định `ADMIN`, `SALES`, `WAREHOUSE` do DataSeederConfig tạo. ADMIN phân công vai trò, không tạo/sửa/xóa mã vai trò tùy ý. Không khóa hoặc hạ quyền ADMIN hoạt động cuối cùng.

### 1.3. Mức độ ưu tiên

- **Mức 1 – BẮT BUỘC:** luồng mua bán, tồn kho, nhập hàng, phân quyền, validation, transaction và kiểm thử nghiệp vụ.
- **Mức 2 – NÊN CÓ:** wishlist, đánh giá, dashboard, ảnh upload, kiểm tra giá/giỏ thay đổi giữa hai lần xem checkout, unit test và tối ưu hiệu năng. Làm sau luồng COD, coupon và chuyển khoản thủ công.
- **Ngoài phạm vi bản này:** tự động hủy đơn, đồng bộ nhiều tab phía trình duyệt, tự retry deadlock, tích hợp cổng thanh toán, hệ thống phân quyền động. Không viết code cho các phần này.

| Nội dung | Mức 1 | Mức 2 |
|---|---|---|
| Transaction | begin, commit, rollback, đóng EntityManager | |
| Tương tranh | Trừ kho nguyên tử, khóa giỏ và đơn, chống đặt trùng; khóa coupon khi sử dụng | Version trên form quản trị, kiểm tra giỏ/giá cũ |
| Security | BCrypt, CSRF cho POST, phân quyền, quyền sở hữu, escape output | Header bảo mật, giới hạn đăng nhập sai |
| Schema | Hibernate `update` (dev); báo nhóm khi đổi Entity | |
| Ảnh | Đường dẫn ảnh cục bộ | Upload có kiểm tra loại/dung lượng |
| Logging | Log lỗi hệ thống | Log đăng nhập, đặt/hủy đơn |
| Kiểm thử | Kiểm thử tay, gồm các giao dịch đồng thời quan trọng | Unit/integration test tự động |

---

## 2. Công nghệ

| Lớp | Công nghệ |
|---|---|
| Ngôn ngữ, build | JDK 21 (LTS), Maven, WAR |
| Server | Apache Tomcat 10.1 (`jakarta.*`) |
| Web | Servlet 6.0, JSP 3.1, JSTL 3.0, EL 5.0 |
| ORM | JPA 3.1, Hibernate 6.6.x |
| CSDL | PostgreSQL 16 chạy bằng Docker Compose, pool JDBC qua Tomcat JNDI; bảng do Hibernate tạo |
| Validation | Jakarta Bean Validation 3.0, Hibernate Validator 8 |
| Bảo mật | jBCrypt |
| Log | SLF4J + Logback |
| Giao diện | HTML5, CSS3, JavaScript thuần; Bootstrap 5 cục bộ khi tích hợp giao diện chung |
| Test | JUnit 5, PostgreSQL test riêng |

Không dùng Spring/Spring Boot. Servlet, Persistence và Bean Validation dùng `jakarta.*`. JNDI và JDBC dùng `javax.naming` và `javax.sql` của JDK.

### 2.1. Áp dụng Murach

| Chương | Chủ đề | Áp dụng trong LUNEA |
|---|---|---|
| 1–2 | Web application, Model 1 / Model 2 (MVC) | Mục 3 |
| 3 | NetBeans, Tomcat | Chỉ tham khảo build, deploy (mục 16.4) |
| 4 | HTML5, CSS3 | FormDTO, input (mục 10, 11) |
| 5 | Servlet: GET/POST, forward, redirect, validation, `web.xml`, lỗi | Mục 9, 10, 12 |
| 6, 8, 9 | JSP, JavaBean, EL, JSTL | Mục 11. LUNEA **không** dùng scriptlet, `jsp:useBean` dù chương 6 có trình bày |
| 10 | Custom tag | Tag file cho layout |
| 7 | Session, cookie | Mục 13 |
| 11–12 | SQL, JDBC và connection pool | Tomcat cấp DataSource qua JNDI. DAO dùng JDBC cho truy vấn SQL đặc thù của PostgreSQL. Xem slide 12.32–38. |
| 13 | JPA | Mặc định cho CRUD và truy vấn thông thường. JPA quản lý mapping, schema và transaction, theo slide 13.19–39 và bản `UserDB` viết lại ở trang PDF 468–471. |
| 16–17 | Hạn chế truy cập, bảo mật, băm mật khẩu | Mục 14. LUNEA dùng filter + session thay cho security realm của container |
| 18 | HTTP request, response | Status code (mục 9.5) |
| 19 | Listener | Mục 16.1 |
| 20 | Filter | Mục 12.3, 13.3, 14 |
| 22–23 | Music Store bản JDBC và bản JPA | Mẫu phân lớp và chuyển DAO nghiệp vụ sang JPA, xem trang PDF 690–691 và 710. |

---

## 3. Kiến trúc và cấu trúc thư mục

### 3.1. Model 2 (MVC)

```
Browser
  │ HTTP request
  ▼
Filter (encoding/header → đăng nhập, quyền → CSRF)
  ▼
CONTROLLER  Servlet ──gọi──► MODEL  Service ──► DAO ──► JDBC/JPA ──► PostgreSQL
  │ request.setAttribute()           (Entity, DTO)
  │ forward
  ▼
VIEW  JSP + EL + JSTL ──► HTML response
```

| Thành phần | Được làm | Không được làm |
|---|---|---|
| JSP (DTO) | Hiển thị dữ liệu đã chuẩn bị, bằng JSTL/EL | Scriptlet, JPQL, nghiệp vụ, gọi DAO/Service |
| Controller (Servlet) | Đọc tham số, validate đầu vào, tạo DTO, gọi Service, set attribute, forward/redirect | JPQL, mở transaction, tính tiền, trừ kho |
| Service (Model) | Nghiệp vụ, kiểm tra chủ sở hữu, transaction chung cho luồng nhiều bước | Dùng `HttpServletRequest`, `HttpSession` |
| DAO (Model) | Dùng JPA cho CRUD và truy vấn thông thường. Tự quản lý transaction cho CRUD độc lập. Dùng tài nguyên do Service cấp trong luồng nhiều bước. | Commit riêng một phần của luồng nhiều bước, nghiệp vụ cấp luồng |
| Entity (Model) | Dữ liệu, mapping, quy tắc nội tại | Gọi DAO, biết về HTTP |
| Filter | Việc chung cho nhiều URL | Nghiệp vụ đơn hàng, sản phẩm, thanh toán |

Controller, Filter, Service **không lưu dữ liệu riêng của người dùng trong instance field**: một instance phục vụ nhiều request đồng thời. Field chỉ chứa đối tượng không trạng thái (Service, DAO).

Service và DAO tạo trực tiếp bằng `new`, không cần interface, `Impl` hay registry:

```java
private final CheckoutService checkoutService = new CheckoutService();
```

### 3.2. Thư mục

```
lunea/
├── pom.xml
├── docker-compose.yml
├── README.md
└── src/
    ├── main/java/com/lunea/
    │   ├── entity/          29 Entity nghiệp vụ
    │   │   └── enums/      8 enum
    │   ├── dao/
    │   ├── service/
    │   ├── dto/            FormDTO, DTO, SessionUserDTO
    │   ├── controller/     auth/ client/ admin/ + BaseController
    │   ├── filter/         CommonFilter, AuthFilter, CsrfFilter
    │   ├── listener/       AppContextListener
    │   ├── exception/      AppException và 4 lớp con
    │   ├── config/         JpaConfig, DataSeederConfig
    │   └── util/           TransactionUtil, ValidationUtil, ParamsUtil, PasswordUtil, CsrfUtil, FlashUtil
    ├── main/resources/
    │   ├── META-INF/persistence.xml
    │   └── logback.xml
    ├── main/webapp/
    │   ├── META-INF/context.xml
    │   ├── assets/         css/ js/ images/
    │   └── WEB-INF/        web.xml, tags/, views/{fragments,auth,client,admin,error}/
    └── test/
        ├── java/com/lunea/
        └── resources/META-INF/persistence.xml
```

| Package | Mức | Trách nhiệm | Ghi chú |
|---|---|---|---|
| `entity`, `entity.enums` | BẮT BUỘC | Entity (cũng là định nghĩa bảng), enum | Enum tách package con cho dễ tìm |
| `dao` | BẮT BUỘC | Truy vấn | Chỉ tạo DAO khi có truy vấn riêng; không cần DAO cho entity con như `OrderItemEntity` |
| `service` | BẮT BUỘC | Nghiệp vụ, transaction | Gộp theo module |
| `controller` | BẮT BUỘC | Controller | |
| `filter` | BẮT BUỘC | Việc chung theo URL | 3 filter |
| `dto` | BẮT BUỘC | Dữ liệu vào, ra | Chỉ tạo DTO hiển thị khi màn hình cần |
| `config` | BẮT BUỘC | Khởi tạo JPA, dữ liệu ban đầu | |
| `util` | BẮT BUỘC | Tiện ích dùng chung | Gồm cả validation |
| `exception` | NÊN CÓ | Lỗi nghiệp vụ | Bỏ thì mỗi Controller phải tự xử lý lỗi |
| `listener` | NÊN CÓ | Mở, đóng `EntityManagerFactory` | |
| `mapper` | CÓ THỂ BỎ QUA | Đã bỏ: dùng `XxxDTO.from(entity)` | Mapping nằm trong DTO |
| `validation` | CÓ THỂ BỎ QUA | Đã gộp vào `util` | Chỉ có vài class |

| Class | Mức | Lý do / ảnh hưởng nếu bỏ |
|---|---|---|
| `TransactionUtil` | BẮT BUỘC | Tránh lặp begin/commit/rollback; bỏ thì dễ quên rollback hoặc close |
| `BaseController` | NÊN CÓ | Xử lý lỗi, flash, forward tại một chỗ |
| `ServiceRegistry` | CÓ THỂ BỎ QUA | Đã bỏ; dùng `new`. Ảnh hưởng: khó thay Service giả khi test Controller |
| `Mapper` | CÓ THỂ BỎ QUA | Đã bỏ |
| `RequestLogFilter` | CÓ THỂ BỎ QUA | Đã bỏ khỏi cấu hình chính |
| `EncodingFilter` + `SecurityHeadersFilter` | NÊN CÓ | Gộp thành `CommonFilter` |
| `AuthFilter` + `RoleFilter` | BẮT BUỘC | Gộp thành `AuthFilter` |
| `CsrfFilter` | BẮT BUỘC | Giữ riêng vì áp dụng cho mọi POST |
| `ConflictException`, `OutOfStockException`, `UnauthorizedException` | CÓ THỂ BỎ QUA | Dùng `BusinessException` với thông báo; filter tự xử lý chưa đăng nhập |

### 3.3. Dependency chính (`pom.xml`)

```xml
<packaging>war</packaging>
<properties>
  <maven.compiler.release>21</maven.compiler.release>
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>
<build>
  <finalName>lunea</finalName>
  <plugins>
    <plugin><groupId>org.apache.maven.plugins</groupId><artifactId>maven-compiler-plugin</artifactId><version>3.13.0</version></plugin>
    <plugin><groupId>org.apache.maven.plugins</groupId><artifactId>maven-war-plugin</artifactId><version>3.4.0</version></plugin>
  </plugins>
</build>
```

IDE, Maven và Tomcat của cả nhóm phải cùng chạy trên JDK 21 (kiểm tra bằng `mvn -version`).

Phiên bản chính xác nằm trong `pom.xml`.

| Artifact | Version | Scope |
|---|---|---|
| `jakarta.servlet:jakarta.servlet-api` | 6.0.0 | provided |
| `jakarta.servlet.jsp:jakarta.servlet.jsp-api` | 3.1.1 | provided |
| `jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api` | 3.0.0 | compile |
| `org.glassfish.web:jakarta.servlet.jsp.jstl` | 3.0.1 | compile |
| `org.projectlombok:lombok` | 1.18.42 | provided; annotation processor trong compiler plugin |
| `org.hibernate.orm:hibernate-core` | 6.6.x | compile |
| `org.hibernate.validator:hibernate-validator` | 8.0.x | compile |
| `org.postgresql:postgresql` | 42.7.x | provided, driver đặt trong `lib/` của Tomcat |
| `org.mindrot:jbcrypt` | 0.4 | compile |
| `ch.qos.logback:logback-classic` | 1.5.x | runtime |
| `org.junit.jupiter:junit-jupiter` | 5.10.x | test |

---

## 4. Mô hình Entity

### 4.1. Quy ước

Class Diagram chỉ biểu diễn nghiệp vụ. Không thêm các field tính toán subtotal, discountAmount, shippingFee, finalTotal vào OrderEntity; không thêm bản chụp địa chỉ vào OrderEntity. Getter tính toán không tạo cột với JPA field access.

- **Entity-Code-First:** Entity trong `com.lunea.entity` là nguồn duy nhất định nghĩa bảng.
- Mỗi Entity có `@Entity`, `@Table(name=...)`, khóa `@Id`, constructor không tham số (`protected` trở lên), getter, và setter hoặc method thay đổi trạng thái cho trường được phép sửa.
- Khóa chính `Long id`, `GenerationType.IDENTITY`.
- Mọi `@ManyToOne`, `@OneToOne` đặt `fetch = FetchType.LAZY`.
- Enum lưu bằng `@Enumerated(EnumType.STRING)`.
- Tiền dùng `BigDecimal`, `@Column(precision = 15, scale = 2)`; nhập tiền nguyên đồng VNĐ, làm tròn giảm phần trăm đến đồng; so sánh bằng `compareTo`.
- Thời gian dùng `LocalDateTime`; ngày dùng `LocalDate`. JVM đặt `-Duser.timezone=Asia/Ho_Chi_Minh`.
- Không dùng `CascadeType.ALL` trên `@ManyToOne`/`@ManyToMany`.
- `equals/hashCode` theo id (an toàn với proxy); không đưa quan hệ vào `toString`.
- Không `setStatus()` tùy tiện: dùng method chuyển trạng thái.

### 4.2. Danh sách entity

| Entity → bảng | Thuộc tính | Quan hệ JPA |
|---|---|---|
| `UserEntity` → users | fullName, email, passwordHash, phone, status | abstract, `JOINED` |
| `CustomerEntity` → customers | dateOfBirth, gender, createdAt | N-1 SkinTypeEntity (tùy chọn) |
| `EmployeeEntity` → employees | hireDate | N-1 RoleEntity |
| `RoleEntity` → roles | name, description | |
| `RegionEntity` → regions | name, level | N-1 parent (tự tham chiếu) |
| `AddressEntity` → addresses | receiverName, receiverPhone, street, isDefault | N-1 CustomerEntity, N-1 ward (RegionEntity) |
| `SkinTypeEntity` → skin_types | name, description | |
| `BrandEntity` → brands | name, origin, logoUrl, description | |
| `CategoryEntity` → categories | name, slug, description | N-1 parent |
| `ProductEntity` → products | name, slug, description, ingredients, usageGuide, status | N-1 BrandEntity, CategoryEntity; N-N SkinTypeEntity; 1-N variants, images |
| `ProductVariantEntity` → product_variants | sku, variantName, price, isActive | N-1 ProductEntity |
| `ProductImageEntity` → product_images | url, isPrimary, sortOrder | N-1 ProductEntity; N-1 ProductVariantEntity (tùy chọn) |
| `ProductAttributeEntity` → product_attributes | name | |
| `ProductAttributeValueEntity` → product_attribute_values | value | N-1 ProductAttributeEntity |
| `ProductVariantAttributeEntity` → product_variant_attributes | | N-1 ProductVariantEntity, ProductAttributeValueEntity |
| `ReviewEntity` → reviews | rating, comment, isHidden | N-1 CustomerEntity, ProductEntity |
| `InventoryEntity` → inventories | quantity, minThreshold | 1-1 ProductVariantEntity |
| `SupplierEntity` → suppliers | name, phone, email, address | |
| `PurchaseOrderEntity` → purchase_orders | orderCode, status, createdAt | N-1 SupplierEntity, createdBy; 1-N items |
| `PurchaseOrderItemEntity` → purchase_order_items | quantity, unitCost | N-1 PurchaseOrderEntity, ProductVariantEntity |
| `CartEntity` → carts | | 1-1 CustomerEntity; 1-N items |
| `CartItemEntity` → cart_items | quantity | N-1 CartEntity, ProductVariantEntity |
| `WishlistEntity` → wishlists | updatedAt | 1-1 CustomerEntity (mỗi khách tối đa một WishlistEntity); 1-N items |
| `WishlistItemEntity` → wishlist_items | addedAt | N-1 WishlistEntity, ProductEntity |
| `ShippingMethodEntity` → shipping_methods | name, baseFee, estimatedDays, isActive | |
| `CouponEntity` → coupons | code, discountType, discountValue, minOrderValue, startDate, endDate, usageLimit, usedCount, isActive | |
| `OrderEntity` → orders | orderCode, status, note, createdAt | N-1 CustomerEntity, shippingAddress, ShippingMethodEntity, CouponEntity (tùy chọn), staff (tùy chọn); 1-N items |
| `OrderItemEntity` → order_items | productName, variantName, sku, quantity, unitPrice | N-1 OrderEntity, ProductVariantEntity |
| `PaymentEntity` → payments | method, status, amount, transactionCode, paidAt | N-1 OrderEntity |

### 4.3. Enum

| Enum trong code | Giá trị |
|---|---|
| `EGender` | MALE, FEMALE, OTHER |
| `EUserStatus` | ACTIVE, LOCKED |
| `EProductStatus` | ACTIVE, HIDDEN |
| `EPurchaseStatus` | DRAFT, ORDERED, RECEIVED, CANCELED |
| `EOrderStatus` | WAITING_PAYMENT, WAITING_CONFIRMATION, PACKING, SHIPPING, COMPLETED, CANCELED |
| `EPaymentMethod` | COD, BANK_TRANSFER, VNPAY |
| `EPaymentStatus` | PENDING, COMPLETED, FAILED, CANCELED, REFUNDED |
| `EDiscountType` | PERCENTAGE, FIXED_AMOUNT |

### 4.4. Thuộc tính kỹ thuật bổ sung ngoài class diagram

| Thuộc tính | Entity | Mức | Lý do |
|---|---|---|---|
| `@Version long version` | InventoryEntity | 1 | Tránh ghi đè tồn kho; bulk update tăng version |
| `@Version long version` | ProductEntity, ProductVariantEntity, CouponEntity, OrderEntity, PurchaseOrderEntity | 2 | Tùy chọn cho form quản trị cũ; code mẫu có thể giữ |
| `boolean archived` | AddressEntity | 1 | Sửa địa chỉ đã dùng trong đơn thì tạo bản mới, ẩn bản cũ |

InventoryEntity luôn có version. Nếu bỏ version ở Entity khác, bỏ field tương ứng khỏi FormDTO và logic kiểm tra ở mục 15.5. Không đưa version hay archived vào Class Diagram nghiệp vụ.

### 4.4b. Khác biệt giữa class diagram và mapping JPA

| Vị trí | Diagram | Mapping trong đặc tả | Đề xuất thống nhất |
|---|---|---|---|
| OrderItemEntity, CartItemEntity, WishlistItemEntity, PurchaseOrderItemEntity | Không có thuộc tính trỏ về cha | Thêm `order`, `cart`, `wishlist`, `purchaseOrder` | Cần cho `mappedBy`; association đã có, chỉ bổ sung vào code |
| AddressEntity | Không có `customer` | Thêm `customer` | Quan hệ CustomerEntity–AddressEntity đã có |
| OrderEntity – EmployeeEntity | Có association, không có tên | `staff` | Chốt tên |
| Khung enum | `EGender`, `EOrderStatus`, `EDiscountType`... | Giống diagram | Đã thống nhất |

Các field mapping này chỉ bổ sung vào code; không cần ghi lại các association đã thể hiện trong diagram.

### 4.5. Code mẫu

Mỗi Entity tự khai báo khóa chính. Dùng Lombok để sinh getter và constructor không tham số `protected`;
không dùng `@Data` hoặc đưa quan hệ JPA vào equals/hashCode/toString tự sinh.


```java
@Entity(name = "SalesOrder")          // Giữ alias SalesOrder cho các truy vấn JPQL
@Table(name = "orders")
public class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() { return id; }
    @Column(nullable = false, unique = true, length = 30)
    private String orderCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipping_address_id")
    private AddressEntity shippingAddress;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ShippingMethodEntity shippingMethod;

    @ManyToOne(fetch = FetchType.LAZY)
    private CouponEntity coupon;

    @ManyToOne(fetch = FetchType.LAZY)
    private EmployeeEntity staff;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private EOrderStatus status;

    private String note;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items = new ArrayList<>();

    @Version private long version;

    protected OrderEntity() { }

    public static OrderEntity create(String code, CustomerEntity customer, AddressEntity address,
                               ShippingMethodEntity method, EOrderStatus initial, String note) {
        OrderEntity o = new OrderEntity();
        o.orderCode = code;
        o.customer = customer;
        o.shippingAddress = address;
        o.shippingMethod = method;
        o.status = initial;
        o.note = note;
        o.createdAt = LocalDateTime.now();
        return o;
    }

    public void addItem(ProductVariantEntity variant, int quantity) {
        items.add(OrderItemEntity.snapshotOf(this, variant, quantity));
    }

    public BigDecimal getSubtotal() {
        return items.stream().map(OrderItemEntity::getLineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getDiscountAmount() {
        return coupon == null ? BigDecimal.ZERO : coupon.discountFor(getSubtotal(), createdAt);
    }

    public BigDecimal getShippingFee() { return shippingMethod.getBaseFee(); }

    public BigDecimal getFinalTotal() {
        return getSubtotal().subtract(getDiscountAmount()).add(getShippingFee());
    }

    public void applyCoupon(CouponEntity c) { this.coupon = c; }

    public void changeStatus(EOrderStatus next, EmployeeEntity by) {
        if (!status.canMoveTo(next))
            throw new BusinessException("Không thể chuyển từ " + status + " sang " + next);
        status = next;
        if (by != null) staff = by;
    }
}
```

```java
public enum EOrderStatus {
    WAITING_PAYMENT, WAITING_CONFIRMATION, PACKING, SHIPPING, COMPLETED, CANCELED;

    public boolean canMoveTo(EOrderStatus next) {
        return switch (this) {
            case WAITING_PAYMENT      -> next == WAITING_CONFIRMATION || next == CANCELED;
            case WAITING_CONFIRMATION -> next == PACKING || next == CANCELED;
            case PACKING              -> next == SHIPPING || next == CANCELED;
            case SHIPPING             -> next == COMPLETED;
            case COMPLETED, CANCELED  -> false;
        };
    }
}
```

```java
public static OrderItemEntity snapshotOf(OrderEntity order, ProductVariantEntity v, int quantity) {
    OrderItemEntity i = new OrderItemEntity();
    i.order       = order;
    i.variant     = v;
    i.productName = v.getProduct().getName();
    i.variantName = v.getVariantName();
    i.sku         = v.getSku();
    i.unitPrice   = v.getPrice();
    i.quantity    = quantity;
    return i;
}
public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
```

```java
// trong CouponEntity
public BigDecimal discountFor(BigDecimal subtotal, LocalDateTime at) {
    if (at.isBefore(startDate) || at.isAfter(endDate)
            || subtotal.compareTo(minOrderValue) < 0) return BigDecimal.ZERO;
    BigDecimal d = switch (discountType) {
        case PERCENTAGE   -> subtotal.multiply(discountValue)
                                     .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        case FIXED_AMOUNT -> discountValue;
    };
    return d.min(subtotal);
}

// Chỉ gọi khi đang giữ khóa CouponEntity trong transaction.
public void consumeUsage(BigDecimal subtotal, LocalDateTime at) {
    if (!isActive || at.isBefore(startDate) || at.isAfter(endDate)
            || subtotal.compareTo(minOrderValue) < 0
            || (usageLimit != null && usedCount >= usageLimit)) {
        throw new BusinessException("Mã giảm giá không hợp lệ hoặc hết lượt");
    }
    usedCount++;
}

public void releaseUsage() {
    if (usedCount <= 0) throw new IllegalStateException("Lượt coupon không hợp lệ");
    usedCount--;
}
```

---

## 5. Cơ sở dữ liệu (Entity-Code-First)

### 5.1. Nguyên tắc

- **Không viết DDL**, không dùng migration. Hibernate tạo và cập nhật bảng từ Entity khi ứng dụng khởi động.
- Cấu hình chạy: `hibernate.hbm2ddl.auto=update`. Không dùng `create`, `create-drop` khi chạy thường.
- `docker-compose.yml` chạy PostgreSQL 16. Image tạo database `ltweb_lunea_db` theo `POSTGRES_DB` khi volume khởi tạo lần đầu.
- Không dùng `schema.sql`, `data.sql`, `import.sql` hoặc mount script SQL. Dữ liệu ban đầu tạo bằng Java `DataSeederConfig`.

```
Docker Compose: PostgreSQL 16 tạo database rỗng ltweb_lunea_db
        ↓
Tomcat tạo DataSource jdbc/lunea từ META-INF/context.xml
        ↓
Khởi động Tomcat → AppContextListener → tạo EntityManagerFactory
        ↓
Hibernate đọc Entity → tạo bảng còn thiếu
        ↓
DataSeederConfig thêm dữ liệu ban đầu (chỉ khi chưa có)
```

### 5.2. Mapping ví dụ

```java
package com.lunea.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "product_variants",
       indexes = @Index(name = "ix_variant_product", columnList = "product_id"))
@Check(constraints = "price >= 0")
public class ProductVariantEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() { return id; }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(nullable = false, unique = true, length = 50)
    private String sku;

    @Column(nullable = false, length = 150)
    private String variantName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean isActive = true;

    @Version
    private long version;

    protected ProductVariantEntity() { }

    public ProductVariantEntity(ProductEntity product, String sku, String variantName, BigDecimal price) {
        this.product = product;
        this.sku = sku;
        update(variantName, price, true);
    }

    public void update(String variantName, BigDecimal price, boolean active) {
        this.variantName = variantName;
        this.price = price;
        this.isActive = active;
    }

    public boolean isSellable() { return isActive && product.getStatus() == EProductStatus.ACTIVE; }
    public ProductEntity getProduct()  { return product; }
    public String getSku()       { return sku; }
    public String getVariantName() { return variantName; }
    public BigDecimal getPrice() { return price; }
    public long getVersion()     { return version; }
}
```

```java
// OneToMany – ManyToOne (trong ProductEntity)
@OneToMany(mappedBy = "product", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
private List<ProductVariantEntity> variants = new ArrayList<>();

// ManyToMany: Hibernate tự tạo bảng nối, không cần Entity
@ManyToMany
@JoinTable(name = "product_skin_types",
           joinColumns = @JoinColumn(name = "product_id"),
           inverseJoinColumns = @JoinColumn(name = "skin_type_id"))
private Set<SkinTypeEntity> forSkinTypes = new HashSet<>();

// OneToOne (trong InventoryEntity)
@OneToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "variant_id", nullable = false, unique = true)
private ProductVariantEntity variant;
```

Diagram ghi `List<SkinTypeEntity>`; dùng `Set` để Hibernate cập nhật bảng nối gọn hơn.

### 5.3. Ràng buộc khai báo trên Entity

| Entity → bảng | Khai báo |
|---|---|
| UserEntity → users | `email` unique (Service lưu chữ thường) |
| RoleEntity, SkinTypeEntity, BrandEntity, ShippingMethodEntity, ProductAttributeEntity | `name` unique |
| CategoryEntity, ProductEntity | `slug` unique |
| ProductVariantEntity | `sku` unique; check `price >= 0` |
| ProductAttributeValueEntity → product_attribute_values | unique (attribute_id, value) |
| ProductVariantAttributeEntity → product_variant_attributes | unique (variant_id, attribute_value_id) |
| ReviewEntity | unique (customer_id, product_id); check `rating between 1 and 5` |
| InventoryEntity → inventories | `variant_id` unique; check `quantity >= 0 and min_threshold >= 0` |
| PurchaseOrderEntity, OrderEntity | `orderCode` unique |
| PurchaseOrderItemEntity | unique (purchase_order_id, variant_id); check `quantity > 0 and unit_cost >= 0` |
| CartEntity | `customer_id` unique |
| CartItemEntity | unique (cart_id, variant_id); check `quantity between 1 and 99` |
| WishlistEntity | `customer_id` unique |
| WishlistItemEntity | unique (wishlist_id, product_id) |
| CouponEntity | `code` unique; check `discount_value > 0 and min_order_value >= 0 and used_count >= 0 and (usage_limit is null or (usage_limit > 0 and used_count <= usage_limit)) and start_date < end_date and (discount_type <> 'PERCENTAGE' or discount_value <= 100)` |
| OrderItemEntity | check `quantity > 0 and unit_price >= 0` |
| PaymentEntity | `transactionCode` unique (cho phép null); check `amount >= 0` |
| ShippingMethodEntity | check `base_fee >= 0 and estimated_days > 0` |

Unique nhiều cột: `@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"cart_id","variant_id"}))`.
`@Check` là annotation riêng của Hibernate, dùng tên cột trong database.

### 5.4. Quy tắc phải kiểm tra trong Service

Các ràng buộc sau không biểu diễn được bằng annotation JPA chuẩn, nên Service là nơi bảo vệ:

| Quy tắc | Cách làm |
|---|---|
| Mỗi khách một địa chỉ mặc định | Khóa CustomerEntity, bỏ mặc định cũ rồi đặt mới |
| Một ảnh chính cho mỗi sản phẩm (ảnh chung) và mỗi biến thể | Khóa ProductEntity khi đổi ảnh chính |
| Biến thể của ảnh thuộc đúng sản phẩm | So `variant.getProduct()` |
| Một đơn tối đa một lần thu tiền thành công, kể cả sau hoàn tiền | Khóa OrderEntity trước khi xác nhận, kiểm tra PaymentEntity COMPLETED/REFUNDED |
| Mỗi biến thể một giá trị cho mỗi thuộc tính | Kiểm tra ProductAttributeEntity của các giá trị; không tạo tổ hợp trùng trong cùng ProductEntity |
| CouponEntity, ShippingMethodEntity, AddressEntity đã được tham chiếu | Không sửa dữ liệu ảnh hưởng đơn cũ; mục 8.6 |
| Email không phân biệt hoa thường | `trim().toLowerCase(Locale.ROOT)` trước khi lưu, tìm |
| RegionEntity lá; danh mục không tạo vòng | Kiểm tra khi lưu |

### 5.5. Giới hạn của `update`

| Thay đổi Entity | Điều cần biết |
|---|---|
| Thêm entity, thêm trường cho phép null | Thường áp dụng được |
| Đổi tên trường | Tạo cột mới; cột cũ và dữ liệu vẫn nằm lại |
| Xóa trường | Cột không bị xóa; cột `NOT NULL` cũ có thể làm insert lỗi |
| Đổi kiểu, độ dài, nullable | Không nên mong được cập nhật |
| Thêm trường `nullable = false` khi bảng đã có dữ liệu | Có thể thất bại |
| Thêm giá trị enum, sửa `@Check` | Check constraint cũ trên bảng không được cập nhật (Hibernate 6.2+ có thể tự sinh check cho enum) |

- Sau khi đổi Entity: **đọc log khởi động**, vì lỗi cập nhật schema có thể chỉ được ghi log.
- Với database phát triển bị lệch: xóa và tạo lại database rỗng bằng pgAdmin/DBeaver, để Hibernate tạo lại bảng. Dữ liệu cần giữ phải sao lưu trước.
- Chốt Entity sớm (giai đoạn 0); mọi thay đổi Entity thông báo cho cả nhóm.

### 5.6. Dữ liệu ban đầu

`DataSeederConfig` (Java, dùng `persist`) chạy lúc khởi động, kiểm tra tồn tại trước khi thêm: vai trò, phương thức vận chuyển, loại da, RegionEntity mẫu, một tài khoản ADMIN (mật khẩu lấy từ biến môi trường `ADMIN_PASSWORD`).

Không xóa cứng dữ liệu đã được tham chiếu: dùng `status`, `isActive`, `isHidden`, `archived`.

---

## 6. DTO

### 6.1. Nguyên tắc

- **BẮT BUỘC:** không đưa Entity sang JSP, không bind request thẳng vào Entity (chống mass assignment).
- DTO và FormDTO dùng **class Java thường có getter**. JSP EL truy cập thuộc tính qua getter.
- Không khai báo `record` trong mã nguồn hoặc test của LUNEA.
- Không tin dữ liệu tiền, `customerId`, vai trò, trạng thái do khách gửi. FormDTO quản trị được nhận giá/trạng thái/role theo quyền và phải validate; server tự tính tiền checkout.

### 6.2. FormDTO hiển thị

| DTO | Trường |
|---|---|
| `RegisterFormDTO` | fullName, email, phone, password, confirmPassword |
| `LoginFormDTO` | email, password, returnUrl |
| `ProfileFormDTO` | fullName, phone, dateOfBirth, gender, skinTypeId |
| `PasswordFormDTO` | currentPassword, newPassword, confirmPassword |
| `AddressFormDTO` | id, receiverName, receiverPhone, wardId, street, isDefault |
| `ProductFilterDTO` | keyword, categoryId, brandId, skinTypeId, minPrice, maxPrice, sort, page |
| `CartItemFormDTO` | variantId, quantity |
| `CheckoutFormDTO` | checkoutToken, addressId, shippingMethodId, paymentMethod, couponCode, note |
| `ReviewFormDTO` | productId, rating, comment |
| `ProductFormDTO` | id, version, name, slug, brandId, categoryId, description, ingredients, usageGuide, status, skinTypeIds |
| `VariantFormDTO` | id, version, productId, sku, variantName, price, isActive, attributeValueIds, minThreshold |
| `CouponFormDTO` | id, version, code, discountType, discountValue, minOrderValue, startDate, endDate, usageLimit, isActive |
| `PurchaseOrderFormDTO` | supplierId, items[variantId, quantity, unitCost] |
| `OrderStatusFormDTO` | orderId, version (nếu dùng), nextStatus |
| `ShippingMethodFormDTO` | id, name, baseFee, estimatedDays, isActive |
| `EmployeeFormDTO` | id, fullName, email, phone, hireDate, roleId, status; mật khẩu ban đầu chỉ khi tạo |

### 6.3. DTO hiển thị

`ProductCardDTO`, `ProductDetailDTO` (gồm `VariantDTO`, `ImageDTO`), `CartDTO`, `CheckoutDTO`, `OrderSummaryDTO`, `OrderDetailDTO`, `InventoryRowDTO`, `PageResult<T>`. Chỉ tạo khi màn hình cần; OrderDetailDTO có subtotal, discountAmount, shippingFee, finalTotal được tính trong transaction, không lưu các field đó vào bảng orders.

```java
public class CartLineDTO {
    private final Long itemId, variantId; // itemId có thể null với giỏ session
    private final String productName, variantName, imageUrl;
    private final BigDecimal unitPrice, lineTotal;
    private final int quantity, available;
    // constructor đầy đủ + getter, gồm getVariantId()
}
```

### 6.4. SessionUserDTO

```java
public final class SessionUserDTO implements Serializable {
    private final Long id;
    private final String fullName;
    private final String type;   // CUSTOMER | EMPLOYEE
    private final String role;   // null nếu là khách

    public SessionUserDTO(Long id, String fullName, String type, String role) {
        this.id = id; this.fullName = fullName; this.type = type; this.role = role;
    }
    public Long getId()         { return id; }
    public String getFullName() { return fullName; }
    public String getType()     { return type; }
    public String getRole()     { return role; }
    public boolean isCustomer() { return "CUSTOMER".equals(type); }
}
```

`BrandDAO` đọc Entity bằng `find` hoặc `TypedQuery` theo chương 13. `BrandService` tạo DTO từ các trường cơ bản đã nạp. Với DTO cần quan hệ lazy, nạp quan hệ và tạo DTO trước khi đóng EntityManager. DAO đọc bằng JDBC chuyển `ResultSet` thành DTO.

---

## 7. DAO và Transaction

### 7.1. EntityManager

- `EntityManagerFactory`: **một** đối tượng cho cả ứng dụng (`JpaConfig`), đóng khi ứng dụng dừng.
- `EntityManager`: tạo theo thao tác độc lập của DAO hoặc transaction chung của Service, đóng bằng try-with-resources hoặc `finally`. Giới hạn ở thread thực hiện thao tác.
- CRUD độc lập theo `BrandDAO` tự quản lý transaction. Service mở transaction chung cho các luồng nhiều bước như giỏ hàng, checkout và hủy đơn. Các DAO trong luồng nhận cùng `EntityManager` hoặc kết nối JDBC của transaction.

```java
public final class TransactionUtil {
    public static <T> T execute(Function<EntityManager, T> work) {
        EntityManager em = JpaConfig.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            if (isConflict(e))
                throw new BusinessException("Dữ liệu vừa được thay đổi, vui lòng thử lại");
            throw e;
        } finally {
            em.close();
        }
    }

    private static boolean isConflict(Throwable e) {
        for (; e != null; e = e.getCause())
            if (e instanceof OptimisticLockException || e instanceof PessimisticLockException
                    || e instanceof LockTimeoutException) return true;
        return false;
    }
}
```

Nếu xảy ra deadlock/xung đột, rollback và báo người dùng thử lại. Không viết cơ chế tự retry.

### 7.2. DAO dùng JPA và SQL đặc thù của PostgreSQL

- `BrandDAO` theo mẫu `UserDB` ở slide 13.36–38. DAO mở và đóng transaction cho `insert`, `update` và `delete`. DAO dùng `persist` cho Entity mới, `merge` cho Entity đã tách khỏi phiên và `remove` cho Entity được `merge` trả về.
- Khai báo `TypedQuery` riêng và dùng `setParameter` trước khi chạy truy vấn. Lấy danh sách bằng `getResultList` theo slide 13.23, lấy một kết quả bằng `getSingleResult` theo slide 13.26–28. DAO xử lý `NoResultException` theo hợp đồng của từng phương thức.
- Cập nhật hàng loạt dùng `Query` và `executeUpdate` theo slide 13.33–35. `InventoryDAO` kiểm tra số dòng được cập nhật để phát hiện trường hợp không đủ tồn kho hoặc thiếu bản ghi tồn kho.
- `CheckoutDAO` dùng JPQL để kiểm tra và khóa địa chỉ trong transaction đặt hàng. Khi xem trước coupon, DAO tìm mã còn khả dụng và dùng `CouponEntity.discountFor` để tính tiền giảm.
- `CartDAO` đọc biến thể, tồn kho và ảnh theo nhóm bằng `TypedQuery`, rồi ghép các dòng giỏ thành DTO trong Java. Các lần đọc dùng chung snapshot qua `TransactionUtil.readSnapshot`.
- DAO chạy SQL PostgreSQL đặc thù qua `Session.doWork` hoặc `Session.doReturningWork`. Truy vấn đọc độc lập dùng EntityManager cục bộ. Luồng ghi dùng EntityManager của transaction do Service mở và gọi `em.flush()` trước khi đọc nếu kết quả phụ thuộc vào thay đổi JPA đang chờ ghi. DAO bind tham số và đóng statement, result set bằng try-with-resources. Hibernate quản lý connection.
- `OrderDAO` dùng `TypedQuery` cho danh sách và chi tiết đơn. Tổng tiền lấy từ `OrderEntity` dựa trên dòng hàng đã lưu và ngày đặt đơn. Khi đọc chi tiết, `TransactionUtil.readSnapshot` đặt `REPEATABLE READ READ ONLY` trước truy vấn đầu tiên để thông tin đơn và các lần thanh toán thuộc cùng snapshot.
- Các ví dụ JPA dưới đây sử dụng Entity được quản lý để kiểm tra, khóa hoặc sửa trong transaction do Service mở.

```java
public OptionalLong findOrderIdByCode(EntityManager em, long customerId, String orderCode) {
    return em.createQuery("""
            SELECT o.id FROM SalesOrder o WHERE o.orderCode = :orderCode AND o.customer.id = :customerId
            """, Long.class)
            .setParameter("orderCode", orderCode)
            .setParameter("customerId", customerId)
            .getResultList().stream().mapToLong(Long::longValue).findFirst();
}
```

```java
public class InventoryDAO {
    /** Trừ kho nguyên tử bằng JPQL bulk update. false = không đủ hàng. */
    public boolean decrease(EntityManager em, Long variantId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("quantity must be positive");
        return em.createQuery(
                "UPDATE InventoryEntity i SET i.quantity = i.quantity - :q, i.version = i.version + 1 " +
                "WHERE i.variant.id = :v AND i.quantity >= :q")
            .setParameter("q", qty).setParameter("v", variantId)
            .executeUpdate() == 1;
    }

    public void increase(EntityManager em, Long variantId, int qty) {
        if (qty <= 0) throw new IllegalArgumentException("quantity must be positive");
        int rows = em.createQuery(
                "UPDATE InventoryEntity i SET i.quantity = i.quantity + :q, i.version = i.version + 1 " +
                "WHERE i.variant.id = :v")
            .setParameter("q", qty).setParameter("v", variantId)
            .executeUpdate();
        if (rows != 1) throw new IllegalStateException("Thiếu bản ghi tồn kho: " + variantId);
    }
}
```

```java
public class CouponDAO {
    public Optional<CouponEntity> lockByCode(EntityManager em, String code) {
        return em.createQuery("SELECT c FROM CouponEntity c WHERE c.code = :code", CouponEntity.class)
            .setParameter("code", code)
            .setLockMode(LockModeType.PESSIMISTIC_WRITE)
            .getResultList().stream().findFirst();
    }

    public void release(EntityManager em, Long couponId) {
        CouponEntity coupon = em.find(CouponEntity.class, couponId, LockModeType.PESSIMISTIC_WRITE);
        if (coupon == null) throw new IllegalStateException("Thiếu coupon");
        coupon.releaseUsage(); // kiểm tra usedCount > 0 rồi giảm 1
    }
}
```

`CouponEntity.consumeUsage(subtotal, createdAt)` kiểm tra active, thời hạn, mức tối thiểu, lượt còn lại rồi tăng `usedCount` hoặc ném BusinessException. Chỉ gọi khi đã khóa dòng CouponEntity; quản trị coupon cũng khóa cùng dòng trước khi sửa. `discountFor` dùng để tính tiền, không kiểm tra isActive/usedCount vì đơn cũ vẫn phải hiển thị đúng.

Bulk update InventoryEntity bỏ qua persistence context: không sửa tiếp entity InventoryEntity đã nạp trong cùng transaction.

```java
public CartEntity lockByCustomer(EntityManager em, Long customerId) {
    return em.createQuery("SELECT c FROM CartEntity c WHERE c.customer.id = :id", CartEntity.class)
             .setParameter("id", customerId)
             .setLockMode(LockModeType.PESSIMISTIC_WRITE)
             .getResultList().stream().findFirst().orElse(null);
}
```

---

## 8. Service và quy tắc nghiệp vụ

| Service | Trách nhiệm |
|---|---|
| `AuthService` | Đăng ký (tạo CustomerEntity + CartEntity), xác thực, đổi mật khẩu |
| `AccountService`, `AddressService` | Hồ sơ, địa chỉ |
| `CatalogService`, `ProductAdminService` | Tìm, CRUD sản phẩm, biến thể (tạo InventoryEntity cùng transaction), ảnh |
| `CartService`, `WishlistService` | Giỏ, yêu thích, gộp giỏ vãng lai |
| `CheckoutService` | Tính tạm, đặt hàng |
| `OrderService` | Trạng thái, hủy |
| `PaymentService`, `VnpayService` | Tạo, xác nhận chuyển khoản thủ công, tạo/xác thực giao dịch VNPAY Sandbox (ReturnURL & IPN), thử lại thanh toán, hoàn tiền đơn hủy |
| `InventoryService`, `PurchaseService`, `SupplierService` | Tồn kho, nhập hàng |
| `CouponService`, `ShippingMethodService` | Quản trị mã giảm và phương thức vận chuyển |
| `ReviewService`, `EmployeeService`, `DashboardService` | Đánh giá, nhân sự, thống kê đơn giản |

### 8.1. Luồng trạng thái

```
OrderEntity:    WAITING_PAYMENT → WAITING_CONFIRMATION → PACKING → SHIPPING → COMPLETED
          CANCELED từ WAITING_PAYMENT, WAITING_CONFIRMATION, PACKING
Purchase: DRAFT → ORDERED → RECEIVED; DRAFT | ORDERED → CANCELED
PaymentEntity:  PENDING → COMPLETED | FAILED | CANCELED
          COMPLETED → REFUNDED (chỉ đơn đã hủy và đã hoàn tiền thực tế)
```

- COD bắt đầu ở WAITING_CONFIRMATION, PaymentEntity PENDING. Khi SHIPPING → COMPLETED, đồng thời xác nhận COD COMPLETED.
- Chuyển khoản bắt đầu ở WAITING_PAYMENT. SALES/ADMIN kiểm tra khoản chuyển rồi xác nhận PaymentEntity COMPLETED và chuyển OrderEntity sang WAITING_CONFIRMATION trong cùng transaction. Không chuyển sang PACKING nếu chưa xác nhận tiền (trừ COD).
- Chỉ khách tự hủy trước PACKING; nhân viên hủy được tới PACKING. SHIPPING và COMPLETED không hủy. Chỉ lưu trạng thái hiện tại và staff xử lý gần nhất, không ghi lịch sử chuyển trạng thái. Không ghi đè note của khách.
- Thanh toán chuyển khoản thất bại: FAILED; thử lại chỉ khi đơn WAITING_PAYMENT và không có PaymentEntity PENDING/COMPLETED/REFUNDED. Giữ giao dịch FAILED cũ, tạo PENDING mới. Mỗi đơn tối đa một lần thu tiền thành công, kể cả khi đã REFUNDED.
- Thanh toán VNPAY Sandbox: bắt đầu ở WAITING_PAYMENT với PaymentEntity PENDING (hạn mức `5.000 ₫ ≤ finalTotal < 1.000.000.000 ₫`, `vnp_TxnRef = <orderCode>-<paymentId>`). Cả IPN (`/payments/vnpay/ipn`) và ReturnURL (`/payments/vnpay/return`) đều xác thực HMAC-SHA512, khớp số tiền và cập nhật idempotent dưới khóa OrderEntity: thành công (`00`/`00`) chuyển PaymentEntity sang COMPLETED (lưu `VNPAY-<vnp_TransactionNo>`) và OrderEntity sang WAITING_CONFIRMATION; thất bại/hủy chuyển PaymentEntity sang FAILED và giữ đơn ở WAITING_PAYMENT để khách thanh toán lại (kể cả khi bỏ dở tab ở trạng thái PENDING) hoặc hủy đơn. Hoàn tiền đơn VNPAY đã thu tiền bị hủy dùng chung luồng xác nhận hoàn tiền thủ công của SALES/ADMIN. Đơn đã hoàn tất không có quy trình đổi/trả trong bản này.

### 8.2. Đặt hàng

Tất cả thao tác ghi trong một transaction. Khóa CustomerEntity trước để cùng quy ước với sửa địa chỉ; khóa CartEntity để ngăn checkout/gộp giỏ đồng thời. Không gọi Service tự mở transaction khác.

```java
public Long placeOrder(Long customerId, CheckoutFormDTO form) {
    return TransactionUtil.execute(em -> {
        CustomerEntity customer = em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE);
        if (customer == null || customer.getStatus() != EUserStatus.ACTIVE)
            throw new ForbiddenException();
        if (form.getPaymentMethod() == null)
            throw new BusinessException("Vui lòng chọn phương thức thanh toán");
        CartEntity cart = cartDao.lockByCustomer(em, customerId);
        if (cart == null) throw new NotFoundException("Không tìm thấy giỏ hàng");

        OptionalLong existing = orderDao.findOrderIdByCode(em, customerId, form.getCheckoutToken());
        if (existing.isPresent()) return existing.getAsLong();
        if (cart.getItems().isEmpty()) throw new BusinessException("Giỏ hàng trống");

        AddressEntity address = checkoutDao.lockOwnedAddress(em, customerId, form.getAddressId());
        // lockActive kiểm tra tồn tại, isActive và khóa dòng ShippingMethodEntity.
        ShippingMethodEntity shipping = shippingDao.lockActive(em, form.getShippingMethodId());
        EOrderStatus initial = form.getPaymentMethod() == EPaymentMethod.COD
                ? EOrderStatus.WAITING_CONFIRMATION : EOrderStatus.WAITING_PAYMENT;
        OrderEntity order = OrderEntity.create(form.getCheckoutToken(), customer, address, shipping, initial, form.getNote());

        List<CartItemEntity> lines = cart.getItems().stream()
                .sorted(Comparator.comparing((CartItemEntity i) -> i.getVariant().getId()))
                .toList();
        for (CartItemEntity line : lines) {
            ProductVariantEntity v = line.getVariant();
            if (!v.isSellable()) throw new BusinessException(v.getSku() + " đã ngừng bán");
            if (!inventoryDao.decrease(em, v.getId(), line.getQuantity()))
                throw new BusinessException(v.getSku() + " không đủ hàng");
            order.addItem(v, line.getQuantity());
        }

        if (form.getCouponCode() != null) {
            CouponEntity c = couponDao.lockByCode(em, form.getCouponCode())
                    .orElseThrow(() -> new BusinessException("Mã giảm giá không tồn tại"));
            c.consumeUsage(order.getSubtotal(), order.getCreatedAt());
            order.applyCoupon(c);
        }

        em.persist(order);
        em.persist(PaymentEntity.pending(order, form.getPaymentMethod(), order.getFinalTotal()));
        cart.clear();
        return order.getId();
    });
}
```

`findOwned` dùng cho checkout loại địa chỉ archived; chỉ nhận hai phương thức thanh toán hợp lệ. Token sinh bởi server, kiểm tra trước khi vào Service. Tính giá từ dữ liệu server lúc đặt, dùng OrderItemEntity giữ giá lúc mua; không tin giá gửi từ browser. Có thể bổ sung kiểm tra báo lại khi giá/giỏ/phí thay đổi sau khi luồng chính ổn định.

### 8.3. Hủy đơn

Khóa OrderEntity (`PESSIMISTIC_WRITE`) → kiểm tra quyền/chủ sở hữu, trạng thái và quy tắc khách/nhân viên → cộng lại kho theo variantId tăng dần → trả lượt CouponEntity nếu có → chuyển OrderEntity sang CANCELED → xử lý PaymentEntity trong cùng transaction. Đơn CANCELED không được hủy lại. Không xóa OrderEntity, OrderItemEntity hoặc liên kết coupon.

- PaymentEntity PENDING chuyển CANCELED; FAILED giữ nguyên.
- Nếu đã thu tiền, giữ PaymentEntity COMPLETED và OrderEntity CANCELED cho tới khi SALES/ADMIN hoàn lại toàn bộ `PaymentEntity.amount` ngoài hệ thống; sau đó xác nhận REFUNDED dưới khóa OrderEntity. Không cộng kho hoặc lượt coupon lần nữa. Trang quản trị hiển thị các đơn CANCELED có PaymentEntity COMPLETED là cần hoàn tiền.
- Nếu phát hiện khách chuyển tiền muộn sau khi đơn hủy, xử lý hoàn tiền ngoài hệ thống; không xác nhận lại đơn, không giao hàng. Đây là giới hạn của thanh toán thủ công trong đồ án.

### 8.4. Thanh toán

`PaymentEntity.amount` lưu số tiền phải thu của lần thanh toán; `OrderEntity.getFinalTotal()` đã gồm phí ship, không cộng phí lần thứ hai. Chỉ SALES/ADMIN xác nhận thanh toán/hoàn tiền. Kiểm tra số tiền thực tế khớp giá trị PaymentEntity trước khi xác nhận; `transactionCode` có thể null với COD và là mã tham chiếu duy nhất khi có chuyển khoản. Khóa OrderEntity và kiểm tra trạng thái PaymentEntity trước mọi thao tác xác nhận, thử lại hoặc hoàn tiền. Không hỗ trợ thanh toán một phần, hoàn tiền một phần hay ví điện tử.

### 8.5. Nhập hàng và tồn kho

`InventoryEntity.quantity` là số lượng còn có thể bán. Thêm giỏ không giữ hàng; tạo đơn trừ kho; hủy trước khi giao cộng kho. Khóa PurchaseOrderEntity → chỉ nhận khi ORDERED → đổi RECEIVED → cộng kho theo variantId tăng dần; toàn bộ trong một transaction. Phiếu khác DRAFT không sửa dòng hàng. Điều chỉnh thủ công không âm, kiểm tra version, có ghi lý do trong log. Không quản lý lô, hạn dùng hoặc nhiều kho.

### 8.6. CouponEntity, vận chuyển, đánh giá và địa chỉ

- CouponEntity: mỗi đơn tối đa một mã, chỉ giảm tiền hàng trước phí ship. Giảm phần trăm làm tròn HALF_UP đến đồng, giảm cố định không vượt subtotal. Giữ liên kết CouponEntity khi hủy để bảo toàn chi tiết đơn. `usedCount` đếm lượt của đơn chưa hủy.
- CouponEntity đã từng được bất kỳ OrderEntity nào tham chiếu (kể cả đã hủy): không sửa mã, loại, giá trị, mức tối thiểu, thời hạn; chỉ bật/tắt hoặc điều chỉnh usageLimit không thấp hơn usedCount. Không dùng usedCount = 0 để kết luận chưa từng dùng. Khóa CouponEntity trước khi kiểm tra tồn tại OrderEntity tham chiếu và sửa.
- ShippingMethodEntity: chỉ chọn bản active; nếu đã từng được OrderEntity tham chiếu, không sửa tên, phí hoặc thời gian dự kiến. Tắt bản cũ và tạo bản mới với tên phân biệt (giữ UNIQUE name). Quản trị khóa cùng dòng trước khi kiểm tra tham chiếu và sửa. Phí lịch sử lấy trực tiếp từ bản cũ.
- AddressEntity: dùng quan hệ OrderEntity.shippingAddress, không thêm snapshot vào OrderEntity. Khóa CustomerEntity trước khi sửa/xóa/đổi mặc định. Nếu địa chỉ đã được dùng, sửa = tạo AddressEntity mới + archive bản cũ, bỏ mặc định bản cũ; xóa = archive. Bản archived không dùng cho checkout nhưng vẫn đọc trong chi tiết đơn. RegionEntity dùng danh mục cố định, dữ liệu mẫu hai cấp tỉnh/thành và xã/phường.
- WishlistEntity: mỗi CustomerEntity tối đa một WishlistEntity; tạo khi cần, khóa CustomerEntity khi tạo lần đầu; unique customer_id và unique(wishlist_id, product_id).
- ReviewEntity: mỗi khách một đánh giá mỗi sản phẩm, chỉ khách có OrderEntity COMPLETED chứa sản phẩm. Nhân viên SALES/ADMIN có thể ẩn.
- RoleEntity: 3 mã cố định; không quản trị quyền động.

---

## 9. Controller (Servlet) và URL

### 9.1. Quy tắc

- GET không thay đổi dữ liệu nghiệp vụ (có thể tạo token session). Mọi thay đổi dữ liệu nghiệp vụ dùng POST.
- Thành công: **Post-Redirect-Get** kèm flash message.
- Lỗi validation: forward lại form, giữ dữ liệu đã nhập (trừ mật khẩu), HTTP 422.
- Một Controller cho một tài nguyên (không phải mỗi URL một Controller); hành động con qua `pathInfo`.
- Mapping Controller bằng `@WebServlet`; filter khai báo trong `web.xml` để cố định thứ tự.

### 9.2. Bảng URL

| URL | Method | Chức năng | Quyền |
|---|---|---|---|
| `/home`, `/products`, `/product?slug=` | GET | Trang chủ, danh sách, chi tiết | Public |
| `/auth/login`, `/auth/register` | GET, POST | Đăng nhập, đăng ký | Public |
| `/auth/logout` | POST | Đăng xuất | Đã đăng nhập |
| `/cart`; `/cart/add`, `/cart/update`, `/cart/remove` | GET; POST | Giỏ (session hoặc DB) | Vãng lai, CustomerEntity |
| `/account/profile`, `/account/password` | GET, POST | Hồ sơ | CustomerEntity |
| `/account/addresses/*` | GET, POST | Địa chỉ | CustomerEntity |
| `/account/wishlist/*` | GET, POST | Yêu thích | CustomerEntity |
| `/account/checkout` | GET, POST | Đặt hàng | CustomerEntity |
| `/account/orders`, `/account/orders/detail`; `/account/orders/cancel` | GET; POST | Đơn của tôi | CustomerEntity |
| `/account/payments/retry` | POST | Thử lại chuyển khoản đã FAILED | CustomerEntity |
| `/account/payments/vnpay/retry` | POST | Tạo lại giao dịch VNPAY cho đơn WAITING_PAYMENT | CustomerEntity |
| `/payments/vnpay/return`, `/payments/vnpay/ipn` | GET | Nhận kết quả thanh toán VNPAY (ReturnURL & IPN) | Public (xác thực chữ ký HMAC-SHA512) |
| `/account/reviews` | POST | Đánh giá | CustomerEntity |
| `/api/regions?parentId=` | GET | RegionEntity con (JSON) | Public |
| `/media/*` | GET | Trả file ảnh upload (nếu có upload) | Public |
| `/admin/dashboard` | GET | Số đơn theo trạng thái, tồn dưới ngưỡng; không hiển thị dữ liệu khách hàng nhạy cảm | EmployeeEntity |
| `/admin/products/*`, `/admin/categories/*`, `/admin/brands/*`, `/admin/attributes/*`, `/admin/skin-types/*`, `/admin/reviews/*` | GET, POST | Hàng hóa | SALES, ADMIN |
| `/admin/orders/*`, `/admin/payments/*` | GET, POST | Bán hàng | SALES, ADMIN |
| `/admin/inventory/*`, `/admin/purchases/*`, `/admin/suppliers/*` | GET, POST | Kho | WAREHOUSE, ADMIN |
| `/admin/coupons/*`, `/admin/shipping/*`, `/admin/employees/*`, `/admin/customers/*` | GET, POST | Cấu hình, nhân sự | ADMIN |

### 9.3. BaseController

```java
public abstract class BaseController extends HttpServlet {
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        FlashUtil.moveToRequest(req);      // flash trong session -> request attribute "flash"
        try {
            super.service(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErrors());
            resp.setStatus(422);
            showForm(req, resp);
        } catch (BusinessException e) {
            FlashUtil.error(req, e.getMessage());
            resp.sendRedirect(req.getContextPath() + fallbackPath(req));
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (ForbiddenException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    protected void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendError(422);
    }

    /** Đường dẫn cố định do servlet quy định, không lấy từ header Referer. */
    protected String fallbackPath(HttpServletRequest req) { return "/home"; }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    protected SessionUserDTO currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (SessionUserDTO) s.getAttribute("user");
    }
}
```

### 9.4. CheckoutController

```java
@WebServlet("/account/checkout")
public class CheckoutController extends BaseController {
    private final CheckoutService service = new CheckoutService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        showForm(req, resp);
    }

    @Override protected void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        long customerId = currentUser(req).getId();
        req.setAttribute("checkout", service.prepare(customerId));
        if (req.getAttribute("checkoutToken") == null) {
            req.setAttribute("checkoutToken", CheckoutTokens.issue(req.getSession(), customerId));
        }
        // Khi forward lỗi POST: dùng param/form để giữ lại địa chỉ, vận chuyển, coupon, note.
        render(req, resp, "client/checkout");
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        long customerId = currentUser(req).getId();
        String token = ParamsUtil.trimmed(req, "checkoutToken");
        CheckoutTokens.verify(req.getSession(false), customerId, token);
        req.setAttribute("checkoutToken", token); // Giữ token đã xác minh khi forward 422.
        CheckoutFormDTO form = CheckoutFormDTO.from(req);
        ValidationUtil.check(form);
        Long id = service.placeOrder(customerId, form);
        FlashUtil.success(req, "Đặt hàng thành công");
        resp.sendRedirect(req.getContextPath() + "/account/orders/detail?id=" + id);
    }

    @Override protected String fallbackPath(HttpServletRequest req) { return "/account/checkout"; }
}
```

---

### 9.5. GET/POST, forward/redirect, status code

| | `forward()` | `sendRedirect()` |
|---|---|---|
| Xảy ra ở | Server, cùng một request | Browser gửi request mới |
| Request attribute | Còn | Mất (dùng flash) |
| URL trên trình duyệt | Không đổi | Đổi |
| Dùng khi | Hiển thị kết quả GET, hiện lại form lỗi | Sau POST thành công |

| Status | Khi nào |
|---|---|
| 200 | Hiển thị thành công |
| 302 | Redirect sau POST, chuyển đến đăng nhập |
| 400 | Tham số sai dạng |
| 401 | AJAX chưa đăng nhập |
| 403 | Sai quyền, sai CSRF token |
| 404 | Không tồn tại hoặc không thuộc người dùng |
| 405 | Sai HTTP method (`HttpServlet` tự trả khi không override) |
| 422 | FormDTO không hợp lệ |
| 500 | Lỗi hệ thống |

### 9.6. CartController: một Controller, nhiều hành động

```java
@WebServlet({"/cart", "/cart/*"})
public class CartController extends BaseController {
    private final CartService cartService = new CartService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getPathInfo() != null) { resp.sendError(404); return; }
        req.setAttribute("cart", cartService.view(customerId(req), guestCart(req)));
        render(req, resp, "client/cart");                       // forward
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        String action = Objects.toString(req.getPathInfo(), "");
        Long variantId = ParamsUtil.requiredLong(req, "variantId");
        switch (action) {
            case "/add"    -> cartService.add(customerId(req), guestCart(req), variantId,
                                  ParamsUtil.requiredInt(req, "quantity"));
            case "/update" -> cartService.update(customerId(req), guestCart(req), variantId,
                                  ParamsUtil.requiredInt(req, "quantity"));
            case "/remove" -> cartService.remove(customerId(req), guestCart(req), variantId);
            default        -> { resp.sendError(404); return; }
        }
        resp.sendRedirect(req.getContextPath() + "/cart");      // PRG
    }

    private Long customerId(HttpServletRequest req) {          // null = khách vãng lai
        SessionUserDTO u = currentUser(req);
        if (u == null) return null;
        if (!u.isCustomer()) throw new ForbiddenException();
        return u.getId();
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> guestCart(HttpServletRequest req) {
        HttpSession s = req.getSession();
        Map<Long, Integer> cart = (Map<Long, Integer>) s.getAttribute("guestCart");
        if (cart == null) {
            synchronized (s) {
                cart = (Map<Long, Integer>) s.getAttribute("guestCart");
                if (cart == null) { cart = new ConcurrentHashMap<>(); s.setAttribute("guestCart", cart); }
            }
        }
        return cart;
    }

    @Override protected String fallbackPath(HttpServletRequest req) { return "/cart"; }
}
```

Service chỉ nhận `customerId` và `Map`, không nhận `HttpSession`.

---

## 10. Validation

### 10.1. Bốn tầng

| Tầng | Mục đích |
|---|---|
| HTML5/JS | Trải nghiệm; **không tin cậy** |
| DTO (Bean Validation) | Định dạng, bắt buộc, độ dài |
| Service | Nghiệp vụ, quyền sở hữu, trạng thái |
| Database | UNIQUE, FK, CHECK sinh từ Entity – chốt chặn cuối |

### 10.2. Quy tắc theo trường

| Trường | Quy tắc |
|---|---|
| fullName, receiverName | Bắt buộc, 2–100 ký tự sau khi trim |
| email | Bắt buộc, đúng định dạng, ≤150, lưu chữ thường, duy nhất |
| phone | `^0\d{9}$` |
| password | Khi tạo mật khẩu: 8–64 ký tự, ít nhất 1 chữ hoa, 1 chữ số và 1 ký tự đặc biệt (dấu câu hoặc ký hiệu), **≤72 byte UTF-8** (giới hạn BCrypt) |
| confirmPassword | Trùng password |
| dateOfBirth | Trong quá khứ |
| street | 5–255 |
| wardId | Tồn tại, là nút lá của RegionEntity |
| slug | `^[a-z0-9]+(-[a-z0-9]+)*$`, duy nhất |
| sku | `^[A-Z0-9-]{3,50}$`, duy nhất |
| price, unitCost, baseFee | ≥ 0, nguyên đồng VNĐ; tối đa 13 chữ số nguyên |
| paymentMethod | Chỉ COD, BANK_TRANSFER hoặc VNPAY (khi đã cấu hình); bắt buộc |
| quantity (giỏ) | Nguyên 1–99 |
| quantity (nhập) | > 0 |
| minThreshold | ≥ 0 |
| rating | 1–5 |
| comment | ≤ 2000 |
| note | ≤ 500 |
| code coupon | `^[A-Z0-9]{4,30}$`, chuẩn hóa chữ hoa |
| discountValue | > 0; PERCENTAGE ≤ 100 (tối đa 2 số lẻ); FIXED_AMOUNT nguyên đồng |
| startDate, endDate | start < end |
| usageLimit | Trống hoặc > 0, không nhỏ hơn usedCount |
| CategoryEntity.parent, RegionEntity.parent | Không là chính nó hoặc con cháu |
| page | ≥ 1; kích thước trang do server giới hạn |
| sort | Chỉ nhận giá trị trong danh sách trắng |

### 10.3. Triển khai

```java
@Getter
@AllArgsConstructor
public final class CartItemFormDTO {
    @NotNull(message = "{variant.required}")
    @Positive
    private final Long variantId;

    @NotNull @Min(1) @Max(99)
    private final Integer quantity;

    public static CartItemFormDTO from(HttpServletRequest req) {
        return new CartItemFormDTO(ParamsUtil.longOrNull(req, "variantId"),
                                ParamsUtil.intOrNull(req, "quantity"));
    }
}
```

```java
public final class ValidationUtil {
    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

    public static void close() { FACTORY.close(); }

    public static <T> void check(T form) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (ConstraintViolation<T> v : FACTORY.getValidator().validate(form))
            errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage());
        if (!errors.isEmpty()) throw new ValidationException(errors);
    }
}
```

`ParamsUtil` trả `null` hoặc ném `ValidationException` khi chuỗi không phải số; không để `NumberFormatException` thành lỗi 500. Đóng `FACTORY` khi ứng dụng dừng.

---

## 11. JSP / DTO

### 11.1. Quy tắc

- Chỉ dùng JSTL, EL, tag file. **Cấm scriptlet.**
- Mọi dữ liệu người dùng in bằng `<c:out>` hoặc `${fn:escapeXml(...)}` trong HTML; URL ảnh chỉ dùng đường dẫn hợp lệ (bản đầu là cục bộ).
- Link dùng `<c:url>`.
- Mọi form POST có `_csrf`.
- JavaScript và CSS để file riêng (phù hợp CSP).
- `fmt:formatDate` không nhận `LocalDateTime`: DTO cung cấp chuỗi đã định dạng.

### 11.2. Màn hình

| Khu vực | JSP |
|---|---|
| auth | login, register |
| client | home, product-list, product-detail, cart, checkout, order-list, order-detail, profile, password, address-list, address-form, wishlist |
| admin | dashboard, product-list/form, variant-form, image-list, category-list/form, brand-list/form, attribute-list/form, skin-type-list/form, review-list, order-list/detail, payment-list, inventory-list, supplier-list/form, purchase-list/form, coupon-list/form, shipping-list/form, employee-list/form, customer-list |
| error | 403, 404, 500 |

### 11.3. Layout bằng tag file

`WEB-INF/tags/layout.tag`

```jsp
<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${title}"/> | LUNEA</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/bootstrap.min.css'/>">
</head>
<body>
  <%@ include file="/WEB-INF/views/fragments/header.jspf" %>
  <c:if test="${not empty flash}">
    <div class="alert alert-${flash.type}" role="alert"><c:out value="${flash.message}"/></div>
  </c:if>
  <main class="container"><jsp:doBody/></main>
  <script src="<c:url value='/assets/js/app.js'/>"></script>
</body>
</html>
```

### 11.4. FormDTO checkout

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:layout title="Thanh toán">
  <form method="post" action="<c:url value='/account/checkout'/>" data-submit-once>
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="checkoutToken" value="${checkoutToken}">

    <c:forEach var="a" items="${checkout.addresses}">
      <label><input type="radio" name="addressId" value="${a.id}"
                    ${param.addressId == a.id ? 'checked' : ''} required>
        <c:out value="${a.display}"/></label>
    </c:forEach>
    <small class="text-danger"><c:out value="${errors.addressId}"/></small>

    <select name="shippingMethodId" required>
      <c:forEach var="s" items="${checkout.shippingMethods}">
        <option value="${s.id}" ${param.shippingMethodId == s.id ? 'selected' : ''}><c:out value="${s.label}"/></option>
      </c:forEach>
    </select>
    <select name="paymentMethod" required>
      <option value="COD">Thanh toán khi nhận hàng</option>
      <option value="BANK_TRANSFER" ${param.paymentMethod == 'BANK_TRANSFER' ? 'selected' : ''}>Chuyển khoản</option>
    </select>
    <input name="couponCode" maxlength="30" placeholder="Mã giảm giá" value="<c:out value='${param.couponCode}'/>">
    <textarea name="note" maxlength="500"><c:out value="${param.note}"/></textarea>
    <button type="submit">Đặt hàng</button>
  </form>
</t:layout>
```

---

### 11.5. Ví dụ thường dùng

**Danh sách sản phẩm**
```jsp
<c:choose>
  <c:when test="${empty page.items}"><p>Không tìm thấy sản phẩm.</p></c:when>
  <c:otherwise>
    <c:forEach var="p" items="${page.items}">
      <c:url var="link" value="/product"><c:param name="slug" value="${p.slug}"/></c:url>
      <a href="${link}"><c:out value="${p.name}"/></a>
      <span><fmt:formatNumber value="${p.minPrice}" pattern="#,##0"/> đ</span>
    </c:forEach>
  </c:otherwise>
</c:choose>
```

**Lỗi đăng nhập** (giữ lại email, không giữ mật khẩu)
```jsp
<c:if test="${not empty errors}">
  <ul class="text-danger">
    <c:forEach var="e" items="${errors}"><li><c:out value="${e.value}"/></li></c:forEach>
  </ul>
</c:if>
<input type="email" name="email" value="${fn:escapeXml(param.email)}" required>
<input type="password" name="password" required>
```

**Giỏ hàng**
```jsp
<c:forEach var="line" items="${cart.lines}">
  <form method="post" action="<c:url value='/cart/update'/>" >
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <input type="hidden" name="variantId" value="${line.variantId}">
    <c:out value="${line.productName}"/> – <c:out value="${line.variantName}"/>
    <input type="number" name="quantity" value="${line.quantity}" min="1" max="99">
    <button type="submit">Cập nhật</button>
  </form>
</c:forEach>
```

**Đơn hàng của khách** (dữ liệu là DTO, ngày đã định dạng sẵn)
```jsp
<c:forEach var="o" items="${orders}">
  <tr><td><c:out value="${o.orderCode}"/></td><td>${o.createdAtText}</td><td>${o.status}</td></tr>
</c:forEach>
```

**Kiểm tra đăng nhập để hiển thị**
```jsp
<c:choose>
  <c:when test="${empty sessionScope.user}"><a href="<c:url value='/auth/login'/>">Đăng nhập</a></c:when>
  <c:otherwise>Xin chào, <c:out value="${sessionScope.user.fullName}"/></c:otherwise>
</c:choose>
```
Ẩn nút trên JSP chỉ là giao diện; quyền thật được kiểm tra ở `AuthFilter` và Service.

Khai báo taglib trong Jakarta: `jakarta.tags.core`, `jakarta.tags.fmt`, `jakarta.tags.functions`.

---

## 12. Xử lý Exception

### 12.1. Phân cấp

```
RuntimeException
└── AppException
    ├── ValidationException   422, lỗi theo từng trường
    ├── BusinessException     flash + redirect (hết hàng, trạng thái sai, dữ liệu đã đổi)
    ├── NotFoundException     404
    └── ForbiddenException    403
```

`AppException` là lớp cha abstract. Chưa đăng nhập do `AuthFilter` xử lý, không cần exception riêng.

### 12.2. Quy tắc

- Truy cập dữ liệu của khách khác trả **404**, không tiết lộ là có tồn tại.
- Lỗi hệ thống: log đầy đủ kèm `requestId`, người dùng chỉ thấy trang 500 chung.
- Không nuốt exception, không `printStackTrace()`.
- Vi phạm UNIQUE: Service kiểm tra trước; nếu vẫn xảy ra do đồng thời, bắt `org.hibernate.exception.ConstraintViolationException` quanh `TransactionUtil.execute` và đổi thành thông báo cụ thể.
- Xung đột khóa được `TransactionUtil` đổi thành `BusinessException`.
- API trả JSON `{ "code", "message", "errors" }`.

### 12.3. `web.xml`

```xml
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee" version="6.0">
  <session-config>
    <session-timeout>30</session-timeout>
    <cookie-config><http-only>true</http-only><secure>false</secure></cookie-config>
    <tracking-mode>COOKIE</tracking-mode>
  </session-config>

  <jsp-config>
    <jsp-property-group>
      <url-pattern>*.jsp</url-pattern>
      <page-encoding>UTF-8</page-encoding>
      <scripting-invalid>true</scripting-invalid>
    </jsp-property-group>
  </jsp-config>

  <!-- Thứ tự filter-mapping quyết định thứ tự chạy -->
  <filter><filter-name>common</filter-name><filter-class>com.lunea.filter.CommonFilter</filter-class></filter>
  <filter><filter-name>auth</filter-name><filter-class>com.lunea.filter.AuthFilter</filter-class></filter>
  <filter><filter-name>csrf</filter-name><filter-class>com.lunea.filter.CsrfFilter</filter-class></filter>
  <filter-mapping><filter-name>common</filter-name><url-pattern>/*</url-pattern></filter-mapping>
  <filter-mapping><filter-name>auth</filter-name><url-pattern>/account/*</url-pattern><url-pattern>/admin/*</url-pattern></filter-mapping>
  <filter-mapping><filter-name>csrf</filter-name><url-pattern>/*</url-pattern></filter-mapping>

  <error-page><error-code>403</error-code><location>/WEB-INF/views/error/403.jsp</location></error-page>
  <error-page><error-code>404</error-code><location>/WEB-INF/views/error/404.jsp</location></error-page>
  <error-page><error-code>500</error-code><location>/WEB-INF/views/error/500.jsp</location></error-page>
  <error-page><exception-type>java.lang.Throwable</exception-type><location>/WEB-INF/views/error/500.jsp</location></error-page>
</web-app>
```

Khi phát triển qua HTTP trên địa chỉ không phải `localhost`, cookie `secure` sẽ không được gửi; chỉ tắt trong cấu hình dev.

Không khai báo `@WebFilter` cho các filter đã có trong `web.xml`.

Cookie `Secure=false` chỉ cho HTTP local. Khi triển khai HTTPS đặt `SESSION_COOKIE_SECURE=true`; listener cấu hình trước khi ứng dụng phục vụ request. Giữ `HttpOnly=true`.

---

## 13. Session

### 13.1. Nội dung được lưu

| Key | Nội dung |
|---|---|
| `user` | `SessionUserDTO` |
| `csrfToken` | Một token cho cả session |
| `guestCart` | `Map<variantId, quantity>` (`ConcurrentHashMap`) |
| `checkout:<token>` | Token thanh toán đã cấp |
| `flash` | Thông báo một lần |

| Phạm vi | Dữ liệu |
|---|---|
| Request | Danh sách sản phẩm, chi tiết đơn, lỗi validation, DTO hiển thị |
| Session | Các key ở trên |
| Database | Giỏ và wishlist của CustomerEntity, đơn hàng, mọi dữ liệu cần giữ lâu |
| Cookie | Chỉ cookie session do Tomcat quản lý |

Không lưu `EntityManager`, DAO, Service, danh sách lớn trong session. Không làm "ghi nhớ đăng nhập".

Không lưu Entity, mật khẩu, giá hay tổng tiền trong session.

### 13.2. Vòng đời

**Đăng nhập**
```java
SessionUserDTO user = authService.authenticate(form.email(), form.password());
req.getSession();                      // bảo đảm có session
req.changeSessionId();                 // chống session fixation; xóa các checkout token cũ trước khi gán user
HttpSession s = req.getSession();
s.setAttribute("user", user);
s.setAttribute("csrfToken", CsrfUtil.newToken());
if (user.isCustomer()) {
    @SuppressWarnings("unchecked")
    Map<Long, Integer> guest = (Map<Long, Integer>) s.getAttribute("guestCart");
    if (guest != null) cartService.merge(user.getId(), guest);
}
s.removeAttribute("guestCart");
resp.sendRedirect(SafeRedirect.resolve(req, form.returnUrl()));
```

- Gộp giỏ: cộng số lượng, chặn ở 99, bỏ biến thể ngừng bán, xóa `guestCart` sau khi commit.
- Đăng xuất: POST + CSRF → `session.invalidate()`; toàn bộ user, token, giỏ tạm, flash bị xóa. Giỏ của CustomerEntity vẫn ở database.
- Hết hạn: 30 phút không hoạt động. Request thường chuyển về đăng nhập; AJAX trả 401.
- Khóa tài khoản hoặc đổi vai trò: `AuthFilter` đọc lại `status`, `role` từ DB ở mỗi request được bảo vệ; bị khóa thì hủy session.
- Đổi mật khẩu: kiểm tra mật khẩu hiện tại; hủy session hiện tại nếu muốn yêu cầu đăng nhập lại.

### 13.3. AuthFilter (đăng nhập + phân quyền)

```java
public class AuthFilter implements Filter {
    private final AuthService authService = new AuthService();

    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        HttpSession session = req.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute("user");

        if (user != null) {
            user = authService.reload(user.getId()).orElse(null);   // rỗng nếu bị khóa
            if (user == null) session.invalidate();
        }
        if (user == null) {
            if ("XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
                resp.sendError(401);
            } else {
                String back = "GET".equals(req.getMethod()) ? RequestUtil.pathWithQuery(req) : "/home";
                resp.sendRedirect(req.getContextPath() + "/auth/login?returnUrl="
                        + URLEncoder.encode(back, StandardCharsets.UTF_8));
            }
            return;
        }
        session.setAttribute("user", user);
        String path = req.getServletPath() + Objects.toString(req.getPathInfo(), "");
        if (!Permissions.allows(user, path)) { resp.sendError(403); return; }
        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, resp);
    }
}
```

```java
public final class Permissions {
    public static boolean allows(SessionUserDTO u, String path) {
        if (path.startsWith("/account/")) return u.isCustomer();
        if (u.isCustomer()) return false;
        if ("ADMIN".equals(u.getRole())) return true;
        if (matches(path, "/admin/dashboard")) return true;
        if (matches(path, "/admin/products", "/admin/categories", "/admin/brands", "/admin/attributes",
                    "/admin/skin-types", "/admin/reviews", "/admin/orders",
                    "/admin/payments")) return "SALES".equals(u.getRole());
        if (matches(path, "/admin/inventory", "/admin/purchases", "/admin/suppliers"))
            return "WAREHOUSE".equals(u.getRole());
        return false;                                   // mặc định từ chối
    }
    private static boolean matches(String path, String... bases) {
        for (String b : bases) if (path.equals(b) || path.startsWith(b + "/")) return true;
        return false;
    }
}
```

`Permissions` đặt trong `filter`. `/cart` là đường dẫn công khai; khi người dùng đã đăng nhập, `CartService` kiểm tra tài khoản còn `ACTIVE` trước khi thay đổi giỏ.

`SafeRedirect` chỉ chấp nhận đường dẫn bắt đầu bằng một dấu `/`, không bắt đầu bằng `//`, không chứa `\` hoặc ký tự xuống dòng.

Session lưu trong bộ nhớ một Tomcat; đồ án chạy một instance.

---

## 14. Bảo mật

| Nguy cơ | Biện pháp **BẮT BUỘC** |
|---|---|
| Lộ mật khẩu | BCrypt cost 12 (có salt sẵn); không log mật khẩu |
| Dò mật khẩu | Thông báo chung; (Mức 2) giới hạn số lần sai |
| Session fixation | `changeSessionId()` khi đăng nhập |
| Đánh cắp cookie | HTTPS, `HttpOnly`, `Secure`, `SameSite=Lax` |
| CSRF | Synchronizer token cho mọi POST |
| XSS | Escape khi in; (tùy chọn) CSP |
| SQL/JPQL injection | Tham số hóa; `ORDER BY` theo danh sách trắng |
| IDOR | Truy vấn kèm chủ sở hữu: `WHERE id = :id AND customer.id = :me` |
| Leo thang quyền | `AuthFilter` + kiểm tra chủ sở hữu trong Service |
| Sửa giá phía client | Server tự tính mọi số tiền |
| Open redirect | `SafeRedirect` |
| Upload độc hại | Xem 14.3 (nếu có upload) |
| Lộ cấu hình | Mật khẩu DB lấy từ biến môi trường |

### 14.1. CSRF

```java
public class CsrfFilter implements Filter {
    private static final Set<String> SAFE = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    public void doFilter(ServletRequest r, ServletResponse s, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) r;
        HttpServletResponse resp = (HttpServletResponse) s;
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (SAFE.contains(req.getMethod()) && (path.startsWith("/assets/") || path.startsWith("/media/"))) {
            chain.doFilter(req, resp);
            return;
        }
        HttpSession session = req.getSession();
        String expected = CsrfUtil.getOrCreate(session);

        if (!SAFE.contains(req.getMethod())) {
            String sent = Optional.ofNullable(req.getHeader("X-CSRF-Token"))
                                  .orElseGet(() -> req.getParameter("_csrf"));
            if (sent == null || !MessageDigest.isEqual(
                    sent.getBytes(StandardCharsets.UTF_8),
                    expected.getBytes(StandardCharsets.UTF_8))) {
                resp.sendError(403);
                return;
            }
        }
        chain.doFilter(req, resp);
    }
}
```

Token sinh bằng `SecureRandom` (32 byte). FormDTO upload phải có `@MultipartConfig` trên servlet đích để filter đọc được `_csrf`.

### 14.2. Header (Mức 2; CSP, HSTS tùy môi trường)

```
Content-Security-Policy: default-src 'self'; img-src 'self' data:; frame-ancestors 'none'; form-action 'self'
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
Referrer-Policy: strict-origin-when-cross-origin
Strict-Transport-Security: max-age=31536000          (chỉ khi chạy HTTPS)
```

CSP/HSTS là phần nâng cao, chỉ cấu hình khi thực sự deploy HTTPS; nếu dùng ảnh ngoài, cần kiểm tra URL và điều chỉnh img-src. Bản đầu dùng ảnh cục bộ.

`META-INF/context.xml`:
```xml
<Context>
  <CookieProcessor sameSiteCookies="lax"/>
</Context>
```

### 14.3. Upload ảnh (chỉ khi làm chức năng upload)

Nếu chưa làm upload, `ProductImageEntity.url` nhập đường dẫn ảnh có sẵn.

- Chỉ JPEG, PNG, WebP; kiểm tra magic bytes, không tin phần mở rộng.
- `maxFileSize` 5 MB.
- Tên file do server sinh (UUID); lưu **ngoài** thư mục WAR.
- `/media/*` chuẩn hóa đường dẫn, chặn `..`.
- Ghi file trước, lưu DB sau; DB lỗi thì xóa file.

---

## 15. Đồng bộ dữ liệu và tương tranh

### 15.1. Quy tắc

| Kỹ thuật | Dùng khi |
|---|---|
| UPDATE nguyên tử có điều kiện | Trừ/cộng kho; không đọc rồi ghi lại số lượng cũ |
| Pessimistic lock | Khóa CustomerEntity/CartEntity khi đặt; OrderEntity khi hủy/xác nhận; PurchaseOrderEntity khi nhận; CouponEntity và ShippingMethodEntity khi sử dụng/sửa |
| Optimistic lock | InventoryEntity khi sửa tồn thủ công; tùy chọn cho form quản trị khác |
| UNIQUE/CHECK | Chốt chặn cuối ở DB |
| Idempotency token | Chống gửi lặp checkout |

Không dùng `synchronized` thay transaction hoặc khóa DB. Service thực hiện tất cả thay đổi liên quan bằng cùng EntityManager, DAO không tự commit.

### 15.2. Hai khách mua cùng sản phẩm

Còn 1 sản phẩm: A và B cùng UPDATE tồn kho với điều kiện quantity >= 1. A thành công và commit; B chờ rồi nhận 0 dòng, rollback. Không bán vượt kho. Không giữ hàng khi thêm giỏ.

Thứ tự checkout: CustomerEntity → CartEntity → ShippingMethodEntity → InventoryEntity (variantId tăng dần) → CouponEntity. Sửa địa chỉ khóa CustomerEntity; sửa ShippingMethodEntity/CouponEntity khóa đúng dòng rồi kiểm tra tham chiếu. Hủy đơn khóa OrderEntity → InventoryEntity tăng dần → CouponEntity; xác nhận PaymentEntity khóa OrderEntity trước. Mọi đường thay đổi giỏ DB khóa CartEntity. Không gọi dịch vụ ngoài trong transaction.

### 15.3. Đơn chờ thanh toán

Nhân viên kiểm tra danh sách WAITING_PAYMENT và hủy thủ công khi quá hạn theo quy ước demo (ví dụ 24 giờ). Không có job tự động. Hủy đúng một lần giải phóng hàng và coupon.

### 15.4. Chống đặt trùng và nhiều tab

- `CheckoutTokens.issue` tạo mã ngẫu nhiên đủ mạnh (ví dụ LN + 20 ký tự), lưu vào session, giới hạn số token và thời hạn. `verify` kiểm tra token thuộc session khách hiện tại; xóa token cũ khi đăng nhập tài khoản khác.
- `orderCode` UNIQUE; đặt đơn cùng token trả về đơn đã tạo của đúng khách; kiểm tra trước giỏ trống. Giữ token đã dùng trong thời hạn để request lặp nhận cùng đơn. Hết hạn thì báo tải lại trang.
- Mọi thao tác thay đổi giỏ DB (thêm, sửa, xóa, gộp, đặt hàng) khóa CartEntity. Giỏ session khởi tạo an toàn và dùng ConcurrentHashMap.merge/compute, không đọc rồi ghi số lượng rời rạc. Kiểm tra quantity 1–99.
- POST thành công redirect; disable nút submit phía JS chỉ cải thiện UX. Không dựa vào JS để chống đặt trùng. Hai tab cùng gửi một token chỉ tạo một OrderEntity; hai token với cùng giỏ sẽ tuần tự và tab sau gặp giỏ trống (trừ khi khách chủ động thêm hàng mới). Kiểm tra giỏ/giá/phí cũ là cải tiến sau luồng chính, không bắt buộc trong bản đầu.

### 15.5. Version khi cập nhật tồn kho và form quản trị

InventoryEntity luôn có version; điều chỉnh thủ công so version từ form với version hiện tại và để JPA kiểm tra lúc commit. JPQL tăng/giảm tồn phải tăng version. Với Entity khác, chỉ dùng version nếu form và mapping đều có.

```java
ProductEntity p = em.find(ProductEntity.class, form.id());
if (p == null) throw new NotFoundException("Không tìm thấy sản phẩm");
if (p.getVersion() != form.version())
    throw new BusinessException("Sản phẩm đã được người khác cập nhật, vui lòng tải lại");
p.update(form);
```

### 15.6. Kiểm tra đồng thời bắt buộc

| Tình huống | Bảo vệ |
|---|---|
| Đăng ký cùng email | Email chuẩn hóa + UNIQUE |
| Dùng lượt coupon cuối | Khóa CouponEntity rồi kiểm tra và tăng usedCount |
| Khách hủy khi nhân viên đóng gói | Khóa OrderEntity, kiểm tra quyền và trạng thái |
| Hai người nhận một phiếu nhập | Khóa PurchaseOrderEntity, kiểm tra ORDERED |
| Xác nhận thanh toán/hoàn tiền hai lần | Khóa OrderEntity, kiểm tra PaymentEntity và OrderEntity |
| Sửa CouponEntity, ShippingMethodEntity, AddressEntity lúc checkout | Cùng quy tắc khóa và bảo toàn dữ liệu đã tham chiếu |

---

## 16. Cấu hình, logging, hiệu năng

### 16.1. DataSource, `persistence.xml` và Listener

- Tomcat quản lý một pool DBCP cho `java:comp/env/jdbc/lunea`. Resource khai báo trong `src/main/webapp/META-INF/context.xml` và tham chiếu trong `WEB-INF/web.xml`. JAR PostgreSQL nằm trong `lib/` của Tomcat.
- `JpaConfig` tra cứu DataSource qua JNDI và truyền vào Hibernate bằng `jakarta.persistence.nonJtaDataSource`. Mọi DAO dùng kết nối Hibernate cấp từ pool này. `persistence.xml` khai báo persistence unit `RESOURCE_LOCAL`, danh sách Entity và cấu hình schema `update`.
- `AppContextListener` mở ValidatorFactory và EntityManagerFactory khi khởi động, rồi đóng cả hai lúc dừng. Tomcat đóng pool của ứng dụng.

### 16.2. Logging

- Mức 1: ERROR cho lỗi hệ thống. Mức 2: WARN (từ chối truy cập), INFO (đăng nhập, đặt/hủy đơn).
- (Tùy chọn) Gắn `requestId`, `userId` bằng MDC.
- Không log mật khẩu, session ID, token.

### 16.3. Hiệu năng

- Phân trang mọi danh sách.
- Tránh N+1: `join fetch` cho quan hệ N-1, batch fetch cho collection; không `join fetch` collection kèm phân trang.
- Bật nén và cache dài hạn cho file tĩnh.
- Không giữ transaction trong lúc gọi dịch vụ ngoài.

---

### 16.4. Chạy dự án

1. Cài JDK 21, Maven, Tomcat 10.1, Docker Desktop; PostgreSQL chỉ chạy trong Docker.
2. Chạy `docker compose up`, chờ PostgreSQL sẵn sàng; Ctrl+C để dừng. Dữ liệu giữ trong named volume.
3. Chép JAR PostgreSQL vào `lib/` của Tomcat. Cấu hình mặc định trong `META-INF/context.xml` khớp với Compose. Dùng VM option `-Duser.timezone=Asia/Ho_Chi_Minh`. Cách ghi đè cấu hình DB bằng biến môi trường được mô tả trong [hướng dẫn chạy dự án](HUONG_DAN_CHAY_DU_AN.md#4-cấu-hình-smart-tomcat-trong-intellij).
4. `mvn clean verify`, deploy `target/lunea.war` lên Tomcat 10.1 với context `/lunea` (hoặc WAR exploded từ IDE).
5. Mở `/lunea/home`, đọc log khởi động và kiểm tra bảng `brands` được tạo khi chưa có. Trang chủ hiện là JSP tĩnh.
6. Sau khi tích hợp đủ Entity tài khoản: bổ sung seed ADMIN, mật khẩu lấy từ biến môi trường `ADMIN_PASSWORD`; khi đó mới kiểm tra đăng nhập và phân quyền.

Chi tiết cài đặt, biến môi trường và kiểm thử nằm trong `README.md`. Không tự xóa volume để sửa lỗi schema; sao lưu trước khi tạo lại database dev.

---

## 17. Kiểm thử

### 17.1. Ma trận kiểm thử tay (Mức 1)

| Chức năng | Thành công | Dữ liệu sai | Không có quyền | Không tồn tại | Lỗi database / đồng thời |
|---|---|---|---|---|---|
| Đăng ký, đăng nhập, đăng xuất | Tạo tài khoản, vào được; đăng xuất mất phiên | Email sai dạng, mật khẩu yếu, sai mật khẩu | Tài khoản `LOCKED`; POST thiếu CSRF | Email chưa đăng ký (thông báo chung) | Đăng ký trùng email đồng thời |
| CRUD sản phẩm | Thêm, sửa, ẩn; biến thể có tồn kho | Giá âm, SKU trùng, thiếu tên | CustomerEntity, WAREHOUSE vào `/admin/products` → 403 | Sửa id không có → 404 | Hai tab cùng sửa |
| Tìm kiếm, lọc | Đúng danh mục, thương hiệu, giá | `page=abc`, `sort` lạ, min > max | Không thấy sản phẩm `HIDDEN` | Slug sai → 404 | Tắt PostgreSQL → trang 500, không lộ stack trace |
| Giỏ hàng | Thêm, sửa, xóa; gộp khi đăng nhập | Số lượng 0, 100, chữ | EmployeeEntity không dùng giỏ | Biến thể không có | Hai tab cùng thêm |
| Checkout | Tạo đơn, trừ kho, giỏ trống | Giỏ trống, thiếu địa chỉ | Dùng địa chỉ của người khác | Phương thức vận chuyển không có | Bấm hai lần; hết hàng; lỗi giữa chừng phải rollback |
| CouponEntity | Giảm đúng cả hai loại | Hết hạn, hết lượt, chưa đạt mức tối thiểu | SALES vào `/admin/coupons` → 403 | Mã không có | Hai người dùng lượt cuối |
| Thanh toán COD | PaymentEntity `PENDING` → `COMPLETED` khi hoàn tất | Hoàn tất đơn sai trạng thái | CustomerEntity không tự xác nhận | Đơn không có | Xác nhận hai lần |
| Quản lý đơn | Chuyển trạng thái đúng thứ tự; hủy trả kho | Nhảy trạng thái | Khách xem đơn người khác → 404 | Id không có | Khách hủy lúc nhân viên đổi trạng thái |
| Chuyển khoản | Xác nhận tiền rồi chuyển WAITING_CONFIRMATION | Sai số tiền, xác nhận lại | CustomerEntity không tự xác nhận | PaymentEntity không có | Hai nhân viên xác nhận cùng lúc |
| Hủy đơn đã thu tiền | CANCELED; xác nhận hoàn tiền thủ công | Hủy đơn SHIPPING/COMPLETED | Khách hủy đơn người khác | Đơn không có | Không hoàn kho/lượt coupon hai lần |
| Kho, nhập hàng | Nhận phiếu cộng kho | Số lượng ≤ 0, giá âm | SALES vào `/admin/purchases` → 403 | Phiếu không có | Nhận phiếu hai lần |
| Phân quyền | Mỗi vai trò vào đúng trang | | Gõ URL trực tiếp, gửi POST thủ công | | Bị khóa khi đang đăng nhập |

### 17.2. Test tự động (Mức 2)

| Loại | Nội dung |
|---|---|
| Unit | `discountFor`, `canMoveTo`, tính tiền, validator, `SafeRedirect` |
| Integration | Service trên database test riêng `lunea_test` (không dùng H2) |
| Concurrency | Đặt hàng đồng thời |

`src/test/resources/META-INF/persistence.xml` được phép dùng `create-drop` **chỉ cho database test**.

```java
@Test
void shouldNotOversellWhenOrderingConcurrently() throws Exception {
    Long variantId = fixtures.variantWithStock(10);
    List<Long> customers = fixtures.customersWithCart(30, variantId, 1);
    ExecutorService pool = Executors.newFixedThreadPool(10);
    List<Future<Boolean>> results = customers.stream().map(id -> pool.submit(() -> {
        try { checkout.placeOrder(id, fixtures.formFor(id)); return true; }
        catch (BusinessException e) { return false; }
    })).toList();
    int success = 0;
    for (Future<Boolean> f : results) if (f.get(30, TimeUnit.SECONDS)) success++;
    pool.shutdown();
    assertEquals(10, success);
    assertEquals(0, fixtures.stockOf(variantId));
}
```

### Tiêu chí nghiệm thu

- [ ] Không bán vượt tồn kho khi đặt đồng thời
- [ ] Gửi lặp checkout chỉ tạo một đơn
- [ ] CouponEntity không vượt `usageLimit`
- [ ] Hủy đơn hai lần chỉ cộng kho một lần
- [ ] Đơn hủy chưa thu tiền chuyển PaymentEntity CANCELED; đơn hủy đã thu tiền chỉ REFUNDED sau khi xác nhận hoàn tiền
- [ ] Khách A không xem được đơn, địa chỉ của khách B
- [ ] POST thiếu CSRF bị từ chối
- [ ] Sửa sản phẩm, tắt coupon, thay phí ship hoặc sửa địa chỉ không làm đổi đơn cũ
- [ ] Tổng OrderEntity = subtotal − discount + shippingFee; PaymentEntity.amount đúng, không cộng phí hai lần
- [ ] Hết hàng suy ra từ InventoryEntity; một khách tối đa một WishlistEntity
- [ ] Tài khoản bị khóa mất quyền ở request kế tiếp
- [ ] Không có scriptlet, không lộ stack trace

---

## 18. Quy trình làm việc nhóm (4 người)

### 18.1. Phân công và tài liệu chính thức

File `LUNEA_Phan_Cong_Cong_Viec.md` là nguồn duy nhất cho phân công chi tiết, mã công việc, chủ file, dependency và tiến độ. Không duy trì bảng A–D song song.

| Thành viên | Module | Số class nghiệp vụ |
|---|---|---:|
| Thịnh | Nền tảng, giỏ hàng, checkout, đơn, thanh toán | 5 |
| Trung | Tài khoản, địa chỉ, nhân sự, wishlist, đánh giá | 9 |
| Thi | Hàng hóa, SkinTypeEntity, tìm kiếm, giao diện | 9 |
| Vinh | Kho, nhập hàng, coupon, vận chuyển, dashboard | 6 |

Tổng: 29 class nghiệp vụ, 8 enum. Mỗi Entity tự khai báo khóa chính và sử dụng Lombok.

### 18.2. File dùng chung

Theo bảng chủ file tại mục 5 của file phân công. Chủ file review thay đổi; Thịnh review các thay đổi nền tảng, schema, bảo mật và giao dịch; CRUD có thể review chéo.

### 18.3. Hợp đồng giữa các module

Theo mục 4 của file phân công. DAO trong luồng nhiều bước dùng transaction chung do Service mở. CRUD độc lập áp dụng mục 7.2.

### 18.4. Thứ tự tích hợp

Khung + CRUD mẫu → đăng nhập, sản phẩm, tồn kho → giỏ và checkout COD → coupon, chuyển khoản, quản lý đơn và nhập hàng → wishlist, đánh giá, dashboard → kiểm thử. Chi tiết ở mục 2 file phân công.

### 18.5. Quy ước

- Nhánh cá nhân cố định: `thinh`, `trung`, `thi`, `vinh`; chỉ commit/push vào nhánh của mình. Tích hợp vào `main` bằng PR có review và merge commit, giữ nhánh sau merge.
- Package `com.lunea`; tên class tiếng Anh; giao diện tiếng Việt.
- **Hoàn thành** = có validation hai phía, kiểm tra quyền, xử lý lỗi, đã thử theo mục 17, đạt quy chuẩn mục 20.

---

## 19. Quyết định đã chốt

| Nội dung | Quyết định |
|---|---|
| Class Diagram | 29 class nghiệp vụ, 8 enum; không thêm Entity mới |
| Tổng tiền OrderEntity | Tính từ OrderItemEntity, CouponEntity và ShippingMethodEntity; finalTotal gồm phí ship |
| Địa chỉ | OrderEntity tham chiếu AddressEntity; archive bản cũ khi sửa; không thêm snapshot vào OrderEntity |
| Thuộc tính kỹ thuật | id, version, archived, field mapping chỉ ở code |
| WishlistEntity | Mỗi CustomerEntity tối đa một |
| Tồn kho | Suy ra hết hàng từ InventoryEntity; ProductEntity chỉ ACTIVE/HIDDEN |
| Thanh toán | COD, chuyển khoản xác nhận thủ công và VNPAY Sandbox (IPN + ReturnURL); hoàn tiền toàn bộ xác nhận thủ công nếu đơn đã thu tiền bị hủy |
| Phạm vi | Không xử lý trả hàng sau nhận, không lịch sử chuyển trạng thái, không giao lại khi giao thất bại |
| CouponEntity/ShippingMethodEntity | Bảo toàn bản ghi được OrderEntity tham chiếu |
| Ảnh | Đường dẫn cục bộ trước; upload chỉ nếu còn thời gian |
| Vai trò | ADMIN, SALES, WAREHOUSE cố định |
| RegionEntity | Cây tự tham chiếu; seed dữ liệu mẫu hai cấp, không sửa tên lịch sử |
| Hạ tầng | Entity-Code-First; một Tomcat, một kho; không framework thêm |
| Kiểm thử | Ưu tiên luồng COD và các kiểm tra an toàn dữ liệu; bổ sung chức năng phụ sau |

---

## 20. Quy chuẩn code (**BẮT BUỘC**)

Không có một chuẩn chính thức duy nhất cho "MVC Servlet". Quy chuẩn dưới đây ghép quy ước đặt tên Java phổ biến, cách chia lớp Model 2 (mục 3) và quyết định riêng của LUNEA.

### 20.1. Nguyên tắc chung

- Tên class, biến, hàm, file, bảng, URL: **tiếng Anh**, đủ nghĩa. Chữ hiển thị cho người dùng và comment: tiếng Việt.
- File UTF-8; thụt lề Java, JSP, XML, JS, CSS: 4 dấu cách, không dùng tab; tối đa 120 ký tự mỗi dòng.
- Một file Java chứa một class public, tên file trùng tên class.
- Không viết tắt tự chế (`prd`, `qty` trong tên field). Viết tắt được dùng: `id`, `url`, `dto`, `dao`, `req`, `resp`, `em`, `tx`.
- Từ viết tắt thường viết như một từ; hậu tố DAO và DTO viết hoa: `JpaConfig`, `CsrfFilter`, `imageUrl` (không viết `JPAUtil`, `imageURL`).

### 20.2. Kiểu viết

| Đối tượng | Kiểu | Ví dụ |
|---|---|---|
| Package | chữ thường, không gạch | `com.lunea.controller.admin` |
| Class, interface, enum | PascalCase, danh từ | `ProductVariantEntity` |
| Hàm, biến, field, tham số | camelCase | `findBySlug`, `unitPrice` |
| Hằng số, giá trị enum | UPPER_SNAKE_CASE | `MAX_QUANTITY`, `WAITING_PAYMENT` |
| File JSP, tag, CSS, JS, ảnh | kebab-case | `order-detail.jsp`, `app.js` |
| URL | chữ thường, kebab-case | `/admin/skin-types` |
| Bảng, cột | snake_case, bảng số nhiều | `order_items`, `unit_price` |

### 20.3. Tên file theo từng lớp

Tên class triển khai dùng hậu tố theo lớp kiến trúc; class diagram vẫn giữ tên nghiệp vụ không hậu tố. Controller kế thừa `HttpServlet`, dùng annotation `@WebServlet`; đây là đổi tên class, không thay công nghệ web. `package-info.java` và `.gitkeep` không cần trong project này; Git không lưu các thư mục rỗng.


| Lớp | Mẫu tên | Ví dụ | Đường dẫn |
|---|---|---|---|
| Entity | `XxxEntity` (số ít, hậu tố Entity) | `BrandEntity` | `entity/` |
| Enum | `EXxx` | `EOrderStatus` | `entity/enums/` |
| DAO | `XxxDAO` | `BrandDAO` | `dao/` |
| Service | `XxxService` | `BrandService` | `service/` |
| Dữ liệu vào | `XxxFormDTO`, `XxxFilterDTO` | `BrandFormDTO`, `ProductFilterDTO` | `dto/` |
| Dữ liệu ra | `XxxDTO` | `BrandDTO` | `dto/` |
| Controller khách | `XxxController` | `CartController` | `controller/client/` |
| Controller xác thực | `XxxController` | `LoginController` | `controller/auth/` |
| Controller quản trị | `AdminXxxController` | `AdminBrandController` | `controller/admin/` |
| Filter | `XxxFilter` | `AuthFilter` | `filter/` |
| Listener | `XxxListener` | `AppContextListener` | `listener/` |
| Exception | `XxxException` | `NotFoundException` | `exception/` |
| Tiện ích | `XxxUtil` | `ValidationUtil`, `ParamsUtil` | `util/` |
| Cấu hình | `XxxConfig` | `JpaConfig`, `DataSeederConfig` | `config/` |
| Test | `XxxTest` | `CouponTest` | `src/test/java/` |
| Trang danh sách / form / chi tiết | `xxx-list.jsp`, `xxx-form.jsp`, `xxx-detail.jsp` | `brand-list.jsp` | `WEB-INF/views/admin/` |
| Trang đơn lẻ | `xxx.jsp` | `cart.jsp`, `login.jsp` | `WEB-INF/views/{client,auth}/` |
| Fragment | `xxx.jspf` | `header.jspf` | `WEB-INF/views/fragments/` |
| Tag file | `xxx.tag` | `layout.tag` | `WEB-INF/tags/` |

Enum dùng tiền tố `E` để khớp kiểu thuộc tính trong class diagram. Đây là quy ước của dự án, không phải quy ước chung của Java. DAO và Service không tạo cặp interface + `Impl`.

### 20.4. Tên biến

| Trường hợp | Quy tắc | Đúng | Tránh |
|---|---|---|---|
| Một đối tượng | Danh từ số ít | `order` | `o1`, `data` |
| Danh sách | Số nhiều | `orders` | `orderList1` |
| Map | `xxxByYyy` | `stockByVariantId` | `map` |
| Khóa | `xxxId` | `customerId` | `cid` |
| Service, DAO | Tên class viết thường đầu | `brandService`, `brandDao` | `service1`, `dao` |
| Tiền | Nói rõ loại tiền | `unitPrice`, `finalTotal` | `money` |
| Thời gian | `xxxAt`; giữ tên diagram nếu khác | `createdAt`, `startDate` | `time` |
| Boolean mới | `is`, `has`, `can` | `hasCoupon` | `flag`, `check` |

Biến một chữ cái chỉ dùng trong lambda ngắn và vòng lặp chỉ số.

**Boolean trong Entity:** giữ tên theo diagram (`isActive`, `isDefault`, `isPrimary`, `isHidden`). Getter của field `boolean isActive` là `isActive()`, nên JSP viết `${view.active}`, còn JPQL dùng tên field `v.isActive`.

### 20.5. Tên hàm

| Lớp | Tiền tố | Ý nghĩa | Ví dụ |
|---|---|---|---|
| DAO | `findXxx` | Truy vấn, trả `Optional` hoặc `List` | `findById`, `findByCustomer` |
| DAO | `existsByXxx`, `countXxx` | Trả `boolean`, `long` | `existsByName` |
| DAO | `lockXxx` | Truy vấn có khóa | `lockByCustomer` |
| DAO | `create`, `delete` | Thêm, xóa | |
| DAO, Service | `requireXxx` | Phải có, không thì `NotFoundException` | `requireById` |
| Service | `getXxx`, `findXxx`, `searchXxx` | Đọc, trả DTO | `getDetail`, `searchProducts` |
| Service | Động từ nghiệp vụ | Thay đổi dữ liệu | `create`, `update`, `placeOrder`, `cancelOrder` |
| Entity | Động từ nghiệp vụ | Đổi trạng thái | `changeStatus`, `increaseUsage` |
| Mọi lớp | `isXxx`, `hasXxx`, `canXxx` | Trả `boolean` | `isSellable`, `canMoveTo` |
| DTO | `from` | Tạo từ request hoặc Entity | `BrandFormDTO.from(req)`, `BrandDTO.from(brand)` |

Hàm làm một việc. Nên tách khi dài quá khoảng 40 dòng hoặc lồng quá 3 cấp. Quá 4 tham số thì gom thành FormDTO. Không trả `null` cho danh sách; trả danh sách rỗng.

### 20.6. Quy chuẩn Controller (Servlet)

| Hạng mục | Quy tắc |
|---|---|
| Mapping | `@WebServlet`, một Controller cho một tài nguyên |
| Đường dẫn con | `""` danh sách, `/new`, `/edit`, `/detail` cho GET; `/create`, `/update`, `/delete`, `/cancel` cho POST |
| Thứ tự trong class | field → `doGet` → `doPost` → `showForm`, `fallbackPath` → hàm `private` |
| Hàm xử lý | `showList`, `showNewForm`, `showEditForm`, `create`, `update` |
| GET | Chuẩn bị dữ liệu → `render` (forward) |
| POST | Tạo FormDTO → validate → gọi Service → flash → redirect |
| Đường dẫn redirect | Luôn bắt đầu bằng `req.getContextPath()` |
| Cấm | JPQL, `EntityManager`, in HTML bằng `PrintWriter`, field chứa dữ liệu người dùng |

### 20.7. Tên tham số, attribute, session

| Loại | Quy tắc | Ví dụ |
|---|---|---|
| Request parameter, `name` của input | camelCase, trùng field của FormDTO | `variantId`, `couponCode` |
| Request attribute một đối tượng | camelCase số ít | `brand`, `cart` |
| Request attribute danh sách | Số nhiều; phân trang dùng `page` | `brands`, `page` |
| Lỗi validation, thông báo | Cố định | `errors`, `flash` |
| Session | camelCase | `user`, `csrfToken`, `guestCart` |
| Tham số kỹ thuật | Cố định | `_csrf`, `checkoutToken`, `returnUrl` |
| Biến môi trường | UPPER_SNAKE_CASE | `DB_URL` |
| `id`, `class` HTML và CSS | kebab-case | `cart-count`, `product-card` |
| Biến, hàm JavaScript | camelCase | `refreshCartBadge` |
| Khóa thông báo | chữ thường phân cấp bằng chấm | `variant.required` |

### 20.8. Quy chuẩn Model và DTO

**Entity**
- Thứ tự: annotation class → `id` kế thừa → field → quan hệ → `@Version` (nếu dùng) → constructor → hàm nghiệp vụ → getter.
- Chỉ viết setter hoặc `update(...)` cho trường được phép sửa; không sinh setter cho `id`, snapshot, `createdAt`.
- Collection khởi tạo ngay, không bao giờ `null`.

**DAO, Service**
- SQL và JPQL viết từ khóa HOA, bind tham số bằng `PreparedStatement` hoặc tham số JPQL đặt tên (`:name`).
- DAO tham gia transaction chung nhận `EntityManager em` hoặc `Connection connection` là tham số đầu theo tài nguyên Service cung cấp.

**JSP**
- Đầu file: `page` directive → taglib → nội dung trong `<t:layout>`.
- Tiền tố taglib cố định: `c`, `fmt`, `fn`, `t`.

### 20.9. Java 21

| Tính năng | Dùng khi | Lưu ý |
|---|---|---|
| Class thường | DTO, FormDTO và dữ liệu nội bộ | Dùng getter theo quy ước JavaBean cho DTO |
| Switch expression | Rẽ nhánh theo enum | Liệt kê đủ giá trị, hạn chế `default` |
| Pattern matching `instanceof`, `switch` | Xử lý theo kiểu | Chỉ khi dễ đọc hơn |
| Text block | JPQL dài | |
| `var` | Kiểu đã rõ ở vế phải | Không dùng cho field, tham số |
| `list.getFirst()`, `getLast()` | Lấy phần tử đầu, cuối | Ném lỗi nếu rỗng |
| Virtual thread | Không dùng | Đồ án không cần |
| Tính năng preview | **Cấm** | Không bật `--enable-preview` |

### 20.10. Lombok và Entity

DTO và FormDTO dùng Lombok `@Getter` và constructor sinh tự động khi chỉ gán field.
Đặt Jakarta Bean Validation trên FormDTO khi có ràng buộc đầu vào.

Maven đã cấu hình Lombok scope provided và annotation processor. Dùng `@Getter`, setter có chọn lọc,
`@NoArgsConstructor(access = AccessLevel.PROTECTED)`. Mỗi Entity tự khai báo `Long id`, `@Id`,
`@GeneratedValue(strategy = GenerationType.IDENTITY)`. Không dùng lớp cha chung. Nếu cần equals/hashCode,
viết theo id, phân biệt Entity chưa lưu và xử lý proxy; không để Lombok tự đưa mọi field/quan hệ vào so sánh.

### 20.11. Comment, log, Git

- Comment giải thích **lý do**, không lặp lại code. Xóa code bị comment trước khi merge.
- Javadoc cho hàm public của hợp đồng giữa các module (mục 18.3).
- Logger: `private static final Logger log = LoggerFactory.getLogger(Xxx.class);`, không dùng `System.out`.
- Import không dùng `*`, trừ `jakarta.persistence.*` trong `entity`.
- Nhánh: tên thành viên viết thường không dấu (`thinh`, `trung`, `thi`, `vinh`); hướng dẫn tạo nhánh, đồng bộ, add/commit/push và xử lý lỗi tại [Quy tắc Git](QUY_TAC_COMMIT.md).
- Commit: `<type>(<scope>): <description>`. Loại và ví dụ thống nhất theo [Quy tắc commit](QUY_TAC_COMMIT.md); ví dụ `feat(cart): add quantity update`.

`.editorconfig` đặt ở gốc dự án:
```ini
root = true

[*]
charset = utf-8
end_of_line = lf
indent_style = space
indent_size = 4
insert_final_newline = true
trim_trailing_whitespace = true
max_line_length = 120

[*.md]
trim_trailing_whitespace = false
```

### 20.12. Checklist review pull request

- [ ] Tên file, class, biến, hàm đúng mục 20.2–20.5
- [ ] File nằm đúng package, đúng lớp MVC
- [ ] Controller không có JPQL; JSP không có scriptlet
- [ ] POST có CSRF, validate và redirect
- [ ] Dữ liệu người dùng được escape khi hiển thị
- [ ] Biên dịch bằng JDK 21, không dùng `javax.servlet`, `javax.persistence`

---

> Các đoạn code là **mẫu minh họa kiến trúc**, lược bỏ import, getter và một số class phụ (`FlashUtil`, `ParamsUtil`, `CsrfUtil`, `SafeRedirect`, `RequestUtil`, `CodeGenerator`, `CommonFilter`...). Chưa được chạy thử trên Tomcat/Hibernate; cần hoàn thiện và kiểm thử khi đưa vào dự án.
