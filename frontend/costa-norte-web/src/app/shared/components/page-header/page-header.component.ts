import { Component, input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  template: `<header>
    @if (eyebrow()) { <p>{{ eyebrow() }}</p> }
    <h1>{{ title() }}</h1>
    <span>{{ description() }}</span>
  </header>`,
  styleUrl: './page-header.component.scss',
})
export class PageHeaderComponent {
  readonly eyebrow = input('');
  readonly title = input.required<string>();
  readonly description = input('');
}
