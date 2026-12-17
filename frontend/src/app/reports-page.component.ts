import { Component, DestroyRef, ElementRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ReportApi } from './report-api.service';
import { Catalog, ChartKind, ChatContext, ReportData, ReportQuery } from './report.types';
import { ReportResultComponent } from './report-result.component';

interface Turn { role: 'user' | 'agent'; text: string; report?: ReportData; chart?: ChartKind; }
const EXAMPLE: ReportQuery = { metric:'ENROLLMENTS', groupBy:'YEAR', year:null, course:null, organization:null };
const CHARTS = { BAR:'bar', LINE:'line', PIE:'pie' } as const;

@Component({
  selector: 'app-reports-page',
  imports: [FormsModule, ReportResultComponent],
  templateUrl: './reports-page.component.html',
  styleUrl: './reports-page.component.scss'
})
export class ReportsPageComponent implements OnInit {
  private readonly api = inject(ReportApi);
  private readonly destroyRef = inject(DestroyRef);
  @ViewChild('end') private end?: ElementRef<HTMLElement>;
  readonly catalog = signal<Catalog | null>(null);
  readonly connectionError = signal(false);
  readonly busy = signal(false);
  readonly turns = signal<Turn[]>([]);
  readonly latestReport = signal<ReportData | null>(null);
  private previousPrompt: string | null = null;
  private previousChart: ChartKind | null = null;
  prompt = '';

  ngOnInit() { this.loadCatalog(); }
  loadCatalog() {
    this.connectionError.set(false);
    this.api.catalog().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: catalog => this.catalog.set(catalog),
      error: () => { this.catalog.set(null); this.connectionError.set(true); }
    });
  }
  private append(turn: Turn) {
    this.turns.update(items => [...items, turn]);
    requestAnimationFrame(() => this.end?.nativeElement.scrollIntoView?.({ block:'end', behavior:'smooth' }));
  }
  private addReport(text: string, report: ReportData, chart: ChartKind) {
    this.latestReport.set(report);
    this.previousChart = chart;
    this.append({ role:'agent', text, report, chart });
  }
  newAnalysis() {
    if (this.busy()) return;
    this.turns.set([]); this.latestReport.set(null); this.previousPrompt = null; this.previousChart = null; this.prompt = '';
  }
  example() {
    if (this.busy() || !this.catalog()) return;
    this.busy.set(true);
    this.append({ role:'user', text:'Exemplo de demonstração: matrículas por ano' });
    this.api.report(EXAMPLE).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: report => { this.addReport('Exemplo calculado sem IA.', report, 'bar'); this.previousPrompt = 'Matrículas por ano'; this.busy.set(false); },
      error: () => { this.append({ role:'agent', text:'Não foi possível calcular o exemplo.' }); this.busy.set(false); }
    });
  }
  suggest(text: string) { this.prompt = text; }
  changeChart(index: number, chart: ChartKind) {
    const turns = this.turns();
    if (!turns[index]?.report) return;
    this.turns.update(items => items.map((item,i) => i === index ? { ...item, chart } : item));
    if (turns[index].report === this.latestReport()) this.previousChart = chart;
  }
  send() {
    const text = this.prompt.trim();
    if (!text || text.length > 1000 || this.busy() || !this.catalog()?.modelAvailable) return;
    const context: ChatContext = {
      previousQuery: this.latestReport()?.query ?? null,
      previousPrompt: this.previousPrompt,
      previousChart: this.previousChart ? this.previousChart.toUpperCase() as ChatContext['previousChart'] : null
    };
    this.prompt = ''; this.append({ role:'user', text }); this.busy.set(true);
    this.api.chat(text, context).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: response => {
        if (response.report) this.addReport(response.message, response.report, response.chart ? CHARTS[response.chart] : 'bar');
        else this.append({ role:'agent', text:response.message });
        if (response.status === 'SUCCEEDED' || response.status === 'NEEDS_CLARIFICATION') this.previousPrompt = text;
        this.busy.set(false);
      },
      error: () => { this.append({ role:'agent', text:'Não foi possível consultar o agente local. Verifique o Ollama e tente novamente.' }); this.busy.set(false); }
    });
  }
}
