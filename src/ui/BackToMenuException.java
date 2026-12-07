package ui;

//o jogador pediu para sair da partida e voltar ao menu
//a tela lança este aviso enquanto espera a jogada; ele "atravessa" o GameManager
//e é pego no Main, que simplesmente mostra o menu de novo
//(é RuntimeException para o GameManager não precisar saber que ele existe)
public class BackToMenuException extends RuntimeException {
    public BackToMenuException() {
        super("O jogador voltou ao menu.");
    }
}
