package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class EquipmentItemPatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "must not be blank")
    @Size(max = 255)
    private String assetName;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "must not be blank")
    @Size(max = 2000)
    private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    private Set<@NotBlank @Size(max = 255) String> tags;

    @JsonSetter(nulls = Nulls.FAIL)
    @Positive
    private Long ownerId;

    public String assetName() {
        return assetName;
    }

    public String description() {
        return description;
    }

    public Set<String> tags() {
        return tags;
    }

    public Long ownerId() {
        return ownerId;
    }
}
