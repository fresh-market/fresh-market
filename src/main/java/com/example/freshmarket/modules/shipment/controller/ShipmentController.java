package com.example.freshmarket.modules.shipment.controller;

import com.example.freshmarket.modules.shipment.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// F14 출고/배송 스켈레톤. 엔드포인트는 DTO 확정 후 채울 예정.
@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    // Todo: DTO 설계 후 추가
    // @PatchMapping("/{shipmentId}/ship")
    // public SuccessResponse<Void> markAsShipped(@PathVariable Long shipmentId, @RequestBody ... request)

    // Todo: DTO 설계 후 추가
    // @PatchMapping("/{shipmentId}/deliver")
    // public SuccessResponse<Void> markAsDelivered(@PathVariable Long shipmentId)
}
