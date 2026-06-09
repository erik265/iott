package com.iot.system.service.impl;

import com.iot.common.dto.LoginRequest;
import com.iot.common.dto.LoginResponse;
import com.iot.common.entity.*;
import com.iot.common.exception.BusinessException;
import com.iot.common.utils.JwtUtil;
import com.iot.system.repository.*;
import com.iot.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepo;
    private final UserRoleRepository userRoleRepo;
    private final RoleRepository roleRepo;
    private final SysOperLogRepository logRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        UserInfo user = userRepo.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        if (user.getStatus() == 0) throw new BusinessException("账号已被禁用");
        if (!encoder.matches(request.getPassword(), user.getPassword()))
            throw new BusinessException("用户名或密码错误");

        String token = jwtUtil.generateToken(user.getUsername());
        String role = "viewer";
        List<UserRole> userRoles = userRoleRepo.findByUserId(user.getId());
        if (!userRoles.isEmpty()) {
            RoleInfo roleInfo = roleRepo.findById(userRoles.get(0).getRoleId()).orElse(null);
            if (roleInfo != null) role = roleInfo.getRoleCode();
        }

        logRepo.save(SysOperLog.builder().username(user.getUsername()).operType("login")
                .operDesc("用户登录").result("success").build());
        return new LoginResponse(token, user.getUsername(), user.getNickname(), role);
    }
}
