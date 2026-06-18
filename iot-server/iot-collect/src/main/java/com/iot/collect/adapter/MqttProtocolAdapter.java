package com.iot.collect.adapter;

import com.iot.collect.service.CollectService;
import com.iot.common.entity.DeviceData;
import com.iot.common.entity.DeviceInfo;
import com.iot.device.repository.DeviceInfoRepository;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component("mqttAdapter")
@RequiredArgsConstructor
public class MqttProtocolAdapter implements ProtocolAdapter {

    private final CollectService collectService;
    private final DeviceInfoRepository deviceInfoRepo;
    private ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private MqttPahoMessageDrivenChannelAdapter adapter;
    private final ConcurrentHashMap<String, String> deviceNameCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        try {
            MqttConnectOptions options = new MqttConnectOptions();
            options.setServerURIs(new String[]{"tcp://localhost:1883"});
            options.setCleanSession(true);
            options.setConnectionTimeout(10);
            options.setKeepAliveInterval(30);
            options.setAutomaticReconnect(true);

            MqttPahoClientFactory clientFactory = new DefaultMqttPahoClientFactory();
            ((DefaultMqttPahoClientFactory) clientFactory).setConnectionOptions(options);

            adapter = new MqttPahoMessageDrivenChannelAdapter(
                    "iot-server-collector",
                    clientFactory,
                    "iot/+/data"
            );
            adapter.setConverter(new DefaultPahoMessageConverter());
            adapter.setQos(1);
            adapter.setOutputChannel(mqttInputChannel());
            adapter.start();

            log.info("MQTT adapter connected to broker localhost:1883, subscribed to iot/+/data");
        } catch (Exception e) {
            log.error("Failed to initialize MQTT adapter: {}", e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private DirectChannel mqttInputChannel() {
        DirectChannel channel = new DirectChannel();
        channel.subscribe(new MessageHandler() {
            @Override
            public void handleMessage(Message<?> message) throws MessagingException {
                try {
                    String topic = (String) message.getHeaders().get("mqtt_receivedTopic");
                    String payload = ((String) message.getPayload()).trim();

                    if (payload.startsWith("[")) {
                        // Old format: [{dataKey, value, ...}]
                        String deviceSn = extractDeviceSn(topic);
                        List<Map<String, Object>> items = objectMapper.readValue(payload, List.class);
                        for (Map<String, Object> map : items) {
                            DeviceData data = buildDeviceData(deviceSn, map);
                            collectService.processData(deviceSn, data);
                            logInfo(deviceSn, data);
                        }
                    } else if (payload.contains("\"devList\"")) {
                        // New format: {devList: [{devSn, varList: {...}}]}
                        Map<String, Object> root = objectMapper.readValue(payload, Map.class);
                        List<Map<String, Object>> devList = (List<Map<String, Object>>) root.get("devList");
                        if (devList != null) {
                            for (Map<String, Object> dev : devList) {
                                String devSn = (String) dev.get("devSn");
                                Map<String, Object> varList = (Map<String, Object>) dev.get("varList");
                                Number ts = (Number) dev.get("ts");
                                LocalDateTime collectTime = ts != null
                                        ? LocalDateTime.ofInstant(Instant.ofEpochSecond(ts.longValue()), ZoneId.of("Asia/Shanghai"))
                                        : LocalDateTime.now();

                                if (varList != null) {
                                    for (Map.Entry<String, Object> entry : varList.entrySet()) {
                                        DeviceData data = new DeviceData();
                                        data.setDeviceSn(devSn);
                                        data.setDataKey(entry.getKey());
                                        data.setDataType("analog");
                                        data.setUnit("");
                                        Object val = entry.getValue();
                                        if (val instanceof Number n) {
                                            data.setNumericValue(n.doubleValue());
                                        }
                                        data.setCollectTime(collectTime);
                                        collectService.processData(devSn, data);
                                        logInfo(devSn, data);
                                    }
                                }
                            }
                        }
                    } else {
                        log.warn("Unknown payload format, topic={}", topic);
                    }
                } catch (Exception e) {
                    log.error("Failed to process MQTT message: {}", e.getMessage(), e);
                }
            }
        });
        return channel;
    }

    private void logInfo(String deviceSn, DeviceData data) {
        String deviceName = resolveDeviceName(deviceSn);
        log.info("MQTT data: device={} [{}], key={}, value={} {}",
                deviceName, deviceSn, data.getDataKey(),
                data.getNumericValue() != null ? data.getNumericValue() :
                data.getIntValue() != null ? data.getIntValue() : data.getEventValue(),
                data.getUnit());
    }

    private String extractDeviceSn(String topic) {
        if (topic != null && topic.startsWith("iot/")) {
            String[] parts = topic.split("/");
            if (parts.length >= 3) return parts[1];
        }
        return "unknown";
    }

    private String resolveDeviceName(String deviceSn) {
        return deviceNameCache.computeIfAbsent(deviceSn, sn ->
            deviceInfoRepo.findByDeviceSn(sn)
                    .map(DeviceInfo::getDeviceName)
                    .orElse(deviceSn)
        );
    }

    private DeviceData buildDeviceData(String deviceSn, Map<String, Object> map) {
        DeviceData data = new DeviceData();
        data.setDeviceSn(deviceSn);
        data.setDataKey((String) map.get("dataKey"));
        data.setDataType((String) map.getOrDefault("dataType", "analog"));
        data.setUnit((String) map.get("unit"));

        Object value = map.get("value");
        if (value instanceof Number n) {
            if ("digital".equals(data.getDataType())) {
                data.setIntValue(n.longValue());
            } else {
                data.setNumericValue(n.doubleValue());
            }
        } else if (value instanceof String s) {
            if ("event".equals(data.getDataType())) {
                data.setEventValue(s);
            } else {
                try {
                    data.setNumericValue(Double.parseDouble(s));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        data.setCollectTime(LocalDateTime.now());
        return data;
    }

    @Override
    public String getProtocol() {
        return "mqtt";
    }

    @Override
    public void start() {
        if (adapter != null && !adapter.isRunning()) {
            adapter.start();
            log.info("MQTT adapter started");
        }
    }

    @Override
    public void stop() {
        if (adapter != null && adapter.isRunning()) {
            adapter.stop();
            log.info("MQTT adapter stopped");
        }
    }

    @Override
    public void handleMessage(String deviceSn, DeviceData data) {
        if (data.getCollectTime() == null) {
            data.setCollectTime(LocalDateTime.now());
        }
        collectService.processData(deviceSn, data);
    }

    @PreDestroy
    public void destroy() {
        stop();
    }
}