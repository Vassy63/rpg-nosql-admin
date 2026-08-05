package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.GiaoDichVatPhamDto;
import com.nosql.rpgadmin.service.port.GiaoDichService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Controller cho quản lý giao dịch vật phẩm.
 */
@Controller
@RequestMapping("/admin/giaodich")
public class GiaoDichController {

    private final GiaoDichService giaoDichService;

    public GiaoDichController(GiaoDichService giaoDichService) {
        this.giaoDichService = giaoDichService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String search,
                       @RequestParam(required = false) String maTaiKhoan,
                       @RequestParam(required = false) String maVatPham,
                       @RequestParam(required = false) String loaiGiaoDich,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        List<GiaoDichVatPhamDto> giaoDichs = giaoDichService.findAll(
                page, size, search, maTaiKhoan, maVatPham, loaiGiaoDich, trangThai, tuNgay, denNgay);
                
        long total = giaoDichService.isDatabaseAvailable() ? giaoDichService.countWithFilter(search, maTaiKhoan, maVatPham, loaiGiaoDich, trangThai, tuNgay, denNgay) : 0L;
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;

        model.addAttribute("giaoDichs", giaoDichs);
        model.addAttribute("dbAvailable", giaoDichService.isDatabaseAvailable());
        model.addAttribute("search", search);
        model.addAttribute("maTaiKhoan", maTaiKhoan);
        model.addAttribute("maVatPham", maVatPham);
        model.addAttribute("loaiGiaoDich", loaiGiaoDich);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("total", total);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageTitle", "Quản lý Giao dịch");
        model.addAttribute("activePage", "giaodich");
        return "giaodich/list";
    }

    @GetMapping("/{maGiaoDich}")
    public String detail(@PathVariable String maGiaoDich, Model model) {
        Optional<GiaoDichVatPhamDto> giaoDich = giaoDichService.findByMaGiaoDich(maGiaoDich);
        if (giaoDich.isEmpty()) {
            return "redirect:/admin/giaodich";
        }
        model.addAttribute("giaoDich", giaoDich.get());
        model.addAttribute("dbAvailable", giaoDichService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Chi tiết Giao dịch");
        model.addAttribute("activePage", "giaodich");
        return "giaodich/detail";
    }
}
