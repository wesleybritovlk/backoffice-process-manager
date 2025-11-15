import { Component } from '@angular/core';
import { PublicFooterInfoComponent } from "../public-footer-info/public-footer-info.component";

@Component({
  selector: 'app-public-footer',
  imports: [PublicFooterInfoComponent],
  templateUrl: './public-footer.component.html',
  styleUrl: './public-footer.component.scss'
})
export class PublicFooterComponent {
  year: number = new Date().getFullYear();
}
