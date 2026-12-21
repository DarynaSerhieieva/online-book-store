package online.book.store.service.order;

import java.util.Set;
import online.book.store.dto.order.OrderDto;
import online.book.store.dto.order.OrderItemDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderDto createOrder(String shippingAddress, String email);

    Page<OrderDto> getAllOrders(Pageable pageable, String email);

    Set<OrderItemDto> getOrderItemsByOrderId(Long orderId, String email);

    OrderItemDto getOrderItemByOrderIdAndId(Long orderId, Long id, String email);

    OrderDto updateOrderStatusById(Long id, String status);
}
