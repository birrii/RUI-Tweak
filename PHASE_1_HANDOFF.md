# RUI-Tweak — bàn giao Phase 1 cho agent tiếp theo

**Trạng thái:** Phase 1 (nghiên cứu và thiết kế) đã hoàn tất. Chưa có mã ứng dụng, chưa kiểm tra điện thoại thật, chưa chạy script upstream/root và chưa áp dụng tweak. **Chỉ bắt đầu triển khai khi người dùng phê duyệt rõ ràng.** Việc nhận tài liệu này không phải là phê duyệt.

## Mục tiêu

Xây dựng trình quản lý tweak Android native bằng **Kotlin, Jetpack Compose và Material 3** cho thiết bị dùng KernelSU. Chỉ tích hợp hành vi đã xác minh; không ghép nguyên script, profile hay module. Mỗi tweak có công tắc riêng, điều kiện tương thích riêng và khả năng khôi phục trạng thái trước khi thay đổi.

## Workspace và nguồn đã kiểm tra

Workspace: `C:\Users\birrisme\RUI-Tweak`. Ba clone bên dưới khớp với remote `main` tại thời điểm kiểm tra (2026-12-20). Giữ nguyên các clone; không pull, sửa hay chạy script để chuẩn bị triển khai.

| Clone | Commit đã audit | Điểm cần nhớ |
|---|---|---|
| `references/TrueColorOS/` | `16dc1f3acfc8b204faea5d1038b0762318799f07` | APK có mã Kotlin; tier animation dùng `su`. AOD Off ghi sáu giá trị `0` chứ không khôi phục baseline. Glass blur và Live CC dùng chung `debug.systemui.gaussblur_level`; thứ tự tắt có thể làm mất bản sao giá trị gốc. |
| `references/Blurnie/` | `9fc35d20fad44e6dda463822926fd8f62927f575` | Module root ghi `persist.sys.oplus.anim_level=1` rồi khai báo lại `=2` (trùng khóa với TrueColorOS, chưa xác minh giá trị thực tế khi boot). Script mount che cả hai thư mục cấu hình OEM; Git có một XML lỗi cú pháp và hai Global settings không được rollback. ZIP v2.1 đã kiểm tra tĩnh có tên helper đúng; điều đó không chứng minh ZIP cài được hoặc an toàn. |
| `references/Stellar-Tweaks/` | `9a3aaf52af92e3e4378cd0b9f94ceafe8db90f23` | HEAD chỉ có README, license và ảnh. Đã đọc tĩnh wrapper/WebUI của ZIP V23 đã đối chiếu SHA-256; không có mã Rust của daemon. Installer xóa config Stellar, uninstaller thử reset Global/Secure trên diện rộng. Mã lịch sử không chứng minh daemon hiện tại làm gì. Không nhúng daemon hay cleanup. |

**Lưu ý Windows:** Blurnie theo dõi cả `.Github/workflows/update-json.yml` và `.github/workflows/update-json.yml`. Hai blob nguyên gốc vẫn nằm trong Git; NTFS chỉ hiện được một bản, nên `git status` báo đường dẫn `.Github` modified ngay sau clone. Đọc blob theo đúng chữ hoa/thường bằng `git show HEAD:<path>`; không sửa hay reset clone vì dòng báo này.

## Thiết bị: đã biết và chưa biết

- [Thông số Realme 14x 5G](https://www.realme.com/in/realme-14x-5g/specs) công bố **Dimensity 6300**, không phải 6360 như mô tả ban đầu, và màn hình **tối đa 120 Hz**. Chưa xác minh mã RMX, khu vực, build fingerprint, bản Realme UI 7.0 đang cài, kernel/KMI, trạng thái KernelSU hay các mode mà máy người dùng thực sự cung cấp.
- Không suy diễn hỗ trợ tính năng ColorOS từ tên Realme UI, số phiên bản Android, quyền root hay việc đọc lại đúng một khóa đã ghi. Cần xác nhận tác dụng thực tế và khả năng khôi phục trên đúng model/build.
- Ưu tiên chế độ Auto/High có sẵn của ROM. Chỉ nghiên cứu điều khiển tần số quét sau khi đo mode thực, FPS/frame pacing, nhiệt và điện năng; 120 Hz không đồng nghĩa 120 FPS. Không ghi `min_refresh_rate`/`peak_refresh_rate` theo giả định, không ép xung màn hình hay vượt chính sách Battery Saver/nhiệt.

## Quyết định kiến trúc đã chốt trong đề xuất

- Bắt đầu với **một module Android**. Compose/ViewModel không gọi shell trực tiếp. Root Manager xin quyền từ hành động của người dùng và xác minh UID; phần chẩn đoán dùng được khi không có root. Device Information Provider ưu tiên API công khai; Logging/Diagnostics loại bỏ dữ liệu nhạy cảm.
- Một **Unified Shell Executor** nhận thao tác được định kiểu, theo danh sách cho phép; không chạy chuỗi shell tùy ý. Registry khai báo tài nguyên, phạm vi user/device, khả năng tương thích và điều kiện rollback. Visual / Display / Performance Engine dùng chung pipeline, không có tiến trình ghi riêng. Performance giai đoạn đầu chỉ quan sát.
- Trước khi ghi: xem trước thay đổi, phát hiện xung đột, đọc và lưu bền vững giá trị gốc. Phân biệt `không tồn tại`, `rỗng` và `không đọc được`. Cùng tài nguyên/cùng giá trị thì gộp yêu cầu; khác giá trị thì chặn. Chỉ trả baseline khi công tắc cuối cùng nhả quyền quản lý; không ghi đè thay đổi bên ngoài một cách âm thầm.
- Kiểm tra trạng thái sau mỗi bước, tách **giá trị đã lưu** khỏi **hiệu ứng thực tế**. Lỗi giữa chừng phải giữ nhật ký để khôi phục; không bỏ bản sao nếu rollback thất bại. Không tự ghi lại lúc boot, tự restart SystemUI, flash ZIP hay chạy daemon. Gỡ APK không đồng nghĩa hoàn tác.
- Không chép script/XML GPL v2 của Blurnie hoặc binary Stellar vào APK. TrueColorOS dùng Apache-2.0; nếu tái sử dụng mã, giữ license/NOTICE và ghi nhận nguồn. Ưu tiên triển khai độc lập.

## Việc tiếp theo sau khi có phê duyệt

1. **Milestone đầu tiên:** dựng UI với dữ liệu giả → kết nối KernelSU theo yêu cầu rõ ràng → bổ sung chẩn đoán chỉ đọc. Dừng để đối chiếu bằng chứng từ thiết bị; chưa thêm tính năng ghi.
2. Sau khi xác minh thiết bị, xây registry/executor, phát hiện xung đột, journal và rollback với backend giả trước. Thử root bị từ chối/thu hồi, mất tiến trình, timeout không rõ kết quả, ghi một phần và thay đổi từ bên ngoài.
3. Chỉ thử **một** thay đổi runtime có tác dụng quan sát được và hoàn tác chính xác, với quyền thử nghiệm riêng trên thiết bị phù hợp. Nếu chưa có khóa nào đạt điều kiện, giữ ứng dụng chỉ đọc.

## Tài liệu nguồn để mở trong workspace

- [ARCHITECTURE.md](ARCHITECTURE.md) và [IMPLEMENTATION_ROADMAP.md](IMPLEMENTATION_ROADMAP.md): ranh giới thành phần, quy trình ghi/rollback và tiêu chí qua từng mốc.
- [COMPATIBILITY.md](COMPATIBILITY.md): bằng chứng thiết bị, ROM, KernelSU, refresh và các câu hỏi còn mở.
- [REPOSITORY_ANALYSIS.md](REPOSITORY_ANALYSIS.md), [FEATURE_INVENTORY.md](FEATURE_INVENTORY.md) và [CONFLICT_MATRIX.md](CONFLICT_MATRIX.md): nguồn theo commit/đường dẫn/dòng, phân loại tính năng, và xung đột đã biết. Phân biệt dữ liệu từ Git, ZIP phát hành và bằng chứng lịch sử.
- [LICENSES.md](LICENSES.md): giấy phép, nghĩa vụ phân phối và giới hạn sử dụng lại.
