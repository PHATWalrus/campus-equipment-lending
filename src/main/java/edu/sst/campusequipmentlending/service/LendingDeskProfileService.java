package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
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
        return save(new LendingDeskProfile(request.deskName(), email, request.equipmentSummary(), request.tags()));
    }

    public List<LendingDeskProfileResponse> findAll() {
        return profiles.findAll().stream().map(LendingDeskProfileService::response).toList();
    }

    public LendingDeskProfileResponse findById(Long id) {
        return response(requireProfile(id));
    }

    @Transactional
    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = requireProfile(id);
        String email = availableEmail(request.email(), id);
        profile.update(request.deskName(), email, request.equipmentSummary(), request.tags());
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
                Objects.requireNonNullElse(request.tags(), profile.getTags())
        );
        return save(profile);
    }

    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        return profiles.findDistinctByTag(tag).stream().map(LendingDeskProfileService::response).toList();
    }

    private LendingDeskProfile requireProfile(Long id) {
        return profiles.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Lending desk profile " + id + " was not found"));
    }

    private String availableEmail(String email, Long currentId) {
        String normalized = email.toLowerCase(Locale.ROOT);
        profiles.findByEmailIgnoreCase(normalized)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw emailConflict(null);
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
                throw emailConflict(error);
            }
            throw error;
        }
    }

    private static ResponseStatusException emailConflict(Throwable cause) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists", cause);
    }

    private static LendingDeskProfileResponse response(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(profile.getId(), profile.getDeskName(), profile.getEmail(),
                profile.getEquipmentSummary(), Set.copyOf(profile.getTags()));
    }
}
