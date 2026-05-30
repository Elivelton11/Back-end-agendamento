# ⚠️ Setup Seguro - LEIA ANTES DE USAR

## Configuração de Segurança

Este projeto usa **variáveis de ambiente** em produção. Siga as instruções abaixo:

### Desenvolvimento Local

1. **application-dev.properties** está versionado com valores GENÉRICOS apenas para desenvolvimento
2. Nunca commit credenciais reais em repositórios públicos
3. Se precisar customizar localmente, crie um arquivo `.env` (ignorado pelo git)

### Produção

Defina as seguintes variáveis de ambiente:

```bash
# Banco de dados
export DATABASE_PASSWORD="sua_senha_segura_postgres"

# JWT
export JWT_SECRET="sua_chave_jwt_com_minimo_32_caracteres_aleatorios"

# E-mail
export MAIL_USERNAME="seu_email@gmail.com"
export MAIL_PASSWORD="sua_senha_app_google"
```

### Iniciando a Aplicação

**Desenvolvimento (padrão):**
```bash
./mvnw spring-boot:run
# Usa application-dev.properties
```

**Produção:**
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
# Usa application-prod.properties + variáveis de ambiente
```

### Docker

Se usar Docker, passe as variáveis:

```bash
docker run -e DATABASE_PASSWORD="..." \
           -e JWT_SECRET="..." \
           -e MAIL_USERNAME="..." \
           -e MAIL_PASSWORD="..." \
           seu-app:latest
```

### ✅ Checklist de Segurança

- [ ] Nunca fazer commit de `application-dev.properties` com credenciais reais
- [ ] `.gitignore` contém `application-*.properties`
- [ ] Variáveis de ambiente configuradas em produção
- [ ] CORS configurado apenas para domínios autorizados (verificar `SecurityConfig.java`)
- [ ] JWT secret diferente em dev e prod
- [ ] Senhas do banco são complexas
- [ ] HTTPS habilitado em produção

### 🚨 Se credenciais foram commitadas

Se você já fez commit com credenciais reais:

1. **MUDE AS CREDENCIAIS IMEDIATAMENTE:**
   - Senha do banco de dados PostgreSQL
   - Senha da conta de e-mail
   - JWT Secret

2. **Limpe o histórico Git:**
   ```bash
   # ⚠️ Use com CUIDADO - isso reescreve histórico
   git filter-branch --tree-filter 'rm -f src/main/resources/application-dev.properties' HEAD
   # ou melhor ainda, use: git filter-repo (mais seguro)
   ```

3. **Force push (apenas se repositório é privado ou seu):**
   ```bash
   git push origin --force --all
   ```

---

**Referência:** [OWASP - Secrets Management](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html)
