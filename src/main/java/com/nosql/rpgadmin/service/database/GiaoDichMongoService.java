package com.nosql.rpgadmin.service.database;

import com.nosql.rpgadmin.domain.mongodb.GiaoDichVatPham;
import com.nosql.rpgadmin.dto.GiaoDichVatPhamDto;
import com.nosql.rpgadmin.repository.mongodb.GiaoDichVatPhamRepository;
import com.nosql.rpgadmin.service.port.GiaoDichService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

/**
 * MongoDB implementation của GiaoDichService.
 * Chỉ active ở profile "docker".
 * Không có chức năng xóa lịch sử giao dịch.
 * Không tạo dữ liệu giả.
 */
@Slf4j
@Service
@Profile("docker")
public class GiaoDichMongoService implements GiaoDichService {

    private final GiaoDichVatPhamRepository giaoDichRepository;
    private final MongoTemplate mongoTemplate;

    public GiaoDichMongoService(GiaoDichVatPhamRepository giaoDichRepository, MongoTemplate mongoTemplate) {
        this.giaoDichRepository = giaoDichRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<GiaoDichVatPhamDto> findAll(int page, int size, String search,
                                             String maTaiKhoan, String maVatPham,
                                             String loaiGiaoDich, String trangThai,
                                             LocalDate tuNgay, LocalDate denNgay) {
        try {
            Query query = buildQuery(search, maTaiKhoan, maVatPham, loaiGiaoDich, trangThai, tuNgay, denNgay);
            // Sắp xếp mới nhất trước
            query.with(Sort.by(Sort.Direction.DESC, "thoiGian"));
            long skip = (long) page * size;
            query.skip(skip).limit(size);

            List<GiaoDichVatPham> result = mongoTemplate.find(query, GiaoDichVatPham.class);
            return result.stream().map(this::toDto).collect(Collectors.toList());
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database tìm kiếm giao dịch", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database tìm giao dịch", e);
        } catch (Exception e) {
            log.error("Lỗi tìm kiếm giao dịch", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<GiaoDichVatPhamDto> findByMaGiaoDich(String maGiaoDich) {
        try {
            return giaoDichRepository.findByMaGiaoDich(maGiaoDich).map(this::toDto);
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database tìm giao dịch theo mã: {}", maGiaoDich, e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database tìm giao dịch theo mã", e);
        } catch (Exception e) {
            log.error("Lỗi tìm giao dịch theo mã: {}", maGiaoDich, e);
            return Optional.empty();
        }
    }

    @Override
    public long count() {
        try {
            return giaoDichRepository.count();
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đếm giao dịch", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đếm giao dịch", e);
        } catch (Exception e) {
            log.error("Lỗi đếm giao dịch", e);
            return 0L;
        }
    }

    @Override
    public long countWithFilter(String search, String maTaiKhoan, String maVatPham,
                              String loaiGiaoDich, String trangThai,
                              LocalDate tuNgay, LocalDate denNgay) {
        try {
            Query query = buildQuery(search, maTaiKhoan, maVatPham, loaiGiaoDich, trangThai, tuNgay, denNgay);
            return mongoTemplate.count(query, GiaoDichVatPham.class);
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đếm giao dịch với filter", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đếm filter", e);
        } catch (Exception e) {
            log.error("Lỗi đếm giao dịch với filter", e);
            return 0L;
        }
    }

    @Override
    public boolean isDatabaseAvailable() {
        try {
            mongoTemplate.getDb().runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Map<String, Long> countByLoaiGiaoDich() {
        try {
            Map<String, Long> result = new LinkedHashMap<>();
            for (String loai : List.of("purchase", "sell", "trade", "reward", "gift")) {
                result.put(loai, giaoDichRepository.countByLoaiGiaoDich(loai));
            }
            return result;
        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database đếm theo loại giao dịch", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database đếm loại giao dịch", e);
        } catch (Exception e) {
            log.error("Lỗi đếm theo loại giao dịch", e);
            return Collections.emptyMap();
        }
    }

    @Override
    public List<com.nosql.rpgadmin.dto.PopularItemDto> getTopItemsInGiaoDich(int limit) {
        try {
            // Gom nhóm để lấy số lần xuất hiện và tổng số lượng
            Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("maVatPham")
                    .count().as("soLanXuatHien")
                    .sum("soLuong").as("tongSoLuong"),
                Aggregation.sort(Sort.Direction.DESC, "soLanXuatHien")
                    .and(Sort.Direction.DESC, "tongSoLuong")
                    .and(Sort.Direction.ASC, "_id"),
                Aggregation.limit(limit)
            );

            AggregationResults<org.bson.Document> results = mongoTemplate.aggregate(aggregation, "giaodichvatpham", org.bson.Document.class);
            List<org.bson.Document> mappedResults = results.getMappedResults();
            
            if (mappedResults.isEmpty()) {
                return Collections.emptyList();
            }

            // Thu thập maVatPham để batch query tên
            List<String> maVatPhamList = mappedResults.stream()
                .map(doc -> doc.getString("_id"))
                .collect(Collectors.toList());

            // Query tên một lần
            Query vatPhamQuery = new Query(Criteria.where("maVatPham").in(maVatPhamList));
            vatPhamQuery.fields().include("maVatPham", "tenVatPham");
            List<org.bson.Document> vatPhams = mongoTemplate.find(vatPhamQuery, org.bson.Document.class, "vatpham");
            Map<String, String> tenVatPhamMap = vatPhams.stream()
                .collect(Collectors.toMap(
                    doc -> doc.getString("maVatPham"),
                    doc -> doc.getString("tenVatPham"),
                    (a, b) -> a
                ));

            // Ghép kết quả
            return mappedResults.stream().map(doc -> {
                String maVatPham = doc.getString("_id");
                String tenVatPham = tenVatPhamMap.getOrDefault(maVatPham, "Không xác định");
                long soLan = doc.getInteger("soLanXuatHien", 0);
                long tongSL = doc.getInteger("tongSoLuong", 0);
                return new com.nosql.rpgadmin.dto.PopularItemDto(maVatPham, tenVatPham, soLan, tongSL);
            }).collect(Collectors.toList());

        } catch (org.springframework.dao.DataAccessException | com.mongodb.MongoException e) {
            log.error("Lỗi database lấy top vật phẩm phổ biến", e);
            throw new com.nosql.rpgadmin.exception.DatabaseAccessException("Lỗi kết nối database lấy top vật phẩm", e);
        } catch (Exception e) {
            log.error("Lỗi lấy top vật phẩm phổ biến", e);
            return Collections.emptyList();
        }
    }

    // =======================

    // Private helpers
    // =======================
    private Query buildQuery(String search, String maTaiKhoan, String maVatPham,
                              String loaiGiaoDich, String trangThai,
                              LocalDate tuNgay, LocalDate denNgay) {
        Criteria criteria = new Criteria();
        List<Criteria> criteriaList = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            String safeSearch = java.util.regex.Pattern.quote(search.trim());
            criteriaList.add(Criteria.where("maGiaoDich").regex(safeSearch, "i"));
        }
        if (maTaiKhoan != null && !maTaiKhoan.isBlank()) {
            criteriaList.add(Criteria.where("maTaiKhoan").is(maTaiKhoan));
        }
        if (maVatPham != null && !maVatPham.isBlank()) {
            criteriaList.add(Criteria.where("maVatPham").is(maVatPham));
        }
        if (loaiGiaoDich != null && !loaiGiaoDich.isBlank()) {
            criteriaList.add(Criteria.where("loaiGiaoDich").is(loaiGiaoDich));
        }
        if (trangThai != null && !trangThai.isBlank()) {
            criteriaList.add(Criteria.where("trangThai").is(trangThai));
        }
        if (tuNgay != null || denNgay != null) {
            Criteria timeCriteria = Criteria.where("thoiGian");
            if (tuNgay != null) {
                timeCriteria = timeCriteria.gte(tuNgay.atStartOfDay().toInstant(ZoneOffset.UTC));
            }
            if (denNgay != null) {
                timeCriteria = timeCriteria.lt(denNgay.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));
            }
            criteriaList.add(timeCriteria);
        }

        if (!criteriaList.isEmpty()) {
            criteria = criteria.andOperator(criteriaList.toArray(new Criteria[0]));
        }

        return new Query(criteria);
    }

    /** Chuyển Domain → DTO với loaiGiaoDichVi tiếng Việt */
    private GiaoDichVatPhamDto toDto(GiaoDichVatPham entity) {
        return GiaoDichVatPhamDto.builder()
                .id(entity.getId())
                .maGiaoDich(entity.getMaGiaoDich())
                .maTaiKhoan(entity.getMaTaiKhoan())
                .maVatPham(entity.getMaVatPham())
                .loaiGiaoDich(entity.getLoaiGiaoDich())
                .loaiGiaoDichVi(translateLoai(entity.getLoaiGiaoDich()))
                .soLuong(entity.getSoLuong())
                .soTien(entity.getSoTien())
                .donViTien(entity.getDonViTien())
                .trangThai(entity.getTrangThai())
                .thoiGian(entity.getThoiGian())
                .ghiChu(entity.getGhiChu())
                .build();
    }

    private String translateLoai(String loai) {
        if (loai == null) return "";
        return switch (loai) {
            case "purchase" -> "Mua";
            case "sell" -> "Bán";
            case "trade" -> "Trao đổi";
            case "reward" -> "Phần thưởng";
            case "gift" -> "Tặng";
            default -> loai;
        };
    }
}
