# Backend Flutter

Este é o backend para o aplicativo Flutter de agendamento.

## Configuração de Segurança

### Para Desenvolvimento (Profile: dev)

Execute o servidor com o profile de desenvolvimento que usa credenciais locais:

```bash
$env:SPRING_PROFILES_ACTIVE = 'dev'
mvn spring-boot:run
```

Ou simplesmente:
```bash
mvn spring-boot:run
```

O arquivo `application-dev.properties` contém credenciais de desenvolvimento padrão.

### Para Produção (Profile: prod)

Antes de executar em produção, defina as seguintes variáveis de ambiente:

- `DATABASE_PASSWORD`: Senha do banco de dados PostgreSQL (obrigatório)
- `JWT_SECRET`: Segredo para tokens JWT (obrigatório, deve ter 256 bits - ex.: gerar com `openssl rand -hex 32`)
- `MAIL_USERNAME`: Usuário da conta de e-mail (obrigatório)
- `MAIL_PASSWORD`: Senha da conta de e-mail (obrigatório)

Execute com:
```bash
$env:SPRING_PROFILES_ACTIVE = 'prod'
$env:DATABASE_PASSWORD = 'seu_password'
$env:JWT_SECRET = 'seu_jwt_secret_de_256_bits'
$env:MAIL_USERNAME = 'seu_email@gmail.com'
$env:MAIL_PASSWORD = 'sua_senha_app'

mvn spring-boot:run
```

## Ou via JAR

```bash
mvn clean package
java -jar target/backend-flutter-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Melhorias de Segurança Implementadas

✅ **Credenciais Sensíveis**: Movidas para variáveis de ambiente (não hardcoded)
✅ **CORS Restrito**: Configurado para origens específicas (ajuste conforme necessário)
✅ **Banco de Dados**: DDL auto configurado como `validate` em produção
✅ **Senha do Usuário**: Protegida com `@JsonIgnore` para evitar serialização
✅ **JWT**: Usando algoritmo HS256 com segredo configurável
✅ **Logs**: SQL logging desabilitado em produção

## Estrutura de Profiles

- `application.properties` - Configurações comuns
- `application-dev.properties` - Credenciais de desenvolvimento (pode fazer pull do Git)
- `application-prod.properties` - Template para produção com variáveis de ambiente

## Endpoints Principais

- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Cadastro de novo usuário
- `POST /api/auth/alterar-senha` - Alterar senha (requer autenticação)

## TODO: Próximas Melhorias

- [ ] Implementar rate limiting nos endpoints de autenticação
- [ ] Adicionar refresh tokens
- [ ] Implementar HTTPS em produção
- [ ] Adicionar scan de dependências com OWASP Dependency-Check
- [ ] Configurar logs estruturados (ELK stack ou similar)
- [ ] Testes de penetração
