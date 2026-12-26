package com.interview.inventory.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getTotalValue_returnsSeededValuationWithAccumulatedDiscounts() throws Exception {
        mockMvc.perform(get("/api/inventory/value"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.grossValue").value(60000.00))
                .andExpect(jsonPath("$.totalDiscountAmount").value(6000.00))
                .andExpect(jsonPath("$.netValue").value(54000.00))
                .andExpect(jsonPath("$.discountDetails")
                        .value("A 10% discount is applied to any product line with a total value over $5000.00."))
                .andExpect(jsonPath("$.productBreakdown", hasSize(2)));
    }
}
