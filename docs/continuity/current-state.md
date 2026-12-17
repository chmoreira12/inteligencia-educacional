# Checkpoint — Relatórios múltiplos e refinamento direcionado
Data: 2026-12-17. Branch: main.
Último commit de implementação/testes: a5771d420a0d496f8ddabd7d584505911cf7decf (test(reports): cover HTTP batch contract and local model evaluation).

## Estado atual
- Requisitos, arquitetura (ADR-001 a ADR-007), segurança, roadmap e AGENTS.md.
- Backend Java 21/Spring Boot 4.0.10/Spring AI 2.0.3; ModelPort e OllamaModelAdapter opt-in, Qwen3 4B candidato.
- Harness: AgentRegistry, AgentExecutor síncrono, AgentTool, ToolRegistry, ToolSession com allowlist, tipos e orçamento. ReportsService usa ToolRegistry/ToolSession e uma inferência concorrente; integração direta ao AgentExecutor, timeout garantido, auditoria e autenticação pendentes.
- Catálogo/fixture em memória: 216 matrículas, 162 conclusões, taxa 75%; 3 anos, cursos e unidades sintéticos. ReportQuery tipado com métricas, dimensões e filtros. Não é Moodle/JDBC nem Text-to-SQL arbitrário.
- API demo catalog/report/chat; perfil demo local, sem autenticação; chat requer local-ai.
- Nova experiência aprovada: home Inteligência Educacional com card Agente de Relatórios; rota por fragmento #/relatorios, botão Nova análise, retorno à central; sessão em memória do componente preservada na navegação. Campo de chat sticky abaixo e resultados anteriores mantidos acima; sem formulário obrigatório.
- Cada resposta pode ter até quatro ReportResultComponent, barras/linhas/setores, indicadores calculados, insight determinístico de maior valor quando único, tabela, filtros, fonte e CSV. Taxa consolidada ponderada pelo denominador; sem setores para taxas. PDF/XLSX pendentes.
- ChatContext inclui ReportQuery validada da análise em foco, prompt relevante e tipo de gráfico; backend valida contexto e plano, chart enum, orienta modelo a preservar filtros não alterados. Contexto não concede autorização; sem memória persistente, sem histórico completo no modelo. Nova análise e recarga limpam sessão. Primeira solicitação com Qwen3 4B aprovada manualmente no contrato anterior; novo contrato de múltiplos relatórios e refinamento direcionado ainda não avaliado com o modelo real.
- Angular 21.2.0, ECharts 6.0.0, TypeScript 5.9.3, Node 22, lockfile e npm ci. Testes de navegação, contexto, preservação de resultados, CSV e cálculo ponderado.

## Evidência de execução local — 2026-12-17
- Usuário instalou e executou o Ollama com Qwen3 4B em Linux, CPU-only (aviso de ausência de GPU compatível). Teste informado pelo usuário: free -h total 7,1 GiB, usada 5,6 GiB, disponível 1,5 GiB, swap 2,2 GiB de 8 GiB. ollama ps: Qwen3 4B 2,9 GB, 100% CPU, contexto 2048. Tempo manual aproximado de 11 segundos para um relatório. Medição pontual, sem benchmark ou garantia de produção.
- POST /api/demo/report com ENROLLMENTS/YEAR retornou a fixture esperada: 54, 72 e 90 matrículas por ano; 216 total, 162 conclusões, taxa 75%.
- Primeiro pedido de relatório pelo chatbot falhou explicitamente (erro genérico de consulta/validação). Após reiniciar backend com SPRING_AI_OLLAMA_CHAT_FORMAT=json, o pedido "Compare as matrículas por ano" obteve o gráfico e os KPIs corretos, confirmados por captura do navegador enviada pelo usuário. Houve alteração de formulação do prompt; causa específica da falha inicial não foi isolada. Não afirmar que todo prompt funcionará.
- Configuração `spring.ai.ollama.chat.format: json` incorporada ao perfil local-ai; validação estrita de plano permanece. Thinking continua desativado. Dois modos (rápido e aprofundado) foram discutidos, mas não implementados.
- LocalOllamaSmokeTest verifica o fluxo real simples, múltiplo, refinamento e solicitação fora do catálogo; precisa ser executado localmente (opt-in). A validação manual anterior não equivale à execução automatizada desse teste.
- Node.js 24/npm 11 usado no teste do usuário, com alertas de engine, scripts de instalação e npm audit (38 achados informados). CI padronizado em Node 22; investigar dependências e scripts e classificar os achados antes de produção. Não executar audit fix --force.
- Próximo passo: avaliar outros pedidos, refinamentos e medir hardware/latência. O diagnóstico de falhas por etapas foi implementado neste lote, sem registrar prompt, resposta do modelo ou dados sensíveis.

## Incremento atual
- 7582d478580f34b8e4a3ad62e851ef401f1110d4: plano em lista de até quatro itens, validação integral antes da execução, sessão única com orçamento e allowlist, resultados em ordem; API reports[] e campos legados do primeiro item. Sem SQL ou execução paralela. Saída máxima 512 tokens, contexto 2048, Thinking desabilitado.
- adbe3e690aba3f7592e46dfe9495b90faea8d6ce: página renderiza todos os resultados, gráficos independentes, foco inicial no último e opção Refinar esta análise. O contexto do foco anterior pode ser selecionado no histórico; cada CSV permanece por relatório.
- c20d403ee8dd079bbd15f4f4cc7ca6b7965e6749: diagnóstico seguro por estágio, tempo em ms e mensagens distintas. Não loga texto do prompt, resposta bruta, mensagem de exceção ou dados. Teste com marcadores sintéticos.
- a5771d420a0d496f8ddabd7d584505911cf7decf: teste HTTP de serialização do lote e smoke opt-in com Qwen real (simples, dois relatórios, refinamento e pedido fora do catálogo). Não executado localmente neste lote.
- Teste manual anterior com múltiplos pedidos em uma única mensagem retornou apenas a taxa de conclusão por curso (Alfa 71,43%, Beta 75%, Gama 77,78%). Motivou o plano em lote; não comprova refinamentos reais.
- Usuário pretende preparar futuramente um Moodle em servidor separado para homologação. Guia genérico em docs/development/moodle-homologation.md. Não conectar antes dos requisitos de segurança e autorização; sem detalhes institucionais públicos.

## Evidências de CI
- CI #14 no HEAD anterior 928d199e3dc430a5599e2621df36130dc7981907: success, run 50049388779.
- CI #15 no refinamento backend 7676fc5b317b9de326189fa2f64df5c78915f4eb: success, run 50052192947.
- CI #16 no commit intermediário 4a82f41dc4b2d9ef8b1c70ed66981ba4b26e76bb: failure frontend por referência a ReportResultComponent antes de sua criação. Resolvido no commit 07ba1d1dc3706894f571bb5c0e8e461fd2cf1bf9; CI #17 success, run 50052587551. Evitar dependências não presentes em futuros commits.
- CI #18 no SHA 348fdaa390a881e86c1616332597a0f33de890ed: completed/success, run 50052730871, backend e frontend aprovados. https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50052730871
- CI #19 no SHA ee3be90054db4a38cac23bea8507f980b1d9392f: completed/success, run 50053119680.
- CI #20 no SHA a4a9bb2a5f9371e7951437b03f6c43661c0849e0: completed/success (backend e frontend aprovados), run 50181070266. https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50181070266
- CI #21 no SHA 5b070703b690037c375bdfa536552519ae77f46a: completed/success, run 50181231324.
- CI #22 no SHA 7582d478580f34b8e4a3ad62e851ef401f1110d4: completed/success, run 50182992759.
- CI #23 no SHA adbe3e690aba3f7592e46dfe9495b90faea8d6ce: completed/success, run 50183176630.
- CI #24 no SHA c20d403ee8dd079bbd15f4f4cc7ca6b7965e6749: completed/success, run 50183327400.
- CI #25 no SHA a5771d420a0d496f8ddabd7d584505911cf7decf: completed/success, run 50183442469. https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50183442469
- Smoke Ollama real continua ignorado por padrão no CI. Sem E2E automatizado, benchmark RAM, avaliação sistemática de precisão real ou integração Moodle. Commit documental posterior aciona CI próprio; confirmar HEAD.

## Próximos incrementos
1. Confirmar CI do HEAD, executar smoke local opt-in, testar múltiplos pedidos e foco no navegador, comparar tempos/RAM com os 11 s anteriores e conferir CSV. Investigar avisos de dependências; avaliar modos rápido/aprofundado após benchmark.
2. PostgreSQL analítico separado e fixture SQL; JDBC somente leitura, catálogo de relações, compilação de planos parametrizados, autorização/escopo, limites e timeout, testes adversariais. Expandir métricas e agrupamentos além da fixture sintética. A lista de até quatro consultas já está implementada.
3. Evoluir Harness com AgentExecutor tipado, ciclo de execução, timeout, auditoria, identidade, memória persistente isolada e revalidação de autorização.
4. Exportações PDF/XLSX, análises narrativas fundamentadas, refinamento mais amplo, histórico persistente e E2E. Somente depois conectar Moodle real com autorização e revisão de segurança.
5. RAG vetorial, Kafka/Redis/Kubernetes somente se necessário.

## Limites
Repositório público: exclusivamente protótipo genérico sintético. Sem dados, esquemas privados ou credenciais institucionais. Não publicar demo na rede. Hardware, SGBD, versão/plugins Moodle, regras dos indicadores e autenticação institucional desconhecidos. Meta de 8 GB experimental. Sem APIs pagas. Não alegar cobertura de todo Moodle nem precisão de modelo sem testes reais. Hash navigation provisória; sem dependência nova neste lote.

## Execução
Backend: `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=demo`. Frontend: `cd frontend && npm ci && npm start`. Acesse http://127.0.0.1:4200 e clique Agente de Relatórios. Sem IA, Ver exemplo. Com Ollama e qwen3:4b, reinicie backend com perfis demo,local-ai. Consulte docs/development/local-setup.md. CI: mvn verify; npm ci/build/test.
