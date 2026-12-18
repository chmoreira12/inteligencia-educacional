import { analysis, csv, MoodleResult, titleFor } from './moodle-report.types';
describe('Moodle results',()=>{
 const result:MoodleResult={query:{root:'ENROLMENT',measure:{operation:'COUNT_ROWS',field:null},groups:[{field:'ENROLMENT_CREATED',grain:'YEAR'}],filters:[],limit:50},source:'fixture',rows:[{groups:['2024'],value:3},{groups:['2025'],value:6}],truncated:false};
 it('uses verified values and only sums additive counts',()=>{
  expect(analysis(result)).toContain('Total dos grupos: 9');
  expect(analysis(result)).toContain('+100');
  expect(analysis({...result,truncated:true})).not.toContain('Total dos grupos');
  expect(analysis({...result,query:{...result.query,measure:{operation:'COUNT_DISTINCT',field:'ENROLMENT_USER'}}})).not.toContain('Total dos grupos');
  expect(titleFor(result.query)).toBe('Registros de matrícula');
 });
 it('escapes formulas in CSV text',()=>{
  expect(csv({...result,rows:[{groups:['=1+1'],value:3}]})).toContain("'=1+1");
 });
});
