// ============================================================
// middleware/auth.js — Middleware de verificação de token JWT
// ============================================================

const jwt = require('jsonwebtoken');

// Chave secreta lida da variável de ambiente
// Em desenvolvimento, usa valor padrão se .env não estiver configurado
const SECRET = process.env.JWT_SECRET || 'recipeshare_secret_key_dev';

function verifyToken(req, res, next) {
    const authHeader = req.headers['authorization'];
    if (!authHeader) {
        return res.status(401).json({ error: 'Token nao fornecido' });
    }
    const token = authHeader.split(' ')[1];
    if (!token) {
        return res.status(401).json({ error: 'Formato invalido. Use: Bearer <token>' });
    }
    jwt.verify(token, SECRET, (err, decoded) => {
        if (err) {
            return res.status(403).json({ error: 'Token invalido ou expirado' });
        }
        req.user = decoded;
        next();
    });
}

function verifyAdmin(req, res, next) {
    if (req.user.role !== 'admin') {
        return res.status(403).json({ error: 'Acesso restrito a administradores' });
    }
    next();
}

module.exports = { verifyToken, verifyAdmin, SECRET };
