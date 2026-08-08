package com.nosql.rpgadmin.controller;

import com.nosql.rpgadmin.service.port.HotItemCacheService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller cho cache vật phẩm hot trên Redis.
 */
@Controller
@RequestMapping("/admin/cache")
public class CacheController {

    private final HotItemCacheService hotItemCacheService;

    public CacheController(HotItemCacheService hotItemCacheService) {
        this.hotItemCacheService = hotItemCacheService;
    }

    @GetMapping("/hot-items")
    public String hotItems(Model model) {
        boolean dbAvailable = hotItemCacheService.isDatabaseAvailable();
        model.addAttribute("dbAvailable", dbAvailable);
        if (dbAvailable) {
            model.addAttribute("hotItems", hotItemCacheService.getHotItems());
        }
        model.addAttribute("pageTitle", "Cache Vật phẩm Hot");
        model.addAttribute("activePage", "cache");
        return "cache/hot-items";
    }

    @PostMapping("/hot-items/clear")
    public String clearCache(RedirectAttributes redirectAttributes) {
        if (!hotItemCacheService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối Redis. Không thể xóa cache.");
            return "redirect:/admin/cache/hot-items";
        }
        boolean result = hotItemCacheService.clearCache();
        if (result) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã xóa cache.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Xóa cache thất bại.");
        }
        return "redirect:/admin/cache/hot-items";
    }

    @PostMapping("/hot-items/rebuild")
    public String rebuildCache(RedirectAttributes redirectAttributes) {
        if (!hotItemCacheService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối Redis hoặc MongoDB. Không thể tạo lại cache.");
            return "redirect:/admin/cache/hot-items";
        }
        boolean result = hotItemCacheService.rebuildCacheFromMongo();
        if (result) {
            redirectAttributes.addFlashAttribute("successMsg", "Đã tạo lại cache từ MongoDB.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Tạo lại cache thất bại do lỗi MongoDB hoặc Redis.");
        }
        return "redirect:/admin/cache/hot-items";
    }
}
