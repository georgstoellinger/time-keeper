<script setup lang="ts">
import type { DailyCategoryReport } from '../types'
import { formatSwissDate } from '../utils/date'

defineProps<{ report: DailyCategoryReport }>()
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
          <th class="num">Hours</th>
          <th>Comments</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="category in day.categories" :key="category.categoryId">
          <td>
            <span
              class="cat-badge"
              :style="{ backgroundColor: category.color ?? '#64748b' }"
            >
              {{ category.name }}
            </span>
          </td>
          <td class="num">{{ category.totalHours.toFixed(2) }}</td>
          <td class="export-comments">{{ category.comments }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
