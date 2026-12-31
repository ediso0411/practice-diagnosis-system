package com.ediso.practice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ediso.practice.common.BusinessException;
import com.ediso.practice.dto.AuthDTO;
import com.ediso.practice.entity.SysUser;
import com.ediso.practice.mapper.SysUserMapper;
import com.ediso.practice.util.JwtUtil;
import com.ediso.practice.vo.AuthVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthVO.UserVO register(AuthDTO.Register dto) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        String nickname = dto.getNickname();
        if (nickname == null || nickname.trim().isEmpty()) {
            nickname = dto.getUsername();
        }
        user.setNickname(nickname.trim());
        user.setEmail(dto.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        LocalDateTime now = LocalDateTime.now();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userMapper.insert(user);
        return AuthVO.UserVO.from(user);
    }

    public AuthVO.LoginVO login(AuthDTO.Login dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        return new AuthVO.LoginVO(token, AuthVO.UserVO.from(user));
    }

    public AuthVO.UserVO me(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        return AuthVO.UserVO.from(user);
    }
}
