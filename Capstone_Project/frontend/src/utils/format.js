const LOCAL_IMAGES = [
  '/images/ceramic-pour-over.jpg',
  '/images/wireless-headphones.jpg',
  '/images/cast-iron-skillet.jpg',
  '/images/bamboo-knife-block.jpg',
  '/images/editorial-craft.jpg',
  '/images/hero-living.jpg',
];

const EXISTING_SET = new Set(LOCAL_IMAGES);

export function formatCurrency(amount) {
  const num = Number(amount || 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(num);
}

export function resolveImage(url, fallbackIndex = 0) {
  if (!url) return LOCAL_IMAGES[fallbackIndex % 4];
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  if (EXISTING_SET.has(url)) return url;
  return LOCAL_IMAGES[Math.abs(fallbackIndex) % 5];
}

export function statusBadgeClass(status = '') {
  const s = status.toUpperCase();
  if (['DELIVERED', 'COMPLETED', 'IN_STOCK'].includes(s)) return 'pill pill-success';
  if (['FAILED', 'PAYMENT_FAILED', 'CANCELLED', 'OUT_OF_STOCK'].includes(s)) return 'pill pill-danger';
  if (['LOW_STOCK', 'PENDING', 'PENDING_COD'].includes(s)) return 'pill pill-warning';
  return 'pill pill-info';
}

export function formatDate(value) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}
