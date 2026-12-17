package online.book.store.service.shoppingcart;

import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.cartitem.CartItemDto;
import online.book.store.dto.shoppingcart.ShoppingCartDto;
import online.book.store.exception.EntityNotFoundException;
import online.book.store.mapper.CartItemMapper;
import online.book.store.mapper.ShoppingCartMapper;
import online.book.store.model.ShoppingCart;
import online.book.store.repository.shoppingcart.ShoppingCartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ShoppingCartMapper shoppingCartMapper;
    private final CartItemMapper cartItemMapper;

    @Override
    public ShoppingCartDto getShoppingCart(String email) {
        ShoppingCart shoppingCart = findShoppingCart(email);

        ShoppingCartDto shoppingCartDto = shoppingCartMapper.toDto(shoppingCart);

        Set<CartItemDto> cartItemDtoSet = shoppingCart.getCartItems()
                .stream()
                .map(cartItemMapper::toDto)
                .collect(Collectors.toSet());

        shoppingCartDto.setCartItems(cartItemDtoSet);

        return shoppingCartDto;
    }

    @Override
    public ShoppingCart findShoppingCart(String email) {
        return shoppingCartRepository.findByUserEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find shopping cart by email: " + email)
                );
    }
}
