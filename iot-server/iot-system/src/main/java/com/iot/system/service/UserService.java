package com.iot.system.service;

import com.iot.common.entity.UserInfo;
import org.springframework.data.domain.Page;

public interface UserService {
    Page<UserInfo> list(int page, int size, String keyword);
    UserInfo getById(Long id);
    UserInfo create(UserInfo user);
    UserInfo update(Long id, UserInfo user);
    void delete(Long id);
    void resetPassword(Long id);
    void changePassword(Long userId, String oldPwd, String newPwd);
    void toggleStatus(Long id);
}
