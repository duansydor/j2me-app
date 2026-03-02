#!/usr/bin/env node
const fs = require('fs');
const path = require('path');

const projectName = process.argv[2];
if (!projectName) {
    console.error('❌ Informe o nome do jogo!');
    process.exit(1);
}

const targetDir = path.join(process.cwd(), projectName);
const templateDir = path.join(__dirname, '../template');

console.log(`\n🚀 Criando fábrica de jogos: ${projectName}...`);

fs.cpSync(templateDir, targetDir, { recursive: true });

const srcDir = path.join(targetDir, 'src');
const oldJava = path.join(srcDir, 'App.java');
const newJava = path.join(srcDir, `${projectName}.java`);

let javaCode = fs.readFileSync(oldJava, 'utf8');
javaCode = javaCode.replace(/public class App/g, `public class ${projectName}`);
javaCode = javaCode.replace(/public App\(/g, `public ${projectName}(`);
fs.writeFileSync(oldJava, javaCode);
fs.renameSync(oldJava, newJava);

const mfPath = path.join(srcDir, 'manifest.mf');
let manifest = fs.readFileSync(mfPath, 'utf8');
manifest = manifest.replace(/MIDlet-Name: .*/g, `MIDlet-Name: ${projectName}`);
manifest = manifest.replace(/MIDlet-1: .*/g, `MIDlet-1: Game, , ${projectName}`);
fs.writeFileSync(mfPath, manifest);

console.log(`✅ Sucesso! O projeto foi criado.`);
console.log(`👉 PRÓXIMOS PASSOS:`);
console.log(`   cd ${projectName}`);
console.log(`   npm install`);
console.log(`   node dev-server.js\n`);
