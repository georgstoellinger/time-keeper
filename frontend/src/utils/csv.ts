const DELIMITER = ';'
const NEWLINE = '\r\n'

function escapeCell(value: unknown): string {
  if (value === null || value === undefined) return ''
  const text = String(value)
  if (
    text.includes('"') ||
    text.includes(DELIMITER) ||
    text.includes('\n') ||
    text.includes('\r')
  ) {
    return `"${text.replace(/"/g, '""')}"`
  }
  return text
}

export function toCsv(rows: unknown[][]): string {
  const body = rows
    .map((row) => row.map(escapeCell).join(DELIMITER))
    .join(NEWLINE)
  // UTF-8 BOM so Excel/Numbers recognise umlauts and the encoding.
  return `\uFEFF${body}${NEWLINE}`
}

export function downloadCsv(filename: string, rows: unknown[][]): void {
  const blob = new Blob([toCsv(rows)], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}
