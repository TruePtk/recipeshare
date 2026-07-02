// ============================================================
// routes/recipes.js — Rotas de receitas
// GET    /recipes      → lista todas as receitas (requer token)
// GET    /recipes/:id  → detalhes de uma receita (requer token)
// POST   /recipes      → cria nova receita (requer admin)
// PUT    /recipes/:id  → edita uma receita (requer admin)
// DELETE /recipes/:id  → deleta uma receita (requer admin)
// ============================================================

const express = require('express');
const { db }  = require('../database');
const { verifyToken, verifyAdmin } = require('../middleware/auth');

const router = express.Router();

/**
 * @swagger
 * /recipes:
 *   get:
 *     summary: Listar todas as receitas
 *     tags: [Recipes]
 *     security:
 *       - bearerAuth: []
 *     responses:
 *       200:
 *         description: Lista de receitas
 */
router.get('/', verifyToken, (req, res) => {
    db.all('SELECT * FROM recipes ORDER BY title', [], (err, rows) => {
        if (err) return res.status(500).json({ error: 'Erro ao buscar receitas' });
        res.json(rows);
    });
});

/**
 * @swagger
 * /recipes/{id}:
 *   get:
 *     summary: Buscar receita por ID
 *     tags: [Recipes]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: integer
 *     responses:
 *       200:
 *         description: Dados da receita
 *       404:
 *         description: Receita não encontrada
 */
router.get('/:id', verifyToken, (req, res) => {
    const { id } = req.params;
    db.get('SELECT * FROM recipes WHERE id = ?', [id], (err, row) => {
        if (err)  return res.status(500).json({ error: 'Erro ao buscar receita' });
        if (!row) return res.status(404).json({ error: 'Receita não encontrada' });
        res.json(row);
    });
});

/**
 * @swagger
 * /recipes:
 *   post:
 *     summary: Criar nova receita (somente admin)
 *     tags: [Recipes]
 *     security:
 *       - bearerAuth: []
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               title:
 *                 type: string
 *                 example: Pão de Queijo
 *               description:
 *                 type: string
 *                 example: Tradicional pão de queijo mineiro
 *               ingredients:
 *                 type: string
 *                 example: 500g polvilho, 2 ovos, 100g queijo
 *               instructions:
 *                 type: string
 *                 example: Misture tudo e asse por 25 min a 200C
 *               category:
 *                 type: string
 *                 example: Lanche
 *     responses:
 *       201:
 *         description: Receita criada com sucesso
 */
router.post('/', verifyToken, verifyAdmin, (req, res) => {
    const { title, description, ingredients, instructions, category } = req.body;
    if (!title || !description || !ingredients || !instructions) {
        return res.status(400).json({ error: 'Campos obrigatorios: title, description, ingredients, instructions' });
    }
    db.run(
        `INSERT INTO recipes (title, description, ingredients, instructions, category) VALUES (?, ?, ?, ?, ?)`,
        [title, description, ingredients, instructions, category || 'Geral'],
        function (err) {
            if (err) return res.status(500).json({ error: 'Erro ao criar receita' });
            res.status(201).json({ message: 'Receita criada com sucesso', id: this.lastID });
        }
    );
});

/**
 * @swagger
 * /recipes/{id}:
 *   put:
 *     summary: Editar uma receita (somente admin)
 *     tags: [Recipes]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: integer
 *     requestBody:
 *       required: true
 *       content:
 *         application/json:
 *           schema:
 *             type: object
 *             properties:
 *               title:
 *                 type: string
 *               description:
 *                 type: string
 *               ingredients:
 *                 type: string
 *               instructions:
 *                 type: string
 *               category:
 *                 type: string
 *     responses:
 *       200:
 *         description: Receita atualizada com sucesso
 *       404:
 *         description: Receita nao encontrada
 */
router.put('/:id', verifyToken, verifyAdmin, (req, res) => {
    const { id } = req.params;
    const { title, description, ingredients, instructions, category } = req.body;
    if (!title || !description || !ingredients || !instructions) {
        return res.status(400).json({ error: 'Campos obrigatorios: title, description, ingredients, instructions' });
    }
    db.get('SELECT id FROM recipes WHERE id = ?', [id], (err, row) => {
        if (err)  return res.status(500).json({ error: 'Erro ao buscar receita' });
        if (!row) return res.status(404).json({ error: 'Receita nao encontrada' });
        db.run(
            `UPDATE recipes SET title = ?, description = ?, ingredients = ?, instructions = ?, category = ? WHERE id = ?`,
            [title, description, ingredients, instructions, category || 'Geral', id],
            function (err) {
                if (err) return res.status(500).json({ error: 'Erro ao atualizar receita' });
                res.json({ message: 'Receita atualizada com sucesso' });
            }
        );
    });
});

/**
 * @swagger
 * /recipes/{id}:
 *   delete:
 *     summary: Deletar uma receita (somente admin)
 *     tags: [Recipes]
 *     security:
 *       - bearerAuth: []
 *     parameters:
 *       - in: path
 *         name: id
 *         required: true
 *         schema:
 *           type: integer
 *     responses:
 *       200:
 *         description: Receita deletada com sucesso
 *       404:
 *         description: Receita nao encontrada
 */
router.delete('/:id', verifyToken, verifyAdmin, (req, res) => {
    const { id } = req.params;
    db.get('SELECT id FROM recipes WHERE id = ?', [id], (err, row) => {
        if (err)  return res.status(500).json({ error: 'Erro ao buscar receita' });
        if (!row) return res.status(404).json({ error: 'Receita nao encontrada' });
        db.run('DELETE FROM recipes WHERE id = ?', [id], function (err) {
            if (err) return res.status(500).json({ error: 'Erro ao deletar receita' });
            res.json({ message: 'Receita deletada com sucesso' });
        });
    });
});

module.exports = router;
