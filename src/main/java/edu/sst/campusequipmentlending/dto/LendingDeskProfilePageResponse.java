package edu.sst.campusequipmentlending.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record LendingDeskProfilePageResponse(List<LendingDeskProfileResponse> content, int page, int size,
        long totalElements, int totalPages, boolean first, boolean last) {

    public static LendingDeskProfilePageResponse from(Page<LendingDeskProfileResponse> result) {
        boolean noMatches = result.getTotalElements() == 0;
        return new LendingDeskProfilePageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), noMatches || result.isFirst(),
                result.getNumber() >= result.getTotalPages() - 1);
    }
}
