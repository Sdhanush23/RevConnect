package com.revconnect.service;

import com.revconnect.dao.ProductDAO;
import com.revconnect.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductDAO mockProductDAO;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        productService = new ProductService(mockProductDAO);
    }

    // 1️ createProduct success
    @Test
    void testCreateProduct_Success() {

        Product product = new Product();

        when(mockProductDAO.createProduct(product)).thenReturn(true);

        boolean result = productService.createProduct(product);

        assertTrue(result);
        verify(mockProductDAO, times(1)).createProduct(product);
    }

    // 2️ updateProduct success
    @Test
    void testUpdateProduct_Success() {

        Product product = new Product();

        when(mockProductDAO.updateProduct(product)).thenReturn(true);

        boolean result = productService.updateProduct(product);

        assertTrue(result);
        verify(mockProductDAO).updateProduct(product);
    }

    // 3️ deleteProduct success
    @Test
    void testDeleteProduct_Success() {

        when(mockProductDAO.deleteProduct(10, 1)).thenReturn(true);

        boolean result = productService.deleteProduct(10, 1);

        assertTrue(result);
        verify(mockProductDAO).deleteProduct(10, 1);
    }

    // 4️ getProductsByBusiness
    @Test
    void testGetProductsByBusiness() {

        when(mockProductDAO.getProductsByBusiness(5))
                .thenReturn(List.of(new Product(), new Product()));

        List<Product> products = productService.getProductsByBusiness(5);

        assertEquals(2, products.size());
        verify(mockProductDAO).getProductsByBusiness(5);
    }

    // 5️ isProductUsed
    @Test
    void testIsProductUsed() {

        when(mockProductDAO.isProductUsed(100)).thenReturn(true);

        boolean result = productService.isProductUsed(100);

        assertTrue(result);
        verify(mockProductDAO).isProductUsed(100);
    }
}
