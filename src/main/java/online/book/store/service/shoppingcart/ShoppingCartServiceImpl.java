package online.book.store.service.shoppingcart;

import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.cartitem.CartItemRequestDto;
import online.book.store.dto.shoppingcart.ShoppingCartDto;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.CartItemMapper;
import online.book.store.mapper.ShoppingCartMapper;
import online.book.store.model.Book;
import online.book.store.model.CartItem;
import online.book.store.model.ShoppingCart;
import online.book.store.model.User;
import online.book.store.repository.cartitem.CartItemRepository;
import online.book.store.repository.shoppingcart.ShoppingCartRepository;
import online.book.store.service.book.BookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ShoppingCartMapper shoppingCartMapper;
    private final CartItemMapper cartItemMapper;
    private final BookService bookService;
    private final CartItemRepository cartItemRepository;

    @Override
    public ShoppingCartDto getShoppingCart(String email) {
        ShoppingCart shoppingCart = findShoppingCart(email);

        return shoppingCartMapper.toDto(shoppingCart);
    }

    @Override
    public ShoppingCartDto addItemToCart(CartItemRequestDto requestDto, String email) {
        ShoppingCart shoppingCart = findShoppingCart(email);

        Optional<CartItem> existingCartItem = findCartItem(shoppingCart, requestDto.bookId());
        existingCartItem.ifPresentOrElse(item -> item.setQuantity(
                item.getQuantity() + requestDto.quantity()),
                () -> addNewCartItem(shoppingCart, requestDto)
        );

        return shoppingCartMapper.toDto(shoppingCart);
    }

    @Override
    public ShoppingCartDto updateCartItemQuantity(int quantity, Long cartItemId, String email) {
        ShoppingCart shoppingCart = findShoppingCart(email);

        CartItem cartItem = getCartItemById(cartItemId, shoppingCart);
        cartItem.setQuantity(quantity);

        return shoppingCartMapper.toDto(shoppingCart);
    }

    @Override
    public void deleteCartItem(Long cartItemId, String email) {
        ShoppingCart shoppingCart = findShoppingCart(email);

        CartItem cartItem = getCartItemById(cartItemId, shoppingCart);

        shoppingCart.removeCartItem(cartItem);
    }

    @Override
    public void createShoppingCart(User user) {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUser(user);
        shoppingCartRepository.save(shoppingCart);
    }

    @Override
    public ShoppingCart findShoppingCart(String email) {
        return shoppingCartRepository.findByUserEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find shopping cart by email: " + email)
                );
    }

    @Override
    public void clearShoppingCart(ShoppingCart shoppingCart) {
        Set<CartItem> items = new HashSet<>(shoppingCart.getCartItems());

        for (CartItem item : items) {
            shoppingCart.removeCartItem(item);
        }
    }

    private Optional<CartItem> findCartItem(ShoppingCart shoppingCart, Long bookId) {
        return shoppingCart.getCartItems()
                .stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();
    }

    private void addNewCartItem(ShoppingCart shoppingCart, CartItemRequestDto requestDto) {
        Book book = bookService.getBookOrThrow(requestDto.bookId());

        CartItem cartItem = cartItemMapper.toModel(requestDto);
        cartItem.setBook(book);

        shoppingCart.addCartItem(cartItem);
        cartItemRepository.save(cartItem);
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
