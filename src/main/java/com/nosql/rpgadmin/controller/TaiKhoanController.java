package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.TaiKhoanDto;
import com.nosql.rpgadmin.service.port.TaiKhoanService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controller cho quản lý tài khoản.
 * Chỉ gọi qua TaiKhoanService interface.
 */
@Controller
@RequestMapping("/admin/taikhoan")
public class TaiKhoanController {

    private final TaiKhoanService taiKhoanService;

    public TaiKhoanController(TaiKhoanService taiKhoanService) {
        this.taiKhoanService = taiKhoanService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String search,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(defaultValue = "ngayTao") String sortBy) {
        List<TaiKhoanDto> taiKhoans = taiKhoanService.findAll(page, size, search, trangThai, sortBy);
        model.addAttribute("taiKhoans", taiKhoans);
        model.addAttribute("dbAvailable", taiKhoanService.isDatabaseAvailable());
        model.addAttribute("search", search);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("total", taiKhoanService.count());
        model.addAttribute("pageTitle", "Quản lý Tài khoản");
        model.addAttribute("activePage", "taikhoan");
        return "taikhoan/list";
    }

    @GetMapping("/{maTaiKhoan}")
    public String detail(@PathVariable String maTaiKhoan, Model model) {
        Optional<TaiKhoanDto> taiKhoan = taiKhoanService.findByMaTaiKhoan(maTaiKhoan);
        if (taiKhoan.isEmpty()) {
            return "redirect:/admin/taikhoan";
        }
        model.addAttribute("taiKhoan", taiKhoan.get());
        model.addAttribute("dbAvailable", taiKhoanService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Chi tiết Tài khoản");
        model.addAttribute("activePage", "taikhoan");
        return "taikhoan/detail";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("taiKhoan", new TaiKhoanDto());
        model.addAttribute("dbAvailable", taiKhoanService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Thêm Tài khoản");
        model.addAttribute("activePage", "taikhoan");
        return "taikhoan/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("taiKhoan") TaiKhoanDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!taiKhoanService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể lưu tài khoản.");
            return "redirect:/admin/taikhoan";
        }
        if (result.hasErrors()) {
            model.addAttribute("dbAvailable", taiKhoanService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Thêm Tài khoản");
            model.addAttribute("activePage", "taikhoan");
            return "taikhoan/form";
        }
        Optional<TaiKhoanDto> saved = taiKhoanService.save(dto);
        if (saved.isPresent()) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã thêm tài khoản thành công.");
            return "redirect:/admin/taikhoan/" + saved.get().getMaTaiKhoan();
        }
        redirectAttributes.addFlashAttribute("errorMsg", "Không thể lưu tài khoản. Vui lòng thử lại.");
        return "redirect:/admin/taikhoan";
    }

    @GetMapping("/{maTaiKhoan}/edit")
    public String editForm(@PathVariable String maTaiKhoan, Model model) {
        Optional<TaiKhoanDto> taiKhoan = taiKhoanService.findByMaTaiKhoan(maTaiKhoan);
        if (taiKhoan.isEmpty()) {
            return "redirect:/admin/taikhoan";
        }
        model.addAttribute("taiKhoan", taiKhoan.get());
        model.addAttribute("dbAvailable", taiKhoanService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Sửa Tài khoản");
        model.addAttribute("activePage", "taikhoan");
        return "taikhoan/form";
    }

    @PostMapping("/{maTaiKhoan}")
    public String update(@PathVariable String maTaiKhoan,
                         @Valid @ModelAttribute("taiKhoan") TaiKhoanDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!taiKhoanService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể cập nhật tài khoản.");
            return "redirect:/admin/taikhoan";
        }
        if (result.hasErrors()) {
            model.addAttribute("dbAvailable", taiKhoanService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Sửa Tài khoản");
            model.addAttribute("activePage", "taikhoan");
            return "taikhoan/form";
        }
        taiKhoanService.update(maTaiKhoan, dto);
        redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật tài khoản.");
        return "redirect:/admin/taikhoan/" + maTaiKhoan;
    }

    @PostMapping("/{maTaiKhoan}/status")
    public String changeStatus(@PathVariable String maTaiKhoan,
                               @RequestParam String trangThai,
                               RedirectAttributes redirectAttributes) {
        if (!taiKhoanService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể thay đổi trạng thái.");
            return "redirect:/admin/taikhoan";
        }
        boolean success = taiKhoanService.changeStatus(maTaiKhoan, trangThai);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật trạng thái tài khoản.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể cập nhật trạng thái.");
        }
        return "redirect:/admin/taikhoan/" + maTaiKhoan;
    }

    @PostMapping("/{maTaiKhoan}/password")
    public String updatePassword(@PathVariable String maTaiKhoan,
                                 @RequestParam String newPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!taiKhoanService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể đổi mật khẩu.");
            return "redirect:/admin/taikhoan/" + maTaiKhoan;
        }
        boolean success = taiKhoanService.updatePassword(maTaiKhoan, newPassword);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã đổi mật khẩu tài khoản thành công.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể đổi mật khẩu.");
        }
        return "redirect:/admin/taikhoan/" + maTaiKhoan;
    }
}
