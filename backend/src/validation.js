// Aturan validasi murni agar dapat diuji tanpa koneksi database.
export const validDate = value => {
  if (!value) return true;
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value)) return false;
  const date = new Date(`${value}T00:00:00Z`);
  return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value && date <= new Date();
};

export const validName = value => {
  if (typeof value !== 'string') return false;
  const name = value.trim();
  return name.length >= 3 && name.length <= 100 && /^[\p{L}][\p{L} .'-]*$/u.test(name);
};

export const validPhone = (value, required = false) => {
  if (value == null || value === '') return !required;
  if (typeof value !== 'string') return false;
  const phone = value.trim();
  if (!/^\+?[0-9][0-9 -]*$/.test(phone)) return false;
  const digits = phone.replace(/\D/g, '').length;
  return digits >= 10 && digits <= 15;
};

export const validEmail = value => typeof value === 'string' && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value.trim());
