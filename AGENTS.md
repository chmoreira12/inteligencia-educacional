# Instruções permanentes para agentes de desenvolvimento

## Antes de qualquer alteração
1. Confirme o repositório chmoreira12/inteligencia-educacional, branch alvo e permissões. Consulte HEAD real, árvore, código, commits recentes, PRs relevantes e GitHub Actions (runs, jobs e logs de falhas).
2. Leia README.md, docs/product/requirements.md, docs/architecture/overview.md, docs/security/threat-model.md, docs/quality/test-strategy.md, docs/product/roadmap.md e docs/continuity/current-state.md. Se divergirem do código ou CI, verifique evidências e corrija o checkpoint; não invente estado.
3. Recupere a próxima tarefa do checkpoint. Não dependa de histórico de chat; o repositório e as evidências são fonte de verdade. Decisões novas devem ser registradas.
4. Trabalhe no maior lote coerente e seguro que a interação permitir; não interrompa artificialmente por commit. Não prometa execução futura nem resultados não verificados.

## Engenharia
- Interface Inteligência Educacional, comunicação e documentação pt-BR; código, nomes de classes e commits em inglês.
- Conventional Commits granulares por domínio, incluindo testes correspondentes. Sem squash, force push, reescrita de histórico ou mudanças não relacionadas. Verifique HEAD antes de escrever; não sobrescreva trabalho concorrente. Se proteção exigir PR, use merge que preserve commits.
- Monólito modular, Java 21, Spring Boot, Angular, Maven, IA local. Sem Kafka/Redis/Kubernetes inicialmente. Não escolher novas dependências sem justificativa e checagem de compatibilidade.
- Sem APIs pagas, sem fallback externo, dados exclusivamente sintéticos no repositório e CI. Não conectar a sistemas reais sem aprovação. Meta 8 GB experimental.
- Segurança não delegada ao LLM; não executar SQL arbitrário, scripts, HTML ou código do modelo. Respeite a política de dados e limites de ferramentas.
- Cada incremento inclui testes pertinentes. Valide CI pelo SHA exato, leia logs se falhar, corrija em commit separado. Não declarar sucesso com execução pendente, ausente ou cancelada. Não habilitar cobrança ou alterar visibilidade/permissões sem autorização.

## Encerramento de cada lote
Atualize docs/continuity/current-state.md: marco/commit de implementação, arquivos, funcionalidades concluídas e pendentes, decisões, resultados efetivos dos testes com SHA/run, bloqueios, comandos e próximo incremento. Não tente registrar SHA do próprio commit de checkpoint; use SHA anterior de implementação. Se CI estiver pendente, declare isso e instrua o próximo agente a consultar o HEAD. Informe ao usuário links de commits, CI, limites e decisões assumidas.
