package ch.timekeeper.service

import ch.timekeeper.repository.WorkDayRepository
import ch.timekeeper.web.dto.CategoryReport
import ch.timekeeper.web.dto.CategoryReportRow
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Duration
import java.time.LocalDate

@Service
class ReportService(
    private val workDayRepository: WorkDayRepository,
) {

    @Transactional(readOnly = true)
    fun byCategory(from: LocalDate, to: LocalDate): CategoryReport {
        require(!from.isAfter(to)) { "from ($from) must be on or before to ($to)" }

        val totals = linkedMapOf<Long, CategoryTotal>()
        val days = workDayRepository.findAllByDateBetweenOrderByDateAsc(from, to)
        for (day in days) {
            for (entry in day.entries) {
                val category = entry.category
                val categoryId = category.id!!
                val minutes = Duration.between(entry.startTime, entry.endTime).toMinutes()
                val total = totals.getOrPut(categoryId) {
                    CategoryTotal(category.name, category.color)
                }
                total.minutes += minutes
            }
        }

        val totalMinutes = totals.values.sumOf { it.minutes }
        val rows = totals.entries
            .map { (id, total) ->
                CategoryReportRow(
                    categoryId = id,
                    name = total.name,
                    color = total.color,
                    totalMinutes = total.minutes,
                    totalHours = Durations.toHours(total.minutes),
                    percentage = percentage(total.minutes, totalMinutes),
                )
            }
            .sortedByDescending { it.totalMinutes }

        return CategoryReport(
            from = from,
            to = to,
            totalMinutes = totalMinutes,
            totalHours = Durations.toHours(totalMinutes),
            rows = rows,
        )
    }

    private fun percentage(part: Long, total: Long): BigDecimal {
        if (total <= 0) return BigDecimal.ZERO.setScale(1)
        return BigDecimal(part)
            .multiply(BigDecimal(100))
            .divide(BigDecimal(total), 1, RoundingMode.HALF_UP)
    }
}

private class CategoryTotal(
    val name: String,
    val color: String?,
) {
    var minutes: Long = 0
}
