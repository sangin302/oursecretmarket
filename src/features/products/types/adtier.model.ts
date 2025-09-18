export const AD_TIER_PRESETS = [
    { id: 1, adTier: 'PREMIUM', name: '프리미엄', price: 200000, weight: 10.0 },
    { id: 2, adTier: 'BASIC', name: '베이직', price: 140000, weight: 5.0 },
    { id: 3, adTier: 'LITE', name: '라이트', price: 100000, weight: 2.0 },
] as const;

export const formatMoney = (n: number) => n.toLocaleString('ko-KR');