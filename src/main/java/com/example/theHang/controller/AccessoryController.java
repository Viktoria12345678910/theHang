package com.example.theHang.controller;

import com.example.theHang.dto.AccessoryDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.UserProfileDTO;
import com.example.theHang.service.AccessoryService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accessories")
@Validated
@Tag(name = "Accessories", description = "Manage avatar customization accessories and user assignments")
public class AccessoryController {

    private final AccessoryService accessoryService;

    public AccessoryController(AccessoryService accessoryService) {
        this.accessoryService = accessoryService;
    }

    @Operation(
            summary = "List and filter accessories",
            description = "Supports pagination, multi-column sorting (e.g. ?sort=type,asc&sort=id,desc), and optional filters."
    )
    @GetMapping
    public ResponseEntity<PageResponse<AccessoryDTO>> getAccessories(
            @Parameter(description = "Filter by accessory type")
            @RequestParam(required = false) String type,
            @Parameter(description = "Filter by pattern")
            @RequestParam(required = false) String pattern,
            @Parameter(description = "Filter by colour")
            @RequestParam(required = false) String colour,
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        if ((type == null || type.isBlank())
                && (pattern == null || pattern.isBlank())
                && (colour == null || colour.isBlank())) {
            return ResponseEntity.ok(accessoryService.getAccessories(pageable));
        }
        return ResponseEntity.ok(accessoryService.searchAccessories(type, pattern, colour, pageable));
    }

    @Operation(summary = "Get an accessory by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accessory found"),
            @ApiResponse(responseCode = "404", description = "Accessory not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AccessoryDTO> getAccessoryById(
            @Parameter(description = "Accessory ID", example = "1")
            @PathVariable("id") @Positive Long id
    ) {
        return ResponseEntity.ok(accessoryService.getAccessoryById(id));
    }

    @Operation(summary = "Create a new accessory")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Accessory created"),
            @ApiResponse(responseCode = "400", description = "Validation failed")
    })
    @PostMapping
    public ResponseEntity<AccessoryDTO> createAccessory(
            @Valid @RequestBody CreateAccessoryRequest request
    ) {
        AccessoryDTO created = accessoryService.createAccessory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update an accessory")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accessory updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Accessory not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<AccessoryDTO> updateAccessory(
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody UpdateAccessoryRequest request
    ) {
        return ResponseEntity.ok(accessoryService.updateAccessory(id, request));
    }

    @Operation(summary = "Delete an accessory")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Accessory deleted"),
            @ApiResponse(responseCode = "404", description = "Accessory not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccessory(
            @PathVariable("id") @Positive Long id
    ) {
        accessoryService.deleteAccessory(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Equip an accessory on a user profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accessory assigned"),
            @ApiResponse(responseCode = "404", description = "User or accessory not found")
    })
    @PutMapping("/{accessoryId}/users/{userId}")
    public ResponseEntity<UserProfileDTO> equipAccessory(
            @PathVariable("accessoryId") @Positive Long accessoryId,
            @PathVariable("userId") @Positive Long userId
    ) {
        return ResponseEntity.ok(accessoryService.equipAccessory(accessoryId, userId));
    }

    @Schema(description = "Request payload for creating an accessory")
    public record CreateAccessoryRequest(
            @NotBlank(message = "Type must not be blank")
            @Size(max = 64, message = "Type must be at most 64 characters")
            String type,

            List<@NotBlank String> colours,

            @Size(max = 64, message = "Pattern must be at most 64 characters")
            String pattern
    ) {}

    @Schema(description = "Request payload for updating an accessory")
    public record UpdateAccessoryRequest(
            @Size(max = 64, message = "Type must be at most 64 characters")
            String type,

            List<@NotBlank String> colours,

            @Size(max = 64, message = "Pattern must be at most 64 characters")
            String pattern
    ) {}
}

