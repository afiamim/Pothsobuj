package com.pothsobuj;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TripRepo extends JpaRepository<Trip, Long> { List<Trip> findByUsernameOrderBySavedAtDesc(String username); }
