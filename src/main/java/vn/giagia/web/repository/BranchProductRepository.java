package vn.giagia.web.repository;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import java.util.List;
import org.springframework.data.jpa.repository.*;
public interface BranchProductRepository extends JpaRepository<BranchProduct, BranchProduct.Key> {
    @Query("select new vn.giagia.web.dto.StockItem(p.id,p.name,x.available) from BranchProduct x, Product p where p.id=x.id.productId and x.id.branchId=?1 order by p.id")
    List<StockItem> stock(Integer branchId);
}
