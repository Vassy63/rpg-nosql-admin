package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.TuiDoDto;
import com.nosql.rpgadmin.service.port.TuiDoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Controller cho quản lý túi đồ.
 */
@Controller
@RequestMapping("/admin/tuido")
public class TuiDoController {

    private final TuiDoService tuiDoService;

    public TuiDoController(TuiDoService tuiDoService) {
        this.tuiDoService = tuiDoService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("dbAvailable", tuiDoService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Quản lý Túi đồ");
        model.addAttribute("activePage", "tuido");
        return "tuido/list";
    }

    @GetMapping("/{maTaiKhoan}")
    public String detail(@PathVariable String maTaiKhoan, Model model) {
        Optional<TuiDoDto> tuiDo = tuiDoService.findByMaTaiKhoan(maTaiKhoan);
        model.addAttribute("tuiDo", tuiDo.orElse(null));
        model.addAttribute("maTaiKhoan", maTaiKhoan);
        model.addAttribute("dbAvailable", tuiDoService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Túi đồ: " + maTaiKhoan);
        model.addAttribute("activePage", "tuido");
        return "tuido/detail";
    }

    @PostMapping("/{maTaiKhoan}/items")
    public String addItem(@PathVariable String maTaiKhoan,
                          @RequestParam String maVatPham,
                          @RequestParam Integer soLuong,
                          RedirectAttributes redirectAttributes) {
        if (!tuiDoService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể thêm vật phẩm.");
        }
        return "redirect:/admin/tuido/" + maTaiKhoan;
    }

    @PostMapping("/{maTaiKhoan}/equip")
    public String equip(@PathVariable String maTaiKhoan,
                        @RequestParam String maVatPham,
                        @RequestParam String maNhanVat,
                        RedirectAttributes redirectAttributes) {
        if (!tuiDoService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể trang bị vật phẩm.");
        }
        return "redirect:/admin/tuido/" + maTaiKhoan;
    }

    @PostMapping("/{maTaiKhoan}/unequip")
    public String unequip(@PathVariable String maTaiKhoan,
                          @RequestParam String maVatPham,
                          RedirectAttributes redirectAttributes) {
        if (!tuiDoService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể gỡ trang bị.");
        }
        return "redirect:/admin/tuido/" + maTaiKhoan;
    }

    @PostMapping("/{maTaiKhoan}/remove")
    public String remove(@PathVariable String maTaiKhoan,
                         @RequestParam String maVatPham,
                         RedirectAttributes redirectAttributes) {
        if (!tuiDoService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể xóa vật phẩm.");
        }
        return "redirect:/admin/tuido/" + maTaiKhoan;
    }
}
