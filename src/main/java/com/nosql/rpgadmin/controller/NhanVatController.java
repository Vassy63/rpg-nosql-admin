package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.NhanVatDto;
import com.nosql.rpgadmin.service.port.ClassNhanVatService;
import com.nosql.rpgadmin.service.port.NhanVatService;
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
 * Controller cho quản lý nhân vật.
 */
@Controller
@RequestMapping("/admin/nhanvat")
public class NhanVatController {

    private final NhanVatService nhanVatService;
    private final TaiKhoanService taiKhoanService;
    private final ClassNhanVatService classNhanVatService;

    public NhanVatController(NhanVatService nhanVatService,
                              TaiKhoanService taiKhoanService,
                              ClassNhanVatService classNhanVatService) {
        this.nhanVatService = nhanVatService;
        this.taiKhoanService = taiKhoanService;
        this.classNhanVatService = classNhanVatService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String search,
                       @RequestParam(required = false) String maTaiKhoan,
                       @RequestParam(required = false) String maClass,
                       @RequestParam(required = false) String trangThai) {
        List<NhanVatDto> nhanVats = nhanVatService.findAll(page, size, search, maTaiKhoan, maClass, trangThai);
        model.addAttribute("nhanVats", nhanVats);
        model.addAttribute("classes", classNhanVatService.findAll());
        model.addAttribute("dbAvailable", nhanVatService.isDatabaseAvailable());
        model.addAttribute("search", search);
        model.addAttribute("maTaiKhoan", maTaiKhoan);
        model.addAttribute("maClass", maClass);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("total", nhanVatService.count());
        model.addAttribute("pageTitle", "Quản lý Nhân vật");
        model.addAttribute("activePage", "nhanvat");
        return "nhanvat/list";
    }

    @GetMapping("/{maNhanVat}")
    public String detail(@PathVariable String maNhanVat, Model model) {
        Optional<NhanVatDto> nhanVat = nhanVatService.findByMaNhanVat(maNhanVat);
        if (nhanVat.isEmpty()) {
            return "redirect:/admin/nhanvat";
        }
        model.addAttribute("nhanVat", nhanVat.get());
        model.addAttribute("dbAvailable", nhanVatService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Chi tiết Nhân vật");
        model.addAttribute("activePage", "nhanvat");
        return "nhanvat/detail";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("nhanVat", new NhanVatDto());
        model.addAttribute("classes", classNhanVatService.findAll());
        model.addAttribute("dbAvailable", nhanVatService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Thêm Nhân vật");
        model.addAttribute("activePage", "nhanvat");
        return "nhanvat/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("nhanVat") NhanVatDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!nhanVatService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể lưu nhân vật.");
            return "redirect:/admin/nhanvat";
        }
        if (result.hasErrors()) {
            model.addAttribute("classes", classNhanVatService.findAll());
            model.addAttribute("dbAvailable", nhanVatService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Thêm Nhân vật");
            model.addAttribute("activePage", "nhanvat");
            return "nhanvat/form";
        }
        // Kiểm tra giới hạn 2 nhân vật
        long soNhanVat = nhanVatService.countByMaTaiKhoan(dto.getMaTaiKhoan());
        if (soNhanVat >= 2) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Tài khoản này đã đạt giới hạn 2 nhân vật.");
            return "redirect:/admin/nhanvat";
        }
        nhanVatService.save(dto);
        redirectAttributes.addFlashAttribute("successMsg", "Đã thêm nhân vật thành công.");
        return "redirect:/admin/nhanvat";
    }

    @GetMapping("/{maNhanVat}/edit")
    public String editForm(@PathVariable String maNhanVat, Model model) {
        Optional<NhanVatDto> nhanVat = nhanVatService.findByMaNhanVat(maNhanVat);
        if (nhanVat.isEmpty()) {
            return "redirect:/admin/nhanvat";
        }
        model.addAttribute("nhanVat", nhanVat.get());
        model.addAttribute("classes", classNhanVatService.findAll());
        model.addAttribute("dbAvailable", nhanVatService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Sửa Nhân vật");
        model.addAttribute("activePage", "nhanvat");
        return "nhanvat/form";
    }

    @PostMapping("/{maNhanVat}")
    public String update(@PathVariable String maNhanVat,
                         @Valid @ModelAttribute("nhanVat") NhanVatDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!nhanVatService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể cập nhật nhân vật.");
            return "redirect:/admin/nhanvat";
        }
        if (result.hasErrors()) {
            model.addAttribute("classes", classNhanVatService.findAll());
            model.addAttribute("dbAvailable", nhanVatService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Sửa Nhân vật");
            model.addAttribute("activePage", "nhanvat");
            return "nhanvat/form";
        }
        nhanVatService.update(maNhanVat, dto);
        redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật nhân vật.");
        return "redirect:/admin/nhanvat/" + maNhanVat;
    }
}
