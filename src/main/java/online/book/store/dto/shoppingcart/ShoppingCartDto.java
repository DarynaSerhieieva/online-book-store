package online.book.store.dto.shoppingcart;

import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import online.book.store.dto.cartitem.CartItemDto;

@Getter
@Setter
public class ShoppingCartDto {
    private Long id;
    private Long userId;
    private Set<CartItemDto> cartItems;
}
