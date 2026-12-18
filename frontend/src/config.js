// Configuração central do frontend.
// A URL da API vem da variável de ambiente REACT_APP_API_URL (veja frontend/.env.example).
// Sem ela, usa o backend local. O React lê essas variáveis só ao iniciar,
// então depois de mudar o .env é preciso reiniciar o `npm start`.
export const API_URL = (process.env.REACT_APP_API_URL || 'http://localhost:8080').replace(/\/+$/, '');
