package com.aijobhunter.coverletterintelligence.application.support;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Shared pagination defaults for Cover Letter Intelligence list endpoints.
 */
public final class CoverLetterPageSupport {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    private CoverLetterPageSupport() {
    }

    public static Pageable pageable(Integer page, Integer size, String sort) {
        int p = page == null || page < 0 ? DEFAULT_PAGE : page;
        int s = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Sort sortSpec = parseSort(sort);
        return PageRequest.of(p, s, sortSpec);
    }

    public static boolean isPaged(Integer page, Integer size) {
        return page != null || size != null;
    }

    private static Sort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "updatedAt");
        }
        String[] parts = sort.split(",");
        String property = parts[0].trim();
        if (property.isEmpty()) {
            property = "updatedAt";
        }
        Sort.Direction direction = Sort.Direction.DESC;
        if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())) {
            direction = Sort.Direction.ASC;
        }
        return Sort.by(direction, property);
    }
}
