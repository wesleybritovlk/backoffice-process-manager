import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/api/auth.service';

@Component({
  selector: 'app-auth-modal',
  imports: [],
  templateUrl: './auth-modal.component.html',
  styleUrl: './auth-modal.component.scss'
})
export class AuthModalComponent implements OnInit {
  constructor(readonly auth: AuthService) { }

  ngOnInit(): void {
    window.addEventListener('message', (event) => {
      if (event.origin !== window.location.origin) return;

      if (event.data?.type === 'SOCIAL_AUTH_SUCCESS') {
        window.location.reload();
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
