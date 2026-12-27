package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;
import org.yearup.repository.ProductRepository; // Injecting ProductRepository
import org.springframework.http.HttpStatus; // Provides predefined HTTP status codes
import org.springframework.web.server.ResponseStatusException; // Allows Spring to return specific HTTP errors

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository)
    {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> getAllCategories()
    {
        // get all categories
        return categoryRepository.findAll();
    }

    public Category getById(int categoryId)
    {
        // get category by id
        // findById searches for a specific category
        // orElse(null) returns 404 not found if the category doesn't exist
        return categoryRepository.findById(categoryId).orElse(null);
    }

    public Category create(Category category)
    {
        // Ensures that we treat the category as a new entity
        category.setCategoryId(0);

        // Persists new category to MySQL
        return categoryRepository.save(category);
    }

    public Category update(int categoryId, Category category)
    {
        Category existing = categoryRepository.findById(categoryId)
                .orElse(null);

        if (existing == null)
        {
            return null;
        }

        existing.setName(category.getName());
        existing.setDescription(category.getDescription());

        return categoryRepository.save(existing);
    }

    public void delete(int categoryId)
    {
        // Checks if the category exists
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found.");
        }

        // Stop deletion of categories containing products
        if (productRepository.existsByCategoryId(categoryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete a category that contains products");
        }

        // Safely delete the unused category
        categoryRepository.deleteById(categoryId); // Only executes when both previous checks passed
    }
}
