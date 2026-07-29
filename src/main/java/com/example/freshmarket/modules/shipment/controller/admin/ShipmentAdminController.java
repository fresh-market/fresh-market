package com.example.freshmarket.modules.shipment.controller.admin;

import com.example.freshmarket.common.response.SuccessResponse;
import com.example.freshmarket.modules.admin.userdetails.AdminUserDetails;
import com.example.freshmarket.modules.shipment.dto.ShipmentResponse;
import com.example.freshmarket.modules.shipment.dto.ShippingRequest;
import com.example.freshmarket.modules.shipment.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/shipments")
@RequiredArgsConstructor
public class ShipmentAdminController {

    private final ShipmentService shipmentService;

    @PostMapping("/{orderId}")
    public SuccessResponse<ShipmentResponse> createShipment(@AuthenticationPrincipal AdminUserDetails details,
                                                            @PathVariable Long orderId) {

        return SuccessResponse.of(shipmentService.createShipment(details.getAdmin().getId(), orderId));
    }

    @PatchMapping("/{shipmentId}/ship")
    public SuccessResponse<ShipmentResponse> markAsShipped(@AuthenticationPrincipal AdminUserDetails details,
                                                           @PathVariable Long shipmentId,
                                                           @RequestBody ShippingRequest request) {

        return SuccessResponse.of(shipmentService.markAsShipped(details.getAdmin().getId(), shipmentId, request));
    }

    @PatchMapping("/{shipmentId}/deliver")
    public SuccessResponse<ShipmentResponse> markAsDelivered(@AuthenticationPrincipal AdminUserDetails details,
                                                             @PathVariable Long shipmentId) {

        return SuccessResponse.of(shipmentService.markAsDelivered(details.getAdmin().getId(), shipmentId));
    }
}
