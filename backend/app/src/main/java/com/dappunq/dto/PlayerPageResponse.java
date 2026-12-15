package com.dappunq.dto;

import java.util.List;

public record PlayerPageResponse(
        List<PlayerResponse> items,
        int page,
        int limit,
        long totalElements,
        int totalPages
) {
}
