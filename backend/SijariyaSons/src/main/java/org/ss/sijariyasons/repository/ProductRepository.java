package org.ss.sijariyasons.repository;
import org.springframework.data.jpa.repository.JpaRepository; import org.ss.sijariyasons.model.Product; import java.util.*;
public interface ProductRepository extends JpaRepository<Product,Long>{ List<Product> findByActiveTrueOrderByNameAsc(); List<Product> findByActiveTrueAndCategoryIgnoreCaseOrderByNameAsc(String category); List<Product> findByNameContainingIgnoreCaseAndActiveTrue(String q); }
