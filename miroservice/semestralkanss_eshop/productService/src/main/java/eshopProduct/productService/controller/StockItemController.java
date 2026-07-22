package eshopProduct.productService.controller;

import eshopProduct.productService.controller.util.RestUtils;
import eshopProduct.productService.dto.StockItemDto;
import eshopProduct.productService.dto.mapper.StockItemDtoMapper;
import eshopProduct.productService.model.StockItem;
import eshopProduct.productService.service.StockItemService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing product stock items (inventory).
 * Provides endpoints for retrieving stock information per product,
 * as well as administrative operations to create, update, or delete stock records.
 */
@RestController
@RequestMapping("/rest")
public class StockItemController {

    private final StockItemService stockItemService;
    private final StockItemDtoMapper stockItemDtoMapper;

    public StockItemController(StockItemService stockItemService,
                               StockItemDtoMapper stockItemDtoMapper) {
        this.stockItemService = stockItemService;
        this.stockItemDtoMapper = stockItemDtoMapper;
    }

    /**
     * Returns stock items for selected product.
     * Product id is taken from the url path.
     *
     * @param productId id of the product
     * @return list of stock item dto objects
     */
    @GetMapping(value = "/products/{productId}/stock", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<StockItemDto> getStockByProduct(@PathVariable Integer productId) {
        return stockItemService.findStockByProduct(productId)
                .stream()
                .map(stockItemDtoMapper::toDto)
                .toList();
    }

    /**
     * Creates a new stock item for selected product.
     *
     * Only users with admin role can create stock records.
     * After successful creation, location header with created stock item id is returned.
     *
     * @param productId id of the product
     * @param dto stock item data from request body
     * @return response with status 201 created
     */
    @PostMapping(value = "/products/{productId}/stock", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createStockItem(@PathVariable Integer productId,
                                                @RequestBody StockItemDto dto) {
        StockItem stockItem = stockItemDtoMapper.toEntity(dto);
        StockItem created = stockItemService.createStockItem(productId, stockItem);

        HttpHeaders headers = RestUtils.createLocationHeaderFromCurrentUri("/{id}", created.getId());

        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }

    /**
     * Updates existing stock item.
     *
     * Only users with admin role can change stock information.
     * If update is successful, response status 204 no content is returned.
     *
     * @param id id of the stock item
     * @param dto updated stock item data
     */
    @PutMapping(value = "/stock-items/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStockItem(@PathVariable Integer id,
                                @RequestBody StockItemDto dto) {
        StockItem stockItem = stockItemDtoMapper.toEntity(dto);
        stockItemService.updateStockItem(id, stockItem);
    }

    /**
     * Deletes existing stock item.
     *
     * Only users with admin role can delete stock records.
     * If deletion is successful, response status 204 no content is returned.
     *
     * @param id id of the stock item
     */
    @DeleteMapping("/stock-items/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStockItem(@PathVariable Integer id) {
        stockItemService.deleteStockItem(id);
    }
}