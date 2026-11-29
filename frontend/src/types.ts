export interface Category {
  id: number
  name: string
  color: string | null
}

export interface CategoryPayload {
  name: string
  color?: string | null
}

export interface TimeEntry {
  id: number
  startTime: string
  endTime: string
  durationMinutes: number
  durationHours: number
  categoryId: number
  categoryName: string
  categoryColor: string | null
  notes: string | null
}

export interface Day {
  id: number | null
  date: string
  notes: string | null
  totalMinutes: number
  totalHours: number
  entries: TimeEntry[]
}

export interface Week {
  weekStart: string
  weekEnd: string
  totalMinutes: number
  totalHours: number
  days: Day[]
}

export interface EntryPayload {
  startTime: string
  endTime: string
  categoryId: number
  notes?: string | null
}

export interface CategoryReportRow {
  categoryId: number
  name: string
  color: string | null
  totalMinutes: number
  totalHours: number
  percentage: number
}

export interface CategoryReport {
  from: string
  to: string
  totalMinutes: number
  totalHours: number
  rows: CategoryReportRow[]
}

export interface DailyCategoryReportRow {
  categoryId: number
  name: string
  color: string | null
  totalMinutes: number
  totalHours: number
  comments: string | null
}

export interface DailyCategoryReportDay {
  date: string
  totalMinutes: number
  totalHours: number
  dayNotes: string | null
  categories: DailyCategoryReportRow[]
}

export interface DailyCategoryReport {
  from: string
  to: string
  totalMinutes: number
  totalHours: number
  days: DailyCategoryReportDay[]
}

export interface TimeLogEntry {
  categoryId: number
  name: string
  color: string | null
  startTime: string
  endTime: string
  durationMinutes: number
  durationHours: number
  notes: string | null
}

export interface TimeLogDay {
  date: string
  totalMinutes: number
  totalHours: number
  dayNotes: string | null
  entries: TimeLogEntry[]
}

export interface TimeLogReport {
  from: string
  to: string
  totalMinutes: number
  totalHours: number
  days: TimeLogDay[]
}
