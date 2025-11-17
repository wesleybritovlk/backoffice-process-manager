import { Pipe, PipeTransform } from '@angular/core';
import { Urgency } from '../services/api/process.service';

@Pipe({ name: 'urgencyLabel' })
export class UrgencyLabelPipe implements PipeTransform {
    transform(value: Urgency): string {
        switch (value) {
            case 'LOW': return 'Baixa';
            case 'MEDIUM': return 'Média';
            case 'HIGH': return 'Alta';
            case 'CRITICAL': return 'Crítica';
            default: return value;
        }
    }
}
