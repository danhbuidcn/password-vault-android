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
- [x] Đọc code + chạy test hiện có; ghi lỗi tìm thấy của Import và Export
- [x] Import: CSV + xlsx thường, bỏ mã hoá / mật khẩu file; sửa lỗi tìm thấy; thêm test parser cho file mẫu
- [x] Import: nút tải file mẫu CSV + Excel (vi/en nếu app có 2 ngôn ngữ)
- [x] Export: CSV thường, bỏ mã hoá; cột khớp với cột Import (export xong import lại được); cập nhật `docs/functional-spec.md`
- [x] `./gradlew testDebugUnitTest assembleDebug` xanh

### Kết quả
- **Lỗi tìm thấy:** code Import/Export đã là file thường (CSV, xlsx; không mã hoá, không hỏi mật khẩu file). Không có test nào trong repo; chưa chạy trên máy ảo. Lỗi thật duy nhất: chưa có file mẫu để tải. Export và Import dùng chung tên cột (`CSV_COLUMN_*`), nên export xong import lại được (test `exportedCsvImportsBackWithSameHeader`).
- **Đã làm:**
  - Thêm [ImportTemplates.kt](app/src/main/java/com/pwvault/app/export/ImportTemplates.kt): CSV mẫu (dùng chính `CsvExporter`, nên cột khớp 100%) và xlsx mẫu (tự ghi zip, không thêm thư viện). 2 dòng ví dụ giả.
  - Settings → mục "Tải file mẫu CSV" / "Tải file mẫu Excel" (`CreateDocument`), `ImportViewModel.saveTemplate`, Toast báo kết quả. Chuỗi en + vi.
  - Test mới `ImportTemplatesTest` (3 test): CSV mẫu parse đúng, xlsx mẫu = CSV mẫu qua `XlsxImportParser`, export rỗng có header đúng.
  - Cập nhật `docs/functional-spec.md` mục 6.
- **Quyết định tự chọn:** đặt 2 nút ở Settings cạnh Import (vì Import mở thẳng hộp chọn file, màn Import chỉ hiện sau khi chọn file); xlsx tự ghi bằng ZipOutputStream thay vì thêm thư viện writer; không đổi Export (đã đúng yêu cầu).
- **Kiểm tra:** `./gradlew testDebugUnitTest assembleDebug` xanh (3/3 test mới). APK: `app/build/outputs/apk/debug/app-debug.apk`. Chưa chạy trên máy ảo (để QA). Không build bản ký (chưa có keystore).
- Kinh nghiệm: không có gì mới.

## Mục: Soát code
Vai: tech-lead
Phụ thuộc: Sửa Import / Export
- [x] Soát diff: mật khẩu không ra log, file mẫu không chứa dữ liệu thật, không còn đường mã hoá thừa
- [x] Sửa hoặc ghi lại việc cần sửa

### Kết quả
- Soát diff `71de8df`: không có lỗi cần sửa, không đổi code.
- Log: không có `Log.`/`println` trong `export/`, `importer/`. Không in mật khẩu.
- File mẫu: toàn dữ liệu giả (`user@example.com`, `change-me-123`, `example.com`).
- Mã hoá: grep `encrypt|cipher|AES|passphrase` trong export/import/UI chỉ ra 1 comment nói "unencrypted". Không còn đường mã hoá.
- Ghi chú nhỏ (không sửa): xlsx dùng `'A' + c` cho tên cột, đúng tới 26 cột; mẫu chỉ ~9 cột nên ổn. `saveTemplate` bắt lỗi bằng `runCatching` rồi Toast, đủ dùng.

## Mục: Kiểm thử
Vai: qa
Phụ thuộc: Soát code
- [x] Chạy test + build debug; chạy app trên máy ảo nếu có: tải file mẫu CSV/Excel → import → export → import lại, ghi số dòng
- [x] Ghi kết quả + đường dẫn APK debug

### Kết quả
- `./gradlew testDebugUnitTest assembleDebug`: BUILD SUCCESSFUL. Test: 3 chạy, 0 lỗi, 0 bỏ qua (`ImportTemplatesTest`).
- Máy ảo: không chạy được (máy không có `adb`/emulator). Thay bằng test tự động: CSV mẫu → parse đúng 2 dòng; xlsx mẫu → cùng 2 dòng; CSV export → import lại giữ nguyên cột. Chưa thử tay nút tải mẫu (SAF) trên máy thật: owner cần thử.
- APK debug: `app/build/outputs/apk/debug/app-debug.apk` (~31 MB). Không build bản ký (chưa có keystore).
- Đã dọn: không có tiến trình hay file tạm.
- Kinh nghiệm: không có gì mới.

### MR
Title: feat: add downloadable CSV and Excel import templates

Summary
- Import/Export đã dùng file thường (CSV, xlsx), không mã hoá. Lỗi thật: chưa có file mẫu.
- Thêm `ImportTemplates.kt`: tạo CSV mẫu (dùng `CsvExporter`, cột khớp) và xlsx mẫu (ZipOutputStream, không thêm thư viện), 2 dòng giả.
- Settings: nút "Tải file mẫu CSV" / "Tải file mẫu Excel" (SAF CreateDocument), chuỗi en + vi.
- Cập nhật `docs/functional-spec.md` mục 6.

Impact
- Chỉ thêm tính năng; Import/Export giữ nguyên hành vi.

Note
- Test: `testDebugUnitTest assembleDebug` xanh, 3/3 test mới. Chưa thử tay trên máy ảo/máy thật.
- Chưa build bản ký (cần keystore của owner).

