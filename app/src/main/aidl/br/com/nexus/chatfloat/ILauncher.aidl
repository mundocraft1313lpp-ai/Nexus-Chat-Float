package br.com.nexus.chatfloat;
interface ILauncher {
    String launch(boolean restart) = 1;
    void destroy() = 16777114;
}
