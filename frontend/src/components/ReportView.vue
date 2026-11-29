<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api/client'
import { extractError } from '../errors'
import type { CategoryReport } from '../types'
import { formatWeekRange, toIso } from '../utils/date'
import { PRESETS, presetRange } from '../utils/reportRanges'
import type { PresetKey } from '../utils/reportRanges'

const today = toIso(new Date())
const initial = presetRange('thisMonth', today) ?? { from: today, to: today }

const from = ref(initial.from)
const to = ref(initial.to)
const presetKey = ref<PresetKey>('thisMonth')
const report = ref<CategoryReport | null>(null)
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
    report.value = await api.getCategoryReport(from.value, to.value)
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

const rangeLabel = computed(() =>
  report.value ? formatWeekRange(report.value.from, report.value.to) : '',
)

onMounted(load)
</script>

<template>
  <section class="report-view">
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
    <div v-if="loading && !report" class="muted">Loading…</div>

    <template v-if="report">
      <div class="report-summary">
        <span class="muted">{{ rangeLabel }}</span>
        <span class="report-total">
          {{ report.totalHours.toFixed(2) }} h
          <span class="muted">total</span>
        </span>
      </div>

      <div v-if="report.rows.length === 0" class="muted">
        No time tracked in this range.
      </div>

      <div v-else class="report-rows">
        <div
          v-for="row in report.rows"
          :key="row.categoryId"
          class="report-row"
        >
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
  </section>
</template>
