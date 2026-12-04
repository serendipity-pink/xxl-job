package com.xxl.job.core.util;


import java.util.*;

public final class CollUtil {

    private CollUtil() {
    }

    /**
     * 将 List 按指定大小拆分为多个子 List。
     * 返回 List<List<T>>，每个子 List 都保持原顺序。
     */
    public static <T> List<List<T>> partition(List<T> list, int size) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        if (size <= 0) {
            throw new IllegalArgumentException("size must be > 0");
        }

        List<List<T>> result = new ArrayList<>();
        int total = list.size();
        for (int from = 0; from < total; from += size) {
            int to = Math.min(from + size, total);
            // 用 new ArrayList<>(subList) 避免返回的批次是原列表的视图，
            // 防止后续对原 list 的修改影响已拆分的批次。
            result.add(new ArrayList<>(list.subList(from, to)));
        }
        return result;
    }

    /**
     * 将 Set 按指定大小拆分为多个子 Set。
     * 返回 List<Set<T>>，每个子 Set 使用 LinkedHashSet 以保留迭代顺序（若原 Set 有序）。
     */
    public static <T> List<Set<T>> partition(Set<T> set, int size) {
        if (set == null || set.isEmpty()) {
            return Collections.emptyList();
        }
        if (size <= 0) {
            throw new IllegalArgumentException("size must be > 0");
        }
        List<Set<T>> result = new ArrayList<>();
        Set<T> current = new LinkedHashSet<>(Math.min(size, 16));
        for (T item : set) {
            current.add(item);
            if (current.size() == size) {
                result.add(current);
                current = new LinkedHashSet<>(Math.min(size, 16));
            }
        }
        if (!current.isEmpty()) {
            result.add(current);
        }
        return result;
    }
}