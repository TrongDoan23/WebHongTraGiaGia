package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="categories") @Getter @Setter
public class Category {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; private String name;
}
