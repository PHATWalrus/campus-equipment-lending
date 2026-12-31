package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record LendingDeskProfileReplaceRequest(
        @NotBlank @Size(max = 255) String deskName,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 2000) String equipmentSummary,
        @NotNull Set<@NotBlank @Size(max = 255) String> tags
) {}
