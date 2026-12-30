package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="orders") @Getter @Setter
public class Order {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; @ManyToOne @JoinColumn(name="user_id") private User user;
 @ManyToOne @JoinColumn(name="branch_id") private Branch branch;
 private String status="PENDING", address; private BigDecimal total=BigDecimal.ZERO;
 @OneToMany(cascade=CascadeType.ALL) @JoinColumn(name="order_id",nullable=false) private List<OrderItem> items=new ArrayList<>();
}
