package org.yearup.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// add the annotations to make this a REST controller
@RestController

// add the annotation to make this controller the endpoint for the following url
@RequestMapping("/categories")
    // http://localhost:8080/categories
// add annotation to allow cross site origin requests
@CrossOrigin

public class CategoriesController
{
    private CategoryService categoryService;
    private ProductService productService;

    // Autowired constructor to inject the categoryService and productService
    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // Get Action Annotation
    @GetMapping
    public List<Category> getAll()
    {
        // find and return all categories
        return categoryService.getAllCategories();
    }

    // Get Action Annotation for ID's
    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable int id)
    {
        // get the category by id
        Category category = categoryService.getById(id);

        // Return 404 if the category does not exist
        if (category == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(category);
    }

    // the url to return all products in category 1 would look like this
    // https://localhost:8080/categories/1/products
    @GetMapping("/{categoryId}/products")
    public ResponseEntity<List<Product>> getProductsById(@PathVariable int categoryId)
    {
        Category category = categoryService.getById(categoryId);

        // Return 404 if the category does not exist
        if (category == null)
        {
            return ResponseEntity.notFound().build();
        }

        // Return all products belonging to the category
        return ResponseEntity.ok(productService.listByCategoryId(categoryId));
    }

    // Post Action Annotation for categories
    @PostMapping

    @PreAuthorize("hasRole('ADMIN')")
    // add annotation to ensure that only an ADMIN can call this function
    public ResponseEntity<Category> addCategory(@RequestBody Category category)
    {
        Category createdCategory = categoryService.create(category);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdCategory);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> updateCategory(
            @PathVariable int id,
            @RequestBody Category category)
    {
        if (category.getName() == null || category.getName().isBlank())
        {
            return ResponseEntity.badRequest().build();
        }

        Category updated = categoryService.update(id, category);

        if (updated == null)
        {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    // Delete Action Annotation for unused categories
    @DeleteMapping("/{id}") // Tells Spring Boot to connect HTTP DELETE requests to this method

    // Admin Annotation to ensure only admins can call this function
    @PreAuthorize("hasRole('ADMIN')")

    public ResponseEntity<Void> deleteCategory(@PathVariable int id)
    {
        // delete the category by id and return status 204 No Content
        categoryService.delete(id);

        // Return 204 No Content upon successful deletion
        return ResponseEntity.noContent().build();
    }
}
