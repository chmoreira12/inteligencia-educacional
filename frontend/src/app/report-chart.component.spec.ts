import { chartOption } from './report-chart.component';
import { ReportData } from './report.types';

function firstSeries(options: ReturnType<typeof chartOption>): { type: string; data: unknown[] } {
  const series = options['series'] as { type: string; data: unknown[] }[];
  return series[0];
}

describe('chart options', () => {
  const report: ReportData = {
    query: { metric: 'ENROLLMENTS', groupBy: 'YEAR', year: null, course: null, organization: null },
    rows: [{ label: '2024', value: 54, enrollments: 54, completions: 36 }],
    unit: 'matrículas', source: 'fixture', definition: 'count'
  };
  it('uses the exact query results', () => {
    const options = chartOption(report, 'bar');
    expect(firstSeries(options).data).toEqual([54]);
    expect(firstSeries(chartOption(report, 'pie')).data).toEqual([{ name: '2024', value: 54 }]);
  });
  it('does not render proportions of percentages as pie slices', () => {
    expect(firstSeries(chartOption({ ...report, unit: '%' }, 'pie')).type).toBe('bar');
  });
});
