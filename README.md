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

## Chạy và nộp bài

Mở project bằng Android Studio, chờ Gradle Sync, chọn thiết bị rồi Run. Hoặc chạy từ PowerShell trong thư mục project:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug --console=plain
```

Nộp repo **Public `A2_221A010953`** qua Google Classroom, kèm báo cáo Word/PDF và link video tối đa 2 phút có giọng thuyết minh. Loại bỏ file `.zip` khỏi quy cách nộp. Không commit `build/`, `.gradle/`, `.idea/` và `local.properties`.

Nguồn báo cáo và kịch bản demo: [docs/BAO_CAO_A2.md](docs/BAO_CAO_A2.md). Báo cáo còn chờ kết quả chạy thật và ảnh trước khi xuất bản nộp.

Android Studio build, cài và mở bản đã sửa trên Medium Phone API 37.1. Đồng hồ bắt đầu đếm ở bố cục ngang, ghi được một vòng rồi tiếp tục đếm khi xoay dọc. Sau khi tạm dừng và xoay lại ngang, đồng hồ giữ giá trị 00:12.3 và giữ vòng đã ghi. Đặt lại đưa đồng hồ về 00:00.0 và xóa vòng. Ảnh ngang được chụp bằng nút chụp màn hình của máy ảo, không có con trỏ Windows.

## Điểm cần đối chiếu với đề

Kịch bản 5 trong tài liệu ghi Back làm thoát hẳn và mở lại về 0. Trên Android 12+, Back ở launcher Activity gốc có thể chỉ đưa task xuống nền, nên không được điền kết quả 0 nếu thực tế đồng hồ chạy tiếp. Ghi đúng phiên bản Android và log đã thấy; dùng thêm nút Thoát để kiểm tra riêng trường hợp `finish()`. Xem [tài liệu Android về root launcher Activity](https://developer.android.com/about/versions/12/behavior-changes-all#back-press).
