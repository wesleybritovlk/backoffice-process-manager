import { Component, OnInit } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { IconComponent } from "../../components/icon/icon.component";
import { DashboardService } from '../../services/api/dashboard.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-backoffice-home',
  imports: [IconComponent, MatCardModule],
  templateUrl: './backoffice-home.page.html',
  styleUrl: './backoffice-home.page.scss'
})
export class BackofficeHomePage implements OnInit {

  totalEmployees = 0;
  completedProcesses = 0;
  openProcesses = 0;
  totalProcesses = 0;
  newProcesses = 0;
  newEmployees = 0;

  constructor(
    private readonly dashboardService: DashboardService,
    private readonly toast: ToastService

  ) { }

  ngOnInit() {
    this.dashboardService.getData().subscribe({
      next: ({ data }) => {
        this.totalEmployees = data.total_employees;
        this.completedProcesses = data.completed_processes;
        this.openProcesses = data.open_processes;
        this.totalProcesses = data.total_processes;
        this.newProcesses = data.new_processes;
        this.newEmployees = data.new_employees;
      },
      error: () => this.toast.error('Erro ao carregar dashboard')
    });
  }
}
