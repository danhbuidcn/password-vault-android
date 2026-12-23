# Sửa Import / Export: file thường (không mã hoá) + tải file mẫu CSV, Excel

## Input
Owner (2026-12-23): "fix phần import (có cho phép tải csv excel mẫu để import), export. import và export không mã hóa. xử lý đơn giản nhất, xong thì dùng key env để build lại."

## Context
- App Android (Kotlin, Compose, Hilt). Code liên quan:
  - Import: `app/src/main/java/com/pwvault/app/importer/` (`CsvImportParser.kt`, `XlsxImportParser.kt`, `ImportedRow.kt`, `ImportDuplicateDetector.kt`), `ui/vault/ImportScreen.kt`, `ui/vault/ImportViewModel.kt`, `di/ImportModule.kt`.
  - Export: `export/CsvExporter.kt`, `ui/export/ExportScreen.kt`, `ui/export/ExportViewModel.kt`, `di/ExportModule.kt`, `security/ExportReminderWorker.kt`.
  - Plan cũ: `docs/plans/feature-11-import-plan.md`, `feature-12-export-plan.md`, `feature-19-simplify-unlock-csv-plan.md`. Spec: `docs/functional-spec.md`, `docs/flow.md`.
- Owner muốn:
  - Import nhận file CSV và Excel (.xlsx) thường, KHÔNG mã hoá, KHÔNG hỏi mật khẩu file.
  - Màn Import có nút "Tải file mẫu CSV" và "Tải file mẫu Excel": lưu file mẫu (đúng cột mà parser đọc, 1–2 dòng ví dụ giả) qua SAF (hộp chọn nơi lưu của Android, `CreateDocument`). Import file mẫu đó phải chạy được ngay.
  - Export ra file CSV thường, KHÔNG mã hoá. Giữ bước xác thực sinh trắc/PIN trước khi export nếu đang có (bảo vệ người mở máy), chỉ bỏ phần mã hoá file.
  - "Fix" = đang lỗi: DEV tự chạy thử, tìm lỗi thật (ghi lỗi gì vào Kết quả), sửa.
- Đơn giản nhất: sửa ít file nhất, không thêm thư viện mới nếu thư viện xlsx đã có. Không refactor ngoài phạm vi.
- Build ký app: KHÔNG chạy `scripts/release.sh` (nó tạo tag + GitHub Release). Máy này chưa có `keystore.properties` (khoá release SHA-256 `d30a8295…`); bước build bản thật để sau khi owner đưa khoá. Đợt này chỉ build debug để test.
- Cỡ: M.

Lịch: dev → tech-lead → qa

## Mục: Sửa Import / Export
Vai: dev
- [ ] Đọc code + chạy test hiện có; ghi lỗi tìm thấy của Import và Export
- [ ] Import: CSV + xlsx thường, bỏ mã hoá / mật khẩu file; sửa lỗi tìm thấy; thêm test parser cho file mẫu
- [ ] Import: nút tải file mẫu CSV + Excel (vi/en nếu app có 2 ngôn ngữ)
- [ ] Export: CSV thường, bỏ mã hoá; cột khớp với cột Import (export xong import lại được); cập nhật `docs/functional-spec.md`
- [ ] `./gradlew testDebugUnitTest assembleDebug` xanh

### Kết quả

## Mục: Soát code
Vai: tech-lead
Phụ thuộc: Sửa Import / Export
- [ ] Soát diff: mật khẩu không ra log, file mẫu không chứa dữ liệu thật, không còn đường mã hoá thừa
- [ ] Sửa hoặc ghi lại việc cần sửa

### Kết quả

## Mục: Kiểm thử
Vai: qa
Phụ thuộc: Soát code
- [ ] Chạy test + build debug; chạy app trên máy ảo nếu có: tải file mẫu CSV/Excel → import → export → import lại, ghi số dòng
- [ ] Ghi kết quả + đường dẫn APK debug

### MR
