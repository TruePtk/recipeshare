// ============================================================
// server.js — Ponto de entrada do servidor RecipeShare
// ============================================================

// Carrega variáveis de ambiente do arquivo .env (se existir)
require('dotenv').config();

const express = require('express');
const cors    = require('cors');

const { initDB }       = require('./database');
const authRoutes       = require('./routes/auth');
const recipeRoutes     = require('./routes/recipes');
const { swaggerUi, swaggerSpec } = require('./swagger');

const app  = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

app.use('/api-docs', swaggerUi.serve, swaggerUi.setup(swaggerSpec));
app.use('/auth',    authRoutes);
app.use('/recipes', recipeRoutes);

initDB();

app.listen(PORT, () => {
    console.log('RecipeShare Server rodando em http://localhost:' + PORT);
    console.log('Swagger disponivel em http://localhost:' + PORT + '/api-docs');
});
