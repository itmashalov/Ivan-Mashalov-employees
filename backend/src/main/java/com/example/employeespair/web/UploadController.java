package com.example.employeespair.web;

import com.example.employeespair.model.PairProjectDays;
import com.example.employeespair.model.TopPairResponse;
import com.example.employeespair.service.CsvParserService;
import com.example.employeespair.service.PairCalculatorService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api")
public class UploadController {
  private final CsvParserService csvParser;
  private final PairCalculatorService calc;

  public UploadController(CsvParserService csvParser, PairCalculatorService calc) {
    this.csvParser = csvParser;
    this.calc = calc;
  }

  @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public TopPairResponse upload(@RequestPart("file") MultipartFile file) throws Exception {
    var assignments = csvParser.parse(file);
    var totals = calc.totalDaysByPair(assignments);
    var details = calc.allPairsPerProject(assignments);
    var best = totals.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .orElseThrow(() -> new IllegalArgumentException("No overlapping pairs found"));
    long emp1 = best.getKey().a();
    long emp2 = best.getKey().b();
    long totalDays = best.getValue();
    List<PairProjectDays> topDetails = details.stream()
        .filter(p -> (p.emp1()==emp1 && p.emp2()==emp2))
        .sorted(Comparator.comparingLong(PairProjectDays::projectId))
        .toList();
    return new TopPairResponse(emp1, emp2, totalDays, topDetails);
  }
}
