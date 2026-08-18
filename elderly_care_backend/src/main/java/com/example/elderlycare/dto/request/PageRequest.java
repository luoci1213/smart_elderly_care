package com.example.elderlycare.dto.request;

import lombok.Data;

@Data
public class PageRequest {

    private Long pageNum = 1L;
    private Long pageSize = 10L;
}
