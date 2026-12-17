import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Catalog, ChatResponse, ReportData, ReportQuery } from './report.types';

@Injectable({ providedIn: 'root' })
export class ReportApi {
  private readonly http = inject(HttpClient);
  catalog() { return this.http.get<Catalog>('/api/demo/catalog'); }
  report(query: ReportQuery) { return this.http.post<ReportData>('/api/demo/report', query); }
  chat(prompt: string) { return this.http.post<ChatResponse>('/api/demo/chat', { prompt }); }
}
