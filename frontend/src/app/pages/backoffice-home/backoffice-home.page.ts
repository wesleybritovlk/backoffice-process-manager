import { Component } from '@angular/core';
import { IconComponent } from "../../components/icon/icon.component";

@Component({
  selector: 'app-backoffice-home',
  imports: [IconComponent],
  templateUrl: './backoffice-home.page.html',
  styleUrl: './backoffice-home.page.scss'
})
export class BackofficeHomePage {
  totalEmployees = 0;
  completedProcesses = 0;
  openProcesses = 0;
}
