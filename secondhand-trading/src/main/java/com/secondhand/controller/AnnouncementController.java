package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.Announcement;
import com.secondhand.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /**
     * 获取所有上架的公告（用户端）
     */
    @GetMapping("/list")
    public Result<List<Announcement>> getAnnouncementList() {
        List<Announcement> announcements = announcementService.getAvailableAnnouncements();
        return Result.success(announcements);
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/detail/{id}")
    public Result<Announcement> getAnnouncementDetail(@PathVariable Long id) {
        Announcement announcement = announcementService.getAnnouncementDetail(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }
        return Result.success(announcement);
    }

    // ==================== 管理员接口 ====================

    /**
     * 发布公告
     */
    @PostMapping("/admin/publish")
    public Result<Void> publishAnnouncement(@RequestBody Announcement announcement) {
        announcementService.publishAnnouncement(announcement);
        return Result.success();
    }

    /**
     * 更新公告
     */
    @PostMapping("/admin/update")
    public Result<Void> updateAnnouncement(@RequestBody Announcement announcement) {
        announcementService.updateAnnouncement(announcement);
        return Result.success();
    }

    /**
     * 删除公告
     */
    @PostMapping("/admin/delete/{id}")
    public Result<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success();
    }

    /**
     * 上架/下架公告
     */
    @PostMapping("/admin/toggle-status")
    public Result<Void> toggleStatus(@RequestBody Announcement announcement) {
        announcementService.toggleStatus(announcement.getId(), announcement.getStatus());
        return Result.success();
    }

    /**
     * 后台获取公告列表
     */
    @GetMapping("/admin/list")
    public Result<Page<Announcement>> getAdminAnnouncementList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Announcement> page = announcementService.getAnnouncementList(pageNum, pageSize);
        return Result.success(page);
    }
}
