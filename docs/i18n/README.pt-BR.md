# QuarterSet — Extrato de Impostos Trimestrais e Deduções 1099

O QuarterSet (`com.northfield.quarterset`) é uma ferramenta Android offline para contratados 1099, freelancers e empresários individuais. Construído com Kotlin, Jetpack Compose, Material 3, Room e Jetpack Glance, ele calcula o lucro líquido do Anexo C do IRS, o imposto de autônomo de 15,3%, a dedução QBI de 20%, os pagamentos trimestrais Safe-Harbor do 1040-ES a 100%/110%, proporções de área de home office e registros de milhagem por odômetro — tudo sem barreiras de login ou consumo de bateria por GPS em segundo plano.

## Recursos Principais

- **Ferramenta de Trabalho Offline Gratuita**:
  - Visualizador gráfico de baldes de impostos trimestrais Safe-Harbor (`Canvas`) e contagem regressiva para prazos do Formulário 1040-ES.
  - Lucro líquido do Anexo C, imposto SE de 15,3% (base de 92,35% + ajuste da metade do SE), dedução QBI de 20% e projeções federais/estaduais.
  - Controle deslizante interativo de proporção de home office comparando o método simplificado do IRS ($5/sq ft até $1.500) versus % de despesas reais.
  - Registro ilimitado de milhagem por delta de odômetro e exportações CSV e JSON higienizadas para o Anexo C e milhagem.
  - Widget Glance na tela inicial e atalhos de aplicativo para registro de viagens com 1 toque.
- **QuarterSet Pro (Google Play Billing v8)**:
  - Classificador de fotos de recibos e formulários 1099-NEC via Gemini 2.5 Flash para o Anexo C.
  - Exportação de pacote fiscal em PDF com a marca do CPA.
  - Backup opcional na nuvem com Google Sign-In isolado por inquilino e Google Cloud Firestore.
  - Análise interanual YoY de taxas efetivas e variações trimestrales.

## Privacidade e Suporte

- Política de Privacidade: [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md)
- Desenvolvedor: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
