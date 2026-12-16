import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

/**
 * Diálogo de "Sim" ou "Não", usado antes de excluir (RNF24).
 * Abra com AvisoService.confirmar(); devolve true só se o usuário clicar em Sim.
 */
@Component({
  imports: [MatButtonModule, MatDialogModule],
  selector: 'app-dialogo-confirmacao',
  styleUrl: './dialogo-confirmacao.scss',
  templateUrl: './dialogo-confirmacao.html',
})
export class DialogoConfirmacao {
  /** Pergunta enviada por quem abriu o diálogo. */
  protected readonly pergunta = inject<string>(MAT_DIALOG_DATA);
}
