import { Pipe, PipeTransform } from '@angular/core';
import { Status } from '../services/api/process.service';

@Pipe({ name: 'statusLabel' })
export class StatusLabelPipe implements PipeTransform {
    transform(value: Status): string {
        switch (value) {
            case 'OPEN': return 'Aberto';
            case 'IN_PROGRESS': return 'Em andamento';
            case 'COMPLETED': return 'Concluído';
            case 'CANCELLED': return 'Cancelado';
            case 'EXPIRED': return 'Expirado';
            default: return value;
        }
    }
}
