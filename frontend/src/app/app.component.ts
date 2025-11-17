import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ModalComponent } from "./components/modal/modal.component";
import { ModalService } from './services/modal.service';
import { AuthModalComponent } from './components/auth-modal/auth-modal.component';
import { ToastComponent } from "./components/toast/toast.component";

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, AuthModalComponent, ModalComponent, ToastComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  title = 'backoffice-process-manager';
  constructor(public modal: ModalService) { }
}
