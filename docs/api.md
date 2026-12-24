# API: Arkanoid Backend, bản 1

Thiết kế theo `requirements.md` và `erd.md`.

## Quy ước chung

- Đường dẫn gốc: `/api/v1`
- URL dùng danh từ số nhiều, kebab-case. Trường JSON dùng camelCase.
- Thời gian theo ISO 8601, múi giờ UTC, ví dụ `2026-12-24T08:02:00Z`.
- Endpoint cần đăng nhập phải có header `Authorization: Bearer <token>`. Server lấy danh tính người chơi từ token, không nhận `userId` từ client.

### Mã HTTP

| Mã | Ý nghĩa |
|---|---|
| 200 | Thành công |
| 201 | Đã tạo mới |
| 400 | Request sai dạng: thiếu trường, sai kiểu, ngoài khoảng cho phép |
| 401 | Chưa đăng nhập, token sai hoặc hết hạn |
| 403 | Đã đăng nhập nhưng không được phép |
| 404 | Không tìm thấy |
| 409 | Trùng với dữ liệu đang có |
| 422 | Đúng dạng nhưng vi phạm luật của game |

### Định dạng lỗi

Theo RFC 9457 (`application/problem+json`), Spring hỗ trợ sẵn qua `ProblemDetail`. Thêm trường `code` để client phân biệt lỗi, và `errors` khi lỗi nằm ở từng trường.

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Dữ liệu gửi lên không hợp lệ",
  "code": "VALIDATION_FAILED",
  "errors": [
    { "field": "livesLeft", "message": "phải từ 0 đến 3" }
  ]
}
```

## Danh sách endpoint

| US | Endpoint | Đăng nhập |
|---|---|---|
| US-01 | `POST /users` | Không |
| US-02 | `POST /auth/tokens` | Không |
| US-03 | `GET /users/me` | Có |
| US-04 | `GET /maps` | Có |
| US-05 | `POST /game-sessions` | Có |
| US-06 | `PUT /game-sessions/{id}/result` | Có |
| US-07 | `GET /users/me/game-sessions` | Có |
| US-08 | `GET /maps/{mapId}/leaderboard` | Không |
| US-09 | `GET /maps/{mapId}/leaderboard/me` | Có |

Endpoint cần đăng nhập đều có thể trả `401 UNAUTHENTICATED`, và request sai dạng đều trả `400 VALIDATION_FAILED`. Các bảng lỗi bên dưới chỉ ghi lỗi riêng.

---

## US-01. Đăng ký: `POST /users`

```json
{ "username": "an", "password": "********", "nickname": "An" }
```

Cả ba trường bắt buộc. `username` tối đa 20 ký tự, `nickname` tối đa 30 ký tự.

`201 Created`

```json
{ "id": 5, "username": "an", "nickname": "An" }
```

| Mã | code | Khi nào |
|---|---|---|
| 409 | `USERNAME_TAKEN` | Username đã có người dùng |

## US-02. Đăng nhập: `POST /auth/tokens`

Chi tiết về token sẽ thiết kế kỹ ở chặng bảo mật.

```json
{ "username": "an", "password": "********" }
```

`200 OK`

```json
{ "accessToken": "...", "tokenType": "Bearer", "expiresIn": 3600 }
```

| Mã | code | Khi nào |
|---|---|---|
| 401 | `INVALID_CREDENTIALS` | Sai username hoặc mật khẩu. Không nói rõ sai cái nào |

## US-03. Hồ sơ của tôi: `GET /users/me`

`200 OK`

```json
{ "id": 5, "username": "an", "nickname": "An", "mapsWon": 2, "totalMaps": 5 }
```

## US-04. Danh sách map: `GET /maps`

`200 OK`, sắp theo `level` tăng dần. `unlocked` tính riêng cho người đang đăng nhập (BR-02).

```json
[
  { "id": 1, "name": "Map 1", "level": 1, "unlocked": true },
  { "id": 2, "name": "Map 2", "level": 2, "unlocked": false }
]
```

## US-05. Bắt đầu ván: `POST /game-sessions`

```json
{ "mapId": 1 }
```

`201 Created`

```json
{
  "id": 123,
  "map": { "id": 1, "name": "Map 1" },
  "status": "IN_PROGRESS",
  "startedAt": "2026-12-24T08:02:00Z"
}
```

| Mã | code | Khi nào |
|---|---|---|
| 403 | `MAP_LOCKED` | Map chưa mở khóa (BR-03) |
| 404 | `MAP_NOT_FOUND` | Map không tồn tại |

## US-06. Nộp kết quả: `PUT /game-sessions/{id}/result`

```json
{ "outcome": "WON", "bricksDestroyed": 50, "livesLeft": 2, "durationSeconds": 95 }
```

- `outcome`: `WON` hoặc `LOST`
- `bricksDestroyed`, `durationSeconds`: từ 0 trở lên
- `livesLeft`: từ 0 đến 3
- Client không gửi `score`, server tự tính (BR-10, BR-11).

`200 OK`

```json
{
  "id": 123,
  "map": { "id": 1, "name": "Map 1" },
  "status": "WON",
  "score": 870,
  "bricksDestroyed": 50,
  "livesLeft": 2,
  "durationSeconds": 95,
  "startedAt": "2026-12-24T08:02:00Z",
  "finishedAt": "2026-12-24T08:03:40Z"
}
```

**Gửi lại kết quả của ván đã xong (BR-05):** trả `200` kèm kết quả đã lưu lần đầu, kể cả khi số liệu lần sau khác đi. Không ghi thêm gì.

| Mã | code | Khi nào |
|---|---|---|
| 403 | `NOT_SESSION_OWNER` | Ván của người khác (BR-06) |
| 404 | `SESSION_NOT_FOUND` | Ván không tồn tại |
| 422 | `INVALID_RESULT` | Kết quả vô lý (BR-14). `detail` nói rõ lý do |

## US-07. Lịch sử của tôi: `GET /users/me/game-sessions`

| Query | Mặc định | Ghi chú |
|---|---|---|
| `mapId` | không lọc | Chỉ lấy ván của map này |
| `page` | 0 | Bắt đầu từ 0 |
| `size` | 20 | Tối đa 100 |

Chỉ gồm ván đã xong (BR-08), mới nhất trước: `finishedAt` giảm dần, trùng thì `id` giảm dần.

`200 OK`

```json
{
  "data": [
    {
      "id": 123,
      "map": { "id": 1, "name": "Map 1" },
      "status": "WON",
      "score": 870,
      "finishedAt": "2026-12-24T08:03:40Z"
    }
  ],
  "pagination": { "page": 0, "size": 20, "totalItems": 1, "totalPages": 1 }
}
```

## US-08. Bảng xếp hạng: `GET /maps/{mapId}/leaderboard`

| Query | Mặc định | Ghi chú |
|---|---|---|
| `limit` | 10 | Từ 1 đến 100 |

`200 OK`. Chưa có ai thắng thì `entries` là mảng rỗng.

```json
{
  "map": { "id": 1, "name": "Map 1" },
  "entries": [
    { "rank": 1, "nickname": "An", "score": 870, "achievedAt": "2026-12-24T08:03:40Z" }
  ]
}
```

| Mã | code | Khi nào |
|---|---|---|
| 404 | `MAP_NOT_FOUND` | Map không tồn tại |

## US-09. Hạng của tôi: `GET /maps/{mapId}/leaderboard/me`

`200 OK`

```json
{ "rank": 57, "score": 640, "achievedAt": "2026-12-24T08:03:40Z" }
```

Chưa thắng map này lần nào thì vẫn trả `200`, cả ba trường là `null`.

| Mã | code | Khi nào |
|---|---|---|
| 404 | `MAP_NOT_FOUND` | Map không tồn tại |
