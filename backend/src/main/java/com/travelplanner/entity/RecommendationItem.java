package com.travelplanner.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * A single catalog entry (an activity, restaurant, tourist place or hotel)
 * that the recommendation engine scores against an incoming request.
 * destination == null marks a generic item usable for ANY destination -
 * this is what keeps the engine from ever returning an empty category just
 * because the user typed a destination that isn't specifically seeded.
 */
@Entity
@Table(name = "recommendation_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RecommendationCategory category;

    @Column(length = 100)
    private String destination;

    @Enumerated(EnumType.STRING)
    @Column(name = "cost_level", nullable = false, length = 20)
    private CostLevel costLevel;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recommendation_item_interests",
            joinColumns = @JoinColumn(name = "recommendation_item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "interest", length = 30)
    private Set<InterestType> interestTags = new HashSet<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recommendation_item_travel_types",
            joinColumns = @JoinColumn(name = "recommendation_item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "travel_type", length = 20)
    private Set<TravelType> suitableTravelTypes = new HashSet<>();

    @Builder.Default
    @Column(name = "min_duration_days", nullable = false)
    private Integer minDurationDays = 1;

    @Builder.Default
    @Column(nullable = false)
    private Double rating = 4.0;
}
