import { MatPaginatorIntl } from '@angular/material/paginator';

/**
 * Textos do mat-paginator em português (o padrão do Material é em inglês).
 * Registrado no app.config.ts, vale para todas as telas.
 *
 * @returns textos usados pelo paginador
 */
export function paginadorPortugues(): MatPaginatorIntl {
  const textos = new MatPaginatorIntl();
  textos.itemsPerPageLabel = 'Itens por página:';
  textos.firstPageLabel = 'Primeira página';
  textos.previousPageLabel = 'Página anterior';
  textos.nextPageLabel = 'Próxima página';
  textos.lastPageLabel = 'Última página';
  textos.getRangeLabel = (pagina, tamanho, total) => {
    if (total === 0) {
      return '0 de 0';
    }
    const primeiro = pagina * tamanho + 1;
    const ultimo = Math.min(primeiro + tamanho - 1, total);
    return `${primeiro} a ${ultimo} de ${total}`;
  };
  return textos;
}
