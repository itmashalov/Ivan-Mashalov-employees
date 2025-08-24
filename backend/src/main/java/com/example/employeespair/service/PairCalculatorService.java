package com.example.employeespair.service;

import com.example.employeespair.model.Assignment;
import com.example.employeespair.model.PairProjectDays;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PairCalculatorService {
  public static record Interval(LocalDate start, LocalDate end) {}
  public static record PairKey(long a, long b) {
    public PairKey(long a, long b) {
      this.a = Math.min(a, b);
      this.b = Math.max(a, b);
    }
  }

  public Map<PairKey, Long> totalDaysByPair(List<Assignment> assignments) {
    Map<PairKey, Long> totals = new HashMap<>();
    Map<Long, List<Assignment>> byProject = assignments.stream()
        .collect(Collectors.groupingBy(Assignment::projectId));
    for (Map.Entry<Long, List<Assignment>> e : byProject.entrySet()) {
      long projectId = e.getKey();
      Map<Long, List<Interval>> mergedByEmp = mergeByEmployee(e.getValue());
      List<PairProjectDays> perProject = pairwiseOverlapForProject(projectId, mergedByEmp);
      for (PairProjectDays d : perProject) {
        PairKey key = new PairKey(d.emp1(), d.emp2());
        totals.merge(key, d.days(), Long::sum);
      }
    }
    return totals;
  }

  public List<PairProjectDays> allPairsPerProject(List<Assignment> assignments) {
    List<PairProjectDays> out = new ArrayList<>();
    Map<Long, List<Assignment>> byProject = assignments.stream()
        .collect(Collectors.groupingBy(Assignment::projectId));
    for (Map.Entry<Long, List<Assignment>> e : byProject.entrySet()) {
      out.addAll(pairwiseOverlapForProject(e.getKey(), mergeByEmployee(e.getValue())));
    }
    return out.stream().filter(p -> p.days() > 0).toList();
  }

  private Map<Long, List<Interval>> mergeByEmployee(List<Assignment> list) {
    Map<Long, List<Interval>> map = new HashMap<>();
    list.stream().collect(Collectors.groupingBy(Assignment::empId))
            .forEach((emp, items) -> {
              List<Interval> sorted = items.stream()
                      .map(a -> new Interval(a.from(), a.to()))
                      .sorted(Comparator.comparing(Interval::start))
                      .toList();
              List<Interval> merged = new ArrayList<>();
              for (Interval it : sorted) {
                if (merged.isEmpty() ||
                        it.start().isAfter(merged.get(merged.size() - 1).end().plusDays(1))) {
                  merged.add(it);
                } else {
                  Interval last = merged.get(merged.size() - 1);
                  LocalDate s = last.start();
                  LocalDate e = it.end().isAfter(last.end()) ? it.end() : last.end();
                  merged.set(merged.size() - 1, new Interval(s, e));
                }
              }
              map.put(emp, merged);
            });
    return map;
  }

  private List<PairProjectDays> pairwiseOverlapForProject(long projectId, Map<Long, List<Interval>> mergedByEmp) {
    List<Long> emps = new ArrayList<>(mergedByEmp.keySet());
    Collections.sort(emps);
    List<PairProjectDays> out = new ArrayList<>();
    for (int i=0;i<emps.size();i++){
      for (int j=i+1;j<emps.size();j++){
        long e1 = emps.get(i), e2 = emps.get(j);
        long days = overlapDays(mergedByEmp.get(e1), mergedByEmp.get(e2));
        if (days > 0) out.add(new PairProjectDays(e1, e2, projectId, days));
      }
    }
    return out;
  }

  private long overlapDays(List<Interval> a, List<Interval> b) {
    long total = 0;
    int i=0,j=0;
    while (i<a.size() && j<b.size()) {
      Interval x = a.get(i), y = b.get(j);
      LocalDate start = x.start().isAfter(y.start()) ? x.start() : y.start();
      LocalDate end = x.end().isBefore(y.end()) ? x.end() : y.end();
      if (!end.isBefore(start)) {
        total += ChronoUnit.DAYS.between(start, end) + 1;
      }
      if (x.end().isBefore(y.end())) i++; else j++;
    }
    return total;
  }
}
