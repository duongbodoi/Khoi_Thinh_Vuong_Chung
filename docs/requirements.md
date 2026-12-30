# Requirement: Arkanoid Backend, bản 1

- **Trạng thái:** đã chốt. Còn vài con số cần chơi thử, xem mục 8
- **Cập nhật:** 30/12/2026, mở rộng phần đăng nhập

## 1. Bối cảnh

Arkanoid là game JavaFX làm trong môn OOP. Game đang lưu tài khoản và điểm trong `users.txt`, nên có các vấn đề:

- Mật khẩu lưu dạng chữ thường.
- Mỗi người chỉ có một điểm cao nhất, không biết điểm đó của map nào, chơi lúc nào.
- Dữ liệu nằm trên từng máy, người chơi không so điểm với nhau được.
- Người chơi mở file là sửa được điểm.

## 2. Mục tiêu bản 1

Thay `users.txt` bằng một backend có API, để người chơi có tài khoản, lưu từng ván chơi và xếp hạng theo từng map.

## 3. Người dùng

Chỉ có **người chơi**. Map được nạp sẵn vào database bằng script, chưa cần admin.

## 4. Chức năng

| Mã | Là người chơi, tôi muốn... | Để... |
|---|---|---|
| US-01 | đăng ký tài khoản | có hồ sơ và tiến độ riêng |
| US-02 | đăng nhập | chơi tiếp bằng tài khoản của mình |
| US-03 | xem hồ sơ của mình | biết thông tin và tiến độ hiện tại |
| US-04 | xem danh sách map và trạng thái khóa | biết mình chơi được map nào |
| US-05 | bắt đầu một ván ở map đã mở | ván chơi được server ghi nhận |
| US-06 | nộp kết quả khi xong ván | được tính điểm và mở map tiếp theo |
| US-07 | xem lịch sử các ván đã chơi | theo dõi sự tiến bộ của mình |
| US-08 | xem top 10 của từng map | so sánh với người khác |
| US-09 | xem hạng của mình ở từng map | biết mình đứng đâu khi ngoài top 10 |
| US-10 | được giữ đăng nhập mà không phải nhập lại mật khẩu liên tục | chơi không bị gián đoạn |
| US-11 | đăng xuất khỏi máy đang dùng | người khác dùng máy không vào được tài khoản của mình |
| US-12 | đăng xuất khỏi mọi máy | lấy lại quyền kiểm soát khi nghi bị lộ tài khoản |

## 5. Luật nghiệp vụ

### Ván chơi
- **BR-01:** Mỗi ván thuộc đúng một người chơi và một map. Điểm bắt đầu từ 0.
- **BR-02:** Người chơi mới được mở sẵn map 1. Thắng map N thì mở map N+1.
- **BR-03:** Không được bắt đầu ván ở map chưa mở.
- **BR-04:** Mọi ván đều được lưu, kể cả ván thua.
- **BR-05:** Mỗi ván chỉ nhận kết quả một lần. Gửi lại kết quả của ván đã xong thì server trả kết quả đã lưu, không ghi thêm.
- **BR-06:** Người chơi chỉ nộp được kết quả cho ván của chính mình. Danh tính lấy từ token đăng nhập, không lấy từ dữ liệu client gửi.
- **BR-07:** Một ván gồm hai lần gọi API: bắt đầu (server tạo ván, ghi giờ bắt đầu, trả về mã ván) và kết thúc (client nộp kết quả theo mã ván).
- **BR-08:** Ván có ba trạng thái: đang chơi, thắng, thua. Ván bỏ dở giữ nguyên trạng thái đang chơi, không hiện trong lịch sử và không được xếp hạng.
- **BR-09:** Không có mạng lúc bắt đầu thì ván không được ghi nhận. Mất mạng giữa ván thì client lưu kết quả lại và gửi sau bằng mã ván đã có.

### Tính điểm
- **BR-10:** Server tính điểm. Client chỉ gửi dữ liệu thô: kết quả thắng/thua, số gạch phá, số mạng còn lại, thời gian chơi.
- **BR-11:** Công thức, với các con số sẽ chỉnh sau khi chơi thử:
  - Ván thắng: `gạch × 10 + mạng còn lại × 100 + max(0, 180 - số giây) × 2`
  - Ván thua: `gạch × 10`
- **BR-12:** Lưu cả dữ liệu thô lẫn điểm, để tính lại được khi đổi công thức.
- **BR-13:** Thời gian chơi không tính lúc tạm dừng.
- **BR-14:** Từ chối kết quả vô lý:
  - số gạch phá vượt mức tối đa của map
  - ván thắng nhưng số gạch phá ít hơn số gạch ban đầu của map
  - ván thắng nhanh hơn thời gian tối thiểu của map
  - thời gian chơi dài hơn khoảng từ lúc bắt đầu tới lúc nộp do server đo
  - số mạng còn lại nằm ngoài khoảng 0 đến 3

### Xếp hạng
- **BR-15:** Chỉ ván thắng mới được xếp hạng.
- **BR-16:** Mỗi người có tối đa một vị trí trên bảng của mỗi map, lấy điểm cao nhất.
- **BR-17:** Bằng điểm thì ai đạt trước xếp trên.

### Tài khoản
- **BR-18:** Username và nickname đều không được trùng với người khác. Bảng xếp hạng chỉ hiện nickname, trùng thì không phân biệt được ai với ai.
- **BR-19:** Mật khẩu dài từ 8 đến 72 ký tự.

### Đăng nhập
- **BR-20:** Mỗi lần đăng nhập tạo một phiên riêng. Một người có thể có nhiều phiên cùng lúc trên nhiều máy.
- **BR-21:** Đăng nhập xong được cấp access token sống 15 phút và refresh token sống 7 ngày.
- **BR-22:** Mỗi refresh token chỉ dùng được một lần. Khi dùng, server cấp một cặp token mới, và refresh token mới lại có hạn 7 ngày.
- **BR-23:** Refresh token đã dùng mà bị gửi lại thì coi là bị lộ: hủy cả phiên đó, phải đăng nhập lại.
- **BR-24:** Mất mạng đúng lúc đổi token khiến client không nhận được token mới thì phải đăng nhập lại. Chấp nhận bất tiện này để giữ BR-23 đơn giản.
- **BR-25:** Đăng xuất một máy thì hủy phiên của máy đó, các máy khác không bị ảnh hưởng. Đăng xuất mọi máy thì hủy tất cả phiên của người đó.
- **BR-26:** Sau khi phiên bị hủy, không đổi được token mới nữa. Access token đã cấp vẫn dùng được cho tới khi hết hạn, tối đa 15 phút.
- **BR-27:** Sai username hay sai mật khẩu đều trả về cùng một lỗi, không cho biết sai cái nào.
- **BR-28:** Sai mật khẩu 5 lần trong 15 phút, tính theo cặp username và địa chỉ IP, thì tạm chặn đăng nhập từ cặp đó tới hết 15 phút.

## 6. Yêu cầu phi chức năng

- **NFR-01:** Mật khẩu phải được hash, không bao giờ xuất hiện trong response hay log.
- **NFR-02:** Dữ liệu sai dạng trả về lỗi 400 với một định dạng lỗi thống nhất.
- **NFR-03:** Các luật ở mục 5 có test tự động.
- **NFR-04:** API có tài liệu OpenAPI.
- **NFR-05:** Refresh token chỉ lưu trong database dưới dạng hash.
- **NFR-06:** Khóa ký token không nằm trong mã nguồn hay git.

## 7. Không làm ở bản 1

- Coin, shop, skin
- Chế độ sinh tồn (đi liền nhiều map, thua ở đâu tính điểm tới đó)
- Xếp hạng theo tuần, xếp hạng tổng
- Admin
- Đổi nickname, đổi mật khẩu, quên mật khẩu
- Đăng nhập bằng Google hoặc bên thứ ba khác, xác thực hai bước
- Bạn bè, thách đấu, thành tựu
- Redis: thêm sau, khi đã đo được hiệu năng của SQL

## 8. Con số cần bổ sung sau khi chơi thử

- Thời gian tối thiểu hợp lý của từng map (BR-14)
- Các hệ số trong công thức điểm (BR-11), nhất là mốc 180 giây có hợp với map nhiều gạch không

## Phụ lục: map hiện có

Đếm từ `Arkanoid/assets`, theo đúng cách game đọc file.

| Map | Lưới (hàng × cột) | Gạch phá được | Gạch không phá được | Ô trống | Gạch phá tối đa |
|---|---|---|---|---|---|
| 1 | 6 × 10 | 44 | 0 | 16 | 60 |
| 2 | 7 × 14 | 67 | 0 | 31 | 98 |
| 3 | 14 × 15 | 106 | 15 | 89 | 195 |
| 4 | 13 × 14 | 99 | 0 | 83 | 182 |
| 5 | 15 × 14 | 128 | 14 | 68 | 196 |

Bóng nước có thể mọc thêm gạch lá vào ô trống, nên số gạch phá trong một ván **có thể nhiều hơn** số gạch ban đầu. Mỗi ô trống chỉ mọc được một lần, nên mức tối đa = gạch phá được + ô trống.
