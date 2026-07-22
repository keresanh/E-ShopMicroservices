package eshopProduct.productService.exeption;

/**
 * Base runtime exception for the shop application.
 *
 * This exception is used as a parent class for custom exceptions
 * related to the business logic or persistence layer.
 */
public class ShopException extends RuntimeException {

    public ShopException() {
    }

    public ShopException(String message) {
        super(message);
    }

    public ShopException(String message, Throwable cause) {
        super(message, cause);
    }

    public ShopException(Throwable cause) {
        super(cause);
    }
}
