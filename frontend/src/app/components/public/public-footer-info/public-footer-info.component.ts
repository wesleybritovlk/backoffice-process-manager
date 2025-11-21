import { Component, inject, OnInit, signal } from '@angular/core';
import { InfoService } from '../../../services/api/info.service';

@Component({
  selector: 'app-public-footer-info',
  imports: [],
  templateUrl: './public-footer-info.component.html',
  styleUrl: './public-footer-info.component.scss'
})
export class PublicFooterInfoComponent implements OnInit {
  readonly infoService = inject(InfoService);

  apiStatus = signal('DOWN');
  dbStatus = signal('DOWN');

  constructor() { }

  ngOnInit(): void {
    this.infoService.getInfo().subscribe({
      next: (response) => {
        this.apiStatus.set('UP');
        if (response.data.database === 'UP') {
          this.dbStatus.set('UP');
        }
      },
      error: () => {
        this.apiStatus.set('DOWN');
        this.dbStatus.set('DOWN');
      }
    });
  }
}
