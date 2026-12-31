package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String deskName,
        @NotBlank @Email @Size(min = 1, max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String equipmentSummary,
        @NotNull @Size(max = 10) List<@NotBlank @Size(max = 40) String> tags
) {
    public LendingDeskProfileReplaceRequest {
        deskName = RequestText.trim(deskName);
        email = RequestText.trim(email);
        equipmentSummary = RequestText.trim(equipmentSummary);
        tags = RequestText.trimTags(tags);
    }
}
