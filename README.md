# Auth-API

**API REST de autenticação stateless em Java e Spring Boot.** Cadastro e login com senha em BCrypt, token JWT assinado e rotas protegidas por um filtro que confere o token em toda requisição.

[![CI](https://github.com/msantt/Auth-API/actions/workflows/ci.yml/badge.svg)](https://github.com/msantt/Auth-API/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?logo=jsonwebtokens&logoColor=white)

---

## Sumário

- [Sobre](#sobre)
- [Telas](#telas)
- [Endpoints](#endpoints)
- [Como funciona](#como-funciona)
- [Segurança](#segurança)
- [Arquitetura](#arquitetura)
- [Rodar na sua máquina](#rodar-na-sua-máquina)
- [Testes](#testes)
- [O que aprendi](#o-que-aprendi)
- [Limites conhecidos](#limites-conhecidos)

---

## Sobre

Uma API que resolve a parte de **quem é você** (autenticação) e **o que você pode fazer** (autorização) sem guardar sessão no servidor: depois do login, quem identifica o usuário é o token que ele carrega em cada requisição.

Projeto de estudo do ecossistema Spring, feito para entender na prática o que cai em qualquer back-end: hash de senha, JWT, filtros do Spring Security e a regra de que um usuário não mexe nos dados de outro.

---

## Telas

A API vem com **Swagger UI**: com a aplicação rodando, abra `http://localhost:8080/swagger-ui.html` para ver e testar todos os endpoints pelo navegador.

<img src="docs/img/swagger.png" alt="Swagger UI com os cinco endpoints da API" width="900">

<table>
<tr>
<td width="50%"><img src="docs/img/register.png" alt="Cadastro de usuário"><br><b>Cadastro</b>: a senha é salva como hash BCrypt.</td>
<td width="50%"><img src="docs/img/login.png" alt="Login devolvendo o token"><br><b>Login</b>: senha certa devolve o token JWT.</td>
</tr>
<tr>
<td><img src="docs/img/sem-token.png" alt="Rota protegida sem token"><br><b>Sem token</b>: rota protegida responde 401.</td>
<td><img src="docs/img/com-token.png" alt="Lista de usuários com token"><br><b>Com token</b> (botão <i>Authorize</i>): a lista vem sem senha.</td>
</tr>
</table>

---

## Endpoints

| Método | Rota | Token | O que faz |
| --- | --- | :---: | --- |
| `POST` | `/auth/register` | Não | Cadastra `login` e `senha` |
| `POST` | `/auth/login` | Não | Confere a senha e devolve o token JWT |
| `GET` | `/users` | Sim | Lista os usuários (só `id` e `login`) |
| `PUT` | `/users/me/password` | Sim | Troca **a minha** senha (`novaSenha`) |
| `DELETE` | `/users/me` | Sim | Apaga **a minha** conta |

As rotas seguem o padrão REST: a URL é o recurso (substantivo) e o método HTTP é a ação. `/auth` serve só para entrar; `/users` é o recurso usuários; `me` é o usuário dono do token.

Sem token, ou com token vencido ou falso, as rotas protegidas respondem **401 Unauthorized**. Login com senha errada também responde **401**.

---

## Como funciona

```mermaid
sequenceDiagram
    participant C as Cliente
    participant F as TokenFilter
    participant A as Controller
    participant S as AuthService
    participant DB as PostgreSQL

    C->>A: POST /auth/login (login, senha)
    A->>S: autenticar
    S->>DB: busca o usuário
    S->>S: BCrypt confere a senha com o hash
    S-->>C: token JWT (vale 2 horas)

    C->>F: GET /users + Authorization: Bearer <token>
    F->>F: valida assinatura, emissor e validade
    F->>A: requisição autenticada como "login"
    A-->>C: lista sem senhas
```

---

## Segurança

| Risco | Como a API trata |
| --- | --- |
| Vazamento do banco expor as senhas | Só o **hash BCrypt** é salvo, com sal aleatório por senha |
| Acesso sem login | `TokenFilter` valida o `Bearer` em toda requisição; só cadastro, login e a documentação são abertos |
| Um usuário alterar ou apagar outro | Troca de senha e exclusão usam o login **de dentro do token**, não um parâmetro enviado pelo cliente |
| Senha aparecer na resposta | `/users` devolve o DTO `UserResponse` (`id`, `login`) |
| Chave do JWT no código | Vem da variável `JWT_SECRET`; sem ela a aplicação não sobe |
| Descobrir quais logins existem | "Usuário não existe" e "senha errada" têm a mesma resposta |

---

## Arquitetura

Arquitetura em camadas: cada pasta tem uma responsabilidade.

```text
com.example.Login
├── config/       SecurityConfig     regras de acesso, filtro do token e BCrypt
├── controller/   AuthController     /auth: cadastro e login
│                 UserController     /users: listar, trocar senha, apagar conta
├── dto/          UserResponse       o que a API devolve sobre um usuário
├── model/        User               entidade JPA (tabela tb_users)
├── repository/   UserRepository     acesso ao banco com Spring Data JPA
├── security/     TokenService       gera e valida o JWT
│                 TokenFilter        lê o "Bearer" de cada requisição
└── service/      AuthService        regras: cadastro, login, troca de senha
```

| Tecnologia | Para quê |
| --- | --- |
| **Java 21** | Linguagem (usa `record` e `java.time`) |
| **Spring Boot 4 (Web MVC)** | Servidor HTTP e endpoints REST |
| **Spring Security** | Cadeia de filtros, BCrypt e regras de acesso |
| **Spring Data JPA + Hibernate** | Persistência sem escrever SQL à mão |
| **PostgreSQL** | Banco da aplicação |
| **java-jwt (Auth0)** | Assinar (HMAC256) e validar o token |
| **springdoc-openapi** | Gera o Swagger UI a partir do código |
| **H2** | Banco em memória, só nos testes |
| **GitHub Actions** | Roda os testes a cada push |

---

## Rodar na sua máquina

**Pré-requisitos:** Java 21 e PostgreSQL com um banco chamado `BancoLogin`.

**1. Configure as variáveis de ambiente** (nenhuma senha fica no código):

| Variável | Obrigatória | Padrão |
| --- | :---: | --- |
| `JWT_SECRET` | ✅ | — (a aplicação não sobe sem ela) |
| `DB_PASSWORD` | se o Postgres tiver senha | vazio |
| `DB_USER` | | `postgres` |
| `DB_URL` | | `jdbc:postgresql://localhost:5432/BancoLogin` |

No PowerShell:

```powershell
$env:JWT_SECRET = "uma-frase-longa-e-aleatoria"
$env:DB_PASSWORD = "sua-senha-do-postgres"
```

**2. Suba a aplicação:**

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS: `./mvnw spring-boot:run`. Sobe em `http://localhost:8080`.

**3. Teste pelo navegador** em `http://localhost:8080/swagger-ui.html`: faça o login, copie o token, clique em **Authorize** e cole.

**4. Ou teste com `curl`** (no Windows use `curl.exe`):

```bash
# Cadastro
curl -X POST http://localhost:8080/auth/register -d "login=santos&senha=secreta"

# Login: devolve o token
curl -X POST http://localhost:8080/auth/login -d "login=santos&senha=secreta"

# Rotas protegidas: troque SEU_TOKEN pelo token recebido
curl http://localhost:8080/users -H "Authorization: Bearer SEU_TOKEN"
curl -X PUT http://localhost:8080/users/me/password -H "Authorization: Bearer SEU_TOKEN" -d "novaSenha=outra"
curl -X DELETE http://localhost:8080/users/me -H "Authorization: Bearer SEU_TOKEN"
```

O conteúdo do token pode ser inspecionado em [jwt.io](https://jwt.io/).

---

## Testes

```bash
./mvnw test
```

Os testes sobem a aplicação inteira com banco H2 em memória (não precisa de Postgres) e rodam no CI a cada push.

| Teste | Garante que |
| --- | --- |
| `senhaFicaSalvaComoHash` | o banco guarda o hash BCrypt, não a senha |
| `senhaErradaNaoGeraToken` | senha errada recebe 401 e nenhum token |
| `listarSemTokenEhBloqueado` | sem token, ou com token falso, a resposta é 401 |
| `listarComTokenNaoMostraSenha` | a resposta não tem o campo `senha` |
| `cadaUmSoTrocaAPropriaSenha` | um usuário logado não altera a senha de outro |
| `deletarSemTokenEhBloqueado` | ninguém apaga conta sem estar logado |
| `apagarAPropriaContaComToken` | com token, apaga só a própria conta |
| `documentacaoSwaggerEhPublica` | a documentação abre sem token |
| `contextLoads` | a aplicação sobe com a configuração completa |

---

## O que aprendi

- **Refatoração:** a primeira versão tinha classes duplicadas entre "usuário" e "autenticação". Unifiquei tudo em `AuthController` e `AuthService` e tirei o código morto. Depois separei as rotas no padrão REST: `/auth` para entrar e `/users` para o recurso usuários.
- **Fuso horário no Windows:** ao gerar o JWT, o cálculo da expiração quebrava com `Zone offset hours not in valid range: value -30`. Primeiro corrigi fixando o fuso (`ZoneId.of("America/Sao_Paulo")` e `hibernate.jdbc.time_zone`). Depois simplifiquei para `Instant.now().plus(2 horas)`: o `Instant` é sempre UTC, então o fuso do computador deixa de importar.
- **Stateless na prática:** o servidor não guarda sessão. Quem prova a identidade é o token, e por isso ele precisa ser conferido em toda requisição, não só emitido no login.
- **Segurança de verdade:** emitir um token não protege nada se ninguém o valida. A API passou a ter o filtro, o hash de senha e a regra de que cada um só mexe na própria conta.

---

## Limites conhecidos

O que ainda não foi feito, de propósito, para manter o escopo de estudo:

- **Sem refresh token:** quando o token vence (2 horas), é preciso logar de novo.
- **Sem perfis de acesso** (ex.: admin e usuário comum): qualquer usuário logado lista os demais.
- **Sem limite de tentativas** de login contra força bruta.
- **Dados enviados como formulário** (`-d "login=..."`), não como JSON no corpo.
- **Tabelas criadas pelo Hibernate** (`ddl-auto=update`). Em produção, o certo seria versionar o banco com migrations (Flyway).
