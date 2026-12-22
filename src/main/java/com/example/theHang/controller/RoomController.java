package com.example.theHang.controller;

import com.example.theHang.dto.PageResponse;
import com.example.theHang.dto.RoomDTO;
import com.example.theHang.service.RoomService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PatchMapping;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import com.example.theHang.dto.UpdateRoomRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "Manage virtual hangout rooms, wall colours, and room layouts")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @Operation(
            summary = "List rooms with pagination, filters, and multi-field sorting",
            description = "Supports ?page=0&size=10&sort=wallColour,asc&sort=id,desc plus optional filter parameters."
    )
    @GetMapping
    public ResponseEntity<PageResponse<RoomDTO>> getAllRooms(
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(roomService.getRooms(pageable));
    }

    @Operation(summary = "Get a room by ID including its placed furniture")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room found"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RoomDTO> getRoomById(@PathVariable("id") Long roomId){
      return ResponseEntity.ok(roomService.getRoomById(roomId));
    }

    @Operation(summary = "Get a room by owner Id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room found"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<RoomDTO> getRoomByOwnerId(@PathVariable("ownerId") Long ownerId){
      return ResponseEntity.ok(roomService.getRoomByOwnerId(ownerId));
    }

    @PatchMapping("/{id}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room updated"),
            @ApiResponse(responseCode = "400", description = "Invalid wall colour format"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public ResponseEntity<RoomDTO> updateRoom(
        @PathVariable @Positive Long roomId,
        @Valid @RequestBody UpdateRoomRequest request
      ) {
          return ResponseEntity.ok(roomService.updateRoom(roomId, request));
      }

    @PatchMapping("/owner/{ownerId}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room updated"),
            @ApiResponse(responseCode = "400", description = "Invalid wall colour format"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public ResponseEntity<RoomDTO> updateRoomByOwnerId(
        @PathVariable("ownerId") @Positive Long ownerId,
        @Valid @RequestBody UpdateRoomRequest request
      ) {
          return ResponseEntity.ok(roomService.updateRoomByOwnerId(ownerId, request));
      }

    @PatchMapping("{Id}/reset")
    public ResponseEntity<RoomDTO> resetRoom(@PathVariable("id") @Positive Long roomId){
      return ResponseEntity.ok(roomService.resetRoom(roomId));
    }
}

