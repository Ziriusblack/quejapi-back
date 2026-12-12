package com.quejapp.quejapi.service;

import com.quejapp.quejapi.dto.ComplaintSearch;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/** Convierte lo que envía el cliente en un Pageable acotado: sin nulos, sin tamaños enormes ni campos arbitrarios. */
final class ComplaintPaging {

    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;
    private static final String DEFAULT_SORT = "recievedDate";
    private static final Set<String> SORTABLE = Set.of(
            "recievedDate", "updatedDate", "responseDate", "status", "type", "category",
            "reference", "subject", "predictedPriority");

    private ComplaintPaging() {
    }

    static Pageable of(ComplaintSearch request) {
        int page = request.getPage() == null ? 0 : Math.max(0, request.getPage());
        int size = request.getSize() == null || request.getSize() < 1
                ? DEFAULT_SIZE
                : Math.min(request.getSize(), MAX_SIZE);
        String sortBy = request.getSortBy() != null && SORTABLE.contains(request.getSortBy())
                ? request.getSortBy()
                : DEFAULT_SORT;
        Sort.Direction direction = "desc".equalsIgnoreCase(request.getSortDirection())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}
