package com.ediso.practice.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ediso.practice.entity.SysUser;
import com.ediso.practice.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 启动时确保默认账号存在：管理员 admin/admin123，演示用户 demo/123456
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createIfAbsent("admin", "admin123", "管理员", "ADMIN");
        createIfAbsent("demo", "123456", "演示用户", "USER");
    }

    private void createIfAbsent(String username, String password, String nickname, String role) {
        try {
            Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
            if (count != null && count > 0) {
                return;
            }
            SysUser user = new SysUser();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setNickname(nickname);
            user.setRole(role);
            user.setStatus(1);
            LocalDateTime now = LocalDateTime.now();
            user.setCreateTime(now);
            user.setUpdateTime(now);
            userMapper.insert(user);
            log.info("已初始化默认账号：{} / {}（角色 {}）", username, password, role);
        } catch (Exception e) {
            log.warn("初始化默认账号 {} 失败（请确认已导入 db/schema.sql）：{}", username, e.getMessage());
        }
    }
}
