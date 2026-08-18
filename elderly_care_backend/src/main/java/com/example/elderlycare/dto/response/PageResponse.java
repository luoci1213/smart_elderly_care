package com.example.elderlycare.dto.response;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.elderlycare.dto.request.PageRequest;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
public class PageResponse<T> {

    private Long total;
    private Long pages;
    private Long current;
    private Long size;
    private List<T> records;

    public static <T> PageResponse<T> of(IPage<T> page) {
        PageResponse<T> resp = new PageResponse<>();
        resp.setTotal(page.getTotal());
        resp.setPages(page.getPages());
        resp.setCurrent(page.getCurrent());
        resp.setSize(page.getSize());
        resp.setRecords(page.getRecords());
        return resp;
    }

    public static <T> PageResponse<T> empty(PageRequest req) {
        PageResponse<T> resp = new PageResponse<>();
        resp.setTotal(0L);
        resp.setPages(0L);
        resp.setCurrent((long) req.getPageNum());
        resp.setSize((long) req.getPageSize());
        resp.setRecords(Collections.emptyList());
        return resp;
    }
}
