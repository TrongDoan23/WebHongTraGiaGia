package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="products") @Getter @Setter
public class Product {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
 private String name, imageUrl; private BigDecimal price; private boolean active=true;
}
