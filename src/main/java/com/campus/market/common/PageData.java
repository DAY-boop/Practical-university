package com.campus.market.common;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页数据。
 * records 是当前页的数据，total 是总条数，pages 是总页数。
 */
public class PageData<T> {

    private int page;
    private int size;
    private long total;
    private int pages;
    private List<T> records = new ArrayList<>();

    public static <T> PageData<T> of(int page, int size, long total, List<T> records) {
        PageData<T> data = new PageData<>();
        data.page = page;
        data.size = size;
        data.total = total;
        int pages = size <= 0 ? 0 : (int) ((total + size - 1) / size);
        data.pages = pages;
        data.records = records == null ? new ArrayList<>() : records;
        return data;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }

    public int getPages() {
        return pages;
    }

    public List<T> getRecords() {
        return records;
    }
}
