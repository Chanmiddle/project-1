package com.nearbyaccommodation.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.entity.Accommodation;
import com.nearbyaccommodation.entity.Review;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.AccommodationRepository;
import com.nearbyaccommodation.repository.ReviewRepository;
import com.nearbyaccommodation.repository.RoomRepository;
import com.nearbyaccommodation.security.SessionKeys;
import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/accommodations")
public class RoomPageController {

    private final AccommodationRepository accommodationRepository;
    private final RoomRepository roomRepository;
    private final ReviewRepository reviewRepository;
    private final ObjectMapper objectMapper;

    public RoomPageController(AccommodationRepository accommodationRepository, RoomRepository roomRepository, ReviewRepository reviewRepository, ObjectMapper objectMapper) {
        this.accommodationRepository = accommodationRepository;
        this.roomRepository = roomRepository;
        this.reviewRepository = reviewRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/{id}/rooms")
    public String rooms(@PathVariable Long id, Model model, HttpSession session) {
        Accommodation accommodation = accommodationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation not found with id: " + id));
        List<Review> reviews = reviewRepository.findByAccommodationAccommodationIdOrderByCreatedAtDesc(id);
        double avgRating = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);

        model.addAttribute("accommodation", accommodation);
        model.addAttribute("rooms", roomRepository.findByAccommodationAccommodationIdOrderByPriceTzsAsc(id));
        model.addAttribute("galleryPhotoList", parseJsonArray(accommodation.getGalleryPhotos()));
        model.addAttribute("amenityList", parseJsonArray(accommodation.getAmenities()));
        model.addAttribute("reviews", reviews);
        model.addAttribute("avgRating", Math.round(avgRating * 10) / 10.0);
        model.addAttribute("reviewCount", reviews.size());
        model.addAttribute("currentUser", getAuthenticatedUser(session));
        return "rooms";
    }

    private AuthenticatedUser getAuthenticatedUser(HttpSession session) {
        Object user = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        return user instanceof AuthenticatedUser authenticatedUser ? authenticatedUser : null;
    }

    private List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
