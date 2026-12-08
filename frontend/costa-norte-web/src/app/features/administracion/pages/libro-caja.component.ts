import { Component, input } from '@angular/core';
import { CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { ApunteCaja } from '../../../core/api/administracion.models';

@Component({
  selector: 'app-libro-caja',
  imports: [CurrencyPipe, DatePipe, TitleCasePipe],
  template: `
    @if (filas().length) {
      <div class="scroll"><table>
        <thead><tr><th>Operación</th><th>Fecha y hora</th><th>Medio</th><th>Importe</th></tr></thead>
        <tbody>@for (fila of filas(); track fila.tipo + '-' + fila.id) {
          <tr><td><span class="tipo" [class.salida]="fila.tipo === 'EGRESO'">{{ fila.tipo | titlecase }}</span>
            <strong>{{ fila.concepto }}</strong><small>Turno {{ fila.turno }} · {{ fila.responsable || 'Sin responsable registrado' }}</small>
          </td><td>{{ fila.fechaHora ? (fila.fechaHora | date:'dd/MM/yyyy · HH:mm') : 'Hora sin registrar' }}</td>
          <td>{{ fila.medio ? (fila.medio | titlecase) : 'Sin registrar' }}</td>
          <td [class.salida]="fila.tipo === 'EGRESO'">{{ fila.tipo === 'EGRESO' ? '−' : '+' }}{{ fila.monto | currency:'PEN':'S/ ' }}</td></tr>
        }</tbody>
      </table></div>
    } @else { <p class="vacio">{{ vacio() }}</p> }
  `,
  styles: `
    :host{display:block;min-width:0}.scroll{overflow:auto}
    table{width:100%;border-collapse:collapse;text-align:left;font-size:.85rem;color:var(--cn-ink)}
    th{color:var(--cn-muted);font-size:.74rem;font-weight:600;background:#f4f7f5}
    th,td{padding:.8rem .75rem;border-bottom:1px solid var(--cn-border)}
    td strong,td small{display:block;margin-top:.2rem}td small{color:var(--cn-muted)}
    .tipo{color:#19624f;font-size:.72rem;font-weight:700}.salida{color:#a04232!important}
    td:last-child,th:last-child{text-align:right;white-space:nowrap}td:last-child{font-variant-numeric:tabular-nums;font-weight:650;color:#12654c}
    .vacio{padding:1.4rem .8rem;text-align:center;color:var(--cn-muted);border:1px dashed var(--cn-border);border-radius:.7rem}
  `
})
export class LibroCajaComponent {
  readonly filas = input.required<ApunteCaja[]>();
  readonly vacio = input('Sin movimientos para esta selección.');
}
