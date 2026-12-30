package vn.giagia.web.service;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import java.time.Instant;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder pe; private final JwtEncoder jwt;
    AuthService(UserRepository users,PasswordEncoder pe,JwtEncoder jwt){this.users=users;this.pe=pe;this.jwt=jwt;}
    public Optional<String> login(String email,String password){
        return users.findByEmail(email.trim().toLowerCase()).filter(u->pe.matches(password,u.getPasswordHash())).map(u->{
            var now=Instant.now();
            var claims=JwtClaimsSet.builder().subject(u.getEmail()).claim("role",u.getRole()).issuedAt(now).expiresAt(now.plusSeconds(7200)).build();
            return jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        });
    }
    public boolean register(String email,String password,String fullName){
        var mail=email.trim().toLowerCase();
        if(password.length()<8||fullName.isBlank()||users.findByEmail(mail).isPresent()) return false;
        users.save(new User(mail,pe.encode(password),fullName.trim(),"CUSTOMER",null));
        return true;
    }
}
