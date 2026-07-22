package eshopBag.bagService.model;

public enum OrderStatus {
    CREATED,
    CONFIRMED,
    CANCELLED;

    /**
     * A simplified State Pattern using enum transition guards.
     */
    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case CREATED ->
                    next == CONFIRMED || next == CANCELLED;
            case CONFIRMED,
                 CANCELLED -> false;
        };
    }
}
