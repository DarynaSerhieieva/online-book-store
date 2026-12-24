package online.book.store.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.order.OrderDto;
import online.book.store.dto.order.OrderItemDto;
import online.book.store.dto.order.OrderRequestDto;
import online.book.store.dto.order.UpdateOrderStatusRequestDto;
import online.book.store.service.order.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Order management", description = "Endpoints for management orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new order",
            description = "Place an order, so user can purchase the books from shopping cart")
    @PreAuthorize("hasRole('USER')")
    public OrderDto createOrder(
            @Valid @RequestBody OrderRequestDto requestDto,
            Authentication authentication) {
        return orderService.createOrder(requestDto.shippingAddress(), authentication.getName());
    }

    @GetMapping
    @Operation(summary = "Get all orders",
            description = "View all user orders, so user can track past purchases")
    @PreAuthorize("hasRole('USER')")
    public Page<OrderDto> getAllOrders(Pageable pageable, Authentication authentication) {
        return orderService.getAllOrders(pageable, authentication.getName());
    }

    @GetMapping("/{orderId}/items")
    @Operation(summary = "Get order by id",
            description = " User can get order by id, to check its OrderItems")
    @PreAuthorize("hasRole('USER')")
    public Set<OrderItemDto> getOrderItemsByOrderId(
            @PathVariable Long orderId,
            Authentication authentication) {
        return orderService.getOrderItemsByOrderId(orderId, authentication.getName());
    }

    @GetMapping("/{orderId}/items/{id}")
    @Operation(summary = "Get OrderItem by id and Order id",
            description = "User can view specific item in order")
    @PreAuthorize("hasRole('USER')")
    public OrderItemDto getOrderItemByIdAndOrderId(
            @PathVariable Long orderId,
            @PathVariable Long id,
            Authentication authentication
    ) {
        return orderService.getOrderItemByOrderIdAndId(orderId, id, authentication.getName());
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update order status",
            description = "Admin can update order status.")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderDto updateOrderStatusById(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequestDto requestDto
    ) {
        return orderService.updateOrderStatusById(id, requestDto.status());
    }

}
