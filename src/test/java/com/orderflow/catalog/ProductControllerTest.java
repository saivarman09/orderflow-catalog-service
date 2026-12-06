package com.orderflow.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
class ProductControllerTest {

    @Autowired
    private ProductController controller;

    @Test
    void listsAllSeededProducts() {
        assertThat(controller.list(null, null)).hasSize(12);
    }

    @Test
    void filtersByCategoryIgnoringCase() {
        assertThat(controller.list("monitors", null))
                .hasSize(3)
                .allMatch(p -> p.category().equals("Monitors"));
    }

    @Test
    void filtersByBrand() {
        assertThat(controller.list(null, "dell"))
                .extracting(ProductResponse::brand)
                .containsOnly("Dell");
    }

    @Test
    void combinesCategoryAndBrand() {
        assertThat(controller.list("Laptops", "HP")).hasSize(1);
    }

    @Test
    void returnsProductById() {
        ProductResponse first = controller.list(null, null).get(0);
        assertThat(controller.getById(first.id()).sku()).isEqualTo(first.sku());
    }

    @Test
    void unknownIdGivesNotFound() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.getById(999_999L));
        assertThat(ex.getStatusCode().value()).isEqualTo(404);
    }
}
