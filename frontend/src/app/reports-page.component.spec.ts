import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ReportsPageComponent } from './reports-page.component';
import { ReportApi } from './report-api.service';
import { ChatContext, ChatResponse, ReportData } from './report.types';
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
    expect(page.turns().filter(t => t.results?.length).length).toBe(2);
    page.newAnalysis();
    expect(page.turns()).toEqual([]);
    expect(page.latestReport()).toBeNull();
  });

  it('renders multiple reports and refines the selected report without changing the earlier result', async () => {
    const first: ReportData = { query:{ metric:'ENROLLMENTS', groupBy:'YEAR', year:null, course:null, organization:null }, rows:[], unit:'matrículas', source:'fixture', definition:'count' };
    const second: ReportData = { ...first, query:{ ...first.query, metric:'COMPLETION_RATE', groupBy:'COURSE' }, unit:'%' };
    const response: ChatResponse = { status:'SUCCEEDED', message:'Dois relatórios', report:first, chart:'BAR',
      reports:[{ report:first, chart:'BAR' }, { report:second, chart:'BAR' }] };
    const chat = vi.fn((_prompt:string, _context:ChatContext) => of(response));
    await TestBed.configureTestingModule({ imports:[ReportsPageComponent], providers:[{provide:ReportApi,useValue:{
      catalog:() => of({ courses:[], organizations:[], years:[], modelAvailable:true, summary:{ enrollments:216, completions:162, completionRate:75, source:'fixture' } }), chat
    }}] }).compileComponents();
    const fixture = TestBed.createComponent(ReportsPageComponent);
    fixture.detectChanges();
    const page = fixture.componentInstance;
    page.prompt = 'Matrículas por ano e taxa por curso'; page.send();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('app-report-result').length).toBe(2);
    expect(page.latestReport()).toEqual(second);
    expect(page.selected()).toEqual({ turnIndex:1, resultIndex:1 });
    page.selectReport(1,0);
    page.changeChart(1,0,'line');
    page.prompt = 'Agora em 2025'; page.send();
    expect(chat.mock.calls[1][1]).toEqual({ previousQuery:first.query,
      previousPrompt:'Matrículas por ano e taxa por curso', previousChart:'LINE' });
    expect(page.turns()[1].results?.[0].chart).toBe('line');
    expect(page.turns()[1].results?.[1].chart).toBe('bar');
    page.newAnalysis();
    expect(page.selected()).toBeNull();
  });
});
