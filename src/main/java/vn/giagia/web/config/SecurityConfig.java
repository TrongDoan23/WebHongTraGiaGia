package vn.giagia.web.config;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }
    @Bean JwtEncoder jwtEncoder(@Value("${app.jwt-secret}") String s){
        return new NimbusJwtEncoder(new ImmutableSecret<>(s.getBytes()));
    }
    @Bean JwtDecoder jwtDecoder(@Value("${app.jwt-secret}") String s){
        return NimbusJwtDecoder.withSecretKey(new SecretKeySpec(s.getBytes(),"HmacSHA256")).macAlgorithm(MacAlgorithm.HS256).build();
    }
    @Bean SecurityFilterChain chain(HttpSecurity http, JwtDecoder decoder) throws Exception {
        var jwtFilter = new OncePerRequestFilter(){
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain fc) throws ServletException, IOException {
                for (Cookie c : Optional.ofNullable(req.getCookies()).orElse(new Cookie[0]))
                    if (c.getName().equals("token")) try {
                        Jwt jwt = decoder.decode(c.getValue());
                        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(jwt.getSubject(), null,
                            List.of(new SimpleGrantedAuthority("ROLE_"+jwt.getClaimAsString("role")))));
                    } catch (JwtException ignored) {}
                fc.doFilter(req,res);
            }
        };
        return http
            .csrf(c -> c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
            .sessionAuthenticationStrategy((auth, req, res) -> {}))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.requestMatchers("/","/css/**","/login","/register","/error").permitAll().requestMatchers("/admin/**").hasRole("ADMIN").requestMatchers("/branch/**","/report").hasAnyRole("ADMIN","MANAGER")
                .anyRequest().authenticated())
            .exceptionHandling(e -> e.authenticationEntryPoint((req,res,ex) -> res.sendRedirect("/login")))
            .logout(l -> l.disable())
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
    @Bean CommandLineRunner seed(UserRepository users, PasswordEncoder pe, @Value("${app.seed-password}") String pw){
        return args -> {
            if (users.findByEmail("admin@giagia.vn").isPresent()) return;
            users.save(new User("admin@giagia.vn", pe.encode(pw), "Quản trị", "ADMIN", null));
            users.save(new User("staff1@giagia.vn", pe.encode(pw), "Nhân viên Thủ Đức", "STAFF", 1));
        };
    }
}
