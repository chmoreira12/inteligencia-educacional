export type Metric = 'ENROLLMENTS' | 'COMPLETIONS' | 'COMPLETION_RATE';
export type Dimension = 'YEAR' | 'COURSE' | 'ORGANIZATION' | 'STATUS';
export type ChartKind = 'bar' | 'line' | 'pie';
export interface ReportQuery { metric: Metric; groupBy: Dimension; year: number | null; course: string | null; organization: string | null; }
export interface ReportRow { label: string; value: number; enrollments: number; completions: number; }
export interface ReportData { query: ReportQuery; rows: ReportRow[]; unit: string; source: string; definition: string; }
export interface Summary { enrollments: number; completions: number; completionRate: number; source: string; }
export interface Catalog { courses: string[]; organizations: string[]; years: number[]; modelAvailable: boolean; summary: Summary; }
export interface ChatResponse { status: string; message: string; report: ReportData | null; }
export const METRICS: Record<Metric, string> = { ENROLLMENTS: 'Matrículas', COMPLETIONS: 'Conclusões', COMPLETION_RATE: 'Taxa de conclusão' };
