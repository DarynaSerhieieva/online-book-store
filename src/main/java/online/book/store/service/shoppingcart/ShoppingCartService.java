package online.book.store.service.shoppingcart;

import online.book.store.dto.shoppingcart.ShoppingCartDto;
import online.book.store.model.ShoppingCart;

public interface ShoppingCartService {
    ShoppingCartDto getShoppingCart(String email);

    ShoppingCart findShoppingCart(String email);
}
