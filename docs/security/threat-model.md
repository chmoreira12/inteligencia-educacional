# Segurança e modelo de ameaças

O protótipo é genérico e usa somente dados fictícios. Não enviar dados, esquemas privados, nomes, credenciais, endereços, dumps, logs ou configurações institucionais ao GitHub ou CI externo. Repositório privado não substitui autorização institucional. Não há autorização de implantação.

## Limites de confiança
Usuário, prompts, conteúdo Moodle, metadados textuais e saída do modelo são entradas não confiáveis. O backend é responsável pela autorização; o agente não concede privilégios. Inferência restrita ao endpoint local configurado, sem fallback na nuvem, com bloqueio de egress em produção.

## SQL e autorização
- Fonte analítica com papel restrito a views/tabelas e colunas aprovadas; sem credencial do banco operacional.
- Somente leitura no banco, transação de leitura, bloqueio de DDL/DML, procedimentos, funções perigosas, múltiplas instruções e catálogos não autorizados. Parser não é fronteira suficiente.
- Escopo de linha aplicado por mecanismo confiável no banco (views/RLS ou equivalente conforme dialeto), nunca apenas filtro sugerido pelo LLM. Menor privilégio e falha fechada.
- Parâmetros vinculados, limite de linhas e bytes, timeout de execução, orçamento de concorrência e custo; evitar consultas pesadas. Truncamento explícito.
- Exportações, caches e conversas isolados por identidade e autorização atual; acesso reavaliado no download.
- Nenhum dado sensível em prompt ou logs sem necessidade, autorização e política de retenção. Evitar vazamento por erros e pequenas agregações quando relevante.

## Ameaças a testar
Prompt injection direto/indireto; exfiltração via consultas, joins, subconsultas e funções; acesso horizontal a sessões; alteração de escopo; SQL injection; XSS e fórmula em CSV/XLSX; negação de serviço; falsificação de métricas; dados obsoletos; dependências comprometidas.

## Operação
Autenticação e autorização antes de habilitar dados reais. Gestão de segredos fora do Git, TLS, egress restrito, revisão de dependências, backups e auditoria minimizada. Avaliar requisitos legais e institucionais com responsáveis autorizados. Sem decisão automatizada de alto impacto sobre alunos no MVP.
