import { Pipe, PipeTransform } from '@angular/core';

/** Mostra a categoria do curso por extenso. Uso no HTML: {{ curso.categoria | categoria }} */
@Pipe({
  name: 'categoria',
})
export class CategoriaPipe implements PipeTransform {
  /**
   * @param valor valor do enum CategoriaCurso do back (ex.: CENARIOS)
   * @returns texto para a tela (ex.: Cenários)
   */
  transform(valor: string): string {
    switch (valor) {
      case 'FUNDAMENTOS':
        return 'Fundamentos';
      case 'MESTRAGEM':
        return 'Mestragem';
      case 'PERSONAGENS':
        return 'Personagens';
      case 'CENARIOS':
        return 'Cenários';
      case 'SISTEMAS':
        return 'Sistemas';
    }
    return valor;
  }
}
