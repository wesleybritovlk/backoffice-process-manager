import { Component } from '@angular/core';
import { BackofficeAccountComponent } from "../../components/backoffice/backoffice-account/backoffice-account.component";

@Component({
  selector: 'app-backoffice-settings',
  imports: [BackofficeAccountComponent],
  templateUrl: './backoffice-settings.page.html',
  styleUrl: './backoffice-settings.page.scss'
})
export class BackofficeSettingsPage {

}
