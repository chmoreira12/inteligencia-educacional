import { chartOption } from './report-chart.component';
import { ReportData } from './report.types';

describe('chart options', () => {
  const report: ReportData = {
    query: { metric: 'ENROLLMENTS', groupBy: 'YEAR', year: null, course: null, organization: null },
    rows: [{ label: '2024', value: 54, enrollments: 54, completions: 36 }],
    unit: 'matrículas', source: 'fixture', definition: 'count'
  };
  it('uses the exact query results', () => {
    const options = chartOption(report, 'bar');
    expect(options['series'][0].data).toEqual([54]);
    expect(chartOption(report, 'pie')['series'][0].data).toEqual([{ name: '2024', value: 54 }]);
  });
  it('does not render proportions of percentages as pie slices', () => {
    expect(chartOption({ ...report, unit: '%' }, 'pie')['series'][0].type).toBe('bar');
  });
});
