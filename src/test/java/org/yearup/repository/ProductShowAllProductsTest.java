package org.yearup.repository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.Product;
import org.yearup.service.ProductService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@DataJpaTest
@Import(ProductService.class)
@Sql(scripts = "classpath:test-insert-data.sql",
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ProductShowAllProductsTest
{
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductService productService;

    @Test
    public void search_withoutFilters_shouldReturn_allProducts()
    {
        // arrange
        List<Integer> expectedIds = productRepository.findAll()
                .stream()
                .map(Product::getProductId)
                .sorted()
                .toList();

        assertFalse(expectedIds.isEmpty(),
                "The test database should contain products.");

        // act
        List<Integer> actualIds = productService.search(null, null, null, null)
                .stream()
                .map(Product::getProductId)
                .sorted()
                .toList();

        // assert
        assertEquals(expectedIds, actualIds,
                "Show All should return every product exactly once.");
    }
}