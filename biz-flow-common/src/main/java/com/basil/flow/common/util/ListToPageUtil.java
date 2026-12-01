package com.basil.flow.common.util;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.PageUtil;

import java.util.List;

/**
 * @Author luole
 * description:
 */
public class ListToPageUtil {
    public static <T> List<T> page(List<T> list, int pageNum, int pageSize) {
        PageUtil.setFirstPageNo(1);
        List<T> pageList = ListUtil.page(pageNum, pageSize, list);
        return pageList;
    }
}
