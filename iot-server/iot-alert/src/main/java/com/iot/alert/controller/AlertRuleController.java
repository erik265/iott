package com.iot.alert.controller;

import com.iot.common.entity.AlertRule;
import com.iot.common.utils.R;
import com.iot.alert.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alert-rules")
@RequiredArgsConstructor
public class AlertRuleController {
    private final AlertService alertService;

    @GetMapping public R<?> list() { return R.ok(alertService.listRules()); }
    @PostMapping public R<?> create(@RequestBody AlertRule rule) { return R.ok(alertService.createRule(rule)); }
    @PutMapping("/{id}") public R<?> update(@PathVariable Long id, @RequestBody AlertRule rule) {
        return R.ok(alertService.updateRule(id, rule));
    }
    @DeleteMapping("/{id}") public R<?> delete(@PathVariable Long id) { alertService.deleteRule(id); return R.ok(); }
}
