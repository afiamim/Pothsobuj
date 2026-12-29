package com.pothsobuj;
import jakarta.persistence.*;

@Entity
public class AppUser {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
  @Column(unique = true, nullable = false) public String username;
  public String password;
  public String role;
  @Column(columnDefinition = "boolean default false") public boolean verified;
  public AppUser() {}
  public AppUser(String u, String p, String r) { username = u; password = p; role = r; }
}
