package vn.giagia.web.repository;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;

import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    @Query("select p from Product p where p.active = true " +
           "and (:categoryId is null or p.category.id = :categoryId) " +
           "and p.name like concat('%', :q, '%') order by p.id")
    List<Product> search(@Param("categoryId") Integer categoryId, @Param("q") String q);
}
