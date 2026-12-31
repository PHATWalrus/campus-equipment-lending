package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class LendingDeskProfilePatchRequest {
    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "must not be blank")
    @Size(max = 255)
    private String deskName;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "must not be blank")
    @Email
    @Size(max = 255)
    private String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "must not be blank")
    @Size(max = 2000)
    private String equipmentSummary;

    @JsonSetter(nulls = Nulls.FAIL)
    private Set<@NotBlank @Size(max = 255) String> tags;

    public String deskName() {
        return deskName;
    }

    public String email() {
        return email;
    }

    public String equipmentSummary() {
        return equipmentSummary;
    }

    public Set<String> tags() {
        return tags;
    }
}
