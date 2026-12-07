# LUNEA – Phân công công việc

> Nhóm 4 người · Java 21, Servlet/JSP, JPA/Hibernate, PostgreSQL
> Đi kèm `LUNEA_Technical_Specification.md`. Bản đã giản lược; đây là **nguồn phân công chính thức** được dẫn tại mục 18 của đặc tả. 29 class nghiệp vụ, 8 enum; mỗi Entity tự khai báo khóa chính, dùng Lombok.

## 1. Tổng quan

| Thành viên | Vai trò chính | Entity | Số việc | Điểm khối lượng |
|---|---|:-:|:-:|:-:|
| **Thịnh** | Trưởng nhóm · Nền tảng và luồng bán hàng | 5 | 8 | 20 |
| **Trung** | Tài khoản, người dùng, wishlist, đánh giá | 9 | 7 | 15 |
| **Thi** | Hàng hóa, loại da, tìm kiếm và giao diện chung | 9 | 7 | 16 |
| **Vinh** | Kho, nhập hàng, coupon, vận chuyển, dashboard | 6 | 7 | 15 |

Tổng 29 class nghiệp vụ; 8 enum. Điểm: S = 1, M = 2, L = 3 (tổng 66). Đây là ước lượng tương đối để cân khối lượng, không phải số giờ; nhóm chỉnh lại nếu thấy lệch.

**Vì sao Thịnh giữ phần quan trọng nhất:** khung dự án quyết định cách cả nhóm viết code, còn giỏ hàng → checkout → đơn hàng là luồng chính, liên quan tiền, tồn kho và transaction. Thịnh review PR nền tảng, bảo mật, schema, transaction và tích hợp; các PR CRUD thông thường do chủ module/người review chéo xử lý.

## 2. Lộ trình

**Mốc trước GĐ 0 — khung GitHub:** Maven WAR/Tomcat, Docker PostgreSQL, Hibernate và trang chủ JSP tĩnh. Chưa có Entity nghiệp vụ hoặc seed; Lombok được cấu hình để triển khai Entity theo từng module. CRUD thương hiệu sẽ được làm sau trong module hàng hóa.


| GĐ | Mục tiêu | Điều kiện chuyển giai đoạn | Hạn |
|:-:|---|---|---|
| 0 | Khung dự án, Entity theo từng module, CRUD BrandEntity mẫu | Ứng dụng khởi động, mapping chạy, có dữ liệu mẫu và một luồng CRUD mẫu | ____ |
| 1 | Đăng nhập, phân quyền, hàng hóa, tồn kho, vận chuyển | Đăng nhập được; có sản phẩm còn hàng và phương thức ship active | ____ |
| 2 | Xem hàng, giỏ, checkout COD trước; thêm coupon | Đặt được đơn, kho giảm, tính tiền đúng | ____ |
| 3 | Quản lý đơn, COD/chuyển khoản thủ công, nhập hàng, nhân sự | Đơn đi đến `COMPLETED`; hủy đúng, kho chính xác | ____ |
| 4 | WishlistEntity, đánh giá, dashboard, hoàn thiện giao diện | Chức năng bổ sung chạy; có thể cắt nếu thiếu thời gian | ____ |
| 5 | Kiểm thử, sửa lỗi, báo cáo, demo | Đạt tiêu chí nghiệm thu | ____ |

## 3. Công việc từng người

### 3.1. Thịnh – Trưởng nhóm · Nền tảng và luồng bán hàng (phần quan trọng nhất)

**Entity:** `CartEntity`, `CartItemEntity`, `OrderEntity`, `OrderItemEntity`, `PaymentEntity`; mỗi Entity tự khai báo khóa chính

| ✔ | Mã | Công việc | GĐ | Cỡ | Cần trước | Xong khi |
|:-:|---|---|:-:|:-:|---|---|
| ☐ | T01 | Khung Maven, Java 21, `persistence.xml`, `JpaConfig`, `AppContextListener`; Entity phần mình | 0 | M | — | Có khung và mapping; tích hợp đủ Entity cuối GĐ 0 |
| ☐ | T02 | `TransactionUtil`, `BaseController`, AppException + 4 lớp con, `ParamsUtil`, `ValidationUtil`, `FlashUtil` | 0 | L | T01 | Phối hợp Thi làm BrandEntity CRUD mẫu chạy trọn Controller → Service → DAO → JSP |
| ☐ | T03 | `CommonFilter`, `CsrfFilter`, `AuthFilter`, `Permissions`, `web.xml` | 1 | L | T02, A02 | Sai quyền nhận 403; POST thiếu token bị từ chối |
| ☐ | T04 | Giỏ hàng khách vãng lai và CustomerEntity, gộp giỏ khi đăng nhập | 2 | L | P03, A02 | Hai tab cùng thêm không mất số lượng |
| ☐ | T06 | Checkout COD trước, áp dụng coupon, tính tiền từ quan hệ, trừ kho, PaymentEntity, chống gửi lặp | 2 | L | T04, A04, V01, V09; V08 cho coupon | Rollback khi lỗi; chỉ một đơn khi gửi lặp; tổng gồm phí ship |
| ☐ | T07 | Đơn của tôi, hủy đơn, trả kho và lượt coupon | 3 | M | T06 | Hủy hai lần chỉ cộng kho một lần |
| ☐ | T08 | Quản lý đơn, COD, chuyển khoản thủ công và hoàn tiền đơn hủy | 3 | M | T06 | Không nhảy trạng thái; tối đa một lần thu tiền; xác nhận hoàn tiền đúng |
| ☐ | T09 | ReviewEntity PR trọng yếu, tích hợp, test đặt hàng đồng thời | 5 | M | Các phần đã triển khai | `main` build được; không bán vượt kho |

**File phụ trách**

- `config/JpaConfig`, `listener/AppContextListener`, `util/*`, `exception/*`, `filter/*`, `controller/BaseController`
- `dao/CartDAO`, `OrderDAO`, `PaymentDAO`
- `service/CartService`, `CheckoutService`, `OrderService`, `PaymentService`
- `controller/client/CartController`, `CheckoutController`, `OrderController`, `PaymentController`
- `controller/admin/AdminOrderController`, `AdminPaymentController`
- DTO (`XxxFormDTO`, `XxxDTO`) và JSP của các chức năng trên

### 3.2. Trung – Tài khoản, người dùng, wishlist, đánh giá

**Entity:** `UserEntity`, `CustomerEntity`, `EmployeeEntity`, `RoleEntity`, `RegionEntity`, `AddressEntity`, `WishlistEntity`, `WishlistItemEntity`, `ReviewEntity`

| ✔ | Mã | Công việc | GĐ | Cỡ | Cần trước | Xong khi |
|:-:|---|---|:-:|:-:|---|---|
| ☐ | A01 | Entity phần mình; RegionEntity, vai trò, tài khoản ADMIN trong `DataSeederConfig` | 0 | M | T01 | Bảng tạo đúng; có dữ liệu mẫu |
| ☐ | A02 | Đăng ký, đăng nhập, đăng xuất, BCrypt, `SessionUserDTO`, `AuthService.reload` | 1 | L | T02 | Đổi session ID khi đăng nhập; tài khoản khóa không vào được |
| ☐ | A03 | Hồ sơ, đổi mật khẩu, chọn loại da | 1 | M | A02, P01 | Validate đủ; không hiện lại mật khẩu |
| ☐ | A04 | Sổ địa chỉ, RegionEntity hai cấp, địa chỉ mặc định, archive bản được tham chiếu | 1 | L | A02 | Không xem, sửa được địa chỉ người khác |
| ☐ | A05 | Quản lý nhân viên, gán 3 role cố định, khách hàng (khóa, mở) | 3 | M | T03 | Chỉ ADMIN truy cập; không khóa/hạ quyền ADMIN cuối; mật khẩu ban đầu được băm |
| ☐ | A06 | WishlistEntity | 4 | S | A02, P03 | Một WishlistEntity/khách; không trùng sản phẩm |
| ☐ | A07 | Đánh giá sản phẩm, ẩn đánh giá | 4 | M | P03, T08 | Chỉ khách có đơn COMPLETED mới đánh giá; một đánh giá/sản phẩm |

**File phụ trách**

- `dao/UserDAO`, `AddressDAO`, `RegionDAO`, `WishlistDAO`, `ReviewDAO`
- `service/AuthService`, `AccountService`, `AddressService`, `EmployeeService`, `WishlistService`, `ReviewService`
- `controller/auth/*`, `controller/client/ProfileController`, `AddressController`, `WishlistController`, `ReviewController`; `RegionController` cho `/api/regions`
- `controller/admin/AdminEmployeeController`, `AdminCustomerController`, `AdminReviewController`
- DTO (`XxxFormDTO`, `XxxDTO`) và JSP của các chức năng trên

### 3.3. Thi – Hàng hóa, tìm kiếm và giao diện chung

**Entity:** `ProductEntity`, `ProductVariantEntity`, `ProductImageEntity`, `BrandEntity`, `CategoryEntity`, `ProductAttributeEntity`, `ProductAttributeValueEntity`, `ProductVariantAttributeEntity`, `SkinTypeEntity`

| ✔ | Mã | Công việc | GĐ | Cỡ | Cần trước | Xong khi |
|:-:|---|---|:-:|:-:|---|---|
| ☐ | P01 | Entity phần mình; SkinTypeEntity mẫu; sản phẩm mẫu khi V01 sẵn sàng | 0 | M | T01, A01 | Có mapping sản phẩm, loại da, biến thể; seed sau khi InventoryDAO sẵn sàng |
| ☐ | P02 | `layout.tag`, header, footer, CSS, `app.js` | 0 | M | T01 | Mọi trang dùng chung layout |
| ☐ | P03 | CRUD sản phẩm và biến thể (tạo kèm tồn kho) | 1 | L | P01, V01 | SKU không trùng; mỗi biến thể có InventoryEntity |
| ☐ | P04 | Thương hiệu (CRUD mẫu từ GĐ 0), danh mục, thuộc tính, loại da | 1 | M | P01, T02 | Danh mục không tạo vòng; mỗi variant một giá trị/thuộc tính |
| ☐ | P05 | Ảnh sản phẩm và ảnh theo biến thể (đường dẫn ảnh cục bộ trước) | 2 | M | P03 | Chọn biến thể đổi ảnh; một ảnh chính |
| ☐ | P06 | Trang chủ, danh sách, tìm kiếm, lọc, phân trang | 2 | L | P03 | Không hiện sản phẩm `HIDDEN`; tham số lạ không gây 500 |
| ☐ | P07 | Trang chi tiết sản phẩm, chọn biến thể | 2 | M | P05 | Nút thêm giỏ gửi đúng `variantId` |

**File phụ trách**

- `dao/ProductDAO`, `ProductVariantDAO`, `BrandDAO`, `CategoryDAO`, `AttributeDAO`, `SkinTypeDAO`
- `service/CatalogService`, `ProductAdminService`, `BrandService`, `CategoryService`, `AttributeService`, `SkinTypeService`
- `controller/client/HomeController`, `ProductController`
- `controller/admin/AdminProductController`, `AdminBrandController`, `AdminCategoryController`, `AdminAttributeController`, `AdminSkinTypeController`
- `WEB-INF/tags/layout.tag`, `views/fragments/*`, `assets/*`
- DTO (`XxxFormDTO`, `XxxDTO`) và JSP của các chức năng trên

### 3.4. Vinh – Kho, nhập hàng, coupon, vận chuyển, dashboard

**Entity:** `InventoryEntity`, `SupplierEntity`, `PurchaseOrderEntity`, `PurchaseOrderItemEntity`, `CouponEntity`, `ShippingMethodEntity`

| ✔ | Mã | Công việc | GĐ | Cỡ | Cần trước | Xong khi |
|:-:|---|---|:-:|:-:|---|---|
| ☐ | V01 | Entity phần mình; `InventoryDAO.create`, `decrease`, `increase` | 0 | M | T01, P01 | Trừ quá số tồn trả `false` |
| ☐ | V02 | Trang tồn kho, điều chỉnh số lượng, cảnh báo dưới ngưỡng | 1 | M | V01, T03 | Không cho số âm |
| ☐ | V03 | Nhà cung cấp | 1 | S | T02 | CRUD có validate |
| ☐ | V04 | Phiếu nhập: tạo, đặt hàng, nhận, hủy | 3 | L | V03, P03 | Nhận hai lần chỉ cộng kho một lần |
| ☐ | V08 | CouponEntity: quản trị, DAO khóa, consumeUsage, releaseUsage, quy tắc giữ mã cũ | 2 | L | T02; phối hợp T06 | Hai loại giảm đúng; không vượt lượt; mã đã được tham chiếu không đổi điều kiện |
| ☐ | V09 | ShippingMethodEntity: CRUD, DAO lockActive, ngừng dùng bản cũ | 1 | M | T02 | Chỉ chọn bản active; thay phí không làm đổi đơn cũ |
| ☐ | V07 | Dashboard: đơn theo trạng thái, hàng sắp hết | 4 | M | T08, V02 | Số liệu khớp dữ liệu |

**File phụ trách**

- `dao/InventoryDAO`, `SupplierDAO`, `PurchaseOrderDAO`, `CouponDAO`, `ShippingMethodDAO`
- `service/InventoryService`, `SupplierService`, `PurchaseService`, `CouponService`, `ShippingMethodService`, `DashboardService`
- `controller/admin/AdminInventoryController`, `AdminSupplierController`, `AdminPurchaseController`, `AdminCouponController`, `AdminShippingController`, `AdminDashboardController`
- DTO (`XxxFormDTO`, `XxxDTO`) và JSP của các chức năng trên

V08/V09 là công việc mới thay T05; V05/V06 cũ đã bỏ. Vinh chịu trách nhiệm Entity/DAO/quản trị coupon và vận chuyển; Thịnh chịu trách nhiệm áp dụng chúng trong transaction checkout. ADMIN có quyền quản trị coupon/vận chuyển; phân công lập trình không phải quyền người dùng.

## 4. Giao tiếp giữa các phần

| Người cung cấp | Method | Người dùng | Cần có ở GĐ |
|---|---|---|:-:|
| Thịnh | `TransactionUtil.execute`, `BaseController`, `ParamsUtil`, `ValidationUtil` | Cả nhóm | 0 |
| Trung | `AddressDAO.findOwned(em, addressId, customerId)` | Thịnh | 1 |
| Thi | `ProductVariantEntity.isSellable()`, `getPrice()`, `getSku()` | Thịnh, Vinh | 0 |
| Vinh | `InventoryDAO.create(em, variant, minThreshold)` | Thi | 0 |
| Vinh | `InventoryDAO.decrease(...)`, `increase(...)` | Thịnh | 0 |
| Vinh | `CouponDAO.lockByCode(em, code)`, `CouponEntity.consumeUsage(subtotal, at)`, `CouponDAO.release(em, couponId)` | Thịnh | 2 |
| Vinh | `ShippingMethodDAO.lockActive(em, shippingMethodId)` → ShippingMethodEntity | Thịnh | 1 |
| Thịnh | `OrderDAO` kiểm tra OrderEntity đã từng tham chiếu coupon/phương thức ship; truy vấn số đơn theo status | Vinh | 1 (kiểm tra tham chiếu); 3 (dashboard) |
| Thịnh | `OrderDAO` kiểm tra AddressEntity đã được tham chiếu | Trung | 1 |
| Thịnh | `OrderDAO.hasCompletedPurchase(em, customerId, productId)` | Trung | 3 |

Người cung cấp đẩy **chữ ký method** lên trước (thân hàm tạm ném `UnsupportedOperationException`) để người dùng không phải chờ. Các mapping quan hệ liên module có thể phát triển song song; ghép đủ mapping rồi chạy Hibernate. Không dùng stub trong demo. Đổi chữ ký phải báo trước.

**Khi bị chặn:** trước khi có đăng nhập thật, dùng dữ liệu mẫu từ `DataSeederConfig`; không tự viết lại phần của người khác.

## 5. File dùng chung

| File | Chủ file | Người khác muốn sửa |
|---|---|---|
| `pom.xml`, `web.xml`, `persistence.xml`, `BaseController`, `TransactionUtil` | Thịnh | Pull request, Thịnh duyệt |
| `layout.tag`, fragments, CSS, `app.js` | Thi | Pull request, Thi duyệt |
| `DataSeederConfig` | Trung | Mỗi người viết một hàm riêng; Thi seed sản phẩm sau khi Vinh chuẩn bị InventoryEntity; Vinh seed ship/coupon |
| Entity | Theo mục 3 | Báo cả nhóm vì ảnh hưởng schema |

## 6. Kiểm thử

Mỗi người tự thử chức năng của mình theo mục 17.1 của đặc tả (thành công, dữ liệu sai, không có quyền, không tồn tại, đồng thời), rồi **một người khác thử lại**:

| Phần của | Người kiểm tra chéo |
|---|---|
| Thịnh | Vinh |
| Vinh | Thi |
| Thi | Trung |
| Trung | Thịnh |

## 7. Quy trình làm việc

1. Mỗi thành viên làm việc trên nhánh tên mình: `thinh`, `trung`, `thi`, `vinh`. Chỉ commit/push lên nhánh cá nhân; xem [hướng dẫn Git](QUY_TAC_COMMIT.md#6-quy-định-nhánh-cá-nhân).
2. Commit theo mẫu `feat(order): add checkout`; xem [Quy tắc commit](QUY_TAC_COMMIT.md).
3. Mở pull request từ nhánh cá nhân vào `main`, đạt checklist mục 20.12 của đặc tả; dùng merge commit và giữ nhánh cá nhân sau khi merge.
4. Thịnh review thay đổi nền tảng, schema, bảo mật, transaction; PR CRUD review chéo theo mục 6. PR của Thịnh do Trung hoặc Vinh review.
5. Họp ngắn 2 lần mỗi tuần: đã xong gì, đang làm gì, bị chặn ở đâu.
6. Sửa Entity thì báo nhóm; database dev bị lệch thì tạo lại (đặc tả mục 5.5).

**Một việc được tính là xong** khi: chạy được trên `main`, có validate và kiểm tra quyền, đúng quy chuẩn mục 20, đã được kiểm tra chéo.

## 8. Rủi ro cần theo dõi

| Rủi ro | Xử lý |
|---|---|
| GĐ 0 chậm làm cả nhóm chờ | Ưu tiên cao nhất; cả nhóm viết Entity cùng lúc |
| Phần của Thịnh quá tải | Đã chuyển quản trị CouponEntity và ShippingMethodEntity cho Vinh; review CRUD chia cho cả nhóm |
| Checkout trễ kéo theo đánh giá, dashboard | Chạy được bản COD không coupon trước, thêm coupon sau |
| Hết thời gian | Bỏ trước dashboard, wishlist; không bỏ transaction, phân quyền, CSRF |
