import { AfterViewInit, Component, ElementRef, Input, OnChanges, OnDestroy, ViewChild } from '@angular/core';
import * as echarts from 'echarts/core';
import { BarChart, LineChart, PieChart } from 'echarts/charts';
import { GridComponent, TooltipComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import { ChartKind, METRICS, ReportData } from './report.types';
echarts.use([BarChart, LineChart, PieChart, GridComponent, TooltipComponent, CanvasRenderer]);

export function chartOption(report: ReportData, kind: ChartKind): echarts.EChartsCoreOption {
  const labels = report.rows.map(row => row.label);
  const values = report.rows.map(row => row.value);
  const color = ['#0b7285', '#2563eb', '#6d8db5', '#a8bbc9'];
  if (kind === 'pie' && report.unit !== '%') {
    return { color, tooltip: { trigger: 'item' }, series: [{ type: 'pie', radius: ['38%', '70%'],
      data: report.rows.map(row => ({ name: row.label, value: row.value })) }] };
  }
  return {
    color, tooltip: { trigger: 'axis' }, grid: { top: 24, left: 55, right: 20, bottom: 45 },
    xAxis: { type: 'category', data: labels, axisLabel: { interval: 0 } },
    yAxis: { type: 'value', min: 0, ...(report.unit === '%' ? { max: 100 } : {}) },
    series: [{ name: METRICS[report.query.metric], type: kind === 'line' ? 'line' : 'bar', data: values, barMaxWidth: 60 }]
  };
}

@Component({
  selector: 'app-report-chart',
  template: '<div #host class="chart" role="img" aria-label="Visualização gráfica dos valores detalhados na tabela abaixo"></div>',
  styles: ['.chart { width:100%; height:300px; }']
})
export class ReportChartComponent implements AfterViewInit, OnChanges, OnDestroy {
  @Input({ required: true }) report!: ReportData;
  @Input({ required: true }) kind!: ChartKind;
  @ViewChild('host') private host!: ElementRef<HTMLDivElement>;
  private chart?: echarts.EChartsType;
  private observer?: ResizeObserver;
  ngAfterViewInit() {
    this.chart = echarts.init(this.host.nativeElement);
    this.observer = new ResizeObserver(() => this.chart?.resize());
    this.observer.observe(this.host.nativeElement);
    this.render();
  }
  ngOnChanges() { this.render(); }
  ngOnDestroy() { this.observer?.disconnect(); this.chart?.dispose(); }
  private render() { this.chart?.setOption(chartOption(this.report, this.kind), { notMerge: true }); }
}
