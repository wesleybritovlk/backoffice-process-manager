import { DatePipe } from '@angular/common';
import { Component, input, output, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProcessResponse, ProcessService, UpdateProcess } from '../../../services/api/process.service';
import { ModalService } from '../../../services/modal.service';
import { ToastService } from '../../../services/toast.service';

@Component({
  selector: 'app-backoffice-process-modal',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './backoffice-process-modal.component.html',
  styleUrls: ['./backoffice-process-modal.component.scss']
})
export class BackofficeProcessModalComponent {
  processId = input<string | null>();
  type = input<'create' | 'update'>();

  process = signal<ProcessResponse | undefined>(undefined);

  createForm: FormGroup;
  updateForm: FormGroup;

  reloadEmit = output();
  deleteEmit = output<string>();

  constructor(
    private readonly fb: FormBuilder,
    private readonly processService: ProcessService,
    private readonly modal: ModalService,
    private readonly toast: ToastService
  ) {
    this.createForm = this.fb.group({
      title: ['', Validators.required],
      description: [''],
      urgency: [null],
    });

    this.updateForm = this.fb.group({
      status: ['OPEN', Validators.required],
      urgency: [null],
    });
  }

  public loadProcess(): void {
    const id = this.processId();
    if (!id) return;
    this.processService.getProcessById(id).subscribe({
      next: ({ data }) => {
        this.process.set(data);
        this.updateForm.patchValue({
          status: data.status,
          urgency: data.urgency ?? null,
        });
      }
    });
  }

  onClose(): void {
    this.modal.close('process');
  }

  onSubmitCreate(): void {
    if (this.createForm.invalid) return;
    this.processService.createProcess(this.createForm.value).subscribe({
      next: () => {
        this.createForm.reset();
        this.modal.close('process');
        this.reloadEmit.emit();
        this.toast.success('Processo criado com sucesso!');
      },
      error: (err) => {
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }

  onSubmitUpdate(): void {
    if (this.updateForm.invalid || !this.processId()) return;
    const body: UpdateProcess = {
      id: this.processId()!,
      status: this.updateForm.value.status,
      urgency: this.updateForm.value.urgency ?? undefined,
    };
    this.processService.updateProcess(body).subscribe({
      next: () => {
        this.updateForm.reset();
        this.modal.close('process');
        this.reloadEmit.emit();
        this.toast.success('Processo atualizado com sucesso!');
      },
      error: (err) => {
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }

  onDelete(): void {
    const id = this.processId();
    if (!id) return;
    this.deleteEmit.emit(id);
    this.modal.close('process');
  }
}
