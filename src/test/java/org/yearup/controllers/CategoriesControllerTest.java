package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoriesControllerTest
{
    private final CategoryService categoryService =
            mock(CategoryService.class);

    private final ProductService productService =
            mock(ProductService.class);

    private final CategoriesController controller =
            new CategoriesController(categoryService, productService);

    @Test
    void getAll_shouldReturnAllCategories()
    {
        // Arrange
        Category category = new Category();
        category.setCategoryId(1);

        when(categoryService.getAllCategories())
                .thenReturn(List.of(category));

        // Act
        List<Category> actual = controller.getAll();

        // Assert
        assertEquals(1, actual.size());
        assertTrue(actual.contains(category));
    }

    @Test
    void getById_shouldReturn200WhenCategoryExists()
    {
        // Arrange
        Category category = new Category();
        category.setCategoryId(1);

        when(categoryService.getById(1))
                .thenReturn(category);

        // Act
        ResponseEntity<Category> response = controller.getById(1);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        assertEquals(category, response.getBody());
    }

    @Test
    void getById_shouldReturn404WhenCategoryDoesNotExist()
    {
        // Arrange
        when(categoryService.getById(9999))
                .thenReturn(null);

        // Act
        ResponseEntity<Category> response = controller.getById(9999);

        // Assert
        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
    }

    // Issue #14: Products-by-category endpoint

    @Test
    void getProductsById_shouldReturnProducts()
    {
        // Arrange
        CategoryService categoryService = mock(CategoryService.class);
        ProductService productService = mock(ProductService.class);

        CategoriesController controller =
                new CategoriesController(categoryService, productService);

        Category category = new Category();

        Product product = new Product();
        product.setCategoryId(1);

        when(categoryService.getById(1)).thenReturn(category);
        when(productService.listByCategoryId(1))
                .thenReturn(List.of(product));

        // Act
        ResponseEntity<List<Product>> actual =
                controller.getProductsById(1);

        // Assert
        assertEquals(HttpStatus.OK, actual.getStatusCode());
        assertEquals(List.of(product), actual.getBody());
    }

    @Test
    void getProductsById_shouldReturnNotFound()
    {
        // Arrange
        CategoryService categoryService = mock(CategoryService.class);
        ProductService productService = mock(ProductService.class);

        CategoriesController controller =
                new CategoriesController(categoryService, productService);

        when(categoryService.getById(9999)).thenReturn(null);

        // Act
        ResponseEntity<List<Product>> actual =
                controller.getProductsById(9999);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, actual.getStatusCode());
        assertNull(actual.getBody());
        verifyNoInteractions(productService);
    }

    @Test
    void getProductsById_shouldReturnEmptyList()
    {
        // Arrange
        CategoryService categoryService = mock(CategoryService.class);
        ProductService productService = mock(ProductService.class);

        CategoriesController controller =
                new CategoriesController(categoryService, productService);

        Category category = new Category();

        when(categoryService.getById(1)).thenReturn(category);
        when(productService.listByCategoryId(1))
                .thenReturn(List.of());

        // Act
        ResponseEntity<List<Product>> actual =
                controller.getProductsById(1);

        // Assert
        assertEquals(HttpStatus.OK, actual.getStatusCode());
        assertEquals(List.of(), actual.getBody());
    }

    @Test
    void addCategory_shouldReturnCreatedCategory()
    {
        Category category = new Category();
        category.setName("Retro Games");
        category.setDescription("Classic video games");

        Category savedCategory = new Category();
        savedCategory.setCategoryId(4);
        savedCategory.setName("Retro Games");
        savedCategory.setDescription("Classic video games");

        when(categoryService.create(category)).thenReturn(savedCategory);

        ResponseEntity<Category> response =
                controller.addCategory(category);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(savedCategory, response.getBody());

        verify(categoryService).create(category);
    }
}