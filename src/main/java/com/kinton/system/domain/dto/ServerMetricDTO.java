package com.kinton.system.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServerMetricDTO {
    private Long assetId;
    private LocalDateTime begin;
    private LocalDateTime end;
}
