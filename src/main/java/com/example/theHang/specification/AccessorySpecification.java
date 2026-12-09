package com.example.theHang.specification;

import com.example.theHang.model.Accessory;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public final class AccessorySpecification {

    private AccessorySpecification() {}

    public static Specification<Accessory> hasType(String type) {
        return (root, query, cb) -> (type == null || type.isBlank())
                ? null
                : cb.equal(cb.lower(root.get("type")), type.toLowerCase());
    }

    public static Specification<Accessory> hasColours(List<String> colours) {
        return (root, query, cb) -> {
            if (colours == null || colours.isEmpty()) {
                return null;
            }
            List<String> normalized = colours.stream()
                    .filter(c -> c != null && !c.isBlank())
                    .map(String::toLowerCase)
                    .toList();
            if (normalized.isEmpty()) {
                return null;
            }
            return cb.lower(root.get("colour")).in(normalized);
        };
    }

    public static Specification<Accessory> hasPattern(String pattern) {
        return (root, query, cb) -> (pattern == null || pattern.isBlank())
                ? null
                : cb.equal(cb.lower(root.get("pattern")), pattern.toLowerCase());
    }
}
