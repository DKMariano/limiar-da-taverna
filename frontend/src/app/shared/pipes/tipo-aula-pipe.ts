import { Pipe, PipeTransform } from '@angular/core';

/** Mostra o tipo da aula por extenso. Uso no HTML: {{ aula.tipo | tipoAula }} */
@Pipe({
  name: 'tipoAula',
})
export class TipoAulaPipe implements PipeTransform {
  /**
   * @param valor valor do enum TipoAula do back (ex.: VIDEO)
   * @returns texto para a tela (ex.: Vídeo)
   */
  transform(valor: string): string {
    switch (valor) {
      case 'VIDEO':
        return 'Vídeo';
      case 'TEXTO':
        return 'Texto';
    }
    return valor;
  }
}
