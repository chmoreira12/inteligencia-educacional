# Inteligência Educacional

Protótipo de plataforma de BI conversacional para Moodle, com agentes de IA local e relatórios dinâmicos. Não é um sistema institucional aprovado nem uma distribuição oficial do Moodle.

## Documentação
- [Escopo e requisitos](docs/product/requirements.md)
- [Arquitetura](docs/architecture/overview.md)
- [Versões](docs/architecture/versions.md)
- [Execução local](docs/development/local-setup.md)
- [Segurança](docs/security/threat-model.md)
- [Estratégia de testes](docs/quality/test-strategy.md)
- [Roadmap](docs/product/roadmap.md)
- [Instruções para agentes de desenvolvimento](AGENTS.md)
- [Estado e continuidade](docs/continuity/current-state.md)

## Desenvolvimento
Java 21, Spring Boot, Angular, PostgreSQL, Ollama, Spring AI (adaptador inicial implementado), Docker Compose. Meta inicial de 8 GB de RAM, sujeita a benchmark. Dados exclusivamente sintéticos; sem credenciais ou dados reais. Consulte o checkpoint para distinguir recursos implementados dos planejados. A fundação do backend pode ser executada com `cd backend && mvn spring-boot:run`. O teste local com Ollama é opcional e descrito no guia de execução. A interface, o agente de relatórios e a integração ao Moodle ainda não existem.

Não há autorização implícita para acesso a ambientes institucionais ou publicação de dados.
