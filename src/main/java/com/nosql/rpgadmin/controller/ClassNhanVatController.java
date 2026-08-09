package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.dto.ClassNhanVatDto;
import com.nosql.rpgadmin.service.port.ClassNhanVatService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controller cho quản lý class nhân vật.
 */
@Controller
@RequestMapping("/admin/classes")
public class ClassNhanVatController {

    private final ClassNhanVatService classNhanVatService;

    public ClassNhanVatController(ClassNhanVatService classNhanVatService) {
        this.classNhanVatService = classNhanVatService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String trangThai) {
        List<ClassNhanVatDto> classes = classNhanVatService.findAll(page, size, trangThai);
        model.addAttribute("classes", classes);
        model.addAttribute("dbAvailable", classNhanVatService.isDatabaseAvailable());
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("total", classNhanVatService.count());
        model.addAttribute("pageTitle", "Quản lý Class Nhân vật");
        model.addAttribute("activePage", "classes");
        return "classnhanvat/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("classDto", new ClassNhanVatDto());
        model.addAttribute("dbAvailable", classNhanVatService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Thêm Class");
        model.addAttribute("activePage", "classes");
        return "classnhanvat/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("classDto") ClassNhanVatDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!classNhanVatService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể lưu class.");
            return "redirect:/admin/classes";
        }
        if (result.hasErrors()) {
            model.addAttribute("dbAvailable", classNhanVatService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Thêm Class");
            model.addAttribute("activePage", "classes");
            return "classnhanvat/form";
        }
        classNhanVatService.save(dto);
        redirectAttributes.addFlashAttribute("successMsg", "Đã thêm class thành công.");
        return "redirect:/admin/classes";
    }

    @GetMapping("/{maClass}/edit")
    public String editForm(@PathVariable String maClass, Model model) {
        Optional<ClassNhanVatDto> classDto = classNhanVatService.findByMaClass(maClass);
        if (classDto.isEmpty()) {
            return "redirect:/admin/classes";
        }
        model.addAttribute("classDto", classDto.get());
        model.addAttribute("dbAvailable", classNhanVatService.isDatabaseAvailable());
        model.addAttribute("pageTitle", "Sửa Class");
        model.addAttribute("activePage", "classes");
        return "classnhanvat/form";
    }

    @PostMapping("/{maClass}")
    public String update(@PathVariable String maClass,
                         @Valid @ModelAttribute("classDto") ClassNhanVatDto dto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!classNhanVatService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối cơ sở dữ liệu. Không thể cập nhật class.");
            return "redirect:/admin/classes";
        }
        if (result.hasErrors()) {
            model.addAttribute("dbAvailable", classNhanVatService.isDatabaseAvailable());
            model.addAttribute("pageTitle", "Sửa Class");
            model.addAttribute("activePage", "classes");
            return "classnhanvat/form";
        }
        classNhanVatService.update(maClass, dto);
        redirectAttributes.addFlashAttribute("successMsg", "Đã cập nhật class.");
        return "redirect:/admin/classes";
    }
}
