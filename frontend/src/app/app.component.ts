import { Component, HostListener, signal } from '@angular/core';
import { ReportsPageComponent } from './reports-page.component';

@Component({
  selector: 'app-root',
  imports: [ReportsPageComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  readonly reportsOpen = signal(location.hash === '#/relatorios');
  readonly reportsVisited = signal(this.reportsOpen());

  @HostListener('window:hashchange')
  onNavigation() {
    this.reportsOpen.set(location.hash === '#/relatorios');
    if (this.reportsOpen()) this.reportsVisited.set(true);
  }
}
