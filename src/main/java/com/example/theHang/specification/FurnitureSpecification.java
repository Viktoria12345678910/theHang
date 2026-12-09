package com.example.theHang.specification;

import com.example.theHang.model.Furniture;
import org.springframework.data.jpa.domain.Specification;

public final class FurnitureSpecification {

    private FurnitureSpecification() {}

    public static Specification<Furniture> hasRoomId(Long roomId) {
        return (root, query, cb) -> (roomId == null)
                ? null
                : cb.equal(root.get("room").get("id"), roomId);
    }

    public static Specification<Furniture> hasType(String type) {
        return (root, query, cb) -> (type == null || type.isBlank())
                ? null
                : cb.equal(cb.lower(root.get("type")), type.toLowerCase());
    }

    public static Specification<Furniture> hasColour(String colour) {
        return (root, query, cb) -> (colour == null || colour.isBlank())
                ? null
                : cb.equal(cb.lower(root.get("colour")), colour.toLowerCase());
    }
}
