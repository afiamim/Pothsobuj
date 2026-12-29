package com.pothsobuj;
import java.security.Principal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class WebController {
  private final UserRepo users; private final TripRepo trips; private final HazardRepo hazards;
  private final RouteService routes;
  @org.springframework.beans.factory.annotation.Autowired private RideRepo rides; private final PasswordEncoder encoder;
  public WebController(UserRepo u, TripRepo t, HazardRepo h, RouteService r, PasswordEncoder e) {
    users = u; trips = t; hazards = h; routes = r; encoder = e;
  }

  @ModelAttribute("isAdmin") boolean isAdmin(jakarta.servlet.http.HttpServletRequest req) { return req.isUserInRole("ADMIN"); }

  @GetMapping("/login") String login() { return "login"; }

  @PostMapping("/register") String register(@RequestParam String username, @RequestParam String password,
                                            @RequestParam(defaultValue = "USER") String role) {
    if (username.isBlank() || password.length() < 6 || users.findByUsername(username.trim()).isPresent())
      return "redirect:/login?invalid";
    users.save(new AppUser(username.trim(), encoder.encode(password), role.equals("DRIVER") ? "DRIVER" : "USER"));
    return "redirect:/login?registered";
  }

  @GetMapping("/") String home() { return "home"; }

  @GetMapping("/dashboard") String dashboard(Principal p, Model m) {
    AppUser me = users.findByUsername(p.getName()).orElseThrow();
    String role = me.role;
    m.addAttribute("latestHazard", hazards.findByResolvedFalseOrderByReportedAtDesc().stream().findFirst().orElse(null));
    if (role.equals("ADMIN")) return "redirect:/admin";
    if (role.equals("DRIVER")) {
      var own = rides.findByDriver(p.getName());
      m.addAttribute("verified", me.verified);
      m.addAttribute("request", me.verified ? rides.findByStatus("OPEN").stream().findFirst().orElse(null) : null);
      m.addAttribute("statusSlices", Charts.donut(own.stream().map(r -> r.status).toList()));
      m.addAttribute("week", Charts.days(own.stream().map(r -> r.createdAt).toList()));
      return "driver";
    }
    var mine = trips.findByUsernameOrderBySavedAtDesc(p.getName());
    m.addAttribute("trips", mine);
    m.addAttribute("co2", Math.round(mine.stream().mapToDouble(t -> t.co2Kg).sum() * 10) / 10.0);
    m.addAttribute("cost", Math.round(mine.stream().mapToDouble(t -> t.cost).sum()));
    m.addAttribute("favorites", mine.stream().filter(t -> t.favorite).toList());
    m.addAttribute("maxCo2", mine.stream().mapToDouble(t -> t.co2Kg).max().orElse(1));
    double limit = me.co2Limit == null ? 50 : me.co2Limit;
    var months = Charts.months(mine);
    m.addAttribute("limit", limit);
    m.addAttribute("used", months.get(3).value());
    m.addAttribute("percent", Math.min(100, Math.round(months.get(3).value() * 100 / limit)));
    m.addAttribute("months", months);
    m.addAttribute("routeSlices", Charts.donut(mine.stream().map(t -> t.routeName).toList()));
    m.addAttribute("ride", rides.findByTraveler(p.getName()).stream().reduce((a, b) -> b).orElse(null));
    return "dashboard";
  }

  @GetMapping("/plan") String plan(@RequestParam(required = false) String from, @RequestParam(required = false) String to,
                                   @RequestParam(required = false) Double distance, @RequestParam(defaultValue = "car") String vehicle, Model m) {
    m.addAttribute("hazards", hazards.findByResolvedFalseOrderByReportedAtDesc());
    m.addAttribute("from", from); m.addAttribute("to", to);
    m.addAttribute("distance", distance); m.addAttribute("vehicle", vehicle);
    if (from != null && to != null && distance != null && distance > 0)
      m.addAttribute("options", routes.compare(from, to, distance, vehicle));
    return "plan";
  }

  @PostMapping("/trips") String save(@RequestParam String from, @RequestParam String to, @RequestParam double distance,
                                     @RequestParam String vehicle, @RequestParam int index, Principal p) {
    var o = routes.compare(from, to, distance, vehicle).get(index);
    Trip t = new Trip();
    t.username = p.getName(); t.origin = from; t.destination = to; t.vehicle = vehicle;
    t.routeName = o.name; t.distanceKm = o.km; t.co2Kg = o.co2; t.cost = o.cost;
    trips.save(t);
    return "redirect:/dashboard";
  }

  @GetMapping("/hazards") String hazardList(Model m) {
    m.addAttribute("hazards", hazards.findByResolvedFalseOrderByReportedAtDesc());
    return "hazards";
  }

  @PostMapping("/hazards") String report(@RequestParam String area, @RequestParam String type,
                                         @RequestParam String description,
                                         @RequestParam(required = false) Double lat, @RequestParam(required = false) Double lng, Principal p) {
    Hazard h = new Hazard();
    h.lat = lat; h.lng = lng;
    h.area = area.trim(); h.type = type; h.description = description; h.reporter = p.getName();
    hazards.save(h);
    return "redirect:/hazards";
  }

  @GetMapping("/admin") String admin(Model m) {
    m.addAttribute("userList", users.findAll());
    m.addAttribute("byType", hazards.findAll().stream().collect(java.util.stream.Collectors.groupingBy(h -> h.type, java.util.stream.Collectors.counting())));
    m.addAttribute("uptime", java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime() / 60000);
    m.addAttribute("memory", (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576);
    m.addAttribute("users", users.count());
    m.addAttribute("trips", trips.count());
    m.addAttribute("hazards", hazards.findByResolvedFalseOrderByReportedAtDesc());
    m.addAttribute("typeSlices", Charts.donut(hazards.findAll().stream().map(h -> h.type).toList()));
    m.addAttribute("perDay", Charts.days(trips.findAll().stream().map(t -> t.savedAt).toList()));
    return "admin";
  }

  @PostMapping("/admin/resolve/{id}") String resolve(@PathVariable Long id) {
    hazards.findById(id).ifPresent(h -> { h.resolved = true; hazards.save(h); });
    return "redirect:/admin";
  }

  @PostMapping("/trips/{id}/favorite") String favorite(@PathVariable Long id, Principal p) {
    trips.findById(id).filter(t -> t.username.equals(p.getName()))
            .ifPresent(t -> { t.favorite = !t.favorite; trips.save(t); });
    return "redirect:/dashboard";
  }

  @PostMapping("/admin/users/{id}/delete") String deleteUser(@PathVariable Long id) {
    users.findById(id).filter(u -> !u.role.equals("ADMIN")).ifPresent(u -> {
      trips.deleteAll(trips.findByUsernameOrderBySavedAtDesc(u.username));
      rides.deleteAll(rides.findByTraveler(u.username));
      rides.findByDriver(u.username).forEach(r -> {
        if (r.status.equals("ACCEPTED")) r.status = "OPEN";
        r.driver = null; rides.save(r);
      });
      users.delete(u);
    });
    return "redirect:/admin";
  }

  @PostMapping("/admin/users/{id}/verify") String verify(@PathVariable Long id) {
    users.findById(id).filter(u -> u.role.equals("DRIVER")).ifPresent(u -> { u.verified = true; users.save(u); });
    return "redirect:/admin";
  }
}