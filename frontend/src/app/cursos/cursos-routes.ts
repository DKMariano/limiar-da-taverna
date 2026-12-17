import { Routes } from '@angular/router';
import { CursoForm } from './curso-form/curso-form';
import { Cursos } from './cursos/cursos';

/**
 * Rotas de Cursos. O caminho '' é o próprio /cursos, definido em app.routes.ts.
 * Criar e editar usam o mesmo formulário; a diferença é ter ou não o :id na URL.
 */
export const CURSOS_ROUTES: Routes = [
  { path: '', component: Cursos },
  { path: 'novo', component: CursoForm },
  { path: 'edit/:id', component: CursoForm },
];
