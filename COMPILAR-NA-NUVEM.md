# Como gerar o APK sem Android Studio no celular

Este projeto inclui `.github/workflows/android-apk.yml`. O GitHub Actions compila o APK em um servidor Linux.

1. Entre em https://github.com/ e crie uma conta ou entre na sua.
2. Crie um repositório novo chamado `VozNova` (pode ser privado).
3. Extraia este ZIP. Abra a pasta `VozNova-1.0` e envie **o conteúdo dela** para a raiz do repositório (incluindo a pasta oculta `.github`).
4. No GitHub, abra a aba **Actions**. Se pedir, habilite workflows.
5. Escolha **Compilar VozNova APK** e toque em **Run workflow**. Também compila automaticamente quando você enviar alterações para `main`.
6. Quando a execução terminar com marca verde, abra a execução e baixe o artefato **VozNova-1.0-debug** na área Artifacts.
7. Extraia o ZIP do artefato. Dentro estará `app-debug.apk`. Abra-o no Android para instalar. Talvez seja necessário autorizar instalação pelo navegador/gerenciador de arquivos.

## Observações
- O primeiro build pode levar alguns minutos para baixar dependências.
- Se o build falhar, abra a execução e copie as últimas linhas do log para análise.
- O artefato de depuração expira em 14 dias e pode ser gerado novamente.
- APK debug não é publicação da Play Store nem APK assinado para distribuição comercial.
- O APK pode compilar sem que todas as funções planejadas estejam completas. Consulte o README para as limitações funcionais da versão atual.
