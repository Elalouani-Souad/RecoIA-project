package com.recoia.catalog.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportResponse {

    private Long id;

    private String fileName;

    private LocalDateTime importedAt;

    private Integer importedCount;

    private Integer rejectedCount;
}
