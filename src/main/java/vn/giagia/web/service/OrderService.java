package vn.giagia.web.service;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class OrderService {
    public static final Map<String,String> NEXT=Map.of("PENDING","CONFIRMED","CONFIRMED","PREPARING","PREPARING","DELIVERING","DELIVERING","COMPLETED");
    private final OrderRepository orders; private final ProductRepository products; private final ToppingRepository toppings;
    private final BranchRepository branches; private final UserRepository users; private final SimpMessagingTemplate ws;
    OrderService(OrderRepository o,ProductRepository p,ToppingRepository t,BranchRepository b,UserRepository u,SimpMessagingTemplate ws){
        orders=o;products=p;toppings=t;branches=b;users=u;this.ws=ws;
    }
    private ResponseStatusException bad(){ return new ResponseStatusException(HttpStatus.BAD_REQUEST); }
    public User user(String email){ return users.findByEmail(email).orElseThrow(this::bad); }
    public List<Branch> branches(){ return branches.findAll(); }
    public CartItem item(Integer productId,String size,int quantity,List<Integer> toppingIds){
        var p=products.findById(productId).orElseThrow(this::bad);
        if(!p.isActive()||!List.of("M","L").contains(size)||quantity<1||quantity>20) throw bad();
        var chosen=toppings.findAllById(toppingIds==null?List.<Integer>of():toppingIds);
        var price=p.getPrice().add(BigDecimal.valueOf(size.equals("L")?5000:0));
        for(var t:chosen) price=price.add(t.getPrice());
        return new CartItem(productId,p.getName(),size,quantity,chosen.stream().map(Topping::getId).toList(),price);
    }
    public boolean place(String email,Integer branchId,String address,List<CartItem> cart){
        var o=new Order();
        o.setUser(user(email)); o.setBranch(branches.findById(branchId).orElseThrow(this::bad)); o.setAddress(address.trim());
        for(var c:cart){
            if(orders.available(branchId,c.productId())==0) return false;
            var i=new OrderItem();
            i.setProduct(products.findById(c.productId()).orElseThrow(this::bad));
            i.setSize(c.size()); i.setQuantity(c.quantity()); i.setUnitPrice(c.unitPrice());
            toppings.findAllById(c.toppingIds()).forEach(t->i.getToppings().add(new ToppingLine(t.getId(),t.getPrice())));
            o.getItems().add(i);
            o.setTotal(o.getTotal().add(c.unitPrice().multiply(BigDecimal.valueOf(c.quantity()))));
        }
        orders.save(o); notifyUsers(o); return true;
    }
    public List<Order> list(User u){
        if(u.getRole().equals("ADMIN")) return orders.findAll();
        return u.getRole().equals("CUSTOMER") ? orders.findByUserEmailOrderByIdDesc(u.getEmail()) : orders.findByBranchIdOrderByIdDesc(u.getBranchId());
    }
    public void changeStatus(String email,Integer id,boolean cancel){
        var u=user(email); var o=orders.findById(id).orElseThrow(this::bad);
        boolean staff=u.getRole().equals("ADMIN")||(!u.getRole().equals("CUSTOMER")&&o.getBranch().getId().equals(u.getBranchId()));
        boolean owner=o.getUser().getId().equals(u.getId());
        if(cancel&&(staff||owner)&&o.getStatus().equals("PENDING")) o.setStatus("CANCELLED");
        else if(!cancel&&staff&&NEXT.containsKey(o.getStatus())) o.setStatus(NEXT.get(o.getStatus()));
        else throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        orders.save(o); notifyUsers(o);
    }
    private void notifyUsers(Order o){
        var to=new HashSet<String>(); to.add(o.getUser().getEmail());
        users.staffOf(o.getBranch().getId()).forEach(u->to.add(u.getEmail()));
        to.forEach(e->ws.convertAndSendToUser(e,"/queue/orders",o.getId()));
    }
}
