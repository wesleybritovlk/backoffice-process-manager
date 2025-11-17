import { AuthService } from './../../../services/api/auth.service';
import { Component, input, output } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { IconComponent } from "../../icon/icon.component";

@Component({
  selector: 'app-backoffice-sidebar',
  imports: [IconComponent, RouterLink, RouterLinkActive],
  templateUrl: './backoffice-sidebar.component.html',
  styleUrl: './backoffice-sidebar.component.scss'
})
export class BackofficeSidebarComponent {
  collapsed = input<boolean>(false);
  toggle = output<void>();

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router
  ) { }

  logout() {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
