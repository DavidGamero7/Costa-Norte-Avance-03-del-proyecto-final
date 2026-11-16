import { Component } from '@angular/core';

@Component({
  selector: 'app-login-page',
  template: `<main>
    <p>Costa Norte</p>
    <h1>Acceso al sistema</h1>
    <span>El login seguro se implementará en la Fase Angular 4.</span>
  </main>`,
  styles: `
    main {
      min-height: 100vh;
      display: grid;
      place-content: center;
      gap: 0.5rem;
      background: var(--cn-sand);
    }
    p {
      color: var(--cn-ocean);
      font-weight: 700;
    }
    h1 {
      color: var(--cn-navy);
      margin: 0;
    }
  `,
})
export class LoginPageComponent {}
