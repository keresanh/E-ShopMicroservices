package eshopProduct.productService.exeption;

/**
 * Exception used when a requested resource is not found.
 *
 * This exception is usually thrown when an entity with the given id
 * or another identifier does not exist in the application.
 */
public class ShopNotFoundException extends ShopException {
    public ShopNotFoundException(String message) {
        super(message);
    }

    public ShopNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ShopNotFoundException create(String resourceName, Object identifier) {
        return new ShopNotFoundException(resourceName + " identified by " + identifier + " not found.");
    }
}
