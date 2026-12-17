import { Component, inject, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { ReportApi } from './report-api.service';
import { Catalog, ChartKind, Dimension, Metric, METRICS, ReportData, ReportQuery } from './report.types';
import { ReportChartComponent } from './report-chart.component';

@Component({
  selector: 'app-root',
  imports: [FormsModule, DecimalPipe, ReportChartComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent implements OnInit {
  private readonly api = inject(ReportApi);
  readonly catalog = signal<Catalog | null>(null);
  readonly report = signal<ReportData | null>(null);
  readonly busy = signal(false);
  readonly notice = signal('');
  readonly connectionError = signal(false);
  readonly chart = signal<ChartKind>('bar');
  readonly metrics = METRICS;
  readonly messages = signal<{ role: 'user' | 'agent'; text: string }[]>([]);
  metric: Metric = 'ENROLLMENTS';
  dimension: Dimension = 'YEAR';
  year: number | null = null;
  course: string | null = null;
  organization: string | null = null;
  prompt = '';

  ngOnInit() { this.loadCatalog(); }

  loadCatalog() {
    this.connectionError.set(false);
    this.api.catalog().subscribe({
      next: value => { this.catalog.set(value); this.runReport(); },
      error: () => { this.catalog.set(null); this.connectionError.set(true); }
    });
  }
  runReport() {
    if (this.busy() || !this.catalog()) return;
    const query: ReportQuery = { metric: this.metric, groupBy: this.dimension, year: this.year, course: this.course, organization: this.organization };
    this.busy.set(true); this.notice.set('');
    this.api.report(query).subscribe({
      next: report => { this.setReport(report); this.busy.set(false); },
      error: () => { this.notice.set('Não foi possível gerar o relatório.'); this.busy.set(false); }
    });
  }
  setReport(report: ReportData) {
    this.report.set(report);
    this.metric = report.query.metric;
    this.dimension = report.query.groupBy;
    this.year = report.query.year;
    this.course = report.query.course;
    this.organization = report.query.organization;
    if (report.unit === '%' && this.chart() === 'pie') this.chart.set('bar');
  }
  send() {
    const text = this.prompt.trim();
    if (!text || text.length > 1000 || this.busy() || !this.catalog()?.modelAvailable) return;
    this.prompt = '';
    this.messages.update(items => [...items, { role: 'user', text }]);
    this.busy.set(true); this.notice.set('');
    this.api.chat(text).subscribe({
      next: response => {
        this.messages.update(items => [...items, { role: 'agent', text: response.message }]);
        if (response.report) this.setReport(response.report);
        this.busy.set(false);
      },
      error: () => {
        this.messages.update(items => [...items, { role: 'agent', text: 'Não foi possível consultar o agente local.' }]);
        this.busy.set(false);
      }
    });
  }
}
