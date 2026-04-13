package com.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.secondhand.entity.Announcement;
import com.secondhand.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    /**
     * 发布公告
     */
    public void publishAnnouncement(Announcement announcement) {
        announcement.setStatus(1);
        announcement.setPublishTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
    }

    /**
     * 更新公告
     */
    public void updateAnnouncement(Announcement announcement) {
        announcementMapper.updateById(announcement);
    }

    /**
     * 删除公告
     */
    public void deleteAnnouncement(Long id) {
        announcementMapper.deleteById(id);
    }

    /**
     * 上架/下架公告
     */
    public void toggleStatus(Long id, Integer status) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement != null) {
            announcement.setStatus(status);
            if (status == 1 && announcement.getPublishTime() == null) {
                announcement.setPublishTime(LocalDateTime.now());
            }
            announcementMapper.updateById(announcement);
        }
    }

    /**
     * 获取所有上架的公告（用户端）
     */
    public List<Announcement> getAvailableAnnouncements() {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1)
               .orderByAsc(Announcement::getSortOrder)
               .orderByDesc(Announcement::getPublishTime);
        return announcementMapper.selectList(wrapper);
    }

    /**
     * 获取公告详情
     */
    public Announcement getAnnouncementDetail(Long id) {
        return announcementMapper.selectById(id);
    }

    /**
     * 后台获取公告列表
     */
    public Page<Announcement> getAnnouncementList(Integer pageNum, Integer pageSize) {
        Page<Announcement> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Announcement::getSortOrder)
               .orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectPage(page, wrapper);
    }
}
