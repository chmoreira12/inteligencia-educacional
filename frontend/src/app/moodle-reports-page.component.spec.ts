import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { MoodleReportsPageComponent } from './moodle-reports-page.component';
import { MoodleResult } from './moodle-report.types';

describe('Moodle report page',()=>{
 it('uses the Moodle API and sends only the selected query for refinement',()=>{
  TestBed.configureTestingModule({imports:[MoodleReportsPageComponent],providers:[provideHttpClient(),provideHttpClientTesting()]});
  const fixture=TestBed.createComponent(MoodleReportsPageComponent);
  fixture.componentRef.setInput('modelAvailable',true);
  fixture.detectChanges();
  const http=TestBed.inject(HttpTestingController);
  http.expectOne('/api/moodle/catalog').flush({source:'fixture',entities:[]});
  const page=fixture.componentInstance;
  page.prompt='Matrículas por ano';page.send();
  const result:MoodleResult={query:{root:'ENROLMENT',measure:{operation:'COUNT_ROWS',field:null},groups:[{field:'ENROLMENT_CREATED',grain:'YEAR'}],filters:[],limit:50},source:'fixture',rows:[{groups:['2024'],value:3}],truncated:false};
  const first=http.expectOne('/api/moodle/chat');
  expect(first.request.body.previousQuery).toBeNull();
  first.flush({status:'SUCCEEDED',message:'Calculado',result});
  page.prompt='Agora em 2024';page.send();
  const second=http.expectOne('/api/moodle/chat');
  expect(second.request.body.previousQuery).toEqual(result.query);
  second.flush({status:'NEEDS_CLARIFICATION',message:'Especifique',result:null});
  expect(page.turns().length).toBe(4);
  expect(page.focus()).toEqual(result.query);
  page.reset();expect(page.turns()).toEqual([]);
  http.verify();
 });
});
