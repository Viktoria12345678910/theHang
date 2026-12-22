package com.example.theHang.controller;

import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.UserProfileDTO;
import com.example.theHang.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Validated
@Tag(name = "Users", description = "Manage user profiles, guest accounts, and avatar customization")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "List and search users",
            description = "Supports pagination, multi-column sorting, and optional filtering by nickname or avatar colour."
    )
    @GetMapping
    public ResponseEntity<PageResponse<UserProfileDTO>> getUsers(
            @Parameter(description = "Filter by nickname")
            @RequestParam(required = false) String nickname,
            @Parameter(description = "Filter by avatar colour")
            @RequestParam(required = false) String avatarColour,
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        if ((nickname == null || nickname.isBlank()) && (avatarColour == null || avatarColour.isBlank())) {
            return ResponseEntity.ok(userService.getUsers(pageable));
        }
        return ResponseEntity.ok(userService.searchUsers(nickname, avatarColour, pageable));
    }

    @Operation(summary = "Get a user profile by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User profile found"),
            @ApiResponse(responseCode = "404", description = "User profile not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileDTO> getUserById(
            @Parameter(description = "User ID", example = "1")
            @PathVariable("id") @Positive Long id
    ) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Create a user profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User profile created"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PostMapping
    public ResponseEntity<UserProfileDTO> createUser(
            @Valid @RequestBody CreateUserRequest request
    ) {
        UserProfileDTO created = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update a user profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User profile updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "User profile not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<UserProfileDTO> updateUser(
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @Operation(summary = "Delete a user profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User profile deleted"),
            @ApiResponse(responseCode = "404", description = "User profile not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable("id") @Positive Long id
    ) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Schema(description = "Request payload for creating a user profile")
    public record CreateUserRequest(
            @NotBlank(message = "Nickname must not be blank")
            @Size(max = 64, message = "Nickname must be at most 64 characters")
            String nickname,

            @Size(max = 32, message = "Avatar colour must be at most 32 characters")
            String avatarColour,

            Boolean permanent
    ) {}

    @Schema(description = "Request payload for updating a user profile")
    public record UpdateUserRequest(
            @Size(max = 64, message = "Nickname must be at most 64 characters")
            String nickname,

            @Size(max = 32, message = "Avatar colour must be at most 32 characters")
            String avatarColour,

            Boolean permanent
    ) {}
}
