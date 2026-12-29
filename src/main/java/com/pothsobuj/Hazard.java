package com.pothsobuj;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Hazard {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  public String area, type, description, reporter;
  public boolean resolved;
  public Double lat, lng;
  public LocalDateTime reportedAt = LocalDateTime.now();
}
