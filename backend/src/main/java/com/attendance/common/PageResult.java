package com.attendance.common;

import lombok.Data;

@Data
public class PageResult<T> {
    private long total;
    private Object records;

    public static <T> PageResult<T> of(long total, Object records) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setRecords(records);
        return pageResult;
    }
}
