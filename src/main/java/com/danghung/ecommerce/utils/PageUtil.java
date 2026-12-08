package com.danghung.ecommerce.utils;

import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.danghung.ecommerce.utils.AppConstant.SORT_BY;

public final class PageUtil {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Pattern SORT_PATTERN = Pattern.compile(SORT_BY);
    private static final Set<String> DEFAULT_SORT_FIELDS = Set.of("createdAt", "updatedAt");

    private PageUtil() {
    }

    public static Pageable createPageable(
            Integer pageNo,
            Integer pageSize,
            String sortBy,
            String... allowedSortFields) {

        if (pageNo == null || pageNo < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_NUMBER);
        }
        if (pageSize == null || pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE);
        }

        Set<String> allowedFields = (allowedSortFields == null || allowedSortFields.length == 0)
                ? DEFAULT_SORT_FIELDS
                : Set.of(allowedSortFields);

        Sort sort;
        if (StringUtils.hasText(sortBy)) {
            Matcher matcher = SORT_PATTERN.matcher(sortBy.trim());
            if (!matcher.matches()) {
                throw new AppException(ErrorCode.INVALID_SORT_FORMAT);
            }

            String field = matcher.group(1);
            String direction = matcher.group(3);

            if (!allowedFields.contains(field)) {
                throw new AppException(ErrorCode.INVALID_SORT_FIELD);
            }
            if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
                throw new AppException(ErrorCode.INVALID_SORT_DIRECTION);
            }

            sort = Sort.by(Sort.Direction.fromString(direction), field);
        } else {
            sort = Sort.by(Sort.Direction.DESC, "createdAt");
        }

        return PageRequest.of(pageNo - 1, pageSize, sort);
    }
}