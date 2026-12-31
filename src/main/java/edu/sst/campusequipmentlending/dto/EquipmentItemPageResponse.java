package edu.sst.campusequipmentlending.dto;

import java.util.List;
import org.springframework.data.domain.Page;

public record EquipmentItemPageResponse(List<EquipmentItemResponse> content, int page, int size,
        long totalElements, int totalPages, boolean first, boolean last) {

    public static EquipmentItemPageResponse from(Page<EquipmentItemResponse> result) {
        boolean noMatches = result.getTotalElements() == 0;
        return new EquipmentItemPageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), noMatches || result.isFirst(),
                result.getNumber() >= result.getTotalPages() - 1);
    }
}
