package com.pothsobuj;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepo extends JpaRepository<AppUser, Long> { Optional<AppUser> findByUsername(String username); }
