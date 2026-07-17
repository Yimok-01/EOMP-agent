package com.kinton.system.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class SshDTO {
    private String host;
    private int port;
    private String user;
    private String pwd;
    private String osType;

}
