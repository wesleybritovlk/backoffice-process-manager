import { Component } from '@angular/core';
import { ToastService } from '../../services/toast.service';
import { MatIcon } from "@angular/material/icon";

@Component({
  selector: 'app-toast',
  imports: [MatIcon],
  templateUrl: './toast.component.html',
  styleUrl: './toast.component.scss'
})
export class ToastComponent {
  constructor(public toastService: ToastService) {}
}
