# 🤖 Guia de Configuração: Módulo de IA (Ollama + Docker)

Este guia explica como configurar o ambiente local para o **Requisito RT6** (Resumos Automáticos com IA).

> **Nota Importante:** Para garantir que o projeto corre em todos os computadores da equipa (mesmo nos que têm menos RAM) e sem depender de internet, utilizamos o **Docker** com o modelo leve **TinyLlama**.

---

## 📋 Pré-requisitos

1.  **Docker Desktop** instalado e a correr.
---

## 🚀 Passo 1: Iniciar o Servidor Ollama

Abre o terminal (PowerShell, CMD ou Terminal do IDE) e corre o seguinte comando para levantar o contentor:

```bash
docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama
```

## 🧠 Passo 2: Instalar o Modelo (TinyLlama)

O contentor inicia vazio (sem "cérebro"). Precisamos de instalar o modelo. Usaremos o TinyLlama (~600MB) por ser extremamente rápido e leve, ideal para desenvolvimento.

No mesmo terminal, corre:

```bash
docker exec -it ollama ollama run tinyllama
```

O Docker vai descarregar o modelo (aguarda 1 ou 2 minutos, dependendo da internet).

Quando aparecer uma linha a dizer >>> Send a message, o modelo está instalado e a funcionar!

Para sair: Escreve /bye ou pressiona Ctrl + D.

Nota: O servidor continua a correr em background mesmo depois de saires deste modo interativo.

## 🆘 Resolução de Problemas
#### Erro: "The container name '/ollama' is already in use"
Significa que já tinhas tentado correr o comando antes. Apaga o contentor antigo e recria:

```bash
docker rm -f ollama
# (Depois repete o Passo 1)
```
#### Erro: "Connection Refused" no Java / Postman
O contentor não está a correr. Verifica com:

```bash
docker ps
# Se a lista estiver vazia, repete o Passo 1.
```

O meu PC está lento durante o resumo É normal. O TinyLlama usa o CPU intensivamente durante os poucos segundos em que gera o texto.






















