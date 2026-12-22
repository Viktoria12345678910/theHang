package com.example.theHang.controller;

import com.example.theHang.dto.UserProfileDTO;
import com.example.theHang.model.Role;
import com.example.theHang.model.UserProfile;
import com.example.theHang.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Roles", description = "Role assignment and instance-wide admin/moderator limits")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @Operation(
            summary = "Assign a role to a user",
            description = "Updates a user's role while enforcing instance limits (at most 1 ADMIN and up to 10 MODERATORs)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Role updated successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error or role limit exceeded"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserProfileDTO> assignRole(
            @Parameter(description = "Target user ID", example = "2")
            @PathVariable Long id,
            @Parameter(description = "Role assignment payload", required = true)
            @Valid @RequestBody UpdateRoleRequest request
    ) {
        UserProfile updatedUser = roleService.assignRole(id, request.role());
        return ResponseEntity.ok(UserProfileDTO.fromEntity(updatedUser));
    }

    @Operation(summary = "get user's role")
    @GetMapping("/{id}/role")
    public ResponseEntity<Role> checkRole(@PathVariable("id") Long userId){
      Role role = roleService.showRole(userId);
      return ResponseEntity.ok(role);
    }

    @Schema(description = "Payload for updating a user's role")
    public record UpdateRoleRequest(
            @Schema(description = "Target role (USER, MODERATOR, or ADMIN)", example = "MODERATOR")
            @NotNull(message = "Role must not be null")
            Role role
    ) {}
}
