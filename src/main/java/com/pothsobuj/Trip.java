package com.pothsobuj;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Trip {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String username, origin, destination, routeName, vehicle;
  public double distanceKm, co2Kg, cost;
  @Column(columnDefinition = "boolean default false") public boolean favorite;
  public LocalDateTime savedAt = LocalDateTime.now();
}
