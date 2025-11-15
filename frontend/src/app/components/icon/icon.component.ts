import { Component, ElementRef, input, OnInit } from '@angular/core';

@Component({
  selector: 'app-icon',
  template: '',
  styles: [`
    :host {
      display: inline-block;
      line-height: 0;
    }

    svg {
      display: block;
      width: 100%;
      height: 100%;
    }
  `]
})
export class IconComponent implements OnInit {
  icon = input<string>('');
  size = input<string>('24');
  alt = input<string>('');

  constructor(private el: ElementRef) { }

  async ngOnInit() {
    const res = await fetch(`assets/icons/${this.icon()}.svg`);
    const svg = await res.text();
    this.el.nativeElement.innerHTML = svg;
    const svgEl = this.el.nativeElement.querySelector('svg');
    if (svgEl) {
      svgEl.setAttribute('width', this.size());
      svgEl.setAttribute('height', this.size());
      svgEl.setAttribute('fill', 'none');
      svgEl.setAttribute('stroke', 'currentColor');
      if (this.alt()) {
        svgEl.setAttribute('role', 'img');
        svgEl.setAttribute('aria-label', this.alt());
      }
    }
  }
}
