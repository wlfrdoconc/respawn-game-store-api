package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.yearup.models.Category;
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
}