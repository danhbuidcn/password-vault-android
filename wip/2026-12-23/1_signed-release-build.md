# Build lại APK ký bằng khoá release (0.6.2)

Phụ thuộc cứng: 0_import-export-plain-templates.md

## Input
Owner (2026-12-23): "xong thì dùng key env để build lại" · "tự lấy key và làm tiếp".

## Context
- Khoá ký: `/home/thuongbv/Documents/Projects/laboratory/password-vault-android/keystore.properties` (đã chép, git-ignore, KHÔNG commit, KHÔNG in nội dung ra log). Chứa `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`. Đã kiểm: SHA-256 chứng chỉ = `d30a8295…4aa1`, khớp `EXPECTED_CERT_SHA256` trong `scripts/release.sh`.
- `app/build.gradle.kts` đọc env `PWVAULT_KEYSTORE_FILE` / `PWVAULT_KEYSTORE_PASSWORD` / `PWVAULT_KEY_ALIAS` (dòng 33–50). Cách giải mã khoá ra file tạm: xem `scripts/release.sh` dòng 36–60.
- Bản hiện tại: `versionCode = 11`, `versionName = "0.6.1"` → bump lên 12 / "0.6.2" để cài đè được.
- KHÔNG chạy `scripts/release.sh` và KHÔNG tạo tag / GitHub Release (việc công khai, chờ owner). Chỉ build APK ra `dist/`.
- Cỡ: S.

## Mục: Build bản ký
Vai: devops
- [ ] Bump `versionCode` 12, `versionName` "0.6.2" trong `app/build.gradle.kts`
- [ ] Giải mã khoá ra file tạm (ngoài repo), set env `PWVAULT_*`, chạy `./gradlew assembleRelease`; xoá file tạm
- [ ] Kiểm `apksigner verify --print-certs` ra SHA-256 `d30a8295…`; chép APK ra `/home/thuongbv/Documents/Projects/laboratory/password-vault-android/dist/pwvault-0.6.2-12.apk`
- [ ] Ghi đường dẫn APK + SHA-256 vào Kết quả

### MR
