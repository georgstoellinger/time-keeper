<script setup lang="ts">
import type { CategoryReport } from '../types'

defineProps<{ report: CategoryReport }>()
</script>

<template>
  <div v-if="report.rows.length === 0" class="muted">
    No time tracked in this range.
  </div>
  <div v-else class="report-rows">
    <div v-for="row in report.rows" :key="row.categoryId" class="report-row">
      <span
        class="cat-badge"
        :style="{ backgroundColor: row.color ?? '#64748b' }"
      >
        {{ row.name }}
      </span>
      <div class="report-bar-track">
        <div
          class="report-bar-fill"
          :style="{
            width: `${row.percentage}%`,
            backgroundColor: row.color ?? '#64748b',
          }"
        ></div>
      </div>
      <span class="report-hours">{{ row.totalHours.toFixed(2) }} h</span>
      <span class="report-pct muted">{{ row.percentage.toFixed(1) }}%</span>
    </div>
  </div>
</template>
