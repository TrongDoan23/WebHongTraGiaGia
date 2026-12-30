package vn.giagia.web.repository;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByEmail(String email);
    @Query("select u from User u where u.role='ADMIN' or (u.role in ('STAFF','MANAGER') and u.branchId=?1)")
    List<User> staffOf(Integer branchId);
}
