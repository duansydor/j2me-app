const { exec, spawn } = require('child_process');
const fs = require('fs');
const WebSocket = require('ws'); // <-- Importamos o WebSocket

console.log('🚀 Iniciando o J2ME SDK Automático (Com Live Reload)...');

// Cria o servidor de WebSockets na porta 8081
const wss = new WebSocket.Server({ port: 8081 });

exec('javac -version', (error, stdout, stderr) => {
    if (error) {
        console.error('\n❌ ERRO CRÍTICO: Compilador Java não encontrado!');
        process.exit(1);
    }
    
    console.log('✅ Java detectado! Preparando ambiente...');
    iniciarVigia();
    iniciarServidor();
});

let compilando = false;
let timerAntiSpam;

// Função para avisar o navegador para recarregar
function notificarNavegador() {
    wss.clients.forEach(client => {
        if (client.readyState === WebSocket.OPEN) {
            client.send('reload');
        }
    });
}

function compilarJogo() {
    if (compilando) return; 
    compilando = true;
    
    console.log('⏳ Compilando código...');
    exec('bash build.sh', (error, stdout, stderr) => {
        compilando = false;
        if (error) {
            console.error('\n❌ Erro de Compilação:');
            console.error(stderr || error.message);
            return;
        }
        console.log('✅ Jogo atualizado no cartucho!');
        notificarNavegador(); // <-- Manda o sinal pro navegador dar F5!
    });
}

function iniciarVigia() {
    compilarJogo(); 

    console.log('👀 Vigiando a pasta src/ nativamente...');
    
    fs.watch('./src', (evento, arquivo) => {
        if (arquivo && arquivo.endsWith('.java')) {
            clearTimeout(timerAntiSpam);
            timerAntiSpam = setTimeout(() => {
                console.log(`\n🔄 Movimentação detectada: ${arquivo} (${evento})`);
                compilarJogo();
            }, 1000);
        }
    });
}

function iniciarServidor() {
    console.log('🌐 Iniciando servidor web na porta 8080...');
    spawn('npx', ['http-server', '-p', '8080', '--cors', '-c-1'], { stdio: 'inherit', shell: true });
}

