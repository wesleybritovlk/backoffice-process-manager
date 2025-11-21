import { CommonModule } from '@angular/common';
import { Component, input, model } from '@angular/core';
import { MatIcon } from "@angular/material/icon";

@Component({
  selector: 'app-modal',
  imports: [CommonModule, MatIcon],
  templateUrl: './modal.component.html',
  styleUrl: './modal.component.scss'
})
export class ModalComponent {
  isModalOpen = model<boolean>(false);

  key = input.required<string>();
  title = input<string>('');
  showHeader = input(true);
  size = input<'xs' | 'sm' | 'base' | 'lg' | 'xl'>('base');

  close() {
    this.isModalOpen.set(false);
  }
}