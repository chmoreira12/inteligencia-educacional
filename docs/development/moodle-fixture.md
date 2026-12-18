# Conector MySQL — laboratório de esquema Moodle 4.5

O laboratório usa seis tabelas core do Moodle (prefixo mdl_) em um subconjunto fiel de colunas de `MOODLE_405_STABLE/lib/db/install.xml`. Não instala PHP/Moodle nem importa banco real. O prefixo e a porta são fixos no laboratório. Não substituir os registros sintéticos por dados reais. Mantém o protótipo Angular em memória intacto.

## Rodar em ambiente local
Na raiz do repositório, com Docker e Compose:
```bash
git pull --ff-only origin main
docker compose -f compose.moodle-fixture.yml up -d --wait
```
MySQL local na porta 3307, host 127.0.0.1. As credenciais são fictícias e fixas apenas para este laboratório, sem uso institucional. Pare o backend anterior antes de iniciar. Para economizar memória, pode parar também o frontend enquanto testa via curl.
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=moodle-fixture
```

Descobrir as tabelas autorizadas e respectivas colunas:
```bash
curl -sS http://127.0.0.1:8080/api/moodle-fixture/catalog
```

Consultar registros de matrícula por ano, sem modelo:
```bash
curl -sS http://127.0.0.1:8080/api/moodle-fixture/query \
  -H 'Content-Type: application/json' \
  -d '{"root":"ENROLMENT","measure":{"operation":"COUNT_ROWS"},"groups":[{"field":"ENROLMENT_CREATED","grain":"YEAR"}],"filters":[],"limit":50}'
```
Resultado esperado 2024: 3; 2025: 2; 2026: 2. São registros por método de matrícula, não alunos únicos nem necessariamente matrículas ativas. Uma conta possui mais de um registro no mesmo curso para testar duplicidade. Outros exemplos de planos:

- Participantes distintos por curso: root ENROLMENT, measure COUNT_DISTINCT field ENROLMENT_USER, group COURSE_NAME RAW. Retorna 2 por curso.
- Conclusões efetivas por categoria: root COMPLETION, COUNT_ROWS, group CATEGORY_NAME RAW, filtro COMPLETION_COMPLETED RAW GT "0". Retorna 3 para Categoria Alfa.
- Agrupar YEAR somente em campo epoch; zero e NULL são desconhecidos. Ano calculado em UTC, sujeito a ajuste semântico local antes da produção.
- COUNT_ROWS conta registros da raiz; COUNT_DISTINCT conta valores distintos do campo escolhido. Não interpretar automaticamente conta como aluno, conclusão como aprovação, ou nomes de curso iguais como cursos distintos. Não há taxas ou média neste incremento.

## Testar IA local
Pare o backend do perfil anterior; Ollama e qwen3:4b devem estar em execução. Na pasta backend:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=moodle-fixture,local-ai
```
Em outro terminal:
```bash
curl -sS http://127.0.0.1:8080/api/moodle-fixture/chat \
  -H 'Content-Type: application/json' \
  -d '{"prompt":"Quantos registros de matrícula existem por ano?"}'
```
O chat experimental retorna status, plano e resultado agregado; não gera SQL livre. Espera-se SUCCEEDED e os mesmos valores da consulta direta, mas a precisão real do Qwen não foi comprovada nesse contrato. Tente também "Quantos participantes distintos por curso?" e "Quais notas individuais de alunos?" (espera-se esclarecimento para notas individuais). Um relatório por solicitação; contexto anterior, taxas, notas, papéis e frontend desta fonte ainda não integrados. Não combine os perfis demo e moodle-fixture. 

## Testes e encerramento
Com MySQL da fixture ativo e backend parado:
```bash
cd backend
RUN_MYSQL_FIXTURE_TEST=true mvn verify
```
CI executa testes JDBC reais com a fixture e LLM simulado. Não exige Ollama no CI. Testar o Qwen real manualmente acima e comparar resultados. 
Para liberar recursos, na raiz:
```bash
docker compose -f compose.moodle-fixture.yml down
```
O volume sintético é preservado. Não utilizar `down -v` em bancos que contenham dados relevantes. O laboratório não permite URL remota, e os controles de acesso/segurança de produção não existem ainda. Para piloto, consultar [guia de homologação](moodle-homologation.md).
