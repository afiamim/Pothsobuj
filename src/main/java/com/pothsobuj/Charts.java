package com.pothsobuj;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

public class Charts {
    public record Slice(String label, double pct, double offset, String color) {}
    public record Bar(String label, long value, long height) {}
    private static final String[] COLORS = {"#43358f", "#3cc4b4", "#f2994a", "#c93c66"};

    static List<Slice> donut(List<String> items) {
        var counts = new TreeMap<String, Integer>();
        items.forEach(i -> counts.merge(String.valueOf(i), 1, Integer::sum));
        var out = new ArrayList<Slice>();
        double used = 0;
        for (var e : counts.entrySet()) {
            double pct = e.getValue() * 100.0 / items.size();
            out.add(new Slice(e.getKey(), pct, -used, COLORS[out.size() % COLORS.length]));
            used += pct;
        }
        return out;
    }

    static List<Bar> bars(List<String> labels, List<Double> values) {
        double max = Math.max(1, values.stream().mapToDouble(v -> v).max().orElse(1));
        var out = new ArrayList<Bar>();
        for (int i = 0; i < labels.size(); i++)
            out.add(new Bar(labels.get(i), Math.round(values.get(i)), Math.round(values.get(i) * 140 / max)));
        return out;
    }

    static List<Bar> months(List<Trip> trips) {
        var labels = new ArrayList<String>(); var values = new ArrayList<Double>();
        for (int i = 3; i >= 0; i--) {
            var m = YearMonth.now().minusMonths(i);
            labels.add(m.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            values.add(trips.stream().filter(t -> YearMonth.from(t.savedAt).equals(m)).mapToDouble(t -> t.co2Kg).sum());
        }
        return bars(labels, values);
    }

    static List<Bar> days(List<java.time.LocalDateTime> times) {
        var labels = new ArrayList<String>(); var values = new ArrayList<Double>();
        for (int i = 4; i >= 0; i--) {
            var d = LocalDate.now().minusDays(i);
            labels.add(d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            values.add((double) times.stream().filter(t -> t != null && t.toLocalDate().equals(d)).count());
        }
        return bars(labels, values);
    }
}