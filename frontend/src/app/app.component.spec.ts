import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AppComponent } from './app.component';
import { ReportApi } from './report-api.service';

describe('AppComponent', () => {
  it('opens the dedicated report page from the agent hub', async () => {
    history.replaceState(null, '', '#/');
    await TestBed.configureTestingModule({ imports:[AppComponent], providers:[{ provide:ReportApi, useValue:{
      catalog:() => of({ courses:[], organizations:[], years:[], modelAvailable:false, summary:{ enrollments:216, completions:162, completionRate:75, source:'fixture' } })
    }}] }).compileComponents();
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Inteligência Educacional');
    expect(fixture.nativeElement.querySelector('.agent-card').getAttribute('href')).toBe('#/relatorios');
    history.replaceState(null, '', '#/relatorios');
    fixture.componentInstance.onNavigation();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('app-reports-page')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('.composer button[type="submit"]').disabled).toBe(true);
    history.replaceState(null, '', '#/');
  });
});
