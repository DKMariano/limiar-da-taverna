import { Routes } from '@angular/router';
import { Cursos } from './cursos/cursos';

/** Rotas de Cursos. O caminho '' é o próprio /cursos, definido em app.routes.ts. */
export const CURSOS_ROUTES: Routes = [{ path: '', component: Cursos }];
