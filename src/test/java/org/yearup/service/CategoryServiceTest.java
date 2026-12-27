package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import org.yearup.repository.ProductRepository;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest
{
    @Test
    void getAllCategories_shouldReturnAllCategories()
    {
        // Arrange
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        Category category1 = new Category();
        Category category2 = new Category();

        category1.setCategoryId(1);
        category2.setCategoryId(2);

        when(repository.findAll())
                .thenReturn(List.of(category1, category2));

        // Act
        List<Category> actual = service.getAllCategories();

        // Assert
        assertEquals(2, actual.size());
        assertTrue(actual.contains(category1));
        assertTrue(actual.contains(category2));
    }

    @Test
    void create_shouldResetIdAndSaveCategory()
    {
        // Arrange
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        Category category = new Category();
        category.setCategoryId(99);
        category.setName("Retro Games");
        category.setDescription("Classic video games");

        Category savedCategory = new Category();
        savedCategory.setCategoryId(4);
        savedCategory.setName("Retro Games");
        savedCategory.setDescription("Classic video games");

        when(repository.save(category)).thenAnswer(invocation -> {
            Category submitted = invocation.getArgument(0);
            assertEquals(0, submitted.getCategoryId());
            return savedCategory;
        });

        // Act
        Category result = service.create(category);

        // Assert
        assertEquals(savedCategory, result);
        assertEquals(4, result.getCategoryId());

        verify(repository).save(category);
    }

    // Issue #19: Administrator category updates

    @Test
    void update_shouldUpdateAndSaveCategory()
    {
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        Category existing = new Category();
        existing.setCategoryId(4);
        existing.setName("Retro Games");

        Category updated = new Category();
        updated.setName("Classic Games");
        updated.setDescription("Classic video games");

        when(repository.findById(4))
                .thenReturn(Optional.of(existing));

        when(repository.save(existing))
                .thenReturn(existing);

        Category result = service.update(4, updated);

        assertEquals(4, result.getCategoryId());
        assertEquals("Classic Games", result.getName());
        assertEquals("Classic video games", result.getDescription());

        verify(repository).save(existing);
    }

    @Test
    void update_shouldReturnNullWhenCategoryDoesNotExist()
    {
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        when(repository.findById(9999))
                .thenReturn(Optional.empty());

        Category result = service.update(9999, new Category());

        assertNull(result);
        verify(repository, never()).save(any(Category.class));
    }

    @Test
    void delete_shouldDeleteUnusedCategory()
    {
        // Arrange
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        int categoryId = 4;

        // Simulate an existing category without products
        when(repository.existsById(categoryId)).thenReturn(true);
        when(productRepository.existsByCategoryId(categoryId)).thenReturn(false);

        // Act
        service.delete(categoryId);

        // Assert
        verify(repository).deleteById(categoryId);
    }

    @Test
    void delete_shouldThrow404WhenCategoryDoesNotExist()
    {
        // Arrange
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        int categoryId = 9999;

        // Simulate a category that does not exist
        when(repository.existsById(categoryId)).thenReturn(false);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.delete(categoryId)
        );

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        // Verify that no deletion was attempted
        verify(repository, never()).deleteById(anyInt());
    }

    @Test
    void delete_shouldThrow409WhenCategoryContainsProducts()
    {
        // Arrange
        CategoryRepository repository = mock(CategoryRepository.class);
        ProductRepository productRepository = mock(ProductRepository.class);

        CategoryService service = new CategoryService(
                repository, productRepository);

        int categoryId = 1;

        // Simulate an existing category containing products
        when(repository.existsById(categoryId)).thenReturn(true);
        when(productRepository.existsByCategoryId(categoryId)).thenReturn(true);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.delete(categoryId)
        );

        // Assert
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        // Verify that the category was never deleted
        verify(repository, never()).deleteById(anyInt());

        // Verify that no products were deleted
        verify(productRepository, never()).deleteById(anyInt());
    }
}
