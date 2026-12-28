# LUNEA — Cosmetic Store Management

Khung đồ án Java Web chạy trên **Tomcat 10.1**, dùng Java 21, Servlet 6.0, JSP 3.1,
JSTL 3.0, HTML5/CSS3, JDBC, Hibernate 6.6 / JPA 3.1 và PostgreSQL 16 trong Docker.
Không dùng Spring, scriptlet hoặc file SQL để tạo bảng/seed.

Thành viên mới: xem [Hướng dẫn chạy Docker và thiết lập Tomcat](docs/HUONG_DAN_CHAY_DU_AN.md).
Quy ước nhóm: [Nhánh cá nhân, commit, add/push và xử lý lỗi Git](docs/QUY_TAC_COMMIT.md).

## Bản nền tảng hiện có

- Maven WAR, package gốc `com.lunea` theo MVC Controller → Service → DAO → PostgreSQL.
- `/home` hiển thị trang chủ tĩnh bằng JSP/JSTL.
- Hibernate dùng DataSource JNDI của Tomcat và tạo bảng từ các Entity đăng ký trong `persistence.xml`. `BrandDAO` là mẫu CRUD bằng JPA.
- Lombok đã có dependency và annotation processor; mỗi Entity tự khai báo khóa chính, không dùng lớp cha chung.
- Transaction, validation, exception, UTF-8, CSRF, flash và trang lỗi dùng chung.
- Không dùng file giữ chỗ `package-info.java` hoặc `.gitkeep`. Git không lưu thư mục rỗng; tạo lại khi thêm chức năng.

Project có đăng ký, đăng nhập, quản trị thương hiệu, giỏ vãng lai và giỏ tài khoản. Khách có thể đặt COD,
áp dụng mã giảm giá và xem đơn của mình. `OrderService` xử lý giao dịch hủy đơn, hoàn kho và hoàn lượt mã.
Giao diện dùng CSS cục bộ.

## 1. Chuẩn bị

Cài JDK 21, Maven 3.9+, Tomcat **10.1.x**, Docker Desktop (đang chạy).
IDE, Maven và Tomcat cùng dùng JDK 21; không dùng Tomcat 9 (`javax.*`) hoặc 11 cho khung này.

```sh
java -version
mvn -version
docker version
```

IntelliJ có Maven bundled: nếu terminal chưa có `mvn`, có thể dùng Maven Tool Window → Lifecycle → verify/package.

## 2. Chạy PostgreSQL bằng Docker Compose

Tại thư mục project, chạy:

```sh
docker compose up
```

Giữ terminal mở; nhấn **Ctrl+C** để dừng PostgreSQL. Không có restart policy nên container không tự chạy lại khi Docker khởi động.
Lần chạy tiếp theo dùng lại cùng lệnh; dữ liệu được giữ trong named volume `postgres_data`.
`docker compose run` không dùng một mình được vì cần tên service; lệnh `up` phù hợp để chạy và theo dõi log ở foreground.

Cấu hình local nằm trong `docker-compose.yml` và `src/main/webapp/META-INF/context.xml`.

| Thông tin | Giá trị |
|---|---|
| Database | `ltweb_lunea_db` |
| Host / port | `localhost:5432` |
| User | `lunea` |
| Password | `lunea123` |
| JDBC URL | `jdbc:postgresql://localhost:5432/ltweb_lunea_db` |

Không cần `.env` hoặc biến môi trường DB trong Tomcat. PostgreSQL chỉ mở cổng trên `127.0.0.1`.
Image PostgreSQL tạo database khi khởi tạo volume. Hibernate tạo bảng từ các Entity đã đăng ký trong `persistence.xml`.

Nếu volume đã có tài khoản/mật khẩu cũ, cấu hình mới không tự đổi chúng: cần đổi tài khoản hiện tại hoặc sao lưu trước khi tạo lại volume.
Không tự xóa volume chứa dữ liệu cần giữ. Nếu cổng 5432 bị chiếm, dừng dịch vụ đang dùng cổng hoặc sửa cổng Compose và JDBC URL cho khớp.

## 3. Chạy bằng Tomcat trong IntelliJ IDEA

1. Đặt Project SDK và Maven Runner JRE = Java 21; reload Maven, chạy `mvn clean verify`.
2. Chép `postgresql-42.7.8.jar` từ Maven local repository vào thư mục `lib/` của Tomcat 10.1. Tạo **Tomcat Server → Local** và chọn Tomcat đó với JRE 21.
3. Deployment: thêm WAR exploded, Application context **`/lunea`**.
4. Không cần đặt biến môi trường DB. Nếu đã khai báo `DB_URL`, `DB_USER`, `DB_PASSWORD` cũ, xóa chúng để dùng giá trị mặc định.
5. Thêm VM option `-Duser.timezone=Asia/Ho_Chi_Minh`.
6. Sau khi PostgreSQL sẵn sàng, Run Tomcat và mở **http://localhost:8080/lunea/home**.

Nếu IDE không hỗ trợ Tomcat, copy `target/lunea.war` vào `webapps/` rồi chạy `bin/catalina.sh run`
(Windows: `bin/catalina.bat run`); đặt timezone qua `CATALINA_OPTS`.
Dừng PostgreSQL bằng Ctrl+C ở terminal Compose; dừng ứng dụng bằng nút Stop của Tomcat trong IDE.

Khi cần ghi đè cho CI/database test, đặt các biến môi trường `DB_URL`, `DB_USER`, `DB_PASSWORD` và bật Tomcat EnvironmentPropertySource như trong hướng dẫn chạy.
Mật khẩu đặt sẵn dành cho môi trường phát triển local. Khi triển khai ra môi trường khác, dùng cấu hình riêng.
HTTP local dùng cookie HttpOnly, Secure=false; HTTPS đặt `SESSION_COOKIE_SECURE=true`.
Lỗi kết nối hoặc khởi tạo Hibernate sẽ làm ứng dụng không khởi động; xem console Tomcat.

## 4. Kiến trúc và cách mở rộng

```text
src/main/java/com/lunea/
  config/              JpaConfig, DataSeederConfig
  listener/            Vòng đời ứng dụng
  controller/          BaseController; auth/, client/, admin/
  filter/              CommonFilter, CsrfFilter
  service/             Nghiệp vụ và transaction
  dao/                 Truy vấn và CRUD bằng JPA, SQL riêng của PostgreSQL
  entity/              Tạo Entity theo module khi triển khai nghiệp vụ
  dto/                 FormDTO và DTO hiển thị có getter cho JSP
  exception/           AppException và 4 lớp con
  util/                TransactionUtil, ValidationUtil, ParamsUtil, CsrfUtil, FlashUtil
src/main/resources/    persistence.xml, logback.xml
src/main/webapp/       META-INF/context.xml, assets/, WEB-INF/{web.xml,tags/,views/}
src/test/              Unit test nền tảng
```

`BrandDAO` là mẫu CRUD độc lập theo chương 13. DAO đọc Entity bằng `find` hoặc `TypedQuery` và tự quản lý transaction cho `persist`, `merge` và `remove`. `BrandService` chuyển các trường cơ bản của Entity sang DTO cho JSP.
`JpaConfig` tra cứu DataSource JNDI và tạo một EntityManagerFactory cho ứng dụng. Các DAO chạy SQL riêng của PostgreSQL trên kết nối do Hibernate cấp qua `Session.doWork` hoặc `Session.doReturningWork`.
`TransactionUtil.execute` cung cấp transaction chung cho các luồng nhiều bước như giỏ hàng, checkout và hủy đơn. Giao dịch đọc chi tiết đơn hàng dùng snapshot `REPEATABLE READ READ ONLY`.
Không lưu dữ liệu người dùng trong field của Controller/Service/DAO.
Nạp các quan hệ cần dùng trước khi đóng EntityManager. JSP nhận DTO.
`persistence.xml` liệt kê Entity đã hoàn thiện, `exclude-unlisted-classes=true`; bổ sung class khi tích hợp.
File XML Persistence dùng schema 3.0 được JPA 3.1 hỗ trợ, không phải dùng `javax.persistence`.

Khi tích hợp tài khoản, thêm AuthFilter giữa CommonFilter và CsrfFilter, rồi bảo vệ các route account/admin.
Không tạo route quản trị có thể ghi dữ liệu trước khi có phân quyền.
Mọi POST có `_csrf`; GET không thay đổi dữ liệu nghiệp vụ; POST thành công dùng redirect.

Hibernate `update` phù hợp database dev của đồ án, không đảm bảo đổi tên/xóa cột hoặc sửa constraint cũ.
Khi thay đổi mapping không tương thích: thông báo nhóm, sao lưu dữ liệu cần giữ và chủ động tạo lại database dev.
Không có lệnh reset tự động trong project.

## 5. Kiểm thử

```sh
mvn clean verify
```

Các unit test hiện tại chạy mà không cần database.
Các test dữ liệu mẫu và profile integration cũ đã được bỏ. Khi triển khai Entity/nghiệp vụ,
thêm integration test trên PostgreSQL riêng, không dùng database dev.

Kiểm tra tay: chạy PostgreSQL trước, chạy Tomcat và mở `/lunea/home` để xem trang chủ tĩnh.
Listener khởi tạo Hibernate qua DataSource JNDI khi khởi động nên PostgreSQL phải sẵn sàng trước Tomcat.

## 6. Mốc GitHub và công việc tiếp theo

Chỉ commit source, cấu hình local và tài liệu thiết kế; bỏ qua `.env`, IDE, `target/`, log và ba PDF sách.
Các file đã được stage trước đó cần kiểm tra lại vì `.gitignore` không tự gỡ chúng khỏi index.
Build thành công trước khi tạo PR; không tự push/deploy từ scaffold.

Mốc tiếp theo của luồng đặt hàng là nối thao tác hủy trên trang chi tiết đơn, sau đó tích hợp quản lý đơn và
thanh toán. Ranh giới nghiệp vụ và phân công từng module nằm trong `docs/LUNEA_Technical_Specification.md`
và `docs/LUNEA_Phan_Cong_Cong_Viec.md`.

## Quy ước tên class

File Java có tên trùng class public. Entity ở package `entity` có hậu tố `Entity`
(ví dụ `ProductEntity`), DAO dùng `DAO` (`ProductDAO`), DTO dùng `DTO` (`ProductDTO`, `ProductFormDTO`).
Controller dùng `Controller` (`HomeController`) nhưng vẫn kế thừa `HttpServlet` và mapping bằng `@WebServlet`.
Service, Filter, Listener, Config, Util và Exception giữ hậu tố tương ứng. Tên bảng và URL không đổi.

`filter` xử lý chung trước/sau request: `CommonFilter` đặt UTF-8/header, `CsrfFilter` kiểm tra token POST.
`listener` theo dõi vòng đời web app: `AppContextListener` mở Hibernate khi chạy và đóng tài nguyên khi dừng.
Hai package này có code thực tế nên được giữ lại.

## Smart Tomcat trong IntelliJ

Project có cấu hình chia sẻ `.run/LUNEA.run.xml`. Chọn **LUNEA** trong danh sách Run Configuration,
chạy `docker compose up` trong terminal rồi Run. Cấu hình dùng Deployment directory
`src/main/webapp`, context `/lunea`, module `CosmeticStoreManagement` và Tomcat 10.1.62.
Nếu IntelliJ chưa hiển thị cấu hình, mở **Run → Edit Configurations** hoặc mở lại project.
Nếu Tomcat của máy bạn nằm ở đường dẫn khác, chọn lại Tomcat Server trong cấu hình LUNEA.
Mở **http://localhost:8080/lunea/** hoặc **http://localhost:8080/lunea/home**.
Cấu hình Application cũ có thể trỏ đến project khác; dùng cấu hình LUNEA mới.

## Lombok cho Entity

POM dùng Lombok 1.18.42 (scope `provided`) và annotation processor của Maven Compiler Plugin.
Trong IntelliJ, reload Maven; nếu IDE chưa nhận getter/setter, kiểm tra annotation processing được bật
trong Settings → Build, Execution, Deployment → Compiler → Annotation Processors và hỗ trợ Lombok của IDE.

Entity tự khai báo `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)` và `Long id`.
Dùng `@Getter`, `@Setter` cho trường được phép sửa và `@NoArgsConstructor(access = AccessLevel.PROTECTED)` khi cần.
Không dùng `@Data` trên Entity có quan hệ JPA: equals/hashCode/toString tự sinh có thể đi qua quan hệ lazy hoặc vòng tham chiếu.
Lombok không thay thế mapping JPA; equals/hashCode theo id và an toàn với proxy được viết riêng khi nghiệp vụ cần.
