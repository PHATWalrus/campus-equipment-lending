package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class LendingDeskProfilePatchRequest {
    @Size(min = 2, max = 100)
    private String deskName;

    @Email @Size(min = 1, max = 254)
    private String email;

    @Size(min = 5, max = 1000)
    private String equipmentSummary;

    @Size(max = 10)
    private List<@NotBlank @Size(max = 40) String> tags;

    @JsonSetter(nulls = Nulls.FAIL)
    public void setDeskName(String deskName) {
        this.deskName = RequestText.trim(deskName);
    }

    public String deskName() {
        return deskName;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEmail(String email) {
        this.email = RequestText.trim(email);
    }

    public String email() {
        return email;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setEquipmentSummary(String equipmentSummary) {
        this.equipmentSummary = RequestText.trim(equipmentSummary);
    }

    public String equipmentSummary() {
        return equipmentSummary;
    }

    @JsonSetter(nulls = Nulls.FAIL)
    public void setTags(List<String> tags) {
        this.tags = RequestText.trimTags(tags);
    }

    public List<String> tags() {
        return tags;
    }
}
