package com.example.theHang.controller;

import com.example.theHang.dto.FurnitureDTO;
import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.UpdateFurnitureRequest;
import com.example.theHang.dto.CreateFurnitureRequest;
import com.example.theHang.service.FurnitureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@Tag(name = "Furniture", description = "Manage furniture placed inside rooms, filtering, pagination, and updates")
public class FurnitureController {

    private final FurnitureService furnitureService;

    public FurnitureController(FurnitureService furnitureService) {
        this.furnitureService = furnitureService;
    }

    @Operation(
            summary = "Search and list furniture",
            description = "Supports pagination, multi-column sorting (e.g. ?sort=type,asc&sort=id,desc), and optional filters."
    )
    @GetMapping("/api/furniture")
    public ResponseEntity<PageResponse<FurnitureDTO>> getFurniture(
            @Parameter(description = "Filter by room ID")
            @RequestParam(required = false) Long roomId,
            @Parameter(description = "Filter by furniture type")
            @RequestParam(required = false) String type,
            @Parameter(description = "Filter by colour")
            @RequestParam(required = false) String colour,
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        if (roomId == null && (type == null || type.isBlank()) && (colour == null || colour.isBlank())) {
            return ResponseEntity.ok(furnitureService.getFurniture(pageable));
        }
        return ResponseEntity.ok(furnitureService.searchFurniture(roomId, type, colour, pageable));
    }

    @Operation(summary = "Get a furniture item by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Furniture item found"),
            @ApiResponse(responseCode = "404", description = "Furniture item not found")
    })
    @GetMapping("/api/furniture/{id}")
    public ResponseEntity<FurnitureDTO> getFurnitureById(
            @Parameter(description = "Furniture ID", example = "1")
            @PathVariable("id") @Positive Long id
    ) {
        return ResponseEntity.ok(furnitureService.getFurnitureById(id));
    }

    @Operation(summary = "Place new furniture in a room")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Furniture created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    @PostMapping("/api/rooms/{roomId}/furniture")
    public ResponseEntity<FurnitureDTO> createFurniture(
            @Parameter(description = "Room ID", example = "1")
            @PathVariable("roomId") @Positive Long roomId,
            @Valid @RequestBody CreateFurnitureRequest request
    ) {
        FurnitureDTO created = furnitureService.createFurniture(roomId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Update furniture placement, colour, or type")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Furniture updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Furniture item not found")
    })
    @PatchMapping("/api/furniture/{id}")
    public ResponseEntity<FurnitureDTO> updateFurniture(
            @PathVariable("id") @Positive Long id,
            @Valid @RequestBody UpdateFurnitureRequest request
    ) {
        return ResponseEntity.ok(furnitureService.updateFurniture(id, request));
    }

    @Operation(summary = "Remove a furniture item")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Furniture deleted"),
            @ApiResponse(responseCode = "404", description = "Furniture item not found")
    })
    @DeleteMapping("/api/furniture/{id}")
    public ResponseEntity<Void> deleteFurniture(
            @PathVariable("id") @Positive Long id
    ) {
        furnitureService.deleteFurniture(id);
        return ResponseEntity.noContent().build();
    }

    
}

