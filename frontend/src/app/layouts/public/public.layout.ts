import { Component } from '@angular/core';
import { PublicNavbarComponent } from "../../components/public/public-navbar/public-navbar.component";
import { RouterModule } from "@angular/router";
import { PublicFooterComponent } from "../../components/public/public-footer/public-footer.component";

@Component({
  selector: 'app-public',
  imports: [PublicNavbarComponent, RouterModule, PublicFooterComponent],
  templateUrl: './public.layout.html',
  styleUrl: './public.layout.scss'
})
export class PublicLayout {

}
