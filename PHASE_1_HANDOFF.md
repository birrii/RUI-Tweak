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

## Thiết bị: baseline đã xác minh (primary target)

- Đã có baseline vệ sinh cho thiết bị thử nghiệm chính: **realme 14x 5G / RMX3943 / RE6092 / RMX3943EEA**, Android 16 (API 36), Oplus ROM `V16.0.0`, firmware `RMX3943_16.0.5.1310(EX01)`, security patch `2026-11-01`. Xem [docs/DEVICE_BASELINE.md](docs/DEVICE_BASELINE.md).
- Quan sát ADB đã xác minh: kernel `5.15.197-android13-8-o-g8297879b45c5` (SMP PREEMPT), SELinux Enforcing, `MT6835`/`MT6835T` (không suy ra tên thương mại Dimensity chỉ từ định danh này), `720x1604@320dpi`, mode vật lý `50/60/90/120.00001 Hz`, `ARR=false`, `VRR=false`, default display config peak `90 Hz`. Settings quan sát: `peak_refresh_rate=120.00001`, `min_refresh_rate=null`, `user_refresh_rate=null`, `window_animation_scale=1.0`, `transition_animation_scale=1.0`, `animator_duration_scale=null` (`null` = giá trị vắng mặt, không phải `0`; không coi là mặc định gốc).
- Thiết bị này là **mục tiêu thử nghiệm chính**, không phải thiết bị được hỗ trợ duy nhất. KernelSU-based được người dùng báo cáo nhưng chưa xác minh ở mức ứng dụng (manager/`su`/UID/revocation). Vẫn phải xác nhận tác dụng thực tế và rollback trên đúng model/build; ưu tiên Auto/High của ROM, không ghi refresh rate theo giả định, không vượt Battery Saver/nhiệt, giữ SELinux Enforcing.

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

- [ARCHITECTURE.md](docs/ARCHITECTURE.md) và [IMPLEMENTATION_ROADMAP.md](docs/IMPLEMENTATION_ROADMAP.md): ranh giới thành phần, quy trình ghi/rollback và tiêu chí qua từng mốc.
- [DEVICE_BASELINE.md](docs/DEVICE_BASELINE.md): baseline vệ sinh của thiết bị thử nghiệm chính (ưu tiên đọc trước Phase 2).
- [COMPATIBILITY.md](docs/COMPATIBILITY.md): bằng chứng thiết bị, ROM, KernelSU, refresh và các câu hỏi còn mở.
- [REPOSITORY_ANALYSIS.md](docs/REPOSITORY_ANALYSIS.md), [FEATURE_INVENTORY.md](docs/FEATURE_INVENTORY.md) và [CONFLICT_MATRIX.md](docs/CONFLICT_MATRIX.md): nguồn theo commit/đường dẫn/dòng, phân loại tính năng, và xung đột đã biết. Phân biệt dữ liệu từ Git, ZIP phát hành và bằng chứng lịch sử.
- [LICENSES.md](docs/LICENSES.md): giấy phép, nghĩa vụ phân phối và giới hạn sử dụng lại.
