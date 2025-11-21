import { Component, input, output } from '@angular/core';
@Component({
  selector: 'app-confirm-delete-modal',
  imports: [],
  templateUrl: './confirm-delete-modal.component.html',
  styleUrl: './confirm-delete-modal.component.scss'
})
export class ConfirmDeleteModalComponent {
  target= input<string>('');
  isLoading = input<boolean>(false);

  confirm = output<void>();
  cancel = output<void>();
}
