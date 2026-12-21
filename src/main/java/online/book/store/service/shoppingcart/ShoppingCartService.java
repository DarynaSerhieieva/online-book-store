package online.book.store.service.shoppingcart;

import online.book.store.dto.cartitem.CartItemRequestDto;
import online.book.store.dto.shoppingcart.ShoppingCartDto;
import online.book.store.model.ShoppingCart;
import online.book.store.model.User;

public interface ShoppingCartService {
    ShoppingCartDto getShoppingCart(String email);

    ShoppingCartDto addItemToCart(CartItemRequestDto requestDto, String email);

    ShoppingCartDto updateCartItemQuantity(int quantity, Long cartItemId, String email);

    void deleteCartItem(Long cartItemId, String email);

    void createShoppingCart(User user);

    ShoppingCart findShoppingCart(String email);

    void clearShoppingCart(ShoppingCart shoppingCart);
}
