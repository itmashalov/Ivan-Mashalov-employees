package com.example.employeespair.model;

import java.time.LocalDate;

public record Assignment(long empId, long projectId, LocalDate from, LocalDate to) {}
