package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

final class CollectionQueries {
    private CollectionQueries() {}

    static <T> Page<T> fetch(int page, int size, Function<Pageable, Page<T>> query) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Page must be at least 0 and size must be between 1 and 100");
        }
        Sort sort = Sort.by("id");
        Pageable requested = PageRequest.of(page, size, sort);
        if (requested.getOffset() > Integer.MAX_VALUE) {
            // shortcut: JPA offsets are ints; use a different paging strategy if tables can exceed that range.
            long total = query.apply(PageRequest.of(0, 1, sort)).getTotalElements();
            return new PageImpl<>(List.of(), requested, total);
        }
        return query.apply(requested);
    }

    static String searchTag(String tag) {
        String trimmed = tag == null ? "" : tag.strip();
        if (trimmed.isEmpty() || trimmed.codePointCount(0, trimmed.length()) > 40) {
            throw new InvalidRequestException("Tag must contain 1 to 40 characters after trimming");
        }
        return trimmed;
    }

    static void checkId(Long id) {
        if (id == null || id < 1) {
            throw new InvalidRequestException("ID must be positive");
        }
    }
}
