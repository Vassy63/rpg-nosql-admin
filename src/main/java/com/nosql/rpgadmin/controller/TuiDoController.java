package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.TuiDoDto;
import com.nosql.rpgadmin.service.port.TuiDoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nosql.rpgadmin.service.port.NhanVatService;
import com.nosql.rpgadmin.service.port.VatPhamService;

import java.util.Optional;

/**
 * Controller cho quản lý túi đồ.
 */
@Controller
@RequestMapping("/admin/tuido")
public class TuiDoController {

    private final TuiDoService tuiDoService;
    private final NhanVatService nhanVatService;
    private final VatPhamService vatPhamService;

    public TuiDoController(TuiDoService tuiDoService, NhanVatService nhanVatService, VatPhamService vatPhamService) {
        this.tuiDoService = tuiDoService;
        this.nhanVatService = nhanVatService;
        this.vatPhamService = vatPhamService;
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
        
        // Add lists for dropdowns
        model.addAttribute("nhanVats", nhanVatService.findAll(0, 100, null, maTaiKhoan, null, null));
        model.addAttribute("vatPhams", vatPhamService.findAll());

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
            return "redirect:/admin/tuido/" + maTaiKhoan;
        }
        boolean success = tuiDoService.addItem(maTaiKhoan, maVatPham, soLuong);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã thêm vật phẩm thành công.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể thêm vật phẩm.");
        }
        return "redirect:/admin/tuido/" + maTaiKhoan;
    }

    @PostMapping("/{maTaiKhoan}/update-quantity")
    public String updateQuantity(@PathVariable String maTaiKhoan,
                                 @RequestParam String maVatPham,
                                 @RequestParam Integer soLuong,
                                 RedirectAttributes redirectAttributes) {
        if (!tuiDoService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể cập nhật số lượng.");
            return "redirect:/admin/tuido/" + maTaiKhoan;
        }
        boolean success = tuiDoService.updateItemQuantity(maTaiKhoan, maVatPham, soLuong);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật số lượng thành công.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể cập nhật số lượng.");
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
            return "redirect:/admin/tuido/" + maTaiKhoan;
        }
        boolean success = tuiDoService.equipItem(maTaiKhoan, maVatPham, maNhanVat);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã trang bị vật phẩm.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể trang bị vật phẩm.");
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
            return "redirect:/admin/tuido/" + maTaiKhoan;
        }
        boolean success = tuiDoService.unequipItem(maTaiKhoan, maVatPham);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã gỡ trang bị vật phẩm.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể gỡ trang bị.");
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
            return "redirect:/admin/tuido/" + maTaiKhoan;
        }
        boolean success = tuiDoService.removeItem(maTaiKhoan, maVatPham);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã xóa vật phẩm.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể xóa vật phẩm.");
        }
        return "redirect:/admin/tuido/" + maTaiKhoan;
    }
}
