# Segurança

Este sistema é acadêmico e não deve armazenar dados de saúde reais sem avaliação formal de segurança, privacidade e conformidade.

## Ações antes de qualquer implantação
- Rotacionar e revogar todas as credenciais anteriormente presentes no repositório, inclusive em branches e histórico; considerar limpeza coordenada de histórico e cópias locais.
- Usar banco de dados segregado, TLS validado, conta com privilégio mínimo e segredo fornecido pelo ambiente. Não publicar detalhes de conexão.
- Redefinir as senhas legadas antes da migração. A aplicação usa PBKDF2-HMAC-SHA256 com salt aleatório e 600.000 iterações. Não utiliza fallback em texto puro.
- Usar dados sintéticos em testes; restringir acesso à base e aos backups, revisar autorização, auditoria, retenção, proteção de dados de saúde e controles contra tentativas de login.
- Habilitar avisos do Dependabot, Dependency Graph, CodeQL, Secret Scanning e Push Protection quando disponíveis. Exigir checks de CI e revisão no branch protegido.
- A análise de dependências em PRs não garante ausência de vulnerabilidades existentes; revisar periodicamente todos os componentes e substituir dependências legadas.
- O aplicativo desktop conecta diretamente ao banco; em produção, prefira uma API autenticada com controle de acesso no servidor (não dependa somente do menu do cliente).
- Reporte falhas de segurança diretamente aos mantenedores, evitando divulgação pública de senhas, informações de pacientes ou detalhes de exploração antes da correção.
