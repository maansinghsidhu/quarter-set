# Política de Privacidade — QuarterSet

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** maanindersinghsidhu@gmail.com  
**URL Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set

## 1. Propriedade de Dados com Prioridade Local
O QuarterSet armazena suas entradas de receita 1099, deduções do Anexo C, configurações de metragem quadrada de home office e registros de milhagem localmente no seu dispositivo usando Android Room e DataStore. Os cálculos fiscais principais e as exportações CSV funcionam 100% offline, sem criação de contas e sem rastreadores de anúncios.

## 2. Zero Permissões Sensíveis
O QuarterSet **não solicita permissões de localização em segundo plano, câmera, contatos ou armazenamento**. Quando você seleciona opcionalmente uma foto de recibo para classificação de IA Pro, o QuarterSet usa o seletor de fotos nativo do Android (`PickVisualMedia`), garantindo que apenas a foto escolhida seja lida.

## 3. Backup Opcional na Nuvem e Classificação por IA (QuarterSet Pro)
- **Sincronização Opcional com Google Sign-In e Cloud Firestore**: Se você optar por ativar nas configurações, os registros do seu extrato são armazenados em seu caminho de usuário isolado (`/users/{uid}/...`) em nosso projeto Firebase protegido (`fleet-03-maani`). Você pode sair da conta ou exportar/excluir seus dados a qualquer momento.
- **Classificador de Recibos Gemini 2.5 Flash**: Apenas o texto ou imagens de recibos que você enviar explicitamente para classificação são transmitidos ao Firebase AI Logic.
- **Google Play Billing**: Assinaturas e compras vitalícias são processadas de forma segura pelo Google Play.

## 4. Retenção e Exclusão de Dados
Os registros locais são removidos quando você exclui entradas ou desinstala o aplicativo. Para solicitar a exclusão de registros opcionais na nuvem, envie um e-mail para `maanindersinghsidhu@gmail.com` ou visite nossa página de exclusão de contas.
