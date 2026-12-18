# Arquitetura proposta

## ADR-001 — Monólito modular
Status: aceito para protótipo. Java 21, Maven, Spring Boot, Angular/TypeScript/SCSS; módulos por domínio. Evitar infraestrutura distribuída precoce. PostgreSQL para dados próprios, JDBC para fonte analítica Moodle. Integração local via Spring AI/Ollama, Qwen3 4B quantizado como candidato, ECharts, Apache POI e PDFBox. Versões concretas verificadas na implementação. RAG vetorial, Kafka, Redis, Kubernetes e MCP adiados. Não carregar múltiplos modelos simultaneamente por padrão.

```mermaid
flowchart TD
  U[Usuário] --> UI[Angular: dashboard e chatbot]
  UI --> API[Spring Boot REST e SSE]
  API --> AUTH[Autorização]
  AUTH --> H[Harness Core]
  H --> A[Reports Agent]
  A --> M[Model Port]
  M --> O[Ollama local]
  A --> C[Catálogo autorizado]
  A --> G[SQL Guard e executor]
  G --> D[(Base analítica Moodle)]
  A --> R[Report e Chart Engine]
  H --> P[(PostgreSQL da aplicação)]
  R --> API
```

## Fronteiras
- harness: contratos de agente, execução, registro, orçamento, contexto e ferramentas; sem dependência de Moodle, Spring AI ou Angular.
- model: porta para inferência e adaptador local; configuração de modelo e contexto; sem credencial de banco.
- catalog: metadados e semântica autorizados; busca lexical inicialmente; RAG posterior.
- analytics: fonte JDBC separada, política de acesso, planejamento, validação e execução de leitura.
- reports: agente, resultados tipados, evidência, gráficos e exportação.
- dashboard: indicadores conhecidos e definidos, independentemente da IA.
- identity/audit: autorização, identidade e trilha de execução.
- frontend: renderização de dados e estados; não executa SQL ou código produzido pelo modelo.

## ADR-002 — IA interpreta; aplicação calcula
O modelo recebe apenas contexto autorizado e necessário; emite plano estruturado. Java valida esquema, filtros, escopo e orçamento. O SQL é produzido ou proposto dinamicamente e tratado como entrada não confiável. Banco calcula agregações; Java verifica resultados e renderiza exportações. Gráficos referenciam colunas reais. Ambiguidade gera esclarecimento; falha gera estado explícito. Não enviar tabelas inteiras ao modelo.

## ADR-003 — Fontes separadas
Banco próprio armazena sessões, tarefas e auditoria. Base analítica separada, sincronizada por processo autorizado, nunca credenciais de escrita do Moodle. Catálogo versionado por esquema/dialeto, com glossário de indicadores. Não prometer cobertura de dados não disponíveis, arquivos ou plugins não mapeados.

## ADR-004 — Economia de recursos
Fila limitada, uma inferência concorrente inicial, contexto limitado e timeout, limite de chamadas a ferramentas, streaming de exportações, paginação. Modelo configurável, sem fallback externo. Benchmark antes da produção. Não adicionar serviços somente por valor de portfólio.

## Fluxo de execução
Receber solicitação autenticada → carregar contexto autorizado → selecionar agente → consultar catálogo → elaborar plano → validar e executar leitura → validar resultado → formatar tabela/gráfico/exportação → entregar e auditar. Estados propostos: QUEUED, RUNNING, SUCCEEDED, FAILED, CANCELLED, NEEDS_CLARIFICATION. Limites devem ser aplicados fora do modelo. Retries somente seguros e limitados.

## Implantação
Desenvolvimento com dados sintéticos, serviços locais e CI sem dados reais. Produção exige rede interna, TLS, identidade institucional, backup, capacidade medida e revisão de segurança. O modelo não deve ter acesso de rede livre. Logs e backups têm política de retenção própria.

## ADR-005 — Primeira vertical com plano tipado e fixture
Status: implementado no protótipo. O ReportsService utiliza ToolRegistry e ToolSession, sem SQL livre. ReportPlanner interpreta texto e aceita apenas um JSON estrito com métrica, dimensão e filtros do catálogo sintético, ou solicitação de esclarecimento. SyntheticAnalytics calcula resultados determinísticos em memória; ECharts renderiza valores retornados pela API. O painel fornece também formulário sem IA e KPIs calculados. Uma inferência simultânea por instância do serviço. O perfil demo, sem autenticação e destinado exclusivamente a dados fictícios, habilita /api/demo/* e escuta em loopback por padrão. Não publicar esse perfil em rede nem associá-lo a dados reais. O serviço ainda não utiliza AgentExecutor/AgentRegistry diretamente, não possui persistência, histórico semântico, timeout garantido ou autorização de usuário. Estes são incrementos futuros. O plano tipado será expandido para um catálogo de dados autorizado e compilação SQL segura; não é uma decisão de limitar o produto a relatórios fixos.

## ADR-006 — Central de agentes e resultados conversacionais
Status: implementado na demonstração. AppComponent é a central; página de relatórios acessível pelo fragmento #/relatorios, sem adicionar dependência Angular Router neste incremento. A sessão em memória do componente permanece enquanto se navega entre central e agente; recarregar o navegador limpa os dados. Cada resposta tem seu próprio ReportResultComponent, gráfico, tabela, indicadores e insight determinístico. O compositor fica fixado por sticky na parte inferior; nova análise limpa o contexto. O cliente envia contexto limitado da última consulta validada, último prompt relevante (até 1000 caracteres) e gráfico anterior ao endpoint chat. ReportPlanner instrui preservar filtros não modificados e valida esquema da resposta; chart é enum e setores não são usados para taxas. O contexto recebido do cliente é não confiável, não é identidade nem autorização; antes de produção, migrar para sessão persistente e isolada no servidor. A interpretação real de refinamentos pelo modelo ainda não foi avaliada; não há garantia de compreensão de todo histórico. O ADR-007 evolui o contrato de uma consulta por resposta. CSV é gerado dos resultados exibidos, com proteção inicial contra fórmulas em células textuais. PDF/XLSX, análise narrativa mais abrangente e exportação institucional permanecem pendentes.


## ADR-007 — Planos com múltiplos relatórios e foco explícito
Status: implementado no protótipo sintético, pendente de validação real do modelo. Um plano REPORT pode conter uma lista ordenada com até quatro itens (query tipada e chart); CLARIFY exige lista vazia. O formato antigo de um relatório continua aceito por compatibilidade; misturar os dois formatos é inválido. O limite é imposto em Java e o lote inteiro é desserializado e validado antes das consultas. Uma única ToolSession por lote, com allowlist e orçamento de quatro chamadas; a execução é sequencial, sem paralelismo adicional de inferência. Não retornar resultados parciais se algum item falhar. A API inclui reports[] (resultado calculado e gráfico de cada item) e mantém os campos report/chart do primeiro item por compatibilidade. O frontend agrupa os resultados em uma resposta, permite seleção da análise em foco e usa como contexto a consulta tipada, prompt e gráfico desse resultado; o último item é o foco inicial. Cada gráfico e CSV é independente. A seleção é apenas contexto e nunca autorização. O limite de saída local passa de 256 para 512 tokens, mantendo contexto 2048 e Thinking desabilitado; medir RAM e latência novamente. Não garante que o modelo capture cada intenção do usuário. Uma inferência por vez e sem SQL livre. Logs estruturados por estágio (MODEL, PLAN, QUERY), tipo de exceção e tempo total em milissegundos sem prompts, respostas brutas, mensagens de exceção ou dados dos relatórios; não substitui auditoria nem timeout garantido.


## ADR-008 — Alvo MySQL/Moodle 4.5 e consulta por catálogo
Status: implementado primeiro conector exclusivamente sintético, pendente de validação com Qwen real. Decisão: a fonte Moodle-alvo utiliza MySQL e a linha 4.5 de esquema core, sem dependência inicial de tabelas de plugins próprios; versões exatas e prefixo reais pendentes de confirmação. PostgreSQL permanece candidato somente para dados próprios da aplicação. O contrato não assume que matrícula é aluno, conclusão é aprovação ou ausência de conclusão é evasão.
- `infra/mysql/fixture.sql` utiliza um subconjunto de colunas e relações do `lib/db/install.xml` público de MOODLE_405_STABLE, sem copiar dados ou esquema privado. Não é instalação completa do Moodle, e não serve para restaurar produção. Perfil `moodle-fixture` exclusivo (não combinar com demo), loopback em localhost, banco `moodle_fixture` na porta 3307, credencial fictícia com SELECT limitado por coluna. Driver JDBC Connector/J gerenciado pelo BOM Spring Boot; sem inicialização automática de uma fonte real. A conexão fixa impede configuração remota neste incremento. Desabilitar TLS e permitir recuperação de chave no cliente são opções exclusivas do fixture local, inadmissíveis para piloto.
- `MoodleSchemaExplorer` consulta INFORMATION_SCHEMA para confirmar colunas e tipos esperados e falha se incompatíveis; a lista de tabelas, campos e relações é selecionada por código confiável. Não devolve campos extras, senhas, nomes de usuários ou metadados arbitrários. Relações autorizadas derivam do esquema público, não são inferidas automaticamente de dados privados.
- `MoodleQueryCompiler` recebe plano tipado: tabela raiz, COUNT_ROWS ou COUNT_DISTINCT, até 2 dimensões (ano UTC de epoch ou campo aprovado), até 6 filtros, limite 1–100. Faz LEFT JOIN dirigido somente muitos-para-um com chave conhecida, sem multiplicação reversa da raiz; valores vinculados em PreparedStatement. Identificadores e operadores são enums confiáveis; nenhum SQL do modelo é executado. Identificadores de pessoa não podem agrupar nem filtrar; contagem distinta permitida. Ordenação por grupos e leitura de uma linha extra para informar truncamento. Hint MAX_EXECUTION_TIME(3000), timeout JDBC 3 s e connect/socket timeouts. Não garantem deadline completo do agente; controle de custo/autorização de linha e auditoria continuam pendentes.
- `MoodleCatalogTool` e `MoodleQueryTool` são ferramentas do harness, com allowlist e orçamento. A API GET catalog e POST query não precisam de modelo; POST chat usa ModelPort, catálogo compacto, validação de JSON estrita e orçamento de duas chamadas (catálogo, uma consulta). Uma solicitação por vez nesse perfil. Resposta traz plano executado, fonte, grupos, valor e truncamento; sem dados de linha individuais. É um contrato experimental separado da UI atual. Não são implementados ainda taxa de conclusão, notas, participação por papel, múltiplas consultas ou investigação iterativa no MySQL, gráficos desta fonte, refinamento, conexão remota, autorização por usuário ou instalação completa Moodle.
- Referências públicas: https://github.com/moodle/moodle/blob/MOODLE_405_STABLE/lib/db/install.xml ; https://moodledev.io/docs/4.5/apis/subsystems/enrol ; https://dev.mysql.com/doc/refman/8.4/en/optimizer-hints.html .
