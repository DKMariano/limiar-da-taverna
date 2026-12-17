import { Routes } from '@angular/router';
import { AulaForm } from '../aulas/aula-form/aula-form';
import { ModuloForm } from '../modulos/modulo-form/modulo-form';
import { CursoDetalhe } from './curso-detalhe/curso-detalhe';
import { CursoForm } from './curso-form/curso-form';
import { Cursos } from './cursos/cursos';

/**
 * Rotas de Cursos. O caminho '' é o próprio /cursos, definido em app.routes.ts.
 * Criar e editar usam o mesmo formulário; a diferença é ter ou não o :id na URL.
 * ':id' abre o detalhe do curso e fica depois de 'novo' (senão /cursos/novo abriria o detalhe de um curso com id "novo").
 * O Angular casa por número de segmentos: só 'novo' (1 segmento) concorre com ':id' (1 segmento), por isso 'novo' fica ANTES de ':id'.
 * As rotas de módulo (3 e 4 segmentos) e de aula (5 e 6 segmentos) nunca colidem com ':id'; ficam depois por organização (específica antes da genérica onde há risco).
 */
export const CURSOS_ROUTES: Routes = [
  { path: '', component: Cursos },
  { path: 'novo', component: CursoForm },
  { path: 'edit/:id', component: CursoForm },
  { path: ':id', component: CursoDetalhe },
  { path: ':cursoId/modulos/novo', component: ModuloForm },
  { path: ':cursoId/modulos/edit/:id', component: ModuloForm },
  { path: ':cursoId/modulos/:moduloId/aulas/nova', component: AulaForm },
  { path: ':cursoId/modulos/:moduloId/aulas/edit/:id', component: AulaForm },
];
