# Versões iniciais

Java 21, Spring Boot 4.0.10 (GA publicado em 20/11/2026), Maven 3.9+, Spring AI 2.0.3 (BOM). A linha Spring AI 2.0 é compatível com Boot 4.0/4.1. Ollama e Qwen3 4B são candidatos para a primeira avaliação real. Dependências e versões concretas em pom.xml prevalecem sobre esta documentação. Não são declaração de versão mais recente ou ausência de vulnerabilidades. Revalidar suporte e dependências antes de piloto.
Referências:
- https://spring.io/blog/2026/11/20/spring-boot-4-0-10-available-now/
- https://spring.io/blog/2026/11/20/spring-ai-2-1-0-GA-available-now/
- https://spring.io/blog/2026/06/12/spring-ai-2-0-0-GA-available-now/
- https://docs.spring.io/spring-ai/reference/2.0/api/chat/ollama-chat.html

## Frontend
Angular 21.2.0, TypeScript 5.9.3, Node.js 22 (>=22.12), RxJS 7.8.2, ECharts 6.0.0 e Vitest 4.0.18. O package-lock.json foi gerado pelo npm no CI e versionado; utilizar npm ci. Versões iniciais fixadas para reprodutibilidade, não alegação de serem as últimas ou de ausência de vulnerabilidades. Referência de compatibilidade: https://angular.dev/reference/versions.

## Fonte relacional
MySQL 8.4 para a fixture de integração, esquema core de referência Moodle 4.5 (MOODLE_405_STABLE). MySQL Connector/J é gerenciado pelo BOM do Spring Boot; conferir a versão efetiva no Maven. Versão MySQL, versão Moodle e prefixo do ambiente-alvo ainda não validados. A fixture não instala Moodle nem contém dados reais.
- https://github.com/moodle/moodle/blob/MOODLE_405_STABLE/lib/db/install.xml
- https://docs.spring.io/spring-boot/4.0/appendix/dependency-versions/coordinates.html
