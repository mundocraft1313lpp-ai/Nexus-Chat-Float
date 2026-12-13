# Nexus Chat Float 2.0.1

Utilitário independente para abrir o aplicativo oficial ChatGPT em janela livre do Android. Não incorpora o site, não tem WebView, não coleta credenciais, não usa API de IA e não se conecta à internet por conta própria. Não é afiliado à OpenAI.

## Uso
Instale o ChatGPT oficial e inicie Shizuku via ADB, sem root. Abra o Nexus, autorize pelo diálogo do Shizuku e toque em Abrir ChatGPT flutuante. Caso o sistema reutilize a janela anterior em tela cheia, use Reabrir em modo flutuante e confirme o aviso: isso encerra a conversa ativa, sem limpar dados. As configurações globais enable_freeform_support e force_resizable_activities são ativadas ao abrir. Para revertê-las manualmente, restaure os valores anteriores via ADB. Não há serviço persistente do Nexus; uma ponte de processo remoto do Shizuku 13.x executa somente comandos fixos para iniciar o ChatGPT. Utiliza a API legada newProcess, que pode desaparecer em versões futuras do Shizuku. O app exibe a saída do comando, verifica o modo freeform e limita a espera na interface a 22 segundos.

## Limites
A MIUI e o Android controlam a janela e sua geometria. A solicitação pode ser ignorada pelo sistema, mesmo quando o comando retorna sucesso. Os comandos equivalentes foram testados pelo usuário no Redmi Note 9 Android 12, mas a integração do APK precisa de teste real. Shizuku precisa ser iniciado novamente após reiniciar o aparelho. O consumo do app oficial permanece. O APK de debug pode exigir desinstalar a versão anterior caso as assinaturas sejam diferentes; não desinstale o ChatGPT oficial.

## Build
Java 17, Gradle 8.7, AGP 8.5.2, SDK 34, Shizuku API 13.1.5. Actions compila e executa lint, disponibiliza APK debug e SHA256.
