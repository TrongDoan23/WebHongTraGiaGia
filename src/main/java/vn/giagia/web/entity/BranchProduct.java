package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="branch_products") @Getter @Setter
public class BranchProduct {
 @EmbeddedId private Key id; private boolean available=true;
 protected BranchProduct(){}
 public BranchProduct(Integer b,Integer p){id=new Key(b,p);}
 @Embeddable public record Key(Integer branchId,Integer productId) implements java.io.Serializable {}
}
