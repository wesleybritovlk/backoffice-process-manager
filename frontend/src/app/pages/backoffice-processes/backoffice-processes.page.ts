import { Component } from '@angular/core';
import { BackofficeProcessTableComponent } from "../../components/backoffice/backoffice-process-table/backoffice-process-table.component";

@Component({
  selector: 'app-backoffice-processes',
  imports: [BackofficeProcessTableComponent],
  templateUrl: './backoffice-processes.page.html',
  styleUrl: './backoffice-processes.page.scss'
})
export class BackofficeProcessesPage {

}
