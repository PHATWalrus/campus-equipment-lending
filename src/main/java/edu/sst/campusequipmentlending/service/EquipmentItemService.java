package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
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
        return response(listings.save(new EquipmentItem(request.assetName(), request.description(), request.tags(), owner)));
    }

    public List<EquipmentItemResponse> findAll() {
        return listings.findAll().stream().map(EquipmentItemService::response).toList();
    }

    public EquipmentItemResponse findById(Long id) {
        return response(requireListing(id));
    }

    @Transactional
    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem listing = requireListing(id);
        listing.update(request.assetName(), request.description(), request.tags(), requireOwner(request.ownerId()));
        return response(listings.save(listing));
    }

    @Transactional
    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem listing = requireListing(id);
        LendingDeskProfile owner = request.ownerId() == null ? listing.getOwner() : requireOwner(request.ownerId());
        listing.update(
                Objects.requireNonNullElse(request.assetName(), listing.getAssetName()),
                Objects.requireNonNullElse(request.description(), listing.getDescription()),
                Objects.requireNonNullElse(request.tags(), listing.getTags()),
                owner
        );
        return response(listings.save(listing));
    }

    public List<EquipmentItemResponse> searchByTag(String tag) {
        return listings.findDistinctByTag(tag).stream().map(EquipmentItemService::response).toList();
    }

    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return listings.findByOwner_Id(ownerId).stream().map(EquipmentItemService::response).toList();
    }

    private EquipmentItem requireListing(Long id) {
        return listings.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipment item " + id + " was not found"));
    }

    private LendingDeskProfile requireOwner(Long id) {
        return profiles.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Lending desk profile " + id + " was not found"));
    }

    private static EquipmentItemResponse response(EquipmentItem listing) {
        return new EquipmentItemResponse(listing.getId(), listing.getAssetName(), listing.getDescription(),
                Set.copyOf(listing.getTags()), listing.getOwner().getId());
    }
}
