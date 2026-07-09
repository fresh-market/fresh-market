package com.example.freshmarket.modules.shipment.controller.admin;

import com.example.freshmarket.common.response.SuccessResponse;
import com.example.freshmarket.modules.shipment.dto.ShipmentResponse;
import com.example.freshmarket.modules.shipment.dto.ShippingRequest;
import com.example.freshmarket.modules.shipment.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// F14 출고/배송 스켈레톤. 엔드포인트는 DTO 확정 후 채울 예정.
@RestController
@RequestMapping("/api/admin/shipments")
@RequiredArgsConstructor
public class ShipmentAdminController {

    private final ShipmentService shipmentService;

    @PostMapping("/{orderId}")
    public SuccessResponse<ShipmentResponse> createShipment(@AuthenticationPrincipal Long adminId,
                                                            @PathVariable Long orderId) {

        return SuccessResponse.of(shipmentService.createShipment(adminId, orderId));
    }

    @PatchMapping("/{shipmentId}/ship")
    public SuccessResponse<ShipmentResponse> markAsShipped(@AuthenticationPrincipal Long adminId,
                                                           @PathVariable Long shipmentId,
                                                           @RequestBody ShippingRequest request) {

        return SuccessResponse.of(shipmentService.markAsShipped(adminId, shipmentId, request));
    }

    // Todo: DTO 설계 후 추가
    @PatchMapping("/{shipmentId}/deliver")
    public SuccessResponse<ShipmentResponse> markAsDelivered(@AuthenticationPrincipal Long adminId,
                                                             @PathVariable Long shipmentId) {

        return SuccessResponse.of(shipmentService.markAsDelivered(adminId, shipmentId));
    }
}
