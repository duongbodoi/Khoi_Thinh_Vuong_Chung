# ADR 002: Cách xác thực người chơi

- **Trạng thái:** đã chọn
- **Ngày:** 30/12/2026

## Bối cảnh

Client là game desktop. Phần lớn endpoint cần biết ai đang gọi. Cần đăng xuất được, kể cả đăng xuất từ xa mọi máy, và cần giảm thiệt hại khi token bị lộ.

## Quyết định

Dùng hai loại token, luật cụ thể ở BR-20 đến BR-28:

| | Access token | Refresh token |
|---|---|---|
| Dạng | JWT, ký bằng HS256 | Chuỗi ngẫu nhiên 32 byte |
| Sống | 15 phút | 7 ngày, dùng một lần |
| Server lưu | Không lưu | Lưu hash SHA-256 |
| Dùng để | Gọi API | Xin cặp token mới |

- **Nội dung JWT:** `sub` (id người chơi), `sid` (id phiên, để biết đăng xuất phiên nào), `iat`, `exp`. Không chứa username, nickname, vì payload ai cũng đọc được và nickname có thể đổi.
- **Hai bảng:** `auth_sessions` và `refresh_tokens`, vì một phiên lần lượt có nhiều refresh token. Giữ lại token đã dùng mới phát hiện được token bị gửi lại.
- **Mốc thời gian thay cho cột trạng thái:** `revoked_at`, `used_at`, `expires_at`. Trạng thái "hết hạn" không tự cập nhật, còn mốc thời gian chỉ cần so với giờ hiện tại.
- **SHA-256 cho refresh token, BCrypt cho mật khẩu:** refresh token là chuỗi ngẫu nhiên dài nên không đoán được, và cần tìm trong bảng theo hash. Mật khẩu do người đặt, dễ đoán, nên cần hash chậm.
- **Dùng phần JWT có sẵn của Spring Security**, không tự viết bộ lọc.

## Phương án đã bỏ

- **Chỉ có access token sống lâu:** đơn giản nhất, nhưng không đăng xuất được và bị lộ thì dùng được rất lâu.
- **Chỉ dùng phiên trong database, không có JWT:** hủy được ngay lập tức và ít code hơn, nhưng request nào cũng phải tra database. Với quy mô này vẫn là lựa chọn tốt. Chọn JWT vì muốn học kỹ cơ chế này.
- **Ký bằng RS256:** cần khi có nhiều service cùng kiểm tra token. Ở đây chỉ có một.
- **Cho dùng lại refresh token cũ trong vài giây:** đỡ phải đăng nhập lại khi rớt mạng, nhưng kẻ trộm cũng có khoảng thời gian đó, và code phức tạp hơn.

## Hệ quả

**Được:** đăng xuất từng máy hoặc mọi máy, phát hiện được refresh token bị dùng lại, kiểm tra token thường không cần tra database.

**Mất:**
- Phiên đã hủy thì access token cũ vẫn dùng được tối đa 15 phút.
- Rớt mạng đúng lúc đổi token thì phải đăng nhập lại.
- `refresh_tokens` lớn dần, sau này cần dọn các dòng cũ.
- Việc đếm số lần sai mật khẩu nằm trong bộ nhớ của một server, chạy nhiều server thì phải đưa ra chỗ dùng chung.
