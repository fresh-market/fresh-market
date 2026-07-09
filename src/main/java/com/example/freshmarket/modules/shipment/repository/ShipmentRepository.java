package com.example.freshmarket.modules.shipment.repository;

import com.example.freshmarket.modules.shipment.domain.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    List<Shipment> findAllByOrderId(Long orderId);
}
