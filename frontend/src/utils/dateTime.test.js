import assert from 'node:assert/strict';
import test from 'node:test';
import {
  IST_TIME_ZONE,
  formatDateIST,
  formatDateTimeIST,
  formatMonthIST,
  getIstDateKey,
  getIstMonthKey,
  parseUtcDate,
} from './dateTime.js';

test('parseUtcDate treats UTC Z, naive ISO, and explicit offsets consistently', () => {
  const utc = parseUtcDate('2026-12-26T09:03:36Z');
  const naive = parseUtcDate('2026-12-26T09:03:36');
  const offset = parseUtcDate('2026-12-26T14:33:36+05:30');
  const fractional = parseUtcDate('2026-12-26T09:03:36.411344Z');
  const spaceNaive = parseUtcDate('2026-12-26 09:03:36');

  assert.equal(IST_TIME_ZONE, 'Asia/Kolkata');
  assert.ok(utc instanceof Date);
  assert.equal(naive.toISOString(), utc.toISOString());
  assert.equal(offset.toISOString(), utc.toISOString());
  assert.equal(spaceNaive.toISOString(), utc.toISOString());
  assert.equal(fractional.getTime(), utc.getTime() + 411);
});

test('parseUtcDate and formatters handle null, undefined, empty, and invalid values safely', () => {
  for (const bad of [null, undefined, '', '   ', 'not-a-date', new Date('invalid'), {}, Number.NaN]) {
    assert.equal(parseUtcDate(bad), null);
    assert.equal(formatDateTimeIST(bad), '—');
    assert.equal(formatDateIST(bad), '—');
    assert.equal(formatMonthIST(bad), '');
    assert.equal(getIstDateKey(bad), '');
    assert.equal(getIstMonthKey(bad), '');
  }
  assert.equal(formatDateTimeIST(null, 'N/A'), 'N/A');
});

test('formatDateTimeIST formats UTC instants into exact Asia/Kolkata time with no double shift', () => {
  const formatted = formatDateTimeIST('2026-12-26T09:03:36Z');
  const expected = new Intl.DateTimeFormat('en-IN', {
    timeZone: 'Asia/Kolkata',
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date('2026-12-26T09:03:36Z'));

  assert.equal(formatted, expected);
  assert.equal(formatDateTimeIST('2026-12-26T09:03:36'), expected);
  assert.match(formatted, /26/);
  assert.match(formatted, /2026/);
  assert.match(formatted, /2:33/);
});

test('IST date and month keys handle UTC midnight boundary accurately', () => {
  // 2026-12-31T20:00:00Z is 2027-01-01 01:30 IST
  assert.equal(getIstDateKey('2026-12-31T20:00:00Z'), '2027-01-01');
  assert.equal(getIstMonthKey('2026-12-31T20:00:00Z'), '2027-01');
  assert.equal(formatDateIST('2026-12-31T20:00:00Z'), new Intl.DateTimeFormat('en-IN', {
    timeZone: 'Asia/Kolkata',
    dateStyle: 'medium',
  }).format(new Date('2026-12-31T20:00:00Z')));
  assert.equal(formatMonthIST('2026-12-31T20:00:00Z'), 'Jan');

  // 2026-12-31T18:29:59Z is 2026-12-31 23:59:59 IST
  assert.equal(getIstDateKey('2026-12-31T18:29:59Z'), '2026-12-31');
  assert.equal(getIstMonthKey('2026-12-31T18:29:59Z'), '2026-12');
});

