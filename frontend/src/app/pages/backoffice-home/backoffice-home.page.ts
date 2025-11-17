import { Component } from '@angular/core';
import { BackofficeProcessTableComponent } from "../../components/backoffice/backoffice-process-table/backoffice-process-table.component";

@Component({
  selector: 'app-backoffice-home',
  imports: [BackofficeProcessTableComponent],
  templateUrl: './backoffice-home.page.html',
  styleUrl: './backoffice-home.page.scss'
})
export class BackofficeHomePage {

}
