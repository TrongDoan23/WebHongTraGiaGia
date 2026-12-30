package vn.giagia.web.dto;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
public record CartItem(Integer productId, String name, String size, int quantity, List<Integer> toppingIds, BigDecimal unitPrice) implements Serializable {
    public BigDecimal total(){ return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
