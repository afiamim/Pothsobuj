package com.pothsobuj;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class PothsobujApplication {
  public static void main(String[] args) { SpringApplication.run(PothsobujApplication.class, args); }

  // Demo admin for local development only: change before deploying
  @Bean CommandLineRunner seed(UserRepo users, PasswordEncoder enc) {
    return args -> {
      if (users.findByUsername("admin").isEmpty())
        users.save(new AppUser("admin", enc.encode("admin123"), "ADMIN"));
    };
  }
}
