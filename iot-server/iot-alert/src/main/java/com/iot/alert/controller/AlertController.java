package com.iot.alert.controller;

import com.iot.common.dto.AlertQuery;
import com.iot.common.entity.AlertRule;
import com.iot.common.utils.R;
import com.iot.alert.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {
    private final AlertService alertService;

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int size,
                     @RequestParam(required = false) String deviceSn, @RequestParam(required = false) String alertLevel,
                     @RequestParam(required = false) String status) {
        AlertQuery q = new AlertQuery();
        q.setPage(page); q.setSize(size); q.setDeviceSn(deviceSn); q.setAlertLevel(alertLevel); q.setStatus(status);
        return R.ok(alertService.list(q));
    }

    @GetMapping("/{id}") public R<?> get(@PathVariable Long id) { return R.ok(alertService.getById(id)); }

    @PutMapping("/{id}/confirm")
    public R<?> confirm(@PathVariable Long id, @AuthenticationPrincipal String username) {
        return R.ok(alertService.confirm(id, username));
    }

    @PutMapping("/{id}/process")
    public R<?> process(@PathVariable Long id, @AuthenticationPrincipal String username,
                        @RequestParam(required = false, defaultValue = "") String note) {
        return R.ok(alertService.process(id, username, note));
    }

    @PutMapping("/{id}/close")
    public R<?> close(@PathVariable Long id, @AuthenticationPrincipal String username) {
        return R.ok(alertService.close(id, username));
    }

    @GetMapping("/stats")
    public R<?> stats() {
        return R.ok(java.util.Map.of("triggered", alertService.countByStatus("triggered")));
    }
}
