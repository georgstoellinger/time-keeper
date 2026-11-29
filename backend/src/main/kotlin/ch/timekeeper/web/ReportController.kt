package ch.timekeeper.web

import ch.timekeeper.service.ReportService
import ch.timekeeper.web.dto.CategoryReport
import ch.timekeeper.web.dto.DailyCategoryReport
import ch.timekeeper.web.dto.TimeLogReport
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/reports")
class ReportController(
    private val reportService: ReportService,
) {

    @GetMapping("/by-category")
    fun byCategory(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate,
    ): CategoryReport = reportService.byCategory(from, to)

    @GetMapping("/daily-categories")
    fun dailyCategories(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate,
    ): DailyCategoryReport = reportService.dailyCategories(from, to)

    @GetMapping("/time-log")
    fun timeLog(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate,
    ): TimeLogReport = reportService.timeLog(from, to)
}
