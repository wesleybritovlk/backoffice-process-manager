import { Component } from '@angular/core';
import { BackofficeUsersComponent } from "../../components/backoffice/backoffice-users/backoffice-users.component";

@Component({
  selector: 'app-backoffice-employees',
  imports: [BackofficeUsersComponent],
  templateUrl: './backoffice-employees.page.html',
  styleUrl: './backoffice-employees.page.scss'
})
export class BackofficeEmployeesPage {

}
