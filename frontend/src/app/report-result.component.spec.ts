import { reportCsv, summarizeReport } from './report-result.component';
import { ReportData } from './report.types';

describe('report CSV', () => {
  it('exports only computed rows and neutralizes formula-like text', () => {
    const report: ReportData = { query:{ metric:'ENROLLMENTS',groupBy:'COURSE',year:null,course:null,organization:null },rows:[{label:'=1+1',value:5,enrollments:5,completions:4}],unit:'matrículas',source:'fixture',definition:'count' };
    const csv = reportCsv(report);
    expect(csv).toContain('"' + "'=1+1" + '";"5";"matrículas";"5";"4"');
  });
});

describe('report summary', () => {
  it('uses weighted totals rather than averaging group percentages', () => {
    const report: ReportData = { query:{ metric:'COMPLETION_RATE',groupBy:'COURSE',year:null,course:null,organization:null },rows:[{label:'A',value:100,enrollments:2,completions:2},{label:'B',value:50,enrollments:8,completions:4}],unit:'%',source:'fixture',definition:'rate' };
    expect(summarizeReport(report)).toEqual({ enrollments:10, completions:6, rate:60, leader:report.rows[0] });
    expect(summarizeReport({...report,rows:[]}).rate).toBeNull();
  });
});
