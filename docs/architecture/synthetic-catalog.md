# Catálogo sintético v1

Fixture em memória criada por SyntheticAnalytics, sem JDBC ou dados Moodle. Unidade de análise: uma matrícula. 3 anos (2024–2026), 3 cursos fictícios e 3 unidades fictícias. Dados gerados deterministicamente, 216 matrículas no total (54, 72, 90 por ano). 18 não concluídas por ano. Taxa: concluídas/matrículas no grupo e filtros. Não é taxa institucional de aprovação ou evasão.

ReportQuery combina métrica, dimensão e filtros opcionais; não é lista de relatórios fixos. O executor não aceita SQL livre. Este plano tipado é a primeira fronteira de segurança; o futuro adaptador JDBC precisa de catálogo autorizado, parâmetros vinculados, escopo aplicado na base, papel somente leitura e orçamento de recursos. As métricas/dimensões precisam ser ampliadas a partir de dados aprovados; não prometer cobertura do Moodle inteiro.

ToolRegistry/ToolSession permitem registrar ferramentas e abrir sessões com allowlist confiável, tipos e orçamento. Não constituem ainda autenticação, auditoria ou isolamento de dados.
