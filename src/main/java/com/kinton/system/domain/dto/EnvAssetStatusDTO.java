package com.kinton.system.domain.dto;

import lombok.Data;
@Data
public class EnvAssetStatusDTO {

        private String envName;      // 环境：生产/测试/开发/预发
        private Integer online;
        private Integer offline;

}
