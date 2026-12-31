package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.yearup.models.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer>
{
    List<Product> findByCategoryId(int categoryId);

    // Checks if any products belong to the specified category
    boolean existsByCategoryId(int categoryId);

    // Takes stock only if there is enough left. Checking and reducing in one statement means
    // two orders at the same moment can't both take the last copy. Returns 0 if there wasn't enough.
    @Modifying
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity "
            + "WHERE p.productId = :productId AND p.stock >= :quantity")
    int reduceStock(@Param("productId") int productId, @Param("quantity") int quantity);
}
