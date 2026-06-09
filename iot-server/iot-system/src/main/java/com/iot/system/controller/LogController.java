package com.iot.system.controller;

import com.iot.common.utils.R;
import com.iot.system.repository.SysOperLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
public class LogController {
    private final SysOperLogRepository repo;
    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
                     @RequestParam(required = false) String username) {
        Pageable pb = PageRequest.of(page - 1, size, Sort.by("createTime").descending());
        return R.ok(username == null ? repo.findAll(pb) : repo.findByUsernameContaining(username, pb));
    }
}
