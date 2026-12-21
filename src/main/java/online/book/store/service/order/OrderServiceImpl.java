package online.book.store.service.order;

import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.order.OrderDto;
import online.book.store.dto.order.OrderItemDto;
import online.book.store.exception.EmptyShoppingCartException;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.OrderItemMapper;
import online.book.store.mapper.OrderMapper;
import online.book.store.model.CartItem;
import online.book.store.model.Order;
import online.book.store.model.OrderItem;
import online.book.store.model.ShoppingCart;
import online.book.store.model.Status;
import online.book.store.model.User;
import online.book.store.repository.order.OrderItemRepository;
import online.book.store.repository.order.OrderRepository;
import online.book.store.service.shoppingcart.ShoppingCartService;
import online.book.store.service.user.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {
    private static final Status DEFAULT_ORDER_STATUS = Status.PENDING;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Override
    public OrderDto createOrder(String shippingAddress, String email) {
        ShoppingCart shoppingCart = shoppingCartService.findShoppingCart(email);
        Set<CartItem> cartItems = shoppingCart.getCartItems();
        if (cartItems.isEmpty()) {
            throw new EmptyShoppingCartException(
                    "Can't create an order from an empty shopping cart."
            );
        }

        User user = userService.getUserByEmail(email);
        if (user.getShippingAddress() == null
                || user.getShippingAddress().isBlank()) {
            user.setShippingAddress(shippingAddress);
        }

        Order order = createOrderFromCart(shippingAddress, user, cartItems);

        shoppingCartService.clearShoppingCart(shoppingCart);

        return orderMapper.toDto(order);
    }

    @Override
    public Page<OrderDto> getAllOrders(Pageable pageable, String email) {
        return orderRepository.findAllByUserEmail(pageable, email)
                .map(orderMapper::toDto);
    }

    @Override
    public Set<OrderItemDto> getOrderItemsByOrderId(Long orderId, String email) {
        Order order = orderRepository.findByUserEmailAndId(email, orderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find Order by orderId: " + orderId)
                );

        return orderItemMapper.toOrderItemDto(order.getOrderItems());
    }

    @Override
    public OrderItemDto getOrderItemByOrderIdAndId(Long orderId, Long id, String email) {
        OrderItem orderItem = orderItemRepository.findByOrderIdAndIdAndOrderUserEmail(
                orderId, id, email).orElseThrow(() -> new EntityNotFoundException(
                        "Can't find Order Item by order id: "
                        + orderId + " and Order Item id: " + id
                )
        );
        return orderItemMapper.toDto(orderItem);
    }

    @Override
    public OrderDto updateOrderStatusById(Long id, String status) {
        Order order = orderRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException(
                        "Can't find order by id: " + id)
        );

        order.setStatus(Status.valueOf(status));
        return orderMapper.toDto(order);
    }

    private Order createOrderFromCart(String shippingAddress, User user, Set<CartItem> cartItems) {
        Order order = new Order();
        order.setUser(user);
        order.setStatus(DEFAULT_ORDER_STATUS);
        order.setOrderDate(LocalDateTime.now());

        Set<OrderItem> orderItems = cartItems.stream()
                .map(orderItemMapper::toModelFromCartItem)
                .collect(Collectors.toSet());
        orderItems.forEach(order::addOrderItem);

        order.setTotal(countOrderTotal(orderItems));
        order.setShippingAddress(shippingAddress);

        Order savedOrder = orderRepository.save(order);

        orderItemRepository.saveAll(orderItems);
        return savedOrder;
    }

    private BigDecimal countOrderTotal(Set<OrderItem> orderItems) {
        return orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
