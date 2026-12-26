package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;

@Service
public class CategoryService
{
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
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
        // delete category
    }
}
