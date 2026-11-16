import { Component, input } from '@angular/core';

@Component({
  selector: 'app-ui-button',
  template: `<button [class]="'button button--' + variant()" type="button"><ng-content /></button>`,
  styleUrl: './ui-button.component.scss',
})
export class UiButtonComponent {
  readonly variant = input<'primary' | 'secondary' | 'ghost'>('primary');
}
