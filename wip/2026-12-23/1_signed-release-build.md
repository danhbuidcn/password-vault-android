# Build + release APK 0.6.2 ký bằng khoá release

Phụ thuộc cứng: 0_import-export-plain-templates.md
Chạy: tại chỗ
Deploy: có

## Input
Owner (2026-12-23): "xong thì dùng key env để build lại" · "tự lấy key và làm tiếp" · "làm xong thì build và release luôn".

## Context
- Khoá ký: `/home/thuongbv/Documents/Projects/laboratory/password-vault-android/keystore.properties` (đã chép, git-ignore, KHÔNG commit, KHÔNG in nội dung ra log). Chứa `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`. Đã kiểm: SHA-256 chứng chỉ = `d30a8295…4aa1`, khớp `EXPECTED_CERT_SHA256` trong `scripts/release.sh`.
- `app/build.gradle.kts` đọc env `PWVAULT_KEYSTORE_FILE` / `PWVAULT_KEYSTORE_PASSWORD` / `PWVAULT_KEY_ALIAS` (dòng 33–50). Cách giải mã khoá ra file tạm: xem `scripts/release.sh` dòng 36–60.
- Bản hiện tại: `versionCode = 11`, `versionName = "0.6.1"` → bump lên 12 / "0.6.2" để cài đè được.
- Owner cho release: chạy `scripts/release.sh` ở thư mục chính, nhánh `main` (script tự `git pull`, kiểm SHA-256, `assembleRelease`, chép ra `dist/`, tạo + push tag `v0.6.2`, tạo GitHub Release kèm APK). Script đòi cây sạch: commit mọi thay đổi (kể cả ô tick wip) và `git push origin main` TRƯỚC khi chạy.
- Trước khi chạy: kiểm việc 0 (Import/Export) đã có trên `main` (`git log`).
- Cỡ: S.

## Mục: Release 0.6.2
Vai: devops
- [x] Kiểm việc 0 đã vào `main`; bump `versionCode` 12, `versionName` "0.6.2" trong `app/build.gradle.kts`; commit + `git push origin main`
- [x] Commit ô tick wip, cây sạch; chạy `scripts/release.sh`
- [x] Kiểm `gh release view v0.6.2 -R danhbuidcn/password-vault-android` có APK; `apksigner verify --print-certs` ra SHA-256 `d30a8295…`
- [x] Ghi link release + đường dẫn APK `dist/` + SHA-256 vào Kết quả; commit + push

### Kết quả

- Việc 0 đã trên `main` (PR #1). Bump 11→12 / 0.6.1→0.6.2, push, chạy `scripts/release.sh` (gradle 2 workers) → build OK.
- Release: https://github.com/danhbuidcn/password-vault-android/releases/tag/v0.6.2 (có APK `pwvault-android-0.6.2-20261223.apk`)
- APK local: `dist/pwvault-android-0.6.2-20261223.apk` (git-ignore)
- SHA-256 chứng chỉ (apksigner): `d30a8295557d838ca47d013b1d1ebf905d23638363a6a525aa63b5f374fd4aa1` — khớp khoá release.
- Lưu ý: apksigner cần JAVA_HOME (`~/development/jdk-17`), không có `java` trong PATH.
- Quyết định tự chọn: giới hạn gradle bằng GRADLE_OPTS (workers 2, -Xmx2g).
- Kinh nghiệm: không có gì mới.
- Đã dọn: dừng gradle daemon; không còn server/emulator.
