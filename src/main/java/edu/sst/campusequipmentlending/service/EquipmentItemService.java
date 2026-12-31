package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPageResponse;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.EquipmentItemNotFoundException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EquipmentItemService {
    private final EquipmentItemRepository listings;
    private final LendingDeskProfileRepository profiles;

    public EquipmentItemService(EquipmentItemRepository listings, LendingDeskProfileRepository profiles) {
        this.listings = listings;
        this.profiles = profiles;
    }

    @Transactional
    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        LendingDeskProfile owner = requireOwner(request.ownerId());
        EquipmentItem item = new EquipmentItem(request.assetName(), request.description(),
                new LinkedHashSet<>(request.tags()), owner);
        return response(listings.save(item));
    }

    public EquipmentItemPageResponse findAll(int page, int size) {
        return EquipmentItemPageResponse.from(CollectionQueries.fetch(page, size, listings::findAll)
                .map(EquipmentItemService::response));
    }

    public EquipmentItemResponse findById(Long id) {
        return response(requireListing(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem listing = requireListing(id);
        LendingDeskProfile owner = requireOwner(request.ownerId());
        listing.update(request.assetName(), request.description(), new LinkedHashSet<>(request.tags()), owner);
        return response(listings.save(listing));
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem listing = requireListing(id);
        LendingDeskProfile owner = request.ownerId() == null ? listing.getOwner() : requireOwner(request.ownerId());
        listing.update(
                Objects.requireNonNullElse(request.assetName(), listing.getAssetName()),
                Objects.requireNonNullElse(request.description(), listing.getDescription()),
                request.tags() == null ? listing.getTags() : new LinkedHashSet<>(request.tags()),
                owner
        );
        return response(listings.save(listing));
    }

    public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
        String trimmedTag = CollectionQueries.searchTag(tag);
        return EquipmentItemPageResponse.from(CollectionQueries.fetch(page, size,
                pageable -> listings.findDistinctByTag(trimmedTag, pageable)).map(EquipmentItemService::response));
    }

    public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
        requireOwner(ownerId);
        return EquipmentItemPageResponse.from(CollectionQueries.fetch(page, size,
                pageable -> listings.findByOwner_Id(ownerId, pageable)).map(EquipmentItemService::response));
    }

    private EquipmentItem requireListing(Long id) {
        CollectionQueries.checkId(id);
        return listings.findById(id).orElseThrow(() -> new EquipmentItemNotFoundException(id));
    }

    private LendingDeskProfile requireOwner(Long id) {
        CollectionQueries.checkId(id);
        return profiles.findById(id).orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
    }

    private static EquipmentItemResponse response(EquipmentItem listing) {
        return new EquipmentItemResponse(listing.getId(), listing.getAssetName(), listing.getDescription(),
                Set.copyOf(listing.getTags()), listing.getOwner().getId());
    }
}
