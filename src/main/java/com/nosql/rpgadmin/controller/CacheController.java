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
        model.addAttribute("hotItems", hotItemCacheService.getHotItems());
        model.addAttribute("dbAvailable", hotItemCacheService.isDatabaseAvailable());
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
        hotItemCacheService.clearCache();
        redirectAttributes.addFlashAttribute("successMsg", "Đã xóa cache.");
        return "redirect:/admin/cache/hot-items";
    }

    @PostMapping("/hot-items/rebuild")
    public String rebuildCache(RedirectAttributes redirectAttributes) {
        if (!hotItemCacheService.isDatabaseAvailable()) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Chưa kết nối Redis hoặc MongoDB. Không thể tạo lại cache.");
            return "redirect:/admin/cache/hot-items";
        }
        hotItemCacheService.rebuildCacheFromMongo();
        redirectAttributes.addFlashAttribute("successMsg", "Đã tạo lại cache từ MongoDB.");
        return "redirect:/admin/cache/hot-items";
    }
}
