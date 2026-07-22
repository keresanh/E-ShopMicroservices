package eshopProduct.productService.exeption;

/**
 * Exception used for errors in the persistence layer.
 *
 * This exception is thrown when an operation with the database fails,
 * for example during saving, updating, deleting or loading entities.
 */
public class ShopPersistenceException extends ShopException {
    public ShopPersistenceException() {
        super();
    }

    public ShopPersistenceException(String message) {
        super(message);
    }

    public ShopPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ShopPersistenceException(Throwable cause) {
        super(cause);
    }
}
