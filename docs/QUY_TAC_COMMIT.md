# Quy tắc commit, nhánh cá nhân và làm việc với GitHub — LUNEA

Áp dụng cho commit khi làm việc nhóm và push lên GitHub. Dùng cấu trúc theo Conventional Commits,
thống nhất với mẫu `feat(order): add checkout` trong tài liệu phân công.

## 1. Cấu trúc

```text
<type>(<scope>): <description>
```

Ví dụ:

```text
feat(cart): add quantity update
fix(order): restore stock only once when canceling
build(maven): configure lombok annotation processing
```

| Thành phần | Quy tắc |
|---|---|
| `type` | Loại thay đổi, viết thường; chọn trong bảng mục 2. |
| `scope` | Module hoặc khu vực thay đổi chính, viết thường, có thể dùng dấu `-`. |
| `description` | Mô tả hành động cụ thể bằng tiếng Anh, bắt đầu bằng động từ như `add`, `fix`, `update`, `remove`, `configure`. |

Quy ước của nhóm:

- Viết tiêu đề một dòng, tối đa 72 ký tự tính cả type/scope; không kết thúc bằng dấu chấm.
- Có một dấu cách sau dấu `:`; không có dấu cách trước dấu `:`.
- Dùng `add`, không dùng `added` hoặc `adding`; không cần viết tên người hoặc ngày vì Git đã lưu.
- Một commit giải quyết một mục đích; có thể gồm nhiều file nếu chúng thuộc cùng thay đổi.
- Commit lớn cần giải thích thì thêm phần nội dung sau một dòng trống, nêu lý do và ảnh hưởng; phần này có thể viết tiếng Việt.
- Scope theo nghiệp vụ hoặc khu vực, không bắt buộc dùng tên class/package Java. Ví dụ `cart`, không cần `CartService`.

## 2. Chọn type

| Type | Dùng khi | Ví dụ |
|---|---|---|
| `feat` | Thêm chức năng hoặc hành vi mới | `feat(auth): add customer registration` |
| `fix` | Sửa lỗi hành vi hiện có | `fix(checkout): reject inactive product variants` |
| `refactor` | Đổi cấu trúc code, giữ nguyên hành vi | `refactor(controller): simplify error handling` |
| `docs` | Chỉ thay đổi tài liệu | `docs(setup): add docker and tomcat instructions` |
| `test` | Thêm hoặc sửa kiểm thử | `test(order): cover duplicate cancellation` |
| `build` | Dependency hoặc cấu hình build | `build(maven): add lombok dependency` |
| `ci` | Workflow kiểm tra tự động | `ci(github): run maven verification on pull requests` |
| `chore` | Công việc bảo trì, khởi tạo hoặc cấu hình công cụ | `chore(git): ignore local tomcat files` |
| `style` | Chỉ sửa định dạng code, không đổi hành vi | `style(java): format controller imports` |

`style` không có nghĩa là mọi thay đổi CSS. Thêm giao diện mới dùng `feat(ui)`, sửa lỗi bố cục dùng `fix(ui)`;
chỉ format CSS mới dùng `style(css)`.

Nếu thêm chức năng kèm test và tài liệu cho chính chức năng đó, có thể gộp vào commit `feat`.
Không cần tách từng file thành commit riêng chỉ vì chúng thuộc các package khác nhau.

## 3. Chọn scope trong project

| Nhóm | Scope gợi ý |
|---|---|
| Tài khoản, người dùng, địa chỉ | `auth`, `account`, `address`, `employee` |
| Sản phẩm, danh mục và giao diện | `product`, `category`, `catalog`, `ui` |
| Luồng mua hàng | `cart`, `checkout`, `order`, `payment` |
| Kho và cấu hình bán hàng | `inventory`, `purchase`, `supplier`, `coupon`, `shipping` |
| Nền tảng | `entity`, `controller`, `validation`, `security`, `db`, `tomcat`, `docker`, `maven` |
| Công cụ và tài liệu | `git`, `github`, `setup`, `workflow`, `project` |

Chọn scope cụ thể nhất mô tả thay đổi chính; không liệt kê tất cả package trong một tiêu đề.
Nếu có nhiều thay đổi không liên quan, tách commit thay vì dùng scope chung để gộp mọi thứ.

## 4. Ví dụ đúng và chưa rõ

| Tránh dùng | Nên dùng |
|---|---|
| `update` | `docs(setup): clarify tomcat deployment directory` |
| `fix bug` | `fix(auth): reject locked accounts` |
| `xong phan gio hang` | `feat(cart): add guest cart support` |
| `update pom.xml` | `build(maven): configure lombok annotation processing` |
| `push code lan 2` | `feat(address): add default address selection` |
| `style(ui): fix broken mobile layout` | `fix(ui): correct mobile layout` |

Với khung dự án hiện tại, nếu chuẩn bị commit lần đầu cho toàn bộ phần nền tảng, có thể dùng:

```text
chore(project): initialize servlet jsp project structure
```

Nếu chỉ thêm tài liệu này:

```text
docs(workflow): document commit message conventions
```

Chỉ dùng các ví dụ mô tả đúng phần code thực sự có trong commit.

## 5. Gắn mã công việc và kiểm tra trước commit

Mã như `T04`, `T06`, `A02` nằm trong tài liệu phân công. Có thể ghi ở phần nội dung để tiêu đề gọn:

```text
feat(checkout): add cash on delivery checkout

Create the order and payment in one transaction.
Roll back stock changes when checkout fails.

Task: T06
```

Trước khi commit, xem những gì sắp đưa lên Git:

```sh
git status --short
git diff --cached
```

Kiểm tra commit chỉ gồm file thuộc công việc đang làm; không lẫn sách Murach, output build hoặc cấu hình IDE cá nhân.
Với thay đổi Java/cấu hình build, chạy `mvn clean verify` hoặc bước kiểm tra phù hợp trước khi commit.
Thay đổi chỉ có tài liệu không cần build lại ứng dụng.

Commit message mô tả thay đổi, không thay thế phần kết quả kiểm thử trong pull request.
Tài liệu này quy định cách viết; hiện project chưa có hook tự động chặn commit sai định dạng.

## 6. Quy định nhánh cá nhân

Mỗi thành viên tạo **một nhánh mang tên mình**, dùng nhánh đó cho các công việc được giao:

| Thành viên | Tên nhánh |
|---|---|
| Thịnh | `thinh` |
| Trung | `trung` |
| Thi | `thi` |
| Vinh | `vinh` |

Tên nhánh viết thường, không dấu, không khoảng trắng. Không dùng nhánh `feature/...` hoặc `fix/...` theo từng việc nữa.
Mọi ví dụ dưới đây dùng `thinh`; các thành viên khác thay bằng tên nhánh của mình.

- Chỉ commit và push code của mình lên nhánh cá nhân; không push vào nhánh của người khác hoặc trực tiếp lên `main`.
- `main` chứa code chung đã được review và tích hợp qua pull request.
- Mỗi việc có thể có nhiều commit, nhưng chỉ mở một PR từ nhánh cá nhân lên `main` tại một thời điểm; chờ PR được merge trước khi đẩy công việc không liên quan tiếp theo.
- Sau khi merge PR, **giữ nhánh cá nhân**, không bấm Delete branch. Tiếp tục dùng nhánh này cho việc sau.
- `git commit` lưu thay đổi trên máy; `git push` đưa các commit lên GitHub. Commit message vẫn mô tả công việc, không dùng tên người làm scope.

## 7. Thiết lập lần đầu và tạo nhánh

### 7.1. Clone và cấu hình người commit

Nếu đã mở đúng bản clone hiện tại thì bỏ qua lệnh clone.

```sh
git clone https://github.com/LyDongThinh2006/ltweb-lunea-cosmetics-ecommerce.git
cd ltweb-lunea-cosmetics-ecommerce
```

Đặt thông tin tác giả cho repository này, thay các giá trị ví dụ bằng thông tin của bạn:

```sh
git config user.name "Tên hiển thị của bạn"
git config user.email "email-github-cua-ban@example.com"
```

Email nên là email đã liên kết với GitHub hoặc email noreply do GitHub cung cấp.
Repository private yêu cầu tài khoản của bạn đã được cấp quyền truy cập.

### 7.2. Chưa có nhánh cá nhân trên máy hoặc GitHub

Thực hiện khi `git status` không có thay đổi chưa lưu và `origin/main` đã có commit nền tảng:

```sh
git fetch origin
git switch main
git pull --ff-only origin main
git switch -c thinh
git push -u origin thinh
```

- `switch -c thinh`: tạo nhánh và chuyển sang nhánh đó; chỉ làm một lần.
- `push -u`: đưa nhánh lên GitHub và thiết lập upstream. Các lần sau chỉ cần `git push`.
- `main` phải được trưởng nhóm chuẩn bị trước; nếu repository còn rỗng, chờ commit nền tảng rồi tạo nhánh cá nhân.

### 7.3. Nhánh đã có trên GitHub nhưng chưa có trên máy

```sh
git fetch origin
git switch --track origin/thinh
```

Nếu nhánh đã có trên máy, chỉ dùng:

```sh
git switch thinh
```

Kiểm tra trước khi làm việc:

```sh
git branch --show-current
git status
```

Kết quả tên nhánh phải đúng tên của bạn.

## 8. Quy trình làm việc hằng ngày: đồng bộ → add → commit → push

### Bước 1 — đồng bộ trước khi sửa code

Đảm bảo các thay đổi cũ đã commit hoặc cất bằng stash trước khi switch/merge.
Sau lần thiết lập upstream ban đầu, dùng:

```sh
git switch thinh
git fetch origin
git merge origin/thinh
git merge origin/main
```

`origin/thinh` chứa code cá nhân đã push, có thể từ máy khác. `origin/main` chứa code chung mới nhất.
Lệnh merge có thể báo `Already up to date`, fast-forward hoặc tạo merge commit; đây là hành vi bình thường.
Nếu có conflict, xử lý theo mục 10 rồi mới tiếp tục.

### Bước 2 — viết code và kiểm tra

Thực hiện phần việc của mình, kiểm tra thay đổi và chạy kiểm thử phù hợp:

```sh
git status --short
git diff
```

Với thay đổi Java/build, chạy `mvn clean verify` hoặc Maven Lifecycle → verify trong IntelliJ.

### Bước 3 — add đúng file cần commit

Ví dụ nếu chỉ sửa hướng dẫn Git này:

```sh
git add docs/QUY_TAC_COMMIT.md
git diff --cached
```

Thay đường dẫn bằng các file thực tế của công việc đang làm; có thể truyền nhiều đường dẫn cho `git add`.
`git add` chọn phiên bản file hiện tại đưa vào staging. Nếu sửa file tiếp sau khi add, cần add lại để commit phần sửa mới.

Có thể dùng `git add .` **chỉ khi đã kiểm tra toàn bộ file thay đổi đều thuộc commit này**.
`.gitignore` không ngăn file đã được Git theo dõi từ trước, nên vẫn phải xem `git diff --cached`.

### Bước 4 — commit trên nhánh cá nhân

```sh
git branch --show-current
git commit -m "docs(workflow): clarify personal branch workflow"
```

Thay message bằng mô tả đúng công việc. Không tiếp tục commit nếu tên nhánh đang là `main` hoặc tên người khác.

### Bước 5 — push lên GitHub

```sh
git push
```

Nếu chưa có upstream:

```sh
git push -u origin thinh
```

Sau khi push, mở GitHub và chọn nhánh `thinh` để kiểm tra commit mới. Code chưa tự xuất hiện trên `main`.

## 9. Đưa code vào main qua pull request

1. Trên GitHub, mở **Pull requests → New pull request**.
2. Chọn **base: `main`**, **compare: nhánh tên mình** (ví dụ `thinh`).
3. Xem danh sách commit và Files changed; bảo đảm không lẫn công việc chưa sẵn sàng.
4. Đặt tiêu đề mô tả công việc, ghi mã việc và kết quả kiểm thử theo PR template.
5. Nhờ người review theo phân công; sửa góp ý bằng cách commit/push tiếp vào **cùng nhánh**, PR tự cập nhật.
6. Người có quyền merge chọn **Create a merge commit** để giữ lịch sử nhánh cá nhân lâu dài; không dùng squash/rebase cho quy trình này.
7. Giữ nhánh cá nhân sau khi merge. Trước việc tiếp theo, đồng bộ lại:

```sh
git switch thinh
git fetch origin
git merge origin/main
git push
```

Nhóm cần để tùy chọn merge commit khả dụng trên GitHub. Các quy tắc này là quy trình làm việc;
chúng chưa tự ngăn việc push lên `main`. Trưởng nhóm có thể cấu hình branch protection/ruleset yêu cầu PR và review cho `main` nếu repository hỗ trợ.

## 10. Xử lý khi gặp vấn đề

### 10.1. Có thay đổi chưa commit khi cần đổi nhánh/merge

Nếu thay đổi đã hoàn chỉnh, commit trên nhánh cá nhân trước.
Nếu đang làm dở, cất cả file mới chưa được theo dõi bằng stash:

```sh
git stash push -u -m "wip before branch sync"
```

Sau khi chuyển đúng nhánh và đồng bộ xong, lấy lại:

```sh
git stash pop
```

Stash không phải bản sao trên GitHub. Kiểm tra file sau khi pop; nếu pop bị conflict, Git giữ stash lại,
xử lý conflict trước và không chạy pop nhiều lần cho cùng thay đổi.

### 10.2. Push bị từ chối: non-fast-forward / fetch first

Nhánh trên GitHub có commit mà máy bạn chưa có. Trên nhánh cá nhân, với working tree sạch:

```sh
git fetch origin
git merge origin/thinh
git push
```

Nếu merge gặp conflict, xử lý theo mục 10.3. Không dùng `git push --force` để vượt lỗi này.
Nếu xuất hiện thay đổi bất ngờ từ người khác trên nhánh của bạn, trao đổi với người đó trước khi merge.

### 10.3. Merge conflict

Git không thể tự chọn giữa hai thay đổi trên cùng vùng code:

1. Chạy `git status` để xem file conflict.
2. Mở từng file trong IntelliJ, dùng công cụ Merge/Resolve Conflicts hoặc sửa trực tiếp.
3. Giữ nội dung đúng theo nghiệp vụ; không bấm Accept Yours/Theirs hàng loạt nếu chưa đọc.
4. Xóa các dấu conflict `<<<<<<<`, `=======`, `>>>>>>>`; kiểm tra cả trường hợp file bị xóa/đổi tên.
5. Add từng file đã giải quyết và hoàn tất merge:

```sh
git add duong-dan-file-da-sua
git status
git commit
git push
```

`duong-dan-file-da-sua` là chỗ giữ tên, phải thay bằng đường dẫn file thật. Có thể giữ message merge do Git đề xuất.
Chỉ commit sau khi giải quyết **tất cả** conflict; build/test lại nếu thay đổi code.
Nếu muốn hủy lần merge đang dang dở thay vì giải quyết, dùng `git merge --abort`.
Lệnh abort này áp dụng cho merge, không dùng để hủy thao tác stash pop.

### 10.4. Các lỗi khác

| Hiện tượng | Cách xử lý |
|---|---|
| `a branch named 'thinh' already exists` | Nhánh đã có trên máy: dùng `git switch thinh`, không tạo lại. |
| `invalid reference` / không tìm thấy nhánh cá nhân | Chạy `git fetch origin`, xem `git branch -a`; dùng mục 7.2 hoặc 7.3 theo trạng thái thực tế. |
| `no upstream branch` | Dùng `git push -u origin thinh` với đúng tên nhánh của mình. |
| `Author identity unknown` | Đặt `user.name` và `user.email` theo mục 7.1, rồi commit lại. |
| `nothing to commit` | Kiểm tra `git status`: có thể chưa sửa file, chưa add, hoặc file bị ignore. Dùng `git check-ignore -v duong-dan-file` nếu cần. |
| Add nhầm file, chưa commit | Dùng `git restore --staged duong-dan-file` khi repository đã có commit; thay đổi vẫn còn trên máy. |
| `src refspec ... does not match any` | Kiểm tra tên nhánh bằng `git branch --show-current` và đã có commit chưa. Không gõ tên nhánh ví dụ khác với nhánh thực tế. |
| `Repository not found` / HTTP 403 / authentication failed | Kiểm tra `git remote -v`, tài khoản đã được mời vào repo private và cách đăng nhập GitHub trong IDE/credential manager. Nếu Git yêu cầu xác thực HTTPS, dùng luồng đăng nhập/token phù hợp, không dùng mật khẩu tài khoản GitHub. |
| Push bị branch protection từ chối | Kiểm tra đang push đúng nhánh cá nhân; tạo PR để đưa code vào `main`. |
| Đang sửa code trên `main` nhưng chưa commit | Chuyển sang nhánh cá nhân bằng `git switch thinh`; nếu Git ngăn vì có thay đổi, stash trước rồi switch và pop. Kiểm tra lại nhánh trước khi commit. |
| Đã commit nhầm lên `main` hoặc nhánh người khác | Ghi lại hash bằng `git log --oneline -5`, báo trưởng nhóm để chuyển commit đúng chỗ. Không tự xóa lịch sử hoặc force push. |

Khi cần nhờ hỗ trợ, gửi tên nhánh hiện tại, kết quả `git status` và nguyên văn lỗi.
Không dùng `git reset --hard`, `git clean -fd` hoặc force push như cách chữa lỗi mặc định vì có thể mất code.
