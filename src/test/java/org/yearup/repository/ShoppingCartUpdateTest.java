package org.yearup.repository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.controllers.ShoppingCartController;
import org.yearup.models.User;
import org.yearup.service.ProductService;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;
import java.security.Principal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DataJpaTest
@Import({ShoppingCartService.class, ProductService.class})
@Sql(scripts = "classpath:test-insert-data.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ShoppingCartUpdateTest
{
    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private EntityManager entityManager;

    @Test
    public void updateCart_shouldReturnNewQuantity_whenWebsiteLoadsCart()
            throws Exception
    {
        // arrange
        int userId = 1;
        int productId = 1;
        Principal principal = () -> "test-user";

        UserService userService = mock(UserService.class);
        User user = mock(User.class);

        when(user.getId()).thenReturn(userId);
        when(userService.getIdByUsername("test-user")).thenReturn(userId);
        when(userService.getByUserName("test-user")).thenReturn(user);

        ShoppingCartController controller =
                new ShoppingCartController(shoppingCartService, userService);

        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        shoppingCartService.clearCart(userId);
        shoppingCartService.addToCart(userId, productId);

        mockMvc.perform(get("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items['1'].quantity").value(1));

        // act: same request as Insomnia
        mockMvc.perform(put("/cart/products/1")
                        .principal(principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 4}"))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        // assert: same request the website uses to reload the cart
        mockMvc.perform(get("/cart").principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items['1'].quantity").value(4));
    }
}