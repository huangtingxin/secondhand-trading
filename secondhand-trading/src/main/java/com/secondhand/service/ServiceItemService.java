package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.ServiceItem;
import com.secondhand.mapper.ServiceItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ServiceItemService {

    @Autowired
    private ServiceItemMapper serviceItemMapper;

    /**
     * 添加服务项目
     */
    public void addServiceItem(ServiceItem serviceItem) {
        serviceItem.setStatus(1);
        serviceItemMapper.insert(serviceItem);
    }

    /**
     * 更新服务项目
     */
    public void updateServiceItem(ServiceItem serviceItem) {
        serviceItemMapper.updateById(serviceItem);
    }

    /**
     * 删除服务项目
     */
    public void deleteServiceItem(Long id) {
        serviceItemMapper.deleteById(id);
    }

    /**
     * 上架/下架服务项目
     */
    public void toggleStatus(Long id, Integer status) {
        ServiceItem item = serviceItemMapper.selectById(id);
        if (item != null) {
            item.setStatus(status);
            serviceItemMapper.updateById(item);
        }
    }

    /**
     * 获取所有上架的服务项目
     */
    public List<ServiceItem> getAvailableServices() {
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ServiceItem::getStatus, 1)
               .orderByAsc(ServiceItem::getSortOrder)
               .orderByDesc(ServiceItem::getCreateTime);
        return serviceItemMapper.selectList(wrapper);
    }

    /**
     * 后台获取服务项目列表（分页）
     */
    public Page<ServiceItem> getServiceList(Integer pageNum, Integer pageSize) {
        Page<ServiceItem> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ServiceItem::getSortOrder)
               .orderByDesc(ServiceItem::getCreateTime);
        return serviceItemMapper.selectPage(page, wrapper);
    }

    /**
     * 获取服务项目详情
     */
    public ServiceItem getServiceDetail(Long id) {
        return serviceItemMapper.selectById(id);
    }
}
