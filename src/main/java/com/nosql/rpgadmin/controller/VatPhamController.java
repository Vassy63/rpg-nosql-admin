package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.VatPhamDto;
import com.nosql.rpgadmin.service.port.VatPhamService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controller cho quản lý vật phẩm.
 * Chỉ gọi VatPhamService, không gọi repository trực tiếp.
 * Controller không thay đổi khi chuyển profile.
 */
@Controller
@RequestMapping("/admin/vatpham")
public class VatPhamController {

    private final VatPhamService vatPhamService;

    public VatPhamController(VatPhamService vatPhamService) {
        this.vatPhamService = vatPhamService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String search,
                       @RequestParam(required = false) String loai,
                       @RequestParam(required = false) String doHiem,
                       @RequestParam(required = false) String maClass,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(defaultValue = "table") String viewMode) {

        boolean dbAvailable = vatPhamService.isDatabaseAvailable();
        List<VatPhamDto> vatPhams = vatPhamService.findAll(page, size, search, loai, doHiem, maClass, trangThai);
        long total = dbAvailable ? vatPhamService.countWithFilter(search, loai, doHiem, maClass, trangThai) : 0L;
        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;

        model.addAttribute("vatPhams", vatPhams);
        model.addAttribute("dbAvailable", dbAvailable);
        model.addAttribute("search", search);
        model.addAttribute("loai", loai);
        model.addAttribute("doHiem", doHiem);
        model.addAttribute("maClass", maClass);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("viewMode", viewMode);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("total", total);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageTitle", "Quản lý Vật phẩm");
        model.addAttribute("activePage", "vatpham");
        return "vatpham/list";
    }

    @GetMapping("/{maVatPham}")
    public String detail(@PathVariable String maVatPham, Model model) {
        Optional<VatPhamDto> vatPham = vatPhamService.findByMaVatPham(maVatPham);
        if (vatPham.isEmpty()) {
            return "redirect:/admin/vatpham";
        }
        model.addAttribute("vatPham", vatPham.get());
        model.addAttribute("dbAvailable", vatPhamService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Chi tiết Vật phẩm - " + maVatPham);
        model.addAttribute("activePage", "vatpham");
        return "vatpham/detail";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("vatPham", new VatPhamDto());
        model.addAttribute("dbAvailable", vatPhamService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Thêm Vật phẩm");
        model.addAttribute("activePage", "vatpham");
        return "vatpham/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("vatPham") VatPhamDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!vatPhamService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể lưu vật phẩm.");
            return "redirect:/admin/vatpham";
        }
        // Kiểm tra mã trùng
        if (dto.getMaVatPham() != null && !dto.getMaVatPham().isBlank()
                && vatPhamService.existsByMaVatPham(dto.getMaVatPham())) {
            result.rejectValue("maVatPham", "duplicate", "Mã vật phẩm đã tồn tại");
        }
        if (result.hasErrors()) {
            model.addAttribute("dbAvailable", vatPhamService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Thêm Vật phẩm");
            model.addAttribute("activePage", "vatpham");
            return "vatpham/form";
        }
        Optional<VatPhamDto> saved = vatPhamService.save(dto);
        if (saved.isPresent()) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã thêm vật phẩm thành công.");
            return "redirect:/admin/vatpham/" + saved.get().getMaVatPham();
        } else {
            model.addAttribute("errorMsg", "Không thể thêm vật phẩm. Kiểm tra dữ liệu đầu vào.");
            model.addAttribute("dbAvailable", vatPhamService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Thêm Vật phẩm");
            model.addAttribute("activePage", "vatpham");
            return "vatpham/form";
        }
    }

    @GetMapping("/{maVatPham}/edit")
    public String editForm(@PathVariable String maVatPham, Model model) {
        Optional<VatPhamDto> vatPham = vatPhamService.findByMaVatPham(maVatPham);
        if (vatPham.isEmpty()) {
            return "redirect:/admin/vatpham";
        }
        model.addAttribute("vatPham", vatPham.get());
        model.addAttribute("dbAvailable", vatPhamService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Sửa Vật phẩm - " + maVatPham);
        model.addAttribute("activePage", "vatpham");
        return "vatpham/form";
    }

    @PostMapping("/{maVatPham}")
    public String update(@PathVariable String maVatPham,
                         @Valid @ModelAttribute("vatPham") VatPhamDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!vatPhamService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể cập nhật vật phẩm.");
            return "redirect:/admin/vatpham";
        }
        if (result.hasErrors()) {
            model.addAttribute("dbAvailable", vatPhamService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Sửa Vật phẩm");
            model.addAttribute("activePage", "vatpham");
            return "vatpham/form";
        }
        Optional<VatPhamDto> updated = vatPhamService.update(maVatPham, dto);
        if (updated.isPresent()) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật vật phẩm thành công.");
            return "redirect:/admin/vatpham/" + maVatPham;
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể cập nhật vật phẩm.");
            return "redirect:/admin/vatpham/" + maVatPham;
        }
    }

    /**
     * Chuyển trạng thái vật phẩm: active/inactive/locked.
     */
    @PostMapping("/{maVatPham}/status")
    public String changeStatus(@PathVariable String maVatPham,
                                @RequestParam String newStatus,
                                RedirectAttributes redirectAttributes) {
        if (!vatPhamService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu.");
            return "redirect:/admin/vatpham/" + maVatPham;
        }
        Optional<VatPhamDto> updated = vatPhamService.changeStatus(maVatPham, newStatus);
        if (updated.isPresent()) {
            redirectAttributes.addFlashAttribute("successMsg",
                    "Đã chuyển trạng thái vật phẩm sang: " + newStatus);
        } else {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Không thể chuyển trạng thái. Kiểm tra lại vật phẩm.");
        }
        return "redirect:/admin/vatpham/" + maVatPham;
    }
}
