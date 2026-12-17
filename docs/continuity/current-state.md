# Checkpoint — Central de agentes e refinamento conversacional
Data: 2026-12-17. Branch: main.
Último commit de implementação: 348fdaa390a881e86c1616332597a0f33de890ed (feat(reports-ui): add computed analysis summary to each chat result).

## Estado atual
- Requisitos, arquitetura (ADR-001 a ADR-006), segurança, roadmap e AGENTS.md.
- Backend Java 21/Spring Boot 4.0.10/Spring AI 2.0.3; ModelPort e OllamaModelAdapter opt-in, Qwen3 4B candidato.
- Harness: AgentRegistry, AgentExecutor síncrono, AgentTool, ToolRegistry, ToolSession com allowlist, tipos e orçamento. ReportsService usa ToolRegistry/ToolSession e uma inferência concorrente; integração direta ao AgentExecutor, timeout garantido, auditoria e autenticação pendentes.
- Catálogo/fixture em memória: 216 matrículas, 162 conclusões, taxa 75%; 3 anos, cursos e unidades sintéticos. ReportQuery tipado com métricas, dimensões e filtros. Não é Moodle/JDBC nem Text-to-SQL arbitrário.
- API demo catalog/report/chat; perfil demo local, sem autenticação; chat requer local-ai.
- Nova experiência aprovada: home Inteligência Educacional com card Agente de Relatórios; rota por fragmento #/relatorios, botão Nova análise, retorno à central; sessão em memória do componente preservada na navegação. Campo de chat sticky abaixo e resultados anteriores mantidos acima; sem formulário obrigatório.
- Cada resposta tem ReportResultComponent, barras/linhas/setores, indicadores calculados, insight determinístico de maior valor quando único, tabela, filtros, fonte e CSV. Taxa consolidada ponderada pelo denominador; sem setores para taxas. PDF/XLSX pendentes.
- ChatContext inclui última ReportQuery validada, último prompt relevante e tipo de gráfico; backend valida contexto e plano, chart enum, orienta modelo a preservar filtros não alterados. Contexto não concede autorização; sem memória persistente, sem histórico completo no modelo. Nova análise e recarga limpam sessão. Real Qwen ainda não testado.
- Angular 21.2.0, ECharts 6.0.0, TypeScript 5.9.3, Node 22, lockfile e npm ci. Testes de navegação, contexto, preservação de resultados, CSV e cálculo ponderado.

## Evidências de CI
- CI #14 no HEAD anterior 928d199e3dc430a5599e2621df36130dc7981907: success, run 50049388779.
- CI #15 no refinamento backend 7676fc5b317b9de326189fa2f64df5c78915f4eb: success, run 50052192947.
- CI #16 no commit intermediário 4a82f41dc4b2d9ef8b1c70ed66981ba4b26e76bb: failure frontend por referência a ReportResultComponent antes de sua criação. Resolvido no commit 07ba1d1dc3706894f571bb5c0e8e461fd2cf1bf9; CI #17 success, run 50052587551. Evitar dependências não presentes em futuros commits.
- CI #18 no SHA 348fdaa390a881e86c1616332597a0f33de890ed: completed/success, run 50052730871, backend e frontend aprovados. https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50052730871
- Smoke Ollama real continua ignorado por padrão. Sem teste E2E em navegador, benchmark RAM, avaliação de precisão real ou integração Moodle. Commit documental posterior aciona CI próprio; confirmar HEAD.

## Próximos incrementos
1. Confirmar CI do HEAD e testar Qwen real local; avaliar precisão e latência de perguntas e refinamentos, com resultados esperados. Medir RAM. Confirmar UX em navegador.
2. PostgreSQL analítico separado e fixture SQL; JDBC somente leitura, catálogo de relações, compilação de planos parametrizados, autorização/escopo, limites e timeout, testes adversariais. Expandir métricas e agrupamentos e suportar consultas de múltiplas métricas.
3. Evoluir Harness com AgentExecutor tipado, ciclo de execução, timeout, auditoria, identidade, memória persistente isolada e revalidação de autorização.
4. Exportações PDF/XLSX, análises narrativas fundamentadas, refinamento mais amplo, histórico persistente e E2E. Somente depois conectar Moodle real com autorização e revisão de segurança.
5. RAG vetorial, Kafka/Redis/Kubernetes somente se necessário.

## Limites
Repositório público: exclusivamente protótipo genérico sintético. Sem dados, esquemas privados ou credenciais institucionais. Não publicar demo na rede. Hardware, SGBD, versão/plugins Moodle, regras dos indicadores e autenticação institucional desconhecidos. Meta de 8 GB experimental. Sem APIs pagas. Não alegar cobertura de todo Moodle nem precisão de modelo sem testes reais. Hash navigation provisória; sem dependência nova neste lote.

## Execução
Backend: `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=demo`. Frontend: `cd frontend && npm ci && npm start`. Acesse http://127.0.0.1:4200 e clique Agente de Relatórios. Sem IA, Ver exemplo. Com Ollama e qwen3:4b, reinicie backend com perfis demo,local-ai. Consulte docs/development/local-setup.md. CI: mvn verify; npm ci/build/test.
