package com.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.common.Result;
import com.secondhand.entity.ServiceItem;
import com.secondhand.service.ServiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/service")
public class ServiceItemController {

    @Autowired
    private ServiceItemService serviceItemService;

    /**
     * 获取所有上架的服务项目（用户端）
     */
    @GetMapping("/list")
    public Result<List<ServiceItem>> getServiceList() {
        List<ServiceItem> services = serviceItemService.getAvailableServices();
        return Result.success(services);
    }

    /**
     * 获取服务项目详情
     */
    @GetMapping("/detail/{id}")
    public Result<ServiceItem> getServiceDetail(@PathVariable Long id) {
        ServiceItem item = serviceItemService.getServiceDetail(id);
        if (item == null) {
            return Result.error("服务项目不存在");
        }
        return Result.success(item);
    }

    // ==================== 管理员接口 ====================

    /**
     * 添加服务项目
     */
    @PostMapping("/admin/add")
    public Result<Void> addServiceItem(@RequestBody ServiceItem serviceItem) {
        serviceItemService.addServiceItem(serviceItem);
        return Result.success();
    }

    /**
     * 更新服务项目
     */
    @PostMapping("/admin/update")
    public Result<Void> updateServiceItem(@RequestBody ServiceItem serviceItem) {
        serviceItemService.updateServiceItem(serviceItem);
        return Result.success();
    }

    /**
     * 删除服务项目
     */
    @PostMapping("/admin/delete/{id}")
    public Result<Void> deleteServiceItem(@PathVariable Long id) {
        serviceItemService.deleteServiceItem(id);
        return Result.success();
    }

    /**
     * 上架/下架服务项目
     */
    @PostMapping("/admin/toggle-status")
    public Result<Void> toggleStatus(@RequestBody ServiceItem serviceItem) {
        serviceItemService.toggleStatus(serviceItem.getId(), serviceItem.getStatus());
        return Result.success();
    }

    /**
     * 后台获取服务项目列表
     */
    @GetMapping("/admin/list")
    public Result<Page<ServiceItem>> getAdminServiceList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ServiceItem> page = serviceItemService.getServiceList(pageNum, pageSize);
        return Result.success(page);
    }
}
