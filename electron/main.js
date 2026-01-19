const { app, BrowserWindow } = require('electron');
const { spawn } = require('child_process');
const path = require('path');

let javaProcess;

function startJavaServer() {
  const javaBin = 'C:\\Program Files\\Java\\jdk-24\\bin\\';
  // Compile Java first
  const compileProcess = spawn(javaBin + 'javac.exe', ['-d', 'bin', 'java/*.java'], { cwd: path.join(__dirname, '..') });
  
  compileProcess.on('close', (code) => {
    if (code === 0) {
      // Start Java server
      javaProcess = spawn(javaBin + 'java.exe', ['-cp', 'bin', 'Main'], { cwd: path.join(__dirname, '..') });
      
      javaProcess.stdout.on('data', (data) => {
        console.log(`Java Server: ${data}`);
      });
      
      javaProcess.stderr.on('data', (data) => {
        console.error(`Java Server Error: ${data}`);
      });
      
      javaProcess.on('close', (code) => {
        console.log(`Java server exited with code ${code}`);
      });
    } else {
      console.error('Java compilation failed');
    }
  });
}

function createWindow() {
  const win = new BrowserWindow({
    width: 1200,
    height: 800,
    webPreferences: {
      nodeIntegration: true,
      contextIsolation: false
    }
  });
  win.loadFile('web/index.html');
}

app.whenReady().then(() => {
  startJavaServer();
  // Wait a bit for server to start
  setTimeout(() => {
    createWindow();
  }, 2000);
});

app.on('window-all-closed', () => {
  if (javaProcess) {
    javaProcess.kill();
  }
  if (process.platform !== 'darwin') app.quit();
});