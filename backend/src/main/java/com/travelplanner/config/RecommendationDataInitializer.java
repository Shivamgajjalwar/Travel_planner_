package com.travelplanner.config;

import com.travelplanner.entity.CostLevel;
import com.travelplanner.entity.InterestType;
import com.travelplanner.entity.RecommendationCategory;
import com.travelplanner.entity.RecommendationItem;
import com.travelplanner.entity.TravelType;
import com.travelplanner.repository.RecommendationItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Runs once on startup and seeds the recommendation_items table (and its two
 * collection tables) if it's empty. Includes:
 *  - generic items (destination = null) covering every example bucket from
 *    the spec: Nature+Low budget, Luxury, Adventure, Culture, Family - so
 *    the engine always has something to recommend for any destination.
 *  - a couple of destination-specific catalogs (Goa, Manali) to show the
 *    destination-match bonus actually taking effect over the generic items.
 */
@Component
public class RecommendationDataInitializer implements CommandLineRunner {

    private final RecommendationItemRepository recommendationItemRepository;

    public RecommendationDataInitializer(RecommendationItemRepository recommendationItemRepository) {
        this.recommendationItemRepository = recommendationItemRepository;
    }

    @Override
    public void run(String... args) {

        if (recommendationItemRepository.count() > 0) {
            return;
        }

        recommendationItemRepository.saveAll(buildCatalog());
    }

    private List<RecommendationItem> buildCatalog() {
        return List.of(

                // ---------- Nature + Low budget ----------
                item("Public Park Stroll", "Relaxed walk through a local public park, free to enter.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.LOW,
                        Set.of(InterestType.NATURE, InterestType.RELAXATION), Set.of(), 1, 4.0),
                item("Guided Hiking Trail", "Half-day guided hike through nearby scenic trails.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.LOW,
                        Set.of(InterestType.NATURE, InterestType.ADVENTURE), Set.of(), 2, 4.2),
                item("Waterfall Viewpoint Trip", "Short trip to a nearby waterfall, ideal for a nature break.",
                        RecommendationCategory.TOURIST_PLACE, null, CostLevel.LOW,
                        Set.of(InterestType.NATURE), Set.of(), 1, 4.3),

                // ---------- Luxury ----------
                item("5-Star Resort Stay", "Premium resort with spa, pool and concierge service.",
                        RecommendationCategory.HOTEL, null, CostLevel.HIGH,
                        Set.of(InterestType.LUXURY, InterestType.RELAXATION),
                        Set.of(TravelType.COUPLE, TravelType.FAMILY, TravelType.BUSINESS), 1, 4.7),
                item("Fine Dining Experience", "Multi-course tasting menu at a top-rated restaurant.",
                        RecommendationCategory.RESTAURANT, null, CostLevel.HIGH,
                        Set.of(InterestType.LUXURY, InterestType.FOOD), Set.of(), 1, 4.6),
                item("Premium Guided City Tour", "Private guide and chauffeured transport to top attractions.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.HIGH,
                        Set.of(InterestType.LUXURY), Set.of(), 1, 4.5),

                // ---------- Adventure ----------
                item("Trekking Expedition", "Multi-day trek through hilly or mountainous terrain.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.MEDIUM,
                        Set.of(InterestType.ADVENTURE, InterestType.NATURE),
                        Set.of(TravelType.SOLO, TravelType.FRIENDS), 3, 4.4),
                item("River Rafting", "Guided white-water rafting session with safety equipment included.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.MEDIUM,
                        Set.of(InterestType.ADVENTURE), Set.of(TravelType.FRIENDS, TravelType.SOLO), 1, 4.3),
                item("Camping Under the Stars", "Overnight campsite stay with bonfire and basic amenities.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.LOW,
                        Set.of(InterestType.ADVENTURE, InterestType.NATURE),
                        Set.of(TravelType.FRIENDS, TravelType.FAMILY), 1, 4.1),

                // ---------- Culture ----------
                item("City Museum Visit", "Explore local history and art at the main city museum.",
                        RecommendationCategory.TOURIST_PLACE, null, CostLevel.LOW,
                        Set.of(InterestType.CULTURE), Set.of(), 1, 4.2),
                item("Heritage Temple Tour", "Guided tour of historic temples and religious sites.",
                        RecommendationCategory.TOURIST_PLACE, null, CostLevel.LOW,
                        Set.of(InterestType.CULTURE), Set.of(), 1, 4.3),
                item("Heritage Walk", "Walking tour through the old town's heritage buildings.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.LOW,
                        Set.of(InterestType.CULTURE), Set.of(), 1, 4.0),

                // ---------- Family ----------
                item("City Zoo Visit", "Family-friendly zoo with a wide range of animal exhibits.",
                        RecommendationCategory.TOURIST_PLACE, null, CostLevel.LOW,
                        Set.of(InterestType.FAMILY), Set.of(TravelType.FAMILY), 1, 4.1),
                item("Beach Day Out", "Relaxed beach day suitable for children and adults alike.",
                        RecommendationCategory.TOURIST_PLACE, null, CostLevel.LOW,
                        Set.of(InterestType.FAMILY, InterestType.RELAXATION),
                        Set.of(TravelType.FAMILY, TravelType.COUPLE), 1, 4.4),
                item("Family Theme Park", "Theme park with rides suitable for all ages.",
                        RecommendationCategory.ACTIVITY, null, CostLevel.MEDIUM,
                        Set.of(InterestType.FAMILY), Set.of(TravelType.FAMILY), 1, 4.5),

                // ---------- Mid/low-tier hotel & restaurant fallback ----------
                item("Comfort City Hotel", "Well-rated 3-star hotel centrally located near attractions.",
                        RecommendationCategory.HOTEL, null, CostLevel.MEDIUM,
                        Set.of(InterestType.RELAXATION, InterestType.FAMILY),
                        Set.of(TravelType.SOLO, TravelType.COUPLE, TravelType.FAMILY, TravelType.FRIENDS), 1, 4.2),
                item("Budget Backpacker Hostel", "Affordable dorm and private rooms, popular with solo travelers.",
                        RecommendationCategory.HOTEL, null, CostLevel.LOW,
                        Set.of(InterestType.ADVENTURE), Set.of(TravelType.SOLO, TravelType.FRIENDS), 1, 3.9),
                item("Local Thali Restaurant", "Home-style regional meals at an affordable price.",
                        RecommendationCategory.RESTAURANT, null, CostLevel.LOW,
                        Set.of(InterestType.FOOD, InterestType.FAMILY), Set.of(), 1, 4.1),
                item("Rooftop Casual Dining", "Mid-range rooftop restaurant with local and continental dishes.",
                        RecommendationCategory.RESTAURANT, null, CostLevel.MEDIUM,
                        Set.of(InterestType.FOOD), Set.of(), 1, 4.3),

                // ---------- Goa-specific ----------
                item("Goa Beach Shack Hopping", "Visit multiple beach shacks along the Goan coastline.",
                        RecommendationCategory.ACTIVITY, "Goa", CostLevel.LOW,
                        Set.of(InterestType.NATURE, InterestType.RELAXATION, InterestType.FAMILY), Set.of(), 1, 4.4),
                item("Goa Water Sports Package", "Jet-ski, parasailing and banana boat rides at Calangute.",
                        RecommendationCategory.ACTIVITY, "Goa", CostLevel.MEDIUM,
                        Set.of(InterestType.ADVENTURE), Set.of(TravelType.FRIENDS, TravelType.COUPLE), 1, 4.3),
                item("Fort Aguada", "Historic Portuguese-era fort with coastal views.",
                        RecommendationCategory.TOURIST_PLACE, "Goa", CostLevel.LOW,
                        Set.of(InterestType.CULTURE), Set.of(), 1, 4.2),
                item("Goa Beachfront Resort", "Luxury beachfront resort with private pool access.",
                        RecommendationCategory.HOTEL, "Goa", CostLevel.HIGH,
                        Set.of(InterestType.LUXURY, InterestType.RELAXATION),
                        Set.of(TravelType.COUPLE, TravelType.FAMILY), 2, 4.6),
                item("Goan Seafood Shack", "Fresh local seafood served right on the beach.",
                        RecommendationCategory.RESTAURANT, "Goa", CostLevel.MEDIUM,
                        Set.of(InterestType.FOOD), Set.of(), 1, 4.5),

                // ---------- Manali-specific ----------
                item("Solang Valley Trek", "Scenic trek through Solang Valley with mountain views.",
                        RecommendationCategory.ACTIVITY, "Manali", CostLevel.MEDIUM,
                        Set.of(InterestType.ADVENTURE, InterestType.NATURE),
                        Set.of(TravelType.SOLO, TravelType.FRIENDS), 2, 4.5),
                item("Rohtang Pass Excursion", "Day trip to the snow-covered Rohtang Pass.",
                        RecommendationCategory.TOURIST_PLACE, "Manali", CostLevel.MEDIUM,
                        Set.of(InterestType.NATURE, InterestType.ADVENTURE), Set.of(), 1, 4.4),
                item("Manali Mountain Resort", "Cosy mountain-view resort with bonfire evenings.",
                        RecommendationCategory.HOTEL, "Manali", CostLevel.MEDIUM,
                        Set.of(InterestType.NATURE, InterestType.RELAXATION),
                        Set.of(TravelType.COUPLE, TravelType.FAMILY), 1, 4.3),
                item("Hidimba Devi Temple", "Ancient cave temple set among cedar forests.",
                        RecommendationCategory.TOURIST_PLACE, "Manali", CostLevel.LOW,
                        Set.of(InterestType.CULTURE), Set.of(), 1, 4.2),
                item("Manali Himachali Cuisine", "Traditional Himachali thali in a local restaurant.",
                        RecommendationCategory.RESTAURANT, "Manali", CostLevel.LOW,
                        Set.of(InterestType.FOOD), Set.of(), 1, 4.1)
        );
    }

    private RecommendationItem item(String name, String description, RecommendationCategory category,
                                     String destination, CostLevel costLevel, Set<InterestType> interests,
                                     Set<TravelType> travelTypes, int minDurationDays, double rating) {

        return RecommendationItem.builder()
                .name(name)
                .description(description)
                .category(category)
                .destination(destination)
                .costLevel(costLevel)
                .interestTags(interests)
                .suitableTravelTypes(travelTypes)
                .minDurationDays(minDurationDays)
                .rating(rating)
                .build();
    }
}
