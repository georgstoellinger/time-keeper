import type {
  CategoryReport,
  DailyCategoryReport,
  TimeLogReport,
} from '../types'
import { formatSwissDate, trimTime } from './date'

export function summaryRows(report: CategoryReport): unknown[][] {
  const rows: unknown[][] = [['Category', 'Hours', 'Percentage']]
  for (const row of report.rows) {
    rows.push([row.name, row.totalHours.toFixed(2), `${row.percentage.toFixed(1)}%`])
  }
  rows.push(['Total', report.totalHours.toFixed(2), ''])
  return rows
}

export function dailyCategoryRows(report: DailyCategoryReport): unknown[][] {
  const rows: unknown[][] = [
    ['Date', 'Category', 'Hours', 'Comments', 'Day total [h]', 'Day notes'],
  ]
  for (const day of report.days) {
    for (const category of day.categories) {
      rows.push([
        formatSwissDate(day.date),
        category.name,
        category.totalHours.toFixed(2),
        category.comments ?? '',
        day.totalHours.toFixed(2),
        day.dayNotes ?? '',
      ])
    }
  }
  rows.push(['Total', '', report.totalHours.toFixed(2), '', '', ''])
  return rows
}

export function timeLogRows(report: TimeLogReport): unknown[][] {
  const rows: unknown[][] = [
    ['Date', 'Category', 'From', 'To', 'Duration [h]', 'Comments', 'Day notes'],
  ]
  for (const day of report.days) {
    for (const entry of day.entries) {
      rows.push([
        formatSwissDate(day.date),
        entry.name,
        trimTime(entry.startTime),
        trimTime(entry.endTime),
        entry.durationHours.toFixed(2),
        entry.notes ?? '',
        day.dayNotes ?? '',
      ])
    }
  }
  rows.push(['Total', '', '', '', report.totalHours.toFixed(2), '', ''])
  return rows
}
