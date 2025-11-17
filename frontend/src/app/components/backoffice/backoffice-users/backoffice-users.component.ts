import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService, UserResponse, UserParameters } from '../../../services/api/user.service';
import { IconComponent } from "../../icon/icon.component";
import { SpinnerComponent } from "../../spinner/spinner.component";

@Component({
  selector: 'app-backoffice-users',
  standalone: true,
  imports: [CommonModule, IconComponent, SpinnerComponent],
  templateUrl: './backoffice-users.component.html',
  styleUrl: './backoffice-users.component.scss'
})
export class BackofficeUsersComponent implements OnInit {
  users = signal<UserResponse[]>([]);
  currentPage = signal<number>(0);
  totalPages = signal<number>(0);
  pageSize = signal<number>(5);
  isLoading = signal<boolean>(false);

  constructor(private readonly userService: UserService) {}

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
