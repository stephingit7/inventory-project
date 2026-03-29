package repository;

import model.Product;
import model.SalesData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesRepository extends JpaRepository<SalesData, Long> {

    // Find all sales for a specific product
    List<SalesData> findByProduct(Product product);

    // ML-Ready: find sales within a date range
    List<SalesData> findByProductAndDateBetween(Product product,
                                                LocalDate startDate,
                                                LocalDate endDate);

    // ML-Ready: find sales ordered by date (time-series)
    List<SalesData> findByProductOrderByDateAsc(Product product);
}