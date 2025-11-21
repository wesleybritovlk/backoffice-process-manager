import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService, UserResponse } from '../../../services/api/user.service';
import { ModalComponent } from "../../modal/modal.component";
import { ModalService } from '../../../services/modal.service';
import { ToastService } from '../../../services/toast.service';

@Component({
  selector: 'app-backoffice-account',
  standalone: true,
  imports: [CommonModule, FormsModule, ModalComponent],
  templateUrl: './backoffice-account.component.html',
  styleUrl: './backoffice-account.component.scss'
})
export class BackofficeAccountComponent implements OnInit {
  user = signal<UserResponse | null>(null);
  fullName = signal<string>('');
  imageBase64 = signal<string | null>(null);
  isLoading = signal<boolean>(false);

  constructor(
    private readonly userService: UserService,
    private readonly toast: ToastService,
    public readonly modal: ModalService
  ) { }

  ngOnInit(): void {
    this.userService.getOne().subscribe({
      next: ({ data }) => {
        this.user.set(data);
        this.fullName.set(data.full_name);

        if (data.image_url) {
          this.imageBase64.set(data.image_url);
        }
      }
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    const file = input.files[0];
    if (file.type !== 'image/jpeg') {
      this.toast.error('Apenas imagens JPG são permitidas');
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      this.imageBase64.set(reader.result as string);
    };
    reader.readAsDataURL(file);
  }

  save(): void {
    if (!this.fullName().trim()) {
      this.toast.error('Nome não pode estar vazio');
      return;
    }

    this.isLoading.set(true);
    this.userService.updateUser({
      full_name: this.fullName(),
      image_url: this.imageBase64() || undefined
    }).subscribe({
      next: ({ data }) => {
        this.user.set(data);
        this.isLoading.set(false);
        this.toast.success('Conta atualizada com sucesso!');
      },
      error: (err) => {
        this.isLoading.set(false);
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }

  confirmDelete(): void {
    this.isLoading.set(true);
    this.userService.deleteUser().subscribe({
      next: () => {
        this.isLoading.set(false);
        this.modal.visible('confirm-del-account').set(false);
        this.toast.success('Conta excluída com sucesso!');
        globalThis.location.href = '/';
      },
      error: (err) => {
        this.isLoading.set(false);
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }
}
