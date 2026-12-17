package online.book.store.service.cartitem;

import online.book.store.dto.cartitem.CartItemDto;
import online.book.store.dto.cartitem.CartItemRequestDto;

public interface CartItemService {
    CartItemDto addItemToCart(CartItemRequestDto requestDto, String email);

    CartItemDto updateCartItemQuantity(int quantity, Long cartItemId, String email);

    void deleteCartItem(Long cartItemId, String email);
}
