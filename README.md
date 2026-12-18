# Inteligência Educacional

Protótipo de plataforma de BI conversacional para Moodle, com agentes de IA local e relatórios dinâmicos. Não é um sistema institucional aprovado nem uma distribuição oficial do Moodle.

## Documentação
- [Escopo e requisitos](docs/product/requirements.md)
- [Arquitetura](docs/architecture/overview.md)
- [Versões](docs/architecture/versions.md)
- [Catálogo sintético](docs/architecture/synthetic-catalog.md)
- [Execução local](docs/development/local-setup.md)
- [Segurança](docs/security/threat-model.md)
- [Fixture MySQL compatível com Moodle 4.5](docs/development/moodle-fixture.md)
- [Preparação de ambiente Moodle de homologação](docs/development/moodle-homologation.md)
- [Estratégia de testes](docs/quality/test-strategy.md)
- [Roadmap](docs/product/roadmap.md)
- [Instruções para agentes de desenvolvimento](AGENTS.md)
- [Estado e continuidade](docs/continuity/current-state.md)

## Desenvolvimento
Java 21, Spring Boot, Angular, MySQL (fonte Moodle), PostgreSQL (persistência própria futura), Ollama, Spring AI (adaptador inicial implementado), Docker Compose. Meta inicial de 8 GB de RAM, sujeita a benchmark. Dados exclusivamente sintéticos; sem credenciais ou dados reais. Consulte o checkpoint para distinguir recursos implementados dos planejados. A fundação do backend pode ser executada com `cd backend && mvn spring-boot:run`. O teste local com Ollama é opcional e descrito no guia de execução. A primeira vertical de demonstração possui central de agentes Angular, página exclusiva do Agente de Relatórios, chat com histórico de resultados, até quatro relatórios por solicitação e seleção da análise a refinar, gráficos ECharts, catálogo sintético em memória e exportação CSV. Inicie o perfil `demo` para usar relatórios sem IA ou `demo,local-ai` com Ollama. O perfil separado `moodle-fixture` consulta um MySQL local com seis tabelas padrão do Moodle 4.5 e dados fictícios via JDBC de leitura; catálogo, contagens dinâmicas e chat REST experimental disponíveis. O frontend continua ligado à fixture em memória. A integração com uma instalação real do Moodle, autenticação, persistência e exportações PDF/XLSX ainda não existem. Consulte o guia local; não exponha o perfil demo na rede.

Não há autorização implícita para acesso a ambientes institucionais ou publicação de dados.
