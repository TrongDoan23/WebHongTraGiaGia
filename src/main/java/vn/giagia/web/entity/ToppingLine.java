package vn.giagia.web.entity;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
@Embeddable
public record ToppingLine(Integer toppingId, BigDecimal price) {}
