export const IST_TIME_ZONE = 'Asia/Kolkata';

const NAIVE_ISO_DATE_TIME = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(?::\d{2}(?:\.\d+)?)?$/;
const NAIVE_SPACE_DATE_TIME = /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}(?::\d{2}(?:\.\d+)?)?$/;
const DATE_ONLY = /^\d{4}-\d{2}-\d{2}$/;

const dateTimeFormatter = new Intl.DateTimeFormat('en-IN', {
  timeZone: IST_TIME_ZONE,
  dateStyle: 'medium',
  timeStyle: 'short',
});

const dateFormatter = new Intl.DateTimeFormat('en-IN', {
  timeZone: IST_TIME_ZONE,
  dateStyle: 'medium',
});

const monthFormatter = new Intl.DateTimeFormat('en-IN', {
  timeZone: IST_TIME_ZONE,
  month: 'short',
});

const istPartsFormatter = new Intl.DateTimeFormat('en-CA', {
  timeZone: IST_TIME_ZONE,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
});

export function parseUtcDate(value) {
  if (value === null || value === undefined || value === '') {
    return null;
  }
  if (value instanceof Date) {
    return Number.isNaN(value.getTime()) ? null : value;
  }
  if (typeof value === 'number') {
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? null : date;
  }
  if (typeof value !== 'string') {
    return null;
  }
  const trimmed = value.trim();
  if (!trimmed) {
    return null;
  }
  let normalized = trimmed;
  if (NAIVE_ISO_DATE_TIME.test(trimmed)) {
    normalized = `${trimmed}Z`;
  } else if (NAIVE_SPACE_DATE_TIME.test(trimmed)) {
    normalized = `${trimmed.replace(' ', 'T')}Z`;
  } else if (DATE_ONLY.test(trimmed)) {
    normalized = `${trimmed}T00:00:00Z`;
  }
  const date = new Date(normalized);
  return Number.isNaN(date.getTime()) ? null : date;
}

export function formatDateTimeIST(value, fallback = '—') {
  const date = parseUtcDate(value);
  return date ? dateTimeFormatter.format(date) : fallback;
}

export function formatDateIST(value, fallback = '—') {
  const date = parseUtcDate(value);
  return date ? dateFormatter.format(date) : fallback;
}

export function formatMonthIST(value, fallback = '') {
  const date = parseUtcDate(value);
  return date ? monthFormatter.format(date) : fallback;
}

function getIstDateParts(value) {
  const date = parseUtcDate(value);
  if (!date) return null;
  const parts = istPartsFormatter.formatToParts(date);
  const year = parts.find((part) => part.type === 'year')?.value;
  const month = parts.find((part) => part.type === 'month')?.value;
  const day = parts.find((part) => part.type === 'day')?.value;
  if (!year || !month || !day) return null;
  return { year, month, day };
}

export function getIstDateKey(value) {
  const parts = getIstDateParts(value);
  return parts ? `${parts.year}-${parts.month}-${parts.day}` : '';
}

export function getIstMonthKey(value) {
  const parts = getIstDateParts(value);
  return parts ? `${parts.year}-${parts.month}` : '';
}

