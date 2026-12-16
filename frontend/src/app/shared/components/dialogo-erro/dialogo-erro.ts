import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

/** Diálogo de erro, usado quando a tela não consegue carregar. Abra com AvisoService.erroAoCarregar(). */
@Component({
  imports: [MatButtonModule, MatDialogModule],
  selector: 'app-dialogo-erro',
  styleUrl: './dialogo-erro.scss',
  templateUrl: './dialogo-erro.html',
})
export class DialogoErro {
  /** Mensagem enviada por quem abriu o diálogo. */
  protected readonly mensagem = inject<string>(MAT_DIALOG_DATA);
}
