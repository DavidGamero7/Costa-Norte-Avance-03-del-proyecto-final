import { Component, input } from '@angular/core';

@Component({
  selector: 'app-status-badge',
  template: `<span [class]="'badge badge--' + tone()">{{ label() }}</span>`,
  styleUrl: './status-badge.component.scss',
})
export class StatusBadgeComponent {
  readonly label = input.required<string>();
  readonly tone = input<'success' | 'warning' | 'neutral' | 'danger'>('neutral');
}
