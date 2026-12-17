import { HttpErrorResponse } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Observable } from 'rxjs';
import { DialogoConfirmacao } from '../components/dialogo-confirmacao/dialogo-confirmacao';
import { DialogoErro } from '../components/dialogo-erro/dialogo-erro';
import { ErroResposta } from '../model/erro-resposta';

/**
 * Tudo o que o sistema avisa ou pergunta ao usuário passa por aqui (RNF24).
 * Assim todas as telas mostram sucesso, erro e confirmação do mesmo jeito.
 */
@Service()
export class AvisoService {
  private readonly snackBar = inject(MatSnackBar);
  private readonly dialog = inject(MatDialog);

  /**
   * Aviso rápido de que a ação deu certo.
   *
   * @param texto mensagem para o usuário
   */
  sucesso(texto: string): void {
    this.abrirSnackBar(texto);
  }

  /**
   * Aviso rápido de que uma ação falhou (salvar, excluir, matricular...).
   *
   * @param erro erro recebido no subscribe
   */
  erro(erro: HttpErrorResponse): void {
    this.abrirSnackBar(this.textoDoErro(erro));
  }

  /**
   * Diálogo de erro, para quando a tela não consegue carregar os dados.
   *
   * @param erro erro recebido no catchError ou no subscribe
   */
  erroAoCarregar(erro: HttpErrorResponse): void {
    this.dialog.open(DialogoErro, { data: this.textoDoErro(erro) });
  }

  /**
   * Pergunta "Sim" ou "Não" ao usuário.
   *
   * @param pergunta texto da pergunta
   * @returns true se clicou em Sim; false ou undefined se clicou em Não ou fechou o diálogo
   */
  confirmar(pergunta: string): Observable<boolean | undefined> {
    return this.dialog
      .open<DialogoConfirmacao, string, boolean>(DialogoConfirmacao, { data: pergunta })
      .afterClosed();
  }

  /**
   * Usa a mensagem que o back enviou, porque é ela que explica a regra violada (ex.: 409 da RN04).
   * Com o back desligado não há mensagem: mostra um texto amigável (barema C3).
   *
   * @param erro erro da requisição
   * @returns texto para o usuário
   */
  private textoDoErro(erro: HttpErrorResponse): string {
    const resposta: ErroResposta | null = erro.error;
    if (!resposta?.mensagem) {
      return 'Não foi possível conectar ao servidor. Verifique se ele está ligado.';
    }
    return [resposta.mensagem, ...resposta.erros].join(' ');
  }

  /**
   * Fica no topo para não cobrir os botões Salvar e Cancelar dos formulários.
   *
   * @param texto mensagem mostrada por 5 segundos
   */
  private abrirSnackBar(texto: string): void {
    this.snackBar.open(texto, 'X', { duration: 5000, verticalPosition: 'top' });
  }
}
