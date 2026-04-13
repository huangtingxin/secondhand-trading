package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.Advertisement;
import com.secondhand.mapper.AdvertisementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdvertisementService {

    @Autowired
    private AdvertisementMapper advertisementMapper;

    /**
     * 添加广告
     */
    public void addAdvertisement(Advertisement advertisement) {
        advertisement.setStatus(1);
        advertisementMapper.insert(advertisement);
    }

    /**
     * 更新广告
     */
    public void updateAdvertisement(Advertisement advertisement) {
        advertisementMapper.updateById(advertisement);
    }

    /**
     * 删除广告
     */
    public void deleteAdvertisement(Long id) {
        advertisementMapper.deleteById(id);
    }

    /**
     * 上架/下架广告
     */
    public void toggleStatus(Long id, Integer status) {
        Advertisement advertisement = advertisementMapper.selectById(id);
        if (advertisement != null) {
            advertisement.setStatus(status);
            advertisementMapper.updateById(advertisement);
        }
    }

    /**
     * 获取所有上架的广告（用户端）
     */
    public List<Advertisement> getAvailableAdvertisements() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Advertisement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Advertisement::getStatus, 1)
               .and(w -> w.isNull(Advertisement::getStartTime)
                       .or()
                       .le(Advertisement::getStartTime, now))
               .and(w -> w.isNull(Advertisement::getEndTime)
                       .or()
                       .ge(Advertisement::getEndTime, now))
               .orderByAsc(Advertisement::getSortOrder)
               .orderByDesc(Advertisement::getCreateTime);
        return advertisementMapper.selectList(wrapper);
    }

    /**
     * 获取广告详情
     */
    public Advertisement getAdvertisementDetail(Long id) {
        return advertisementMapper.selectById(id);
    }

    /**
     * 后台获取广告列表
     */
    public Page<Advertisement> getAdvertisementList(Integer pageNum, Integer pageSize) {
        Page<Advertisement> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Advertisement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Advertisement::getSortOrder)
               .orderByDesc(Advertisement::getCreateTime);
        return advertisementMapper.selectPage(page, wrapper);
    }
}
