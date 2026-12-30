package vn.giagia.web.service;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import com.cloudinary.Cloudinary;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service @Transactional
public class AdminService {
    private final ProductRepository products; final CategoryRepository categories; final ToppingRepository toppings;
    private final BranchRepository branches; final BranchProductRepository stock; final UserRepository users;
    private final OrderRepository orderRepo;
    private final PasswordEncoder pe; private final String cloudUrl;
    AdminService(ProductRepository p, CategoryRepository c, ToppingRepository t, BranchRepository b, BranchProductRepository s,
            UserRepository u, OrderRepository o, PasswordEncoder pe, @Value("${app.cloudinary-url}") String cloudUrl){
        products=p;categories=c;toppings=t;branches=b;stock=s;users=u;orderRepo=o;this.pe=pe;this.cloudUrl=cloudUrl;
    }
    public java.util.List<Revenue> orders(int branchId){ return orderRepo.revenue(branchId); }
    public java.util.List<Product> products(){ return products.findAll(); }
    public java.util.List<Category> categories(){ return categories.findAll(); }
    public java.util.List<Topping> toppings(){ return toppings.findAll(); }
    public java.util.List<Branch> branches(){ return branches.findAll(); }
    public java.util.List<User> users(){ return users.findAll(); }
    public User user(String email){ return users.findByEmail(email).orElseThrow(); }
    public java.util.List<StockItem> stock(Integer b){ return stock.stock(b); }
    private static String text(String s){
        if(s==null||s.isBlank()) throw new IllegalArgumentException("Không được để trống");
        return s.trim();
    }
    private static BigDecimal money(BigDecimal v){
        if(v.signum()<0) throw new IllegalArgumentException("Giá không được âm");
        return v;
    }
    public void saveProduct(Integer id, String name, BigDecimal price, Integer categoryId, boolean active, MultipartFile image) throws IOException {
        var p = id==null ? new Product() : products.findById(id).orElseThrow();
        p.setName(text(name)); p.setPrice(money(price)); p.setCategory(categories.findById(categoryId).orElseThrow());
        p.setActive(id==null || active);
        if(image!=null && !image.isEmpty()){
            if(cloudUrl.isBlank() || image.getContentType()==null || !image.getContentType().startsWith("image/"))
                throw new IllegalArgumentException("Cần file ảnh và cấu hình Cloudinary");
            p.setImageUrl((String)new Cloudinary(cloudUrl).uploader().upload(image.getBytes(), Map.of()).get("secure_url"));
        }
        products.save(p);
        if(id==null) branches.findAll().forEach(b -> stock.save(new BranchProduct(b.getId(),p.getId())));
    }
    public void addCategory(String name){ var c=new Category(); c.setName(text(name)); categories.save(c); }
    public void addTopping(String name, BigDecimal price){ var t=new Topping(); t.setName(text(name)); t.setPrice(money(price)); toppings.save(t); }
    public void addBranch(String name, String address){
        var b=new Branch(); b.setName(text(name)); b.setAddress(text(address)); branches.save(b);
        products.findAll().forEach(p -> stock.save(new BranchProduct(b.getId(),p.getId())));
    }
    public void addStaff(String email, String fullName, String password, String role, Integer branchId){
        var mail=text(email).toLowerCase();
        if(password.length()<8 || !(role.equals("STAFF")||role.equals("MANAGER")) || users.findByEmail(mail).isPresent())
            throw new IllegalArgumentException("Email đã dùng hoặc mật khẩu dưới 8 ký tự");
        users.save(new User(mail,pe.encode(password),text(fullName),role,branchId));
    }
    public void toggle(Integer branchId, Integer productId){
        var x=stock.findById(new BranchProduct.Key(branchId,productId)).orElseThrow();
        x.setAvailable(!x.isAvailable());
    }
}
