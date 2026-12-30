package vn.giagia.web.repository;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
public interface OrderRepository extends JpaRepository<Order,Integer> {
    List<Order> findByUserEmailOrderByIdDesc(String email);
    List<Order> findByBranchIdOrderByIdDesc(Integer branchId);
    @Query(value="select count(*) from branch_products where branch_id=?1 and product_id=?2 and available=1", nativeQuery=true)
    int available(Integer branchId, Integer productId);
    @Query(value="select b.name chiNhanh, cast(o.created_at as date) ngay, count_big(*) soDon, sum(o.total) doanhThu from orders o join branches b on b.id=o.branch_id where o.status='COMPLETED' and (?1=0 or o.branch_id=?1) group by b.name, cast(o.created_at as date) order by ngay desc", nativeQuery=true)
    List<Revenue> revenue(int branchId);
}
