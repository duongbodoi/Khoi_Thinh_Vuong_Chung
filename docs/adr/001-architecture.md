# ADR 001: Kiến trúc và cách chia package

- **Trạng thái:** đã chọn
- **Ngày:** 25/12/2026

## Bối cảnh

Backend bản 1 có 9 endpoint, do một người làm, deploy một lần. Đây cũng là dự án Spring đầu tiên, nên mục tiêu là vừa đủ đơn giản để làm xong, vừa tập được cách vẽ ranh giới giữa các phần.

## Quyết định

Làm **một ứng dụng duy nhất (monolith), chia package theo tính năng**. Bên trong mỗi tính năng vẫn theo 3 lớp Controller, Service, Repository.

```
com.arkanoid
├── user/          tài khoản người chơi
├── auth/          phiên đăng nhập, token
├── map/           danh sách map
├── gamesession/   bắt đầu ván, nộp kết quả, tính điểm, lịch sử
├── progress/      ghép map với tiến độ của người chơi
├── leaderboard/   xếp hạng
└── common/        xử lý lỗi chung, cấu hình
```

### Luật

1. Muốn dùng dữ liệu của module khác thì gọi **Service** của nó, không gọi Repository.
2. Các module chỉ gọi nhau **một chiều**, không có vòng tròn:

```
auth          →  user
gamesession   →  map
progress      →  gamesession, map, user
leaderboard   →  gamesession, map, user
map, user     →  không gọi module nào
```

`common` là phần dùng chung, module nào cũng dùng được.

3. Phần tính điểm (`ScoreCalculator`) là class Java thuần, không phụ thuộc Spring hay database, để dễ test.

### Endpoint thuộc module nào

URL không nhất thiết trùng với tên package. Module được chọn theo dữ liệu mà endpoint cần.

| Endpoint | Module |
|---|---|
| `POST /users` | `user` |
| `POST /auth/sessions`, `DELETE /auth/sessions`, `DELETE /auth/sessions/current` | `auth` |
| `POST /auth/tokens` | `auth` |
| `GET /users/me` | `progress` |
| `GET /maps` | `progress` |
| `POST /game-sessions` | `gamesession` |
| `PUT /game-sessions/{id}/result` | `gamesession` |
| `GET /users/me/game-sessions` | `gamesession` |
| `GET /maps/{mapId}/leaderboard` | `leaderboard` |
| `GET /maps/{mapId}/leaderboard/me` | `leaderboard` |

## Phương án đã bỏ

- **Chia package theo lớp** (`controller/`, `service/`, `repository/`): quen thuộc, nhưng sửa một tính năng phải mở nhiều thư mục, và không thể hiện ranh giới giữa các phần.
- **Gọi thẳng Repository của module khác:** ít class hơn và ít gặp vòng tròn, nhưng một luật dễ bị viết lặp ở nhiều nơi. Ví dụ luật mở khóa map sẽ nằm ở cả chỗ hiển thị lẫn chỗ kiểm tra, sửa một nơi quên nơi kia là lệch nhau.
- **Để trạng thái mở khóa trong `map`:** `map` phải gọi `gamesession` để xem các ván đã thắng, trong khi `gamesession` đã gọi `map`, tạo thành vòng tròn. Danh sách map giống nhau với mọi người, còn trạng thái mở khóa thì mỗi người mỗi khác, nên đây là hai việc riêng. Phép tính mở khóa đặt ở `gamesession`, phần ghép kết quả đặt ở `progress`.
- **Để trạng thái mở khóa trong `user`:** chỉ dời vòng tròn sang giữa `user` và `gamesession`.
- **Hexagonal:** nhiều interface và code chuyển đổi, quá nặng với quy mô này. Chỉ mượn ý tách phần tính điểm khỏi framework.
- **Microservices:** thêm lỗi mạng, dữ liệu phân tán và công vận hành mà không giải quyết vấn đề nào đang có.

## Hệ quả

**Được:**
- Code của một tính năng nằm gần nhau.
- Mỗi luật nghiệp vụ nằm một chỗ.
- `map` và `user` test được độc lập.

**Mất:**
- Phải nghĩ xem mỗi việc thuộc module nào.
- Có thêm module `progress` chỉ để ghép dữ liệu.
- Luật gọi nhau hiện chỉ dựa vào kỷ luật khi review, chưa có công cụ tự kiểm tra.
