import { Component, HostListener, signal, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { MoodleReportsPageComponent } from './moodle-reports-page.component';
import { ReportsPageComponent } from './reports-page.component';

@Component({
  selector: 'app-root',
  imports: [ReportsPageComponent, MoodleReportsPageComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  private readonly http = inject(HttpClient, { optional: true });
  readonly mode = signal<'DEMO' | 'FIXTURE' | 'PILOT' | 'LOADING' | 'ERROR'>(this.http ? 'LOADING' : 'DEMO');
  readonly modelAvailable = signal(false);
  constructor() {
    this.http?.get<{mode:'DEMO'|'FIXTURE'|'PILOT',modelAvailable:boolean}>('/api/runtime').subscribe({
      next: value => { this.mode.set(value.mode); this.modelAvailable.set(value.modelAvailable); },
      error: () => this.mode.set('ERROR')
    });
  }
  readonly reportsOpen = signal(location.hash === '#/relatorios');
  readonly reportsVisited = signal(this.reportsOpen());

  @HostListener('window:hashchange')
  onNavigation() {
    this.reportsOpen.set(location.hash === '#/relatorios');
    if (this.reportsOpen()) this.reportsVisited.set(true);
  }
}
