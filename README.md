# mago-compilador
IMD0040 - Linguagem de Programação II 

## Estrutura

O código-fonte Java fica em `src/`, organizado nos pacotes `aplicacao`,
`apresentacao`, `item`, `modelo`, `personagem`, `persistencia` e `usuario`.
As exceções ficam no diretório `excecao/`, fora de `src/`. Os arquivos de dados
permanecem em `data/`.

## Compilar e executar

É necessário ter o JDK 17 ou superior instalado. Na raiz do projeto, execute:

```sh
mkdir -p out
javac -d out $(find src excecao -name '*.java')
java -cp out aplicacao.Main
```
