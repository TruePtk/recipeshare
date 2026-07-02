// ============================================================
// swagger.js — Configuração da documentação automática Swagger
// Acessível em http://localhost:3000/api-docs
// ============================================================

const swaggerUi   = require('swagger-ui-express');
const swaggerJsDoc = require('swagger-jsdoc');

// Definição geral da API
const options = {
    definition: {
        openapi: '3.0.0',
        info: {
            title: 'RecipeShare API',
            version: '1.0.0',
            description: 'API REST do aplicativo RecipeShare — livro de receitas compartilhado',
        },
        servers: [
            { url: 'http://localhost:3000', description: 'Servidor local' }
        ],
        // Define o esquema de autenticação Bearer (JWT)
        components: {
            securitySchemes: {
                bearerAuth: {
                    type: 'http',
                    scheme: 'bearer',
                    bearerFormat: 'JWT'
                }
            }
        }
    },
    // Lê os comentários @swagger dos arquivos de rotas
    apis: ['./routes/*.js']
};

const swaggerSpec = swaggerJsDoc(options);

module.exports = { swaggerUi, swaggerSpec };
