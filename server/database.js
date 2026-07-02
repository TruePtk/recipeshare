// ============================================================
// database.js — Configuração do banco de dados SQLite
// Usa o módulo 'sqlite3' que você instala com: npm install sqlite3
// ============================================================

const sqlite3 = require('sqlite3').verbose();
const path    = require('path');

// Caminho do arquivo do banco de dados (criado automaticamente)
const DB_PATH = path.join(__dirname, 'recipeshare.db');

// Conexão única compartilhada por toda a aplicação
const db = new sqlite3.Database(DB_PATH, (err) => {
    if (err) console.error('Erro ao abrir banco:', err.message);
    else     console.log('Banco de dados conectado:', DB_PATH);
});

// ------------------------------------------------------------
// initDB — Cria tabelas e popula dados iniciais
// Chamada uma vez ao iniciar o servidor
// ------------------------------------------------------------
function initDB() {
    db.serialize(() => {

        // Tabela de usuários
        db.run(`
            CREATE TABLE IF NOT EXISTS users (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT    NOT NULL UNIQUE,
                password TEXT    NOT NULL,
                role     TEXT    NOT NULL DEFAULT 'user'
            )
        `);

        // Tabela de receitas
        db.run(`
            CREATE TABLE IF NOT EXISTS recipes (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                title        TEXT    NOT NULL,
                description  TEXT    NOT NULL,
                ingredients  TEXT    NOT NULL,
                instructions TEXT    NOT NULL,
                category     TEXT    NOT NULL DEFAULT 'Geral'
            )
        `);

        // Insere usuários iniciais se a tabela estiver vazia
        db.get('SELECT COUNT(*) as count FROM users', (err, row) => {
            if (row && row.count === 0) {
                const bcrypt = require('bcryptjs');

                // Senha padrão: "admin123" (hash bcrypt)
                const adminHash = bcrypt.hashSync('admin123', 10);
                const userHash  = bcrypt.hashSync('user123',  10);

                db.run(`INSERT INTO users (username, password, role) VALUES (?, ?, ?)`,
                    ['admin', adminHash, 'admin']);
                db.run(`INSERT INTO users (username, password, role) VALUES (?, ?, ?)`,
                    ['user1', userHash, 'user']);

                console.log('Usuários padrão criados:');
                console.log('   admin / admin123  (administrador)');
                console.log('   user1 / user123   (usuário comum)');
            }
        });

        // Insere receitas iniciais se a tabela estiver vazia
        db.get('SELECT COUNT(*) as count FROM recipes', (err, row) => {
            if (row && row.count === 0) {
                const receitas = [
                    {
                        title: 'Bolo de Cenoura',
                        description: 'Bolo fofinho de cenoura com cobertura de chocolate',
                        ingredients: '3 cenouras, 3 ovos, 1 xícara de óleo, 2 xícaras de açúcar, 2 xícaras de farinha, 1 colher de fermento',
                        instructions: '1. Bata no liquidificador a cenoura, ovos e óleo.\n2. Misture com açúcar e farinha.\n3. Asse por 40 min a 180°C.',
                        category: 'Sobremesa'
                    },
                    {
                        title: 'Frango Grelhado',
                        description: 'Frango temperado e grelhado na frigideira',
                        ingredients: '2 filés de frango, alho, limão, sal, pimenta, azeite',
                        instructions: '1. Tempere o frango com alho, limão, sal e pimenta.\n2. Deixe marinar 30 min.\n3. Grelhe em fogo médio por 7 min cada lado.',
                        category: 'Prato Principal'
                    },
                    {
                        title: 'Vitamina de Banana',
                        description: 'Vitamina cremosa de banana com leite',
                        ingredients: '2 bananas, 1 copo de leite, 1 colher de mel, canela a gosto',
                        instructions: '1. Bata todos os ingredientes no liquidificador.\n2. Sirva gelado.',
                        category: 'Bebida'
                    },
                    {
                        title: 'Arroz com Feijão',
                        description: 'O clássico brasileiro de todo dia',
                        ingredients: '2 xícaras de arroz, 1 xícara de feijão, alho, cebola, sal, óleo',
                        instructions: '1. Cozinhe o feijão na pressão por 30 min.\n2. Refogue alho e cebola, adicione o arroz e água.\n3. Cozinhe em fogo baixo.',
                        category: 'Prato Principal'
                    },
                    {
                        title: 'Brigadeiro',
                        description: 'O doce mais famoso do Brasil',
                        ingredients: '1 lata de leite condensado, 3 colheres de chocolate em pó, 1 colher de manteiga, chocolate granulado',
                        instructions: '1. Misture leite condensado, chocolate e manteiga.\n2. Cozinhe em fogo baixo mexendo sempre até soltar do fundo.\n3. Deixe esfriar, enrole e passe no granulado.',
                        category: 'Sobremesa'
                    }
                ];

                receitas.forEach(r => {
                    db.run(
                        `INSERT INTO recipes (title, description, ingredients, instructions, category)
                         VALUES (?, ?, ?, ?, ?)`,
                        [r.title, r.description, r.ingredients, r.instructions, r.category]
                    );
                });

                console.log('5 receitas iniciais inseridas.');
            }
        });
    });
}

module.exports = { db, initDB };
