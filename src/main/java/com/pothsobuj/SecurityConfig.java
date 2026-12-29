package com.pothsobuj;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
  @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

  @Bean UserDetailsService userDetails(UserRepo repo) {
    return name -> repo.findByUsername(name)
            .map(u -> User.withUsername(u.username).password(u.password).roles(u.role).build())
            .orElseThrow(() -> new UsernameNotFoundException(name));
  }

  @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(a -> a
                    .requestMatchers("/", "/login", "/register", "/style.css").permitAll()
                    .requestMatchers("/admin/**").hasRole("ADMIN")
                    .requestMatchers("/plan", "/trips/**").hasRole("USER")
                    .requestMatchers("/rides/**").hasAnyRole("USER", "DRIVER")
                    .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/dashboard", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login"));
    return http.build();
  }
}