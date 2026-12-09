package com.shopzy.catalog;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void categoriesEndpointReturns8MainCategoriesWithSubcategories() throws Exception {
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(8)))
                .andExpect(jsonPath("$.data[0].subcategories", hasSize(greaterThan(3))))
                .andExpect(jsonPath("$.data[0].productCount", greaterThan(0)));
    }

    @Test
    void brandsEndpointReturnsAtLeast20SeededBrands() throws Exception {
        mockMvc.perform(get("/api/v1/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(20))));
    }

    @Test
    void productsEndpointReturnsOver100SeededProductsWithPagination() throws Exception {
        mockMvc.perform(get("/api/v1/products").param("page", "0").param("size", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(12)))
                .andExpect(jsonPath("$.data.totalElements", greaterThanOrEqualTo(100)))
                .andExpect(jsonPath("$.data.first").value(true));
    }

    @Test
    void searchAndFiltersExecuteAgainstBackendQueries() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("q", "MacBook")
                        .param("category", "electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].brandName").value("Apple"));

        mockMvc.perform(get("/api/v1/products")
                        .param("brand", "sony")
                        .param("minPrice", "20000")
                        .param("maxPrice", "30000")
                        .param("inStock", "true")
                        .param("minRating", "4.5")
                        .param("minDiscount", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.data.content[0].brandSlug").value("sony"));
    }

    @Test
    void sortingAndPriceValidationWorkCorrectly() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .param("sort", "price_asc")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(5)));

        mockMvc.perform(get("/api/v1/products")
                        .param("minPrice", "5000")
                        .param("maxPrice", "1000"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void productDetailsByIdAndSlugAndSuggestionsAnd404Work() throws Exception {
        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1));

        mockMvc.perform(get("/api/v1/products/slug/sony-wh-1000xm5-wireless-anc-headphones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sku").value("ELEC-AUD-001"))
                .andExpect(jsonPath("$.data.images", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.data.variants", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.data.specifications.Driver", is("30mm Carbon Fiber")));

        mockMvc.perform(get("/api/v1/products/suggestions").param("q", "Sony"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/api/v1/products/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
