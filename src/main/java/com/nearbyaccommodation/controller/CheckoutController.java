package com.nearbyaccommodation.controller;

import com.nearbyaccommodation.dto.AuthenticatedUser;
import com.nearbyaccommodation.dto.BookingRequest;
import com.nearbyaccommodation.entity.Booking;
import com.nearbyaccommodation.entity.Room;
import com.nearbyaccommodation.exception.ResourceNotFoundException;
import com.nearbyaccommodation.repository.RoomRepository;
import com.nearbyaccommodation.security.SessionKeys;
import com.nearbyaccommodation.service.BookingService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final RoomRepository roomRepository;
    private final BookingService bookingService;
    private final BigDecimal transportFareBaseTzs;
    private final BigDecimal transportFarePerKmTzs;

    public CheckoutController(
            RoomRepository roomRepository,
            BookingService bookingService,
            @Value("${transport.fare.base-tzs}") BigDecimal transportFareBaseTzs,
            @Value("${transport.fare.per-km-tzs}") BigDecimal transportFarePerKmTzs
    ) {
        this.roomRepository = roomRepository;
        this.bookingService = bookingService;
        this.transportFareBaseTzs = transportFareBaseTzs;
        this.transportFarePerKmTzs = transportFarePerKmTzs;
    }

    @GetMapping
    public String checkout(
            @RequestParam Long roomId,
            HttpSession session,
            Model model
    ) {
        AuthenticatedUser currentUser = getAuthenticatedUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        Room room = roomRepository.findWithAccommodationByRoomId(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + roomId));

        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setRoomId(roomId);
        bookingRequest.setCheckInDate(LocalDate.now().plusDays(1));
        bookingRequest.setCheckOutDate(LocalDate.now().plusDays(2));
        bookingRequest.setNumberOfAdults(1);
        bookingRequest.setNumberOfChildren(0);
        bookingRequest.setNumberOfRooms(1);
        bookingRequest.setTransportRequired(false);
        bookingRequest.setTransportFareTzs(BigDecimal.ZERO);

        populateCheckoutModel(model, room, bookingRequest, null);
        return "checkout";
    }

    @PostMapping
    public String submitBooking(
            @Valid @ModelAttribute("bookingRequest") BookingRequest bookingRequest,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        AuthenticatedUser currentUser = getAuthenticatedUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        Room room = roomRepository.findWithAccommodationByRoomId(bookingRequest.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + bookingRequest.getRoomId()));

        if (bindingResult.hasErrors()) {
            populateCheckoutModel(model, room, bookingRequest, "Please correct the booking details and submit again.");
            return "checkout";
        }

        Booking booking = bookingService.createBooking(bookingRequest, currentUser.userId());
        redirectAttributes.addFlashAttribute("bookingSuccessMessage", "Booking submitted successfully. Booking number: " + booking.getBookingId());
        return "redirect:/checkout?roomId=" + bookingRequest.getRoomId();
    }

    private AuthenticatedUser getAuthenticatedUser(HttpSession session) {
        Object user = session.getAttribute(SessionKeys.AUTHENTICATED_USER);
        return user instanceof AuthenticatedUser authenticatedUser ? authenticatedUser : null;
    }

    private void populateCheckoutModel(Model model, Room room, BookingRequest bookingRequest, String errorMessage) {
        model.addAttribute("room", room);
        model.addAttribute("accommodation", room.getAccommodation());
        model.addAttribute("bookingRequest", bookingRequest);
        model.addAttribute("transportFareBaseTzs", transportFareBaseTzs);
        model.addAttribute("transportFarePerKmTzs", transportFarePerKmTzs);
        model.addAttribute("errorMessage", errorMessage);
    }
}
