export interface MoodleGroup { field: string; grain: 'RAW'|'YEAR'; }
export interface MoodleFilter extends MoodleGroup { operator: string; value: string|null; }
export interface MoodleQuery {
  root: string; measure: { operation: 'COUNT_ROWS'|'COUNT_DISTINCT'; field: string|null };
  groups: MoodleGroup[]; filters: MoodleFilter[]; limit: number;
}
export interface MoodleResult {
  query: MoodleQuery; source: string; rows: {groups:(string|null)[]; value:number}[]; truncated:boolean;
}
export interface MoodleChatResponse { status:string; message:string; result:MoodleResult|null; }
export interface MoodleCatalog { source:string; entities:{description:string}[]; }

const roots: Record<string,string> = {
  ENROLMENT:'Registros de matrícula', COURSE:'Cursos', CATEGORY:'Categorias de cursos',
  ENROL:'Métodos de matrícula', USER:'Contas', COMPLETION:'Registros de conclusão'
};
const fields: Record<string,string> = {
  CATEGORY_ID:'ID da categoria', CATEGORY_NAME:'Categoria', CATEGORY_PARENT:'Categoria superior', CATEGORY_VISIBLE:'Visibilidade da categoria',
  COURSE_ID:'ID do curso', COURSE_CATEGORY:'ID da categoria', COURSE_NAME:'Curso', COURSE_SHORTNAME:'Nome curto', COURSE_VISIBLE:'Visibilidade do curso',
  COURSE_START:'Início do curso', COURSE_END:'Término do curso',
  ENROL_ID:'Métodos de matrícula distintos', ENROL_COURSE:'Curso', ENROL_METHOD:'Método de matrícula', ENROL_STATUS:'Status do método',
  ENROLMENT_ID:'Registros de matrícula distintos', ENROLMENT_ENROL:'Métodos de matrícula distintos', ENROLMENT_USER:'Participantes distintos',
  ENROLMENT_STATUS:'Status da matrícula', ENROLMENT_START:'Início da matrícula', ENROLMENT_END:'Término da matrícula', ENROLMENT_CREATED:'Criação da matrícula',
  USER_ID:'Contas distintas', USER_DELETED:'Conta excluída', USER_SUSPENDED:'Conta suspensa',
  COMPLETION_ID:'Registros de conclusão distintos', COMPLETION_USER:'Participantes distintos', COMPLETION_COURSE:'Curso',
  COMPLETION_ENROLLED:'Matrícula associada à conclusão', COMPLETION_STARTED:'Início da conclusão', COMPLETION_COMPLETED:'Data de conclusão'
};
const ops: Record<string,string> = {EQ:'=',GT:'>',GTE:'≥',LT:'<',LTE:'≤',IS_NULL:'é nulo',IS_NOT_NULL:'não é nulo'};
export const number = (n:number) => new Intl.NumberFormat('pt-BR').format(n);
export function groupLabel(group:MoodleGroup):string {
  return (group.grain === 'YEAR' ? 'Ano — ' : '') + (fields[group.field] ?? group.field);
}
export function displayValue(field:string, value:string|null):string {
  if (value === null) return 'Não informado';
  if (field === 'ENROLMENT_STATUS' || field === 'ENROL_STATUS') return value === '0' ? 'Ativo' : value === '1' ? 'Suspenso/desabilitado' : value;
  if (['CATEGORY_VISIBLE','COURSE_VISIBLE','USER_DELETED','USER_SUSPENDED'].includes(field))
    return value === '0' ? 'Não' : value === '1' ? 'Sim' : value;
  return value;
}
export function titleFor(q:MoodleQuery) {
  if (q.measure.operation === 'COUNT_DISTINCT') return fields[q.measure.field ?? ''] ?? 'Valores distintos';
  if (q.root === 'COMPLETION' && q.filters.some(f=>f.field==='COMPLETION_COMPLETED' && f.operator==='GT' && f.value==='0' && f.grain==='RAW'))
    return 'Conclusões efetivas';
  return roots[q.root] ?? 'Contagem de registros';
}
export function filterLabel(f:MoodleFilter) {
  return groupLabel(f)+' '+(ops[f.operator] ?? f.operator)+(f.value===null?'':' '+f.value);
}
export function rowLabel(r:MoodleResult, row:MoodleResult['rows'][number]) {
  return row.groups.map((v,i)=>displayValue(r.query.groups[i].field,v)).join(' · ') || 'Total';
}
export function analysis(r:MoodleResult) {
  if (!r.rows.length) return 'Nenhum registro corresponde aos filtros.';
  if (!r.query.groups.length) return 'A consulta retornou '+number(r.rows[0].value)+' '+titleFor(r.query).toLocaleLowerCase('pt-BR')+'.';
  const max = r.rows.reduce((a,b)=>a.value>=b.value?a:b);
  const min = r.rows.reduce((a,b)=>a.value<=b.value?a:b);
  const prefix = r.truncated ? 'Entre os grupos exibidos, ' : '';
  let text = prefix + (max.value===min.value ? 'todos os grupos têm '+number(max.value)+'.' : 'o maior valor é '+rowLabel(r,max)+' ('+number(max.value)+'); o menor é '+rowLabel(r,min)+' ('+number(min.value)+').');
  if (!r.truncated && r.query.measure.operation==='COUNT_ROWS') text += ' Total dos grupos: '+number(r.rows.reduce((a,b)=>a+b.value,0))+'.';
  if (!r.truncated && r.query.groups.length===1 && r.query.groups[0].grain==='YEAR' && r.rows.length>1 && r.rows.every(x=>x.groups[0]!==null)) {
    const first=r.rows[0], last=r.rows[r.rows.length-1];
    if (first.value>0) text+=' Variação entre '+first.groups[0]+' e '+last.groups[0]+': '+new Intl.NumberFormat('pt-BR',{style:'percent',maximumFractionDigits:1,signDisplay:'exceptZero'}).format((last.value-first.value)/first.value)+'.';
  }
  return text.charAt(0).toUpperCase()+text.slice(1);
}
export function csv(r:MoodleResult):string {
  const cell=(v:string|number)=>{let s=String(v); if(typeof v==='string' && /^[\s]*[=+\-@\t\r]/.test(s)) s="'"+s; return '"'+s.replaceAll('"','""')+'"';};
  return '\uFEFF'+[[...r.query.groups.map(groupLabel),titleFor(r.query)],...r.rows.map(row=>[...row.groups.map((v,i)=>displayValue(r.query.groups[i].field,v)),row.value])].map(row=>row.map(cell).join(';')).join('\r\n');
}
