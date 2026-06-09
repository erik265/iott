package com.iot.system.service.impl;

import com.iot.common.entity.*;
import com.iot.common.exception.BusinessException;
import com.iot.system.repository.*;
import com.iot.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepo;
    private final UserRoleRepository userRoleRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    @Override
    public Page<UserInfo> list(int page, int size, String keyword) {
        Pageable pb = PageRequest.of(page - 1, size, Sort.by("id").descending());
        if (keyword == null || keyword.isBlank())
            return userRepo.findAll(pb);
        return userRepo.findAll((root, query, cb) ->
            cb.or(cb.like(root.get("username"), "%" + keyword + "%"),
                  cb.like(root.get("nickname"), "%" + keyword + "%")), pb);
    }

    @Override public UserInfo getById(Long id) { return userRepo.findById(id).orElseThrow(() -> new BusinessException("用户不存在")); }

    @Override @Transactional
    public UserInfo create(UserInfo user) {
        if (userRepo.existsByUsername(user.getUsername())) throw new BusinessException("用户名已存在");
        user.setPassword(encoder.encode(user.getPassword() == null ? "123456" : user.getPassword()));
        user.setStatus((short) 1);
        user = userRepo.save(user);
        RoleInfo viewer = roleRepo.findByRoleCode("viewer").orElse(null);
        if (viewer != null) userRoleRepo.save(UserRole.builder().userId(user.getId()).roleId(viewer.getId()).build());
        return user;
    }

    @Override @Transactional
    public UserInfo update(Long id, UserInfo u) {
        UserInfo user = getById(id);
        if (u.getNickname() != null) user.setNickname(u.getNickname());
        if (u.getPhone() != null) user.setPhone(u.getPhone());
        if (u.getEmail() != null) user.setEmail(u.getEmail());
        return userRepo.save(user);
    }

    @Override @Transactional
    public void delete(Long id) {
        if (id == 1L) throw new BusinessException("不能删除超级管理员");
        userRoleRepo.deleteByUserId(id);
        userRepo.deleteById(id);
    }

    @Override @Transactional
    public void resetPassword(Long id) {
        UserInfo user = getById(id);
        user.setPassword(encoder.encode("123456"));
        userRepo.save(user);
    }

    @Override @Transactional
    public void changePassword(Long userId, String oldPwd, String newPwd) {
        UserInfo user = getById(userId);
        if (!encoder.matches(oldPwd, user.getPassword())) throw new BusinessException("原密码错误");
        user.setPassword(encoder.encode(newPwd));
        userRepo.save(user);
    }

    @Override @Transactional
    public void toggleStatus(Long id) {
        if (id == 1L) throw new BusinessException("不能禁用超级管理员");
        UserInfo user = getById(id);
        user.setStatus(user.getStatus() == 1 ? (short) 0 : (short) 1);
        userRepo.save(user);
    }
}
