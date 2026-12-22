# Báo cáo Lab A2 Đồng hồ bấm giờ

Họ tên: **Trịnh Thanh Toàn**

MSSV: **221A010953**

Lớp: **INT421104**

## Môi trường và hồ sơ nộp

| Mục | Thông tin |
| --- | --- |
| Ngôn ngữ | Java + XML |
| Package | vn.edu.vhu.ltdd.a2stopwatch |
| App và TAG | A2_221A010953 |
| Minimum SDK | API 24 |
| Android Studio | Chờ ghi phiên bản thực tế |
| Thiết bị và Android/API | Chờ chạy trên thiết bị |
| Repo GitHub Public | Chờ tạo A2_221A010953 |
| Video | Chờ quay và đính kèm link |

## Nguyên lý đồng hồ

`running` biểu thị có đang đo thời gian. `accumulated` là số mili giây đã tích lũy trước lần chạy hiện tại. `startTime` là mốc `elapsedRealtime()` lúc tiếp tục chạy. Khi đang chạy, thời gian hiển thị bằng `accumulated + now - startTime`; khi tạm dừng, nó bằng `accumulated`.

`Handler(Looper.getMainLooper())` chỉ làm nhiệm vụ vẽ lại mỗi 100ms. `onPause` gỡ ticker nhưng không đổi `running`. Khi quay lại, `onResume` tính từ mốc thời gian nên vẫn cộng khoảng thời gian ở nền. `startTicking` luôn gỡ callback cũ trước khi post, tránh đăng lịch trùng; `onDestroy` dọn ticker trước khi gọi lớp cha.

Bundle lưu bốn trường đồng hồ và danh sách mốc Vòng. `onCreate` đọc lại Bundle trước khi vẽ giao diện. `recreateCount` tăng khi khôi phục một instance mới. Không dùng SharedPreferences/CSDL ở bài này, do mục tiêu là quan sát trạng thái instance.

## Bảng năm kịch bản

Cột kết quả thực tế phải được điền sau khi chạy; nội dung dự kiến không thay cho minh chứng.

| STT | Thao tác | Dự kiến và điểm cần quan sát | Kết quả thật, ảnh |
| --- | --- | --- | --- |
| 1 | Khi chạy, xoay màn hình | Đồng hồ tiếp tục; bộ đếm tái tạo tăng một; các vòng còn nguyên; layout chuyển hai cột | Chưa chạy |
| 2 | Khi chạy, Home khoảng 10 giây rồi mở từ Recents | Thời gian cộng khoảng 10 giây dù không vẽ UI ở nền | Chưa chạy |
| 3 | Tạm dừng rồi xoay | Con số và trạng thái tạm dừng được giữ; danh sách vòng giữ nguyên | Chưa chạy |
| 4 | Bật Không giữ hoạt động, chạy rồi Home và trở lại | Có log lưu Bundle, hủy Activity, khôi phục trong onCreate; thời gian đúng | Chưa chạy |
| 5 | Nhấn Back rồi mở lại | Android cũ có thể finish và về 0; Android 12+ ở root launcher có thể chỉ đưa nền nên vẫn chạy tiếp | Chưa chạy |

Sau kịch bản 4 phải trả tùy chọn Không giữ hoạt động về trạng thái trước thí nghiệm. Không dùng force-stop để thay cho thí nghiệm khôi phục Bundle. Thực hiện thêm nút Thoát → mở lại để xác minh kết thúc bằng `finish()` sẽ tạo phiên mới về 0.

## Câu hỏi phân tích

**Vì sao kết thúc Activity khác khôi phục khi Không giữ hoạt động?** Khi Activity bị hệ thống tái tạo với saved instance state, các trường đã lưu được đọc lại từ Bundle. Nếu người dùng chủ động kết thúc bằng `finish()`, lần mở mới không khôi phục phiên đó. Trên Android 12+, nhấn Back mặc định tại root launcher không đồng nghĩa finish; phải ghi đúng kết quả thật thay vì suy rằng lần nào Back cũng về 0.

**Nếu bỏ stopTicking trong onPause?** Khi tiến trình còn sống và lịch ticker được xử lý, ứng dụng tiếp tục yêu cầu cập nhật View dù không còn tương tác ở foreground, gây công việc không cần thiết. Không thể kết luận đồng hồ tính chính xác hơn vì độ chính xác đến từ mốc thời gian. Mức pin/CPU cụ thể phải đo trong thí nghiệm; hiện chưa có số đo thực tế.

**Nếu cộng dồn mỗi 100ms thay vì tính từ mốc?** Tick không chạy đúng hạn tuyệt đối. Nếu dừng ticker ở nền, khoảng thời gian ra nền không được cộng. Ngay cả khi không dừng, việc lập lịch trễ cũng tích lũy sai số. Lấy hiệu `elapsedRealtime()` không phụ thuộc số lần vẽ lại.

**onSaveInstanceState và onPause dùng để làm gì?** Khi Activity đang resumed chuyển khỏi trạng thái đó bình thường, `onPause` được gọi; `onSaveInstanceState` không được bảo đảm ở mọi trường hợp, nhất là chủ động finish hoặc kết thúc đột ngột. Bundle dành cho UI nhỏ để tái tạo, không thay nơi lưu bền. Với dữ liệu quan trọng, lưu khi thay đổi hoặc vào thời điểm vòng đời phù hợp như `onStop`; không làm I/O nặng trong `onPause` và không chờ `onDestroy`.

## Hai bài nâng cao

**NC1 ghi Vòng:** `recordLap()` lấy `elapsed()`, định dạng chuỗi, thêm vào `ArrayList<String>` và cập nhật TextView. Nút chỉ bật lúc đang chạy. `onSaveInstanceState` lưu bản sao danh sách bằng `putStringArrayList`; `onCreate` khôi phục. Bấm Đặt lại xóa các mốc cùng bộ đếm thời gian. Chờ ảnh minh chứng trước/sau xoay.

**NC4 layout ngang:** `res/layout-land/activity_main.xml` đặt đồng hồ bên trái, nút và mốc vòng bên phải. Cùng ID ở hai layout nên code Java không đổi. Cả hai có vùng cuộn. Chờ ảnh dọc/ngang và kiểm tra năm kịch bản ở cả hai bố cục.

## Câu hỏi ôn tập

1. Cặp vòng đời đối xứng giúp thu hồi tài nguyên đúng lúc: nhận cập nhật vị trí khi resumed và dừng khi paused; đăng listener khi started và gỡ khi stopped. Mốc thời gian không phải tác vụ chạy nền nên không cần giữ ticker để đồng hồ đúng.
2. `onPause` phải nhanh vì chặn quá trình chuyển sang màn hình khác; không đặt vòng lặp hoặc I/O nặng ở đó.
3. `onSaveInstanceState` phục vụ tình huống hệ thống có thể tái tạo Activity, ví dụ đổi cấu hình. Nó không được bảo đảm khi chủ động kết thúc hoặc tiến trình chết đột ngột.
4. Bundle chứa trạng thái nhỏ như boolean, số, chuỗi và danh sách nhỏ. Ảnh, dữ liệu lớn hoặc nội dung cần lưu lâu dài nên ở tệp/CSDL; Bundle chỉ giữ khóa hoặc ID cần thiết.
5. Working tree là file đang sửa, staging area là phần được chọn cho commit, local repository chứa lịch sử commit. `git add` đưa vào staging, `git commit` ghi lịch sử, `git push` đưa lên GitHub. Không commit build vì đó là đầu ra có thể sinh lại, lớn và phụ thuộc môi trường.

## Minh chứng còn cần thu

- Ảnh app chạy, tạm dừng, đặt lại và nhãn nút.
- Ảnh kết quả năm kịch bản, đặc biệt Logcat kịch bản 4.
- Ảnh Git Log ít nhất ba commit và trang repo Public.
- Ảnh nút Vòng giữ mốc sau xoay và hai layout.
- Kết quả build/lint; báo cáo Word/PDF; link video tối đa 2 phút.

## Kịch bản video

| Thời gian | Nội dung |
| --- | --- |
| 0–10 giây | Giới thiệu Trịnh Thanh Toàn, MSSV 221A010953, lớp INT421104 |
| 10–30 giây | Bắt đầu, bấm Vòng hai lần; chỉ mốc thời gian và nhãn nút |
| 30–55 giây | Xoay ngang, chỉ đồng hồ vẫn chạy, các vòng không mất và số lần tái tạo tăng |
| 55–80 giây | Home chờ vài giây, mở lại; đối chiếu thời gian đã cộng thêm |
| 80–100 giây | Tạm dừng, xoay; con số đứng yên; sau đó Đặt lại |
| 100–115 giây | Chỉ Logcat và giải thích ticker dừng ở onPause, mốc thời gian giữ trong Bundle |

Thuyết minh phải khớp thao tác và log thực tế; không đọc kết quả dự kiến nếu khác những gì đang hiển thị.

## Tài liệu tham khảo

- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle).
- [Android 12 root launcher Back behavior](https://developer.android.com/about/versions/12/behavior-changes-all#back-press).

## Kết quả kiểm thử A2 trên máy ảo ngày 13/12/2026

Android Studio build, cài và mở bản đã sửa trên Medium Phone API 37.1. Đồng hồ bắt đầu đếm ở bố cục ngang, ghi được một vòng rồi tiếp tục đếm khi xoay dọc. Sau khi tạm dừng và xoay lại ngang, đồng hồ giữ giá trị 00:12.3 và giữ vòng đã ghi. Đặt lại đưa đồng hồ về 00:00.0 và xóa vòng. Ảnh ngang được chụp bằng nút chụp màn hình của máy ảo, không có con trỏ Windows.

## Lưu ý đối chiếu hành vi Back
Kịch bản 5 trong tài liệu ghi Back làm thoát hẳn và mở lại về 0. Trên Android 12+, Back ở launcher Activity gốc có thể chỉ đưa task xuống nền, nên không được điền kết quả 0 nếu thực tế đồng hồ chạy tiếp. Ghi đúng phiên bản Android và log đã thấy; dùng thêm nút Thoát để kiểm tra riêng trường hợp `finish()`. Xem [tài liệu Android về root launcher Activity](https://developer.android.com/about/versions/12/behavior-changes-all#back-press).
