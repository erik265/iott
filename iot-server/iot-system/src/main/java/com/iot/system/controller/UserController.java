package com.iot.system.controller;

import com.iot.common.dto.PasswordChange;
import com.iot.common.entity.UserInfo;
import com.iot.common.utils.R;
import com.iot.system.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
                     @RequestParam(required = false) String keyword) {
        return R.ok(userService.list(page, size, keyword));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) { return R.ok(userService.getById(id)); }

    @PostMapping
    public R<?> create(@RequestBody UserInfo user) { return R.ok(userService.create(user)); }

    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody UserInfo user) {
        return R.ok(userService.update(id, user));
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { userService.delete(id); return R.ok(); }

    @PutMapping("/{id}/reset-pwd")
    public R<?> resetPassword(@PathVariable Long id) { userService.resetPassword(id); return R.ok(); }

    @PutMapping("/{id}/toggle-status")
    public R<?> toggleStatus(@PathVariable Long id) { userService.toggleStatus(id); return R.ok(); }

    @PutMapping("/change-pwd")
    public R<?> changePassword(@AuthenticationPrincipal String username, @Valid @RequestBody PasswordChange req) {
        userService.changePassword(getUserId(username), req.getOldPassword(), req.getNewPassword());
        return R.ok();
    }

    private Long getUserId(String username) {
        // Simplified: get from service. In production, should have a helper.
        var list = userService.list(1, 100, username);
        return list.isEmpty() ? 1L : list.getContent().get(0).getId();
    }
}
