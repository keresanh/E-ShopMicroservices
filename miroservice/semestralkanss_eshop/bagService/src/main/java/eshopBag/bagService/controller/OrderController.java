package eshopBag.bagService.controller;

import eshopBag.bagService.dto.OrderDto;
import eshopBag.bagService.dto.mapper.OrderDtoMapper;
import eshopBag.bagService.exception.ValidationException;
import eshopBag.bagService.model.Order;
import eshopBag.bagService.security.SecurityUtils;
import eshopBag.bagService.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for managing customer orders.
 * Allows customers to view their order history, check order details,
 * create new orders from a cart, confirm, or cancel them.
 */
@RestController
@RequestMapping(value = "/rest/orders")
@PreAuthorize("hasRole('CUSTOMER')")
public class OrderController {

    private final OrderService orderService;
    private final OrderDtoMapper dtoMapper;

    public OrderController(OrderService orderService, OrderDtoMapper dtoMapper) {
        this.orderService = orderService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Get the current user's order history
     * GET /rest/orders
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getMyOrders() {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        return orderService.getAllByCustomer(customerId)
                .stream()
                .map(dtoMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get details of a specific order
     * GET /rest/orders/{id}
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public OrderDto getOrder(@PathVariable Integer id) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        Order order = orderService.find(id);

        // Ensure the order belongs to the authenticated customer
        if (!order.getCustomerId().equals(customerId)) {
            throw new ValidationException("Access denied: order does not belong to you");
        }
        return dtoMapper.toDto(order);
    }

    /**
     * Create order from current cart
     * POST /rest/orders
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto createOrder() {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        Order order = orderService.createOrderFromBag(customerId);
        return dtoMapper.toDto(order);
    }

    /**
     * Confirm the order
     * POST /rest/orders/{id}/confirmation
     */
    @PostMapping(value = "/{id}/confirmation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmOrder(@PathVariable Integer id) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        orderService.confirmOrder(customerId, id);
    }

    /**
     * Cancel order
     * POST /rest/orders/{id}/cancellation
     */
    @PostMapping(value = "/{id}/cancellation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelOrder(@PathVariable Integer id) {
        Integer customerId = SecurityUtils.getCurrentCustomerId();
        orderService.cancelOrder(customerId, id);
    }
}
