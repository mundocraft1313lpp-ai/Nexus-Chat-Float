# Nexus Chat Float 1.0.0

Cliente Android independente, não afiliado à OpenAI. Uma mini janela persistente sobre outros aplicativos, sem bolha, sem root, sem trocar launcher. Abre exclusivamente os domínios oficiais ChatGPT/OpenAI na janela; links HTTPS externos iniciados por toque vão ao navegador do sistema. Não implementa API, login próprio, armazenamento de senhas, captura de tela, anúncios ou rastreadores. O site mantém sua sessão nos cookies do WebView, não no aplicativo oficial.

## Utilização
1. Instale o APK, abra Nexus Chat Float e autorize “Exibir sobre outros apps”. Na MIUI, verifique também as permissões de janelas pop-up e funcionamento em segundo plano, se necessário.
2. Volte ao Nexus e toque em Abrir janela flutuante. A tela principal sai da frente.
3. Arraste o título para mover a janela e o canto inferior direito para redimensionar. Toque em Digitar ou no chat; toque em Apps (ou fora da janela) para devolver o foco ao app de baixo. O teclado pode exigir um segundo toque no campo de texto dependendo do sistema.
4. Use ‹ para voltar, ↻ para recarregar e × para encerrar completamente. A notificação também oferece Fechar janela. A janela fica visível ao alternar apps e não vira bolha.

## Desempenho e limites
- Java nativo, uma instância WebView, zero dependências externas, sem animações contínuas ou polling. Serviço de primeiro plano somente durante uso; sem reinício automático. Dimensões lembradas localmente.
- O Android continua podendo encerrar o processo sob pressão de memória. O conteúdo web tem custo próprio e não há promessa de consumo menor que o aplicativo oficial. A janela não consegue aparecer sobre telas que bloqueiam sobreposições, e a MIUI pode limitar serviço/teclado. Se ocorrer erro do renderizador, é necessário tocar para reabrir a página.
- Login, CAPTCHA e OAuth podem ser bloqueados em WebView, sobretudo Google. Não há falsificação de navegador nem bypass. Uma sessão de navegador externo não é transferida ao WebView. Voz, câmera, upload de arquivos e notificações web não foram implementados nesta primeira versão. O teste em dispositivo real é necessário.
- JDK 17, AGP 8.5.2, Gradle 8.7, SDK 34, min SDK 26. Sem necessidade de Android Studio local. Não inclui binários Gradle Wrapper; CI usa instalação fixa do Gradle para evitar wrapper incompleto.

## GitHub Actions
Crie um repositório novo e extraia todos os arquivos deste ZIP na raiz (inclusive `.github/workflows/build-apk.yml`). Envie os arquivos ao repositório, abra Actions → Build Nexus Chat Float → execução → Artifacts → Nexus-Chat-Float-v1.0.0. Extraia o APK e instale. O APK debug é assinado pela chave de debug do runner; futuras builds em runners diferentes podem exigir desinstalação, perdendo cookies. Para distribuição contínua, configure uma chave de assinatura persistente antes de publicar. Nenhuma chave privada incluída.

## Verificação
`bash tests/run.sh` testa limites da janela e política de URLs. O workflow executa os testes, assembleDebug e lintDebug. A compilação Android e os testes em dispositivo não foram executados no ambiente de criação do ZIP.
