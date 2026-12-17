import { Component, input, output } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { ChartKind, METRICS, ReportData } from './report.types';
import { ReportChartComponent } from './report-chart.component';

@Component({
  selector: 'app-report-result',
  imports: [DecimalPipe, ReportChartComponent],
  templateUrl: './report-result.component.html',
  styleUrl: './report-result.component.scss'
})
export class ReportResultComponent {
  readonly report = input.required<ReportData>();
  readonly kind = input.required<ChartKind>();
  readonly kindChange = output<ChartKind>();
  readonly metrics = METRICS;
  changeKind(value: string) {
    if (value === 'bar' || value === 'line' || (value === 'pie' && this.report().unit !== '%')) this.kindChange.emit(value);
  }
  downloadCsv() {
    const blob = new Blob(['\uFEFF', reportCsv(this.report())], { type:'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url; link.download = 'relatorio-educacional.csv';
    link.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }
}

export function reportCsv(report: ReportData): string {
  const cell = (value: string | number) => {
    let text = String(value);
    if (typeof value === 'string' && /^[\s]*[=+\-@\t\r\n]/.test(text)) text = "'" + text;
    return '"' + text.replaceAll('"', '""') + '"';
  };
  const rows: (string | number)[][] = [
    ['Grupo', 'Valor', 'Unidade', 'Matrículas', 'Conclusões'],
    ...report.rows.map(row => [row.label, row.value, report.unit, row.enrollments, row.completions])
  ];
  return rows.map(row => row.map(cell).join(';')).join('\r\n') + '\r\n';
}
