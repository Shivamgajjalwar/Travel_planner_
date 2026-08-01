package com.travelplanner.payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
public interface PaymentRepository extends JpaRepository<Payment, Long> {
 Optional<Payment> findByPaymentId(String paymentId); Optional<Payment> findByOrderId(String orderId); List<Payment> findByUserIdOrderByCreatedAtDesc(Long userId); long countByReceiptNumberStartingWith(String receiptPrefix);
 @Query("select p from Payment p, User u, Trip t where p.userId = u.id and p.tripId = t.id and (:status is null or p.status = :status) and (:paymentMethod is null or lower(p.paymentMethod) = lower(:paymentMethod)) and (:dateFrom is null or p.updatedAt >= :dateFrom) and (:dateTo is null or p.updatedAt < :dateTo) and (:minAmount is null or p.amount >= :minAmount) and (:maxAmount is null or p.amount <= :maxAmount) and (:search is null or lower(coalesce(p.receiptNumber, '')) like lower(concat('%', :search, '%')) or lower(p.paymentId) like lower(concat('%', :search, '%')) or lower(u.name) like lower(concat('%', :search, '%')) or lower(u.email) like lower(concat('%', :search, '%')) or lower(t.destinationName) like lower(concat('%', :search, '%')))")
 Page<Payment> findAdminPayments(@Param("status") PaymentStatus status, @Param("paymentMethod") String paymentMethod, @Param("dateFrom") LocalDateTime dateFrom, @Param("dateTo") LocalDateTime dateTo, @Param("minAmount") BigDecimal minAmount, @Param("maxAmount") BigDecimal maxAmount, @Param("search") String search, Pageable pageable);
}
