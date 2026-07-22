package eshopProduct.productService.controller;

import eshopProduct.productService.controller.util.RestUtils;
import eshopProduct.productService.dto.ProductDto;
import eshopProduct.productService.dto.mapper.ProductDtoMapper;
import eshopProduct.productService.model.Product;
import eshopProduct.productService.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller for managing products in the catalog.
 * Provides endpoints for retrieving, searching, and filtering products,
 * as well as administrative tasks like creating, updating, and deleting products.
 */
@RestController
@RequestMapping("/rest/products")
public class ProductController {

    private final ProductService productService;
    private final ProductDtoMapper productDtoMapper;

    @Autowired
    public ProductController(ProductService productService, ProductDtoMapper productDtoMapper) {
        this.productService = productService;
        this.productDtoMapper = productDtoMapper;
    }

    /**
     * Get all products
     * GET /rest/products
     *
     * @return list of all product DTOs
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ProductDto> getAllProducts() {
        return productService.findAllProducts()
                .stream()
                .map(productDtoMapper::toDto)
                .toList();
    }

    /**
     * Get product details by ID
     * GET /rest/products/{id}
     */
    @GetMapping("/{id}")
    public ProductDto getProduct(@PathVariable Integer id) {
        Product product = productService.findProductById(id);
        return productDtoMapper.toDto(product);
    }

    /**
     * Search products by various filters
     * GET /rest/products/search?name=Shampoo
     * GET /rest/products/search?minPrice=10&maxPrice=50
     * GET /rest/products/search?type=Cosmetics
     *
     * @param name optional product name to search for
     * @param type optional product type filter
     * @return list of product DTOs matching the search criteria
     */
    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ProductDto> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type
    ) {
        if (name != null && !name.isBlank()) {
            return productService.searchProductsByName(name)
                    .stream()
                    .map(productDtoMapper::toDto)
                    .toList();
        }

        if (type != null && !type.isBlank()) {
            return productService.findProductsByType(type)
                    .stream()
                    .map(productDtoMapper::toDto)
                    .toList();
        }

        return getAllProducts();
    }

    /**
     * Create a new product
     * POST /rest/products
     *
     * @param dto data transfer object containing new product details
     * @return ResponseEntity with the location header of the created resource
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> createProduct(@RequestBody ProductDto dto) {
        Product product = productDtoMapper.toEntity(dto);
        Product created = productService.createProduct(product);

        HttpHeaders headers = RestUtils.createLocationHeaderFromCurrentUri("/{id}", created.getId());

        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }

    /**
     * Update an existing product
     * PUT /rest/products/{id}
     *
     * @param id the unique identifier of the product to update
     * @param dto data transfer object containing updated details
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProduct(@PathVariable Integer id,
                              @RequestBody ProductDto dto) {
        Product updated = productDtoMapper.toEntity(dto);
        updated.setId(id);

        productService.editProduct(updated);
    }

    /**
     * Delete a product
     * DELETE /rest/products/{id}
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Integer id) {
        productService.removeProduct(id);
    }
}
