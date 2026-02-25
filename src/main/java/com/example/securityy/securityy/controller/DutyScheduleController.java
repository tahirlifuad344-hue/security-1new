package com.example.securityy.securityy.controller;

import com.example.securityy.securityy.dto.DailyDutyResponse;
import com.example.securityy.securityy.service.DutyScheduleService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/duties")
public class DutyScheduleController {
    private final DutyScheduleService dutyScheduleService;

    public DutyScheduleController(DutyScheduleService dutyScheduleService) {
        this.dutyScheduleService = dutyScheduleService;
    }

    @GetMapping("/{date}")
    public DailyDutyResponse getDailyDuty(@PathVariable("date")
                                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                          LocalDate date) {
        return dutyScheduleService.getOrCreateDailySchedule(date);
    }
}
