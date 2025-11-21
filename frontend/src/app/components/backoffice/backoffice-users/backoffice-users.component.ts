import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { MatPaginatorModule } from '@angular/material/paginator';
import { UserParameters, UserResponse, UserService } from '../../../services/api/user.service';
import { ToastService } from '../../../services/toast.service';
import { IconComponent } from "../../icon/icon.component";
import { SpinnerComponent } from "../../spinner/spinner.component";

@Component({
  selector: 'app-backoffice-users',
  standalone: true,
  imports: [
    CommonModule,
    IconComponent,
    SpinnerComponent,
    MatPaginatorModule,
    MatListModule,
    MatCardModule
  ],
  templateUrl: './backoffice-users.component.html',
  styleUrl: './backoffice-users.component.scss'
})
export class BackofficeUsersComponent implements OnInit {
  users = signal<UserResponse[]>([]);
  currentPage = signal<number>(0);
  totalPages = signal<number>(0);
  pageSize = signal<number>(5);
  isLoading = signal<boolean>(false);

  constructor(
    private readonly userService: UserService,
    private readonly toast: ToastService
  ) { }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    const params: UserParameters = {
      page: this.currentPage(),
      size: this.pageSize(),
      direction: 'ASC'
    };
    this.isLoading.set(true);
    this.userService.getUsers(params).subscribe({
      next: (res) => {
        this.users.set(res.data);
        this.totalPages.set(res.total_pages);
        this.isLoading.set(false);
      },
      error: () => {
        this.isLoading.set(false);
        this.toast.error('Ocorreu um erro ao carregar os usuários');
      }
    });
  }

  goToPreviousPage(): void {
    if (this.currentPage() > 0) {
      this.currentPage.set(this.currentPage() - 1);
      this.loadUsers();
    }
  }

  goToNextPage(): void {
    if (this.currentPage() < this.totalPages() - 1) {
      this.currentPage.set(this.currentPage() + 1);
      this.loadUsers();
    }
  }
}
