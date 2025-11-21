import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/api/auth.service';
import { Router } from '@angular/router';
import { ModalService } from '../../services/modal.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-auth-modal',
  imports: [],
  templateUrl: './auth-modal.component.html',
  styleUrl: './auth-modal.component.scss'
})
export class AuthModalComponent implements OnInit {
  constructor(
    private readonly auth: AuthService,
    private readonly router: Router,
    private readonly modal: ModalService,
    private readonly toast: ToastService
  ) {
  }

  ngOnInit(): void {
    window.addEventListener('message', (event) => {
      if (event.origin !== globalThis.location.origin) return;

      if (event.data?.type === 'SOCIAL_AUTH_SUCCESS') {
        this.modal.close('auth');
        this.router.navigate(['/backoffice/inicio']);
        this.toast.success('Login realizado com sucesso!');
      }
    });
  }

  signInGoogle() {
    this.auth.socialUrl('GOOGLE')
      .subscribe(url => {
        window.open(url, 'oauthWindow', 'width=600,height=600');
      });
  }

  signInMicrosoft() {
    this.auth.socialUrl('MICROSOFT')
      .subscribe(url => {
        window.open(url, 'oauthWindow', 'width=600,height=600');
      });
  }
}
