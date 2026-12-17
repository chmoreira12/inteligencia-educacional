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
Abra http://127.0.0.1:4200. O proxy de desenvolvimento envia /api ao backend local. A interface permite escolher métricas, agrupamentos e filtros e gerar gráficos e tabelas sem IA. A fixture totaliza 216 matrículas, 162 concluídas, taxa de 75%. Compare matrículas por ano: 54, 72, 90. Não são dados institucionais. O chatbot fica desabilitado se o adaptador não estiver configurado.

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
Pare antes a instância anterior do backend. Recarregue o frontend. Exemplos: "Compare matrículas por ano"; "Quantas conclusões por curso em 2025?"; "Taxa de conclusão por unidade em 2026". O indicador de modelo significa adaptador configurado, não teste de disponibilidade do Ollama. Se o plano for inválido ou modelo indisponível, o backend apresenta falha explícita. Se solicitar esclarecimento, reformule. O histórico visual não é enviado à IA; não há refinamento conversacional nesta etapa.

## 5. Validação
Backend: mvn verify; frontend: npm ci && npm run build && npm test. O CI usa ModelPort simulado; o smoke local apenas verifica resposta não vazia, não precisão de SQL. Avalie as três perguntas acima e compare aos filtros manuais. Use free -h, ollama ps e ps para observar memória e registre hardware, tempos e resultados; 8 GB é meta experimental. Contexto inicial 2048 e saída até 256 tokens. O servidor não tem timeout de execução do agente garantido ainda, e só uma inferência é aceita por vez. Não exponha o demo nem Ollama a rede, nem envie dados reais ou segredos ao repositório. Não há autenticação, conexão Moodle, exportações, persistência, ou avaliação real concluída.
