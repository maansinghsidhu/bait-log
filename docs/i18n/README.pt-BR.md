# BaitLog (`com.northfield.baitlog`) — Português (Brasil)

**Calculadora offline de diluição de caldas EPA, mapa interativo de estações de isca perimetral e diário de conformidade para técnicos de controle de pragas.**

## Recursos
- **Motor de diluição EPA offline**: Compatível com pulverizadores B&G de 1 galão, costais de 4 galões, equipamentos de caminhonete de 50/100 galões e valas termiticidas lineares (`4 gal / 10 pés lineares`), convertendo `fl oz / 1.000 pés quadrados`, `fl oz / gal` e `% de ingrediente ativo final` com limites automáticos do rótulo EPA.
- **Canvas perimetral com zoom e deslocamento**: Posicione pins numerados de estações de roedores (`S-01`, `S-02`…), alterne o status (`Intacta`, `Parcial`, `Vazia`, `Danificada`) com um toque, coloque marcadores de entrada (`E-01`) e desenhe muros perimetrais.
- **Diário de conformidade e exportações seguras**: Registre o N.º de reg. EPA, N.º de lote, praga alvo e método de aplicação. Exporte relatórios CSV, mapas de atividade em texto plano e backups JSON criptografados localmente.
- **Atalhos dinâmicos e widget de Glance**: Inicie diretamente em valas termiticidas, bifentrina perimetral ou gel interno, e visualize contagens de estações em tempo real na tela inicial.
- **BaitLog Pro (Google Play Billing v8)**: Desbloqueia OCR de rótulos EPA e extração de evidências com Gemini 2.5 Flash IA, relatórios PDF de conformidade com número de licença e assinatura, mapas de calor de consumo comercial, alertas de inventario e sincronização opcional com Firebase.

## Pilha Tecnológica
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform Tenant Auth + Cloud Firestore.

## Licença e Privacidade
- [Licença MIT](LICENSE)
- [Política de Privacidade](PRIVACY_POLICY.md)
