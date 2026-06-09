package com.iot.device.service.impl;

import com.iot.common.entity.DeviceGroup;
import com.iot.common.exception.BusinessException;
import com.iot.device.repository.DeviceGroupRepository;
import com.iot.device.service.GroupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {
    private final DeviceGroupRepository repo;

    @Override public List<DeviceGroup> tree() { return repo.findAll(); }

    @Override @Transactional
    public DeviceGroup create(DeviceGroup group) {
        if (group.getParentId() == null) group.setParentId(0L);
        if (group.getSortOrder() == null) group.setSortOrder(0);
        return repo.save(group);
    }

    @Override @Transactional
    public DeviceGroup update(Long id, DeviceGroup g) {
        DeviceGroup group = repo.findById(id).orElseThrow(() -> new BusinessException("分组不存在"));
        if (g.getGroupName() != null) group.setGroupName(g.getGroupName());
        if (g.getSortOrder() != null) group.setSortOrder(g.getSortOrder());
        if (g.getDescription() != null) group.setDescription(g.getDescription());
        return repo.save(group);
    }

    @Override @Transactional
    public void delete(Long id) { repo.deleteById(id); }
}
