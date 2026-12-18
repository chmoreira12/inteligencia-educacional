# Preparação de homologação — Moodle

## Meta
Validar, quando autorizada, a integração de leitura com uma instância isolada do Moodle. O protótipo atual usa fixture sintética em memória, com conector JDBC restrito ao MySQL sintético local, sem autenticação ou autorização por usuário. Não apontar o perfil demo para dados reais e não publicar Ollama ou o demo na rede.

## Informações a levantar em ambiente aprovado
- Versão do Moodle e plugins relevantes; dialeto e versão do SGBD (por exemplo, PostgreSQL ou MariaDB/MySQL), prefixo das tabelas, volume aproximado e regras institucionais dos indicadores.
- Recursos dos servidores de aplicação, IA e base analítica: CPU, memória, disco e rede; concorrência prevista e perfis de usuários.
- Responsáveis pela autorização de uso, classificação dos dados, escopo de acesso e retenção de logs/relatórios.
- Não fornecer credenciais, dumps, esquema privado, nomes de pessoas, endereços internos ou dados reais ao GitHub, CI, chats ou serviços externos. Manter informações de implantação em documentação interna autorizada.

## Fases propostas
1. Consolidar o harness com dados exclusivamente sintéticos: precisão, refinamento, limites, observabilidade, cancelamento/timeout, avaliação adversarial e exportação.
2. Implementar uma fixture SQL em base separada, catálogo semântico autorizado e compilação de consultas parametrizadas. Usar conta de leitura com privilégios mínimos, timeout, limites de resultado e testes de escopo; não permitir SQL livre produzido pelo modelo.
3. Planejar a instalação de homologação com responsáveis autorizados. Preferir dados anonimizados/minimizados quando possível; dados reais copiados continuam sensíveis. Em uma cópia do Moodle, isolar rede e desabilitar ou redirecionar envios de e-mail, tarefas e integrações que possam afetar usuários ou sistemas reais.
4. Provisionar fonte analítica isolada da base operacional; carregar apenas dados e colunas aprovados. A aplicação não deve possuir credenciais de escrita nem acesso irrestrito às tabelas de autenticação, senhas/hashes, sessões ou dados pessoais desnecessários.
5. Antes de conectar: implementar autenticação, autorização por perfil e escopo de dados, TLS/rede restrita, bloqueio de egress do modelo, auditoria, gestão de segredos, limites, testes de carga e segurança; revisar com responsáveis. A autorização deve ser aplicada no backend e no banco, não no prompt.
6. Validar métricas conhecidas comparando relatórios com consultas revisadas pelos responsáveis; testar filtros, ausência de dados, múltiplas métricas, taxas, latência, RAM e tentativas fora do escopo.

## Topologia pretendida
- Moodle de homologação e fonte analítica de leitura restrita: ambientes separados da produção.
- Inteligência Educacional e Ollama: dentro da rede autorizada, sem API de nuvem.
- Comunicação com a fonte somente a partir do backend aprovado; não disponibilizar credenciais ao navegador ou LLM.

Nenhuma conexão, restauração de backup, alteração de rede ou implantação foi realizada. Alvo MySQL/Moodle 4.5 informado; versões exatas, prefixo e esquema efetivo ainda não confirmados. O mecanismo de leitura e consultas agregadas iniciais está implementado para uma fixture sintética. Ampliar catálogo, semântica, autorização e avaliação antes de permitir conexão de homologação.
