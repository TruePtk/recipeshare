# RecipeShare — Servidor Node.js

## Como rodar

### 1. Pré-requisitos
- Node.js instalado (https://nodejs.org) — versão 18 ou superior

### 2. Instalar dependências
Abra o terminal dentro desta pasta e execute:
```
npm install
```

### 3. Iniciar o servidor
```
npm start
```

O servidor vai subir em: http://localhost:3000

### 4. Documentação Swagger
Acesse no navegador: http://localhost:3000/api-docs

---

## Usuários padrão criados automaticamente

| Usuário | Senha     | Perfil |
|---------|-----------|--------|
| admin   | admin123  | admin  |
| user1   | user123   | user   |

---

## Rotas disponíveis

| Método | Rota              | Descrição                        | Auth     |
|--------|-------------------|----------------------------------|----------|
| POST   | /auth/login       | Login — retorna token JWT        | Não      |
| POST   | /auth/register    | Cadastro de novo usuário         | Não      |
| GET    | /recipes          | Lista todas as receitas          | Token    |
| GET    | /recipes/:id      | Detalhe de uma receita           | Token    |
| POST   | /recipes          | Criar nova receita               | Admin    |

---

## Endereço no emulador Android
Para acessar o servidor a partir do emulador Android Studio, use:
```
http://10.0.2.2:3000
```
