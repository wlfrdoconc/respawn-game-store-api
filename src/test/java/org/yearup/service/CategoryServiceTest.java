package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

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
        CategoryService service = new CategoryService(repository);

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
}
