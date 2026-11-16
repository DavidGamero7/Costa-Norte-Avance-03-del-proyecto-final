import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-feature-placeholder',
  template: `<main>
    <p>Próximamente</p>
    <h1>{{ title }}</h1>
  </main>`,
  styles: `
    main {
      padding: 3rem;
    }
    p {
      color: var(--cn-ocean);
      font-weight: 700;
    }
  `,
})
export class FeaturePlaceholderComponent {
  readonly title = inject(ActivatedRoute).snapshot.data['title'] ?? 'Módulo Costa Norte';
}
