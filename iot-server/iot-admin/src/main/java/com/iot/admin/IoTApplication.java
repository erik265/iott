package com.iot.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.iot")
@EnableJpaRepositories(basePackages = {"com.iot.system.repository", "com.iot.device.repository", "com.iot.alert.repository"})
@EntityScan(basePackages = "com.iot.common.entity")
@EnableAsync
@EnableScheduling
public class IoTApplication {
    public static void main(String[] args) {
        SpringApplication.run(IoTApplication.class, args);
    }
}
