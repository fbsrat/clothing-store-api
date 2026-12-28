package org.yearup.service;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.CustomerOrderRepository;
import org.yearup.repository.OrderItemRepository;
import org.yearup.repository.OrderItemRepository;

import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.yearup.repository.OrderItemRepository;
import org.yearup.repository.OrderItemRepository;
@Service
public class CheckoutService {

    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final CustomerOrderRepository customerOrderRepository;
    private final OrderItemRepository orderItemRepository;

    public CheckoutService(ShoppingCartService shoppingCartService,
                           ProfileService profileService,
                           CustomerOrderRepository customerOrderRepository,
                           OrderItemRepository orderItemRepository) {
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.customerOrderRepository = customerOrderRepository;
        this.orderItemRepository = orderItemRepository;
    }
    @Transactional
    public CustomerOrder checkout(int userId) {
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Your cart is empty");
        }

        Profile profile = profileService.getByUserId(userId);

        if (profile == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please complete your profile first");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());

        CustomerOrder savedOrder = customerOrderRepository.save(order);

        for (ShoppingCartItem item : cart.getItems().values()) {
            OrderItem line = new OrderItem();
            line.setOrderId(savedOrder.getOrderId());
            line.setProductId(item.getProductId());
            line.setSalesPrice(item.getProduct().getPrice());
            line.setQuantity(item.getQuantity());
            line.setDiscount(item.getProduct().getPrice()
                    .multiply(item.getDiscountPercent())
                    .setScale(2, RoundingMode.HALF_UP));

            orderItemRepository.save(line);
        }

        shoppingCartService.clearCart(userId);
        return savedOrder;
    }
}