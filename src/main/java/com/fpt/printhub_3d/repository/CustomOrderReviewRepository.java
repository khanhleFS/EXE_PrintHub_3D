package com.fpt.printhub_3d.repository;

import com.fpt.printhub_3d.entity.CustomOrderReview;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomOrderReviewRepository extends JpaRepository<CustomOrderReview, Long> {
    Optional<CustomOrderReview> findByCustomOrderId(UUID customOrderId);
    List<CustomOrderReview> findByCustomOrderIdIn(Collection<UUID> customOrderIds);
    boolean existsByCustomOrderId(UUID customOrderId);

    @EntityGraph(attributePaths = {"reviewer", "customOrder", "customOrder.checkoutOrder"})
    Page<CustomOrderReview> findAllBy(Pageable pageable);

    @EntityGraph(attributePaths = {"reviewer", "customOrder", "customOrder.checkoutOrder"})
    Page<CustomOrderReview> findByRating(Short rating, Pageable pageable);

    @EntityGraph(attributePaths = {"reviewer", "customOrder", "customOrder.checkoutOrder"})
    Page<CustomOrderReview> findByIsPublicTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"reviewer", "customOrder", "customOrder.checkoutOrder"})
    @Query("SELECT r FROM CustomOrderReview r WHERE (r.isPublic = false OR r.isPublic IS NULL)")
    Page<CustomOrderReview> findHiddenReviews(Pageable pageable);

    @EntityGraph(attributePaths = {"reviewer", "customOrder", "customOrder.checkoutOrder"})
    Page<CustomOrderReview> findByRatingAndIsPublicTrue(Short rating, Pageable pageable);

    @EntityGraph(attributePaths = {"reviewer", "customOrder", "customOrder.checkoutOrder"})
    @Query("SELECT r FROM CustomOrderReview r WHERE r.rating = :rating AND (r.isPublic = false OR r.isPublic IS NULL)")
    Page<CustomOrderReview> findHiddenReviewsByRating(@Param("rating") Short rating, Pageable pageable);

    long countByIsPublicTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM CustomOrderReview r WHERE r.id = :id")
    Optional<CustomOrderReview> findByIdLocked(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM CustomOrderReview r WHERE r.isPublic = true")
    List<CustomOrderReview> findAllPublicLocked();

    @Query("""
            SELECT r FROM CustomOrderReview r
            JOIN FETCH r.reviewer
            JOIN FETCH r.customOrder co
            WHERE r.isPublic = true
              AND UPPER(co.status) = 'COMPLETED'
            ORDER BY COALESCE(r.publicUpdatedAt, r.createdAt) DESC, r.id DESC
            """)
    List<CustomOrderReview> findFeaturedReviews(Pageable pageable);
}
