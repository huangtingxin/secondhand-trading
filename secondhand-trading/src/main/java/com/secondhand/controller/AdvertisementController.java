package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.Advertisement;
import com.secondhand.service.AdvertisementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/advertisement")
public class AdvertisementController {

    @Autowired
    private AdvertisementService advertisementService;

    /**
     * 获取所有上架的广告（用户端）
     */
    @GetMapping("/list")
    public Result<List<Advertisement>> getAdvertisementList() {
        List<Advertisement> advertisements = advertisementService.getAvailableAdvertisements();
        return Result.success(advertisements);
    }

    /**
     * 获取广告详情
     */
    @GetMapping("/detail/{id}")
    public Result<Advertisement> getAdvertisementDetail(@PathVariable Long id) {
        Advertisement advertisement = advertisementService.getAdvertisementDetail(id);
        if (advertisement == null) {
            return Result.error("广告不存在");
        }
        return Result.success(advertisement);
    }

    // ==================== 管理员接口 ====================

    /**
     * 添加广告
     */
    @PostMapping("/admin/add")
    public Result<Void> addAdvertisement(@RequestBody Advertisement advertisement) {
        advertisementService.addAdvertisement(advertisement);
        return Result.success();
    }

    /**
     * 更新广告
     */
    @PostMapping("/admin/update")
    public Result<Void> updateAdvertisement(@RequestBody Advertisement advertisement) {
        advertisementService.updateAdvertisement(advertisement);
        return Result.success();
    }

    /**
     * 删除广告
     */
    @PostMapping("/admin/delete/{id}")
    public Result<Void> deleteAdvertisement(@PathVariable Long id) {
        advertisementService.deleteAdvertisement(id);
        return Result.success();
    }

    /**
     * 上架/下架广告
     */
    @PostMapping("/admin/toggle-status")
    public Result<Void> toggleStatus(@RequestBody Advertisement advertisement) {
        advertisementService.toggleStatus(advertisement.getId(), advertisement.getStatus());
        return Result.success();
    }

    /**
     * 后台获取广告列表
     */
    @GetMapping("/admin/list")
    public Result<Page<Advertisement>> getAdminAdvertisementList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Advertisement> page = advertisementService.getAdvertisementList(pageNum, pageSize);
        return Result.success(page);
    }
}
