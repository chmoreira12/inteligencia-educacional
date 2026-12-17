import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AppComponent } from './app.component';
import { ReportApi } from './report-api.service';

describe('AppComponent', () => {
  it('shows the title and disables chat without a model', async () => {
    await TestBed.configureTestingModule({ imports: [AppComponent], providers: [{ provide: ReportApi, useValue: {
      catalog: () => of({ courses: [], organizations: [], years: [], modelAvailable: false }),
      report: () => of(null)
    }}] }).compileComponents();
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Inteligência Educacional');
    expect(fixture.nativeElement.querySelector('.chat-form button').disabled).toBe(true);
  });
});
