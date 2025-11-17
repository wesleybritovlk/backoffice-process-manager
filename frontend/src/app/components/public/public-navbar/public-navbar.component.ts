import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from "@angular/router";
import { ModalService } from '../../../services/modal.service';

@Component({
  selector: 'app-public-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './public-navbar.component.html',
  styleUrl: './public-navbar.component.scss'
})
export class PublicNavbarComponent {
  constructor(private readonly modalService: ModalService) {
  }

  openAuthModal() {
    this.modalService.open('auth');
  }
}
