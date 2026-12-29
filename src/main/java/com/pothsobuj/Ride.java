package com.pothsobuj;
import jakarta.persistence.*;

@Entity
public class Ride {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @Version public Long version; // stops two drivers accepting the same ride
  public String traveler, driver, origin, destination, status = "OPEN";
  public java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
}