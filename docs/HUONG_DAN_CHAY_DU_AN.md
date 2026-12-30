# Hướng dẫn chạy LUNEA cho thành viên nhóm

Tài liệu này hướng dẫn chạy PostgreSQL bằng Docker và chạy ứng dụng bằng Smart Tomcat trong IntelliJ IDEA.
Docker chỉ chạy database; Tomcat chạy riêng trong IDE. Không cần tạo file `.env`, viết SQL hoặc tạo bảng thủ công.

## 1. Chuẩn bị lần đầu

| Công cụ | Yêu cầu |
|---|---|
| JDK | Java 21 |
| IntelliJ IDEA | Mở project dưới dạng Maven project |
| Maven | Dùng Maven bundled của IntelliJ hoặc Maven 3.9+ cài riêng |
| Apache Tomcat | Dòng 10.1.x; cấu hình chia sẻ hiện chọn 10.1.62 |
| Docker Desktop | Cài đặt và mở trước khi chạy Compose |
| Smart Tomcat | Plugin dùng để chạy Tomcat trong IntelliJ |

Giải nén Tomcat vào một thư mục cố định. Khi cấu hình server, chọn thư mục có các thư mục con `bin`, `conf`, `lib`, `webapps`.
Không chọn riêng thư mục `bin` hoặc file nén. Project dùng `jakarta.*`, vì vậy dùng Tomcat 10.1 như nhóm đã thống nhất.

### Mở project và đặt JDK

1. Clone repository của nhóm về máy.
2. Trong IntelliJ, chọn **File → Open**, mở thư mục có `pom.xml` và `docker-compose.yml`.
3. Nếu IDE hỏi cách mở, chọn Maven project. Chờ IDE tải dependency; có thể chọn **Reload All Maven Projects** trong cửa sổ Maven.
4. Vào **File → Project Structure → Project**, đặt **SDK = Java 21**. Kiểm tra module của project cũng dùng SDK này.
5. Trong **Settings/Preferences → Build, Execution, Deployment → Build Tools → Maven → Runner**, chọn **JRE = Java 21** hoặc Project JDK 21.

Nếu máy đã có Maven trong terminal, kiểm tra:

```sh
java -version
mvn -version
```

Nếu terminal báo `mvn: command not found`, dùng **Maven Tool Window → Lifecycle → verify** trong IntelliJ; không cần cài Maven riêng chỉ để chạy project.

### Cài Smart Tomcat

Vào **Settings/Preferences → Plugins → Marketplace**, tìm **Smart Tomcat**, cài và khởi động lại IDE nếu được yêu cầu.

## 2. Khởi động PostgreSQL

1. Mở Docker Desktop và chờ Docker engine sẵn sàng.
2. Mở Terminal trong IntelliJ, đứng tại thư mục gốc project, nơi có `docker-compose.yml`.
3. Chạy:

```sh
docker compose up
```

Giữ terminal này mở. Lần đầu Docker cần tải image PostgreSQL 16 và khởi tạo database.
Chờ log xuất hiện **`database system is ready to accept connections`** ở tiến trình PostgreSQL đang chạy.
Lần đầu khởi tạo có thể xuất hiện thông báo ready rồi shutdown tạm trước khi PostgreSQL khởi động chính thức; chờ quá trình khởi tạo hoàn tất.

Có thể mở terminal thứ hai, tại cùng thư mục project, để kiểm tra:

```sh
docker compose ps
```

Service `postgres` phải ở trạng thái chạy, sau đó chuyển sang `healthy`.

### Thông tin database đã cấu hình sẵn

| Thông tin | Giá trị |
|---|---|
| Host | `localhost` |
| Port | `5432` |
| Database | `ltweb_lunea_db` |
| User | `lunea` |
| Password | `lunea123` |
| JDBC URL | `jdbc:postgresql://localhost:5432/ltweb_lunea_db` |

Có thể dùng các giá trị trên để kết nối bằng DBeaver hoặc pgAdmin, nhưng không bắt buộc cài các công cụ này.
Docker tạo database khi khởi tạo volume. Hibernate dùng DataSource `jdbc/lunea` của Tomcat để tạo các bảng catalog, khách và giỏ đã đăng ký trong `persistence.xml`.

**Dừng database:** nhấn **Ctrl+C** tại terminal đang chạy Compose. Dữ liệu vẫn nằm trong named volume và được dùng lại lần chạy sau.
Dùng `docker compose up`, không dùng `docker compose run` một mình vì lệnh `run` cần tên service.

## 3. Build project

Sau khi Maven tải dependency xong, mở terminal thứ hai tại thư mục project và chạy:

```sh
mvn clean verify
```

Hoặc chạy **Lifecycle → clean**, sau đó **Lifecycle → verify** trong Maven Tool Window.
Kết quả mong đợi: **`BUILD SUCCESS`**, có file **`target/lunea.war`**.
Lệnh này chạy các unit test. Để kiểm tra DataSource, khởi động Tomcat với PostgreSQL theo các bước tiếp theo.

## 4. Cấu hình Smart Tomcat trong IntelliJ

Sau khi Maven tải dependency, chép `~/.m2/repository/org/postgresql/postgresql/42.7.8/postgresql-42.7.8.jar`
vào thư mục `lib/` của Tomcat 10.1 được chọn. Tomcat cần driver này để tạo DataSource trong `src/main/webapp/META-INF/context.xml`.

### Cách A — dùng cấu hình LUNEA có sẵn

Repository có file **`.run/LUNEA.run.xml`**.

1. Mở **Run → Edit Configurations** và chọn **LUNEA**. Nếu chưa thấy cấu hình, đóng và mở lại project; hoặc tạo thủ công theo cách B.
2. Chọn lại **Tomcat Server** trỏ tới thư mục Tomcat 10.1 trên máy của bạn. Đường dẫn Tomcat của người khác có thể khác đường dẫn trong cấu hình chia sẻ.
3. Kiểm tra các giá trị theo bảng bên dưới.

### Cách B — tạo cấu hình thủ công

Vào **Run → Edit Configurations → + → Smart Tomcat**, đặt tên **LUNEA Local**, rồi cấu hình:

| Trường | Giá trị |
|---|---|
| Tomcat Server | Thư mục Tomcat 10.1 đã giải nén trên máy |
| Deployment directory | **`<thư mục project>/src/main/webapp`** |
| Use classpath of module | Module của project hiện tại; cấu hình nhóm đang dùng `CosmeticStoreManagement` |
| Context path | **`/lunea`** |
| Server port | `8080` |
| VM options | `-Duser.timezone=Asia/Ho_Chi_Minh` |
| JRE, nếu có trường chọn | Java 21 |
| Before launch | Giữ bước Build/Make |
| Environment variables | Không cần khai báo biến DB |

Nếu IDE đặt tên module khác khi import Maven, chọn module thực tế chứa source của project, không chọn module của project khác.

**Deployment directory phải là `src/main/webapp` của bản clone hiện tại.** Không chọn thư mục gốc repository, `src/main/java` hoặc thư mục của một bản project cũ.
Đây là nguyên nhân đã từng gây lỗi 404 trong nhóm.

Các giá trị mặc định trong `META-INF/context.xml` khớp với Compose. Để ghi đè bằng biến môi trường
`DB_URL`, `DB_USER`, `DB_PASSWORD`, thêm VM option dưới đây. Cấu hình `LUNEA` có sẵn VM option này.

```text
-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource
```

Khi chạy bằng `catalina.sh`, có thể đặt VM option đó trong `CATALINA_OPTS`.
Chạy HTTP local nên không đặt `SESSION_COOKIE_SECURE=true`; để trống hoặc đặt `false`.

Nhấn **Apply → OK**.

### Cấu hình chuyển khoản thủ công

Để hiện lựa chọn chuyển khoản ở checkout, đặt đủ ba biến sau trong **Environment variables**
của cấu hình Smart Tomcat hoặc trong môi trường chạy `catalina.sh`, sau đó khởi động lại Tomcat.

| Biến | Giá trị do nhóm cung cấp |
|---|---|
| `LUNEA_BANK_NAME` | Tên ngân hàng nhận tiền |
| `LUNEA_BANK_ACCOUNT_NUMBER` | Số tài khoản nhận tiền |
| `LUNEA_BANK_ACCOUNT_HOLDER` | Tên chủ tài khoản |

Khi thiếu một biến, checkout chỉ hiện COD. Sau khi đặt đơn chuyển khoản, khách xem số tiền và
nội dung chuyển trên chi tiết đơn. SALES/ADMIN đối chiếu giao dịch rồi xác nhận ở **Bán hàng → Thanh toán**.

### Cấu hình thanh toán trực tuyến VNPAY Sandbox

Để bật lựa chọn **Thanh toán qua VNPAY** ở trang checkout, đăng ký tài khoản sandbox tại
`https://sandbox.vnpayment.vn/devreg/` và đặt các biến môi trường sau trong cấu hình Smart Tomcat
hoặc môi trường Render, sau đó khởi động lại ứng dụng:

| Biến | Bắt buộc | Mô tả |
|---|---|---|
| `LUNEA_VNPAY_TMN_CODE` | Có | Mã website / Terminal ID (`vnp_TmnCode`) do VNPAY Sandbox cấp |
| `LUNEA_VNPAY_HASH_SECRET` | Có | Chuỗi bí mật ký HMAC-SHA512 (`vnp_HashSecret`) do VNPAY Sandbox cấp |
| `LUNEA_VNPAY_PAY_URL` | Không | URL cổng thanh toán (mặc định `https://sandbox.vnpayment.vn/paymentv2/vpcpay.html`) |
| `LUNEA_VNPAY_RETURN_URL` | Không | URL quay về sau thanh toán (mặc định tự ghép `<origin><contextPath>/payments/vnpay/return`) |

- Nếu thiếu `LUNEA_VNPAY_TMN_CODE` hoặc `LUNEA_VNPAY_HASH_SECRET`, tùy chọn VNPAY sẽ tự ẩn.
- Ứng dụng hỗ trợ cả IPN (`GET /payments/vnpay/ipn`, trả JSON chuẩn VNPAY) lẫn cập nhật idempotent tại
  ReturnURL (`GET /payments/vnpay/return`), nên hoạt động được cả khi chạy local (`localhost:8080/lunea`)
  lẫn khi deploy công khai trên Render.
- Hạn mức giao dịch VNPAY: từ `5.000 ₫` đến dưới `1.000.000.000 ₫`. Khi giao dịch thất bại hoặc đóng
  tab giữa chừng, khách có thể bấm **Thanh toán lại qua VNPAY** hoặc **Hủy đơn hàng** trên chi tiết đơn.

### Email đặt lại mật khẩu và thư mục ảnh

- Đặt `SMTP_USER` và `SMTP_PASS` trong môi trường chạy Tomcat để gửi OTP đặt lại mật khẩu.
  Mặc định ứng dụng dùng `smtp.gmail.com`, cổng `587` và STARTTLS.
- Ảnh tải lên được lưu mặc định ở thư mục `lunea-media` dưới `CATALINA_BASE`. Có thể đặt
  `LUNEA_MEDIA_DIR` trỏ đến thư mục lưu trữ lâu dài bên ngoài WAR. Tomcat cần quyền đọc và ghi tại đó.

### Bộ dữ liệu nghiệp vụ demo

Trỏ `DB_URL`, `DB_USER` và `DB_PASSWORD` tới database dành cho demo. Trong cấu hình chạy
Tomcat hoặc phần Environment của dịch vụ Render, đặt `LUNEA_SEED_DEMO=true` và
`LUNEA_DEMO_PASSWORD` là một mật khẩu bạn tự chọn, dài 8–64 ký tự, tối đa 72 byte UTF-8,
có chữ hoa, chữ số và ký tự đặc biệt. Tài khoản ADMIN dùng `ADMIN_PASSWORD` như thường lệ.

Khi khởi động, ứng dụng nạp 60 sản phẩm, 84 biến thể, 30 khách, 300 đơn trải trong sáu tháng,
320 bản ghi thanh toán COD/chuyển khoản và 10 phiếu nhập. Các tài khoản đăng nhập bằng
`LUNEA_DEMO_PASSWORD` là `khach01@demo.lunea.example`, `sales@demo.lunea.example` và
`warehouse@demo.lunea.example`. Chỉ dùng các tài khoản này trên bản demo.

Danh mục và nguồn hãng nằm trong [catalog.txt](../src/main/resources/demo/catalog.txt).
Giá, người dùng, nhà cung cấp và giao dịch là dữ liệu mô phỏng. Ảnh minh họa theo nhóm sản phẩm
nằm trong WAR. Seeder chạy một lần trên mỗi database demo. Sau lần chạy đầu có thể bỏ
`LUNEA_SEED_DEMO` khỏi cấu hình để tắt việc nạp lúc khởi động.

Đo kích thước database demo trong công cụ PostgreSQL bằng
`SELECT pg_size_pretty(pg_database_size(current_database()));`.
Nếu dùng Render Postgres Free, xuất bản sao dữ liệu trước ngày database hết hạn.

## 5. Chạy và kiểm tra trang web

1. Giữ PostgreSQL đang chạy ở terminal Compose.
2. Chọn cấu hình **LUNEA** hoặc **LUNEA Local** vừa tạo, nhấn **Run**.
3. Chờ console Tomcat báo **`LUNEA khởi động thành công`** và server khởi động xong.
4. Mở một trong hai URL:

   - **http://localhost:8080/lunea/**
   - **http://localhost:8080/lunea/home**

Trang hiện tại có logo LUNEA, tiêu đề **“Chăm sóc làn da theo cách của bạn.”**.
Dùng tài khoản khách để kiểm tra giỏ và checkout với dữ liệu mẫu. Tài khoản SALES/ADMIN có thể mở
**Bán hàng → Thanh toán** từ trang quản trị.

Nếu đã đổi context path hoặc cổng Tomcat, URL phải đổi tương ứng.
Với cấu hình `/lunea`, không mở URL cũ `/CosmeticStoreManagement/`.

## 6. Quy trình mỗi lần chạy và dừng

**Chạy:**

1. Mở Docker Desktop.
2. Terminal tại project: `docker compose up`, chờ PostgreSQL sẵn sàng.
3. Nếu vừa pull code mới, reload Maven khi POM thay đổi và build lại project.
4. Run cấu hình LUNEA trong IntelliJ.
5. Mở `http://localhost:8080/lunea/home`.

**Dừng:**

1. Nhấn **Stop** của Tomcat trong IntelliJ.
2. Nhấn **Ctrl+C** tại terminal Compose để dừng PostgreSQL.

Không cần xóa container hoặc volume sau mỗi lần chạy. Khi sửa Java, dừng và build/chạy lại Tomcat để chắc chắn dùng code mới.

## 7. Xử lý lỗi thường gặp

| Hiện tượng | Kiểm tra và cách xử lý |
|---|---|
| `Cannot connect to the Docker daemon` | Mở Docker Desktop, chờ engine sẵn sàng rồi chạy lại Compose. |
| Không thấy `docker-compose.yml` | Terminal đang ở sai thư mục; chuyển về thư mục có `pom.xml`. |
| Lỗi tải image / kết nối Docker Hub | Kiểm tra mạng, thử lại. Nếu đã có image `postgres:16`, có thể chạy `docker compose up --pull never`. |
| Cổng `5432` bị chiếm | Kiểm tra PostgreSQL hoặc container khác đang chạy. Dừng dịch vụ trùng cổng; nếu đổi cổng Compose thì JDBC URL cũng phải đổi theo. |
| `password authentication failed` | Kiểm tra biến DB cũ trong Run Configuration. Nếu volume được tạo bằng mật khẩu cũ, đổi cấu hình Compose không tự thay mật khẩu đã lưu trong PostgreSQL. |
| `Connection refused` | PostgreSQL chưa sẵn sàng, đang dừng, hoặc địa chỉ/cổng DB không đúng. Kiểm tra `docker compose ps` và log Compose. |
| `Cannot load JDBC driver class 'org.postgresql.Driver'` | Kiểm tra JAR PostgreSQL trong `lib/` của đúng Tomcat rồi khởi động lại. |
| HTTP 404 tại `/CosmeticStoreManagement/` | Với cấu hình nhóm, dùng `/lunea/home`; kiểm tra context path. |
| HTTP 404 dù URL đúng | Kiểm tra Deployment directory là `src/main/webapp` của project hiện tại. Đọc log xem ứng dụng có lỗi startup hay không; Tomcat chạy không có nghĩa ứng dụng đã chạy thành công. |
| `Context [...] startup failed` | Tìm lỗi gốc trước dòng này trong console hoặc Tomcat Localhost Log: lỗi DB, dependency hoặc mapping. |
| Cổng `8080` bị chiếm | Dừng Tomcat cũ; hoặc đổi port trong cấu hình chạy và mở đúng URL với port mới. |
| `UnsupportedClassVersionError`, không hỗ trợ `release 21` | Kiểm tra lại Project SDK, Maven Runner và JRE chạy Tomcat đều là Java 21. |
| Không thấy Smart Tomcat trong danh sách cấu hình | Kiểm tra plugin đã cài/bật và khởi động lại IDE nếu cần. |
| Không tìm thấy module/server của cấu hình chia sẻ | Chọn lại module của bản clone và thư mục Tomcat trên máy bạn trong Edit Configurations. |

Không dùng `docker compose down -v` để xử lý lỗi thông thường: lệnh này xóa volume database của Compose project.
Nếu thực sự cần tạo lại database dev khi mapping thay đổi, sao lưu dữ liệu cần giữ và trao đổi với nhóm trước.

Khi báo lỗi cho nhóm, gửi URL đang mở, Deployment directory/context path và phần console chứa lỗi gốc, không chỉ ảnh trang 404.
