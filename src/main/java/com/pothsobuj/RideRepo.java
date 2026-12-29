package com.pothsobuj;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RideRepo extends JpaRepository<Ride, Long> {
  List<Ride> findByTraveler(String traveler);
  List<Ride> findByDriver(String driver);
  List<Ride> findByStatus(String status);
}
