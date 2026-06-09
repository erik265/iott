package com.iot.system.controller;

import com.iot.common.entity.RoleInfo;
import com.iot.common.utils.R;
import com.iot.system.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleRepository roleRepo;
    @GetMapping public R<List<RoleInfo>> list() { return R.ok(roleRepo.findAll()); }
}
