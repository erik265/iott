package com.iot.device.controller;

import com.iot.common.entity.DeviceGroup;
import com.iot.common.utils.R;
import com.iot.device.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
public class GroupController {
    private final GroupService groupService;

    @GetMapping public R<?> tree() { return R.ok(groupService.tree()); }
    @PostMapping public R<?> create(@RequestBody DeviceGroup group) { return R.ok(groupService.create(group)); }
    @PutMapping("/{id}") public R<?> update(@PathVariable Long id, @RequestBody DeviceGroup group) {
        return R.ok(groupService.update(id, group));
    }
    @DeleteMapping("/{id}") public R<?> delete(@PathVariable Long id) { groupService.delete(id); return R.ok(); }
}
