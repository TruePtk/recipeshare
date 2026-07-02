// ============================================================
// routes/auth.js — Rotas de autenticação
// POST /auth/login    → recebe usuário/senha, retorna token JWT
// POST /auth/register → cadastra novo usuário (role: user)
// ============================================================

const express = require('express');
const bcrypt  = require('bcryptjs');
const jwt     = require('jsonwebtoken');

const { db }            = require('../database');
const { SECRET }        = require('../middleware/auth');

const router = express.Router();

// ------------------------------------------------------------
/**
 * @swagger
 * /auth/login:
 *   post:
 *     summary: Autenticar usuário e obter token JWT
 *     tags: [Auth]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               username:
 *                 type: string
 *                 example: admin
 *               password:
 *                 type: string
 *                 example: admin123
 *     responses:
 *       200:
 *         description: Login bem-sucedido, retorna token
 *       401:
 *         description: Credenciais inválidas
 */
router.post('/login', (req, res) => {
    const { username, password } = req.body;

    // Valida campos obrigatórios
    if (!username || !password) {
        return res.status(400).json({ error: 'Username e password são obrigatórios' });
    }

    // Busca o usuário no banco
    db.get('SELECT * FROM users WHERE username = ?', [username], (err, user) => {
        if (err) return res.status(500).json({ error: 'Erro interno' });

        if (!user) {
            return res.status(401).json({ error: 'Usuário não encontrado' });
        }

        // Compara a senha enviada com o hash armazenado
        const senhaCorreta = bcrypt.compareSync(password, user.password);
        if (!senhaCorreta) {
            return res.status(401).json({ error: 'Senha incorreta' });
        }

        // Gera token JWT com duração de 24 horas
        const token = jwt.sign(
            { id: user.id, username: user.username, role: user.role },
            SECRET,
            { expiresIn: '24h' }
        );

        res.json({
            message: 'Login realizado com sucesso',
            token,
            user: { id: user.id, username: user.username, role: user.role }
        });
    });
});

// ------------------------------------------------------------
/**
 * @swagger
 * /auth/register:
 *   post:
 *     summary: Cadastrar novo usuário
 *     tags: [Auth]
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               username:
 *                 type: string
 *                 example: novouser
 *               password:
 *                 type: string
 *                 example: senha123
 *     responses:
 *       201:
 *         description: Usuário criado com sucesso
 *       409:
 *         description: Username já existe
 */
router.post('/register', (req, res) => {
    const { username, password } = req.body;

    if (!username || !password) {
        return res.status(400).json({ error: 'Username e password são obrigatórios' });
    }

    // Gera hash da senha antes de salvar (nunca salvar senha em texto puro)
    const hash = bcrypt.hashSync(password, 10);

    db.run(
        'INSERT INTO users (username, password, role) VALUES (?, ?, ?)',
        [username, hash, 'user'],
        function (err) {
            if (err) {
                // Erro de UNIQUE constraint = username já existe
                if (err.message.includes('UNIQUE')) {
                    return res.status(409).json({ error: 'Username já cadastrado' });
                }
                return res.status(500).json({ error: 'Erro ao cadastrar usuário' });
            }
            res.status(201).json({ message: 'Usuário criado com sucesso', id: this.lastID });
        }
    );
});

module.exports = router;
