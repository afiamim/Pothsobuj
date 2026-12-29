package com.pothsobuj;
import java.util.*;
import org.springframework.stereotype.Service;

/** Estimates with sample factors. Replace with a maps/traffic API later. */
@Service
public class RouteService {
  public static class Option {
    public final String name, crowd;
    public final double km, co2, cost, fuel;
    public final int minutes, hazards;
    public boolean best;
    final double score;
    Option(String name, String crowd, double km, int minutes, double fuel, double co2, double cost, int hazards, double score) {
      this.name = name; this.crowd = crowd; this.km = km; this.minutes = minutes; this.fuel = fuel;
      this.co2 = co2; this.cost = cost; this.hazards = hazards; this.score = score;
    }
  }
  private final HazardRepo hazardRepo;
  public RouteService(HazardRepo r) { hazardRepo = r; }

  public List<Option> compare(String from, String to, double distance, String vehicle) {
    double kmPerL = switch (vehicle) { case "bike" -> 45; case "bus" -> 30; default -> 12; }; // per traveller
    double kgPerL = vehicle.equals("bus") ? 2.68 : 2.31;
    long local = hazardRepo.findByResolvedFalseOrderByReportedAtDesc().stream()
        .filter(h -> h.area.equalsIgnoreCase(from.trim()) || h.area.equalsIgnoreCase(to.trim())).count();
    String[] names = {"Highway", "City road", "Green bypass"};
    String[] crowd = {"Medium", "High", "Low"};
    double[] length = {1.0, 0.92, 1.1}, speed = {45, 22, 38}, burn = {1.0, 1.25, 0.9};
    List<Option> out = new ArrayList<>();
    for (int i = 0; i < 3; i++) {
      double km = distance * length[i];
      double fuel = km / kmPerL * burn[i];
      int mins = (int) Math.round(km / speed[i] * 60);
      int hz = (int) local; // area reports apply to every option
      double score = fuel * kgPerL * 4 + mins * 0.2 + i2crowd(crowd[i]) * 5 + hz * 3;
      out.add(new Option(names[i], crowd[i], round(km), mins, round(fuel), round(fuel * kgPerL), round(fuel * 130), hz, score));
    }
    out.stream().min(Comparator.comparingDouble(o -> o.score)).get().best = true;
    return out;
  }
  private int i2crowd(String c) { return c.equals("High") ? 2 : c.equals("Medium") ? 1 : 0; }
  private double round(double v) { return Math.round(v * 10) / 10.0; }
}
