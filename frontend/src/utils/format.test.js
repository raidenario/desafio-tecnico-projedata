import { formatCurrency, formatNumber } from './format';

describe('formatCurrency', () => {
    it('returns R$ 0,00 for null', () => {
        expect(formatCurrency(null)).toBe('R$ 0,00');
    });

    it('returns R$ 0,00 for undefined', () => {
        expect(formatCurrency(undefined)).toBe('R$ 0,00');
    });

    it('formats positive value correctly', () => {
        const result = formatCurrency(1500.5);
        expect(result).toContain('1.500');
        expect(result).toContain('50');
    });

    it('formats zero correctly', () => {
        const result = formatCurrency(0);
        expect(result).toContain('0,00');
    });

    it('formats negative value', () => {
        const result = formatCurrency(-100);
        expect(result).toContain('100');
    });

    it('formats large numbers with thousands separator', () => {
        const result = formatCurrency(1234567.89);
        expect(result).toContain('1.234.567');
    });
});

describe('formatNumber', () => {
    it('returns "0" for null', () => {
        expect(formatNumber(null)).toBe('0');
    });

    it('returns "0" for undefined', () => {
        expect(formatNumber(undefined)).toBe('0');
    });

    it('formats with 2 decimals by default', () => {
        const result = formatNumber(123.456);
        expect(result).toContain('123');
    });

    it('formats with 4 decimals when specified', () => {
        const result = formatNumber(1.23456, 4);
        expect(result).toContain('2346');
    });

    it('formats zero', () => {
        const result = formatNumber(0, 2);
        expect(result).toContain('0');
    });

    it('formats large numbers with thousands separator', () => {
        const result = formatNumber(50000, 2);
        expect(result).toContain('50.000');
    });
});
