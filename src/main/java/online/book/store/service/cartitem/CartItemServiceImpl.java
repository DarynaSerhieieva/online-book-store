package online.book.store.service.cartitem;

import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.cartitem.CartItemDto;
import online.book.store.dto.cartitem.CartItemRequestDto;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.CartItemMapper;
import online.book.store.model.Book;
import online.book.store.model.CartItem;
import online.book.store.model.ShoppingCart;
import online.book.store.repository.cartitem.CartItemRepository;
import online.book.store.service.book.BookService;
import online.book.store.service.shoppingcart.ShoppingCartService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class CartItemServiceImpl implements CartItemService {
    private final ShoppingCartService shoppingCartService;
    private final CartItemMapper cartItemMapper;
    private final BookService bookService;
    private final CartItemRepository cartItemRepository;

    @Override
    public CartItemDto addItemToCart(CartItemRequestDto requestDto, String email) {
        ShoppingCart shoppingCart = shoppingCartService.findShoppingCart(email);

        Optional<CartItem> existingCartItem = shoppingCart.getCartItems()
                .stream()
                .filter(item -> item.getBook().getId().equals(requestDto.bookId()))
                .findFirst();

        if (existingCartItem.isPresent()) {
            CartItem cartItem = existingCartItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + requestDto.quantity());

            return cartItemMapper.toDto(cartItem);
        }

        Book book = bookService.getBookOrThrow(requestDto.bookId());

        CartItem cartItem = cartItemMapper.toModel(requestDto);
        cartItem.setBook(book);

        shoppingCart.addCartItem(cartItem);
        CartItem savedCartItem = cartItemRepository.save(cartItem);

        return cartItemMapper.toDto(savedCartItem);
    }

    @Override
    public CartItemDto updateCartItemQuantity(int quantity, Long cartItemId, String email) {
        ShoppingCart shoppingCart = shoppingCartService.findShoppingCart(email);

        CartItem cartItem = getCartItemById(cartItemId, shoppingCart);
        cartItem.setQuantity(quantity);

        return cartItemMapper.toDto(cartItem);
    }

    @Override
    public void deleteCartItem(Long cartItemId, String email) {
        ShoppingCart shoppingCart = shoppingCartService.findShoppingCart(email);

        CartItem cartItem = getCartItemById(cartItemId, shoppingCart);

        shoppingCart.removeCartItem(cartItem);
    }

    private CartItem getCartItemById(Long cartItemId, ShoppingCart shoppingCart) {
        return shoppingCart.getCartItems().stream()
                .filter(e -> Objects.equals(e.getId(), cartItemId))
                .findAny().orElseThrow(
                        () -> new EntityNotFoundException(
                                "Can't find cart item with this id: " + cartItemId
                        ));
    }
}
