package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {
    // Lab 02 could store padding that Lab 03 trims from search terms.
    String TAG_MATCH = " where lower(cast(function('regexp_replace', tag, "
            + "'^\\p{javaWhitespace}+|\\p{javaWhitespace}+$', '') as string)) = lower(:tag)";

    @Query(value = "select distinct item from EquipmentItem item join item.tags tag" + TAG_MATCH,
            countQuery = "select count(distinct item.id) from EquipmentItem item join item.tags tag" + TAG_MATCH)
    Page<EquipmentItem> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<EquipmentItem> findByOwner_Id(Long ownerId, Pageable pageable);
}
