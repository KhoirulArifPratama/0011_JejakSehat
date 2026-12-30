import test from 'node:test';
import assert from 'node:assert/strict';
import { validDate, validPhone, validEmail, validName } from '../src/validation.js';

const day = 24 * 60 * 60 * 1000;
const iso = ms => new Date(ms).toISOString().slice(0, 10);

test('validDate menerima tanggal kosong, masa lalu, dan hari ini', () => {
  assert.equal(validDate(''), true);
  assert.equal(validDate(null), true);
  assert.equal(validDate('2020-02-29'), true);
  assert.equal(validDate(iso(Date.now())), true);
});

test('validDate menolak format salah, tanggal mustahil, dan masa depan', () => {
  assert.equal(validDate('2024-1-1'), false);
  assert.equal(validDate('01-01-2024'), false);
  assert.equal(validDate('2024-02-30'), false);
  assert.equal(validDate('bukan tanggal'), false);
  assert.equal(validDate(20240101), false);
  assert.equal(validDate(iso(Date.now() + day)), false);
});

test('validPhone menerima angka dengan spasi, plus, dan strip', () => {
  assert.equal(validPhone(''), true);
  assert.equal(validPhone(undefined), true);
  assert.equal(validPhone('08123456789'), true);
  assert.equal(validPhone('+62 812-3456-789'), true);
});

test('validPhone menolak karakter selain angka dan pemisah', () => {
  assert.equal(validPhone('0812abc'), false);
  assert.equal(validPhone('(021) 555'), false);
});

test('validEmail menerima email wajar dan merapikan spasi', () => {
  assert.equal(validEmail('pasien@jejaksehat.local'), true);
  assert.equal(validEmail('  Admin@JejakSehat.ID  '), true);
});

test('validEmail menolak format tanpa domain atau bukan string', () => {
  assert.equal(validEmail('pasien'), false);
  assert.equal(validEmail('pasien@'), false);
  assert.equal(validEmail('pasien@localhost'), false);
  assert.equal(validEmail('a b@c.d'), false);
  assert.equal(validEmail(null), false);
});

test('validDate menangani tahun kabisat dengan benar', () => {
  assert.equal(validDate('2024-02-29'), true);
  assert.equal(validDate('2023-02-29'), false);
  assert.equal(validDate(''), true);
});

test('validDate menolak nilai bukan tanggal valid', () => {
  assert.equal(validDate('2024-13-01'), false);
  assert.equal(validDate('2024-00-10'), false);
  assert.equal(validDate(true), false);
});

test('validPhone menerima nilai kosong dan menolak simbol lain', () => {
  assert.equal(validPhone(null), true);
  assert.equal(validPhone('0812/3456'), false);
  assert.equal(validPhone('0812.3456'), false);
});

test('validEmail menolak spasi ganda dan domain tanpa titik', () => {
  assert.equal(validEmail('pasien@@jejaksehat.local'), false);
  assert.equal(validEmail('pasien@jejaksehat'), false);
  assert.equal(validEmail('   '), false);
});

test('validName hanya menerima huruf dan pemisah nama wajar', () => {
  assert.equal(validName('Raka Pratama'), true);
  assert.equal(validName("Siti Nur'aini"), true);
  assert.equal(validName('Raka 123'), false);
  assert.equal(validName('R@ka'), false);
  assert.equal(validName('Al'), false);
  assert.equal(validName(null), false);
});

test('validPhone untuk register wajib diisi dan 10-15 digit', () => {
  assert.equal(validPhone('081234567890', true), true);
  assert.equal(validPhone('+62 812-3456-7890', true), true);
  assert.equal(validPhone('0812abc3456', true), false);
  assert.equal(validPhone('0812', true), false);
  assert.equal(validPhone('', true), false);
  assert.equal(validPhone('0812.3456.789', true), false);
});
