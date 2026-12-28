package org.yearup.controllers;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.CustomerOrder;
import org.yearup.service.UserService;
import org.yearup.service.CheckoutService;
import java.security.Principal;

@RestController
@RequestMapping("/orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrderController {

    private final CheckoutService checkoutService;
    private final UserService userService;

    public OrderController(CheckoutService checkoutService,
                           UserService userService) {
        this.checkoutService = checkoutService;
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder placeOrder(Principal principal) {
        int userId = userService.getIdByUsername(principal.getName());

        if (userId == -1) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        return checkoutService.checkout(userId);
    }
}