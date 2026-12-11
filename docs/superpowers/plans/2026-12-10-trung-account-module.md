# LUNEA – Kế hoạch triển khai module Tài khoản, Người dùng, Wishlist & Đánh giá (Trung: A01–A07)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Triển khai trọn vẹn 7 công việc được phân công cho Trung (`A01`–`A07`), gồm 9 Entity, 2 Enum, tầng DAO/Service/DTO/Controller/JSP và `DataSeederConfig` cho hệ thống thương mại điện tử mỹ phẩm LUNEA.

**Architecture:** Kiến trúc Model 2 (Java Servlet 6.0 + JSP 3.1/JSTL 3.0 + JPA 3.1/Hibernate 6.6 + PostgreSQL 16), Entity-Code-First. Mỗi thao tác ghi chạy trong một transaction duy nhất qua `TransactionUtil.execute`, DAO nhận `EntityManager` từ Service, Controller chỉ đọc tham số → validate `FormDTO` → gọi Service → flash + redirect (PRG) hoặc forward HTTP 422. Không đưa Entity ra JSP; chỉ truyền Display DTO dạng Java class có getter.

**Tech Stack:** JDK 21, Maven WAR (`lunea`), Tomcat 10.1 (`jakarta.*`), Hibernate 6.6.53.Final, Hibernate Validator 8.0.3.Final, Lombok 1.18.42, jBCrypt 0.4, PostgreSQL 16 (Docker Compose), JUnit 5.

**Spec:**
- Đặc tả kỹ thuật: `docs/LUNEA_Technical_Specification.md`
- Phân công & hợp đồng liên module: `docs/LUNEA_Phan_Cong_Cong_Viec.md` (Mục 3.2, 4, 5, 6)
- Quy tắc Git & Commit: `docs/QUY_TAC_COMMIT.md`
- Tham khảo giao diện (chỉ lấy bố cục/màu/copy, **không** lấy schema 32 class cũ): `magicpath-project.zip`

## Global Constraints

- **Nhánh & Commit:** Chỉ làm việc, commit và push trên nhánh cá nhân `trung`; Conventional Commits `<type>(<scope>): <description>` (tiếng Anh, động từ nguyên mẫu, ≤ 72 ký tự, ghi `Task: A0x` ở phần body). Không sửa file dùng chung (`pom.xml`, `web.xml`, `persistence.xml`, `BaseController`, `layout.tag`) ngoài phần được phép theo Mục 5 phân công; thay đổi Entity phải báo nhóm.
- **Công nghệ:** JDK 21, `jakarta.*` (cấm `javax.*`), không dùng Spring, không tạo cặp interface + `Impl` cho DAO/Service (khởi tạo bằng `new`).
- **Entity & Lombok:** Mỗi Entity tự khai báo `@Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;` (không dùng `BaseEntity`). Dùng `@Getter`, setter có chọn lọc, `@NoArgsConstructor(access = AccessLevel.PROTECTED)`; cấm `@Data` và không đưa quan hệ JPA vào `equals`/`hashCode`/`toString`. Mọi `@ManyToOne`/`@OneToOne` đặt `fetch = FetchType.LAZY`; enum dùng `@Enumerated(EnumType.STRING)`; không dùng `CascadeType.ALL` trên `@ManyToOne`/`@ManyToMany`.
- **Database & CI:** Entity-Code-First (`hibernate.hbm2ddl.auto=update`, `exclude-unlisted-classes=true` trong `persistence.xml`), không viết DDL/SQL seed. CI (`.github/workflows/build.yml`) chạy `mvn -B clean verify` **không có PostgreSQL**, nên test tích hợp DB (`lunea_test`, không dùng H2) phải đặt guard `@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")` để CI luôn xanh.
- **DTO & JSP:** `record` chỉ dùng cho `XxxFormDTO` (Java nội bộ); Display DTO bắt buộc là class có getter (EL 5.0 của Tomcat 10.1 không đọc được accessor của `record`). JSP cấm scriptlet (`scripting-invalid=true`), dùng `<t:layout>`, escape dữ liệu người dùng bằng `<c:out>` / `${fn:escapeXml(...)}`, mọi form POST có `_csrf`, lỗi validation trả 422 và giữ lại input trừ mật khẩu.
- **Quy chuẩn code (§20):** UTF-8, 4 dấu cách, tối đa 120 ký tự/dòng, không wildcard import (trừ `jakarta.persistence.*` trong `entity`), dùng SLF4J `LoggerFactory`, không `System.out` hay `printStackTrace()`, không log mật khẩu/session ID/token.
- **Quản lý phụ thuộc liên module:** Các task `A01` (phần cốt lõi), `A02`, `A04` (phần không cần `OrderDAO`), `A05` có thể triển khai **ngay lập tức** trên nền `main` hiện tại. Các điểm nối sang module của Thi (`SkinTypeEntity`, `ProductEntity` từ `P01`/`P03`) và Thịnh (`CartEntity`/`CartService` từ `T01`/`T04`, `OrderDAO` từ `T06`/`T08`, `AuthFilter` từ `T03`) được tách thành bước nối rõ ràng trong từng task để không tạo class trùng gây conflict khi merge.

## Review Focus

1. **Mật khẩu UTF-8 nhiều byte vượt giới hạn 72 byte của BCrypt:** Chuỗi 30 ký tự tiếng Việt có dấu vẫn đạt `length <= 64` nhưng vượt 72 byte UTF-8 khiến jBCrypt cắt cụt âm thầm → `PasswordUtil.validateStrength` phải kiểm tra `getBytes(UTF_8).length <= 72` và ném `ValidationException` (pin ở Task 2).
2. **Open Redirect qua `returnUrl` khi đăng nhập:** Giá trị như `//evil.com`, `https://evil.com`, `/\evil.com`, hoặc chứa `\r`/`\n` gửi vào `/auth/login` → `SafeRedirect.resolve(req, returnUrl)` phải rơi về `contextPath + "/home"` (pin ở Task 2).
3. **IDOR & rò rỉ địa chỉ đã archive:** Khách A sửa/xóa/đặt mặc định địa chỉ của khách B phải trả `NotFoundException` (404, không lộ sự tồn tại); `AddressDAO.findOwned(em, addressId, customerId)` phải lọc `archived = false` (pin ở Task 4).
4. **Khóa hoặc hạ quyền ADMIN hoạt động cuối cùng:** ADMIN tự khóa mình hoặc đổi role ADMIN cuối cùng sang `SALES`/`WAREHOUSE` → `EmployeeService` phải khóa/đếm ADMIN `ACTIVE` trong transaction và ném `BusinessException` (pin ở Task 5).
5. **Email khác hoa/thường/khoảng trắng & đua ghi UNIQUE (email, wishlist, review):** Đăng ký `" User@Lunea.VN "` khi `"user@lunea.vn"` đã tồn tại, hoặc hai request đồng thời tạo wishlist/review trùng khóa UNIQUE → chuẩn hóa `trim().toLowerCase(Locale.ROOT)` và bắt `org.hibernate.exception.ConstraintViolationException` quanh `TransactionUtil.execute` đổi thành `BusinessException` thay vì 500 (pin ở Task 2, Task 6, Task 7).

---

## Thứ tự thực hiện & Trạng thái phụ thuộc

| Task | Mã việc | GĐ | Có thể làm ngay? | Phụ thuộc từ thành viên khác |
|:-:|---|:-:|:-:|---|
| Task 1 | `A01` | 0 | **Có** (7/9 Entity + `DataSeederConfig`) | `SkinTypeEntity` & `ProductEntity` (Thi - `P01`) để hoàn tất `CustomerEntity.skinType`, `WishlistItemEntity`, `ReviewEntity` |
| Task 2 | `A02` | 1 | **Có** (chạy trọn vẹn) | Nối `CartEntity` + `CartService.merge` khi Thịnh xong `T01`/`T04` |
| Task 3 | `A03` | 1 | **Có** (hồ sơ + đổi mật khẩu) | Nối `skinTypeId` (`SkinTypeDAO`) khi Thi xong `P01`; bảo vệ route khi Thịnh xong `T03` |
| Task 4 | `A04` | 1 | **Có** (trọn vẹn CRUD + `/api/regions`) | Nối `OrderDAO.existsByShippingAddress` khi Thịnh xong `T06` (trước đó mặc định `false` qua hook) |
| Task 5 | `A05` | 3 | **Có** (logic + UI quản trị) | Bảo vệ route `/admin/employees/*`, `/admin/customers/*` qua `AuthFilter` khi Thịnh xong `T03` |
| Task 6 | `A06` | 4 | Chờ `P01`/`P03` | Cần `ProductEntity` (Thi - `P01`/`P03`) |
| Task 7 | `A07` | 4 | Chờ `P03` & `T08` | Cần `ProductEntity` (Thi - `P03`) và `OrderDAO.hasCompletedPurchase` (Thịnh - `T08`) |

> **Khuyến nghị thứ tự làm việc ngay hôm nay:** `Task 1 (A01)` → mở PR GĐ 0 → `Task 2 (A02)` → `Task 4 (A04)` → `Task 3 (A03)` → `Task 5 (A05)` → (khi Thi & Thịnh merge `P01`/`P03`/`T08`) hoàn tất nối liên module + `Task 6 (A06)` + `Task 7 (A07)`.

---

## File Structure

### Tạo mới (thuộc phạm vi Trung)
- **Enums (`src/main/java/com/lunea/entity/enums/`):** `EGender.java`, `EUserStatus.java`
- **Entities (`src/main/java/com/lunea/entity/`):** `UserEntity.java`, `CustomerEntity.java`, `EmployeeEntity.java`, `RoleEntity.java`, `RegionEntity.java`, `AddressEntity.java`, `WishlistEntity.java`, `WishlistItemEntity.java`, `ReviewEntity.java`
- **Config (`src/main/java/com/lunea/config/`):** `DataSeederConfig.java`
- **Utils (`src/main/java/com/lunea/util/`):** `PasswordUtil.java`, `SafeRedirect.java`, `SessionUtil.java` (helper tạm đọc `SessionUserDTO` trước khi Thịnh thêm `BaseController.currentUser`)
- **DTOs (`src/main/java/com/lunea/dto/`):**
  - Input (`record`): `RegisterFormDTO.java`, `LoginFormDTO.java`, `ProfileFormDTO.java`, `PasswordFormDTO.java`, `AddressFormDTO.java`, `EmployeeFormDTO.java`, `ReviewFormDTO.java`
  - Session & Display (`class` có getter): `SessionUserDTO.java`, `ProfileDTO.java`, `RegionDTO.java`, `AddressDTO.java`, `EmployeeDTO.java`, `CustomerAdminDTO.java`, `WishlistItemDTO.java`, `ReviewDTO.java`
- **DAOs (`src/main/java/com/lunea/dao/`):** `UserDAO.java`, `RegionDAO.java`, `AddressDAO.java`, `WishlistDAO.java`, `ReviewDAO.java`
- **Services (`src/main/java/com/lunea/service/`):** `AuthService.java`, `AccountService.java`, `AddressService.java`, `EmployeeService.java`, `WishlistService.java`, `ReviewService.java`
- **Controllers (`src/main/java/com/lunea/controller/`):**
  - `auth/`: `LoginController.java`, `RegisterController.java`, `LogoutController.java`
  - `client/`: `ProfileController.java`, `AddressController.java`, `RegionController.java`, `WishlistController.java`, `ReviewController.java`
  - `admin/`: `AdminEmployeeController.java`, `AdminCustomerController.java`, `AdminReviewController.java`
- **Assets UI (dựa trên `magicpath-project.zip`):**
  - `src/main/webapp/assets/css/account.css` — hệ thống token Moonlit Beauty (`--moon #FDFBFF`, `--pearl #F7F3FC`, `--lavender #E9E0F5`, `--primary #554477`, `--purple #7863A5`, `--ink #30283C`, `--muted #62576F`, `--border #DCD6E5`, `--success #287A55`, `--error #B43D4D`, font `Playfair Display` + `Be Vietnam Pro`) cùng bố cục `lu-auth` (Auth) và `lu-account` (sidebar tài khoản, thẻ địa chỉ, form, wishlist) chuyển thể từ `LUNEAMoonlitBeautyStorefrontAuth.css` & `LuneaPhase3.css`.
  - `src/main/webapp/assets/css/admin-account.css` — bố cục quản trị `.la-admin`, `.la-panel`, `.la-table` (responsive mobile card bằng `data-label`), `.la-tag`, `.la-form-grid` chuyển thể từ `LuneaAdmin.css`.
  - `src/main/webapp/assets/js/address-regions.js` — gọi `/api/regions?parentId=` để tải xã/phường hai cấp cho `address-form.jsp` (JS tách file riêng, không inline script).
- **Views (`src/main/webapp/WEB-INF/views/`):**
  - `auth/`: `login.jsp`, `register.jsp`
  - `client/`: `profile.jsp`, `password.jsp`, `address-list.jsp`, `address-form.jsp`, `wishlist.jsp`
  - `admin/`: `employee-list.jsp`, `employee-form.jsp`, `customer-list.jsp`, `review-list.jsp`
- **Tests (`src/test/java/com/lunea/`):** `entity/AccountEntityTest.java`, `util/PasswordUtilTest.java`, `util/SafeRedirectTest.java`, `service/AccountValidationTest.java`, `service/AddressRulesTest.java`, `service/EmployeeRulesTest.java`, `service/WishlistRulesTest.java`, `service/ReviewRulesTest.java`, `integration/AccountModuleIntegrationTest.java`
- **Test persistence (`src/test/resources/META-INF/persistence.xml`):** cấu hình unit `lunea-test` dùng `create-drop` chỉ cho DB test PostgreSQL `lunea_test`.

### Chỉnh sửa (phối hợp chủ file khi mở PR)
- `src/main/resources/META-INF/persistence.xml` — đăng ký `<class>` cho các Entity đã hoàn thiện mapping.
- `src/main/java/com/lunea/listener/AppContextListener.java` — gọi `new DataSeederConfig().run();` sau `JpaConfig.init();`.
- `src/main/webapp/WEB-INF/tags/layout.tag` — thêm 2 attribute tùy chọn `extraCss` và `extraJs` (tương thích ngược với mọi trang hiện có; mở PR cho Thi duyệt theo Mục 5) để các trang của Trung nạp `account.css`, `admin-account.css`, `address-regions.js`.

### Quy ước chuyển thể giao diện từ `magicpath-project.zip` sang JSP
- **Giữ nguyên thẩm mỹ Moonlit Beauty:** bảng màu (`#FDFBFF`, `#F7F3FC`, `#E9E0F5`, `#554477`, `#7863A5`, `#30283C`, `#62576F`, `#DCD6E5`), font tiêu đề `Playfair Display` / nội dung `Be Vietnam Pro` (fallback `Georgia, serif` / `Arial, sans-serif`), bo góc `8px`/`16px`, nút tối thiểu `44–48px`, trạng thái lỗi inline dưới từng input.
- **Tương thích hoàn toàn với đặc tả LUNEA:** thay state React bằng form HTML POST + `_csrf` + JSTL/EL; không đưa các mục ngoài phạm vi (`Trả hàng / Returns`, `Lịch sử trạng thái đơn`, demo role switcher, QA bar) vào JSP.
- **Độc lập CSS:** mọi rule đặt trong `account.css` (scope `.lu-auth`, `.lu-account`) và `admin-account.css` (scope `.la-admin`) để không xung đột với `app.css` của Thi.

---

### Task 1: Entity tầng Tài khoản/Địa chỉ/Wishlist/Đánh giá & DataSeederConfig (`A01` – GĐ 0)

**Files:**
- Create: `src/main/java/com/lunea/entity/enums/EGender.java`
- Create: `src/main/java/com/lunea/entity/enums/EUserStatus.java`
- Create: `src/main/java/com/lunea/entity/RoleEntity.java`
- Create: `src/main/java/com/lunea/entity/UserEntity.java`
- Create: `src/main/java/com/lunea/entity/CustomerEntity.java`
- Create: `src/main/java/com/lunea/entity/EmployeeEntity.java`
- Create: `src/main/java/com/lunea/entity/RegionEntity.java`
- Create: `src/main/java/com/lunea/entity/AddressEntity.java`
- Create: `src/main/java/com/lunea/entity/WishlistEntity.java`
- Create (sau khi Thi merge `P01` có `ProductEntity`): `src/main/java/com/lunea/entity/WishlistItemEntity.java`, `src/main/java/com/lunea/entity/ReviewEntity.java`
- Create: `src/main/java/com/lunea/config/DataSeederConfig.java`
- Modify: `src/main/resources/META-INF/persistence.xml`
- Modify: `src/main/java/com/lunea/listener/AppContextListener.java`
- Test: `src/test/java/com/lunea/entity/AccountEntityTest.java`

**Interfaces:**
- Consumes: `JpaConfig.createEntityManager()`, `TransactionUtil.execute(...)` (đã có từ `T01`/`T02`).
- Produces:
  - `EGender { MALE, FEMALE, OTHER }`, `EUserStatus { ACTIVE, LOCKED }`
  - `RoleEntity` (`table = "roles"`, `name` unique, `description`), hằng vai trò cố định `"ADMIN"`, `"SALES"`, `"WAREHOUSE"`
  - `UserEntity` (`abstract`, `@Inheritance(strategy = InheritanceType.JOINED)`, `table = "users"`, `email` unique ≤ 150, `fullName` ≤ 100, `passwordHash`, `phone` ≤ 20, `status` `EUserStatus`, `isActive()`, `lock()`, `unlock()`, `changePasswordHash(String)`)
  - `CustomerEntity extends UserEntity` (`table = "customers"`, `dateOfBirth` `LocalDate`, `gender` `EGender`, `createdAt` `LocalDateTime`, `updateProfile(...)`; trường `SkinTypeEntity skinType` nối sau `P01`)
  - `EmployeeEntity extends UserEntity` (`table = "employees"`, `hireDate` `LocalDate`, `@ManyToOne(fetch = LAZY, optional = false) RoleEntity role`, `updateInfo(...)`)
  - `RegionEntity` (`table = "regions"`, `name`, `level` int, `@ManyToOne(fetch = LAZY) RegionEntity parent`)
  - `AddressEntity` (`table = "addresses"`, `receiverName`, `receiverPhone`, `street`, `boolean isDefault`, `boolean archived`, `@ManyToOne(fetch = LAZY, optional = false) CustomerEntity customer`, `@ManyToOne(fetch = LAZY, optional = false) RegionEntity ward`, `markDefault(boolean)`, `archive()`)
  - `WishlistEntity` (`table = "wishlists"`, `updatedAt`, `@OneToOne(fetch = LAZY, optional = false) @JoinColumn(name = "customer_id", unique = true) CustomerEntity customer`)
  - `DataSeederConfig.run()` (idempotent: seed 3 `RoleEntity`, `RegionEntity` mẫu 2 cấp tỉnh/thành → xã/phường, 1 `EmployeeEntity` ADMIN với mật khẩu từ env `ADMIN_PASSWORD` hoặc skip + log WARN nếu chưa đặt; tách hàm riêng để Thi/Vinh bổ sung seed của mình).

- [ ] **Step 1: Viết test kiểm tra hành vi nội tại của Entity và chuẩn hóa email/trạng thái**

```java
// src/test/java/com/lunea/entity/AccountEntityTest.java
class AccountEntityTest {
    @Test
    void customerStartsActiveAndNormalizesEmailToLowercase() {
        CustomerEntity customer = CustomerEntity.create("Nguyen An", "  An@Lunea.VN ", "hash", "0901234567");
        assertEquals("an@lunea.vn", customer.getEmail());
        assertEquals(EUserStatus.ACTIVE, customer.getStatus());
        assertTrue(customer.isActive());
        assertNotNull(customer.getCreatedAt());
    }

    @Test
    void lockAndUnlockToggleUserStatus() {
        RoleEntity adminRole = new RoleEntity("ADMIN", "Quản trị hệ thống");
        EmployeeEntity emp = EmployeeEntity.create("Admin", "admin@lunea.vn", "hash", "0900000001",
                LocalDate.of(2026, 1, 1), adminRole);
        emp.lock();
        assertEquals(EUserStatus.LOCKED, emp.getStatus());
        assertFalse(emp.isActive());
        emp.unlock();
        assertTrue(emp.isActive());
    }

    @Test
    void archivingAddressClearsDefaultFlag() {
        CustomerEntity c = CustomerEntity.create("An", "an@lunea.vn", "hash", "0901234567");
        RegionEntity hcm = new RegionEntity("TP. Hồ Chí Minh", 1, null);
        RegionEntity ward = new RegionEntity("Phường Bến Nghé", 2, hcm);
        AddressEntity addr = AddressEntity.create(c, "An", "0901234567", ward, "12 Lê Lợi", true);
        addr.archive();
        assertTrue(addr.isArchived());
        assertFalse(addr.isDefault());
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail (chưa có Entity)**

Run: `mvn test -Dtest=AccountEntityTest`
Expected: FAIL compilation (cannot find symbol `CustomerEntity`, `EmployeeEntity`, `AddressEntity`, ...).

- [ ] **Step 3: Tạo 2 Enum (`EGender`, `EUserStatus`) và 7 Entity không phụ thuộc ngoài (`RoleEntity`, `UserEntity`, `CustomerEntity`, `EmployeeEntity`, `RegionEntity`, `AddressEntity`, `WishlistEntity`)**

Triển khai theo đúng §4.1–4.5, §5.3, §20.10:
- `UserEntity` khai báo `@Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;` và `@Inheritance(strategy = InheritanceType.JOINED)`. `CustomerEntity` và `EmployeeEntity` kế thừa khóa chính từ `UserEntity` (tạo bảng `customers` và `employees` nối khóa ngoại tới `users.id`).
- `equals`/`hashCode` theo `id` (chỉ bằng nhau khi `id != null` và dùng `Hibernate.getClass(this) == Hibernate.getClass(o)` hoặc `getClass()`).
- Đăng ký 7 `<class>` mới vào `src/main/resources/META-INF/persistence.xml`.

- [ ] **Step 4: Chạy test để xác nhận pass**

Run: `mvn test -Dtest=AccountEntityTest`
Expected: PASS (3/3 tests).

- [ ] **Step 5: Tạo `PasswordUtil` (phần hash tối thiểu cho Seeder) và `DataSeederConfig`, gắn vào `AppContextListener`**

- `DataSeederConfig.run()` mở `TransactionUtil.execute`, gọi lần lượt các hàm riêng:
  - `seedRoles(EntityManager em)`: chèn nếu chưa có `ADMIN`, `SALES`, `WAREHOUSE`.
  - `seedRegions(EntityManager em)`: chèn nếu bảng `regions` rỗng — ít nhất 2 tỉnh/thành (level 1: TP. Hồ Chí Minh, Hà Nội) và 4–6 xã/phường con (level 2, `parent` trỏ về tỉnh/thành).
  - `seedAdmin(EntityManager em)`: đọc `System.getenv("ADMIN_PASSWORD")`; nếu chưa có `admin@lunea.vn`: khi biến môi trường rỗng thì log WARN và bỏ qua (tránh hardcode mật khẩu); khi có thì băm bằng `BCrypt.hashpw(pw, BCrypt.gensalt(12))` và `persist` `EmployeeEntity` với role `ADMIN`.
- Gọi `new DataSeederConfig().run();` trong `AppContextListener.contextInitialized` ngay sau `JpaConfig.init();`.

- [ ] **Step 6: Kiểm chứng khởi động với PostgreSQL Docker + `mvn clean verify`**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`, toàn bộ unit test PASS. (Khi chạy Tomcat + Docker Compose với `ADMIN_PASSWORD`, log khởi động không báo lỗi schema, 7 bảng `users`, `customers`, `employees`, `roles`, `regions`, `addresses`, `wishlists` được tạo và có dữ liệu seed).

- [ ] **Step 7: Commit lên nhánh `trung`**

```bash
git add src/main/java/com/lunea/entity/ src/main/java/com/lunea/config/DataSeederConfig.java \
        src/main/java/com/lunea/util/PasswordUtil.java src/main/resources/META-INF/persistence.xml \
        src/main/java/com/lunea/listener/AppContextListener.java src/test/java/com/lunea/entity/AccountEntityTest.java
git commit -m "feat(entity): add account, region, address and wishlist entities with seeder" -m "Task: A01"
```

> **Ghi chú nối sau `P01` (Thi):** Khi Thi merge `SkinTypeEntity` và `ProductEntity`, bổ sung `@ManyToOne(fetch = LAZY) private SkinTypeEntity skinType;` vào `CustomerEntity`, tạo `WishlistItemEntity` (`unique(wishlist_id, product_id)`) và `ReviewEntity` (`unique(customer_id, product_id)`, `@Check(constraints = "rating between 1 and 5")`), thêm `<class>` vào `persistence.xml`.

---

### Task 2: Đăng ký, Đăng nhập, Đăng xuất, BCrypt & `SessionUserDTO` (`A02` – GĐ 1)

**Files:**
- Create: `src/main/java/com/lunea/util/PasswordUtil.java` (hoàn thiện nếu đã tạo tối thiểu ở Task 1)
- Create: `src/main/java/com/lunea/util/SafeRedirect.java`
- Create: `src/main/java/com/lunea/util/SessionUtil.java`
- Create: `src/main/java/com/lunea/dto/SessionUserDTO.java`
- Create: `src/main/java/com/lunea/dto/RegisterFormDTO.java`
- Create: `src/main/java/com/lunea/dto/LoginFormDTO.java`
- Create: `src/main/java/com/lunea/dao/UserDAO.java`
- Create: `src/main/java/com/lunea/service/AuthService.java`
- Create: `src/main/java/com/lunea/controller/auth/RegisterController.java`
- Create: `src/main/java/com/lunea/controller/auth/LoginController.java`
- Create: `src/main/java/com/lunea/controller/auth/LogoutController.java`
- Create: `src/main/webapp/assets/css/account.css`
- Modify: `src/main/webapp/WEB-INF/tags/layout.tag` (thêm attribute tùy chọn `extraCss`, `extraJs`)
- Create: `src/main/webapp/WEB-INF/views/auth/login.jsp`
- Create: `src/main/webapp/WEB-INF/views/auth/register.jsp`
- Test: `src/test/java/com/lunea/util/PasswordUtilTest.java`
- Test: `src/test/java/com/lunea/util/SafeRedirectTest.java`

**Interfaces:**
- Consumes: `UserEntity`, `CustomerEntity`, `EmployeeEntity`, `RoleEntity`, `TransactionUtil`, `ValidationUtil`, `ParamsUtil`, `CsrfUtil`, `FlashUtil`, `BaseController`.
- Produces (hợp đồng cho Thịnh `T03` `AuthFilter` và toàn nhóm):
  - `SessionUserDTO` (`implements Serializable`, `getId()`, `getFullName()`, `getType()` `"CUSTOMER"|"EMPLOYEE"`, `getRole()` `null` hoặc tên role, `isCustomer()`)
  - `AuthService.register(RegisterFormDTO form) -> SessionUserDTO`
  - `AuthService.authenticate(String email, String rawPassword) -> SessionUserDTO`
  - `AuthService.reload(Long userId) -> Optional<SessionUserDTO>` (trả `Optional.empty()` nếu không tồn tại hoặc `status != ACTIVE`)
  - `PasswordUtil.hash(String raw) -> String`, `PasswordUtil.matches(String raw, String hash) -> boolean`, `PasswordUtil.validateRawPassword(String field, String raw)`
  - `SafeRedirect.resolve(HttpServletRequest req, String returnUrl) -> String`
  - `UserDAO.findByEmail(EntityManager em, String normalizedEmail) -> Optional<UserEntity>`, `UserDAO.existsByEmail(EntityManager em, String normalizedEmail) -> boolean`

- [ ] **Step 1: Viết failing tests cho `PasswordUtil` (gồm Review Focus #1: > 72 UTF-8 bytes), `SafeRedirect` (Review Focus #2), và `RegisterFormDTO`/`LoginFormDTO` validation**

```java
// src/test/java/com/lunea/util/PasswordUtilTest.java
class PasswordUtilTest {
    @Test
    void hashUsesBcryptCost12AndMatchesRawPassword() {
        String hash = PasswordUtil.hash("Lunea2026!");
        assertTrue(hash.startsWith("$2a$12$"));
        assertTrue(PasswordUtil.matches("Lunea2026!", hash));
        assertFalse(PasswordUtil.matches("WrongPass1", hash));
    }

    @Test
    void rejectsPasswordExceeding72Utf8BytesEvenWhenCharLengthUnder64() {
        // 30 ký tự tiếng Việt có dấu > 72 bytes UTF-8 nhưng length < 64
        String vietnamese30 = "MậtKhẩuTiếngViệt1234567890ệệệệ";
        assertTrue(vietnamese30.length() <= 64);
        assertTrue(vietnamese30.getBytes(StandardCharsets.UTF_8).length > 72);
        ValidationException ex = assertThrows(ValidationException.class,
                () -> PasswordUtil.validateRawPassword("password", vietnamese30));
        assertTrue(ex.getErrors().containsKey("password"));
    }

    @Test
    void rejectsPasswordMissingLetterOrDigitOrTooShort() {
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "abc1234"));
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "abcdefgh"));
        assertThrows(ValidationException.class, () -> PasswordUtil.validateRawPassword("password", "12345678"));
        assertDoesNotThrow(() -> PasswordUtil.validateRawPassword("password", "Lunea2026"));
    }
}
```

```java
// src/test/java/com/lunea/util/SafeRedirectTest.java
class SafeRedirectTest {
    @Test
    void allowsRelativePathsAndRejectsOpenRedirects() {
        assertEquals("/lunea/account/orders?page=2", SafeRedirect.resolve("/lunea", "/account/orders?page=2"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", null));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", ""));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "//evil.com"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "https://evil.com/phish"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "/\\evil.com"));
        assertEquals("/lunea/home", SafeRedirect.resolve("/lunea", "/home\r\nSet-Cookie: a=1"));
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail**

Run: `mvn test -Dtest=PasswordUtilTest,SafeRedirectTest`
Expected: FAIL compilation.

- [ ] **Step 3: Implement `PasswordUtil`, `SafeRedirect`, `SessionUtil`, `SessionUserDTO`, `RegisterFormDTO`, `LoginFormDTO`**

- `PasswordUtil`: `BCrypt.gensalt(12)`; `validateRawPassword` kiểm tra độ dài 8–64, có ít nhất 1 chữ cái và 1 chữ số, và `raw.getBytes(UTF_8).length <= 72`.
- `SafeRedirect`: overload `resolve(String contextPath, String returnUrl)` (dễ unit test) và `resolve(HttpServletRequest req, String returnUrl)`; chỉ nhận chuỗi bắt đầu đúng một `/` (không `//`), không chứa `\`, `\r`, `\n`.
- `RegisterFormDTO` (`record`): `fullName` (`@NotBlank @Size(min=2, max=100)`), `email` (`@NotBlank @Email @Size(max=150)`), `phone` (`@NotBlank @Pattern(regexp="^0\\d{9}$")`), `password`, `confirmPassword`.
- `LoginFormDTO` (`record`): `email` (`@NotBlank @Email @Size(max=150)`), `password` (`@NotBlank`), `returnUrl`.
- `SessionUserDTO` (`final class implements Serializable` đúng §6.4).

- [ ] **Step 4: Chạy unit test để xác nhận pass**

Run: `mvn test -Dtest=PasswordUtilTest,SafeRedirectTest`
Expected: PASS.

- [ ] **Step 5: Implement `UserDAO` và `AuthService` (xử lý Review Focus #5: email chuẩn hóa + bắt `ConstraintViolationException`)**

- `UserDAO`:
  - `findByEmail(EntityManager em, String normalizedEmail)` (JPQL `SELECT u FROM UserEntity u WHERE u.email = :email`).
  - `existsByEmail(EntityManager em, String normalizedEmail)`.
  - `findById(EntityManager em, Long id)`.
  - `findEmployeeWithRole(EntityManager em, Long id)` (`JOIN FETCH e.role` để tránh N+1 trong `AuthService.reload`).
- `AuthService`:
  - `register(RegisterFormDTO form)`: kiểm tra `PasswordUtil.validateRawPassword`, so `password.equals(confirmPassword)`, chuẩn hóa email `trim().toLowerCase(Locale.ROOT)`. Trong `TransactionUtil.execute`, kiểm tra `existsByEmail`, tạo `CustomerEntity`, `em.persist(customer)`. Bắt `org.hibernate.exception.ConstraintViolationException` quanh `TransactionUtil.execute` → ném `ValidationException(Map.of("email", "Email đã được sử dụng"))`.
  - `authenticate(String email, String rawPassword)`: chuẩn hóa email; nếu không thấy hoặc mật khẩu sai → ném `BusinessException("Email hoặc mật khẩu không đúng")` (thông báo chung, không lộ email tồn tại); nếu `status == LOCKED` → ném `BusinessException("Tài khoản đã bị khóa")`. Chuyển sang `SessionUserDTO` trong cùng transaction (đọc `role.getName()` khi là `EmployeeEntity`).
  - `reload(Long userId)`: trong `TransactionUtil.execute`, tìm user; nếu null hoặc `!user.isActive()` trả `Optional.empty()`; ngược lại trả `Optional.of(toSessionUser(user))`.

- [ ] **Step 6: Implement `LoginController`, `RegisterController`, `LogoutController` và 2 JSP (`auth/login.jsp`, `auth/register.jsp`)**

- `LoginController` (`@WebServlet("/auth/login")`):
  - `doGet` → `showForm` (render `auth/login`).
  - `doPost`: `LoginFormDTO.from(req)` → `ValidationUtil.check(form)` → `authService.authenticate(...)` → `req.getSession()` → xóa mọi attribute `checkout:*` cũ → `req.changeSessionId()` → set `user` và `csrfToken = CsrfUtil.newToken()` → redirect `SafeRedirect.resolve(req, form.returnUrl())` (nếu là `EMPLOYEE` và `returnUrl` trống thì có thể redirect `/admin/dashboard` sau khi có dashboard, tạm `/home`).
- `RegisterController` (`@WebServlet("/auth/register")`): `doGet` → `auth/register`; `doPost` → validate → `authService.register(form)` → `FlashUtil.success` → redirect `/auth/login`.
- `LogoutController` (`@WebServlet("/auth/logout")`): chỉ override `doPost` (GET tự trả 405) → `HttpSession s = req.getSession(false); if (s != null) s.invalidate();` → redirect `/home`.
- JSP `auth/login.jsp`, `auth/register.jsp`: dùng `<t:layout title="..." extraCss="/assets/css/account.css">`, chuyển thể bố cục thẻ đăng nhập/đăng ký Moonlit Beauty (`lu-auth`, nền `--moon`, thẻ trắng viền `--border`, nút chính `--primary`, lỗi từng trường màu `--error`) từ `LUNEAMoonlitBeautyStorefrontAuth.tsx`; có `<input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">`, giữ lại `email`/`fullName`/`phone` bằng `${fn:escapeXml(param.xxx)}`, **không** giữ lại mật khẩu.

- [ ] **Step 7: Chạy `mvn clean verify` và commit**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`.

```bash
git add src/main/java/com/lunea/util/ src/main/java/com/lunea/dto/ \
        src/main/java/com/lunea/dao/UserDAO.java src/main/java/com/lunea/service/AuthService.java \
        src/main/java/com/lunea/controller/auth/ src/main/webapp/WEB-INF/views/auth/ \
        src/test/java/com/lunea/util/
git commit -m "feat(auth): add registration, login, logout and session user reload" -m "Task: A02"
```

---

### Task 3: Hồ sơ cá nhân, Đổi mật khẩu & Chọn loại da (`A03` – GĐ 1)

**Files:**
- Create: `src/main/java/com/lunea/dto/ProfileFormDTO.java`
- Create: `src/main/java/com/lunea/dto/PasswordFormDTO.java`
- Create: `src/main/java/com/lunea/dto/ProfileDTO.java`
- Create: `src/main/java/com/lunea/service/AccountService.java`
- Create: `src/main/java/com/lunea/controller/client/ProfileController.java`
- Create: `src/main/webapp/WEB-INF/views/client/profile.jsp`
- Create: `src/main/webapp/WEB-INF/views/client/password.jsp`
- Test: `src/test/java/com/lunea/service/AccountValidationTest.java`

**Interfaces:**
- Consumes: `CustomerEntity`, `UserDAO`, `PasswordUtil`, `SessionUtil`, `ValidationUtil`, `TransactionUtil`; (sau `P01`) `SkinTypeEntity` / `SkinTypeDAO`.
- Produces:
  - `AccountService.getProfile(Long customerId) -> ProfileDTO`
  - `AccountService.updateProfile(Long customerId, ProfileFormDTO form) -> SessionUserDTO` (cập nhật lại `fullName` cho session)
  - `AccountService.changePassword(Long customerId, PasswordFormDTO form) -> void`

- [ ] **Step 1: Viết failing test cho validation `ProfileFormDTO` và `PasswordFormDTO`**

```java
// src/test/java/com/lunea/service/AccountValidationTest.java
class AccountValidationTest {
    @Test
    void rejectsFutureDateOfBirthAndInvalidPhone() {
        ProfileFormDTO futureDob = new ProfileFormDTO("Nguyen An", "0901234567",
                LocalDate.now().plusDays(1), EGender.FEMALE, null);
        ValidationException ex1 = assertThrows(ValidationException.class, () -> ValidationUtil.check(futureDob));
        assertTrue(ex1.getErrors().containsKey("dateOfBirth"));

        ProfileFormDTO badPhone = new ProfileFormDTO("Nguyen An", "12345",
                LocalDate.of(2000, 1, 1), EGender.FEMALE, null);
        ValidationException ex2 = assertThrows(ValidationException.class, () -> ValidationUtil.check(badPhone));
        assertTrue(ex2.getErrors().containsKey("phone"));
    }

    @Test
    void acceptsValidProfileWithOptionalFieldsNull() {
        ProfileFormDTO valid = new ProfileFormDTO("Nguyen An", "0901234567", null, null, null);
        assertDoesNotThrow(() -> ValidationUtil.check(valid));
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail**

Run: `mvn test -Dtest=AccountValidationTest`
Expected: FAIL compilation.

- [ ] **Step 3: Implement `ProfileFormDTO`, `PasswordFormDTO`, `ProfileDTO`, `AccountService`**

- `ProfileFormDTO` (`record`): `fullName` (`@NotBlank @Size(min=2, max=100)`), `phone` (`@NotBlank @Pattern(regexp="^0\\d{9}$")`), `dateOfBirth` (`@Past` `LocalDate`, tùy chọn), `gender` (`EGender`, tùy chọn), `skinTypeId` (`Long`, tùy chọn).
- `PasswordFormDTO` (`record`): `currentPassword` (`@NotBlank`), `newPassword` (`@NotBlank`), `confirmPassword` (`@NotBlank`).
- `ProfileDTO` (`class` có getter + static `from(CustomerEntity)`): `id`, `fullName`, `email`, `phone`, `dateOfBirthText` (`yyyy-MM-dd` để bind `<input type="date">`), `gender`, `skinTypeId`, `skinTypeName`.
- `AccountService`:
  - `updateProfile`: tìm `CustomerEntity` bằng `em.find`; kiểm tra tồn tại & `ACTIVE`; cập nhật `fullName`, `phone`, `dateOfBirth`, `gender` (và `skinType` khi `P01` đã merge); trả `SessionUserDTO` mới để Controller cập nhật session.
  - `changePassword`: kiểm tra `PasswordUtil.validateRawPassword("newPassword", form.newPassword())`, so `newPassword.equals(confirmPassword)`, kiểm tra `PasswordUtil.matches(form.currentPassword(), customer.getPasswordHash())` (sai → `ValidationException` trường `currentPassword`), băm mật khẩu mới bằng cost 12 và gọi `customer.changePasswordHash(...)`.

- [ ] **Step 4: Chạy test để xác nhận pass**

Run: `mvn test -Dtest=AccountValidationTest`
Expected: PASS.

- [ ] **Step 5: Implement `ProfileController` (`/account/profile`, `/account/password`) và 2 JSP (`client/profile.jsp`, `client/password.jsp`)**

- `ProfileController` (`@WebServlet({"/account/profile", "/account/password"})`):
  - Kiểm tra `SessionUserDTO` (chỉ `CUSTOMER`, nếu không đăng nhập hoặc không phải customer xử lý an toàn trước khi `AuthFilter` có mặt).
  - `GET /account/profile` → `profile.jsp`; `POST /account/profile` → validate → `updateProfile` → cập nhật `session.setAttribute("user", updated)` → flash → PRG `/account/profile`.
  - `GET /account/password` → `password.jsp`; `POST /account/password` → validate → `changePassword` → `req.changeSessionId()` (hoặc `invalidate()` nếu muốn bắt đăng nhập lại) → flash → PRG `/account/password`.
- `client/profile.jsp`, `client/password.jsp`: dùng `<t:layout ... extraCss="/assets/css/account.css">` với bố cục `AccountLayout` (sidebar trái gồm các mục `Hồ sơ`, `Đổi mật khẩu`, `Sổ địa chỉ`, `Yêu thích`, `Đơn hàng` — **bỏ** mục `Trả hàng` ngoài phạm vi; cột phải là thẻ `.lu-section` chuyển thể từ `LuneaPhase3.tsx`). `password.jsp` **tuyệt đối không** in lại `param.currentPassword`, `param.newPassword`, `param.confirmPassword`.

- [ ] **Step 6: Chạy `mvn clean verify` và commit**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`.

```bash
git add src/main/java/com/lunea/dto/Profile*.java src/main/java/com/lunea/dto/PasswordFormDTO.java \
        src/main/java/com/lunea/service/AccountService.java \
        src/main/java/com/lunea/controller/client/ProfileController.java \
        src/main/webapp/WEB-INF/views/client/profile.jsp src/main/webapp/WEB-INF/views/client/password.jsp \
        src/test/java/com/lunea/service/AccountValidationTest.java
git commit -m "feat(account): add customer profile and password management" -m "Task: A03"
```

---

### Task 4: Sổ địa chỉ, `RegionEntity` hai cấp, mặc định & Archive (`A04` – GĐ 1)

**Files:**
- Create: `src/main/java/com/lunea/dao/RegionDAO.java`
- Create: `src/main/java/com/lunea/dao/AddressDAO.java`
- Create: `src/main/java/com/lunea/dto/RegionDTO.java`
- Create: `src/main/java/com/lunea/dto/AddressFormDTO.java`
- Create: `src/main/java/com/lunea/dto/AddressDTO.java`
- Create: `src/main/java/com/lunea/service/AddressService.java`
- Create: `src/main/java/com/lunea/controller/client/AddressController.java`
- Create: `src/main/java/com/lunea/controller/client/RegionController.java`
- Create: `src/main/webapp/assets/js/address-regions.js`
- Create: `src/main/webapp/WEB-INF/views/client/address-list.jsp`
- Create: `src/main/webapp/WEB-INF/views/client/address-form.jsp`
- Test: `src/test/java/com/lunea/service/AddressRulesTest.java`

**Interfaces:**
- Consumes: `CustomerEntity`, `RegionEntity`, `AddressEntity`, `TransactionUtil`, `ValidationUtil`, `ParamsUtil`, `BaseController`; (sau `T06`) `OrderDAO.existsByShippingAddress(EntityManager em, Long addressId) -> boolean`.
- Produces (hợp đồng quan trọng cho Thịnh `T06` Checkout):
  - `AddressDAO.findOwned(EntityManager em, Long addressId, Long customerId) -> Optional<AddressEntity>` (chỉ trả địa chỉ thuộc `customerId` và `archived = false`)
  - `AddressDAO.findActiveByCustomer(EntityManager em, Long customerId) -> List<AddressEntity>` (`JOIN FETCH a.ward w LEFT JOIN FETCH w.parent`, `archived = false`, mặc định lên đầu)
  - `RegionDAO.findRoots(EntityManager em) -> List<RegionEntity>`, `RegionDAO.findByParent(EntityManager em, Long parentId) -> List<RegionEntity>`, `RegionDAO.isLeaf(EntityManager em, Long regionId) -> boolean`
  - `AddressService.list(Long customerId) -> List<AddressDTO>`, `getOwnedForEdit(Long customerId, Long addressId) -> AddressDTO`, `create(Long customerId, AddressFormDTO form) -> Long`, `update(Long customerId, Long addressId, AddressFormDTO form) -> Long`, `delete(Long customerId, Long addressId) -> void`, `setDefault(Long customerId, Long addressId) -> void`
  - `GET /api/regions?parentId=` trả JSON mảng `[{"id":...,"name":"...","level":...}]` (public).

- [ ] **Step 1: Viết failing tests cho validation `AddressFormDTO`, quy tắc IDOR/archived (Review Focus #3) và logic archive khi địa chỉ đã được đơn hàng tham chiếu**

```java
// src/test/java/com/lunea/service/AddressRulesTest.java
class AddressRulesTest {
    @Test
    void rejectsShortStreetAndInvalidReceiverPhone() {
        AddressFormDTO form = new AddressFormDTO(null, "An", "090123", 10L, "123", false);
        ValidationException ex = assertThrows(ValidationException.class, () -> ValidationUtil.check(form));
        assertTrue(ex.getErrors().containsKey("receiverPhone"));
        assertTrue(ex.getErrors().containsKey("street"));
    }

    @Test
    void acceptsValidAddressForm() {
        AddressFormDTO form = new AddressFormDTO(null, "Nguyen An", "0901234567", 10L, "12 Đường Lê Lợi", true);
        assertDoesNotThrow(() -> ValidationUtil.check(form));
    }

    @Test
    void buildRegionJsonEscapesSpecialCharactersSafely() {
        String json = RegionController.toJson(List.of(new RegionDTO(2L, "Phường \"A\"", 2)));
        assertEquals("[{\"id\":2,\"name\":\"Phường \\\"A\\\"\",\"level\":2}]", json);
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail**

Run: `mvn test -Dtest=AddressRulesTest`
Expected: FAIL compilation.

- [ ] **Step 3: Implement `RegionDAO`, `AddressDAO`, `RegionDTO`, `AddressFormDTO`, `AddressDTO`**

- `AddressDAO.findOwned(EntityManager em, Long addressId, Long customerId)`:
  `SELECT a FROM AddressEntity a JOIN FETCH a.ward w LEFT JOIN FETCH w.parent WHERE a.id = :id AND a.customer.id = :customerId AND a.archived = false`
- `AddressDAO.clearDefaultForCustomer(EntityManager em, Long customerId)`:
  `UPDATE AddressEntity a SET a.isDefault = false WHERE a.customer.id = :customerId AND a.isDefault = true`
- `RegionDAO.isLeaf(EntityManager em, Long regionId)`:
  kiểm tra `regionId` tồn tại và `SELECT COUNT(r) FROM RegionEntity r WHERE r.parent.id = :id` bằng `0`.

- [ ] **Step 4: Implement `AddressService` đúng quy tắc khóa `CustomerEntity` (§5.4, §8.6, §15.2)**

- Mọi thao tác ghi (`create`, `update`, `delete`, `setDefault`) **khóa `CustomerEntity` trước** bằng `em.find(CustomerEntity.class, customerId, LockModeType.PESSIMISTIC_WRITE)` (cùng thứ tự khóa với `CheckoutService` để không deadlock).
- Kiểm tra `wardId` tồn tại và `regionDao.isLeaf(em, form.wardId())`; nếu không phải nút lá → `ValidationException(Map.of("wardId", "Vui lòng chọn xã/phường hợp lệ"))`.
- Địa chỉ của người khác hoặc đã `archived` → `NotFoundException("Không tìm thấy địa chỉ")` (HTTP 404, không lộ sự tồn tại).
- Quy tắc sửa/xóa khi đã được `OrderEntity` tham chiếu (dùng `BiPredicate<EntityManager, Long> isReferencedChecker`, mặc định `false` cho đến khi Thịnh cung cấp `OrderDAO.existsByShippingAddress`):
  - **Sửa bản đã tham chiếu:** gọi `oldAddress.archive()` (tự bỏ `isDefault`), tạo `AddressEntity` mới và `em.persist(replacement)`.
  - **Sửa bản chưa tham chiếu:** cập nhật trực tiếp.
  - **Xóa bản đã tham chiếu:** `oldAddress.archive()`.
  - **Xóa bản chưa tham chiếu:** `em.remove(oldAddress)`.
- Khi `isDefault = true` (hoặc đây là địa chỉ active đầu tiên của khách): gọi `addressDao.clearDefaultForCustomer(em, customerId)` trước rồi đặt `isDefault = true`.

- [ ] **Step 5: Implement `RegionController` (`/api/regions`), `AddressController` (`/account/addresses`, `/account/addresses/*`) và 2 JSP (`address-list.jsp`, `address-form.jsp`)**

- `RegionController` (`@WebServlet("/api/regions")`): `doGet` đọc `parentId = ParamsUtil.longOrNull(req, "parentId")`; nếu null trả tỉnh/thành (roots), có `parentId` trả danh sách con dạng `application/json;charset=UTF-8`.
- `AddressController` (`@WebServlet({"/account/addresses", "/account/addresses/*"})`):
  - GET `""` → danh sách; `/new` → form mới (kèm danh sách tỉnh/thành); `/edit?id=` → form sửa (chỉ của chủ sở hữu).
  - POST `/create`, `/update`, `/delete`, `/default` → PRG về `/account/addresses`.
- `address-list.jsp` & `address-form.jsp`: dùng bố cục `AccountLayout` + thẻ `.lu-address-card` (hiển thị badge `Mặc định`, nút `Đặt mặc định` / `Sửa` / `Xóa` dạng POST + `_csrf`) chuyển thể từ `LuneaPhase3.tsx`. `address-form.jsp` nạp `extraJs="/assets/js/address-regions.js"` để load xã/phường hai cấp qua `fetch` tới `/api/regions?parentId=` (không dùng inline script theo §11.1).

- [ ] **Step 6: Chạy `mvn clean verify` và commit**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`.

```bash
git add src/main/java/com/lunea/dao/RegionDAO.java src/main/java/com/lunea/dao/AddressDAO.java \
        src/main/java/com/lunea/dto/RegionDTO.java src/main/java/com/lunea/dto/Address*.java \
        src/main/java/com/lunea/service/AddressService.java \
        src/main/java/com/lunea/controller/client/AddressController.java \
        src/main/java/com/lunea/controller/client/RegionController.java \
        src/main/webapp/WEB-INF/views/client/address-*.jsp \
        src/test/java/com/lunea/service/AddressRulesTest.java
git commit -m "feat(address): add address book, two-level regions and archive rules" -m "Task: A04"
```

---

### Task 5: Quản lý Nhân viên (3 role cố định) & Khách hàng khóa/mở (`A05` – GĐ 3)

**Files:**
- Create: `src/main/java/com/lunea/dto/EmployeeFormDTO.java`
- Create: `src/main/java/com/lunea/dto/EmployeeDTO.java`
- Create: `src/main/java/com/lunea/dto/CustomerAdminDTO.java`
- Create: `src/main/java/com/lunea/service/EmployeeService.java`
- Create: `src/main/java/com/lunea/controller/admin/AdminEmployeeController.java`
- Create: `src/main/java/com/lunea/controller/admin/AdminCustomerController.java`
- Create: `src/main/webapp/assets/css/admin-account.css`
- Create: `src/main/webapp/WEB-INF/views/admin/employee-list.jsp`
- Create: `src/main/webapp/WEB-INF/views/admin/employee-form.jsp`
- Create: `src/main/webapp/WEB-INF/views/admin/customer-list.jsp`
- Modify: `src/main/java/com/lunea/dao/UserDAO.java` (thêm query nhân viên, khách hàng, đếm/khóa ADMIN active, tìm `RoleEntity`)
- Test: `src/test/java/com/lunea/service/EmployeeRulesTest.java`

**Interfaces:**
- Consumes: `UserEntity`, `EmployeeEntity`, `CustomerEntity`, `RoleEntity`, `UserDAO`, `PasswordUtil`, `TransactionUtil`, `ValidationUtil`.
- Produces:
  - `EmployeeService.listEmployees() -> List<EmployeeDTO>`, `listRoles() -> List<RoleEntity>` (hoặc `RoleDTO`), `getEmployee(Long id) -> EmployeeDTO`, `createEmployee(EmployeeFormDTO form) -> Long`, `updateEmployee(EmployeeFormDTO form) -> void`, `toggleEmployeeStatus(Long employeeId, EUserStatus nextStatus) -> void`
  - `EmployeeService.listCustomers() -> List<CustomerAdminDTO>`, `toggleCustomerStatus(Long customerId, EUserStatus nextStatus) -> void`

- [ ] **Step 1: Viết failing tests cho validation `EmployeeFormDTO` và quy tắc bảo vệ ADMIN cuối cùng (Review Focus #4)**

```java
// src/test/java/com/lunea/service/EmployeeRulesTest.java
class EmployeeRulesTest {
    @Test
    void preventsLockingOrDemotingLastActiveAdmin() {
        assertThrows(BusinessException.class,
                () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, false, 1L));
        assertDoesNotThrow(
                () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, false, 2L));
        assertDoesNotThrow(
                () -> EmployeeService.ensureNotRemovingLastActiveAdmin(true, true, 1L));
        assertDoesNotThrow(
                () -> EmployeeService.ensureNotRemovingLastActiveAdmin(false, false, 1L));
    }

    @Test
    void validatesEmployeeFormRequiredFields() {
        EmployeeFormDTO invalid = new EmployeeFormDTO(null, "A", "not-email", "123", null, null, null, "");
        ValidationException ex = assertThrows(ValidationException.class, () -> ValidationUtil.check(invalid));
        assertTrue(ex.getErrors().containsKey("fullName"));
        assertTrue(ex.getErrors().containsKey("email"));
        assertTrue(ex.getErrors().containsKey("phone"));
        assertTrue(ex.getErrors().containsKey("roleId"));
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail**

Run: `mvn test -Dtest=EmployeeRulesTest`
Expected: FAIL compilation.

- [ ] **Step 3: Bổ sung truy vấn vào `UserDAO` và implement `EmployeeFormDTO`, `EmployeeDTO`, `CustomerAdminDTO`, `EmployeeService`**

- `UserDAO`: `findAllEmployees(em)` (`JOIN FETCH e.role ORDER BY e.id DESC`), `findAllCustomers(em)`, `findRoleById(em, roleId)`, `findAllRoles(em)`, `lockActiveAdmins(em)` (`SELECT e FROM EmployeeEntity e WHERE e.role.name = 'ADMIN' AND e.status = :active` với `PESSIMISTIC_WRITE` để chống hai ADMIN đồng thời hạ quyền nhau).
- `EmployeeService`:
  - `createEmployee`: bắt buộc có mật khẩu ban đầu đạt `PasswordUtil.validateRawPassword`, băm bằng `PasswordUtil.hash`, kiểm tra email unique (chuẩn hóa chữ thường, bắt `ConstraintViolationException`), `roleId` phải thuộc 3 role cố định trong DB.
  - `updateEmployee` / `toggleEmployeeStatus`: khóa danh sách ADMIN active trước khi đổi role hoặc chuyển sang `LOCKED`; gọi `ensureNotRemovingLastActiveAdmin(wasActiveAdmin, willBeActiveAdmin, activeAdminCount)` — nếu `activeAdminCount <= 1` mà mất quyền ADMIN active → ném `BusinessException("Không thể khóa hoặc hạ quyền ADMIN hoạt động cuối cùng")`.
  - `toggleCustomerStatus`: tìm `CustomerEntity` (không thấy → `NotFoundException`), gọi `lock()` hoặc `unlock()`.

- [ ] **Step 4: Chạy test để xác nhận pass**

Run: `mvn test -Dtest=EmployeeRulesTest`
Expected: PASS.

- [ ] **Step 5: Implement `AdminEmployeeController` (`/admin/employees`, `/admin/employees/*`), `AdminCustomerController` (`/admin/customers`, `/admin/customers/*`) và 3 JSP**

- Kiểm tra vai trò `ADMIN` trong controller (bổ sung phòng thủ theo chiều sâu bên cạnh `AuthFilter` của Thịnh).
- `AdminEmployeeController`: GET `""`, `/new`, `/edit?id=`; POST `/create`, `/update`, `/lock`, `/unlock` → PRG về `/admin/employees`.
- `AdminCustomerController`: GET `""`; POST `/lock`, `/unlock` → PRG về `/admin/customers`.
- `employee-list.jsp`, `employee-form.jsp`, `customer-list.jsp`: nạp `extraCss="/assets/css/admin-account.css"`, chuyển thể bố cục `.la-admin` / `.la-panel` / `.la-table` (có `data-label` cho mobile) / `.la-tag` (badge `ACTIVE`/`LOCKED` và role) / `.la-form-grid` từ `LuneaAdmin.tsx` (bỏ thanh QA & demo switcher). `employee-form.jsp` chỉ hiện trường `password` khi tạo mới (`empty employee`); dropdown role chỉ liệt kê 3 role cố định từ DB; không hiển thị `passwordHash` ở bất kỳ màn hình nào.

- [ ] **Step 6: Chạy `mvn clean verify` và commit**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`.

```bash
git add src/main/java/com/lunea/dao/UserDAO.java src/main/java/com/lunea/dto/Employee*.java \
        src/main/java/com/lunea/dto/CustomerAdminDTO.java src/main/java/com/lunea/service/EmployeeService.java \
        src/main/java/com/lunea/controller/admin/AdminEmployeeController.java \
        src/main/java/com/lunea/controller/admin/AdminCustomerController.java \
        src/main/webapp/WEB-INF/views/admin/employee-*.jsp src/main/webapp/WEB-INF/views/admin/customer-list.jsp \
        src/test/java/com/lunea/service/EmployeeRulesTest.java
git commit -m "feat(employee): add admin employee management and customer lock controls" -m "Task: A05"
```

---

### Task 6: Wishlist – Danh sách yêu thích (`A06` – GĐ 4, thực hiện sau `P01`/`P03`)

**Files:**
- Create: `src/main/java/com/lunea/entity/WishlistItemEntity.java` (nếu chưa tạo ở bước nối sau `P01`)
- Modify: `src/main/java/com/lunea/entity/WishlistEntity.java` (thêm `@OneToMany(mappedBy = "wishlist", cascade = CascadeType.ALL, orphanRemoval = true) List<WishlistItemEntity> items`)
- Modify: `src/main/resources/META-INF/persistence.xml` (đăng ký `WishlistItemEntity`)
- Create: `src/main/java/com/lunea/dao/WishlistDAO.java`
- Create: `src/main/java/com/lunea/dto/WishlistItemDTO.java`
- Create: `src/main/java/com/lunea/service/WishlistService.java`
- Create: `src/main/java/com/lunea/controller/client/WishlistController.java`
- Create: `src/main/webapp/WEB-INF/views/client/wishlist.jsp`
- Test: `src/test/java/com/lunea/service/WishlistRulesTest.java`

**Interfaces:**
- Consumes: `CustomerEntity`, `WishlistEntity`, `ProductEntity` (Thi `P01`), `EProductStatus`, `TransactionUtil`, `ParamsUtil`, `BaseController`.
- Produces:
  - `WishlistService.list(Long customerId) -> List<WishlistItemDTO>`
  - `WishlistService.add(Long customerId, Long productId) -> void` (idempotent khi sản phẩm đã có trong wishlist)
  - `WishlistService.remove(Long customerId, Long productId) -> void`

- [ ] **Step 1: Viết failing test kiểm tra `WishlistEntity` không thêm trùng sản phẩm và cập nhật `updatedAt`**

```java
// src/test/java/com/lunea/service/WishlistRulesTest.java
class WishlistRulesTest {
    @Test
    void wishlistItemRejectsNullWishlistOrProduct() {
        assertThrows(NullPointerException.class, () -> WishlistItemEntity.create(null, null));
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail**

Run: `mvn test -Dtest=WishlistRulesTest`
Expected: FAIL compilation.

- [ ] **Step 3: Implement `WishlistItemEntity`, `WishlistDAO`, `WishlistItemDTO`, `WishlistService`**

- `WishlistItemEntity`: `@Table(name = "wishlist_items", uniqueConstraints = @UniqueConstraint(columnNames = {"wishlist_id", "product_id"}))`, `addedAt` `LocalDateTime`, `@ManyToOne(fetch = LAZY, optional = false)` tới `WishlistEntity` và `ProductEntity`.
- `WishlistService.add(customerId, productId)`:
  - Khóa `CustomerEntity` (`PESSIMISTIC_WRITE`) để đảm bảo mỗi khách tối đa một `WishlistEntity` (§8.6).
  - Nếu chưa có `WishlistEntity` → tạo mới và `em.persist`.
  - Kiểm tra `ProductEntity` tồn tại và `status == EProductStatus.ACTIVE` (nếu không → `NotFoundException`).
  - Nếu `wishlistDao.existsItem(em, wishlist.getId(), productId)` đã đúng → không thêm trùng (idempotent); bọc `ConstraintViolationException` để an toàn khi đua ghi (Review Focus #5).
- `WishlistService.remove(customerId, productId)`: khóa `CustomerEntity`, xóa dòng khớp `(wishlist.id, productId)` của đúng khách.

- [ ] **Step 4: Implement `WishlistController` (`/account/wishlist`, `/account/wishlist/*`) và `client/wishlist.jsp`**

- GET `""` → `client/wishlist.jsp` (nạp `extraCss="/assets/css/account.css"`, dùng `AccountLayout` + lưới thẻ sản phẩm yêu thích chuyển thể từ `LuneaPhase3.tsx`, mỗi thẻ có nút bỏ yêu thích POST + `_csrf`).
- POST `/add`, `/remove` (đọc `productId = ParamsUtil.requiredLong(req, "productId")`) → flash → PRG `/account/wishlist`.

- [ ] **Step 5: Chạy `mvn clean verify` và commit**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`.

```bash
git add src/main/java/com/lunea/entity/Wishlist*.java src/main/resources/META-INF/persistence.xml \
        src/main/java/com/lunea/dao/WishlistDAO.java src/main/java/com/lunea/dto/WishlistItemDTO.java \
        src/main/java/com/lunea/service/WishlistService.java \
        src/main/java/com/lunea/controller/client/WishlistController.java \
        src/main/webapp/WEB-INF/views/client/wishlist.jsp src/test/java/com/lunea/service/WishlistRulesTest.java
git commit -m "feat(wishlist): add customer wishlist add, remove and listing" -m "Task: A06"
```

---

### Task 7: Đánh giá sản phẩm & Ẩn đánh giá (`A07` – GĐ 4, thực hiện sau `P03` & `T08`)

**Files:**
- Create: `src/main/java/com/lunea/entity/ReviewEntity.java`
- Modify: `src/main/resources/META-INF/persistence.xml` (đăng ký `ReviewEntity`)
- Create: `src/main/java/com/lunea/dao/ReviewDAO.java`
- Create: `src/main/java/com/lunea/dto/ReviewFormDTO.java`
- Create: `src/main/java/com/lunea/dto/ReviewDTO.java`
- Create: `src/main/java/com/lunea/service/ReviewService.java`
- Create: `src/main/java/com/lunea/controller/client/ReviewController.java`
- Create: `src/main/java/com/lunea/controller/admin/AdminReviewController.java`
- Create: `src/main/webapp/WEB-INF/views/admin/review-list.jsp`
- Test: `src/test/java/com/lunea/service/ReviewRulesTest.java`

**Interfaces:**
- Consumes: `CustomerEntity`, `ProductEntity` (Thi `P03`), `OrderDAO.hasCompletedPurchase(EntityManager em, Long customerId, Long productId) -> boolean` (Thịnh `T08`), `TransactionUtil`, `ValidationUtil`, `ParamsUtil`, `BaseController`.
- Produces:
  - `ReviewDAO.findVisibleByProduct(EntityManager em, Long productId) -> List<ReviewEntity>` (để Thi hiển thị trên trang chi tiết sản phẩm `P07`)
  - `ReviewService.create(Long customerId, ReviewFormDTO form) -> Long`
  - `ReviewService.listForAdmin() -> List<ReviewDTO>`
  - `ReviewService.setHidden(Long reviewId, boolean hidden) -> void`

- [ ] **Step 1: Viết failing tests cho validation `ReviewFormDTO` (rating 1–5, comment ≤ 2000)**

```java
// src/test/java/com/lunea/service/ReviewRulesTest.java
class ReviewRulesTest {
    @Test
    void rejectsRatingOutside1To5AndOversizedComment() {
        assertThrows(ValidationException.class,
                () -> ValidationUtil.check(new ReviewFormDTO(1L, 0, "Tốt")));
        assertThrows(ValidationException.class,
                () -> ValidationUtil.check(new ReviewFormDTO(1L, 6, "Tốt")));
        assertThrows(ValidationException.class,
                () -> ValidationUtil.check(new ReviewFormDTO(1L, 5, "a".repeat(2001))));
        assertDoesNotThrow(
                () -> ValidationUtil.check(new ReviewFormDTO(1L, 5, "Sản phẩm dịu nhẹ")));
    }
}
```

- [ ] **Step 2: Chạy test để xác nhận fail**

Run: `mvn test -Dtest=ReviewRulesTest`
Expected: FAIL compilation.

- [ ] **Step 3: Implement `ReviewEntity`, `ReviewDAO`, `ReviewFormDTO`, `ReviewDTO`, `ReviewService`**

- `ReviewEntity`: `@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"customer_id", "product_id"}))`, `@Check(constraints = "rating between 1 and 5")`, `rating` int, `comment` (`@Column(length = 2000)`), `boolean isHidden = false`, `hide()`, `show()`.
- `ReviewFormDTO` (`record`): `@NotNull Long productId`, `@NotNull @Min(1) @Max(5) Integer rating`, `@Size(max = 2000) String comment`.
- `ReviewService.create(customerId, form)`:
  - Kiểm tra sản phẩm tồn tại.
  - Kiểm tra `orderDao.hasCompletedPurchase(em, customerId, form.productId())` — nếu `false` → `BusinessException("Chỉ khách hàng đã hoàn tất đơn mua sản phẩm này mới có thể đánh giá")`.
  - Kiểm tra `reviewDao.existsByCustomerAndProduct(em, customerId, form.productId())` — nếu đã có → `BusinessException("Bạn đã đánh giá sản phẩm này")`.
  - Bọc `ConstraintViolationException` quanh `TransactionUtil.execute` đổi thành `BusinessException` (Review Focus #5).
- `ReviewService.setHidden(reviewId, hidden)`: tìm `ReviewEntity` (không thấy → `NotFoundException`), gọi `hide()` / `show()`.

- [ ] **Step 4: Chạy test để xác nhận pass**

Run: `mvn test -Dtest=ReviewRulesTest`
Expected: PASS.

- [ ] **Step 5: Implement `ReviewController` (`/account/reviews`), `AdminReviewController` (`/admin/reviews`, `/admin/reviews/*`) và `admin/review-list.jsp`**

- `ReviewController` (`@WebServlet("/account/reviews")`): `doPost` validate `ReviewFormDTO` → `reviewService.create(...)` → flash → redirect về trang sản phẩm (dùng `SafeRedirect` hoặc slug sản phẩm).
- `AdminReviewController` (`@WebServlet({"/admin/reviews", "/admin/reviews/*"})`): quyền `SALES` và `ADMIN`; GET `""` → `admin/review-list.jsp` (nạp `extraCss="/assets/css/admin-account.css"`, dùng `.la-panel` + `.la-table` + `.la-tag` `Hiển thị`/`Đã ẩn` chuyển thể từ `LuneaAdmin.tsx`); POST `/hide`, `/show` → PRG `/admin/reviews`.

- [ ] **Step 6: Chạy `mvn clean verify` và commit**

Run: `mvn clean verify`
Expected: `BUILD SUCCESS`.

```bash
git add src/main/java/com/lunea/entity/ReviewEntity.java src/main/resources/META-INF/persistence.xml \
        src/main/java/com/lunea/dao/ReviewDAO.java src/main/java/com/lunea/dto/Review*.java \
        src/main/java/com/lunea/service/ReviewService.java \
        src/main/java/com/lunea/controller/client/ReviewController.java \
        src/main/java/com/lunea/controller/admin/AdminReviewController.java \
        src/main/webapp/WEB-INF/views/admin/review-list.jsp src/test/java/com/lunea/service/ReviewRulesTest.java
git commit -m "feat(review): add verified purchase reviews and admin moderation" -m "Task: A07"
```

---

## Kiểm thử tích hợp PostgreSQL & Checklist nghiệm thu trước khi mở PR

- [ ] Tạo `src/test/resources/META-INF/persistence.xml` (`lunea-test`, `create-drop`) và `AccountModuleIntegrationTest` gắn `@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = ".+")` để test thật trên PostgreSQL `lunea_test`: đăng ký trùng email đồng thời, đổi session ID, khóa tài khoản mất quyền qua `AuthService.reload`, IDOR địa chỉ trả 404, sửa địa chỉ đã tham chiếu tự archive, khóa ADMIN cuối cùng bị chặn.
- [ ] Chạy kiểm thử tay theo Ma trận §17.1 (`docs/LUNEA_Technical_Specification.md`) và nhờ **Thịnh** kiểm tra chéo theo Mục 6 (`docs/LUNEA_Phan_Cong_Cong_Viec.md`).
- [ ] Kiểm tra Checklist PR §20.12 trước khi tạo Pull Request từ nhánh `trung` → `main` (merge commit, giữ nguyên nhánh `trung` sau khi merge).
