<script setup lang="ts">
import type { TimeLogReport } from '../types'
import { formatSwissDate, trimTime } from '../utils/date'

defineProps<{ report: TimeLogReport }>()
</script>

<template>
  <div v-if="report.days.length === 0" class="muted">
    No time tracked in this range.
  </div>
  <div v-for="day in report.days" :key="day.date" class="export-day">
    <div class="export-day-head">
      <span class="day-label">{{ formatSwissDate(day.date) }}</span>
      <span class="day-total">{{ day.totalHours.toFixed(2) }} h</span>
    </div>
    <div v-if="day.dayNotes" class="export-day-notes">{{ day.dayNotes }}</div>
    <table class="export-table">
      <thead>
        <tr>
          <th>Category</th>
          <th>From</th>
          <th>To</th>
          <th class="num">Hours</th>
          <th>Comments</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(entry, index) in day.entries" :key="index">
          <td>
            <span
              class="cat-badge"
              :style="{ backgroundColor: entry.color ?? '#64748b' }"
            >
              {{ entry.name }}
            </span>
          </td>
          <td class="time-cell">{{ trimTime(entry.startTime) }}</td>
          <td class="time-cell">{{ trimTime(entry.endTime) }}</td>
          <td class="num">{{ entry.durationHours.toFixed(2) }}</td>
          <td class="export-comments">{{ entry.notes }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
