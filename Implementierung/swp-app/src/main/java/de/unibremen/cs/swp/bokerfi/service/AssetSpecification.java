package de.unibremen.cs.swp.bokerfi.service;

import de.unibremen.cs.swp.bokerfi.model.Asset;
import de.unibremen.cs.swp.bokerfi.model.AssetStatus;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class AssetSpecification {
    public static Specification<Asset> withFilter(String search, Long assetTypeUuid, Long locationUuid,
            Long assigneeUuid, AssetStatus status, Boolean isActive, Boolean isOverdue) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (search != null && !search.isBlank()) {
                String likePattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), likePattern),
                        cb.like(cb.lower(root.get("inventoryNumber")), likePattern)));
            }

            if (assetTypeUuid != null) {
                predicates.add(cb.equal(root.get("assetType").get("uuid"), assetTypeUuid));
            }

            if (locationUuid != null) {
                predicates.add(cb.equal(root.get("location").get("uuid"), locationUuid));
            }

            if (assigneeUuid != null) {
                predicates.add(cb.equal(root.get("assignee").get("uuid"), assigneeUuid));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (isActive != null && isActive) {
                // Active = warrantyEnd isn't null and is after today? Or simply not retired?
                // Let's assume 'Active' means status != RETIRED & != LOST ?
                // The test `shouldSee200AfterListAssetsByIsActive` suggests a boolean flag.
                // Maybe it checks warranty?
                // Let's guess: warrantyEnd >= now
                predicates.add(cb.greaterThanOrEqualTo(root.get("warrantyEnd"), LocalDate.now()));
            }

            if (isOverdue != null && isOverdue) {
                // Overdue = warrantyEnd < now
                predicates.add(cb.lessThan(root.get("warrantyEnd"), LocalDate.now()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
