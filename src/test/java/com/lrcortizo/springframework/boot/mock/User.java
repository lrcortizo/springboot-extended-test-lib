package com.lrcortizo.springframework.boot.mock;

import java.time.LocalDate;
import java.util.List;

record User(String name, LocalDate birthDate, List<String> roles) {
}
