import { Service } from '@angular/core';
import { AbstractControl } from '@angular/forms';

/** Mensagens de erro dos campos de formulário, iguais em todas as telas (RNF20). */
@Service()
export class FormularioService {
  /**
   * Traduz o primeiro erro de validação do campo. Uso no HTML, dentro de um mat-error.
   * Validator novo no formulário: acrescente aqui o "if" com a mensagem dele.
   *
   * @param campo campo do formulário (ex.: form.controls.titulo)
   * @returns mensagem para o usuário
   */
  mensagemErro(campo: AbstractControl): string {
    if (campo.hasError('required')) {
      return 'Campo obrigatório.';
    }
    if (campo.hasError('minlength')) {
      return `Tamanho mínimo de ${campo.getError('minlength').requiredLength} caracteres.`;
    }
    if (campo.hasError('maxlength')) {
      return `Tamanho máximo de ${campo.getError('maxlength').requiredLength} caracteres.`;
    }
    if (campo.hasError('min')) {
      return `O valor mínimo é ${campo.getError('min').min}.`;
    }
    return 'Campo inválido.';
  }
}
