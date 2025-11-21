import { Component, input, OnInit } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { IconService } from '../../services/icon.service';

@Component({
  selector: 'app-icon',
  imports: [MatIconModule],
  templateUrl: './icon.component.html',
  styleUrl: './icon.component.scss'
})
export class IconComponent implements OnInit {
  icon = input<string>('');
  size = input<string>('24');
  alt = input<string>('');

  constructor(private readonly iconService: IconService) { }

  ngOnInit() {
    if (this.icon()) {
      this.iconService.registerIcon(this.icon());
    }
  }
}
