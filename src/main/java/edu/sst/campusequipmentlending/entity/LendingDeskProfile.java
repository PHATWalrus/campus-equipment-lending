package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = LendingDeskProfile.EMAIL_CONSTRAINT, columnNames = "email"))
public class LendingDeskProfile {
    public static final String EMAIL_CONSTRAINT = "uk_lending_desk_profile_email";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String deskName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false, length = 2000)
    private String equipmentSummary;

    @ElementCollection
    @CollectionTable(name = "lending_desk_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new LinkedHashSet<>();

    protected LendingDeskProfile() {}

    public LendingDeskProfile(String deskName, String email, String equipmentSummary, Set<String> tags) {
        update(deskName, email, equipmentSummary, tags);
    }

    public void update(String deskName, String email, String equipmentSummary, Set<String> tags) {
        this.deskName = deskName;
        this.email = email;
        this.equipmentSummary = equipmentSummary;
        if (this.tags != tags) {
            this.tags.clear();
            this.tags.addAll(tags);
        }
    }

    public Long getId() {
        return id;
    }

    public String getDeskName() {
        return deskName;
    }

    public String getEmail() {
        return email;
    }

    public String getEquipmentSummary() {
        return equipmentSummary;
    }

    public Set<String> getTags() {
        return tags;
    }
}
