import { Pipe, PipeTransform } from '@angular/core';

/** Formata a situação da matrícula para exibição na tela. */
@Pipe({
  name: 'situacao',
})
export class SituacaoPipe implements PipeTransform {
  /**
   * Converte o valor da situação em texto legível.
   *
   * @param valor valor da situação vindo da API
   * @returns texto legível para o usuário
   */
  transform(valor: string): string {
    switch (valor) {
      case 'EM_ANDAMENTO':
        return 'Em andamento';
      case 'CONCLUIDO':
        return 'Concluído';
    }
    return valor;
  }
}
