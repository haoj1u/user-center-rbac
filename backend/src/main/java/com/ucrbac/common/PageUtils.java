package com.ucrbac.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 分页参数归一化：page 缺省 1，size 缺省 10 且封顶 100。
 */
public final class PageUtils {

    public static final long DEFAULT_SIZE = 10;
    public static final long MAX_SIZE = 100;

    private PageUtils() {
    }

    public static <T> Page<T> of(Integer page, Integer size) {
        long current = page == null || page < 1 ? 1 : page;
        long pageSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return new Page<>(current, pageSize);
    }
}
