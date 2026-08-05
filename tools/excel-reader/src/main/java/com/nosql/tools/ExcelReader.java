package com.nosql.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Đọc file Excel NoSQL_GameRPG_Collections.xlsx
 * Xử lý 2 sheet: vatpham và giaodichvatpham
 *
 * Cấu trúc sheet:
 *   Row 0: Tiêu đề collection ("Collection: vatpham") - BỎ QUA
 *   Row 1: Header thực sự (tên cột)
 *   Row 2+: Dữ liệu
 */
public class ExcelReader {

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: ExcelReader <excel-path> <output-report-dir> <data-output-dir>");
            System.exit(1);
        }

        String excelPath = args[0];
        String outputDir = args[1];
        String dataOutDir = args[2];

        System.out.println("=== Excel Reader Person 2 ===");
        System.out.println("Excel: " + excelPath);
        System.out.println("Output: " + outputDir);
        System.out.println("Data: " + dataOutDir);

        File excelFile = new File(excelPath);
        if (!excelFile.exists()) {
            System.err.println("ERROR: File Excel không tồn tại: " + excelPath);
            System.exit(1);
        }

        // Tạo thư mục output
        new File(outputDir).mkdirs();
        new File(dataOutDir).mkdirs();

        try (Workbook workbook = new XSSFWorkbook(excelFile)) {
            System.out.println("\nCác sheet trong workbook:");
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                System.out.println("  - " + workbook.getSheetName(i));
            }

            // Đọc sheet taikhoan để kiểm tra tham chiếu (header ở row 1)
            Sheet tkSheet = workbook.getSheet("taikhoan");
            Set<String> validMaTaiKhoan = new HashSet<>();
            if (tkSheet != null) {
                Map<String, Integer> tkCols = buildColumnMap(tkSheet.getRow(1));
                for (int r = 2; r <= tkSheet.getLastRowNum(); r++) {
                    Row row = tkSheet.getRow(r);
                    if (row == null || isRowEmpty(row)) continue;
                    String ma = getString(row, tkCols, "maTaiKhoan");
                    if (ma != null && !ma.isBlank()) validMaTaiKhoan.add(ma);
                }
                System.out.println("taikhoan: " + validMaTaiKhoan.size() + " dòng");
            }

            // Đọc sheet classnhanvat để kiểm tra tham chiếu
            Sheet classSheet = workbook.getSheet("classnhanvat");
            Set<String> validMaClass = new HashSet<>();
            if (classSheet != null) {
                Map<String, Integer> clsCols = buildColumnMap(classSheet.getRow(1));
                for (int r = 2; r <= classSheet.getLastRowNum(); r++) {
                    Row row = classSheet.getRow(r);
                    if (row == null || isRowEmpty(row)) continue;
                    String ma = getString(row, clsCols, "maClass");
                    if (ma != null && !ma.isBlank()) validMaClass.add(ma);
                }
                System.out.println("classnhanvat: " + validMaClass.size() + " dòng - " + validMaClass);
            }

            // === Xử lý sheet vatpham ===
            Sheet vatPhamSheet = workbook.getSheet("vatpham");
            if (vatPhamSheet == null) {
                System.err.println("ERROR: Không tìm thấy sheet 'vatpham'");
                System.exit(2);
            }

            VatPhamResult vatPhamResult = processVatPham(vatPhamSheet, validMaClass);
            System.out.println("\nvatpham: " + vatPhamResult.items.size() + " dòng dữ liệu");
            if (!vatPhamResult.errors.isEmpty()) {
                System.out.println("  Cảnh báo/Lỗi: " + vatPhamResult.errors.size());
                vatPhamResult.errors.forEach(e -> System.out.println("  " + e));
            }

            // Ghi JSON vatpham
            String vatPhamJsonPath = dataOutDir + File.separator + "vatpham.json";
            ObjectMapper om = new ObjectMapper();
            om.enable(SerializationFeature.INDENT_OUTPUT);
            om.writeValue(new File(vatPhamJsonPath), vatPhamResult.items);
            System.out.println("Đã ghi: " + vatPhamJsonPath + " (" + vatPhamResult.items.size() + " documents)");

            // === Xử lý sheet giaodichvatpham ===
            Sheet gdSheet = workbook.getSheet("giaodichvatpham");
            if (gdSheet == null) {
                System.err.println("ERROR: Không tìm thấy sheet 'giaodichvatpham'");
                System.exit(3);
            }

            Set<String> validMaVatPham = new HashSet<>();
            for (Map<String, Object> item : vatPhamResult.items) {
                validMaVatPham.add((String) item.get("maVatPham"));
            }

            GiaoDichResult gdResult = processGiaoDich(gdSheet, validMaTaiKhoan, validMaVatPham);
            System.out.println("\ngiaodichvatpham: " + gdResult.items.size() + " dòng dữ liệu");
            if (!gdResult.errors.isEmpty()) {
                System.out.println("  Cảnh báo/Lỗi: " + gdResult.errors.size());
                gdResult.errors.forEach(e -> System.out.println("  " + e));
            }

            // Ghi JSON giaodichvatpham
            String gdJsonPath = dataOutDir + File.separator + "giaodichvatpham.json";
            om.writeValue(new File(gdJsonPath), gdResult.items);
            System.out.println("Đã ghi: " + gdJsonPath + " (" + gdResult.items.size() + " documents)");

            // === Tạo báo cáo ===
            String reportContent = buildReport(excelPath, vatPhamSheet, vatPhamResult, gdSheet, gdResult);
            String reportFile = outputDir + File.separator + "EXCEL_PERSON2_REPORT.md";
            Files.writeString(Path.of(reportFile), reportContent, java.nio.charset.StandardCharsets.UTF_8);
            System.out.println("Đã ghi báo cáo: " + reportFile);

            // Kiểm tra lỗi nghiêm trọng
            boolean hasCriticalError = vatPhamResult.criticalErrors || gdResult.criticalErrors;
            if (hasCriticalError) {
                System.err.println("\nCó lỗi nghiêm trọng trong dữ liệu. Kiểm tra báo cáo.");
                System.exit(4);
            }

            System.out.println("\n=== HOÀN THÀNH ===");
            System.out.println("vatpham: " + vatPhamResult.items.size() + " documents");
            System.out.println("giaodichvatpham: " + gdResult.items.size() + " documents");
        }
    }

    // ======================
    // Xử lý sheet vatpham
    // Header ở Row 1 (0-indexed)
    // Dữ liệu từ Row 2 (0-indexed)
    // ======================
    static VatPhamResult processVatPham(Sheet sheet, Set<String> validMaClass) {
        VatPhamResult result = new VatPhamResult();
        Row headerRow = sheet.getRow(1); // Row 1 là header thực sự
        Map<String, Integer> cols = buildColumnMap(headerRow);

        System.out.println("Cột sheet vatpham: " + cols.keySet());

        Set<String> seenMa = new HashSet<>();

        for (int r = 2; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null || isRowEmpty(row)) continue;

            Map<String, Object> doc = new LinkedHashMap<>();

            // maVatPham
            String ma = getString(row, cols, "maVatPham");
            if (ma == null || ma.isBlank()) continue;

            if (seenMa.contains(ma)) {
                result.errors.add("[ERROR] maVatPham trùng: " + ma + " tại dòng " + (r + 1));
                result.criticalErrors = true;
            }
            seenMa.add(ma);
            doc.put("maVatPham", ma);

            // tenVatPham
            String ten = getString(row, cols, "tenVatPham");
            if (ten == null || ten.isBlank()) {
                result.errors.add("[ERROR] Dòng " + (r + 1) + " (" + ma + "): tenVatPham trống");
                result.criticalErrors = true;
            }
            doc.put("tenVatPham", ten);

            // loai
            doc.put("loai", getString(row, cols, "loai"));

            // doHiem - giữ đúng giá trị Excel
            String doHiem = getString(row, cols, "doHiem");
            doc.put("doHiem", doHiem);

            // giaBan
            Double giaBan = getDouble(row, cols, "giaBan");
            if (giaBan != null && giaBan < 0) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): giaBan âm = " + giaBan);
            }
            doc.put("giaBan", giaBan);

            // tiLeRoi - giữ đúng giá trị số
            Double tiLeRoi = getDouble(row, cols, "tiLeRoi");
            if (tiLeRoi != null && (tiLeRoi < 0 || tiLeRoi > 1)) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): tiLeRoi ngoài 0-1 = " + tiLeRoi);
            }
            doc.put("tiLeRoi", tiLeRoi);

            // levelYeuCau
            Integer level = getInteger(row, cols, "levelYeuCau");
            if (level != null && level < 0) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): levelYeuCau âm = " + level);
            }
            doc.put("levelYeuCau", level);

            // Các chỉ số - null nếu rỗng (KHÔNG thay bằng 0)
            Integer attack = getInteger(row, cols, "attack");
            Integer defense = getInteger(row, cols, "defense");
            Integer mana = getInteger(row, cols, "mana");
            Integer healHp = getInteger(row, cols, "healHp");
            Double criticalRate = getDouble(row, cols, "criticalRate");

            doc.put("attack", attack);
            doc.put("defense", defense);
            doc.put("mana", mana);
            doc.put("healHp", healHp);
            doc.put("criticalRate", criticalRate);

            // classSuDung → array
            String classRaw = getString(row, cols, "classSuDung");
            List<String> classSuDung = new ArrayList<>();
            if (classRaw == null || classRaw.isBlank() || "ALL".equalsIgnoreCase(classRaw.trim())) {
                classSuDung.add("ALL");
            } else {
                String[] parts = classRaw.split(";");
                for (String p : parts) {
                    String trimmed = p.trim();
                    if (!trimmed.isBlank()) {
                        classSuDung.add(trimmed);
                    }
                }
            }
            doc.put("classSuDung", classSuDung);

            // trangThai - giữ đúng giá trị
            String trangThai = getString(row, cols, "trangThai");
            if (trangThai != null && !trangThai.matches("active|inactive|locked")) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): trangThai không hợp lệ = " + trangThai);
            }
            doc.put("trangThai", trangThai);

            result.items.add(doc);
            result.headers = new ArrayList<>(cols.keySet());
        }

        return result;
    }

    // ============================
    // Xử lý sheet giaodichvatpham
    // Header ở Row 1, dữ liệu từ Row 2
    // ============================
    static GiaoDichResult processGiaoDich(Sheet sheet, Set<String> validMaTaiKhoan, Set<String> validMaVatPham) {
        GiaoDichResult result = new GiaoDichResult();
        Row headerRow = sheet.getRow(1);
        Map<String, Integer> cols = buildColumnMap(headerRow);

        System.out.println("Cột sheet giaodichvatpham: " + cols.keySet());

        Set<String> seenMa = new HashSet<>();
        Set<String> validLoai = Set.of("purchase", "sell", "trade", "reward", "gift");
        Set<String> validTrangThai = Set.of("success", "pending", "failed");

        for (int r = 2; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null || isRowEmpty(row)) continue;

            Map<String, Object> doc = new LinkedHashMap<>();

            // maGiaoDich
            String ma = getString(row, cols, "maGiaoDich");
            if (ma == null || ma.isBlank()) continue;

            if (seenMa.contains(ma)) {
                result.errors.add("[ERROR] maGiaoDich trùng: " + ma + " tại dòng " + (r + 1));
                result.criticalErrors = true;
            }
            seenMa.add(ma);
            doc.put("maGiaoDich", ma);

            // maTaiKhoan
            String maTk = getString(row, cols, "maTaiKhoan");
            if (!validMaTaiKhoan.isEmpty() && (maTk == null || !validMaTaiKhoan.contains(maTk))) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): maTaiKhoan không tồn tại = " + maTk);
            }
            doc.put("maTaiKhoan", maTk);

            // maVatPham
            String maVp = getString(row, cols, "maVatPham");
            if (!validMaVatPham.isEmpty() && (maVp == null || !validMaVatPham.contains(maVp))) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): maVatPham không tồn tại trong sheet vatpham = " + maVp);
            }
            doc.put("maVatPham", maVp);

            // loaiGiaoDich - KHÔNG đổi tên, giữ đúng giá trị Excel
            String loai = getString(row, cols, "loaiGiaoDich");
            if (loai != null && !validLoai.contains(loai)) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): loaiGiaoDich không hợp lệ = " + loai);
            }
            doc.put("loaiGiaoDich", loai);

            // soLuong
            Integer soLuong = getInteger(row, cols, "soLuong");
            if (soLuong != null && soLuong <= 0) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): soLuong phải > 0 = " + soLuong);
            }
            doc.put("soLuong", soLuong);

            // soTien
            Double soTien = getDouble(row, cols, "soTien");
            if (soTien != null && soTien < 0) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): soTien âm = " + soTien);
            }
            doc.put("soTien", soTien);

            // donViTien
            doc.put("donViTien", getString(row, cols, "donViTien"));

            // trangThai
            String trangThai = getString(row, cols, "trangThai");
            if (trangThai != null && !validTrangThai.contains(trangThai)) {
                result.errors.add("[WARN] Dòng " + (r + 1) + " (" + ma + "): trangThai không hợp lệ = " + trangThai);
            }
            doc.put("trangThai", trangThai);

            // thoiGian → MongoDB Extended JSON $date (ISO 8601 UTC)
            Map<String, String> thoiGianMap = getDateMap(row, cols, "thoiGian");
            doc.put("thoiGian", thoiGianMap);

            // ghiChu - null nếu rỗng, không thêm nội dung giả
            doc.put("ghiChu", getString(row, cols, "ghiChu"));

            result.items.add(doc);
            result.headers = new ArrayList<>(cols.keySet());
        }

        return result;
    }

    // ====================
    // Helper methods
    // ====================
    static Map<String, Integer> buildColumnMap(Row headerRow) {
        Map<String, Integer> map = new LinkedHashMap<>();
        if (headerRow == null) return map;
        for (Cell cell : headerRow) {
            String name = getCellString(cell).trim();
            if (!name.isBlank()) {
                map.put(name, cell.getColumnIndex());
            }
        }
        return map;
    }

    static boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String val = getCellString(cell);
                if (val != null && !val.isBlank()) return false;
            }
        }
        return true;
    }

    static String getString(Row row, Map<String, Integer> cols, String colName) {
        Integer idx = cols.get(colName);
        if (idx == null) return null;
        Cell cell = row.getCell(idx);
        if (cell == null) return null;
        String val = getCellString(cell).trim();
        return val.isBlank() ? null : val;
    }

    static Double getDouble(Row row, Map<String, Integer> cols, String colName) {
        Integer idx = cols.get(colName);
        if (idx == null) return null;
        Cell cell = row.getCell(idx);
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                return cell.getNumericCellValue();
            } else {
                String s = getCellString(cell).trim();
                if (s.isBlank()) return null;
                return Double.parseDouble(s);
            }
        } catch (Exception e) {
            return null;
        }
    }

    static Integer getInteger(Row row, Map<String, Integer> cols, String colName) {
        Double d = getDouble(row, cols, colName);
        if (d == null) return null;
        return d.intValue();
    }

    /**
     * Chuyển Excel date cell sang MongoDB Extended JSON $date format (ISO 8601 UTC).
     * Định dạng: {"$date": "2024-01-15T10:30:00.000Z"}
     */
    static Map<String, String> getDateMap(Row row, Map<String, Integer> cols, String colName) {
        Integer idx = cols.get(colName);
        if (idx == null) return null;
        Cell cell = row.getCell(idx);
        if (cell == null || cell.getCellType() == CellType.BLANK) return null;
        try {
            Date d = null;
            if (cell.getCellType() == CellType.NUMERIC) {
                d = DateUtil.getJavaDate(cell.getNumericCellValue());
            } else if (DateUtil.isCellDateFormatted(cell)) {
                d = cell.getDateCellValue();
            }
            if (d == null) return null;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            sdf.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            return Map.of("$date", sdf.format(d));
        } catch (Exception e) {
            return null;
        }
    }

    static String getCellString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: {
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                double d = cell.getNumericCellValue();
                if (d == Math.floor(d) && !Double.isInfinite(d) && Math.abs(d) < 1e15) {
                    return String.valueOf((long) d);
                }
                return String.valueOf(d);
            }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: {
                try { return cell.getStringCellValue(); }
                catch (Exception e) {
                    try {
                        double d = cell.getNumericCellValue();
                        if (d == Math.floor(d)) return String.valueOf((long) d);
                        return String.valueOf(d);
                    } catch (Exception e2) { return ""; }
                }
            }
            default: return "";
        }
    }

    // ====================
    // Tạo báo cáo Markdown
    // ====================
    static String buildReport(String excelPath, Sheet vatPhamSheet, VatPhamResult vpResult,
                               Sheet gdSheet, GiaoDichResult gdResult) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Báo Cáo Đọc Excel - Người Thứ 2 (An)\n\n");
        sb.append("**Tạo lúc:** ").append(new Date()).append("\n\n");
        sb.append("---\n\n");

        // 1. Đường dẫn
        sb.append("## 1. Đường Dẫn Excel Đã Đọc\n\n");
        // Không in đường dẫn có C:/Users/... - chỉ in tên file
        sb.append("```\n");
        sb.append("NoSQL_GameRPG_Collections.xlsx\n");
        sb.append("```\n\n");
        sb.append("> File được đọc trực tiếp bằng Apache POI 5.2.5. **Không chỉnh sửa workbook gốc.**\n\n");
        sb.append("---\n\n");

        // 2. Sheet vatpham
        sb.append("## 2. Sheet: `vatpham`\n\n");
        sb.append("### 2.1. Tổng Quan\n\n");
        sb.append("| Thông tin | Giá trị |\n|-----------|--------|\n");
        sb.append("| Tên sheet chính xác | `vatpham` |\n");
        sb.append("| Số dòng dữ liệu (không tính header) | **").append(vpResult.items.size()).append("** |\n");
        sb.append("| Số cột | ").append(vpResult.headers.size()).append(" |\n\n");

        sb.append("### 2.2. Tên Cột & Kiểu Dữ Liệu\n\n");
        sb.append("| STT | Tên Cột | Kiểu Dữ Liệu |\n|-----|---------|---------------|\n");
        int i = 1;
        for (String h : vpResult.headers) {
            sb.append("| ").append(i++).append(" | `").append(h).append("` | ").append(detectVatPhamType(h)).append(" |\n");
        }
        sb.append("\n");

        // Sample data
        sb.append("### 2.3. Hai Dòng Dữ Liệu Đầu\n\n");
        if (vpResult.items.size() > 0) {
            sb.append("**Dòng 1 (VP001):**\n```json\n").append(formatJson(vpResult.items.get(0))).append("\n```\n\n");
        }
        if (vpResult.items.size() > 1) {
            sb.append("**Dòng 2 (VP002):**\n```json\n").append(formatJson(vpResult.items.get(1))).append("\n```\n\n");
        }

        // Enum values
        sb.append("### 2.4. Giá Trị Enum Thực Tế Trong Excel\n\n");
        Set<String> loaiSet = new TreeSet<>(), doHiemSet = new TreeSet<>(), trangThaiSet = new TreeSet<>();
        for (Map<String, Object> item : vpResult.items) {
            if (item.get("loai") != null) loaiSet.add(String.valueOf(item.get("loai")));
            if (item.get("doHiem") != null) doHiemSet.add(String.valueOf(item.get("doHiem")));
            if (item.get("trangThai") != null) trangThaiSet.add(String.valueOf(item.get("trangThai")));
        }
        sb.append("| Field | Giá trị |\n|-------|--------|\n");
        sb.append("| `loai` | ").append(loaiSet).append(" |\n");
        sb.append("| `doHiem` | ").append(doHiemSet).append(" |\n");
        sb.append("| `trangThai` | ").append(trangThaiSet).append(" |\n\n");

        // Null counts
        sb.append("### 2.5. Cột Có Giá Trị Null\n\n");
        Map<String, Integer> nullCounts = new LinkedHashMap<>();
        for (String h : vpResult.headers) nullCounts.put(h, 0);
        for (Map<String, Object> item : vpResult.items) {
            for (String h : vpResult.headers) {
                if (item.get(h) == null) nullCounts.merge(h, 1, Integer::sum);
            }
        }
        sb.append("| Cột | Số dòng null |\n|-----|------|\n");
        boolean hasNull = false;
        for (Map.Entry<String, Integer> e : nullCounts.entrySet()) {
            if (e.getValue() > 0) {
                sb.append("| `").append(e.getKey()).append("` | ").append(e.getValue()).append(" |\n");
                hasNull = true;
            }
        }
        if (!hasNull) sb.append("| *(không có)* | 0 |\n");
        sb.append("\n");

        // Mã trùng
        sb.append("### 2.6. Mã Trùng\n\n");
        boolean hasDupVp = vpResult.errors.stream().anyMatch(e -> e.contains("maVatPham trùng"));
        sb.append(hasDupVp ? "> ⚠️ Có maVatPham trùng.\n\n" : "> ✅ Không có maVatPham trùng.\n\n");

        // Validation
        sb.append("### 2.7. Kết Quả Validation vatpham\n\n");
        if (vpResult.errors.isEmpty()) {
            sb.append("> ✅ Tất cả dữ liệu hợp lệ.\n\n");
        } else {
            for (String err : vpResult.errors) sb.append("- ").append(err).append("\n");
            sb.append("\n");
        }

        sb.append("---\n\n");

        // 3. Sheet giaodichvatpham
        sb.append("## 3. Sheet: `giaodichvatpham`\n\n");
        sb.append("### 3.1. Tổng Quan\n\n");
        sb.append("| Thông tin | Giá trị |\n|-----------|--------|\n");
        sb.append("| Tên sheet chính xác | `giaodichvatpham` |\n");
        sb.append("| Số dòng dữ liệu | **").append(gdResult.items.size()).append("** |\n");
        sb.append("| Số cột | ").append(gdResult.headers.size()).append(" |\n\n");

        sb.append("### 3.2. Tên Cột & Kiểu Dữ Liệu\n\n");
        sb.append("| STT | Tên Cột | Kiểu Dữ Liệu |\n|-----|---------|---------------|\n");
        i = 1;
        for (String h : gdResult.headers) {
            sb.append("| ").append(i++).append(" | `").append(h).append("` | ").append(detectGdType(h)).append(" |\n");
        }
        sb.append("\n");

        sb.append("### 3.3. Hai Dòng Dữ Liệu Đầu\n\n");
        if (gdResult.items.size() > 0) {
            sb.append("**Dòng 1:**\n```json\n").append(formatJson(gdResult.items.get(0))).append("\n```\n\n");
        }
        if (gdResult.items.size() > 1) {
            sb.append("**Dòng 2:**\n```json\n").append(formatJson(gdResult.items.get(1))).append("\n```\n\n");
        }

        // Enum giaodich
        sb.append("### 3.4. Giá Trị Enum Thực Tế\n\n");
        Set<String> loaiGdSet = new TreeSet<>(), trangThaiGdSet = new TreeSet<>();
        for (Map<String, Object> item : gdResult.items) {
            if (item.get("loaiGiaoDich") != null) loaiGdSet.add(String.valueOf(item.get("loaiGiaoDich")));
            if (item.get("trangThai") != null) trangThaiGdSet.add(String.valueOf(item.get("trangThai")));
        }
        sb.append("| Field | Giá trị |\n|-------|--------|\n");
        sb.append("| `loaiGiaoDich` | ").append(loaiGdSet).append(" |\n");
        sb.append("| `trangThai` | ").append(trangThaiGdSet).append(" |\n\n");

        // Mã trùng
        sb.append("### 3.5. Mã Trùng\n\n");
        boolean hasDupGd = gdResult.errors.stream().anyMatch(e -> e.contains("maGiaoDich trùng"));
        sb.append(hasDupGd ? "> ⚠️ Có maGiaoDich trùng.\n\n" : "> ✅ Không có maGiaoDich trùng.\n\n");

        // Validation
        sb.append("### 3.6. Kết Quả Validation giaodichvatpham\n\n");
        if (gdResult.errors.isEmpty()) {
            sb.append("> ✅ Tất cả dữ liệu hợp lệ.\n\n");
        } else {
            for (String err : gdResult.errors) sb.append("- ").append(err).append("\n");
            sb.append("\n");
        }

        sb.append("---\n\n");

        // 4. Quy tắc null
        sb.append("## 4. Quy Tắc Xử Lý Null & Định Dạng\n\n");
        sb.append("| Trường hợp | Xử lý |\n|------------|-------|\n");
        sb.append("| Field số rỗng trong Excel | `null` trong JSON (KHÔNG thay bằng 0) |\n");
        sb.append("| `classSuDung = ALL` hoặc rỗng | `[\"ALL\"]` |\n");
        sb.append("| `classSuDung` nhiều class ngăn cách `;` | Tách thành array |\n");
        sb.append("| `thoiGian` | MongoDB Extended JSON: `{\"$date\": \"YYYY-MM-DDTHH:mm:ss.SSSZ\"}` (UTC) |\n");
        sb.append("| `ghiChu` rỗng | `null` (không thêm nội dung giả) |\n\n");

        sb.append("---\n\n");
        sb.append("## 5. Xác Nhận Tuân Thủ\n\n");
        sb.append("- [x] Không chỉnh sửa file Excel gốc.\n");
        sb.append("- [x] Không tạo dữ liệu giả ngoài Excel.\n");
        sb.append("- [x] Không đổi tên field, không đổi giá trị loaiGiaoDich.\n");
        sb.append("- [x] Chỉ xử lý sheet `vatpham` và `giaodichvatpham`.\n");
        sb.append("- [x] Không tạo JSON cho taikhoan, nhanvat, classnhanvat, tuido.\n");

        return sb.toString();
    }

    static String detectVatPhamType(String col) {
        return switch (col) {
            case "maVatPham", "tenVatPham", "loai", "doHiem", "trangThai" -> "String";
            case "classSuDung" -> "Array<String>";
            case "giaBan", "tiLeRoi", "criticalRate" -> "Double (số thực)";
            case "levelYeuCau", "attack", "defense", "mana", "healHp" -> "Integer (nullable)";
            default -> "String";
        };
    }

    static String detectGdType(String col) {
        return switch (col) {
            case "maGiaoDich", "maTaiKhoan", "maVatPham", "loaiGiaoDich", "trangThai", "donViTien", "ghiChu" -> "String";
            case "soLuong" -> "Integer";
            case "soTien" -> "Double";
            case "thoiGian" -> "DateTime ($date UTC)";
            default -> "String";
        };
    }

    static String formatJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{\n");
        int j = 0;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            sb.append("  \"").append(e.getKey()).append("\": ");
            Object val = e.getValue();
            appendJsonValue(sb, val);
            if (j < map.size() - 1) sb.append(",");
            sb.append("\n");
            j++;
        }
        sb.append("}");
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    static void appendJsonValue(StringBuilder sb, Object val) {
        if (val == null) { sb.append("null"); }
        else if (val instanceof String) { sb.append("\"").append(val).append("\""); }
        else if (val instanceof List) {
            sb.append("[");
            List<?> list = (List<?>) val;
            for (int k = 0; k < list.size(); k++) {
                sb.append("\"").append(list.get(k)).append("\"");
                if (k < list.size() - 1) sb.append(", ");
            }
            sb.append("]");
        } else if (val instanceof Map) {
            Map<Object, Object> m = (Map<Object, Object>) val;
            sb.append("{");
            boolean first = true;
            for (Map.Entry<Object, Object> me : m.entrySet()) {
                if (!first) sb.append(", ");
                sb.append("\"").append(me.getKey()).append("\": \"").append(me.getValue()).append("\"");
                first = false;
            }
            sb.append("}");
        } else { sb.append(val); }
    }

    static class VatPhamResult {
        List<Map<String, Object>> items = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        boolean criticalErrors = false;
    }

    static class GiaoDichResult {
        List<Map<String, Object>> items = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        List<String> headers = new ArrayList<>();
        boolean criticalErrors = false;
    }
}
