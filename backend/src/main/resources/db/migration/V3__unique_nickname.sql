-- Bảng xếp hạng chỉ hiện nickname, nên nickname không được trùng
ALTER TABLE users ADD CONSTRAINT uq_users_nickname UNIQUE (nickname);
