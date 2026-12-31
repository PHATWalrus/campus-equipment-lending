package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record EquipmentItemReplaceRequest(
        @NotBlank @Size(max = 255) String assetName,
        @NotBlank @Size(max = 2000) String description,
        @NotNull Set<@NotBlank @Size(max = 255) String> tags,
        @NotNull @Positive Long ownerId
) {}
