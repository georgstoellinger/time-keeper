import { addDays, parseIso, toIso } from './date'

export type PresetKey =
  | 'thisWeek'
  | 'lastWeek'
  | 'thisMonth'
  | 'lastMonth'
  | 'thisYear'
  | 'lastYear'
  | 'custom'

export interface Range {
  from: string
  to: string
}

export const PRESETS: { key: PresetKey; label: string }[] = [
  { key: 'thisWeek', label: 'This week' },
  { key: 'lastWeek', label: 'Last week' },
  { key: 'thisMonth', label: 'This month' },
  { key: 'lastMonth', label: 'Last month' },
  { key: 'thisYear', label: 'This year' },
  { key: 'lastYear', label: 'Last year' },
]

export function startOfWeek(iso: string): string {
  const date = parseIso(iso)
  const offset = (date.getDay() + 6) % 7
  date.setDate(date.getDate() - offset)
  return toIso(date)
}

export function endOfWeek(iso: string): string {
  return addDays(startOfWeek(iso), 6)
}

export function startOfMonth(iso: string): string {
  const date = parseIso(iso)
  return toIso(new Date(date.getFullYear(), date.getMonth(), 1))
}

export function endOfMonth(iso: string): string {
  const date = parseIso(iso)
  return toIso(new Date(date.getFullYear(), date.getMonth() + 1, 0))
}

export function startOfYear(iso: string): string {
  return `${parseIso(iso).getFullYear()}-01-01`
}

export function endOfYear(iso: string): string {
  return `${parseIso(iso).getFullYear()}-12-31`
}

export function presetRange(key: PresetKey, today: string): Range | null {
  switch (key) {
    case 'thisWeek':
      return { from: startOfWeek(today), to: endOfWeek(today) }
    case 'lastWeek': {
      const from = addDays(startOfWeek(today), -7)
      return { from, to: addDays(from, 6) }
    }
    case 'thisMonth':
      return { from: startOfMonth(today), to: endOfMonth(today) }
    case 'lastMonth': {
      const lastMonthEnd = addDays(startOfMonth(today), -1)
      return { from: startOfMonth(lastMonthEnd), to: lastMonthEnd }
    }
    case 'thisYear':
      return { from: startOfYear(today), to: endOfYear(today) }
    case 'lastYear': {
      const year = parseIso(today).getFullYear() - 1
      return { from: `${year}-01-01`, to: `${year}-12-31` }
    }
    default:
      return null
  }
}
