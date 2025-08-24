package com.example.employeespair.model;

import java.util.List;

public record TopPairResponse(long emp1, long emp2, long totalDays, List<PairProjectDays> details) {}
