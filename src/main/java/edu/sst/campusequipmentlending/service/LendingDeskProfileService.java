package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePageResponse;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.DuplicateLendingDeskProfileEmailException;
import edu.sst.campusequipmentlending.exception.LendingDeskProfileNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository profiles;

    public LendingDeskProfileService(LendingDeskProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        String email = availableEmail(request.email(), null);
        LendingDeskProfile profile = new LendingDeskProfile(request.deskName(), email, request.equipmentSummary(),
                new LinkedHashSet<>(request.tags()));
        return save(profile);
    }

    public LendingDeskProfilePageResponse findAll(int page, int size) {
        return LendingDeskProfilePageResponse.from(CollectionQueries.fetch(page, size, profiles::findAll)
                .map(LendingDeskProfileService::response));
    }

    public LendingDeskProfileResponse findById(Long id) {
        return response(requireProfile(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        String email = availableEmail(request.email(), id);
        profile.update(request.deskName(), email, request.equipmentSummary(), new LinkedHashSet<>(request.tags()));
        return save(profile);
    }

    @Transactional
    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        String email = request.email() == null ? profile.getEmail() : availableEmail(request.email(), id);
        profile.update(
                Objects.requireNonNullElse(request.deskName(), profile.getDeskName()),
                email,
                Objects.requireNonNullElse(request.equipmentSummary(), profile.getEquipmentSummary()),
                request.tags() == null ? profile.getTags() : new LinkedHashSet<>(request.tags())
        );
        return save(profile);
    }

    public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
        String trimmedTag = CollectionQueries.searchTag(tag);
        return LendingDeskProfilePageResponse.from(CollectionQueries.fetch(page, size,
                pageable -> profiles.findDistinctByTag(trimmedTag, pageable)).map(LendingDeskProfileService::response));
    }

    private LendingDeskProfile requireProfile(Long id) {
        CollectionQueries.checkId(id);
        return profiles.findById(id).orElseThrow(() -> new LendingDeskProfileNotFoundException(id));
    }

    private String availableEmail(String email, Long currentId) {
        String normalized = email.toLowerCase(Locale.ROOT);
        profiles.findByEmailIgnoreCase(normalized)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateLendingDeskProfileEmailException();
                });
        return normalized;
    }

    private LendingDeskProfileResponse save(LendingDeskProfile profile) {
        try {
            return response(profiles.saveAndFlush(profile));
        } catch (DataIntegrityViolationException error) {
            if (error.getCause() instanceof ConstraintViolationException violation
                    && violation.getConstraintName() != null
                    && violation.getConstraintName().toLowerCase(Locale.ROOT)
                            .contains(LendingDeskProfile.EMAIL_CONSTRAINT)) {
                throw new DuplicateLendingDeskProfileEmailException();
            }
            throw error;
        }
    }

    private static LendingDeskProfileResponse response(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(profile.getId(), profile.getDeskName(), profile.getEmail(),
                profile.getEquipmentSummary(), Set.copyOf(profile.getTags()));
    }
}
