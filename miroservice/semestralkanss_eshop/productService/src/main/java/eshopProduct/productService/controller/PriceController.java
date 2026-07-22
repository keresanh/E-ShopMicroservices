package eshopProduct.productService.controller;

import eshopProduct.productService.controller.util.RestUtils;
import eshopProduct.productService.dto.PriceDto;
import eshopProduct.productService.dto.mapper.PriceDtoMapper;
import eshopProduct.productService.model.Price;
import eshopProduct.productService.service.PriceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing product prices.
 * Provides endpoints for retrieving price histories and adding new prices
 * for specific products within the e-commerce system.
 */
@RestController
@RequestMapping("/rest/products/{productId}/prices")
public class PriceController {

    private final PriceService priceService;
    private final PriceDtoMapper priceDtoMapper;

    public PriceController(PriceService priceService, PriceDtoMapper priceDtoMapper) {
        this.priceService = priceService;
        this.priceDtoMapper = priceDtoMapper;
    }
    /**
     * Returns all prices for selected product.
     * Product id is taken from the url path.
     *
     * @param productId id of the product
     * @return list of price dto objects
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PriceDto> getPricesByProduct(@PathVariable Integer productId) {
        return priceService.findPricesByProduct(productId)
                .stream()
                .map(priceDtoMapper::toDto)
                .toList();
    }

    /**
     * Creates a new price for selected product.
     *
     * Only users with admin role can create prices.
     * After successful creation, location header with created price id is returned.
     *
     * @param productId id of the product
     * @param dto price data from request body
     * @return response with status 201 created
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createPrice(@PathVariable Integer productId,
                                            @RequestBody PriceDto dto) {
        Price price = priceDtoMapper.toEntity(dto);
        Price created = priceService.createPrice(productId, price);

        HttpHeaders headers = RestUtils.createLocationHeaderFromCurrentUri("/{id}", created.getId());

        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }
}