# Execução local — Inteligência Educacional

Pré-requisitos: Git, Java 21, Maven 3.9+, Node.js 22 (>=22.12), npm. Ollama somente para o chatbot local. Sem necessidade de Moodle, PostgreSQL, Docker ou acesso externo a dados nesta etapa. O download inicial das dependências e dos pesos exige conectividade. A fixture é sintética e em memória.

## 1. Baixar e atualizar
```bash
git clone https://github.com/chmoreira12/inteligencia-educacional.git
cd inteligencia-educacional
```
Se já tiver o clone, atualize com git pull --ff-only após conferir a branch e o estado de trabalho.

## 2. Terminal do backend, sem IA
```bash
cd backend
mvn verify
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```
Em outro terminal: curl http://127.0.0.1:8080/actuator/health e curl http://127.0.0.1:8080/api/demo/catalog. Perfil demo é apenas para uso local, sem autenticação e com dados fictícios. O perfil padrão não disponibiliza as rotas demo.

## 3. Terminal do frontend
A partir da raiz do repositório:
```bash
cd frontend
npm ci
npm test
npm start
```
Abra http://127.0.0.1:4200. O proxy de desenvolvimento envia /api ao backend local. A página inicial apresenta o card Agente de Relatórios. Abra-o para acessar o chatbot. Sem IA, o botão Ver exemplo gera uma análise real da fixture sem simular uma resposta do modelo. A fixture totaliza 216 matrículas, 162 concluídas, taxa de 75%. O exemplo de matrículas por ano retorna 54, 72, 90. Cada resultado oferece gráfico, indicadores, tabela e download CSV. Não são dados institucionais. O chatbot fica desabilitado se o adaptador não estiver configurado.

## 4. Habilitar IA local
Instale Ollama a partir de https://ollama.com/download/linux. Configure o serviço com OLLAMA_NO_CLOUD=1, OLLAMA_NUM_PARALLEL=1, OLLAMA_MAX_LOADED_MODELS=1 e confirme que escuta somente em loopback. Baixe uma vez:
```bash
ollama pull qwen3:4b
```
Com o serviço em execução, a partir de backend:
```bash
RUN_LOCAL_AI_TEST=true mvn -Dtest=LocalOllamaSmokeTest test
mvn spring-boot:run -Dspring-boot.run.profiles=demo,local-ai
```
Pare antes a instância anterior do backend. Recarregue o frontend. Exemplos: "Compare matrículas por ano"; "Quantas conclusões por curso em 2025?"; "Taxa de conclusão por unidade em 2026". O perfil local-ai configura saída JSON do Ollama e mantém Thinking desabilitado; não é necessário fornecer SPRING_AI_OLLAMA_CHAT_FORMAT=json manualmente. A validação estrita permanece obrigatória. O indicador de modelo significa adaptador configurado, não teste de disponibilidade do Ollama. Se o plano for inválido ou modelo indisponível, o backend apresenta falha explícita. Se solicitar esclarecimento, reformule. Uma solicitação pode gerar até quatro relatórios. Tente 'Mostre matrículas por ano e taxa de conclusão por curso'. O último relatório fica em foco; clique 'Refinar esta análise' em outro resultado para mudar o foco. O agente recebe apenas a consulta validada, o prompt relevante e o gráfico selecionado. Após uma análise, tente 'Agora por curso em 2025' ou 'Troque para gráfico de linhas'. O resultado anterior permanece na conversa; Nova análise limpa a sessão. A memória está apenas no navegador e não sobrevive à recarga.

## 5. Validação
Backend: mvn verify; frontend: npm ci && npm run build && npm test. O CI usa ModelPort simulado; o smoke local opt-in verifica matrículas por ano (54/72/90), duas consultas, refinamento e item não coberto pelo catálogo via Qwen3 real; não avalia SQL nem todas as perguntas. Para poupar memória, pare o backend antes de executar o smoke. Avalie as três perguntas acima e compare aos filtros manuais. Use free -h, ollama ps e ps para observar memória e registre hardware, tempos e resultados; 8 GB é meta experimental. Contexto inicial 2048 e saída até 512 tokens. Após atualizar, medir novamente. O log da aplicação contém etapa de falha e elapsedMs sem dados dos relatórios. O servidor não tem timeout de execução do agente garantido ainda, e só uma inferência é aceita por vez. Não exponha o demo nem Ollama a rede, nem envie dados reais ou segredos ao repositório. Não há autenticação, conexão Moodle, exportações PDF/XLSX, persistência ou avaliação sistemática do modelo concluída.
