package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.*;
@Entity @Table(name="branches") @Getter @Setter
public class Branch {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id; private String name, address;
}
