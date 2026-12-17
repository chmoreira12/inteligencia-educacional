import { reportCsv } from './report-result.component';
import { ReportData } from './report.types';

describe('report CSV', () => {
  it('exports only computed rows and neutralizes formula-like text', () => {
    const report: ReportData = { query:{ metric:'ENROLLMENTS',groupBy:'COURSE',year:null,course:null,organization:null },rows:[{label:'=1+1',value:5,enrollments:5,completions:4}],unit:'matrículas',source:'fixture',definition:'count' };
    const csv = reportCsv(report);
    expect(csv).toContain('"' + "'=1+1" + '";"5";"matrículas";"5";"4"');
  });
});
