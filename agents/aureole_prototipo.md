# Protótipo de uma spec (kit)

O protótipo serve para decidir as D-xx olhando a tela. Ninguém escreve HTML/CSS: o kit
`specs/_templates/prototipo-kit.js` desenha telas, ampliações 2×, medidas, miniaturas e botões.
A spec escreve só os **dados**. Exemplo completo para copiar: `specs/_templates/prototipo-exemplo.html`.

## Como fazer
1. Leia `prototipo-exemplo.html` (não leia o kit). Copie-o para `specs/<Nome da Spec>/prototipo-<nome-da-spec>.html`.
2. Troque só o bloco `Prototipo.render({...})`: uma entrada em `decisoes` por D-xx aberta de `DECISOES.md`,
   com as mesmas letras. Respondidas vão em `respostas: { 'D-01': 'C' }`.
3. Pronto quando a página abre **sem faixa vermelha** (ela lista o que está errado). Pedido "conserte a faixa
   vermelha" = corrija só os itens listados.

## Formato
```js
'D-03': {
  pergunta: 'Relógio grande na prévia: o que cede?', contexto: 'por que a dúvida existe', trava: 'fase 2',
  antes: { nota: 'como é hoje', tela: TELA },          // obrigatório se alguma opção tem tela
  opcoes: {
    A: { rotulo: 'texto do botão', mini: 'rótulo curto', efeito: 'o que muda, em uma frase', tela: TELA },
    B: { rotulo: '…', efeito: '…' }                    // sem tela = não muda a tela (escopo, adiar)
  },
  cards: [{ nome: 'Seletor de cor', detalhe: 'ComponentColorSheet', em: ['C'] }],  // escopo: onde vale
  zoom: { x: 'direita' }                               // opcional: esquerda | centro | direita
}
TELA = { paisagem: false, fundo: 'home' | 'escuro' | 'print:prints/02.png',
         camadas: [ CAMADA… ], medidas: [{ y: 113, t: 'sheet a 113 dp' }] }
```
Camadas (tudo em dp, celular 411 × 914; paisagem 914 × 411):
- `{ tipo: 'previa', top, altura, linhas: [['12:00 AM', 70], ['Thursday', 18]], sobre?, alpha? }`
- `{ tipo: 'sheet', top, titulo, faixa?, corpo: [BLOCO…], rolagem?: -110, abas?: { itens: [...], sel: 0 } }`
- `{ tipo: 'caixa', top, altura, left?, largura?, rotulo?, cor? }` · `{ tipo: 'apps', top, cols, linhas }`
- `{ tipo: 'marca', top, texto, ruim? }` · `{ tipo: 'html', top, altura, html }` (último recurso)

Blocos do corpo: `['rotulo','TEXT SIZE']`, `['switch','Clock weight',true]`, `['segmento',['S','M','L'],1]`,
`['grade',2,['a','b','c'],0]`, `['cores',['#fff','#4fd6e4'],['Theme','Abyss'],0]`, `['aviso','texto']`,
`['divisor']`, `['linha','Font','Launcher']`.

## Números
Use as constantes do kit, nunca o número solto: `AP.status` (24), `AP.vao` (16), `AP.topoSheet90` (113),
`AP.largura`/`AP.altura` (411/914), `Prototipo.DIMENS.medium` etc. (= `AureoleDS.dimens`). Uma tela que se
repete vira uma função (`editor({ sheetTop })`) chamada por cada opção. `DECISOES.md` e `SPEC.md` copiam os
números do protótipo.

## Não faça
- CSS, `<style>`, `position: sticky/fixed`, `vh`, `transform` de rolagem: o kit já cuida (rolagem fica dentro
  da sheet, a ampliação corta pelo ponto mais baixo, rótulos de medida não se cobrem).
- Desenhar o fundo da home (relógio, ícones): use `fundo: 'home'` ou um print.
- Opção que muda a tela sem `antes`, ou duas opções com a mesma tela.
- Medida que não está onde a tela muda: ponha medidas no antes e em cada opção, na faixa que muda.
- Texto longo no `efeito`: uma frase com o número que muda.

## Quando o kit não cobre a tela
Modelo forte (Opus) cria o bloco ou a camada nova **no kit** (`prototipo-kit.js`), com um exemplo em
`prototipo-exemplo.html`; as specs seguintes herdam. Modelos menores só preenchem dados.
