import { Pipe, PipeTransform } from '@angular/core';

/** Mostra o status do curso por extenso. Uso no HTML: {{ curso.status | status }} */
@Pipe({
  name: 'status',
})
export class StatusPipe implements PipeTransform {
  /**
   * @param valor valor do enum StatusCurso do back (ex.: PUBLICADO)
   * @returns texto para a tela (ex.: Publicado)
   */
  transform(valor: string): string {
    switch (valor) {
      case 'RASCUNHO':
        return 'Rascunho';
      case 'PUBLICADO':
        return 'Publicado';
      case 'ARQUIVADO':
        return 'Arquivado';
    }
    return valor;
  }
}

