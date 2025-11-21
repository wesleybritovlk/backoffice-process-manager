import { UrgencyLabelPipe } from './urgency-label.pipe';

describe('UrgencyLabelPipe', () => {
    let pipe: UrgencyLabelPipe;

    beforeEach(() => {
        pipe = new UrgencyLabelPipe();
    });

    it('should transform LOW to Baixa', () => {
        expect(pipe.transform('LOW')).toBe('Baixa');
    });

    it('should transform MEDIUM to Média', () => {
        expect(pipe.transform('MEDIUM')).toBe('Média');
    });

    it('should transform HIGH to Alta', () => {
        expect(pipe.transform('HIGH')).toBe('Alta');
    });

    it('should transform CRITICAL to Crítica', () => {
        expect(pipe.transform('CRITICAL')).toBe('Crítica');
    });

    it('should return value when urgency not mapped', () => {
        expect(pipe.transform('UNKNOWN' as any)).toBe('UNKNOWN');
    });
});
