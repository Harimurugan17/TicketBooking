package com.ticketbooking.controller;

import com.ticketbooking.domain.entity.User;
import com.ticketbooking.dto.response.BookingResponse;
import com.ticketbooking.service.BookingService;
import com.ticketbooking.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Profile")
public class UserController {

    private final UserService userService;
    private final BookingService bookingService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<Map<String, Object>> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "fullName", user.getFullName(),
                "phone", user.getPhone() != null ? user.getPhone() : "",
                "role", user.getRole()
        ));
    }

    @GetMapping("/me/bookings")
    @Operation(summary = "Get current user order history")
    public ResponseEntity<List<BookingResponse>> getOrderHistory(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(bookingService.getOrderHistory(userDetails.getUsername()));
    }

    @PatchMapping("/me")
    @Operation(summary = "Update current user profile (name & phone)")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> body) {
        User updated = userService.updateProfile(
                userDetails.getUsername(),
                body.get("fullName"),
                body.get("phone"));
        return ResponseEntity.ok(Map.of(
                "id",       updated.getId(),
                "email",    updated.getEmail(),
                "fullName", updated.getFullName(),
                "phone",    updated.getPhone() != null ? updated.getPhone() : "",
                "role",     updated.getRole()
        ));
    }
}
