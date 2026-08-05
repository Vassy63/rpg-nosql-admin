# Báo Cáo Đọc Excel - Người Thứ 2 (An)

**Tạo lúc:** Mon Aug 03 23:17:40 ICT 2026

---

## 1. Đường Dẫn Excel Đã Đọc

```
NoSQL_GameRPG_Collections.xlsx
```

> File được đọc trực tiếp bằng Apache POI 5.2.5. **Không chỉnh sửa workbook gốc.**

---

## 2. Sheet: `vatpham`

### 2.1. Tổng Quan

| Thông tin | Giá trị |
|-----------|--------|
| Tên sheet chính xác | `vatpham` |
| Số dòng dữ liệu (không tính header) | **15** |
| Số cột | 14 |

### 2.2. Tên Cột & Kiểu Dữ Liệu

| STT | Tên Cột | Kiểu Dữ Liệu |
|-----|---------|---------------|
| 1 | `maVatPham` | String |
| 2 | `tenVatPham` | String |
| 3 | `loai` | String |
| 4 | `doHiem` | String |
| 5 | `giaBan` | Double (số thực) |
| 6 | `tiLeRoi` | Double (số thực) |
| 7 | `levelYeuCau` | Integer (nullable) |
| 8 | `attack` | Integer (nullable) |
| 9 | `defense` | Integer (nullable) |
| 10 | `mana` | Integer (nullable) |
| 11 | `healHp` | Integer (nullable) |
| 12 | `criticalRate` | Double (số thực) |
| 13 | `classSuDung` | Array<String> |
| 14 | `trangThai` | String |

### 2.3. Hai Dòng Dữ Liệu Đầu

**Dòng 1 (VP001):**
```json
{
  "maVatPham": "VP001",
  "tenVatPham": "Dragon Sword",
  "loai": "Weapon",
  "doHiem": "Legendary",
  "giaBan": 5000.0,
  "tiLeRoi": 0.02,
  "levelYeuCau": 30,
  "attack": 250,
  "defense": null,
  "mana": null,
  "healHp": null,
  "criticalRate": 15.0,
  "classSuDung": ["CLS001"],
  "trangThai": "active"
}
```

**Dòng 2 (VP002):**
```json
{
  "maVatPham": "VP002",
  "tenVatPham": "Health Potion",
  "loai": "Potion",
  "doHiem": "Common",
  "giaBan": 50.0,
  "tiLeRoi": 0.65,
  "levelYeuCau": 1,
  "attack": null,
  "defense": null,
  "mana": null,
  "healHp": 500,
  "criticalRate": null,
  "classSuDung": ["ALL"],
  "trangThai": "active"
}
```

### 2.4. Giá Trị Enum Thực Tế Trong Excel

| Field | Giá trị |
|-------|--------|
| `loai` | [Accessory, Armor, Consumable, Potion, Weapon] |
| `doHiem` | [Common, Epic, Legendary, Rare] |
| `trangThai` | [active, inactive, locked] |

### 2.5. Cột Có Giá Trị Null

| Cột | Số dòng null |
|-----|------|
| `attack` | 8 |
| `defense` | 11 |
| `mana` | 9 |
| `healHp` | 12 |
| `criticalRate` | 9 |

### 2.6. Mã Trùng

> ✅ Không có maVatPham trùng.

### 2.7. Kết Quả Validation vatpham

> ✅ Tất cả dữ liệu hợp lệ.

---

## 3. Sheet: `giaodichvatpham`

### 3.1. Tổng Quan

| Thông tin | Giá trị |
|-----------|--------|
| Tên sheet chính xác | `giaodichvatpham` |
| Số dòng dữ liệu | **17** |
| Số cột | 10 |

### 3.2. Tên Cột & Kiểu Dữ Liệu

| STT | Tên Cột | Kiểu Dữ Liệu |
|-----|---------|---------------|
| 1 | `maGiaoDich` | String |
| 2 | `maTaiKhoan` | String |
| 3 | `maVatPham` | String |
| 4 | `loaiGiaoDich` | String |
| 5 | `soLuong` | Integer |
| 6 | `soTien` | Double |
| 7 | `donViTien` | String |
| 8 | `trangThai` | String |
| 9 | `thoiGian` | DateTime ($date UTC) |
| 10 | `ghiChu` | String |

### 3.3. Hai Dòng Dữ Liệu Đầu

**Dòng 1:**
```json
{
  "maGiaoDich": "GD001",
  "maTaiKhoan": "TK001",
  "maVatPham": "VP001",
  "loaiGiaoDich": "purchase",
  "soLuong": 1,
  "soTien": 5000.0,
  "donViTien": "gold",
  "trangThai": "success",
  "thoiGian": {"$date": "2026-07-25T03:30:00.000Z"},
  "ghiChu": "Mua Dragon Sword trong shop"
}
```

**Dòng 2:**
```json
{
  "maGiaoDich": "GD002",
  "maTaiKhoan": "TK001",
  "maVatPham": "VP002",
  "loaiGiaoDich": "reward",
  "soLuong": 10,
  "soTien": 0.0,
  "donViTien": "gold",
  "trangThai": "success",
  "thoiGian": {"$date": "2026-07-25T04:00:00.000Z"},
  "ghiChu": "Nhận thưởng nhiệm vụ tiêu diệt Goblin King"
}
```

### 3.4. Giá Trị Enum Thực Tế

| Field | Giá trị |
|-------|--------|
| `loaiGiaoDich` | [purchase, reward, trade] |
| `trangThai` | [success] |

### 3.5. Mã Trùng

> ✅ Không có maGiaoDich trùng.

### 3.6. Kết Quả Validation giaodichvatpham

> ✅ Tất cả dữ liệu hợp lệ.

---

## 4. Quy Tắc Xử Lý Null & Định Dạng

| Trường hợp | Xử lý |
|------------|-------|
| Field số rỗng trong Excel | `null` trong JSON (KHÔNG thay bằng 0) |
| `classSuDung = ALL` hoặc rỗng | `["ALL"]` |
| `classSuDung` nhiều class ngăn cách `;` | Tách thành array |
| `thoiGian` | MongoDB Extended JSON: `{"$date": "YYYY-MM-DDTHH:mm:ss.SSSZ"}` (UTC) |
| `ghiChu` rỗng | `null` (không thêm nội dung giả) |

---

## 5. Xác Nhận Tuân Thủ

- [x] Không chỉnh sửa file Excel gốc.
- [x] Không tạo dữ liệu giả ngoài Excel.
- [x] Không đổi tên field, không đổi giá trị loaiGiaoDich.
- [x] Chỉ xử lý sheet `vatpham` và `giaodichvatpham`.
- [x] Không tạo JSON cho taikhoan, nhanvat, classnhanvat, tuido.
