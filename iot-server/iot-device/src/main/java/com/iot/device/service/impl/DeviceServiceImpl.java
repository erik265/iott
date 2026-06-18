package com.iot.device.service.impl;

import com.iot.common.entity.*;
import com.iot.common.exception.BusinessException;
import com.iot.device.repository.*;
import com.iot.device.service.DeviceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {
    private final DeviceInfoRepository deviceRepo;
    private final GatewayDeviceRepository gwdRepo;
    private final DeviceConfigRepository configRepo;

    @Override
    public Page<DeviceInfo> list(com.iot.common.dto.DeviceQuery query) {
        Pageable pb = PageRequest.of(query.getPage() - 1, query.getSize(), Sort.by("id").descending());
        return deviceRepo.findWithFilter(query, pb);
    }

    @Override public DeviceInfo getById(Long id) { return deviceRepo.findById(id).orElseThrow(() -> new BusinessException("\u8bbe\u5907\u4e0d\u5b58\u5728")); }

    @Override public DeviceInfo getBySn(String sn) { return deviceRepo.findByDeviceSn(sn).orElseThrow(() -> new BusinessException("\u8bbe\u5907\u4e0d\u5b58\u5728")); }

    @Override @Transactional
    public DeviceInfo create(DeviceInfo device) {
        if (deviceRepo.existsByDeviceSn(device.getDeviceSn())) throw new BusinessException("\u8bbe\u5907SN\u5df2\u5b58\u5728");
        device.setStatus("offline");
        DeviceInfo saved = deviceRepo.save(device);
        configRepo.save(DeviceConfig.builder().deviceSn(device.getDeviceSn())
                .collectCycle(60).reportInterval(60).heartbeatCycle(30).offlineTimeout(120).configJson("{}").build());
        return saved;
    }

    @Override @Transactional
    public DeviceInfo update(Long id, DeviceInfo d) {
        DeviceInfo dev = getById(id);
        if (d.getDeviceName() != null) dev.setDeviceName(d.getDeviceName());
        if (d.getManufacturer() != null) dev.setManufacturer(d.getManufacturer());
        if (d.getModel() != null) dev.setModel(d.getModel());
        if (d.getProtocol() != null) dev.setProtocol(d.getProtocol());
        if (d.getProtocolConfig() != null) dev.setProtocolConfig(d.getProtocolConfig());
        if (d.getGroupId() != null) dev.setGroupId(d.getGroupId());
        if (d.getDescription() != null) dev.setDescription(d.getDescription());
        return deviceRepo.save(dev);
    }

    @Override @Transactional
    public void delete(Long id) { deviceRepo.deleteById(id); }

    @Override
    public List<DeviceInfo> getChildren(String gatewaySn) {
        return gwdRepo.findByGatewaySn(gatewaySn).stream()
                .map(gw -> deviceRepo.findByDeviceSn(gw.getDeviceSn()).orElse(null))
                .filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override @Transactional
    public void bindChild(String gatewaySn, String deviceSn) {
        if (!deviceRepo.existsByDeviceSn(gatewaySn)) throw new BusinessException("\u7f51\u5173\u4e0d\u5b58\u5728");
        if (!deviceRepo.existsByDeviceSn(deviceSn)) throw new BusinessException("\u5b50\u8bbe\u5907\u4e0d\u5b58\u5728");
        gwdRepo.save(GatewayDevice.builder().gatewaySn(gatewaySn).deviceSn(deviceSn).build());
    }

    @Override @Transactional
    public void unbindChild(String gatewaySn, String deviceSn) {
        gwdRepo.deleteByGatewaySnAndDeviceSn(gatewaySn, deviceSn);
    }

    @Override @Transactional
    public void updateHeartbeat(String deviceSn) {
        deviceRepo.findByDeviceSn(deviceSn).ifPresent(d -> {
            d.setStatus("online"); d.setLastOnlineAt(LocalDateTime.now());
            deviceRepo.save(d);
        });
    }

    @Override @Scheduled(fixedRate = 30000)
    @Transactional
    public void checkOffline() {
        List<DeviceInfo> devices = deviceRepo.findAll();
        LocalDateTime now = LocalDateTime.now();
        for (DeviceInfo d : devices) {
            if ("online".equals(d.getStatus()) && d.getLastOnlineAt() != null) {
                long timeout = 120;
                DeviceConfig cfg = configRepo.findByDeviceSn(d.getDeviceSn()).orElse(null);
                if (cfg != null && cfg.getOfflineTimeout() != null) timeout = cfg.getOfflineTimeout();
                if (d.getLastOnlineAt().plusSeconds(timeout).isBefore(now)) {
                    d.setStatus("offline"); deviceRepo.save(d); log.info("Device {} offline", d.getDeviceSn());
                }
            }
        }
    }
}