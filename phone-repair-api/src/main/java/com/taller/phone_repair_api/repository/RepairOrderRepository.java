package com.taller.phone_repair_api.repository;

import com.taller.phone_repair_api.entity.OrderState;
import com.taller.phone_repair_api.entity.RepairOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, Integer> {

    @Query("""
        SELECT o FROM RepairOrder o
        JOIN FETCH o.device d
        JOIN FETCH d.client c
        WHERE (:state IS NULL OR o.state = :state)
          AND (:q IS NULL OR :q = ''
               OR LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR c.telephone LIKE CONCAT('%', :q, '%')
               OR LOWER(d.brand) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(d.model) LIKE LOWER(CONCAT('%', :q, '%')))
        ORDER BY o.dateEntry DESC
    """)
    List<RepairOrder> searchOrders(@Param("state") OrderState state, @Param("q") String q);
}