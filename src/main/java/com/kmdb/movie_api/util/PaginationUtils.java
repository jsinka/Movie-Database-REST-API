package com.kmdb.movie_api.util;

import com.kmdb.movie_api.exception.PaginationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class PaginationUtils {

    public static void validate(Pageable pageable, long totalEntries) {

        // 1. Get the RAW request to see what the user actually typed
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String rawPage = request.getParameter("page");
        String rawSize = request.getParameter("size");

        // 2. Check if the user typed a negative number string (only if they actually sent a neg number
        if (rawPage != null && Integer.parseInt(rawPage) < 0) {
            throw new PaginationException("Invalid page index in request.");
        }

        // 3. Validate size (only if the user explicitly assigned it in request)
        if (rawSize != null) {
            int requestedSize = Integer.parseInt(rawSize);
            if (totalEntries > 0 && requestedSize > totalEntries) {
                throw new PaginationException(
                        String.format("Invalid size in request: please limit the size of page to the total count of gettable entries (%d)", totalEntries)
                );
            }
        }

        int pageSize = pageable.getPageSize();
        int pageNumber = pageable.getPageNumber();

        // 2. Calculate Total Pages
        // Math.ceil handles cases like 11 entries / size 10 = 2 pages
        int totalPages = (int) Math.ceil((double) totalEntries / pageSize);

        // 3. Validate Page Index
        // Page 0 is always allowed (it will just return an empty list if totalEntries is 0)
        // If totalEntries > 0, the page index must be within the bounds [0, totalPages - 1]
        if (pageNumber < 0 || (totalEntries > 0 && pageNumber >= totalPages)) {
            throw new PaginationException("Invalid page index in request.");
        }
    }
}
