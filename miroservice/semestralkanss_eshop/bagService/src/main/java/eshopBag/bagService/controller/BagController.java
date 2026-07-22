package eshopBag.bagService.controller;

import eshopBag.bagService.dto.BagDto;
import eshopBag.bagService.dto.mapper.BagDtoMapper;
import eshopBag.bagService.model.Bag;
import eshopBag.bagService.security.SecurityUtils;
import eshopBag.bagService.service.BagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing the shopping cart (bag).
 * Allows customers to view, add, update, and delete items from their shopping cart.
 */
@RestController
@RequestMapping(value = "/rest/bag")
@PreAuthorize("hasAnyRole('CUSTOMER')")
public class BagController {
    private final BagService bagService;
    private final BagDtoMapper bagDtoMapper;

    public BagController(BagService bagService, BagDtoMapper bagDtoMapper) {
        this.bagService = bagService;
        this.bagDtoMapper = bagDtoMapper;
    }

    /**
     * Get the current user's cart
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public BagDto getMyBag() {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        Bag bag = bagService.getUserBag(customerId);
        return bagDtoMapper.toDto(bag);
    }

    /**
     * Add product to cart
     * POST /rest/bag/items?productId=1&amount=2
     */
    @PostMapping(value = "/items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void  addProductToBag(@RequestParam Integer productId, @RequestParam int amount) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        bagService.addProductToBag(customerId, productId, amount);
    }

    /**
     * Update the quantity of goods in the cart (set a specific value)
     * PUT /rest/bag/items/1?amount=5
     */
    @PutMapping(value = "/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProductQuantity(@PathVariable Integer productId, @RequestParam int amount) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        bagService.updateProductQuantityInBag(customerId, productId, amount);
    }


    /**
     * Remove a specific product from the cart.
     * DELETE /rest/bag/items/1
     */
    @DeleteMapping(value = "/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeProductFromBag(@PathVariable Integer productId) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        bagService.deleteProductFromBag(customerId, productId);
    }

    /**
     *  Empty the entire bag.
     */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearBag() {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        bagService.clearBag(customerId);
    }
}
