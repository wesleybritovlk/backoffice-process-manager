import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/api/auth.service';
import { SpinnerComponent } from "../../components/spinner/spinner.component";

@Component({
  selector: 'app-auth-callback',
  imports: [SpinnerComponent],
  templateUrl: './auth-callback.page.html',
  styleUrl: './auth-callback.page.scss'
})
export class AuthCallbackPage implements OnInit {
  constructor(
    readonly route: ActivatedRoute, readonly auth: AuthService, readonly router: Router
  ) { }

  ngOnInit(): void {
    const provider = this.route.snapshot.paramMap.get('provider');
    const hash = globalThis.location.hash.substring(1);
    const params = new URLSearchParams(hash);
    const accessToken = params.get('access_token');

    if (accessToken && provider) {
      const body = {
        token: accessToken,
        provider: provider.toUpperCase() as 'GOOGLE' | 'MICROSOFT'
      };
      this.auth.socialAuthenticate(body).subscribe({
        next: () => {
          if (window.opener) {
            window.opener.postMessage({ type: 'SOCIAL_AUTH_SUCCESS' }, globalThis.location.origin);
            window.close();
          } else {
            this.router.navigate(['/backoffice/inicio']);
          }
        },
        error: err => console.error('Erro ao autenticar', err)
      });
    }
  }

}
