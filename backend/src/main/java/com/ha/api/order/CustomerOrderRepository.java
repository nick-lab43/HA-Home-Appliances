package com.ha.api.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o where o.orderReference = :reference")
    Optional<CustomerOrder> findByReferenceForUpdate(@Param("reference") String reference);

    List<CustomerOrder> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);

    @Query("select coalesce(sum(o.total), 0) from CustomerOrder o where o.status = 'PLACED'")
    BigDecimal sumPlacedOrderTotals();
}
