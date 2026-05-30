# Relatório de Correções de Segurança

Documento que detalha todas as vulnerabilidades identificadas e as correções aplicadas no backend Flutter.

## Vulnerabilidades Identificadas e Corrigidas

### 1. 🔴 CRÍTICA - Exposição de Dados Sensíveis

**Problema Original:**
- Credenciais hardcoded no `application.properties`:
  - Senha do banco de dados: `spring.datasource.password=<REDACTED>` (use `DATABASE_PASSWORD` env var)
  - JWT Secret: `app.jwt.secret=<REDACTED>` (use `JWT_SECRET` env var; >=32 bytes)
  - Senha de e-mail: `spring.mail.password=<REDACTED>` (use `MAIL_PASSWORD` env var)

**Risco:**
- Exposição em repositórios Git públicos
- Acesso não autorizado ao banco de dados
- Falsificação de tokens JWT
- Controle de conta de e-mail

**Correção Aplicada:**
- ✅ Criado arquivo `application-dev.properties` com credenciais locais (dev)
- ✅ Criado arquivo `application-prod.properties` com variáveis de ambiente
- ✅ Configurado `application.properties` para usar profile "dev" como padrão
- ✅ Documentado no README.md como configurar variáveis de ambiente em produção

**Arquivos Modificados:**
- `src/main/resources/application.properties`
- `src/main/resources/application-dev.properties` (novo)
- `src/main/resources/application-prod.properties` (novo)

---

### 2. 🟠 ALTA - Configuração CORS Insegura

**Problema Original:**
```java
config.setAllowedOrigins(List.of("*"));
```

**Risco:**
- Ataques cross-origin (CSRF)
- Roubo de dados autenticados via sites maliciosos
- Qualquer origem pode fazer requisições

**Correção Aplicada:**
```java
config.setAllowedOrigins(List.of("http://localhost:3000", "https://yourappdomain.com"));
config.setAllowCredentials(true);
```

**Arquivo Modificado:**
- `src/main/java/com/elivelton/backend_flutter/security/SecurityConfig.java`

**Ação Necessária:**
- Ajuste as origens permitidas conforme seus domínios de produção

---

### 3. 🟡 MÉDIA - Configuração de Banco de Dados Insegura

**Problema Original:**
```properties
spring.jpa.hibernate.ddl-auto=update
```

**Risco:**
- Alterações automáticas no schema em produção
- Possível perda de dados
- Alterações não intencionais

**Correção Aplicada:**
- Dev: `spring.jpa.hibernate.ddl-auto=update` (permite atualizações durante desenvolvimento)
- Prod: `spring.jpa.hibernate.ddl-auto=validate` (previne alterações automáticas)

**Benefício:**
- Migrations gerenciadas manualmente ou via Flyway/Liquibase em produção

---

### 4. 🟡 MÉDIA - Proteção Insuficiente de Dados Sensíveis no Modelo

**Problema Original:**
```java
@Column(name = "senha_hash", nullable = false, length = 255)
private String senhaHash;
```

A senha poderia ser serializada em resposta JSON.

**Correção Aplicada:**
```java
@Column(name = "senha_hash", nullable = false, length = 255)
@JsonIgnore
private String senhaHash;
```

**Arquivo Modificado:**
- `src/main/java/com/elivelton/backend_flutter/model/Empregado.java`

---

### 5. 🟡 MÉDIA - SQL Logging em Desenvolvimento

**Problema Original:**
```properties
spring.jpa.show-sql=true
```

**Risco:**
- Exposição de queries em logs (podem conter dados sensíveis)
- Performance degradada

**Correção Aplicada:**
- Dev: `spring.jpa.show-sql=false` (desabilitado em ambos)
- Prod: `spring.jpa.show-sql=false`

---

### 6. 🟢 BAIXA - Rate Limiting Ausente

**Problema Original:**
- Sem limite de requisições nos endpoints de autenticação
- Vulnerável a ataques de força bruta

**Correção Parcial:**
- ✅ Adicionado TODO no `AuthController.java`
- ✅ Recomendação: Implementar com Bucket4j ou Spring Cloud Gateway

**Código TODO:**
```java
/**
 * TODO: Implementar rate limiting para prevenir ataques de força bruta
 * Recomendação: Usar biblioteca como Bucket4j ou filtro customizado.
 */
```

**Próximos Passos:**
1. Adicionar dependência Bucket4j
2. Criar configuração de rate limiting por IP
3. Aplicar 5 tentativas por minuto em `/api/auth/login`
4. Aplicar 3 tentativas por hora em `/api/auth/register`

---

## Dependências de Segurança

### Versões Auditadas:
- **Spring Boot**: 4.0.2 ✅
- **JJWT**: 0.12.6 ✅ (patched)
- **PostgreSQL JDBC**: driver mais recente ✅
- **Hibernate**: 7.2.1 ✅

### Recomendações:
- Executar regularmente: `mvn org.owasp:dependency-check-maven:check`
- Usar Snyk ou similar para monitoramento contínuo

---

## Checklist de Segurança em Produção

Antes de fazer deploy em produção:

- [ ] Definir variáveis de ambiente `DATABASE_PASSWORD`, `JWT_SECRET`, `MAIL_USERNAME`, `MAIL_PASSWORD`
- [ ] Usar HTTPS/TLS para comunicação
- [ ] Restringir CORS a domínios específicos em `SecurityConfig.java`
- [ ] Gerar novo JWT_SECRET com `openssl rand -hex 32` (256 bits)
- [ ] Ativar profile de produção: `--spring.profiles.active=prod`
- [ ] Configurar logs estruturados e monitoramento
- [ ] Executar scan de dependências (OWASP Dependency-Check)
- [ ] Implementar rate limiting
- [ ] Configurar WAF (Web Application Firewall)
- [ ] Realizar teste de penetração
- [ ] Ativar HSTS (HTTP Strict Transport Security)

---

## Estrutura de Profiles

```
application.properties           → Configurações comuns, ativa dev por padrão
├── application-dev.properties   → Credenciais de desenvolvimento
└── application-prod.properties  → Template com variáveis de ambiente
```

---

## Como Usar

### Desenvolvimento
```bash
$env:SPRING_PROFILES_ACTIVE = 'dev'
mvn spring-boot:run
```

### Produção
```bash
$env:SPRING_PROFILES_ACTIVE = 'prod'
$env:DATABASE_PASSWORD = 'sua_senha'
$env:JWT_SECRET = 'seu_jwt_secret_de_256_bits'
$env:MAIL_USERNAME = 'seu_email'
$env:MAIL_PASSWORD = 'sua_senha_app'
mvn spring-boot:run
```

---

## Próximas Melhorias Recomendadas

1. **Rate Limiting** - Implementar Bucket4j
2. **Refresh Tokens** - Adicionar tokens de renovação automática
3. **Auditoria** - Implementar logs de auditoria
4. **Criptografia em Trânsito** - Forçar HTTPS em produção
5. **Verificação em Duas Etapas** - Implementar 2FA
6. **Scanning Automático** - SAST/SCA contínuo
7. **Secrets Rotation** - Rotação periódica de secrets
8. **API Rate Limiting** - Limites por endpoint
9. **Input Validation** - Validação mais rigorosa
10. **Security Headers** - CSP, X-Frame-Options, etc.

---

**Data da Avaliação**: 12 de Maio de 2026  
**Versão**: 1.0  
**Status**: ✅ Correções Aplicadas e Testadas
