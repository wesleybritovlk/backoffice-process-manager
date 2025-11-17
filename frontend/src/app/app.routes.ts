import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
    {
        path: '',
        loadComponent: () =>
            import('./layouts/public/public.layout').then(m => m.PublicLayout),
        loadChildren: () => Promise.resolve([
            {
                path: '',
                loadComponent: () =>
                    import('./pages/public-home/public-home.page').then(m => m.PublicHomePage)
            }
        ])
    },
    {
        path: 'oauth/:provider',
        loadComponent: () =>
            import('./pages/auth-callback/auth-callback.page').then(m => m.AuthCallbackPage)
    },
    {
        path: 'backoffice',
        canActivate: [authGuard],
        loadComponent: () => import('./layouts/backoffice/backoffice.layout').then(m => m.BackofficeLayout),
        loadChildren: () => Promise.resolve([
            {
                path: 'inicio',
                loadComponent: () => import('./pages/backoffice-home/backoffice-home.page').then(m => m.BackofficeHomePage)
            },
            {
                path: 'processos',
                loadComponent: () => import('./pages/backoffice-processes/backoffice-processes.page').then(m => m.BackofficeProcessesPage)
            },
            {
                path: 'colaboradores',
                loadComponent: () => import('./pages/backoffice-employees/backoffice-employees.page').then(m => m.BackofficeEmployeesPage)
            },
            {
                path: 'configuracoes',
                loadComponent: () => import('./pages/backoffice-settings/backoffice-settings.page').then(m => m.BackofficeSettingsPage)
            }
        ])
    },
    {
        path: '**',
        loadComponent: () =>
            import('./pages/not-found/not-found.page').then(m => m.NotFoundPage),
    }
];
