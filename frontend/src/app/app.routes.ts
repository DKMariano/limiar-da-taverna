import { Routes } from '@angular/router';
import { Inicio } from './inicio/inicio';

/**
 * Rotas da aplicação. Cada funcionalidade tem o próprio arquivo de rotas,
 * carregado só quando o usuário entra nela (loadChildren).
 * A rota '**' (endereço que não existe) precisa ficar por último.
 */
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'inicio' },
  { path: 'inicio', component: Inicio },
  {
    path: 'cursos',
    loadChildren: () => import('./cursos/cursos-routes').then((m) => m.CURSOS_ROUTES),
  },
  {
    path: 'catalogo',
    loadComponent: () => import('./catalogo/catalogo/catalogo').then((m) => m.Catalogo),
  },
  { path: '**', redirectTo: 'inicio' },
];
