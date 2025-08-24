package com.example.employeespair.service;

import com.example.employeespair.model.Assignment;
import com.opencsv.CSVReader;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvParserService {
  private static final String[] PATTERNS = new String[] {
      "yyyy-MM-dd", "dd-MM-yyyy", "MM-dd-yyyy",
      "yyyy/MM/dd", "dd/MM/yyyy", "MM/dd/yyyy",
      "dd.MM.yyyy", "yyyy.MM.dd",
      "dd MMM yyyy", "MMM dd, yyyy"
  };

  public List<Assignment> parse(MultipartFile file) throws Exception {
    List<Assignment> result = new ArrayList<>();
    try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
      String[] row;
      while ((row = reader.readNext()) != null) {
        if (row.length < 4) continue;
        String emp = row[0].trim();
        if (!emp.matches("\\d+")) continue;
        long empId = Long.parseLong(emp);
        long projectId = Long.parseLong(row[1].trim());
        LocalDate from = parseDate(row[2].trim());
        LocalDate to = parseDateOrToday(row[3].trim());
        if (from != null && to != null && !to.isBefore(from)) {
          result.add(new Assignment(empId, projectId, from, to));
        }
      }
    }
    return result;
  }

  private LocalDate parseDateOrToday(String s) {
    if (StringUtils.isBlank(s) || s.equalsIgnoreCase("NULL")) {
      return LocalDate.now();
    }
    return parseDate(s);
  }

  private LocalDate parseDate(String s) {
    for (String p : PATTERNS) {
      try {
        return LocalDate.parse(s, DateTimeFormatter.ofPattern(p));
      } catch (DateTimeParseException ignored) {}
    }
    try { return LocalDate.parse(s); } catch (Exception e) { return null; }
  }
}
