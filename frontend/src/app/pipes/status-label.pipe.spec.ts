import { StatusLabelPipe } from './status-label.pipe';

describe('StatusLabelPipe', () => {
    let pipe: StatusLabelPipe;

    beforeEach(() => {
        pipe = new StatusLabelPipe();
    });

    it('should transform OPEN to Aberto', () => {
        expect(pipe.transform('OPEN')).toBe('Aberto');
    });

    it('should transform IN_PROGRESS to Em andamento', () => {
        expect(pipe.transform('IN_PROGRESS')).toBe('Em andamento');
    });

    it('should transform COMPLETED to Concluído', () => {
        expect(pipe.transform('COMPLETED')).toBe('Concluído');
    });

    it('should transform CANCELLED to Cancelado', () => {
        expect(pipe.transform('CANCELLED')).toBe('Cancelado');
    });

    it('should return value when status not mapped', () => {
        expect(pipe.transform('UNKNOWN' as any)).toBe('UNKNOWN');
    });
});
