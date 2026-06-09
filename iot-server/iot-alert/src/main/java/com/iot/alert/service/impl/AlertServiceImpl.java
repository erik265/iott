package com.iot.alert.service.impl;

import com.iot.alert.repository.*;
import com.iot.alert.service.AlertService;
import com.iot.common.entity.*;
import com.iot.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {
    private final AlertRuleRepository ruleRepo;
    private final AlertRecordRepository recordRepo;

    @Override
    public Page<AlertRecord> list(com.iot.common.dto.AlertQuery query) {
        Pageable pb = PageRequest.of(query.getPage() - 1, query.getSize(), Sort.by("triggerTime").descending());
        return recordRepo.findWithFilter(query, pb);
    }

    @Override public AlertRecord getById(Long id) { return recordRepo.findById(id).orElseThrow(() -> new BusinessException("告警记录不存在")); }
    @Override public long countByStatus(String status) { return recordRepo.countByStatus(status); }

    @Override @Transactional
    public AlertRecord confirm(Long id, String username) {
        AlertRecord rec = getById(id);
        if (!"triggered".equals(rec.getStatus())) throw new BusinessException("当前状态不可确认");
        rec.setStatus("confirmed"); rec.setConfirmBy(username); rec.setConfirmTime(LocalDateTime.now());
        return recordRepo.save(rec);
    }

    @Override @Transactional
    public AlertRecord process(Long id, String username, String note) {
        AlertRecord rec = getById(id);
        if (!"confirmed".equals(rec.getStatus()) && !"triggered".equals(rec.getStatus()))
            throw new BusinessException("当前状态不可处理");
        rec.setStatus("processed"); rec.setProcessBy(username); rec.setProcessTime(LocalDateTime.now());
        rec.setProcessNote(note);
        return recordRepo.save(rec);
    }

    @Override @Transactional
    public AlertRecord close(Long id, String username) {
        AlertRecord rec = getById(id);
        rec.setStatus("closed"); rec.setCloseBy(username); rec.setCloseTime(LocalDateTime.now());
        return recordRepo.save(rec);
    }

    @Override @Transactional
    public AlertRule createRule(AlertRule rule) { return ruleRepo.save(rule); }

    @Override @Transactional
    public AlertRule updateRule(Long id, AlertRule r) {
        AlertRule rule = ruleRepo.findById(id).orElseThrow(() -> new BusinessException("规则不存在"));
        if (r.getRuleName() != null) rule.setRuleName(r.getRuleName());
        if (r.getAlertType() != null) rule.setAlertType(r.getAlertType());
        if (r.getDataKey() != null) rule.setDataKey(r.getDataKey());
        if (r.getOperator() != null) rule.setOperator(r.getOperator());
        if (r.getThresholdValue() != null) rule.setThresholdValue(r.getThresholdValue());
        if (r.getAlertLevel() != null) rule.setAlertLevel(r.getAlertLevel());
        if (r.getEnabled() != null) rule.setEnabled(r.getEnabled());
        return ruleRepo.save(rule);
    }

    @Override @Transactional
    public void deleteRule(Long id) { ruleRepo.deleteById(id); }

    @Override public List<AlertRule> listRules() { return ruleRepo.findAll(); }

    @Override @Async @Transactional
    public void evaluate(DeviceData data) {
        List<AlertRule> rules = ruleRepo.findByEnabledTrue();
        for (AlertRule rule : rules) {
            if (rule.getDeviceSn() != null && !rule.getDeviceSn().equals(data.getDeviceSn())) continue;
            if (!"threshold".equals(rule.getAlertType())) continue;
            if (!rule.getDataKey().equals(data.getDataKey())) continue;
            Double val = data.getNumericValue() != null ? data.getNumericValue() :
                         (data.getIntValue() != null ? data.getIntValue().doubleValue() : null);
            if (val == null) continue;
            boolean triggered = switch (rule.getOperator()) {
                case ">" -> val > rule.getThresholdValue();
                case "<" -> val < rule.getThresholdValue();
                case ">=" -> val >= rule.getThresholdValue();
                case "<=" -> val <= rule.getThresholdValue();
                case "==" -> Math.abs(val - rule.getThresholdValue()) < 0.001;
                default -> false;
            };
            if (triggered) {
                AlertRecord rec = AlertRecord.builder().ruleId(rule.getId()).deviceSn(data.getDeviceSn())
                        .alertLevel(rule.getAlertLevel()).alertContent(String.format("[%s] %s 当前值: %s, 阈值: %s %s",
                                rule.getRuleName(), data.getDataKey(), val, rule.getOperator(), rule.getThresholdValue()))
                        .triggerValue(val).status("triggered").triggerTime(LocalDateTime.now()).build();
                recordRepo.save(rec);
                log.warn("Alert triggered: {}", rec.getAlertContent());
            }
        }
    }
}
