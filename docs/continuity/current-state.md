# Checkpoint — Fundação e adaptador de IA
Data: 2026-12-17. Branch: main.
Último commit de implementação: 156ec4f5c64c93b3d1116de9d687846bd3ff2482 (feat(ai): integrate opt-in local Ollama model adapter).

## Concluído
- Requisitos, roadmap, arquitetura, segurança, avaliação e AGENTS.md.
- Backend Java 21, Spring Boot 4.0.10, Maven, Actuator /health. Bind padrão em loopback.
- Harness Java puro: Agent, AgentRequest, AgentResult, AgentRegistry, AgentExecutor com semáforo, proteção de falha e testes de concorrência. Execução síncrona, sem API exposta. Ainda não é um Harness completo: sem fila persistente, timeout, auditoria, ferramentas, autorização ou contexto conversacional.
- Spring AI 2.0.3, ModelPort e OllamaModelAdapter com perfil local-ai, Qwen3 4B, contexto 2048, saída 256; perfil padrão desabilita chat/embeddings. Testes mock e smoke opcional. Sem fallback externo configurado. Bloqueio de egress e validação de configuração são necessários em produção.
- Workflow CI Maven verify.
- Guia local: docs/development/local-setup.md.

## Evidências de validação
- CI #1, SHA 54ec5a871b5e930452fe9f96286e2bf3eb330464, run 50046258250: completed/success. https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50046258250
- CI #2, SHA 156ec4f5c64c93b3d1116de9d687846bd3ff2482, run 50046597105: success; job backend consultado completed/success. https://github.com/chmoreira12/inteligencia-educacional/actions/runs/50046597105
- Não foi executada inferência real local, não houve benchmark de RAM, não foi conectado Moodle. Smoke real condicional, desabilitado no CI padrão.
- Commit de checkpoint pode acionar novo CI; consultar HEAD real e runs antes de continuar.

## Próximos incrementos
1. Confirmar CI do HEAD e testar inferência real local com dados sintéticos; registrar hardware, latência e RAM.
2. Criar frontend Angular com nome Inteligência Educacional, build e testes CI; dashboard e chat inicialmente com estado vazio claramente identificado.
3. Completar Harness (contratos de ferramentas, autorização, timeout, orçamento, contexto, auditoria) e catálogo de dados sintético.
4. Implementar fonte analítica de leitura separada e Reports Agent com plano estruturado e validação, testes de segurança; vertical chatbot → consulta → gráfico e tabela → exportação.
5. Integrar PostgreSQL, persistência e histórico, autenticação e demais requisitos do roadmap conforme dependências.

## Decisões e bloqueios
Repositório público verificado no início; manter apenas protótipo genérico sintético. Não incluir dados, configurações, endereços, nomes ou metadados privados. Autorização institucional, SGBD/versão/plugins do Moodle, semântica dos indicadores e capacidade computacional são desconhecidos. Meta 8 GB experimental. Não afirmar cobertura irrestrita de relatórios. Não adicionar Kafka, Redis, Kubernetes ou RAG vetorial por enquanto.

## Comandos
`cd backend && mvn verify`; `mvn spring-boot:run`; `curl http://127.0.0.1:8080/actuator/health`; com Ollama local e modelo instalado, `RUN_LOCAL_AI_TEST=true mvn -Dtest=LocalOllamaSmokeTest test`. Consulte guia local.
