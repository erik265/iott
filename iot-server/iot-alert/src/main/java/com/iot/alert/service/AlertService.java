package com.iot.alert.service;

import com.iot.common.entity.*;
import org.springframework.data.domain.Page;
import java.util.List;

public interface AlertService {
    Page<AlertRecord> list(com.iot.common.dto.AlertQuery query);
    AlertRecord getById(Long id);
    AlertRecord confirm(Long id, String username);
    AlertRecord process(Long id, String username, String note);
    AlertRecord close(Long id, String username);
    AlertRule createRule(AlertRule rule);
    AlertRule updateRule(Long id, AlertRule rule);
    void deleteRule(Long id);
    List<AlertRule> listRules();
    void evaluate(DeviceData data);
    long countByStatus(String status);
}
