package ch.timekeeper.service

import ch.timekeeper.domain.TimeEntry
import ch.timekeeper.repository.WorkDayRepository
import ch.timekeeper.web.dto.CategoryReport
import ch.timekeeper.web.dto.CategoryReportRow
import ch.timekeeper.web.dto.DailyCategoryReport
import ch.timekeeper.web.dto.DailyCategoryReportDay
import ch.timekeeper.web.dto.DailyCategoryReportRow
import ch.timekeeper.web.dto.TimeLogDay
import ch.timekeeper.web.dto.TimeLogEntry
import ch.timekeeper.web.dto.TimeLogReport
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

    @Transactional(readOnly = true)
    fun dailyCategories(from: LocalDate, to: LocalDate): DailyCategoryReport {
        require(!from.isAfter(to)) { "from ($from) must be on or before to ($to)" }

        val days = workDayRepository.findAllByDateBetweenOrderByDateAsc(from, to)
            .mapNotNull { day ->
                if (day.entries.isEmpty()) return@mapNotNull null

                val byCategory = linkedMapOf<Long, MutableList<TimeEntry>>()
                for (entry in day.entries) {
                    byCategory.getOrPut(entry.category.id!!) { mutableListOf() }.add(entry)
                }

                val categories = byCategory.map { (categoryId, entries) ->
                    val category = entries.first().category
                    val minutes = entries.sumOf {
                        Duration.between(it.startTime, it.endTime).toMinutes()
                    }
                    DailyCategoryReportRow(
                        categoryId = categoryId,
                        name = category.name,
                        color = category.color,
                        totalMinutes = minutes,
                        totalHours = Durations.toHours(minutes),
                        comments = mergeComments(entries),
                    )
                }.sortedByDescending { it.totalMinutes }

                val dayMinutes = categories.sumOf { it.totalMinutes }
                DailyCategoryReportDay(
                    date = day.date,
                    totalMinutes = dayMinutes,
                    totalHours = Durations.toHours(dayMinutes),
                    dayNotes = day.notes,
                    categories = categories,
                )
            }

        val totalMinutes = days.sumOf { it.totalMinutes }
        return DailyCategoryReport(
            from = from,
            to = to,
            totalMinutes = totalMinutes,
            totalHours = Durations.toHours(totalMinutes),
            days = days,
        )
    }

    @Transactional(readOnly = true)
    fun timeLog(from: LocalDate, to: LocalDate): TimeLogReport {
        require(!from.isAfter(to)) { "from ($from) must be on or before to ($to)" }

        val days = workDayRepository.findAllByDateBetweenOrderByDateAsc(from, to)
            .mapNotNull { day ->
                if (day.entries.isEmpty()) return@mapNotNull null

                val entries = day.entries
                    .sortedWith(compareBy({ it.category.name.lowercase() }, { it.startTime }))
                    .map { entry ->
                        val minutes = Duration.between(entry.startTime, entry.endTime).toMinutes()
                        TimeLogEntry(
                            categoryId = entry.category.id!!,
                            name = entry.category.name,
                            color = entry.category.color,
                            startTime = entry.startTime,
                            endTime = entry.endTime,
                            durationMinutes = minutes,
                            durationHours = Durations.toHours(minutes),
                            notes = entry.notes?.takeIf { it.isNotBlank() },
                        )
                    }

                val dayMinutes = entries.sumOf { it.durationMinutes }
                TimeLogDay(
                    date = day.date,
                    totalMinutes = dayMinutes,
                    totalHours = Durations.toHours(dayMinutes),
                    dayNotes = day.notes,
                    entries = entries,
                )
            }

        val totalMinutes = days.sumOf { it.totalMinutes }
        return TimeLogReport(
            from = from,
            to = to,
            totalMinutes = totalMinutes,
            totalHours = Durations.toHours(totalMinutes),
            days = days,
        )
    }

    private fun mergeComments(entries: List<TimeEntry>): String? {
        val comments = entries
            .mapNotNull { it.notes?.trim()?.takeIf { note -> note.isNotEmpty() } }
            .distinct()
        return if (comments.isEmpty()) null else comments.joinToString("; ")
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
