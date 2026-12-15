package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.TrackingResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/client/orders/delivery")
@RequiredArgsConstructor
public class DeliveryOrderWebController {

    private final DeliveryOrderService deliveryOrderService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    public String myDeliveryOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Long currentClientId = currentUserProvider.getCurrentClientId();
        Page<DeliveryOrderResponse> ordersPage = deliveryOrderService.findByClient(currentClientId, PageRequest.of(page, size));

        model.addAttribute("ordersPage", ordersPage);
        return "client/my-delivery-orders";
    }

    @GetMapping("/{id}/tracking")
    public String trackOrder(@PathVariable Long id, Model model) {
        TrackingResponse tracking = deliveryOrderService.getTracking(id);
        DeliveryOrderResponse order = deliveryOrderService.findById(id);

        model.addAttribute("tracking", tracking);
        model.addAttribute("order", order);
        return "client/order-tracking";
    }
}
