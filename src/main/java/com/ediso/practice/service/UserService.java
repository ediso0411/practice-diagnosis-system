package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.common.PageResult;
import com.ediso.practice.dto.AuthDTO;
import com.ediso.practice.dto.BasicDTO;
import com.ediso.practice.entity.SysUser;
import com.ediso.practice.mapper.SysUserMapper;
import com.ediso.practice.vo.AuthVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthVO.UserVO getProfile(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return AuthVO.UserVO.from(user);
    }

    public AuthVO.UserVO updateProfile(Long userId, AuthDTO.UpdateProfile dto) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname().trim());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return AuthVO.UserVO.from(user);
    }

    public void updatePassword(Long userId, AuthDTO.UpdatePassword dto) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public PageResult<AuthVO.UserVO> page(String keyword, String role, Integer status, long pageNum, long pageSize) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getId);
        Page<SysUser> page = userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Page<AuthVO.UserVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(AuthVO.UserVO::from).collect(java.util.stream.Collectors.toList()));
        return PageResult.of(result);
    }

    public AuthVO.UserVO save(BasicDTO.UserSave dto, Long operatorId) {
        LocalDateTime now = LocalDateTime.now();
        if (dto.getId() == null) {
            if (!StringUtils.hasText(dto.getUsername()) || !StringUtils.hasText(dto.getPassword())) {
                throw new BusinessException("新增用户时用户名和密码不能为空");
            }
            Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
            if (exists != null && exists > 0) {
                throw new BusinessException("用户名已存在");
            }
            SysUser user = new SysUser();
            user.setUsername(dto.getUsername().trim());
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname().trim() : dto.getUsername().trim());
            user.setEmail(dto.getEmail());
            user.setRole("ADMIN".equals(dto.getRole()) ? "ADMIN" : "USER");
            user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            user.setCreateTime(now);
            user.setUpdateTime(now);
            userMapper.insert(user);
            return AuthVO.UserVO.from(user);
        }
        SysUser user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname().trim());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (StringUtils.hasText(dto.getRole())) {
            if (dto.getId().equals(operatorId) && !"ADMIN".equals(dto.getRole())) {
                throw new BusinessException("不能修改自己的管理员角色");
            }
            user.setRole("ADMIN".equals(dto.getRole()) ? "ADMIN" : "USER");
        }
        if (dto.getStatus() != null) {
            if (dto.getId().equals(operatorId) && dto.getStatus() == 0) {
                throw new BusinessException("不能禁用当前登录账号");
            }
            user.setStatus(dto.getStatus());
        }
        user.setUpdateTime(now);
        userMapper.updateById(user);
        return AuthVO.UserVO.from(user);
    }

    public void updateStatus(Long id, Integer status, Long operatorId) {
        if (id.equals(operatorId) && status != null && status == 0) {
            throw new BusinessException("不能禁用当前登录账号");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void resetPassword(Long id, String password) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(password));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void delete(Long id, Long operatorId) {
        if (id.equals(operatorId)) {
            throw new BusinessException("不能删除当前登录账号");
        }
        userMapper.deleteById(id);
    }
}
