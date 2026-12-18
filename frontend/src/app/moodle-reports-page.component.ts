import { Component, inject, input, signal, OnInit, ElementRef, ViewChild } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { MoodleResult, MoodleCatalog, MoodleChatResponse, MoodleQuery, titleFor, groupLabel, filterLabel, rowLabel, analysis, number, csv, displayValue, isRate, metricValue, formatMetric } from './moodle-report.types';

interface Turn { role:'user'|'agent'; text:string; result?:MoodleResult; }
@Component({
  selector:'app-moodle-reports-page', imports:[FormsModule],
  templateUrl:'./moodle-reports-page.component.html',
  styleUrls:['./reports-page.component.scss','./moodle-reports-page.component.scss']
})
export class MoodleReportsPageComponent implements OnInit {
  readonly modelAvailable=input(false);
  readonly pilot=input(false);
  private readonly http=inject(HttpClient);
  readonly catalog=signal<MoodleCatalog|null>(null);
  readonly error=signal(false);
  readonly busy=signal(false);
  readonly turns=signal<Turn[]>([]);
  readonly focus=signal<MoodleQuery|null>(null);
  readonly titleFor=titleFor; readonly groupLabel=groupLabel; readonly filterLabel=filterLabel;
  readonly isRate=isRate; readonly metricValue=metricValue; readonly formatMetric=formatMetric; readonly displayValue=displayValue; readonly rowLabel=rowLabel; readonly analysis=analysis; readonly number=number;
  readonly suggestions=['Compare os registros de matrícula por ano','Quantos participantes distintos por curso?','Taxa de conclusão dos registros acompanhados por curso','Quantos cursos existem por categoria?'];
  prompt='';
  @ViewChild('end') end?:ElementRef<HTMLElement>;
  ngOnInit(){ this.load(); }
  load() { this.error.set(false); this.http.get<MoodleCatalog>('/api/moodle/catalog').subscribe({next:c=>this.catalog.set(c),error:()=>{this.catalog.set(null);this.error.set(true);}}); }
  reset(){ if(!this.busy()){this.turns.set([]);this.focus.set(null);this.prompt='';} }
  suggest(value:string){ this.prompt=value; this.send(); }
  send(){
    const prompt=this.prompt.trim();
    if(!prompt||prompt.length>600||this.busy()||!this.catalog()||!this.modelAvailable())return;
    this.turns.update(t=>[...t,{role:'user',text:prompt}]); this.prompt=''; this.busy.set(true);
    this.http.post<MoodleChatResponse>('/api/moodle/chat',{prompt,previousQuery:this.focus()}).subscribe({
      next:r=>{this.turns.update(t=>[...t,{role:'agent',text:r.message,result:r.result??undefined}]);if(r.status==='SUCCEEDED'&&r.result)this.focus.set(r.result.query);this.finish();},
      error:()=>{this.turns.update(t=>[...t,{role:'agent',text:'Não foi possível concluir. Confira a sessão, o Ollama e a conexão ao Moodle; nenhum relatório foi inventado.'}]);this.finish();}
    });
  }
  select(result:MoodleResult){this.focus.set(result.query);}
  private finish(){this.busy.set(false);setTimeout(()=>this.end?.nativeElement.scrollIntoView?.({behavior:'smooth',block:'end'}),0);}
  barWidth(r:MoodleResult,row:MoodleResult['rows'][number]){return Math.max(0,Math.min(100,100*metricValue(r,row)/(isRate(r)?100:Math.max(1,...r.rows.map(v=>v.value)))));}
  download(r:MoodleResult){
    const url=URL.createObjectURL(new Blob([csv(r)],{type:'text/csv;charset=utf-8'}));
    const a=document.createElement('a');a.href=url;a.download='relatorio-moodle'+(r.truncated?'-parcial':'')+'.csv';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);
  }
}
