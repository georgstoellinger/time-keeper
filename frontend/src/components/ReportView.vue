<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api/client'
import { extractError } from '../errors'
import type {
  CategoryReport,
  DailyCategoryReport,
  TimeLogReport,
} from '../types'
import { downloadCsv } from '../utils/csv'
import { formatWeekRange, toIso } from '../utils/date'
import { PRESETS, presetRange } from '../utils/reportRanges'
import type { PresetKey } from '../utils/reportRanges'
import {
  dailyCategoryRows,
  summaryRows,
  timeLogRows,
} from '../utils/reportCsv'
import ReportSummary from './ReportSummary.vue'
import DailyCategoriesReport from './DailyCategoriesReport.vue'
import TimeLogReportView from './TimeLogReport.vue'

type ReportType = 'summary' | 'daily-categories' | 'time-log'

const REPORT_TYPES: { key: ReportType; label: string }[] = [
  { key: 'summary', label: 'Summary' },
  { key: 'daily-categories', label: 'Categories per day' },
  { key: 'time-log', label: 'Exact times' },
]

const today = toIso(new Date())
const initial = presetRange('thisMonth', today) ?? { from: today, to: today }

const from = ref(initial.from)
const to = ref(initial.to)
const presetKey = ref<PresetKey>('thisMonth')
const reportType = ref<ReportType>('summary')

const summary = ref<CategoryReport | null>(null)
const dailyCategories = ref<DailyCategoryReport | null>(null)
const timeLog = ref<TimeLogReport | null>(null)

const loading = ref(false)
const error = ref<string | null>(null)

async function load() {
  if (!from.value || !to.value) return
  if (from.value > to.value) {
    error.value = 'From date must be on or before the to date.'
    return
  }

  loading.value = true
  error.value = null
  try {
    if (reportType.value === 'summary') {
      summary.value = await api.getCategoryReport(from.value, to.value)
    } else if (reportType.value === 'daily-categories') {
      dailyCategories.value = await api.getDailyCategories(from.value, to.value)
    } else {
      timeLog.value = await api.getTimeLog(from.value, to.value)
    }
  } catch (e) {
    error.value = extractError(e)
  } finally {
    loading.value = false
  }
}

function applyPreset(key: PresetKey) {
  const range = presetRange(key, today)
  if (!range) return
  presetKey.value = key
  from.value = range.from
  to.value = range.to
  void load()
}

function onCustomChange() {
  presetKey.value = 'custom'
  void load()
}

function switchType(type: ReportType) {
  if (reportType.value === type) return
  reportType.value = type
  void load()
}

const activeReport = computed(() => {
  if (reportType.value === 'summary') return summary.value
  if (reportType.value === 'daily-categories') return dailyCategories.value
  return timeLog.value
})

const rangeLabel = computed(() =>
  activeReport.value
    ? formatWeekRange(activeReport.value.from, activeReport.value.to)
    : '',
)

const totalHours = computed(() => activeReport.value?.totalHours ?? 0)

const hasData = computed(() => {
  if (reportType.value === 'summary') return (summary.value?.rows.length ?? 0) > 0
  if (reportType.value === 'daily-categories') {
    return (dailyCategories.value?.days.length ?? 0) > 0
  }
  return (timeLog.value?.days.length ?? 0) > 0
})

function download() {
  if (reportType.value === 'summary' && summary.value) {
    downloadCsv(
      `timekeeper-summary_${summary.value.from}_${summary.value.to}.csv`,
      summaryRows(summary.value),
    )
  } else if (reportType.value === 'daily-categories' && dailyCategories.value) {
    downloadCsv(
      `timekeeper-categories-per-day_${dailyCategories.value.from}_${dailyCategories.value.to}.csv`,
      dailyCategoryRows(dailyCategories.value),
    )
  } else if (reportType.value === 'time-log' && timeLog.value) {
    downloadCsv(
      `timekeeper-times_${timeLog.value.from}_${timeLog.value.to}.csv`,
      timeLogRows(timeLog.value),
    )
  }
}

onMounted(load)
</script>

<template>
  <section class="report-view">
    <div class="report-types">
      <button
        v-for="type in REPORT_TYPES"
        :key="type.key"
        :class="{ active: reportType === type.key }"
        @click="switchType(type.key)"
      >
        {{ type.label }}
      </button>
    </div>

    <div class="report-toolbar">
      <div class="preset-buttons">
        <button
          v-for="preset in PRESETS"
          :key="preset.key"
          :class="{ active: presetKey === preset.key }"
          @click="applyPreset(preset.key)"
        >
          {{ preset.label }}
        </button>
        <button
          :class="{ active: presetKey === 'custom' }"
          @click="presetKey = 'custom'"
        >
          Custom
        </button>
      </div>

      <div class="report-dates">
        <label>
          From
          <input v-model="from" type="date" @change="onCustomChange" />
        </label>
        <label>
          To
          <input v-model="to" type="date" @change="onCustomChange" />
        </label>
      </div>
    </div>

    <p v-if="error" class="error">{{ error }}</p>
    <div v-if="loading && !activeReport" class="muted">Loading…</div>

    <template v-if="activeReport">
      <div class="report-summary">
        <span class="muted">{{ rangeLabel }}</span>
        <span class="report-total">
          {{ totalHours.toFixed(2) }} h <span class="muted">total</span>
        </span>
        <button class="primary" :disabled="!hasData" @click="download">
          Download CSV
        </button>
      </div>

      <ReportSummary
        v-if="reportType === 'summary' && summary"
        :report="summary"
      />
      <DailyCategoriesReport
        v-if="reportType === 'daily-categories' && dailyCategories"
        :report="dailyCategories"
      />
      <TimeLogReportView
        v-if="reportType === 'time-log' && timeLog"
        :report="timeLog"
      />
    </template>
  </section>
</template>
