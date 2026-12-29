package com.pothsobuj;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RideController {
  private final RideRepo rides; private final UserRepo users;
  public RideController(RideRepo r, UserRepo u) { rides = r; users = u; }

  @GetMapping("/rides") String list(Principal p, Model m) {
    AppUser me = users.findByUsername(p.getName()).orElseThrow();
    boolean driver = me.role.equals("DRIVER");
    m.addAttribute("driver", driver);
    m.addAttribute("verified", me.verified);
    m.addAttribute("mine", driver ? rides.findByDriver(me.username) : rides.findByTraveler(me.username));
    m.addAttribute("open", driver && me.verified ? rides.findByStatus("OPEN") : List.of());
    m.addAttribute("isAdmin", me.role.equals("ADMIN"));
    return "rides";
  }

  @PostMapping("/rides") String request(@RequestParam String from, @RequestParam String to, Principal p) {
    if (users.findByUsername(p.getName()).orElseThrow().role.equals("USER")) {
      Ride r = new Ride();
      r.traveler = p.getName(); r.origin = from; r.destination = to;
      rides.save(r);
    }
    return "redirect:/rides";
  }

  @PostMapping("/rides/{id}/{action}") String act(@PathVariable Long id, @PathVariable String action, Principal p) {
    AppUser me = users.findByUsername(p.getName()).orElseThrow();
    rides.findById(id).ifPresent(r -> {
      if (action.equals("accept") && me.role.equals("DRIVER") && me.verified && r.status.equals("OPEN")) {
        r.driver = me.username; r.status = "ACCEPTED";
      } else if (action.equals("complete") && me.username.equals(r.driver) && r.status.equals("ACCEPTED")) {
        r.status = "COMPLETED";
      } else if (action.equals("cancel") && me.username.equals(r.traveler) && !r.status.equals("COMPLETED")) {
        r.status = "CANCELLED";
      } else return;
      rides.save(r);
    });
    return "redirect:/rides";
  }

  @GetMapping("/jam") String jam(Principal p, Model m) {
    m.addAttribute("isAdmin", users.findByUsername(p.getName()).orElseThrow().role.equals("ADMIN"));
    return "jam";
  }
}
