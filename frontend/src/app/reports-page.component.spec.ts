import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ReportsPageComponent } from './reports-page.component';
import { ReportApi } from './report-api.service';
import { ChatContext, ReportData } from './report.types';
import { vi } from 'vitest';

describe('ReportsPageComponent', () => {
  it('preserves previous report and sends its validated query with a follow-up', async () => {
    const report: ReportData = { query:{ metric:'ENROLLMENTS', groupBy:'YEAR', year:null, course:null, organization:null }, rows:[], unit:'matrículas', source:'fixture', definition:'count' };
    const chat = vi.fn((_prompt:string, _context:ChatContext) => of({ status:'SUCCEEDED', message:'Resultado', report, chart:'BAR' as const }));
    await TestBed.configureTestingModule({ imports:[ReportsPageComponent], providers:[{provide:ReportApi,useValue:{
      catalog:() => of({ courses:[], organizations:[], years:[], modelAvailable:true, summary:{ enrollments:216, completions:162, completionRate:75, source:'fixture' } }), chat
    }}] }).compileComponents();
    const fixture = TestBed.createComponent(ReportsPageComponent);
    fixture.detectChanges();
    const page = fixture.componentInstance;
    page.prompt = 'Matrículas por ano'; page.send();
    page.prompt = 'Agora por curso'; page.send();
    expect(chat.mock.calls[1][1].previousQuery).toEqual(report.query);
    expect(chat.mock.calls[1][1].previousPrompt).toBe('Matrículas por ano');
    expect(page.turns().filter(t => t.report).length).toBe(2);
    page.newAnalysis();
    expect(page.turns()).toEqual([]);
    expect(page.latestReport()).toBeNull();
  });
});
