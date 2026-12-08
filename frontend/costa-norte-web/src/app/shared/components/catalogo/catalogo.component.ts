import { Component, computed, input, output, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { Producto } from '../../../core/api/operacion.models';
import { UiButtonComponent } from '../ui-button/ui-button.component';
import { coincide } from '../../directorio';

@Component({
  selector: 'app-catalogo',
  imports: [CurrencyPipe, UiButtonComponent],
  templateUrl: './catalogo.component.html',
  styleUrl: './catalogo.component.scss',
})
export class CatalogoComponent {
  readonly productos = input.required<Producto[]>();
  readonly paraPedido = input(false);
  readonly editar = output<Producto>();
  readonly agregar = output<Producto>();
  readonly categoria = signal<number | null>(null);
  readonly consulta = signal('');
  readonly fallidas = signal(new Set<string>());
  readonly categorias = computed(() => {
    const categorias = new Map<number, string>();
    for (const p of this.productos()) if (p.categoria) categorias.set(p.categoria.id, p.categoria.nombre);
    return Array.from(categorias, ([id, nombre]) => ({ id, nombre })).sort((a,b) => a.id-b.id);
  });
  readonly visibles = computed(() => this.productos().filter(p =>
    (this.categoria() === null || p.categoria?.id === this.categoria()) && coincide(this.consulta(), p.nombre)
  ));
  imagenFallida(url: string) {
    this.fallidas.update(anteriores => new Set(anteriores).add(url));
  }
}
