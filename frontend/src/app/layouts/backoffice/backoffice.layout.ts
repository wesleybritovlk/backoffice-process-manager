import { Component } from '@angular/core';
import { RouterModule } from "@angular/router";
import { BackofficeSidebarComponent } from "../../components/backoffice/backoffice-sidebar/backoffice-sidebar.component";

@Component({
  selector: 'app-backoffice',
  imports: [RouterModule, BackofficeSidebarComponent],
  templateUrl: './backoffice.layout.html',
  styleUrl: './backoffice.layout.scss'
})
export class BackofficeLayout {
  isCollapsed = false;

  toggleSidebar() {
    this.isCollapsed = !this.isCollapsed;
  }
}
