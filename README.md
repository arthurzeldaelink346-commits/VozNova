# VozNova 1.1 — projeto Android nativo

Projeto-fonte Kotlin para abrir no Android Studio e compilar em APK. Gratuito e sem anúncios: não há SDK de publicidade, assinatura, cobrança ou compra no aplicativo neste projeto.

## Recursos incluídos no código
- Serviço Android `AccessibilityService` para ler rótulos e textos expostos pelos aplicativos à árvore de acessibilidade, usando o mecanismo TTS instalado no aparelho.
- Atalho para o usuário ativar o serviço nas configurações de Acessibilidade.
- OCR de imagens selecionadas pelo usuário com Google ML Kit.
- Laboratório básico para digitar e ouvir texto com TTS instalado no Android.
- Gerador local experimental de pacote de sons a partir de uma descrição: cria quatro arquivos WAV (toque, foco, mudança de item e fim de lista) com síntese procedural e salva em `files/sound-packs`.
- Notificação diária planejada para 06:00, com texto do Diário de Novidades, e reagendamento após reiniciar o aparelho.

## Limitações importantes — não confundir protótipo com produto completo
1. O gerador de pacotes por descrição é um gerador procedural local baseado em regras; **não é inteligência artificial generativa**. Para cumprir a geração por IA solicitada, falta integrar um modelo de áudio e um serviço/backend. Nenhuma chave ou serviço de IA está incluído.
2. O laboratório de voz ainda usa engines TTS instaladas no Android. Sintetizador independente e clonagem de voz a partir de áudio exigem modelo dedicado, infraestrutura, consentimento explícito da pessoa cuja voz será usada e controles de segurança. Não estão implementados.
3. O OCR reconhece imagens escolhidas pelo usuário; não faz leitura contínua de qualquer tela. Captura de tela de outros aplicativos exige autorização e implementação adicional.
4. A notificação das 06:00 é um lembrete/boletim local. Não existe servidor de versões, feed remoto de changelog, imagens de novidades, download ou instalação automática de APK. Sem servidor, o aplicativo não consegue saber quais funções novas foram lançadas naquele dia. Alarmes inexatos podem atrasar conforme as políticas de bateria do Android.
5. O leitor de tela só consegue ler conteúdo que o aplicativo visitado expõe à API de acessibilidade. Não é possível prometer leitura de absolutamente todos os aplicativos ou ignorar proteções do Android.
6. A ativação do serviço de acessibilidade e a permissão de notificações dependem de autorização do usuário. O aplicativo não contorna restrições do sistema.

## Versão 1.1
- Identificação visual e metadados atualizados para a versão 1.1.
- Número interno de versão incrementado para permitir que o Android reconheça esta edição como mais recente que a 1.0, desde que ambas tenham sido assinadas com a mesma chave.

## Compilar e testar
- Abra a pasta no Android Studio (AGP 8.7.3 / Kotlin 2.0.21).
- Aguarde a sincronização do Gradle e use Build > Build APK(s).
- Instale em aparelho Android 8.0+; conceda notificações e ative manualmente VozNova em Acessibilidade.
- Teste em aplicativos que exponham controles acessíveis. Para OCR, escolha uma imagem com texto.

## Privacidade
O projeto não envia áudio de referência para nuvem e não clona vozes. Os sons experimentais são gerados localmente. Não há publicidade nem cobrança implementada.
