import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-access-denied-page',
  imports: [RouterLink],
  template: `<main>
    <p>Acceso restringido</p>
    <h1>No tienes permiso para esta sección.</h1>
    <a routerLink="/operacion/carta-pedido">Volver a operación</a>
  </main>`,
  styles: `
    main {
      display: grid;
      gap: 1rem;
      min-height: 100vh;
      place-content: center;
      padding: 2rem;
      text-align: center;
    }
    p {
      color: var(--cn-coral);
      font-weight: 800;
    }
    h1 {
      color: var(--cn-navy);
      font-family: Fraunces, Georgia, serif;
      max-width: 34rem;
    }
    a {
      color: var(--cn-ocean);
      font-weight: 800;
    }
  `,
})
export class AccessDeniedPageComponent {}
