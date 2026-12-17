package online.book.store.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import online.book.store.dto.cartitem.CartItemDto;
import online.book.store.dto.cartitem.CartItemRequestDto;
import online.book.store.dto.cartitem.UpdateCartItemRequestDto;
import online.book.store.dto.shoppingcart.ShoppingCartDto;
import online.book.store.service.cartitem.CartItemService;
import online.book.store.service.shoppingcart.ShoppingCartService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Shopping cart management",
        description = "Endpoints for management shopping cart")
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final CartItemService cartItemService;

    @GetMapping
    @Operation(summary = "Retrieve user's shopping cart")
    @PreAuthorize("hasRole('USER')")
    public ShoppingCartDto getShoppingCart(Authentication authentication) {
        return shoppingCartService.getShoppingCart(authentication.getName());
    }

    @PostMapping
    @Operation(summary = "Add book to the shopping cart")
    @PreAuthorize("hasRole('USER')")
    public CartItemDto addItemToCart(
            @Valid @RequestBody CartItemRequestDto requestDto,
            Authentication authentication) {
        return cartItemService.addItemToCart(requestDto, authentication.getName());
    }

    @PutMapping("/items/{cartItemId}")
    @Operation(summary = "Update quantity of a book in the shopping cart")
    @PreAuthorize("hasRole('USER')")
    public CartItemDto updateCartItemQuantity(
            @Valid @RequestBody UpdateCartItemRequestDto requestDto,
            @PathVariable Long cartItemId,
            Authentication authentication) {
        return cartItemService.updateCartItemQuantity(
                requestDto.quantity(),
                cartItemId,
                authentication.getName()
        );
    }

    @DeleteMapping("/items/{cartItemId}")
    @Operation(summary = "Remove a cartItem(book) from the shopping cart")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('USER')")
    public void deleteCartItem(@PathVariable Long cartItemId,
                               Authentication authentication) {
        cartItemService.deleteCartItem(cartItemId, authentication.getName());
    }
}
