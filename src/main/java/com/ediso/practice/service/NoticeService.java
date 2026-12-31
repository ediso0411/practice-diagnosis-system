package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.SysNotice;
import com.ediso.practice.mapper.SysNoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private SysNoticeMapper noticeMapper;

    /** 用户端：已发布公告 */
    public List<SysNotice> listPublished() {
        return noticeMapper.selectList(new LambdaQueryWrapper<SysNotice>()
                .eq(SysNotice::getStatus, 1)
                .orderByDesc(SysNotice::getCreateTime)
                .last("LIMIT 10"));
    }

    /** 管理端：分页查询 */
    public PageResult<SysNotice> page(String keyword, long pageNum, long pageSize) {
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(SysNotice::getTitle, keyword.trim());
        }
        wrapper.orderByDesc(SysNotice::getCreateTime);
        Page<SysNotice> page = noticeMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page);
    }

    public SysNotice save(BasicDTO.NoticeSave dto) {
        LocalDateTime now = LocalDateTime.now();
        if (dto.getId() == null) {
            SysNotice notice = new SysNotice();
            notice.setTitle(dto.getTitle().trim());
            notice.setContent(dto.getContent());
            notice.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            notice.setCreateTime(now);
            notice.setUpdateTime(now);
            noticeMapper.insert(notice);
            return notice;
        }
        SysNotice notice = noticeMapper.selectById(dto.getId());
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        notice.setTitle(dto.getTitle().trim());
        notice.setContent(dto.getContent());
        if (dto.getStatus() != null) {
            notice.setStatus(dto.getStatus());
        }
        notice.setUpdateTime(now);
        noticeMapper.updateById(notice);
        return notice;
    }

    public void delete(Long id) {
        noticeMapper.deleteById(id);
    }
}
