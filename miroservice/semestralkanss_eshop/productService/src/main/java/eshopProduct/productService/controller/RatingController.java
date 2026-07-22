package eshopProduct.productService.controller;

import eshopProduct.productService.dto.RatingDto;
import eshopProduct.productService.dto.mapper.RatingDtoMapper;
import eshopProduct.productService.model.Rating;
import eshopProduct.productService.service.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing product ratings.
 * Provides endpoints for customers to add, update, or delete their product ratings (stars),
 * as well as public endpoints to retrieve the average rating for any given product.
 */
@RestController
@RequestMapping("/rest/ratings")
public class RatingController {

    private final RatingService ratingService;
    private final RatingDtoMapper ratingDtoMapper;

    public RatingController(RatingService ratingService, RatingDtoMapper ratingDtoMapper) {
        this.ratingService = ratingService;
        this.ratingDtoMapper = ratingDtoMapper;
    }

    /**
     * Add a new rating or update an existing one for a product
     * POST /rest/ratings
     * Body: { "userId": 1, "productId": 5, "stars": 5 }
     *
     * @param dto data transfer object containing rating details (userId, productId, stars)
     * @return the created or updated rating details as a DTO
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.OK)
    public RatingDto addOrUpdateRating(@RequestBody RatingDto dto) {
        Rating rating = ratingService.addOrUpdateRating(
                dto.userId(),
                dto.productId(),
                dto.stars()
        );

        return ratingDtoMapper.toDto(rating);
    }

    /**
     * Get the average star rating for a specific product
     * GET /rest/ratings/average/123
     *
     * @param productId the unique identifier of the product
     * @return the average rating score as a double value
     */
    @GetMapping(value = "/average/{productId}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public double getAverageStars(@PathVariable Integer productId) {
        return ratingService.getAverageStars(productId);
    }

    /**
     * Delete a user's rating for a specific product
     * DELETE /rest/ratings?userId=1&productId=5
     */
    @DeleteMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRating(@RequestParam Integer userId,
                             @RequestParam Integer productId) {
        ratingService.deleteRating(userId, productId);
    }
}