package com.wizeline.core.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javax.swing.text.html.Option;

import com.wizeline.core.dto.AddItemRequestDto;
import com.wizeline.core.dto.CartDto;
import com.wizeline.core.entity.CartEntity;
import com.wizeline.core.entity.CartItemEntity;
import com.wizeline.core.entity.ItemEntity;
import com.wizeline.core.entity.UserProfileEntity;
import com.wizeline.core.mapper.CartMapper;
import com.wizeline.core.repository.CartRepository;
import com.wizeline.core.repository.ItemRepository;
import com.wizeline.core.repository.UserProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@AllArgsConstructor
public non-sealed class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ItemRepository itemRepository;
    private final UserProfileRepository userProfileRepository;
    private final CartMapper cartMapper;

    @Override
    public CartDto createCart(Long profileId) {
        log.info("Creating cart for profile {}", profileId);
        Optional<UserProfileEntity> profile = userProfileRepository.findById(profileId);
        if (profile.isPresent()) {
            Optional<CartEntity> cartExist = cartRepository.findByUserProfileEntity(profile.get());
            if (cartExist.isPresent()) {
                log.info("Cart already exists for profile {}", profileId);
                return cartMapper.toDto(cartExist.get());
            }
            CartEntity cart = new CartEntity();
            cart.setUserProfileEntity(profile.get());
            CartEntity savedCart = cartRepository.save(cart);
            log.info("Saving cart {}", savedCart);
            return cartMapper.toDto(savedCart);
        } else {
            throw new RuntimeException("Profile not found");
        }
    }

    @Override
    @Transactional
    public CartDto addItemToCart(Long cartId, List<AddItemRequestDto> items) {
        CartEntity cart = cartRepository.findCartWithItems(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
//        ItemEntity product = itemRepository.findById(productId)
//                .orElseThrow(() -> new RuntimeException("Product not found"));

        // ✅ FIX PROBLEMA 3 — identifica qué items ya existen en el carrito
        // y cuáles son nuevos, ANTES de hacer queries
        Map<Long, CartItemEntity> existingItemsMap = cart.getItems()
                .stream()
                // item.getId() es seguro aquí — ya fue cargado por JOIN FETCH
                .collect(Collectors.toMap(
                        ci -> ci.getItem().getId(),
                        ci -> ci
                ));

        // Separa los items del request en dos grupos:
        // los que ya existen en el carrito y los que son nuevos
        List<AddItemRequestDto> newItemRequests = new ArrayList<>();

        for (AddItemRequestDto request : items) {
            CartItemEntity existing = existingItemsMap.get(request.itemId());
            if (existing != null) {
                // Ya existe — solo actualiza cantidad, sin query a BD
                existing.setQuantity(existing.getQuantity() + request.quantity());
                log.debug("Updated quantity for item: {}", request.itemId());
            } else {
                // Es nuevo — lo agrega a la lista para cargar en batch
                newItemRequests.add(request);
            }
        }

        // ✅ FIX PROBLEMA 3 — si hay items nuevos, los carga en UNA sola query
        // En lugar de N queries (una por item) → 1 query con IN clause
        // SELECT * FROM items WHERE id IN (?, ?, ?, ...)
        if (!newItemRequests.isEmpty()) {
            Set<Long> newItemIds = newItemRequests.stream()
                    .map(AddItemRequestDto::itemId)
                    .collect(Collectors.toSet());

            // 1 sola query para todos los items nuevos
            Map<Long, ItemEntity> itemEntitiesMap = itemRepository
                    .findAllByIdIn(newItemIds)
                    .stream()
                    .collect(Collectors.toMap(ItemEntity::getId, i -> i));

            // Valida que todos los items solicitados existen
            for (AddItemRequestDto request : newItemRequests) {
                ItemEntity product = itemEntitiesMap.get(request.itemId());

                if (product == null) {
                    throw new RuntimeException(
                            "Product not found: " + request.itemId());
                }

                CartItemEntity newCartItem = new CartItemEntity();
                newCartItem.setCart(cart);
                newCartItem.setItem(product);
                newCartItem.setQuantity(request.quantity());
                cart.getItems().add(newCartItem);
            }
        }

        // Cascade ALL en @OneToMany guarda los items automáticamente
        CartEntity saved = cartRepository.save(cart);
        return cartMapper.toDto(saved);

//        for (AddItemRequestDto itemRequest : items) {
//            Long itemId = itemRequest.itemId();
//            int quantity = itemRequest.quantity();
//
//            // Buscamos si el producto ya existe en el carrito
//            cart.getItems().stream()
//                    .filter(item -> item.getItem().getId().equals(itemId))
//                    .findFirst()
//                    .ifPresentOrElse(
//                            // Si existe, aumentamos la cantidad
//                            existingItem -> existingItem.setQuantity(existingItem.getQuantity() + quantity),
//                            // Si no existe, buscamos el producto en la BD y lo añadimos
//                            () -> {
//                                ItemEntity product = itemRepository.findById(itemId)
//                                        .orElseThrow(() -> new RuntimeException("Product not found: " + itemId));
//                                CartItemEntity newItem = new CartItemEntity();
//                                newItem.setCart(cart);
//                                newItem.setItem(product);
//                                newItem.setQuantity(quantity);
//                                cart.getItems().add(newItem);
//                            }
//                    );
//        }
//
//        // 3. Guardamos y mapeamos (En JPA, gracias a @Transactional, el save a veces es opcional si el objeto está persistido, pero es buena práctica)
//        CartEntity updatedCart = cartRepository.save(cart);
//        return cartMapper.toDto(updatedCart);
    }

    @Override
    public CartDto getCart(Long cartId) {
        CartEntity cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        log.info("Getting cart {}", cart);
        return cartMapper.toDto(cart);
    }
}
