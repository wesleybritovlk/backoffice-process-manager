import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/api/auth.service';
import { Router } from '@angular/router';
import { ModalService } from '../../services/modal.service';

@Component({
  selector: 'app-auth-modal',
  imports: [],
  templateUrl: './auth-modal.component.html',
  styleUrl: './auth-modal.component.scss'
})
export class AuthModalComponent implements OnInit {
  constructor(
    readonly auth: AuthService, readonly router: Router, readonly modalService: ModalService
  ) { }

  ngOnInit(): void {
    window.addEventListener('message', (event) => {
      if (event.origin !== window.location.origin) return;

      if (event.data?.type === 'SOCIAL_AUTH_SUCCESS') {
        this.modalService.close('auth');
        this.router.navigate(['/backoffice']);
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
