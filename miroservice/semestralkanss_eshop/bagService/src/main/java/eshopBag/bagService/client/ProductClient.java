package eshopBag.bagService.client;

import eshopBag.bagService.exception.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Client used for communication with the product service.
 *
 * This class is responsible for checking whether a product exists,
 * checking available stock and getting the current product price.
 */
@Component
public class ProductClient {

    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    /**
     * Creates ProductClient instance.
     *
     * @param restTemplate RestTemplate used for HTTP communication
     * @param productServiceUrl base URL of Product Service
     */
    public ProductClient(
            RestTemplate restTemplate,
            @Value("${product.service.url:http://localhost:8081/product-service}") String productServiceUrl
    ) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    /**
     * Сhecks whether product with given id exists in the product service.
     *
     * If product service returns null, validation exception is thrown.
     * @param productId product identifier
     * @throws ValidationException if product does not exist
     */
    public void validateProductExists(Integer productId) {
        Object product = restTemplate.getForObject(
                productServiceUrl + "/rest/products/" + productId,
                Object.class
        );

        if (product == null) {
            throw new ValidationException("Product " + productId + " does not exist");
        }
    }

    /**
     * Checks whether there is enough stock for the required amount.
     *
     * @param productId product identifier
     * @param amount required quantity
     * @throws ValidationException if there is not enough stock
     */
    public void validateStock(Integer productId, int amount) {
        StockItemResponse[] stockItems = restTemplate.getForObject(
                productServiceUrl + "/rest/products/" + productId + "/stock",
                StockItemResponse[].class
        );

        int totalStock = stockItems == null ? 0 :
                Arrays.stream(stockItems)
                        .mapToInt(item -> item.quantity() == null ? 0 : item.quantity())
                        .sum();

        if (totalStock < amount) {
            throw new ValidationException("Not enough stock for product " + productId);
        }
    }

    public BigDecimal getCurrentPrice(Integer productId) {
        PriceResponse[] prices = restTemplate.getForObject(
                productServiceUrl + "/rest/products/" + productId + "/prices",
                PriceResponse[].class
        );

        if (prices == null || prices.length == 0 || prices[0].amount() == null) {
            throw new ValidationException("No price found for product " + productId);
        }

        return prices[0].amount();
    }

    /**
     * Response object for product price data received from product service.
     */
    private record PriceResponse(
            Integer id,
            Integer productId,
            BigDecimal amount,
            String validFrom,
            String validTo,
            boolean sale
    ) {}

    /**
     * Response object for product stock data received from product service.
     */
    private record StockItemResponse(
            Integer id,
            Integer productId,
            Integer quantity,
            String location
    ) {}
}