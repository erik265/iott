package com.iot.device.service.impl;

import com.iot.common.entity.DeviceData;
import com.iot.device.repository.DeviceDataRepository;
import com.iot.device.repository.DeviceInfoRepository;
import com.iot.device.service.DataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DataServiceImpl implements DataService {
    private final DeviceDataRepository repo;
    private final DeviceInfoRepository deviceInfoRepo;

    @Override
    public Page<DeviceData> query(com.iot.common.dto.DataQuery query) {
        // Resolve device name to SN if provided
        if (query.getDeviceSn() == null && query.getDeviceName() != null && !query.getDeviceName().isBlank()) {
            query.setDeviceSn(deviceInfoRepo.findByDeviceName(query.getDeviceName())
                    .map(d -> d.getDeviceSn()).orElse(null));
        }

        LocalDateTime start = null, end = null;
        if (query.getStartTime() != null && !query.getStartTime().isBlank())
            start = LocalDateTime.parse(query.getStartTime().replace(" ", "T"));
        if (query.getEndTime() != null && !query.getEndTime().isBlank())
            end = LocalDateTime.parse(query.getEndTime().replace(" ", "T"));
        return repo.findWithFilter(query, start, end,
                org.springframework.data.domain.PageRequest.of(query.getPage() - 1, query.getSize()));
    }

    @Override
    public void save(DeviceData data) { repo.save(data); }
}