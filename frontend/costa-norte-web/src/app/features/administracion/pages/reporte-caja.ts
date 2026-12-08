import { jsPDF } from 'jspdf';
import { autoTable } from 'jspdf-autotable';
import { ApunteCaja } from '../../../core/api/administracion.models';

const soles = new Intl.NumberFormat('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const importe = (valor: number) => 'S/ ' + soles.format(valor);

export function exportarReporte(fecha: string, filas: readonly ApunteCaja[]) {
  const pdf = new jsPDF();
  const dia = fecha.split('-').reverse().join('/');
  pdf.setProperties({ title: 'Costa Norte · Caja del ' + dia });
  pdf.setFillColor(17, 60, 53);
  pdf.rect(0, 0, 210, 45, 'F');
  pdf.setTextColor(222, 241, 233);
  pdf.setFontSize(12);
  pdf.text('Costa Norte', 14, 13);
  pdf.setFont('helvetica', 'bold');
  pdf.setFontSize(21);
  pdf.text('Movimientos de caja', 14, 27);
  pdf.setFont('helvetica', 'normal');
  pdf.setFontSize(10);
  pdf.text('Fecha de operación  ·  ' + dia, 14, 37);
  const totales = { VENTA: 0, INGRESO: 0, EGRESO: 0 };
  for (const fila of filas) totales[fila.tipo] += Math.round(fila.monto * 100);
  pdf.setTextColor(32, 56, 49);
  pdf.text('Ventas: ' + importe(totales.VENTA / 100), 14, 56);
  pdf.text('Ingresos manuales: ' + importe(totales.INGRESO / 100), 72, 56);
  pdf.text('Egresos: ' + importe(totales.EGRESO / 100), 153, 56);
  autoTable(pdf, {
    startY: 63, margin: { left: 14, right: 14, top: 15, bottom: 18 },
    head: [['Hora / turno', 'Operación', 'Concepto / responsable', 'Medio', 'Importe']],
    body: filas.map(fila => [
      (fila.fechaHora?.slice(11, 16) ?? 'Sin hora') + ' / ' + fila.turno,
      fila.tipo, fila.concepto + (fila.responsable ? '\n' + fila.responsable : ''),
      fila.medio ?? 'Sin registrar', (fila.tipo === 'EGRESO' ? '-' : '+') + importe(fila.monto),
    ]),
    theme: 'striped', styles: { fontSize: 8.5, cellPadding: 3, overflow: 'linebreak' },
    headStyles: { fillColor: [32, 91, 75] }, alternateRowStyles: { fillColor: [244, 247, 245] },
    columnStyles: { 0: { cellWidth: 24 }, 1: { cellWidth: 24 }, 3: { cellWidth: 29 }, 4: { halign: 'right', cellWidth: 29 } },
  });
  const paginas = pdf.getNumberOfPages();
  for (let i = 1; i <= paginas; i++) {
    pdf.setPage(i);
    pdf.setFontSize(8); pdf.setTextColor(85, 99, 94);
    pdf.text('Costa Norte  ·  ' + dia, 14, 287);
    pdf.text(i + ' / ' + paginas, 196, 287, { align: 'right' });
  }
  pdf.save('Costa-Norte-Caja-' + fecha + '.pdf');
}
