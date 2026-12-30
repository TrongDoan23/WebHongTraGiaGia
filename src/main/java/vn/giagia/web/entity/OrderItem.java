package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="order_items") @Getter @Setter
public class OrderItem {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; @ManyToOne @JoinColumn(name="product_id") private Product product;
 @Column(columnDefinition="char(1)") private String size; private int quantity; private BigDecimal unitPrice;
 @ElementCollection @CollectionTable(name="order_item_toppings",joinColumns=@JoinColumn(name="order_item_id")) private Set<ToppingLine> toppings=new HashSet<>();
}
