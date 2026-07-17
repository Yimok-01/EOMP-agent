package com.kinton.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * SSH连接配置，对应 application.yml 中 ssh.* 配置项
 */
@Data
@Component
@ConfigurationProperties(prefix = "ssh")
public class SshProperties {
    private String host;
    private int port = 22;
    private String user;
    private String password;
    private String osType;
}