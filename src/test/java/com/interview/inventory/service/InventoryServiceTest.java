package com.interview.inventory.service;

import com.interview.inventory.dto.InventoryValueResponse;
import com.interview.inventory.dto.ProductValuationDto;
import com.interview.inventory.model.Product;
import com.interview.inventory.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void calculateInventoryValue_accumulatesDiscountsAcrossMultipleQualifyingLines() {
        Product laptop = createProduct(1L, "Laptop", 5000.00, 10);
        Product monitor = createProduct(2L, "Monitor", 1000.00, 10);
        when(productRepository.findAll()).thenReturn(List.of(laptop, monitor));

        InventoryValueResponse response = inventoryService.calculateInventoryValue();

        assertEquals(new BigDecimal("60000.00"), response.getGrossValue());
        assertEquals(new BigDecimal("6000.00"), response.getTotalDiscountAmount());
        assertEquals(new BigDecimal("54000.00"), response.getNetValue());
        assertEquals(
                "A 10% discount is applied to any product line with a total value over $5000.00.",
                response.getDiscountDetails()
        );

        List<ProductValuationDto> breakdown = response.getProductBreakdown();
        assertEquals(2, breakdown.size());

        ProductValuationDto laptopDto = breakdown.get(0);
        assertEquals(1L, laptopDto.getProductId());
        assertEquals("Laptop", laptopDto.getProductName());
        assertEquals(10, laptopDto.getQuantity());
        assertEquals(new BigDecimal("5000.00"), laptopDto.getUnitPrice());
        assertEquals(new BigDecimal("50000.00"), laptopDto.getLineGrossValue());
        assertEquals(new BigDecimal("5000.00"), laptopDto.getDiscountApplied());
        assertEquals(new BigDecimal("45000.00"), laptopDto.getLineNetValue());

        ProductValuationDto monitorDto = breakdown.get(1);
        assertEquals(2L, monitorDto.getProductId());
        assertEquals("Monitor", monitorDto.getProductName());
        assertEquals(10, monitorDto.getQuantity());
        assertEquals(new BigDecimal("1000.00"), monitorDto.getUnitPrice());
        assertEquals(new BigDecimal("10000.00"), monitorDto.getLineGrossValue());
        assertEquals(new BigDecimal("1000.00"), monitorDto.getDiscountApplied());
        assertEquals(new BigDecimal("9000.00"), monitorDto.getLineNetValue());
    }

    @Test
    void calculateInventoryValue_appliesNoDiscountAtExactThreshold() {
        Product desk = createProduct(1L, "Desk", 500.00, 10);
        when(productRepository.findAll()).thenReturn(List.of(desk));

        InventoryValueResponse response = inventoryService.calculateInventoryValue();

        assertEquals(new BigDecimal("5000.00"), response.getGrossValue());
        assertEquals(new BigDecimal("0.00"), response.getTotalDiscountAmount());
        assertEquals(new BigDecimal("5000.00"), response.getNetValue());
        assertEquals(1, response.getProductBreakdown().size());

        ProductValuationDto deskDto = response.getProductBreakdown().get(0);
        assertEquals(new BigDecimal("5000.00"), deskDto.getLineGrossValue());
        assertEquals(new BigDecimal("0.00"), deskDto.getDiscountApplied());
        assertEquals(new BigDecimal("5000.00"), deskDto.getLineNetValue());
    }

    @Test
    void calculateInventoryValue_appliesNoDiscountBelowThreshold() {
        Product keyboard = createProduct(1L, "Keyboard", 100.00, 5);
        Product mouse = createProduct(2L, "Mouse", 50.00, 4);
        when(productRepository.findAll()).thenReturn(List.of(keyboard, mouse));

        InventoryValueResponse response = inventoryService.calculateInventoryValue();

        assertEquals(new BigDecimal("700.00"), response.getGrossValue());
        assertEquals(new BigDecimal("0.00"), response.getTotalDiscountAmount());
        assertEquals(new BigDecimal("700.00"), response.getNetValue());
        assertEquals(2, response.getProductBreakdown().size());

        assertEquals(new BigDecimal("0.00"), response.getProductBreakdown().get(0).getDiscountApplied());
        assertEquals(new BigDecimal("500.00"), response.getProductBreakdown().get(0).getLineNetValue());
        assertEquals(new BigDecimal("0.00"), response.getProductBreakdown().get(1).getDiscountApplied());
        assertEquals(new BigDecimal("200.00"), response.getProductBreakdown().get(1).getLineNetValue());
    }

    @Test
    void calculateInventoryValue_returnsZeroTotalsForEmptyInventory() {
        when(productRepository.findAll()).thenReturn(List.of());

        InventoryValueResponse response = inventoryService.calculateInventoryValue();

        assertEquals(new BigDecimal("0.00"), response.getGrossValue());
        assertEquals(new BigDecimal("0.00"), response.getTotalDiscountAmount());
        assertEquals(new BigDecimal("0.00"), response.getNetValue());
        assertTrue(response.getProductBreakdown().isEmpty());
    }

    @Test
    void calculateInventoryValue_appliesDiscountOnlyToQualifyingLineInMixedInventory() {
        Product monitor = createProduct(1L, "Monitor", 1000.00, 10);
        Product cable = createProduct(2L, "Cable", 25.00, 4);
        when(productRepository.findAll()).thenReturn(List.of(monitor, cable));

        InventoryValueResponse response = inventoryService.calculateInventoryValue();

        assertEquals(new BigDecimal("10100.00"), response.getGrossValue());
        assertEquals(new BigDecimal("1000.00"), response.getTotalDiscountAmount());
        assertEquals(new BigDecimal("9100.00"), response.getNetValue());
        assertEquals(new BigDecimal("1000.00"), response.getProductBreakdown().get(0).getDiscountApplied());
        assertEquals(new BigDecimal("0.00"), response.getProductBreakdown().get(1).getDiscountApplied());
    }

    private Product createProduct(Long id, String name, double price, int quantity) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setQuantity(quantity);
        return product;
    }
}
