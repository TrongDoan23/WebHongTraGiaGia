package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="users") @Getter @Setter
public class User {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; private String email, passwordHash, fullName, role; private Integer branchId;
 protected User(){}
 public User(String email,String hash,String name,String role,Integer branchId){this.email=email;passwordHash=hash;fullName=name;this.role=role;this.branchId=branchId;}
}
