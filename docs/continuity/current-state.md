# Checkpoint — Primeira vertical de relatórios sintéticos
Data: 2026-12-17. Branch: main.
Último commit de implementação: d7078faa3fd146c79d8346f15651d7f4d5b920ad (feat(dashboard): display computed educational indicators and report filters).

## Concluído
- Documentação, roadmap, segurança, AGENTS.md; Java 21, Spring Boot 4.0.10, Spring AI 2.0.3 e ModelPort/OllamaModelAdapter opcional.
- Harness Java: AgentRegistry, AgentExecutor síncrono e limitado, AgentTool, ToolRegistry e ToolSession com allowlist confiável, contrato tipado e orçamento atômico de chamadas.
- Catálogo sintético v1: 216 matrículas, 162 conclusões, taxa 75%, três anos/cursos/unidades; ReportQuery permite composição de métricas, dimensões e filtros; SyntheticAnalytics em memória (sem SQL ou Moodle), ReportData com definição e fonte.
- ReportPlanner usa saída JSON estrita do modelo, rejeita plano inválido e não fabrica números. ReportsService executa ferramenta autorizada e aceita uma inferência simultânea; ainda não usa AgentRegistry/AgentExecutor diretamente. Sem timeout garantido, auditoria, contexto ou persistência.
- API GET /api/demo/catalog (inclui KPIs), POST /api/demo/report e POST /api/demo/chat, somente perfil demo; chatbot requer também local-ai. Loopback padrão; sem autenticação, dados exclusivamente sintéticos, não expor em rede.
- Angular 21.2.0, Node 22, TypeScript 5.9.3, SCSS, ECharts 6.0.0, Vitest; dashboard responsivo, formulário de relatório, barras/linhas/setores (setores indisponíveis para taxas), tabela, filtros e evidências. Chat usa endpoint real quando habilitado; histórico somente visual, sem memória semântica. Sem exportação ou gráficos escolhidos automaticamente pelo modelo. Lockfile npm versionado e npm ci no pipeline.
- Guia atualizado: docs/development/local-setup.md; arquitetura ADR-005; catálogo: docs/architecture/synthetic-catalog.md.

## Evidências de validação
- CI #3 no checkpoint anterior 77c61db0d099b2ac16bddc3a00f566fc18234659: completed/success (run 50046858294).
- CI #5: Angular inicial compilou e testou; run 50047536249, job frontend 154285345644. Lockfile gerado nessa execução, recuperado dos logs públicos de bootstrap com validação CRC e dependências, versionado; etapa temporária removida.
- CI #11, SHA 94301ad9c53ddc6718bbaa65d027d8722382115e, run 50048674137: backend e build frontend passaram, teste Angular falhou por TS2571 (opções ECharts unknown). Corrigido no commit 24312af1302f216b9c2d984d84c3317158f7be69; CI #12 run 50048869146 completed/success.
- CI #13, SHA d7078faa3fd146c79d8346f15651d7f4d5b920ad, run 50048987652: completed/success; backend Maven verify: 19 registrados, 18 aprovados e 1 smoke Ollama ignorado, zero falhas/erros. Frontend npm ci, build e 2 arquivos de testes aprovados (3 casos definidos). https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50048987652
- Não executamos Ollama real, benchmark de RAM, navegador E2E nem conexão com Moodle. Testes de frontend são unitários, não validação visual. Último commit de checkpoint é documental e aciona novo CI; conferir HEAD e workflow antes de continuar.

## Próximos incrementos
1. Confirmar CI de HEAD; usuário testa localmente conforme guia, com e sem IA. Registrar benchmark e precisão do Qwen3 4B usando perguntas de referência. Se falhar, investigar logs e ajustar sem alucinar.
2. Fonte analítica PostgreSQL separada, fixture sintética em SQL, JDBC com credenciais de leitura, catálogo de relações e metadados autorizados. Compilar planos tipados em consultas parametrizadas; validar escopo, limites, timeout e impedir SQL arbitrário. Expandir métricas/dimensões e testes adversariais.
3. Integrar execução dos relatórios ao núcleo AgentRegistry/AgentExecutor de maneira tipada, ciclo de execução, autorização, timeout, auditoria, contexto e isolamento. Identidade institucional ainda desconhecida.
4. Exportações CSV/XLSX/PDF e melhorias de UI (seleção automática de gráficos, refinamento conversacional, E2E); persistência PostgreSQL, autenticação e SSE conforme dependências.
5. Somente após autorização e levantamento do Moodle real, implementar adaptador/dialeto e ampliar catálogo. RAG vetorial e serviços adicionais apenas se necessário.

## Decisões e bloqueios
Repositório público observado no início; só protótipo sintético. Não incluir dados ou configurações institucionais. Hardware, SGBD, plugins, regras dos indicadores e identidade institucional desconhecidos. Sem acesso ao Moodle, sem APIs pagas, sem garantia de 8 GB ou cobertura irrestrita. Não publicar demo na rede. Não confundir allowlist de ferramentas com controle de acesso por usuário. Dependências fixadas para reprodução; revisão de segurança antes do piloto.

## Comandos
Backend: `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=demo`. Frontend: `cd frontend && npm ci && npm start`. Acesse http://127.0.0.1:4200. Para chatbot real, Ollama local com qwen3:4b e backend com perfis demo,local-ai. Veja guia local. CI: mvn verify e npm ci/build/test.
