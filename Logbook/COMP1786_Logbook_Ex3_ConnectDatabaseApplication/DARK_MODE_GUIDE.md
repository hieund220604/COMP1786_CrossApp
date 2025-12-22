## 🌓 Hướng Dẫn Chức Năng Dark Mode / Light Mode

### ✅ Tính Năng Đã Được Thêm

#### 1. **ThemePreferenceManager.java** (Helper Class)
   - **Mục đích**: Quản lý cài đặt theme (Light/Dark Mode) và lưu trữ trong SharedPreferences
   - **Các phương thức chính**:
     - `setDarkMode(boolean)`: Bật/tắt dark mode và áp dụng ngay lập tức
     - `isDarkMode()`: Kiểm tra trạng thái dark mode hiện tại
     - `applyTheme(boolean)`: Áp dụng theme bằng AppCompatDelegate
     - `restoreSavedTheme()`: Khôi phục theme đã lưu khi ứng dụng khởi động

#### 2. **SettingsFragment.java** (UI Logic)
   - **Cập nhật**:
     - Thêm `Switch` cho Dark Mode từ layout
     - Khởi tạo `ThemePreferenceManager`
     - Thiết lập trạng thái ban đầu của switch dựa trên lựa chọn đã lưu
     - Xử lý sự kiện `OnCheckedChangeListener` để lưu lựa chọn khi người dùng bật/tắt

#### 3. **MainActivity.java** (Entry Point)
   - **Cập nhật**:
     - Khôi phục theme đã lưu trước khi khởi động ứng dụng chính
     - Đảm bảo theme được áp dụng ngay từ lần khởi động đầu tiên

#### 4. **values/colors.xml** (Light Theme)
   - Đã có đầy đủ màu sắc cho theme sáng
   - Bao gồm các màu: primary, secondary, background, text, divider, v.v.

#### 5. **values-night/colors.xml** (Dark Theme - NEW)
   - **Màu sắc tối được tối ưu**:
     - `background`: #121212 (đen sâu để giảm căng thẳng mắt)
     - `surface`: #1E1E1E (bề mặt tối)
     - `text_primary`: #FFFFFF (chữ trắng trên nền tối)
     - `text_secondary`: #B0B0B0 (chữ xám nhạt)
     - `primary`: #42A5F5 (xanh dương sáng hơn cho dễ nhìn)
     - `secondary`: #FFB74D (cam sáng hơn)

#### 6. **values-night/themes.xml** (Dark Theme Styles - UPDATED)
   - Cập nhật đầy đủ các style cho theme tối:
     - Toolbar, FAB, CardView, Button, TextInput
     - Màu sắc navigationBar phù hợp
     - Ripple effect tối ưu cho dark theme

### 🎨 Cách Hoạt Động

1. **Khởi Động Ứng Dụng**:
   - MainActivity kiểm tra SharedPreferences
   - Nếu user đã chọn dark mode trước đó, theme sẽ được áp dụng ngay

2. **Người Dùng Thay Đổi Theme**:
   - Vào Settings → Tìm "Dark Mode"
   - Bật/tắt Switch
   - Ứng dụng tự động chuyển đổi giữa Light/Dark Mode
   - Lựa chọn được lưu vào SharedPreferences

3. **Persistent Storage**:
   - Cài đặt được lưu trong SharedPreferences
   - Khi ứng dụng tắt và mở lại, theme sẽ được khôi phục

### 📱 Điều Hướng

**SettingsFragment** (Trang Settings):
```
Settings Tab → Dark Mode Switch → Bật/Tắt
```

### 🔧 Tích Hợp Kỹ Thuật

- **AppCompatDelegate**: Android framework API để thay đổi theme động
- **SharedPreferences**: Lưu trữ cài đặt người dùng
- **Material3 Theme System**: Hỗ trợ tự động cho light/dark mode

### ✨ Đặc Điểm Nổi Bật

✅ Chuyển đổi theme mượt mà (không cần restart app)
✅ Lưu lựa chọn của người dùng
✅ Màu sắc tối tự nhân tạo được tối ưu theo Material Design
✅ Hỗ trợ tất cả các component: Text, CardView, Button, FAB, etc.
✅ Không cần cài đặt thêm library ngoài (dùng API có sẵn)

### 📝 Lưu Ý

- Theme được áp dụng trên toàn ứng dụng
- Tất cả Fragment và Activity sẽ tự động nhận theme mới
- Không cần cập nhật từng Activity riêng biệt

