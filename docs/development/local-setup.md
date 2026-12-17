# Execução local — fundação

Pré-requisitos: Java 21, Maven 3.9+, Git. Ollama somente para teste de inferência. Sem necessidade de Moodle ou PostgreSQL nesta etapa.

```bash
git clone https://github.com/chmoreira12/inteligencia-educacional.git
cd inteligencia-educacional/backend
mvn verify
mvn spring-boot:run
```

Em outro terminal: `curl http://127.0.0.1:8080/actuator/health`. Não existe ainda API de chat nem frontend.

## Teste opcional com modelo real
Instale Ollama a partir de https://ollama.com/download/linux. Não use funcionalidades de nuvem; no ambiente de teste, configure o serviço com OLLAMA_NO_CLOUD=1, OLLAMA_NUM_PARALLEL=1 e OLLAMA_MAX_LOADED_MODELS=1. Confirme que escuta somente em loopback. Baixe uma vez `ollama pull qwen3:4b`. O teste usa apenas texto sintético e não requer dados educacionais.

```bash
RUN_LOCAL_AI_TEST=true mvn -Dtest=LocalOllamaSmokeTest test
```

O perfil local-ai usa endpoint loopback, Qwen3 4B, contexto inicial de 2048 tokens e saída de até 256 tokens. A meta de 8 GB ainda não foi medida. O teste verifica somente uma resposta não vazia, não precisão de SQL ou viabilidade de produção. O CI normal não inicia Ollama nem baixa pesos; usa mock. Não exponha a API Ollama na rede. Controle de egress, timeout e autorização são requisitos para etapas seguintes.
