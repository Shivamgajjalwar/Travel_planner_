package com.travelplanner.repository;

import com.travelplanner.entity.RecommendationCategory;
import com.travelplanner.entity.RecommendationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecommendationItemRepository extends JpaRepository<RecommendationItem, Long> {

    /**
     * Returns every item in the given category that either matches the
     * requested destination (case-insensitive) OR is a generic item
     * (destination is null). Doing this in one query means the scorer
     * always has candidates to rank, even for a destination that was
     * never specifically seeded.
     */
    @Query("select r from RecommendationItem r "
            + "where r.category = :category "
            + "and (r.destination is null or lower(r.destination) = lower(:destination))")
    List<RecommendationItem> findCandidates(@Param("category") RecommendationCategory category,
                                             @Param("destination") String destination);
}
