package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class EquipmentItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String assetName;

    @Column(nullable = false, length = 2000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "equipment_item_tags", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private LendingDeskProfile owner;

    protected EquipmentItem() {}

    public EquipmentItem(String assetName, String description, Set<String> tags, LendingDeskProfile owner) {
        update(assetName, description, tags, owner);
    }

    public void update(String assetName, String description, Set<String> tags, LendingDeskProfile owner) {
        this.assetName = assetName;
        this.description = description;
        this.owner = owner;
        if (this.tags != tags) {
            this.tags.clear();
            this.tags.addAll(tags);
        }
    }

    public Long getId() {
        return id;
    }

    public String getAssetName() {
        return assetName;
    }

    public String getDescription() {
        return description;
    }

    public Set<String> getTags() {
        return tags;
    }

    public LendingDeskProfile getOwner() {
        return owner;
    }
}
