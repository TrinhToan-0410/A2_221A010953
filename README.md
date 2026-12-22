# Lab A2 Đồng hồ bấm giờ

Trịnh Thanh Toàn · MSSV **221A010953** · Lớp **INT421104**

Ứng dụng Java + XML dùng `Handler` để cập nhật đồng hồ mỗi 100ms. Thời gian được tính từ `SystemClock.elapsedRealtime()`, thay vì cộng 100ms vào bộ đếm. Khi ra nền chỉ dừng cập nhật giao diện, vẫn tính được khoảng thời gian đã trôi qua.

## Chức năng

- Bắt đầu, tạm dừng, đặt lại; nhãn nút và dòng trạng thái cập nhật tương ứng.
- Lưu `running`, `accumulated`, `startTime`, `recreateCount` vào Bundle; khôi phục khi Activity được tạo lại.
- Ghi log vòng đời với TAG `A2_221A010953`.
- Gỡ callback trong `onPause` và `onDestroy`; gỡ callback cũ trước khi post.
- **NC1:** nút Vòng lưu mốc thời gian; lưu danh sách trong Bundle để giữ khi xoay. Đặt lại xóa cả các vòng.
- **NC4:** layout ngang riêng có nút ở cột bên phải; giữ cùng ID với layout dọc.
- Nút Thoát gọi `finish()` để kiểm chứng phiên mới trở về 0. Không thay hành vi Back mặc định của hệ thống.

## Chạy ứng dụng

Mở project bằng Android Studio, chờ Gradle Sync, chọn thiết bị rồi Run. Hoặc chạy từ PowerShell trong thư mục project:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug --console=plain
```

Không commit `build/`, `.gradle/`, `.idea/` và `local.properties`.

Nguồn báo cáo và kịch bản demo: [docs/BAO_CAO_A2.md](docs/BAO_CAO_A2.md).
