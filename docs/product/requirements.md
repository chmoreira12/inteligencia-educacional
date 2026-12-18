# Requisitos e escopo

## Objetivo
Dashboard de indicadores educacionais e chatbot que transforma perguntas em português em relatórios dinâmicos com tabelas, gráficos, indicadores e exportações. A primeira especialidade é Reports Agent; novos agentes devem reutilizar o Harness.

## Funcionais
- RF01 Dashboard com indicadores provenientes de fonte autorizada, com data de atualização.
- RF02 Chatbot com histórico isolado por usuário; refinamento de perguntas e filtros.
- RF03 Descoberta de tabelas, campos, relacionamentos e semântica do Moodle, inclusive plugins aprovados.
- RF04 Planejamento estruturado, geração dinâmica de consultas e execução em base analítica de leitura. Não limitar a relatórios cadastrados; limitar a dados e operações autorizados.
- RF05 Tabelas, indicadores, gráficos de barras, linhas e setores; escolha dinâmica de visualização e ajustes pelo usuário. Dados do gráfico vêm do resultado real, nunca de números inventados pelo modelo.
- RF06 Exportação XLSX, CSV e PDF; PPTX posterior. Exportações herdam escopo de autorização e limites.
- RF07 Evidências: fonte lógica, filtros, definição do indicador, atualização dos dados, avisos sobre truncamento e ausência de informação.
- RF08 Registro de agentes, ferramentas, execuções, cancelamento, fila, limites de tempo e tentativas; eventos de progresso SSE.
- RF09 Auditoria, autenticação, autorização por perfil e escopo de dados, controle de acesso ao histórico.
- RF10 Esclarecer ambiguidades ou declarar que uma solicitação não pode ser atendida; não fabricar dados.

## Não funcionais
- RNF01 Inferência local exclusivamente; sem APIs pagas ou fallback externo. Licenças verificadas por versão; infraestrutura, energia e pessoal não são gratuitos por definição.
- RNF02 Meta experimental: 8 GB RAM em Linux, CPU sem GPU; não é garantia de produção. Moodle e fonte analítica podem estar em outro servidor. Medir pico RSS, latência, concorrência, taxa de acerto.
- RNF03 Acesso de leitura restrito à fonte analítica; nenhuma escrita no Moodle.
- RNF04 Segurança por padrão, isolamento de usuários, registros sem segredos, limites de recursos.
- RNF05 Testes automatizados e CI; avaliar modelo real separadamente com dados sintéticos.
- RNF06 Interface pt-BR, responsiva, nome Inteligência Educacional. Código e commits em inglês.
- RNF07 Reprodutibilidade local e documentação atualizada por lote.

## Fora do MVP
Ações de escrita no Moodle, agentes autônomos com acesso irrestrito, decisão automática sobre alunos, Kafka, Redis, Kubernetes, microsserviços e SaaS multi-inquilino. RAG vetorial somente se necessário.

## Questões abertas
Alvo inicial MySQL e Moodle 4.5 (versões exatas e prefixo a confirmar); sem dependência inicial de tabelas de plugins próprios. Campos personalizados, regras de matrícula/conclusão/aprovação/evasão, identidade institucional, volume, concorrência, hardware, autorização de dados e hospedagem. Não assumir equivalências entre matrícula, aluno único, aprovação e conclusão. Documentar definições e denominadores antes de publicar indicadores reais.

## Experiência aprovada — 2026-12-17
A página inicial é uma central denominada Inteligência Educacional, com cards clicáveis de agentes implementados. O primeiro é Agente de Relatórios, em página própria. O chatbot é o meio principal de solicitar análises, sem exigir formulário de filtros. A análise aparece acima do compositor: indicadores, gráfico, tabela, texto explicativo, fonte e opções de download. O compositor permanece na parte inferior para refinamentos e acréscimos; cada resultado preserva a versão anterior no histórico. Nova análise limpa o contexto. Exportar após visualizar é o padrão, sem excluir solicitação direta de arquivo no futuro. CSV inicial; PDF e XLSX planejados. A memória de sessão atual é provisória; persistência e controle por usuário permanecem requisitos. Não apresentar cards de agentes inexistentes como funcionais.
