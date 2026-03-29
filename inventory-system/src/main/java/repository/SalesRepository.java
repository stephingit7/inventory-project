package repository;

import model.SalesData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesRepository extends JpaRepository<SalesData, Long> {

    // Derived query: finds all sales records where product.id matches
    List<SalesData> findByProductId(Long productId);
}