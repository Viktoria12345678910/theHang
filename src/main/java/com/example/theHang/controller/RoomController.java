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


@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<RoomDTO>> getAllRooms(
            @PageableDefault(page = 0, size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(roomService.getRooms(pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<RoomDTO> updateRoom(
        @PathVariable @Positive Long id,
        @Valid @RequestBody UpdateRoomRequest request
      ) {
          return ResponseEntity.ok(roomService.updateRoom(id, request));
      }
}
