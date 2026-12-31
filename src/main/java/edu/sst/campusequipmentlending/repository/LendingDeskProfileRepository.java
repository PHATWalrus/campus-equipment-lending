package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {
    // Lab 02 could store padding that Lab 03 trims from search terms.
    String TAG_MATCH = " where lower(cast(function('regexp_replace', tag, "
            + "'^\\p{javaWhitespace}+|\\p{javaWhitespace}+$', '') as string)) = lower(:tag)";

    Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct profile from LendingDeskProfile profile join profile.tags tag" + TAG_MATCH,
            countQuery = "select count(distinct profile.id) from LendingDeskProfile profile join profile.tags tag" + TAG_MATCH)
    Page<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
