package com.pothsobuj;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
  private final RouteService routes; private final HazardRepo hazards;
  public ApiController(RouteService r, HazardRepo h) { routes = r; hazards = h; }

  @GetMapping("/routes") List<RouteService.Option> routes(@RequestParam String from, @RequestParam String to,
                                                          @RequestParam double distance, @RequestParam(defaultValue = "car") String vehicle) {
    return routes.compare(from, to, distance, vehicle);
  }

  @GetMapping("/hazards") List<Hazard> hazards() { return hazards.findByResolvedFalseOrderByReportedAtDesc(); }
}