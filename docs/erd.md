# ERD: Arkanoid Backend, bản 1

Thiết kế theo `requirements.md`. Sơ đồ nằm ở [`schema.dbml`](schema.dbml), dán vào [dbdiagram.io](https://dbdiagram.io) để xem.

## Cột được để trống

Bốn cột `finished_at`, `duration_seconds`, `bricks_destroyed`, `lives_left` là `NULL` khi ván đang chơi, và phải có giá trị khi ván đã xong. `score` mặc định 0, dùng `status` để phân biệt "đang chơi" với "thua được 0 điểm".

## Quyết định thiết kế

- **Không có bảng `leaderboard`:** xếp hạng tính ra được từ `game_sessions`. Lưu thêm một nơi thì có lúc lệch nhau.
- **Không có `current_level` trong `users`:** map đã mở suy ra từ các ván thắng. Map được mở khi `map_level` ≤ level cao nhất đã thắng + 1.
- **`map_level` tách khỏi `id`:** để sau này đổi thứ tự hoặc chèn map mới.
- **Không lưu từng lần pause:** tổng thời gian pause = (`finished_at` - `started_at`) - `duration_seconds`. Ra số âm là kết quả giả.
- **Hai số gạch trong `maps`:** thắng thì `bricks_destroyed` phải ≥ `initial_bricks`, và mọi ván phải ≤ `max_bricks`.

## Truy vấn chính

Top 10 của một map:

```sql
SELECT u.id, u.nickname, b.score
FROM (
  SELECT id, user_id, score, finished_at,
         ROW_NUMBER() OVER (PARTITION BY user_id
                            ORDER BY score DESC, finished_at ASC, id ASC) AS rn
  FROM game_sessions
  WHERE map_id = :mapId AND status = 'WON'
) b
JOIN users u ON u.id = b.user_id
WHERE b.rn = 1
ORDER BY b.score DESC, b.finished_at ASC, b.id ASC
LIMIT 10;
```

Level cao nhất người chơi được mở:

```sql
SELECT COALESCE(MAX(m.map_level), 0) + 1
FROM game_sessions s
JOIN maps m ON m.id = s.map_id
WHERE s.user_id = :userId AND s.status = 'WON';
```

## Dữ liệu ban đầu của `maps`

| map_level | initial_bricks | max_bricks |
|---|---|---|
| 1 | 44 | 60 |
| 2 | 67 | 98 |
| 3 | 106 | 195 |
| 4 | 99 | 182 |
| 5 | 128 | 196 |
