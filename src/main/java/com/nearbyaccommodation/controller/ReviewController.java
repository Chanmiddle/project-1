package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.entity.Accommodation;
import com.nearbyaccommodation.entity.Review;
import com.nearbyaccommodation.entity.User;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.AccommodationRepository;
import com.nearbyaccommodation.repository.ReviewRepository;
import com.nearbyaccommodation.repository.UserRepository;
import com.nearbyaccommodation.security.SessionKeys;
import jakarta.servlet.http.HttpSession;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/accommodations/{id}/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final AccommodationRepository accommodationRepository;
    private final UserRepository userRepository;

    public ReviewController(ReviewRepository reviewRepository, AccommodationRepository accommodationRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.accommodationRepository = accommodationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getReviews(@PathVariable Long id) {
        accommodationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation not found with id: " + id));

        List<Review> reviews = reviewRepository.findByAccommodationAccommodationIdOrderByCreatedAtDesc(id);
        List<Map<String, Object>> result = reviews.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("reviewId", r.getReviewId());
            m.put("rating", r.getRating());
            m.put("comment", r.getComment());
            m.put("createdAt", r.getCreatedAt().toString());
            m.put("userName", r.getUser().getFirstName() + " " + r.getUser().getLastName());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public String submitReview(
            @PathVariable Long id,
            @RequestParam int rating,
            @RequestParam(required = false) String comment,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        AuthenticatedUser currentUser = getAuthenticatedUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        Accommodation accommodation = accommodationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accommodation not found with id: " + id));

        User user = userRepository.findById(currentUser.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Review review = new Review();
        review.setAccommodation(accommodation);
        review.setUser(user);
        review.setRating(Math.max(1, Math.min(5, rating)));
        review.setComment(comment != null ? comment.trim() : null);
        review.setCreatedAt(Instant.now());

        reviewRepository.save(review);

        redirectAttributes.addFlashAttribute("reviewSuccess", "Thank you for your review!");
        return "redirect:/accommodations/" + id + "/rooms";
    }

    private AuthenticatedUser getAuthenticatedUser(HttpSession session) {
        Object user = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        return user instanceof AuthenticatedUser authenticatedUser ? authenticatedUser : null;
    }
}
